package com.threatdetect.threat_detection.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "threats")
public class Threat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "threat_type", nullable = false)
    private ThreatType threatType;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Column(name = "model_confidence")
    private Double modelConfidence;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Threat() {}

    public Threat(Long eventId, ThreatType threatType, int riskScore, Double modelConfidence) {
        this.eventId = eventId;
        this.threatType = threatType;
        this.riskScore = riskScore;
        this.modelConfidence = modelConfidence;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getEventId() { return eventId; }
    public ThreatType getThreatType() { return threatType; }
    public int getRiskScore() { return riskScore; }
    public Double getModelConfidence() { return modelConfidence; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}