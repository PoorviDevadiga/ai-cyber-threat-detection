package com.threatdetect.threat_detection.controller;

import com.threatdetect.threat_detection.model.Alert;
import com.threatdetect.threat_detection.repository.AlertRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/security")
public class AlertController {

    private final AlertRepository alertRepository;

    public AlertController(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @GetMapping("/alerts")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public List<Alert> getAlerts() {
        return alertRepository.findAllByOrderByCreatedAtDesc();
    }
}