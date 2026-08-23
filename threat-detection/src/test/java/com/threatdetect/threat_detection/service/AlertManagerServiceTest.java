package com.threatdetect.threat_detection.service;

import com.threatdetect.threat_detection.model.*;
import com.threatdetect.threat_detection.repository.AlertRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AlertManagerServiceTest {

    @Mock
    private AlertRepository alertRepository;

    private final RiskEngineService riskEngineService =
            new RiskEngineService();

    @Test
    void processThreat_savesAlert_whenRiskIsAboveThreshold() {

        AlertManagerService alertManagerService =
                new AlertManagerService(
                        riskEngineService,
                        alertRepository,
                        new ObjectMapper()
                );

        Threat threat =
                new Threat(
                        1L,
                        ThreatType.BRUTE_FORCE,
                        85,
                        0.94
                );

        threat.getClass();

        alertManagerService.processThreat(
                threat,
                6,
                null
        );

        verify(alertRepository, times(1))
                .save(any(Alert.class));
    }

    @Test
    void processThreat_doesNotSaveAlert_whenRiskIsBelowThreshold() {

        AlertManagerService alertManagerService =
                new AlertManagerService(
                        riskEngineService,
                        alertRepository,
                        new ObjectMapper()
                );

        Threat threat =
                new Threat(
                        1L,
                        ThreatType.BRUTE_FORCE,
                        10,
                        0.1
                );

        alertManagerService.processThreat(
                threat,
                1,
                null
        );

        verify(alertRepository, never())
                .save(any(Alert.class));
    }
}