package com.gridweaver.dto;

import com.gridweaver.enums.TelemetryPhase;
import com.gridweaver.enums.TelemetrySeverity;
import java.time.Instant;
import java.util.List;

public record TelemetryResponse(
        Long id, Long nodeId, String nodeCode, String nodeName,
        Double voltage, Double current, Double powerFactor, Double frequency,
        Double temperature, Double activePowerW, TelemetryPhase phaseType,
        TelemetrySeverity severity, List<String> anomalies, String source,
        Instant measuredAt, Instant receivedAt) {
    public TelemetryResponse { anomalies = anomalies == null ? List.of() : List.copyOf(anomalies); }
}
