package com.threatdetect.threat_detection.service;

import com.threatdetect.threat_detection.model.Severity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RiskEngineServiceTest {

    private final RiskEngineService riskEngineService =
            new RiskEngineService();

    @Test
    void calculateFinalRisk_combinesRuleAndModelScores() {
        int result = riskEngineService.calculateFinalRisk(85, 0.94);

        assertEquals(90, result);
    }

    @Test
    void calculateFinalRisk_fallsBackToRuleScore_whenModelConfidenceIsNull() {
        int result = riskEngineService.calculateFinalRisk(70, null);

        assertEquals(70, result);
    }

    @Test
    void calculateFinalRisk_neverExceeds100() {
        int result = riskEngineService.calculateFinalRisk(100, 1.0);

        assertEquals(100, result);
    }

    @Test
    void classifySeverity_returnsHigh_whenRiskIs80OrAbove() {
        assertEquals(
                Severity.HIGH,
                riskEngineService.classifySeverity(80)
        );

        assertEquals(
                Severity.HIGH,
                riskEngineService.classifySeverity(100)
        );
    }

    @Test
    void classifySeverity_returnsMedium_whenRiskIsBetween50And79() {
        assertEquals(
                Severity.MEDIUM,
                riskEngineService.classifySeverity(50)
        );

        assertEquals(
                Severity.MEDIUM,
                riskEngineService.classifySeverity(79)
        );
    }

    @Test
    void classifySeverity_returnsLow_whenRiskIsBelow50() {
        assertEquals(
                Severity.LOW,
                riskEngineService.classifySeverity(0)
        );

        assertEquals(
                Severity.LOW,
                riskEngineService.classifySeverity(49)
        );
    }
}