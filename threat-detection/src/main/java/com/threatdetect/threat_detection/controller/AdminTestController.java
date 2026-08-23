package com.threatdetect.threat_detection.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminTestController {

    @GetMapping("/admin/ping")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminOnly() {
        return "Hello Admin — you have the correct role.";
    }

    @GetMapping("/analyst/ping")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public String analystOrAdmin() {
        return "Hello Analyst/Admin — you have the correct role.";
    }
}