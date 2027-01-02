package com.gridweaver.repository;

import com.gridweaver.entity.BatteryTelemetry;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BatteryTelemetryRepository extends JpaRepository<BatteryTelemetry, Long> {
    Optional<BatteryTelemetry> findFirstByBatteryIdOrderByMeasuredAtDesc(Long batteryId);
    Page<BatteryTelemetry> findByBatteryIdOrderByMeasuredAtDesc(Long batteryId, Pageable pageable);
}
