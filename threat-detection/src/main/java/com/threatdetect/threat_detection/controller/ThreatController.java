package com.threatdetect.threat_detection.controller;

import com.threatdetect.threat_detection.model.Threat;
import com.threatdetect.threat_detection.repository.ThreatRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/security")
public class ThreatController {

    private final ThreatRepository threatRepository;

    public ThreatController(ThreatRepository threatRepository) {
        this.threatRepository = threatRepository;
    }

    @GetMapping("/threats")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public List<Threat> getThreats() {
        return threatRepository.findAllByOrderByCreatedAtDesc();
    }
}