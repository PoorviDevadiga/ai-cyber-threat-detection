package com.threatdetect.threat_detection.dto;

import com.threatdetect.threat_detection.model.Alert;

import java.util.List;

public class DashboardSummary {

    private long totalEvents;
    private long totalThreats;
    private long totalAlerts;
    private long highSeverityCount;
    private long mediumSeverityCount;
    private long lowSeverityCount;
    private List<Alert> recentAlerts;

    public DashboardSummary(long totalEvents, long totalThreats, long totalAlerts,
                            long highSeverityCount, long mediumSeverityCount,
                            long lowSeverityCount, List<Alert> recentAlerts) {
        this.totalEvents = totalEvents;
        this.totalThreats = totalThreats;
        this.totalAlerts = totalAlerts;
        this.highSeverityCount = highSeverityCount;
        this.mediumSeverityCount = mediumSeverityCount;
        this.lowSeverityCount = lowSeverityCount;
        this.recentAlerts = recentAlerts;
    }

    public long getTotalEvents() {
        return totalEvents;
    }

    public long getTotalThreats() {
        return totalThreats;
    }

    public long getTotalAlerts() {
        return totalAlerts;
    }

    public long getHighSeverityCount() {
        return highSeverityCount;
    }

    public long getMediumSeverityCount() {
        return mediumSeverityCount;
    }

    public long getLowSeverityCount() {
        return lowSeverityCount;
    }

    public List<Alert> getRecentAlerts() {
        return recentAlerts;
    }
}