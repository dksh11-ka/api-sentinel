
package com.apisentinel.api_sentinal.Service;

import com.apisentinel.api_sentinal.Dto.HealthCheckAnalyticsResponseDto;
import com.apisentinel.api_sentinal.Dto.HealthCheckResultResponseDto;
import com.apisentinel.api_sentinal.Entity.Endpoint;
import com.apisentinel.api_sentinal.Entity.EndpointStatus;
import com.apisentinel.api_sentinal.Entity.HealthCheckResults;
import com.apisentinel.api_sentinal.Exception.ResourceNotFoundException;
import com.apisentinel.api_sentinal.Repository.EndpointRepository;
import com.apisentinel.api_sentinal.Repository.HealthCheckAnalyticsProjection;
import com.apisentinel.api_sentinal.Repository.HealthCheckResultsRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
public class HeathCheckResultsService {

    private final EndpointRepository endpointRepository;
    private final HealthCheckResultsRepository healthCheckResultsRepository;
    private final IncidentService incidentService;



    public HeathCheckResultsService(EndpointRepository endpointRepository,
                                    HealthCheckResultsRepository healthCheckResultsRepository,
                                    IncidentService incidentService) {
        this.endpointRepository = endpointRepository;
        this.healthCheckResultsRepository = healthCheckResultsRepository;
        this.incidentService = incidentService;
    }

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private HttpRequest createRequest(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
    }

    private HttpResponse<Void> sendRequest(HttpRequest httpRequest)
            throws IOException, InterruptedException {

        return httpClient.send(
                httpRequest,
                HttpResponse.BodyHandlers.discarding()
        );
    }


    public HealthCheckResultResponseDto performHealthChecks(Long id) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        Endpoint endpoint = endpointRepository.findByIdAndUser_Email(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Endpoint not found"));

        return executeHealthCheck(endpoint);
    }
    public List<HealthCheckResultResponseDto> findHistory(Long endpointId) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        if (endpointRepository.findByIdAndUser_Email(endpointId, email).isEmpty()) {
            throw new ResourceNotFoundException("Endpoint not found");
        }

        List<HealthCheckResults> list =
                healthCheckResultsRepository
                        .findByEndpoint_IdAndEndpoint_User_Email(endpointId, email);

        List<HealthCheckResultResponseDto> listDto = new ArrayList<>();

        for (int i = 0; i < list.size(); i++) {
            listDto.add(mapHeathCheckResultEntityToDto(list.get(i)));
        }

        return listDto;
    }
    public HealthCheckResultResponseDto mapHeathCheckResultEntityToDto(HealthCheckResults healthCheckResults
    ){
        HealthCheckResultResponseDto healthCheckResultResponseDto = new HealthCheckResultResponseDto(
                healthCheckResults.getId(),
                healthCheckResults.getEndpoint().getId(),
                healthCheckResults.getStatusCode(),
                healthCheckResults.getResponseTime(),
                healthCheckResults.getCheckedOn(),
                healthCheckResults.isSuccess(),
                healthCheckResults.getFailureReason());

        return healthCheckResultResponseDto;
    }
    private HealthCheckResultResponseDto executeHealthCheck(Endpoint endpoint) {

        HttpRequest httpRequest = createRequest(endpoint.getUrl());

        long startTime = System.nanoTime();

        Integer statusCode = null;
        long responseTime;
        boolean success = false;
        String failureReason = null;

        try {
            HttpResponse<Void> httpResponse = sendRequest(httpRequest);

            statusCode = httpResponse.statusCode();
            success = statusCode >= 200 && statusCode <= 299;
            endpoint.setStatus(success? EndpointStatus.UP : EndpointStatus.DOWN);

            if (!success) {
                failureReason = "HTTP error: " + statusCode;
            }


        } catch (IOException e) {
            endpoint.setStatus(EndpointStatus.DOWN);
            failureReason = e.getMessage() != null
                    ? e.getMessage()
                    : "Unable to connect to endpoint";

        } catch (InterruptedException e) {
            endpoint.setStatus(EndpointStatus.DOWN);
            Thread.currentThread().interrupt();
            failureReason = "Health check interrupted";
        }
        if (!success) {
            incidentService.createIncidentIfNotExist(endpoint, failureReason);

        }else{
            incidentService.resolveIncident(endpoint);
        }

        long endTime = System.nanoTime();
        responseTime = (endTime - startTime) / 1_000_000;

        HealthCheckResults result = new HealthCheckResults();

        result.setStatusCode(statusCode);
        result.setResponseTime(responseTime);
        result.setSuccess(success);
        result.setFailureReason(failureReason);
        result.setEndpoint(endpoint);
        result.setCheckedOn(LocalDateTime.now());


        HealthCheckResults heath = healthCheckResultsRepository.save(result);

        endpointRepository.save(endpoint);

        return mapHeathCheckResultEntityToDto(heath);
    }
    public void performHealthCheckScheduler(Endpoint endpoint){
        executeHealthCheck(endpoint);
    }
    public HealthCheckAnalyticsResponseDto getEndpointAnalytics(
            Long endpointId, String period) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        Endpoint endpoint = endpointRepository
                .findByIdAndUser_Email(endpointId, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Endpoint not found"));

        LocalDateTime startTime;

        if ("24h".equals(period)) {
            startTime = LocalDateTime.now().minusHours(24);
        } else if ("7d".equals(period)) {
            startTime = LocalDateTime.now().minusDays(7);
        } else if ("30d".equals(period)) {
            startTime = LocalDateTime.now().minusDays(30);
        } else {
            throw new IllegalArgumentException("Invalid analytics period");
        }

        HealthCheckAnalyticsProjection analytics =
                healthCheckResultsRepository.getAnalytics(endpointId, startTime);

        Long totalChecks = analytics.getTotalChecks();
        Long successfulChecks = analytics.getSuccessfulChecks();
        Long failedChecks = analytics.getFailedChecks();

        Double uptimePercentage = totalChecks == 0
                ? 0.0
                : (successfulChecks * 100.0) / totalChecks;

        Double averageResponseTime = analytics.getAverageResponseTime();

        return new HealthCheckAnalyticsResponseDto(
                endpointId,
                totalChecks,
                successfulChecks,
                failedChecks,
                uptimePercentage,
                averageResponseTime
        );
    }

}
