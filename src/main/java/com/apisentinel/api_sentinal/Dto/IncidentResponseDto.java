package com.apisentinel.api_sentinal.Dto;

import com.apisentinel.api_sentinal.Entity.Incident;
import com.apisentinel.api_sentinal.Entity.IncidentStatus;

import java.time.LocalDateTime;

public class IncidentResponseDto {
    private Long id;
    private Long endpointId;
    private String endpointName;
    private LocalDateTime startedAt;
    private LocalDateTime resolvedAt;
    private IncidentStatus status;
    private String failureReason;

    public IncidentResponseDto(Incident incident) {
        this.id = incident.getId();
        this.endpointId = incident.getEndpoint().getId();
        this.endpointName = incident.getEndpoint().getName();
        this.startedAt = incident.getStartedAt();
        this.resolvedAt = incident.getResolvedAt();
        this.status = incident.getStatus();
        this.failureReason = incident.getFailureReason();
    }

    public Long getEndpointId() {
        return endpointId;
    }

    public void setEndpointId(Long endpointId) {
        this.endpointId = endpointId;
    }

    public String getEndpointName() {
        return endpointName;
    }

    public void setEndpointName(String endpointName) {
        this.endpointName = endpointName;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }
}
