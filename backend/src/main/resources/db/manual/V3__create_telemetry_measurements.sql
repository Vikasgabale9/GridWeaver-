-- GridWeaver Phase 3 telemetry schema for MySQL 8+.
-- Apply only if these tables do not already exist. Development uses Hibernate ddl-auto=update.

CREATE TABLE telemetry_measurements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    node_id BIGINT NOT NULL,
    voltage DOUBLE NOT NULL,
    current_amp DOUBLE NOT NULL,
    power_factor DOUBLE NOT NULL,
    frequency DOUBLE NOT NULL,
    temperature DOUBLE NOT NULL,
    active_power_w DOUBLE NOT NULL,
    phase_type VARCHAR(20) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    source VARCHAR(50) NOT NULL,
    measured_at TIMESTAMP(6) NOT NULL,
    received_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_telemetry_node_measured_at (node_id, measured_at),
    INDEX idx_telemetry_severity (severity),
    CONSTRAINT fk_telemetry_grid_node FOREIGN KEY (node_id) REFERENCES grid_nodes (id)
) ENGINE=InnoDB;

CREATE TABLE telemetry_anomalies (
    measurement_id BIGINT NOT NULL,
    anomaly_order INT NOT NULL,
    description VARCHAR(300) NOT NULL,
    PRIMARY KEY (measurement_id, anomaly_order),
    CONSTRAINT fk_telemetry_anomaly_measurement FOREIGN KEY (measurement_id)
        REFERENCES telemetry_measurements (id) ON DELETE CASCADE
) ENGINE=InnoDB;
