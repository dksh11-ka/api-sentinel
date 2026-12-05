package com.apisentinel.api_sentinal.Controller;

import com.apisentinel.api_sentinal.Dto.HealthCheckResultResponseDto;
import com.apisentinel.api_sentinal.Service.HeathCheckResultsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/endpoints")
public class HealthCheckController {

    private final HeathCheckResultsService heathCheckResultsService;

    public HealthCheckController(HeathCheckResultsService heathCheckResultsService) {
        this.heathCheckResultsService = heathCheckResultsService;
    }

    @PostMapping("/{id}/check")
    public ResponseEntity<HealthCheckResultResponseDto> performhealthChecks(@PathVariable  Long id){
        HealthCheckResultResponseDto healthCheckResultsDto = heathCheckResultsService.performHealthChecks(id);
        return  ResponseEntity.ok(healthCheckResultsDto);
    }
    @GetMapping("/{id}/checks")
    public ResponseEntity<List<HealthCheckResultResponseDto>> findByid(@PathVariable Long id) {
        List<HealthCheckResultResponseDto> listDto = heathCheckResultsService.findHistory(id);

        return ResponseEntity.ok(listDto);

    }

}
