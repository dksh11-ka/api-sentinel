package com.apisentinel.api_sentinal.Service;
import com.apisentinel.api_sentinal.Entity.Endpoint;
import com.apisentinel.api_sentinal.Entity.Incident;
import com.apisentinel.api_sentinal.Entity.IncidentStatus;
import com.apisentinel.api_sentinal.Repository.IncidentRepository;
import com.apisentinel.api_sentinal.Repository.EndpointRepository;
import com.apisentinel.api_sentinal.Service.EmailService;
import com.apisentinel.api_sentinal.Service.IncidentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private EndpointRepository endpointRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private IncidentService incidentService;
    @Test
    void testCreateIncidentIfNotExist() {

        Endpoint endpoint = new Endpoint();
        endpoint.setId(1L);
        endpoint.setName("Test API");
        endpoint.setUrl("https://example.com");

        when(endpointRepository.findOwnerEmailByEndpointId(1L))
                .thenReturn(Optional.of("test@example.com"));

        incidentService.createIncidentIfNotExist(endpoint, "Connection timeout");

        verify(incidentRepository).save(any(Incident.class));

        verify(emailService).sendMail(
                eq("test@example.com"),
                eq("API Sentinel - Endpoint Down Alert"),
                anyString()
        );
    }
    @Test
    void testCreateIncidentIfAlreadyOpen() {

        Endpoint endpoint = new Endpoint();
        endpoint.setId(1L);
        endpoint.setName("Test API");

        Incident existingIncident = new Incident();

        when(incidentRepository.findByEndpoint_IdAndStatus(
                1L, IncidentStatus.OPEN
        )).thenReturn(Optional.of(existingIncident));

        incidentService.createIncidentIfNotExist(endpoint, "Connection timeout");

        verify(incidentRepository, never()).save(any(Incident.class));
        verify(emailService, never()).sendMail(anyString(), anyString(), anyString());
    }
    @Test
    void testResolveIncident() {

        Endpoint endpoint = new Endpoint();
        endpoint.setId(1L);
        endpoint.setName("Test API");

        Incident existingIncident = new Incident();
        existingIncident.setEndpoint(endpoint);
        existingIncident.setStatus(IncidentStatus.OPEN);

        when(incidentRepository.findByEndpoint_IdAndStatus(
                1L, IncidentStatus.OPEN
        )).thenReturn(Optional.of(existingIncident));

        when(endpointRepository.findOwnerEmailByEndpointId(1L))
                .thenReturn(Optional.of("test@example.com"));

        incidentService.resolveIncident(endpoint);

        verify(incidentRepository).save(existingIncident);

        assertEquals(IncidentStatus.RESOLVED, existingIncident.getStatus());
        assertNotNull(existingIncident.getResolvedAt());

        verify(emailService).sendMail(
                eq("test@example.com"),
                eq("API Sentinel - Endpoint Recovery Alert"),
                anyString()
        );
    }
}