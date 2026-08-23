package com.threatdetect.threat_detection.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "threat_id", nullable = false)
    private Long threatId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertStatus status;

    @Column(length = 500)
    private String description;

    @Column(name = "risk_breakdown", columnDefinition = "TEXT")
    private String riskBreakdown;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Alert() {}

    public Alert(Long threatId, Severity severity, String description, String riskBreakdown) {
        this.threatId = threatId;
        this.severity = severity;
        this.status = AlertStatus.OPEN;
        this.description = description;
        this.riskBreakdown = riskBreakdown;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getThreatId() {
        return threatId;
    }

    public Severity getSeverity() {
        return severity;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public JsonNode getRiskBreakdown() {
        if (riskBreakdown == null || riskBreakdown.isBlank()) {
            return null;
        }

        try {
            return JsonMapper.builder().build().readTree(riskBreakdown);
        } catch (Exception e) {
            return null;
        }
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}