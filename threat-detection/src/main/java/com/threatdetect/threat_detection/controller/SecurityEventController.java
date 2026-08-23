package com.threatdetect.threat_detection.controller;

import com.threatdetect.threat_detection.model.SecurityEvent;
import com.threatdetect.threat_detection.repository.SecurityEventRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/security")
public class SecurityEventController {

    private final SecurityEventRepository securityEventRepository;

    public SecurityEventController(SecurityEventRepository securityEventRepository) {
        this.securityEventRepository = securityEventRepository;
    }

    @GetMapping("/events")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public List<SecurityEvent> getRecentEvents() {
        return securityEventRepository.findTop50ByOrderByTimestampDesc();
    }
}