package com.apisentinel.api_sentinal.Dto;


public class HealthCheckAnalyticsResponseDto {
    private Long endpointId;
    private Long totalChecks;
    private Long totalSuccessfulChecks;
    private Long totalFailedChecks;
    private Double uptimePercentage;
    private Double averageResponseTime;

    public HealthCheckAnalyticsResponseDto(
            Long endpointId,
            Long totalChecks,
            Long totalSuccessfulChecks,
            Long totalFailedChecks,
            Double uptimePercentage,
            Double averageResponseTime) {

        this.endpointId = endpointId;
        this.totalChecks = totalChecks;
        this.totalSuccessfulChecks = totalSuccessfulChecks;
        this.totalFailedChecks = totalFailedChecks;
        this.uptimePercentage = uptimePercentage;
        this.averageResponseTime = averageResponseTime;
    }
    public Double getAverageResponseTime() {
        return averageResponseTime;
    }

    public void setAverageResponseTime(Double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }

    public Long getEndpointId() {
        return endpointId;
    }

    public void setEndpointId(Long endpointId) {
        this.endpointId = endpointId;
    }

    public Long getTotalChecks() {
        return totalChecks;
    }

    public void setTotalChecks(Long totalChecks) {
        this.totalChecks = totalChecks;
    }

    public Long getTotalFailedChecks() {
        return totalFailedChecks;
    }

    public void setTotalFailedChecks(Long totalFailedChecks) {
        this.totalFailedChecks = totalFailedChecks;
    }

    public Long getTotalSuccessfulChecks() {
        return totalSuccessfulChecks;
    }

    public void setTotalSuccessfulChecks(Long totalSuccessfulChecks) {
        this.totalSuccessfulChecks = totalSuccessfulChecks;
    }

    public Double getUptimePercentage() {
        return uptimePercentage;
    }

    public void setUptimePercentage(Double uptimePercentage) {
        this.uptimePercentage = uptimePercentage;
    }
}
