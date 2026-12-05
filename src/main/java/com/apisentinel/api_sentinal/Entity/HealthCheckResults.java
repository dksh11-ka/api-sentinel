package com.apisentinel.api_sentinal.Entity;


import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class HealthCheckResults {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "endpoint_id")
    private Endpoint endpoint;
    private Integer statusCode;
    private Long responseTime;
    private LocalDateTime checkedOn;
    private boolean success;
    private String failureReason;

    public HealthCheckResults(Long id, Endpoint endpoint, Integer statusCode,
                              Long responseTime, LocalDateTime checkedOn, boolean success,String failureReason) {
        this.id = id;
        this.endpoint = endpoint;
        this.statusCode = statusCode;
        this.responseTime = responseTime;
        this.checkedOn = checkedOn;
        this.success = success;
        this.failureReason = failureReason;
    }

    public HealthCheckResults() {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Endpoint getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(Endpoint endpoint) {
        this.endpoint = endpoint;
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

    public LocalDateTime getCheckedOn(LocalDateTime now) {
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

    public LocalDateTime getCheckedOn() {
        return checkedOn;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
}
