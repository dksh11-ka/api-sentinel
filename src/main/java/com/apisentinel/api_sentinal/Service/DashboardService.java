package com.apisentinel.api_sentinal.Service;

import com.apisentinel.api_sentinal.Dto.DashboardResponseDto;
import com.apisentinel.api_sentinal.Entity.EndpointStatus;
import com.apisentinel.api_sentinal.Entity.IncidentStatus;
import com.apisentinel.api_sentinal.Repository.EndpointRepository;
import com.apisentinel.api_sentinal.Repository.HealthCheckResultsRepository;
import com.apisentinel.api_sentinal.Repository.IncidentRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
    private final EndpointRepository endpointRepository;
    private final HealthCheckResultsRepository healthCheckResultsRepository;
    private final IncidentRepository incidentRepository;

    public DashboardService(EndpointRepository endpointRepository,
                            HealthCheckResultsRepository healthCheckResultsRepository,
                            IncidentRepository incidentRepository) {
        this.endpointRepository = endpointRepository;
        this.healthCheckResultsRepository = healthCheckResultsRepository;
        this.incidentRepository = incidentRepository;
    }
    public DashboardResponseDto getDashboard(){
        DashboardResponseDto dashboardResponseDto = new DashboardResponseDto();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        dashboardResponseDto.setTotalEndpoints(endpointRepository.countByUser_Email(email));
        dashboardResponseDto.setUpEndpoints(endpointRepository.countByUser_EmailAndStatus(email,
        EndpointStatus.UP));
        dashboardResponseDto.setDownEndpoints(endpointRepository.countByUser_EmailAndStatus(email
        , EndpointStatus.DOWN));
        dashboardResponseDto.setMonitoredEndpoints(endpointRepository.countByUser_EmailAndIsActive(email,
                true));
        dashboardResponseDto.setOpenIncidents(incidentRepository.countByEndpoint_User_EmailAndStatus(
                email,
                IncidentStatus.OPEN));
        Long totalChecks = healthCheckResultsRepository.countByEndpoint_User_Email(email);
        Long successChecks = healthCheckResultsRepository.countByEndpoint_User_EmailAndSuccess(email
        ,true);

        Double uptime = 0.0;
        if(totalChecks>0){
            uptime = (successChecks * 100.0) / totalChecks;

        }

        dashboardResponseDto.setOverallUptime(uptime);

        return dashboardResponseDto;

    }
}
