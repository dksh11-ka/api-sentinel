
package com.apisentinel.api_sentinal.Service;

import com.apisentinel.api_sentinal.Dto.HealthCheckAnalyticsResponseDto;
import com.apisentinel.api_sentinal.Entity.Endpoint;
import com.apisentinel.api_sentinal.Entity.EndpointStatus;
import com.apisentinel.api_sentinal.Entity.HealthCheckResults;
import com.apisentinel.api_sentinal.Exception.ResourceNotFoundException;
import com.apisentinel.api_sentinal.Repository.EndpointRepository;
import com.apisentinel.api_sentinal.Repository.HealthCheckAnalyticsProjection;
import com.apisentinel.api_sentinal.Repository.HealthCheckResultsRepository;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HeathCheckResultsServiceTest {

    @Mock
    private EndpointRepository endpointRepository;

    @Mock
    private HealthCheckResultsRepository healthCheckResultsRepository;

    @Mock
    private IncidentService incidentService;

    @InjectMocks
    private HeathCheckResultsService heathCheckResultsService;

    @Test

    void testGetEndpointAnalytics() {

        Endpoint endpoint = new Endpoint();
        endpoint.setId(1L);

        when(endpointRepository.findByIdAndUser_Email(eq(1L), anyString()))
                .thenReturn(Optional.of(endpoint));

        HealthCheckAnalyticsProjection projection =
                mock(HealthCheckAnalyticsProjection.class);

        when(projection.getTotalChecks()).thenReturn(10L);
        when(projection.getSuccessfulChecks()).thenReturn(8L);
        when(projection.getFailedChecks()).thenReturn(2L);
        when(projection.getAverageResponseTime()).thenReturn(250.0);

        when(healthCheckResultsRepository.getAnalytics(
                eq(1L), any(LocalDateTime.class)))
                .thenReturn(projection);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "test@example.com", null
                )
        );

        try {
            HealthCheckAnalyticsResponseDto result =
                    heathCheckResultsService.getEndpointAnalytics(1L, "24h");

            assertEquals(10L, result.getTotalChecks());
            assertEquals(8L, result.getTotalSuccessfulChecks());
            assertEquals(2L, result.getTotalFailedChecks());
            assertEquals(80.0, result.getUptimePercentage());
            assertEquals(250.0, result.getAverageResponseTime());

        } finally {
            SecurityContextHolder.clearContext();
        }
    }
    @Test
    void testGetEndpointAnalyticsWithZeroChecks() {

        Endpoint endpoint = new Endpoint();
        endpoint.setId(1L);

        when(endpointRepository.findByIdAndUser_Email(eq(1L), anyString()))
                .thenReturn(Optional.of(endpoint));

        HealthCheckAnalyticsProjection projection =
                mock(HealthCheckAnalyticsProjection.class);

        when(projection.getTotalChecks()).thenReturn(0L);
        when(projection.getSuccessfulChecks()).thenReturn(0L);
        when(projection.getFailedChecks()).thenReturn(0L);
        when(projection.getAverageResponseTime()).thenReturn(0.0);

        when(healthCheckResultsRepository.getAnalytics(
                eq(1L), any(LocalDateTime.class)))
                .thenReturn(projection);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "test@example.com", null
                )
        );

        try {
            HealthCheckAnalyticsResponseDto result =
                    heathCheckResultsService.getEndpointAnalytics(1L, "24h");

            assertEquals(0L, result.getTotalChecks());
            assertEquals(0L, result.getTotalSuccessfulChecks());
            assertEquals(0L, result.getTotalFailedChecks());
            assertEquals(0.0, result.getUptimePercentage());

        } finally {
            SecurityContextHolder.clearContext();
        }
    }
    @Test
    void testGetEndpointAnalyticsEndpointNotFound() {

        when(endpointRepository.findByIdAndUser_Email(1L, "test@example.com"))
                .thenReturn(Optional.empty());

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "test@example.com", null
                )
        );

        try {
            assertThrows(
                    ResourceNotFoundException.class,
                    () -> heathCheckResultsService.getEndpointAnalytics(1L, "24h")
            );

            verify(healthCheckResultsRepository, never())
                    .getAnalytics(anyLong(), any(LocalDateTime.class));

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void testSuccessfulHealthCheck() throws IOException {

        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);

        server.createContext("/health", exchange -> {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });

        server.start();

        try {
            Endpoint endpoint = new Endpoint();
            endpoint.setId(1L);
            endpoint.setName("Test API");
            endpoint.setUrl(
                    "http://localhost:" + server.getAddress().getPort() + "/health"
            );

            when(healthCheckResultsRepository.save(any(HealthCheckResults.class)))
                    .thenAnswer(invocation -> {
                        HealthCheckResults result = invocation.getArgument(0);
                        result.setId(1L);
                        return result;
                    });

            heathCheckResultsService.performHealthCheckScheduler(endpoint);

            assertEquals(EndpointStatus.UP, endpoint.getStatus());

            verify(healthCheckResultsRepository).save(any(HealthCheckResults.class));
            verify(endpointRepository).save(endpoint);
            verify(incidentService).resolveIncident(endpoint);

            verify(incidentService, never())
                    .createIncidentIfNotExist(any(Endpoint.class), anyString());

        } finally {
            server.stop(0);
        }
    }

    @Test
    void testFailedHealthCheck() throws IOException {

        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);

        server.createContext("/health", exchange -> {
            exchange.sendResponseHeaders(500, -1);
            exchange.close();
        });

        server.start();

        try {
            Endpoint endpoint = new Endpoint();
            endpoint.setId(2L);
            endpoint.setName("Failing API");
            endpoint.setUrl(
                    "http://localhost:" + server.getAddress().getPort() + "/health"
            );

            when(healthCheckResultsRepository.save(any(HealthCheckResults.class)))
                    .thenAnswer(invocation -> {
                        HealthCheckResults result = invocation.getArgument(0);
                        result.setId(2L);
                        return result;
                    });

            heathCheckResultsService.performHealthCheckScheduler(endpoint);

            assertEquals(EndpointStatus.DOWN, endpoint.getStatus());

            verify(healthCheckResultsRepository).save(any(HealthCheckResults.class));
            verify(endpointRepository).save(endpoint);

            verify(incidentService).createIncidentIfNotExist(
                    endpoint, "HTTP error: 500"
            );

            verify(incidentService, never()).resolveIncident(any(Endpoint.class));

        } finally {
            server.stop(0);
        }
    }



}
