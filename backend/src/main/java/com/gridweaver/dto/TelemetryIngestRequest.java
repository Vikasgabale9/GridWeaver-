package com.gridweaver.dto;

import com.gridweaver.enums.TelemetryPhase;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public class TelemetryIngestRequest {
    @NotNull @DecimalMin("1.0") @DecimalMax("100000.0")
    private Double voltage;
    @NotNull @DecimalMin("0.0") @DecimalMax("1000000.0")
    private Double current;
    @NotNull @DecimalMin("0.0") @DecimalMax("1.0")
    private Double powerFactor;
    @NotNull @DecimalMin("40.0") @DecimalMax("70.0")
    private Double frequency;
    @NotNull @DecimalMin("-50.0") @DecimalMax("200.0")
    private Double temperature;
    @NotNull
    private TelemetryPhase phaseType;
    private Instant measuredAt;
    @Size(max = 50)
    private String source;

    public Double getVoltage() { return voltage; }
    public void setVoltage(Double voltage) { this.voltage = voltage; }
    public Double getCurrent() { return current; }
    public void setCurrent(Double current) { this.current = current; }
    public Double getPowerFactor() { return powerFactor; }
    public void setPowerFactor(Double powerFactor) { this.powerFactor = powerFactor; }
    public Double getFrequency() { return frequency; }
    public void setFrequency(Double frequency) { this.frequency = frequency; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public TelemetryPhase getPhaseType() { return phaseType; }
    public void setPhaseType(TelemetryPhase phaseType) { this.phaseType = phaseType; }
    public Instant getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(Instant measuredAt) { this.measuredAt = measuredAt; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
