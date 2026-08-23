package com.threatdetect.threat_detection.service;

import com.threatdetect.threat_detection.model.EventType;
import com.threatdetect.threat_detection.model.SecurityEvent;
import com.threatdetect.threat_detection.model.User;
import com.threatdetect.threat_detection.repository.SecurityEventRepository;
import com.threatdetect.threat_detection.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class SecurityEventService {

    private final SecurityEventRepository securityEventRepository;
    private final UserRepository userRepository;

    public SecurityEventService(SecurityEventRepository securityEventRepository,
                                UserRepository userRepository) {
        this.securityEventRepository = securityEventRepository;
        this.userRepository = userRepository;
    }

    public SecurityEvent recordEvent(String username, EventType eventType, String ipAddress,
                                     String deviceInfo, boolean success, String metadata) {
        Long userId = userRepository.findByUsername(username)
                .map(User::getId)
                .orElse(null);

        SecurityEvent event = new SecurityEvent(
                userId, username, eventType, ipAddress, deviceInfo, success, metadata
        );

        return securityEventRepository.save(event);
    }
}