
package com.apisentinel.api_sentinal.Controller;

import com.apisentinel.api_sentinal.Dto.EndpointRequestDto;
import com.apisentinel.api_sentinal.Dto.EndpointResponseDto;
import com.apisentinel.api_sentinal.Dto.HealthCheckAnalyticsResponseDto;
import com.apisentinel.api_sentinal.Service.EndpointService;
import com.apisentinel.api_sentinal.Service.HeathCheckResultsService;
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

    public EndpointController(EndpointService endpointService, HeathCheckResultsService heathCheckResultsService) {
        this.endpointService = endpointService;
        this.heathCheckResultsService = heathCheckResultsService;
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
}
