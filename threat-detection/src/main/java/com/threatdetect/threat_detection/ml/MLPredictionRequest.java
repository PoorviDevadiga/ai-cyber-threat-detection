package com.threatdetect.threat_detection.ml;

public class MLPredictionRequest {

    private int failed_attempts;
    private int login_hour;
    private int new_ip;
    private int new_device;
    private int location_changed;
    private double requests_per_minute;

    public MLPredictionRequest(int failedAttempts, int loginHour, int newIp,
                               int newDevice, int locationChanged,
                               double requestsPerMinute) {
        this.failed_attempts = failedAttempts;
        this.login_hour = loginHour;
        this.new_ip = newIp;
        this.new_device = newDevice;
        this.location_changed = locationChanged;
        this.requests_per_minute = requestsPerMinute;
    }

    public int getFailed_attempts() {
        return failed_attempts;
    }

    public int getLogin_hour() {
        return login_hour;
    }

    public int getNew_ip() {
        return new_ip;
    }

    public int getNew_device() {
        return new_device;
    }

    public int getLocation_changed() {
        return location_changed;
    }

    public double getRequests_per_minute() {
        return requests_per_minute;
    }
}