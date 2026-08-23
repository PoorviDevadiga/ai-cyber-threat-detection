package com.threatdetect.threat_detection.service;

import com.threatdetect.threat_detection.ml.MLClientService;
import com.threatdetect.threat_detection.ml.MLPredictionRequest;
import com.threatdetect.threat_detection.ml.MLPredictionResponse;
import com.threatdetect.threat_detection.model.EventType;
import com.threatdetect.threat_detection.model.SecurityEvent;
import com.threatdetect.threat_detection.model.Threat;
import com.threatdetect.threat_detection.model.ThreatType;
import com.threatdetect.threat_detection.repository.SecurityEventRepository;
import com.threatdetect.threat_detection.repository.ThreatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RuleEngineService {

    private static final int FAILED_LOGIN_THRESHOLD = 5;
    private static final int WINDOW_MINUTES = 10;

    private final SecurityEventRepository securityEventRepository;
    private final ThreatRepository threatRepository;
    private final FeatureExtractionService featureExtractionService;
    private final MLClientService mlClientService;
    private final AlertManagerService alertManagerService;

    public RuleEngineService(SecurityEventRepository securityEventRepository,
                             ThreatRepository threatRepository,
                             FeatureExtractionService featureExtractionService,
                             MLClientService mlClientService,
                             AlertManagerService alertManagerService) {
        this.securityEventRepository = securityEventRepository;
        this.threatRepository = threatRepository;
        this.featureExtractionService = featureExtractionService;
        this.mlClientService = mlClientService;
        this.alertManagerService = alertManagerService;
    }

    public void evaluateLoginFailure(SecurityEvent event) {
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(WINDOW_MINUTES);

        List<SecurityEvent> recentFailures = securityEventRepository
                .findByUsernameAndEventTypeAndTimestampAfter(
                        event.getUsername(), EventType.LOGIN_FAILED, windowStart);

        int failureCount = recentFailures.size();
        boolean ruleTriggered = failureCount >= FAILED_LOGIN_THRESHOLD;

        MLPredictionRequest features = featureExtractionService.extractFeatures(event);
        Optional<MLPredictionResponse> mlResult = mlClientService.getPrediction(features);

        if (!ruleTriggered && mlResult.isEmpty()) {
            return;
        }

        int ruleScore = ruleTriggered ? calculateRiskScore(failureCount) : 0;

        Double modelConfidence = mlResult
                .map(MLPredictionResponse::getSuspicious_probability)
                .orElse(null);

        boolean mlFlagged = mlResult
                .map(r -> r.getSuspicious_probability() >= 0.7)
                .orElse(false);

        if (ruleTriggered || mlFlagged) {
            Threat threat = new Threat(
                    event.getId(),
                    ThreatType.BRUTE_FORCE,
                    ruleScore,
                    modelConfidence
            );

            Threat savedThreat = threatRepository.save(threat);

            alertManagerService.processThreat(
                    savedThreat,
                    failureCount,
                    mlResult.map(MLPredictionResponse::getContributing_factors).orElse(null)
            );
        }
    }

    private int calculateRiskScore(int failureCount) {
        int score = 50 + (failureCount - FAILED_LOGIN_THRESHOLD) * 10;
        return Math.min(score, 100);
    }
}