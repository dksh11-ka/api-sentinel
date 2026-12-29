
package com.apisentinel.api_sentinal.Dto;

public class DashboardResponseDto {

    private Long totalEndpoints;
    private Long upEndpoints;
    private Long downEndpoints;
    private Long monitoredEndpoints;
    private Long openIncidents;
    private Double overallUptime;

    public Long getTotalEndpoints() {
        return totalEndpoints;
    }

    public void setTotalEndpoints(Long totalEndpoints) {
        this.totalEndpoints = totalEndpoints;
    }

    public Long getUpEndpoints() {
        return upEndpoints;
    }

    public void setUpEndpoints(Long upEndpoints) {
        this.upEndpoints = upEndpoints;
    }

    public Long getDownEndpoints() {
        return downEndpoints;
    }

    public void setDownEndpoints(Long downEndpoints) {
        this.downEndpoints = downEndpoints;
    }

    public Long getMonitoredEndpoints() {
        return monitoredEndpoints;
    }

    public void setMonitoredEndpoints(Long monitoredEndpoints) {
        this.monitoredEndpoints = monitoredEndpoints;
    }

    public Long getOpenIncidents() {
        return openIncidents;
    }

    public void setOpenIncidents(Long openIncidents) {
        this.openIncidents = openIncidents;
    }

    public Double getOverallUptime() {
        return overallUptime;
    }

    public void setOverallUptime(Double overallUptime) {
        this.overallUptime = overallUptime;
    }
}
