package com.threatdetect.threat_detection.service;

import com.threatdetect.threat_detection.ml.MLPredictionRequest;
import com.threatdetect.threat_detection.model.EventType;
import com.threatdetect.threat_detection.model.SecurityEvent;
import com.threatdetect.threat_detection.repository.SecurityEventRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FeatureExtractionService {

    private final SecurityEventRepository securityEventRepository;

    public FeatureExtractionService(SecurityEventRepository securityEventRepository) {
        this.securityEventRepository = securityEventRepository;
    }

    public MLPredictionRequest extractFeatures(SecurityEvent currentEvent) {
        LocalDateTime windowStart =
                currentEvent.getTimestamp().minusMinutes(10);

        List<SecurityEvent> recentFailures =
                securityEventRepository
                        .findByUsernameAndEventTypeAndTimestampAfter(
                                currentEvent.getUsername(),
                                EventType.LOGIN_FAILED,
                                windowStart
                        );

        int failedAttempts = recentFailures.size();

        int loginHour = currentEvent.getTimestamp().getHour();

        // "New IP" = this IP has never appeared before
        // in this user's recent failed-login history
        Set<String> knownIps = recentFailures.stream()
                .map(SecurityEvent::getIpAddress)
                .collect(Collectors.toSet());

        int newIp =
                knownIps.contains(currentEvent.getIpAddress()) ? 0 : 1;

        // "New device" = same idea, using device/User-Agent information
        Set<String> knownDevices = recentFailures.stream()
                .map(SecurityEvent::getDeviceInfo)
                .collect(Collectors.toSet());

        int newDevice =
                knownDevices.contains(currentEvent.getDeviceInfo()) ? 0 : 1;

        // Simplified for now — real geolocation is a future improvement
        int locationChanged = 0;

        // Requests in the last 1 minute as a proxy for request rate
        LocalDateTime oneMinuteAgo =
                currentEvent.getTimestamp().minusMinutes(1);

        long requestsLastMinute =
                securityEventRepository
                        .findByUsernameAndEventTypeAndTimestampAfter(
                                currentEvent.getUsername(),
                                EventType.LOGIN_FAILED,
                                oneMinuteAgo
                        )
                        .size();

        return new MLPredictionRequest(
                failedAttempts,
                loginHour,
                newIp,
                newDevice,
                locationChanged,
                requestsLastMinute
        );
    }
}