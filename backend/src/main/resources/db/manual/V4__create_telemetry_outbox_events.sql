CREATE TABLE IF NOT EXISTS telemetry_outbox_events (
    event_id VARCHAR(36) NOT NULL,
    node_id BIGINT NOT NULL,
    event_payload TEXT NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    attempts INT NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    published_at TIMESTAMP(6) NULL,
    last_error VARCHAR(1000) NULL,
    PRIMARY KEY (event_id),
    INDEX idx_telemetry_outbox_ready (status, next_attempt_at, created_at),
    INDEX idx_telemetry_outbox_node (node_id)
);
