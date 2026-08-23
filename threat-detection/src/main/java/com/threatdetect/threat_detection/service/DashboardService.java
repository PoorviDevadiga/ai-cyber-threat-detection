package com.threatdetect.threat_detection.service;

import com.threatdetect.threat_detection.dto.DashboardSummary;
import com.threatdetect.threat_detection.model.Severity;
import com.threatdetect.threat_detection.repository.AlertRepository;
import com.threatdetect.threat_detection.repository.SecurityEventRepository;
import com.threatdetect.threat_detection.repository.ThreatRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final SecurityEventRepository securityEventRepository;
    private final ThreatRepository threatRepository;
    private final AlertRepository alertRepository;

    public DashboardService(SecurityEventRepository securityEventRepository,
                            ThreatRepository threatRepository,
                            AlertRepository alertRepository) {
        this.securityEventRepository = securityEventRepository;
        this.threatRepository = threatRepository;
        this.alertRepository = alertRepository;
    }

    public DashboardSummary getSummary() {
        return new DashboardSummary(
                securityEventRepository.count(),
                threatRepository.count(),
                alertRepository.count(),
                alertRepository.countBySeverity(Severity.HIGH),
                alertRepository.countBySeverity(Severity.MEDIUM),
                alertRepository.countBySeverity(Severity.LOW),
                alertRepository.findTop10ByOrderByCreatedAtDesc()
        );
    }
}