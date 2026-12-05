
package com.apisentinel.api_sentinal.Dto;

import com.apisentinel.api_sentinal.Entity.Endpoint;
import com.apisentinel.api_sentinal.Entity.HealthCheckResults;

import java.time.LocalDateTime;

public class HealthCheckResultResponseDto {

    private Long id;
    private Long endpointId;
    private Integer statusCode;
    private Long responseTime;
    private LocalDateTime checkedOn;
    private boolean success;
    private String failureReason;

    public HealthCheckResultResponseDto(Long id, Long endpointId, Integer statusCode,
                                        Long responseTime, LocalDateTime checkedOn,
                                        boolean success, String failureReason) {
        this.id = id;
        this.endpointId = endpointId;
        this.statusCode = statusCode;
        this.responseTime = responseTime;
        this.checkedOn = checkedOn;
        this.success = success;
        this.failureReason = failureReason;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEndpointId() {
        return endpointId;
    }

    public void setEndpointId(Long endpointId) {
        this.endpointId = endpointId;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public Long getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Long responseTime) {
        this.responseTime = responseTime;
    }

    public LocalDateTime getCheckedOn() {
        return checkedOn;
    }

    public void setCheckedOn(LocalDateTime checkedOn) {
        this.checkedOn = checkedOn;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }


}
