package com.threatdetect.threat_detection.service;

import tools.jackson.databind.ObjectMapper;

import com.threatdetect.threat_detection.ml.ContributingFactor;
import com.threatdetect.threat_detection.model.Alert;
import com.threatdetect.threat_detection.model.Severity;
import com.threatdetect.threat_detection.model.Threat;
import com.threatdetect.threat_detection.repository.AlertRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AlertManagerService {

    private static final int ALERT_THRESHOLD = 50;

    private final RiskEngineService riskEngineService;
    private final AlertRepository alertRepository;
    private final ObjectMapper objectMapper;

    public AlertManagerService(RiskEngineService riskEngineService,
                               AlertRepository alertRepository,
                               ObjectMapper objectMapper) {
        this.riskEngineService = riskEngineService;
        this.alertRepository = alertRepository;
        this.objectMapper = objectMapper;
    }

    public void processThreat(Threat threat,
                              int failedLoginCount,
                              List<ContributingFactor> mlFactors) {

        int finalRisk = riskEngineService.calculateFinalRisk(
                threat.getRiskScore(),
                threat.getModelConfidence());

        if (finalRisk < ALERT_THRESHOLD) {
            return;
        }

        Severity severity = riskEngineService.classifySeverity(finalRisk);

        String description = buildDescription(
                threat,
                finalRisk,
                severity
        );

        String riskBreakdownJson = buildRiskBreakdownJson(
                failedLoginCount,
                threat,
                mlFactors
        );

        Alert alert = new Alert(
                threat.getId(),
                severity,
                description,
                riskBreakdownJson
        );

        alertRepository.save(alert);
    }

    private String buildDescription(
            Threat threat,
            int finalRisk,
            Severity severity) {

        return String.format(
                "%s severity %s detected. Final risk score: %d/100 (rule: %d, model confidence: %s)",
                severity,
                threat.getThreatType(),
                finalRisk,
                threat.getRiskScore(),
                threat.getModelConfidence() != null
                        ? String.format(
                        "%.0f%%",
                        threat.getModelConfidence() * 100
                )
                        : "unavailable"
        );
    }

    private String buildRiskBreakdownJson(
            int failedLoginCount,
            Threat threat,
            List<ContributingFactor> mlFactors) {

        List<Object> breakdown = new ArrayList<>();

        // Rule engine contribution
        if (threat.getRiskScore() > 0) {

            breakdown.add(
                    new RuleFactorEntry(
                            "failed_login_count",
                            failedLoginCount,
                            "rule_engine",
                            threat.getRiskScore() >= 80
                                    ? "HIGH"
                                    : "MEDIUM"
                    )
            );
        }

        // ML model contributions
        if (mlFactors != null) {
            breakdown.addAll(mlFactors);
        }

        try {
            return objectMapper.writeValueAsString(breakdown);
        } catch (Exception e) {
            return "[]";
        }
    }

    private record RuleFactorEntry(
            String feature,
            double value,
            String source,
            String impact
    ) {}
}