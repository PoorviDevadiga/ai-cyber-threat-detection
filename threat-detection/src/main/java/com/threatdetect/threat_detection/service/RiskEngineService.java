package com.threatdetect.threat_detection.service;

import com.threatdetect.threat_detection.model.Severity;
import org.springframework.stereotype.Service;

@Service
public class RiskEngineService {

    // Weights: how much each signal contributes to the final risk score.
    private static final double RULE_WEIGHT = 0.5;
    private static final double MODEL_WEIGHT = 0.5;

    /**
     * Combines the deterministic rule score (0-100) and the ML model's
     * suspicious_probability (0.0-1.0) into a single 0-100 risk score.
     */
    public int calculateFinalRisk(int ruleScore, Double modelConfidence) {
        if (modelConfidence == null) {
            // ML unavailable — fall back to the rule score alone
            return ruleScore;
        }

        int modelScoreScaled = (int) Math.round(modelConfidence * 100);

        double combined = (ruleScore * RULE_WEIGHT)
                + (modelScoreScaled * MODEL_WEIGHT);

        return (int) Math.min(Math.round(combined), 100);
    }

    public Severity classifySeverity(int finalRisk) {
        if (finalRisk >= 80) {
            return Severity.HIGH;
        } else if (finalRisk >= 50) {
            return Severity.MEDIUM;
        } else {
            return Severity.LOW;
        }
    }
}