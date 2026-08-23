package com.threatdetect.threat_detection.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "security_events")
public class SecurityEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "username")
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private EventType eventType;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "device_info")
    private String deviceInfo;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private boolean success;

    @Column(length = 1000)
    private String metadata;

    public SecurityEvent() {}

    public SecurityEvent(Long userId, String username, EventType eventType,
                         String ipAddress, String deviceInfo, boolean success, String metadata) {
        this.userId = userId;
        this.username = username;
        this.eventType = eventType;
        this.ipAddress = ipAddress;
        this.deviceInfo = deviceInfo;
        this.success = success;
        this.metadata = metadata;
        this.timestamp = LocalDateTime.now();
    }

    // Getters
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public EventType getEventType() { return eventType; }
    public String getIpAddress() { return ipAddress; }
    public String getDeviceInfo() { return deviceInfo; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public boolean isSuccess() { return success; }
    public String getMetadata() { return metadata; }
}