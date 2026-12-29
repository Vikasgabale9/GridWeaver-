# GridWeaver – Phase 3: Telemetry Engine

## Implemented

- Added persistent `TelemetryMeasurement` records linked to `GridNode`.
- Added single-phase and three-phase measurement types.
- Added validated telemetry ingestion DTO and response DTO.
- Added telemetry repository with per-node, newest-first history and latest-reading queries.
- Added active-power calculation: `P = V × I × PF` for single phase and `P = √3 × V × I × PF` for three phase.
- Added configurable rule-based anomaly checks for voltage, frequency, temperature, power factor and rated node capacity.
- Added NORMAL, WARNING and CRITICAL severity classifications.
- Added a simulator endpoint that generates plausible sample readings and records them through the same ingestion path.
- Added STOMP broadcasts on `/topic/telemetry` and updated `/topic/grid` messages after successful persistence.
- Added a React telemetry panel with node selection, sample generation, latest values, anomaly display and recent history. Removed the old battery-level “Process Telemetry” button because it only ran placeholder logging and emitted hardcoded grid values; battery state-machine integration remains for the later Battery Intelligence phase.
- Added unit tests for power calculation, persistence flow, anomaly classification, offline-node rejection and future timestamps; added an H2 repository persistence test.

## API endpoints

All endpoints require the existing JWT authentication.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/telemetry/nodes/{nodeId}/readings` | Ingest a validated sensor reading |
| POST | `/telemetry/nodes/{nodeId}/simulate` | Generate and persist one simulated reading |
| GET | `/telemetry/nodes/{nodeId}/latest` | Retrieve the latest reading |
| GET | `/telemetry/nodes/{nodeId}/readings?page=0&size=20` | Retrieve paginated history |

### Ingestion example

```json
{
  "voltage": 230.0,
  "current": 12.5,
  "powerFactor": 0.95,
  "frequency": 50.0,
  "temperature": 42.0,
  "phaseType": "SINGLE_PHASE",
  "source": "SENSOR-001"
}
```

`measuredAt` is optional and defaults to server time. Timestamps more than five minutes in the future are rejected.

## Configuration

| Variable | Default | Purpose |
|---|---:|---|
| `TELEMETRY_WARNING_TEMPERATURE_C` | 70 | Temperature warning threshold |
| `TELEMETRY_CRITICAL_TEMPERATURE_C` | 90 | Temperature critical threshold |
| `TELEMETRY_NOMINAL_FREQUENCY_HZ` | 50 | Nominal grid frequency |
| `TELEMETRY_FREQUENCY_TOLERANCE_HZ` | 1 | Allowed deviation before warning |

Voltage anomaly detection currently uses nominal references of 230 V (single phase) and 400 V (three phase), with a 10% deviation threshold. These are baseline demonstration thresholds, not a substitute for utility- or jurisdiction-specific protection settings.

## Important scope notes

- The simulator is for development and demonstration; it is not a real sensor integration.
- Anomaly detection is deterministic threshold-based logic, not machine learning or a predictive model.
- Telemetry is persisted before WebSocket notifications are sent. Kafka delivery/retry/dead-letter hardening remains in Phase 4.
- An anomalous reading can set a node to WARNING. A normal reading does not automatically clear a WARNING because that status may have been set by an operator; status recovery needs a deliberate workflow.
- A reading cannot be ingested for a node marked OFFLINE.
- A grid node with telemetry history cannot be deleted while foreign-key references exist; the API returns a conflict rather than deleting historical measurements.

## Verification

From `backend/`:

```powershell
.\mvnw.cmd clean test
```

From `frontend/`:

```powershell
npm ci
npm run lint
npm run build
```

Then start backend and frontend, create a grid node, and use **Generate sample reading** in the Grid Telemetry panel. Confirm that the latest reading and history appear and that an anomalous reading updates the node status to WARNING.
