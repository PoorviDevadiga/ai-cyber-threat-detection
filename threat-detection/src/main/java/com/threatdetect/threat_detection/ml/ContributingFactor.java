package com.threatdetect.threat_detection.ml;

public class ContributingFactor {

    private String feature;
    private double value;
    private double modelImportance;
    private double contribution;
    private String impact;

    public String getFeature() {
        return feature;
    }

    public void setFeature(String feature) {
        this.feature = feature;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public double getModelImportance() {
        return modelImportance;
    }

    public void setModelImportance(double modelImportance) {
        this.modelImportance = modelImportance;
    }

    public double getContribution() {
        return contribution;
    }

    public void setContribution(double contribution) {
        this.contribution = contribution;
    }

    public String getImpact() {
        return impact;
    }

    public void setImpact(String impact) {
        this.impact = impact;
    }
}