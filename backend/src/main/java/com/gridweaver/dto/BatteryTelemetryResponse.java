package com.gridweaver.dto;

import com.gridweaver.enums.BatteryState;
import java.time.Instant;
import java.util.List;

public record BatteryTelemetryResponse(
        Long id, Long batteryId, String batteryName, Double voltage, Double currentA,
        Double temperatureC, Double stateOfChargePercent, Double stateOfHealthPercent,
        BatteryState state, List<String> alerts, String source, Instant measuredAt, Instant receivedAt) {
    public BatteryTelemetryResponse { alerts = alerts == null ? List.of() : List.copyOf(alerts); }
}
