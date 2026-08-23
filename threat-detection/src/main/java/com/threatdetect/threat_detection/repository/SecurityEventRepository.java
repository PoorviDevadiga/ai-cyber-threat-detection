package com.threatdetect.threat_detection.repository;

import com.threatdetect.threat_detection.model.EventType;
import com.threatdetect.threat_detection.model.SecurityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface SecurityEventRepository extends JpaRepository<SecurityEvent, Long> {

    List<SecurityEvent> findByUsernameAndEventTypeAndTimestampAfter(
            String username, EventType eventType, LocalDateTime after);

    List<SecurityEvent> findTop50ByOrderByTimestampDesc();
}