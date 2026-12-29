package com.gridweaver.entity;

import com.gridweaver.enums.GridNodeStatus;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "grid_nodes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_grid_node_code", columnNames = "node_code")
})
public class GridNode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "node_code", nullable = false, length = 40, unique = true)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GridNodeStatus status = GridNodeStatus.ACTIVE;

    @Column(length = 500)
    private String description;

    @Column(name = "rated_capacity_kw")
    private Double ratedCapacityKw;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        if (status == null) status = GridNodeStatus.ACTIVE;
    }

    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
