package com.threatdetect.threat_detection.ml;

public class MLPredictionResponse {

    private String prediction;
    private double suspicious_probability;
    private String model_version;

    public String getPrediction() {
        return prediction;
    }

    public void setPrediction(String prediction) {
        this.prediction = prediction;
    }

    public double getSuspicious_probability() {
        return suspicious_probability;
    }

    public void setSuspicious_probability(double p) {
        this.suspicious_probability = p;
    }

    public String getModel_version() {
        return model_version;
    }

    public void setModel_version(String v) {
        this.model_version = v;
    }
}