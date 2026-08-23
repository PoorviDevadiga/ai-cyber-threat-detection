package com.threatdetect.threat_detection.service;

import com.threatdetect.threat_detection.model.Alert;
import com.threatdetect.threat_detection.model.Severity;
import com.threatdetect.threat_detection.model.Threat;
import com.threatdetect.threat_detection.repository.AlertRepository;
import org.springframework.stereotype.Service;

@Service
public class AlertManagerService {

    private static final int ALERT_THRESHOLD = 50;

    private final RiskEngineService riskEngineService;
    private final AlertRepository alertRepository;

    public AlertManagerService(RiskEngineService riskEngineService,
                               AlertRepository alertRepository) {
        this.riskEngineService = riskEngineService;
        this.alertRepository = alertRepository;
    }

    public void processThreat(Threat threat) {
        int finalRisk = riskEngineService.calculateFinalRisk(
                threat.getRiskScore(), threat.getModelConfidence());

        if (finalRisk < ALERT_THRESHOLD) {
            return;
        }

        Severity severity = riskEngineService.classifySeverity(finalRisk);

        String description = buildDescription(threat, finalRisk, severity);

        Alert alert = new Alert(threat.getId(), severity, description);
        alertRepository.save(alert);
    }

    private String buildDescription(Threat threat, int finalRisk, Severity severity) {
        return String.format(
                "%s severity %s detected. Final risk score: %d/100 (rule: %d, model confidence: %s)",
                severity,
                threat.getThreatType(),
                finalRisk,
                threat.getRiskScore(),
                threat.getModelConfidence() != null
                        ? String.format("%.0f%%", threat.getModelConfidence() * 100)
                        : "unavailable"
        );
    }
}