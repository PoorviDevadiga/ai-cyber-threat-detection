package com.threatdetect.threat_detection.ml;

import java.util.List;

public class MLPredictionResponse {

    private String prediction;
    private double suspicious_probability;
    private String model_version;
    private List<ContributingFactor> contributing_factors;

    public String getPrediction() {
        return prediction;
    }

    public void setPrediction(String prediction) {
        this.prediction = prediction;
    }

    public double getSuspicious_probability() {
        return suspicious_probability;
    }

    public void setSuspicious_probability(double suspicious_probability) {
        this.suspicious_probability = suspicious_probability;
    }

    public String getModel_version() {
        return model_version;
    }

    public void setModel_version(String model_version) {
        this.model_version = model_version;
    }

    public List<ContributingFactor> getContributing_factors() {
        return contributing_factors;
    }

    public void setContributing_factors(List<ContributingFactor> contributing_factors) {
        this.contributing_factors = contributing_factors;
    }
}