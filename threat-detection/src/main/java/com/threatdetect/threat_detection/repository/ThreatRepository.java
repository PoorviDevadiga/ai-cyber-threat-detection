package com.threatdetect.threat_detection.repository;

import com.threatdetect.threat_detection.model.Threat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ThreatRepository extends JpaRepository<Threat, Long> {

    List<Threat> findAllByOrderByCreatedAtDesc();
}