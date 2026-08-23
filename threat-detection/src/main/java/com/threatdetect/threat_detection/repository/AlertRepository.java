package com.threatdetect.threat_detection.repository;

import com.threatdetect.threat_detection.model.Alert;
import com.threatdetect.threat_detection.model.Severity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findAllByOrderByCreatedAtDesc();

    long countBySeverity(Severity severity);

    List<Alert> findTop10ByOrderByCreatedAtDesc();
}