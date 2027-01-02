package com.gridweaver.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;

/** BMS/sensor sample. Current is positive while charging and negative while discharging. */
public record BatteryTelemetryRequest(
        @NotNull @Positive Double voltage,
        @NotNull @DecimalMin("-10000.0") @DecimalMax("10000.0") Double currentA,
        @NotNull @DecimalMin("-40.0") @DecimalMax("150.0") Double temperatureC,
        @DecimalMin("0.0") @DecimalMax("100.0") Double stateOfChargePercent,
        @Positive Double measuredFullCapacityAh,
        Instant measuredAt,
        @Size(max = 40) String source) {
}
