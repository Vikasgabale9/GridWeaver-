package com.gridweaver.repository;

import com.gridweaver.entity.TelemetryMeasurement;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TelemetryMeasurementRepository extends JpaRepository<TelemetryMeasurement, Long> {
    Page<TelemetryMeasurement> findByNode_IdOrderByMeasuredAtDesc(Long nodeId, Pageable pageable);
    Optional<TelemetryMeasurement> findFirstByNode_IdOrderByMeasuredAtDesc(Long nodeId);
    long countByNode_Id(Long nodeId);
    Page<TelemetryMeasurement> findByNode_IdAndMeasuredAtBetweenOrderByMeasuredAtDesc(
            Long nodeId, Instant from, Instant to, Pageable pageable);
}
