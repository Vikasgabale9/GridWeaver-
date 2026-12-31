package com.gridweaver.dto;

import java.time.Instant;
import java.util.UUID;

/** Immutable event published after a telemetry measurement is persisted. */
public record TelemetryEvent(
        UUID eventId,
        Instant occurredAt,
        TelemetryResponse telemetry,
        GridNodeUpdateDTO gridUpdate) {
}
