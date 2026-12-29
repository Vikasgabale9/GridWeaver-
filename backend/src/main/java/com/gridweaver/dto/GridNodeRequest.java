package com.gridweaver.dto;

import com.gridweaver.enums.GridNodeStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class GridNodeRequest {
    @NotBlank @Size(max = 40)
    private String code;
    @NotBlank @Size(max = 120)
    private String name;
    @NotNull @DecimalMin("-90.0") @DecimalMax("90.0")
    private Double latitude;
    @NotNull @DecimalMin("-180.0") @DecimalMax("180.0")
    private Double longitude;
    private GridNodeStatus status = GridNodeStatus.ACTIVE;
    @Size(max = 500)
    private String description;
    @Positive
    private Double ratedCapacityKw;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public GridNodeStatus getStatus() { return status; }
    public void setStatus(GridNodeStatus status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getRatedCapacityKw() { return ratedCapacityKw; }
    public void setRatedCapacityKw(Double ratedCapacityKw) { this.ratedCapacityKw = ratedCapacityKw; }
}
