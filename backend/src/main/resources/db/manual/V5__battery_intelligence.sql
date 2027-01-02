-- Apply once to an existing MySQL database before starting the Phase 5 application.
-- Existing battery rows remain valid; battery-specific capacity baselines can be backfilled.
ALTER TABLE battery
    ADD COLUMN rated_capacity_ah DOUBLE NULL,
    ADD COLUMN remaining_capacity_ah DOUBLE NULL,
    ADD COLUMN state_of_charge_percent DOUBLE NULL,
    ADD COLUMN state_of_health_percent DOUBLE NULL,
    ADD COLUMN temperature_c DOUBLE NULL,
    ADD COLUMN last_telemetry_at TIMESTAMP(6) NULL,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE IF NOT EXISTS battery_telemetry (
    id BIGINT NOT NULL AUTO_INCREMENT,
    battery_id BIGINT NOT NULL,
    voltage_v DOUBLE NOT NULL,
    current_a DOUBLE NOT NULL,
    temperature_c DOUBLE NOT NULL,
    soc_percent DOUBLE NULL,
    soh_percent DOUBLE NULL,
    state VARCHAR(20) NOT NULL,
    source VARCHAR(40) NOT NULL,
    measured_at TIMESTAMP(6) NOT NULL,
    received_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_battery_telemetry_battery_time (battery_id, measured_at),
    CONSTRAINT fk_battery_telemetry_battery FOREIGN KEY (battery_id) REFERENCES battery(id)
);

CREATE TABLE IF NOT EXISTS battery_telemetry_alerts (
    telemetry_id BIGINT NOT NULL,
    alert_order INT NOT NULL,
    alert_message VARCHAR(300) NOT NULL,
    PRIMARY KEY (telemetry_id, alert_order),
    CONSTRAINT fk_battery_alert_telemetry FOREIGN KEY (telemetry_id) REFERENCES battery_telemetry(id) ON DELETE CASCADE
);
