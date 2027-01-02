package com.gridweaver.dto;

import com.gridweaver.enums.BatteryState;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record BatteryEventMessage(UUID eventId, String eventType, Long batteryId,
        String batteryName, BatteryState state, Double stateOfChargePercent,
        Double stateOfHealthPercent, Double temperatureC, List<String> alerts, Instant occurredAt) {
    public BatteryEventMessage { alerts = alerts == null ? List.of() : List.copyOf(alerts); }
}
