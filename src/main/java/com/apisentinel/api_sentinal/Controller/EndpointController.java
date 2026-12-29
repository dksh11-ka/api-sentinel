
package com.apisentinel.api_sentinal.Controller;

import com.apisentinel.api_sentinal.Dto.EndpointRequestDto;
import com.apisentinel.api_sentinal.Dto.EndpointResponseDto;
import com.apisentinel.api_sentinal.Dto.HealthCheckAnalyticsResponseDto;
import com.apisentinel.api_sentinal.Dto.IncidentResponseDto;
import com.apisentinel.api_sentinal.Service.EndpointService;
import com.apisentinel.api_sentinal.Service.HeathCheckResultsService;
import com.apisentinel.api_sentinal.Service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class EndpointController {

    private final EndpointService endpointService;
    private final HeathCheckResultsService heathCheckResultsService;
    private final IncidentService incidentService;

    public EndpointController(EndpointService endpointService,
                              HeathCheckResultsService heathCheckResultsService,
                              IncidentService incidentService) {
        this.endpointService = endpointService;
        this.heathCheckResultsService = heathCheckResultsService;
        this.incidentService = incidentService;
    }

    @PostMapping("/api/v1/endpoints")
    public ResponseEntity<EndpointResponseDto> createEndpoint(
            @Valid @RequestBody EndpointRequestDto endpointRequestDto) {

        EndpointResponseDto endpoint =
                endpointService.createEndpoint(endpointRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(endpoint);
    }

    @GetMapping("/api/v1/endpoints/{id}")
    public ResponseEntity<EndpointResponseDto> getEndpointById(
            @PathVariable Long id) {

        Optional<EndpointResponseDto> endpoint =
                endpointService.getEndpointById(id);

        if (endpoint.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(endpoint.get());
    }

    @PutMapping("/api/v1/endpoints/{id}")
    public ResponseEntity<EndpointResponseDto> updateEndpoint(
            @PathVariable Long id,
            @Valid @RequestBody EndpointRequestDto endpointRequestDto) {

        Optional<EndpointResponseDto> endpoint =
                endpointService.updateEndpoint(endpointRequestDto, id);

        if (endpoint.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(endpoint.get());
    }

    @DeleteMapping("/api/v1/endpoints/{id}")
    public ResponseEntity<Void> deleteEndpoint(@PathVariable Long id) {

        boolean deleted = endpointService.deleteEndpointById(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/v1/endpoints")
    public ResponseEntity<List<EndpointResponseDto>> getAllEndpoints() {

        List<EndpointResponseDto> endpointList =
                endpointService.getAllEndpoint();

        return ResponseEntity.ok(endpointList);
    }

    @PatchMapping("/api/v1/endpoints/{id}/disable")
    public ResponseEntity<EndpointResponseDto> disableEndpoints(
            @PathVariable Long id) {

        Optional<EndpointResponseDto> endpoint =
                endpointService.disableEndpoints(id);

        if (endpoint.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(endpoint.get());
    }

    @PatchMapping("/api/v1/endpoints/{id}/enable")
    public ResponseEntity<EndpointResponseDto> enableEndpoints(
            @PathVariable Long id) {

        Optional<EndpointResponseDto> endpoint =
                endpointService.enableEndpoints(id);

        if (endpoint.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(endpoint.get());
    }
    @GetMapping("/api/v1/endpoints/{id}/analytics")
    public ResponseEntity<HealthCheckAnalyticsResponseDto> getEndpointAnalytics(
            @PathVariable Long id,
            @RequestParam(defaultValue = "24h") String period) {

        HealthCheckAnalyticsResponseDto analytics =
                heathCheckResultsService.getEndpointAnalytics(id, period);

        return ResponseEntity.ok(analytics);
    }
    @GetMapping("/api/v1/endpoints/{id}/incidents")
    public ResponseEntity<List<IncidentResponseDto>> findAllIncidentByEndpoint(@PathVariable Long id){
        List<IncidentResponseDto> list = incidentService.getIncidentsByEndpoint(id);

        return ResponseEntity.ok(list);
    }
}
