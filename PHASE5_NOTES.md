# GridWeaver Phase 5 – Battery Intelligence

## Implemented
- Battery telemetry ingestion and history endpoints.
- BMS-provided SOC support and coulomb-counting SOC calculation when rated/remaining Ah capacity is configured.
- SOH calculation only when a measured full-capacity test value is supplied; no fabricated SOH estimate.
- Temperature, low-SOC and low-SOH alerts.
- Battery state transitions with explicit allowed-transition checks and FAULT lockout until RESET.
- Kafka battery event publishing and WebSocket broadcast on `/topic/batteries`.
- Battery telemetry simulator for development/testing.

## Important measurement semantics
- `currentA > 0`: charging; `currentA < 0`: discharging.
- Coulomb counting uses trapezoidal average current between successive samples and elapsed time in hours.
- For coulomb counting, configure `ratedCapacityAh` and `remainingCapacityAh` on the battery. Alternatively, send BMS `stateOfChargePercent` on each sample.
- SOH is only updated from `measuredFullCapacityAh / ratedCapacityAh * 100`; a real capacity test/BMS value is required.
- Existing `capacity` field is retained and its legacy unit is not reinterpreted.
- Simulator supplies a BMS-style SOC reading and does not claim to model a physical battery accurately.

## API
- `POST /battery/{id}/intelligence/telemetry`
- `POST /battery/{id}/intelligence/simulate`
- `GET /battery/{id}/intelligence/latest`
- `GET /battery/{id}/intelligence/history?page=0&size=20`
- `PATCH /battery/{id}/intelligence/state` with `{"action":"START_CHARGING"}` etc.

All endpoints require the existing JWT authentication.

## Database migration
For an existing MySQL database, apply `backend/src/main/resources/db/manual/V5__battery_intelligence.sql` once. Back up the database first. Hibernate dev `ddl-auto=update` may create missing structures in local development, but production should use the reviewed SQL migration and `ddl-auto=validate`.

## Kafka
- Topic: `gridweaver-battery-events`
- DLT: `gridweaver-battery-events.DLT`
- Consumer broadcasts validated events to `/topic/batteries`.
- Battery event publishing is currently best-effort (failed publish is logged); it is not transactionally coupled to the battery DB write. A battery-specific outbox is a future reliability improvement, not claimed as exactly-once delivery.

## Verification
Run `cd backend && ./mvnw clean test` (Windows: `mvnw.cmd clean test`), then start MySQL/Kafka and the application. Test the endpoints using an authenticated JWT. Runtime tests are not claimed as passed until executed in the target environment.

## Battery registration example
To enable coulomb-counted SOC, include both Ah fields when creating/updating a battery:

```json
{
  "batteryName": "North Storage Bank A",
  "batteryType": "LFP",
  "capacity": 100,
  "voltage": 48,
  "ratedCapacityAh": 200,
  "remainingCapacityAh": 120,
  "stateOfChargePercent": 60
}
```

`capacity` is the legacy project field and is not assumed to be Ah. The new `ratedCapacityAh` and `remainingCapacityAh` fields explicitly use Ah.

## BMS telemetry example

```json
{
  "voltage": 50.8,
  "currentA": -8.5,
  "temperatureC": 36.2,
  "stateOfChargePercent": 59.4,
  "measuredFullCapacityAh": 184.0,
  "source": "BMS-01"
}
```

Omit `stateOfChargePercent` only when both Ah capacity fields have been configured; the service then performs coulomb counting from the previous sample. `measuredFullCapacityAh` is optional and should only be supplied from a real BMS/capacity test.
