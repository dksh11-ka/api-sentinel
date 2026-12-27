package com.apisentinel.api_sentinal.Repository;

public interface HealthCheckAnalyticsProjection {
    Long getTotalChecks();
    Long getSuccessfulChecks();
    Long getFailedChecks();
    Double getAverageResponseTime();
}
