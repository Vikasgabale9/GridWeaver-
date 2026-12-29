package com.gridweaver.entity;

import com.gridweaver.enums.TelemetryPhase;
import com.gridweaver.enums.TelemetrySeverity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "telemetry_measurements", indexes = {
        @Index(name = "idx_telemetry_node_measured_at", columnList = "node_id, measured_at"),
        @Index(name = "idx_telemetry_severity", columnList = "severity")
})
public class TelemetryMeasurement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "node_id", nullable = false)
    private GridNode node;

    @Column(nullable = false)
    private Double voltage;

    @Column(name = "current_amp", nullable = false)
    private Double current;

    @Column(name = "power_factor", nullable = false)
    private Double powerFactor;

    @Column(nullable = false)
    private Double frequency;

    @Column(nullable = false)
    private Double temperature;

    @Column(name = "active_power_w", nullable = false)
    private Double activePowerW;

    @Enumerated(EnumType.STRING)
    @Column(name = "phase_type", nullable = false, length = 20)
    private TelemetryPhase phaseType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TelemetrySeverity severity;

    @Column(nullable = false, length = 50)
    private String source;

    @Column(name = "measured_at", nullable = false)
    private Instant measuredAt;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "telemetry_anomalies", joinColumns = @JoinColumn(name = "measurement_id"))
    @OrderColumn(name = "anomaly_order")
    @Column(name = "description", nullable = false, length = 300)
    private List<String> anomalies = new ArrayList<>();

    public TelemetryMeasurement() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public GridNode getNode() { return node; }
    public void setNode(GridNode node) { this.node = node; }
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
    public Double getActivePowerW() { return activePowerW; }
    public void setActivePowerW(Double activePowerW) { this.activePowerW = activePowerW; }
    public TelemetryPhase getPhaseType() { return phaseType; }
    public void setPhaseType(TelemetryPhase phaseType) { this.phaseType = phaseType; }
    public TelemetrySeverity getSeverity() { return severity; }
    public void setSeverity(TelemetrySeverity severity) { this.severity = severity; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public Instant getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(Instant measuredAt) { this.measuredAt = measuredAt; }
    public Instant getReceivedAt() { return receivedAt; }
    public void setReceivedAt(Instant receivedAt) { this.receivedAt = receivedAt; }
    public List<String> getAnomalies() { return anomalies; }
    public void setAnomalies(List<String> anomalies) { this.anomalies = anomalies == null ? new ArrayList<>() : new ArrayList<>(anomalies); }
}
