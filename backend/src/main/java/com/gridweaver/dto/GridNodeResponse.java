package com.gridweaver.dto;

import com.gridweaver.enums.GridNodeStatus;
import java.time.Instant;

public record GridNodeResponse(Long id, String code, String name, Double latitude,
        Double longitude, GridNodeStatus status, String description,
        Double ratedCapacityKw, Instant createdAt, Instant updatedAt) { }
