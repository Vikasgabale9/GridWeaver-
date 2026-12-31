# GridWeaver – Phase 4: Kafka Architecture

## Scope

Phase 4 replaces direct WebSocket publication from the telemetry service with a Kafka event pipeline backed by a transactional database outbox. The telemetry measurement and its event record are committed together; a background publisher delivers the event to Kafka, and a dedicated consumer validates and broadcasts the telemetry and grid-node update to the existing STOMP topics.

## Event flow

1. Sensor or simulator calls the telemetry ingestion API.
2. `TelemetryServiceImpl` validates and persists the measurement.
3. The service builds a `TelemetryEvent` containing an event UUID, event timestamp, persisted `TelemetryResponse`, and matching `GridNodeUpdateDTO`.
4. `TelemetryOutboxService` stores the event payload in the outbox in the same database transaction as the measurement.
5. `TelemetryOutboxPublisher` polls ready rows and `TelemetryKafkaProducer` publishes using the grid node ID as the Kafka key, waiting for broker acknowledgement before marking a row published.
6. `TelemetryKafkaConsumer` validates the event and broadcasts it to `/topic/telemetry` and `/topic/grid`.
7. Listener processing failures are retried. Events that still fail are routed to the configured dead-letter topic.

## Kafka topics

| Topic | Purpose |
|---|---|
| `gridweaver-telemetry-events` | Main telemetry event stream |
| `gridweaver-telemetry-events.DLT` | Events that fail consumer processing after retries, including invalid events |

Both topics are declared as `NewTopic` beans. Defaults are three partitions and replication factor one for local development. Production replication should be increased to match the Kafka cluster.

## Reliability behavior

- Telemetry measurement and outbox row are committed atomically in MySQL. Kafka outages do not cause accepted measurements to lose their event: the pending outbox row remains available for retry.
- Producer uses `acks=all`, idempotence, broker retries, and a bounded application-level acknowledgement wait.
- Outbox publisher uses row-level pessimistic locking to avoid multiple application instances publishing the same pending row concurrently, then marks a row published only after Kafka acknowledgement.
- Outbox retries use exponential backoff and stop after the configured maximum. Rows in `FAILED` status require operator inspection/replay.
- Consumer uses record-level offset commits (`AckMode.RECORD`); offsets are advanced only after successful processing or successful dead-letter recovery.
- Consumer processing failures receive two retries by default, one second apart. Retry interval and retry count are configurable.
- Invalid event payloads are not retried and are sent to the DLT.
- DLT publishing is configured to fail recovery if Kafka cannot confirm the dead-letter send, so the source offset is not treated as recovered.
- Kafka delivery is at-least-once. If one of the two WebSocket broadcasts succeeds and the other fails, a retry can result in a duplicate first broadcast. Consumers of these topics should tolerate duplicates. Event UUIDs are included in the Kafka event for tracing.

## Configuration

| Environment variable | Default | Purpose |
|---|---|---|
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka brokers |
| `KAFKA_CONSUMER_GROUP_ID` | `gridweaver-group` | Consumer group |
| `KAFKA_TELEMETRY_TOPIC` | `gridweaver-telemetry-events` | Main event topic |
| `KAFKA_TELEMETRY_DLT_TOPIC` | `gridweaver-telemetry-events.DLT` | Dead-letter topic |
| `KAFKA_TOPIC_PARTITIONS` | `3` | Partitions on newly created topics |
| `KAFKA_REPLICATION_FACTOR` | `1` | Replication factor for local development |
| `KAFKA_RETRY_INTERVAL_MS` | `1000` | Consumer retry interval |
| `KAFKA_RETRY_ATTEMPTS` | `2` | Additional consumer attempts after the first failure |
| `KAFKA_PRODUCER_SEND_TIMEOUT_MS` | `15000` | Maximum application wait for broker acknowledgement |
| `KAFKA_OUTBOX_POLL_INTERVAL_MS` | `1000` | Outbox polling interval |
| `KAFKA_OUTBOX_BATCH_SIZE` | `20` | Maximum rows processed per poll |
| `KAFKA_OUTBOX_MAX_ATTEMPTS` | `10` | Maximum outbox publish attempts |
| `KAFKA_OUTBOX_RETRY_DELAY_MS` | `2000` | Base delay for exponential outbox retry |

## WebSocket destinations

| Destination | Payload |
|---|---|
| `/topic/telemetry` | `TelemetryResponse` |
| `/topic/grid` | `GridNodeUpdateDTO` |

The existing React STOMP client continues to subscribe to both destinations and reconnects after a WebSocket interruption.

## Tests added/updated

- Telemetry service verifies that a Kafka event is queued in the transactional outbox after persistence.
- Producer test verifies node-keyed publication and broker failure propagation; outbox tests verify atomic event enqueueing, publish completion, and retry scheduling.
- Consumer tests verify successful dual-topic broadcasting and rejection of malformed or mismatched node IDs.
- Existing Phase 1–3 tests are retained.

## Database migration

The JPA entity is included for development environments using `ddl-auto=update`. For production or schema-managed environments, apply `backend/src/main/resources/db/manual/V4__create_telemetry_outbox_events.sql` before deploying this phase. The outbox table is required for reliable telemetry event delivery.

## Verification

From `backend/`:

```powershell
.\mvnw.cmd clean test
```

Start Kafka and verify the broker is reachable on the configured bootstrap address before starting the application. The application declares the main and DLT topics on startup.

To inspect the DLT with Kafka CLI:

```bash
kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic gridweaver-telemetry-events.DLT \
  --from-beginning
```

Then run the frontend and submit or simulate telemetry. Verify the saved reading appears in the telemetry panel and that both `/topic/telemetry` and `/topic/grid` are updated.

## Operational limitations

- The transactional outbox closes the database/Kafka dual-write gap for telemetry ingestion. Publishing remains at-least-once: if Kafka accepts an event but the outbox status transaction fails, the event may be published again after restart. The event UUID can be used for downstream deduplication.
- WebSocket broadcasting is at-least-once and duplicate notifications are possible during partial broadcast failure.
- Outbox rows in `FAILED` status are not automatically replayed; an operator replay endpoint or controlled database requeue procedure is a future operational enhancement.
- DLT records require operator inspection and replay tooling; an automated DLT replay UI is not included in this phase.
- Kafka and WebSocket authentication/authorization hardening remains part of Phase 8.
