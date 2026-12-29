package com.apisentinel.api_sentinal.Controller;

import com.apisentinel.api_sentinal.Dto.IncidentResponseDto;
import com.apisentinel.api_sentinal.Entity.Incident;
import com.apisentinel.api_sentinal.Service.IncidentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {
    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }
    @GetMapping
    public ResponseEntity<List<IncidentResponseDto>> getAllIncident(){
        return ResponseEntity.ok(
                incidentService.getAllIncidentByAuthUser()
        );
    }
    @GetMapping("/{id}")
    public ResponseEntity<IncidentResponseDto> getIncident(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                incidentService.getIncident(id)
        );
    }

}
