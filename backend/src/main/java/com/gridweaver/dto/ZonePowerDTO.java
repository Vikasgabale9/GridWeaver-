package com.gridweaver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class ZonePowerDTO {

    @NotBlank(message = "Zone name is required")
    @Size(max = 100, message = "Zone name must not exceed 100 characters")
    private String zoneName;
    @NotNull(message = "Power generation is required")
    @PositiveOrZero(message = "Power generation cannot be negative")
    private Double powerGeneration;
    @NotNull(message = "Power consumption is required")
    @PositiveOrZero(message = "Power consumption cannot be negative")
    private Double powerConsumption;

    public ZonePowerDTO() {
    }

    public ZonePowerDTO(
            String zoneName,
            Double powerGeneration,
            Double powerConsumption) {

        this.zoneName = zoneName;
        this.powerGeneration = powerGeneration;
        this.powerConsumption = powerConsumption;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }

    public Double getPowerGeneration() {
        return powerGeneration;
    }

    public void setPowerGeneration(Double powerGeneration) {
        this.powerGeneration = powerGeneration;
    }

    public Double getPowerConsumption() {
        return powerConsumption;
    }

    public void setPowerConsumption(Double powerConsumption) {
        this.powerConsumption = powerConsumption;
    }

    public Double getNetPower() {
        if (powerGeneration == null || powerConsumption == null) {
            throw new IllegalStateException("Zone power values must be validated before calculation");
        }
        return powerGeneration - powerConsumption;
    }
}