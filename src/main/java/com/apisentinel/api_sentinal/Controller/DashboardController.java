package com.apisentinel.api_sentinal.Controller;

import com.apisentinel.api_sentinal.Dto.DashboardResponseDto;
import com.apisentinel.api_sentinal.Service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/api/v1/dashboard")
    public ResponseEntity<DashboardResponseDto> getDashboard(){
        return ResponseEntity.ok(dashboardService.getDashboard());
    }
}
