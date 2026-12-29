
package com.apisentinel.api_sentinal.Service;

import com.apisentinel.api_sentinal.Dto.IncidentResponseDto;
import com.apisentinel.api_sentinal.Entity.Endpoint;
import com.apisentinel.api_sentinal.Entity.Incident;
import com.apisentinel.api_sentinal.Entity.IncidentStatus;
import com.apisentinel.api_sentinal.Exception.ResourceNotFoundException;
import com.apisentinel.api_sentinal.Repository.EndpointRepository;
import com.apisentinel.api_sentinal.Repository.IncidentRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final EmailService emailService;
    private final EndpointRepository endpointRepository;
    private static final Logger logger =
            LoggerFactory.getLogger(IncidentService.class);

    public IncidentService(EmailService emailService,
                           IncidentRepository incidentRepository,
                           EndpointRepository endpointRepository) {
        this.emailService = emailService;
        this.incidentRepository = incidentRepository;
        this.endpointRepository = endpointRepository;
    }

    public void createIncidentIfNotExist(
            Endpoint endpoint, String failureReason) {

        Optional<Incident> incident =
                incidentRepository.findByEndpoint_IdAndStatus(
                        endpoint.getId(),
                        IncidentStatus.OPEN
                );

        if (incident.isPresent()) {
            return;
        }

        Incident newIncident = new Incident();
        newIncident.setEndpoint(endpoint);
        newIncident.setStatus(IncidentStatus.OPEN);
        newIncident.setStartedAt(LocalDateTime.now());
        newIncident.setFailureReason(failureReason);

        incidentRepository.save(newIncident);
        String ownerEmail = endpointRepository
                .findOwnerEmailByEndpointId(endpoint.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner email not found"));

        try {
            emailService.sendMail(
                    ownerEmail,
                    "API Sentinel - Endpoint Down Alert",
                    "Your endpoint " + endpoint.getName()
                            + " is DOWN.\nReason: " + failureReason
                            + "\nTime: " + newIncident.getStartedAt()
            );
            }catch (Exception e) {

                logger.error("Failed to send downtime alert for endpoint ID: {}",
                        endpoint.getId(), e);
            }
    }


    public void resolveIncident(Endpoint endpoint) {

        Optional<Incident> incident =
                incidentRepository.findByEndpoint_IdAndStatus(
                        endpoint.getId(),
                        IncidentStatus.OPEN
                );

        if (incident.isPresent()) {

            Incident existingIncident = incident.get();

            existingIncident.setStatus(IncidentStatus.RESOLVED);

            LocalDateTime resolvedTime = LocalDateTime.now();
            existingIncident.setResolvedAt(resolvedTime);

            incidentRepository.save(existingIncident);
            String ownerEmail = endpointRepository
                    .findOwnerEmailByEndpointId(endpoint.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner email not found"));
            try {
                emailService.sendMail(
                        ownerEmail,
                        "API Sentinel - Endpoint Recovery Alert",
                        "Your endpoint " + endpoint.getName()
                                + " is UP again."
                                + "\nIncident resolved at: " + resolvedTime
                );
            } catch (Exception e) {
                logger.error("Failed to send recovery alert for endpoint ID: {}",
                        endpoint.getId(), e);
            }
        }
    }
    public List<IncidentResponseDto> getAllIncidentByAuthUser(){
        Authentication authentication  = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        return incidentRepository.findAllByEndpoint_User_Email(email)
                .stream()
                .map(IncidentResponseDto::new)
                .toList();
    }
    public IncidentResponseDto getIncident(Long id) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        Incident incident = incidentRepository
                .findByIdAndEndpoint_User_Email(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Incident not found"));

        return new IncidentResponseDto(incident);
    }
    public List<IncidentResponseDto> getIncidentsByEndpoint(Long endpointId){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        return incidentRepository.findAllByEndpoint_IdAndEndpoint_User_Email(endpointId,username)
                .stream()
                .map(IncidentResponseDto::new)
                .toList();
    }
}
