package com.apisentinel.api_sentinal.Service;

import com.apisentinel.api_sentinal.Entity.Endpoint;
import com.apisentinel.api_sentinal.Entity.Incident;
import com.apisentinel.api_sentinal.Entity.IncidentStatus;
import com.apisentinel.api_sentinal.Repository.IncidentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class IncidentService {
    private final IncidentRepository incidentRepository;

    public IncidentService( IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    public void createIncidentIfNotExist(Endpoint endpoint,String failureReason){

        Optional<Incident> incident = incidentRepository.findByEndpoint_IdAndStatus(endpoint.getId(),
                IncidentStatus.OPEN);

        if(incident.isPresent()){
            return;
        }

        Incident newIncident = new Incident();
        newIncident.setEndpoint(endpoint);
        newIncident.setStatus(IncidentStatus.OPEN);
        newIncident.setStartedAt(LocalDateTime.now());
        newIncident.setFailureReason(failureReason);

        incidentRepository.save(newIncident);
    }
    public void resolveIncident(Endpoint endpoint){
        Optional<Incident> incident = incidentRepository.findByEndpoint_IdAndStatus(endpoint.getId(),
                IncidentStatus.OPEN);

        if(incident.isPresent()){
            incident.get().setStatus(IncidentStatus.RESOLVED);
            incident.get().setResolvedAt(LocalDateTime.now());

            incidentRepository.save(incident.get());

        }
    }

}
