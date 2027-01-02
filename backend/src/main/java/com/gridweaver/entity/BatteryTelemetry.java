package com.gridweaver.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "battery_telemetry", indexes = {
        @Index(name = "idx_battery_telemetry_battery_time", columnList = "battery_id, measured_at")
})
public class BatteryTelemetry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "battery_id", nullable = false)
    private Long batteryId;
    @Column(name = "voltage_v", nullable = false)
    private Double voltage;
    @Column(name = "current_a", nullable = false)
    private Double currentA;
    @Column(name = "temperature_c", nullable = false)
    private Double temperatureC;
    @Column(name = "soc_percent")
    private Double stateOfChargePercent;
    @Column(name = "soh_percent")
    private Double stateOfHealthPercent;
    @Column(nullable = false, length = 20)
    private String state;
    @Column(nullable = false, length = 40)
    private String source;
    @Column(name = "measured_at", nullable = false)
    private Instant measuredAt;
    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "battery_telemetry_alerts", joinColumns = @JoinColumn(name = "telemetry_id"))
    @OrderColumn(name = "alert_order")
    @Column(name = "alert_message", nullable = false, length = 300)
    private List<String> alerts = new ArrayList<>();

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getBatteryId(){return batteryId;} public void setBatteryId(Long v){batteryId=v;}
    public Double getVoltage(){return voltage;} public void setVoltage(Double v){voltage=v;}
    public Double getCurrentA(){return currentA;} public void setCurrentA(Double v){currentA=v;}
    public Double getTemperatureC(){return temperatureC;} public void setTemperatureC(Double v){temperatureC=v;}
    public Double getStateOfChargePercent(){return stateOfChargePercent;} public void setStateOfChargePercent(Double v){stateOfChargePercent=v;}
    public Double getStateOfHealthPercent(){return stateOfHealthPercent;} public void setStateOfHealthPercent(Double v){stateOfHealthPercent=v;}
    public String getState(){return state;} public void setState(String v){state=v;}
    public String getSource(){return source;} public void setSource(String v){source=v;}
    public Instant getMeasuredAt(){return measuredAt;} public void setMeasuredAt(Instant v){measuredAt=v;}
    public Instant getReceivedAt(){return receivedAt;} public void setReceivedAt(Instant v){receivedAt=v;}
    public List<String> getAlerts(){return alerts;} public void setAlerts(List<String> v){alerts=v==null?new ArrayList<>():new ArrayList<>(v);}
}
