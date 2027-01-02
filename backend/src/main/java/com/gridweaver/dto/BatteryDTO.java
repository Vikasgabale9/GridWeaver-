package com.gridweaver.dto;

import com.gridweaver.enums.BatteryState;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class BatteryDTO {
    private Long id;
    @NotBlank(message = "Battery name cannot be blank")
    private String batteryName;
    @NotBlank(message = "Battery type cannot be blank")
    private String batteryType;
    @Positive(message = "Capacity must be greater than zero")
    private double capacity;
    @Positive(message = "Voltage must be greater than zero")
    private double voltage;
    private BatteryState state;
    private Long customerId;
    @Positive(message = "Rated capacity in Ah must be greater than zero")
    private Double ratedCapacityAh;
    @DecimalMin(value = "0.0", message = "Remaining capacity in Ah cannot be negative")
    private Double remainingCapacityAh;
    @DecimalMin(value = "0.0", message = "SOC cannot be below zero")
    @DecimalMax(value = "100.0", message = "SOC cannot exceed 100")
    private Double stateOfChargePercent;
    @DecimalMin(value = "0.0", message = "SOH cannot be below zero")
    @DecimalMax(value = "120.0", message = "SOH cannot exceed 120")
    private Double stateOfHealthPercent;
    private Double temperatureC;

    public BatteryDTO() { }
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getBatteryName(){return batteryName;} public void setBatteryName(String v){batteryName=v;}
    public String getBatteryType(){return batteryType;} public void setBatteryType(String v){batteryType=v;}
    public double getCapacity(){return capacity;} public void setCapacity(double v){capacity=v;}
    public double getVoltage(){return voltage;} public void setVoltage(double v){voltage=v;}
    public BatteryState getState(){return state;} public void setState(BatteryState v){state=v;}
    public Long getCustomerId(){return customerId;} public void setCustomerId(Long v){customerId=v;}
    public Double getRatedCapacityAh(){return ratedCapacityAh;} public void setRatedCapacityAh(Double v){ratedCapacityAh=v;}
    public Double getRemainingCapacityAh(){return remainingCapacityAh;} public void setRemainingCapacityAh(Double v){remainingCapacityAh=v;}
    public Double getStateOfChargePercent(){return stateOfChargePercent;} public void setStateOfChargePercent(Double v){stateOfChargePercent=v;}
    public Double getStateOfHealthPercent(){return stateOfHealthPercent;} public void setStateOfHealthPercent(Double v){stateOfHealthPercent=v;}
    public Double getTemperatureC(){return temperatureC;} public void setTemperatureC(Double v){temperatureC=v;}
}
