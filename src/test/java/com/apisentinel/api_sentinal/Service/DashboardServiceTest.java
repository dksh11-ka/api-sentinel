
package com.apisentinel.api_sentinal.Service;

import com.apisentinel.api_sentinal.Dto.DashboardResponseDto;
import com.apisentinel.api_sentinal.Entity.EndpointStatus;
import com.apisentinel.api_sentinal.Entity.IncidentStatus;
import com.apisentinel.api_sentinal.Repository.EndpointRepository;
import com.apisentinel.api_sentinal.Repository.HealthCheckResultsRepository;
import com.apisentinel.api_sentinal.Repository.IncidentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private EndpointRepository endpointRepository;

    @Mock
    private HealthCheckResultsRepository healthCheckResultsRepository;

    @Mock
    private IncidentRepository incidentRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void testGetDashboard() {

        String email = "test@example.com";

        when(endpointRepository.countByUser_Email(email))
                .thenReturn(10L);

        when(endpointRepository.countByUser_EmailAndStatus(email, EndpointStatus.UP))
                .thenReturn(6L);

        when(endpointRepository.countByUser_EmailAndStatus(email, EndpointStatus.DOWN))
                .thenReturn(2L);

        when(endpointRepository.countByUser_EmailAndIsActive(email, true))
                .thenReturn(8L);

        when(incidentRepository.countByEndpoint_User_EmailAndStatus(
                email, IncidentStatus.OPEN))
                .thenReturn(3L);

        when(healthCheckResultsRepository.countByEndpoint_User_Email(email))
                .thenReturn(100L);

        when(healthCheckResultsRepository.countByEndpoint_User_EmailAndSuccess(
                email, true))
                .thenReturn(95L);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, null)
        );

        try {
            DashboardResponseDto result = dashboardService.getDashboard();

            assertEquals(10L, result.getTotalEndpoints());
            assertEquals(6L, result.getUpEndpoints());
            assertEquals(2L, result.getDownEndpoints());
            assertEquals(8L, result.getMonitoredEndpoints());
            assertEquals(3L, result.getOpenIncidents());
            assertEquals(95.0, result.getOverallUptime());

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void testGetDashboardWithZeroChecks() {

        String email = "test@example.com";

        when(endpointRepository.countByUser_Email(email)).thenReturn(0L);
        when(endpointRepository.countByUser_EmailAndStatus(email, EndpointStatus.UP))
                .thenReturn(0L);
        when(endpointRepository.countByUser_EmailAndStatus(email, EndpointStatus.DOWN))
                .thenReturn(0L);
        when(endpointRepository.countByUser_EmailAndIsActive(email, true))
                .thenReturn(0L);

        when(incidentRepository.countByEndpoint_User_EmailAndStatus(
                email, IncidentStatus.OPEN))
                .thenReturn(0L);

        when(healthCheckResultsRepository.countByEndpoint_User_Email(email))
                .thenReturn(0L);

        when(healthCheckResultsRepository.countByEndpoint_User_EmailAndSuccess(
                email, true))
                .thenReturn(0L);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, null)
        );

        try {
            DashboardResponseDto result = dashboardService.getDashboard();

            assertEquals(0.0, result.getOverallUptime());
            assertEquals(0L, result.getTotalEndpoints());

        } finally {
            SecurityContextHolder.clearContext();
        }
    }


}
