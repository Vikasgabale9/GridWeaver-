package com.gridweaver.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.gridweaver.enums.BatteryState;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Size;
import java.time.Instant;

@Entity
@Table(name = "battery")
public class Battery {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Battery name is required")
    @Size(max = 100, message = "Battery name must not exceed 100 characters")
    private String batteryName;
    @NotBlank(message = "Battery type is required")
    @Size(max = 50, message = "Battery type must not exceed 50 characters")
    private String batteryType;
    @Positive(message = "Capacity must be greater than zero")
    private Double capacity;
    @Positive(message = "Voltage must be greater than zero")
    private Double voltage;
    @Enumerated(EnumType.STRING) @Column(length = 20)
    private BatteryState state = BatteryState.IDLE;
    /** Rated and remaining charge capacity in ampere-hours; required for coulomb counting. */
    @Positive(message = "Rated capacity in Ah must be greater than zero")
    @Column(name = "rated_capacity_ah") private Double ratedCapacityAh;
    @DecimalMin(value = "0.0", message = "Remaining capacity in Ah cannot be negative")
    @Column(name = "remaining_capacity_ah") private Double remainingCapacityAh;
    @DecimalMin("0.0") @DecimalMax("100.0")
    @Column(name = "state_of_charge_percent") private Double stateOfChargePercent;
    @DecimalMin("0.0") @DecimalMax("120.0")
    @Column(name = "state_of_health_percent") private Double stateOfHealthPercent;
    @Column(name = "temperature_c") private Double temperatureC;
    @Column(name = "last_telemetry_at") private Instant lastTelemetryAt;
    @Version private Long version;
    @JsonBackReference @ManyToOne @JoinColumn(name = "customer_id")
    private Customer customer;

    public Battery() { }
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getBatteryName(){return batteryName;} public void setBatteryName(String v){batteryName=v;}
    public String getBatteryType(){return batteryType;} public void setBatteryType(String v){batteryType=v;}
    public Double getCapacity(){return capacity;} public void setCapacity(Double v){capacity=v;}
    public Double getVoltage(){return voltage;} public void setVoltage(Double v){voltage=v;}
    public BatteryState getState(){return state;} public void setState(BatteryState v){state=v;}
    public Customer getCustomer(){return customer;} public void setCustomer(Customer v){customer=v;}
    public Double getRatedCapacityAh(){return ratedCapacityAh;} public void setRatedCapacityAh(Double v){ratedCapacityAh=v;}
    public Double getRemainingCapacityAh(){return remainingCapacityAh;} public void setRemainingCapacityAh(Double v){remainingCapacityAh=v;}
    public Double getStateOfChargePercent(){return stateOfChargePercent;} public void setStateOfChargePercent(Double v){stateOfChargePercent=v;}
    public Double getStateOfHealthPercent(){return stateOfHealthPercent;} public void setStateOfHealthPercent(Double v){stateOfHealthPercent=v;}
    public Double getTemperatureC(){return temperatureC;} public void setTemperatureC(Double v){temperatureC=v;}
    public Instant getLastTelemetryAt(){return lastTelemetryAt;} public void setLastTelemetryAt(Instant v){lastTelemetryAt=v;}
    public Long getVersion(){return version;}
}
