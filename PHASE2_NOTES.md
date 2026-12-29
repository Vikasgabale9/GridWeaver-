# GridWeaver – Phase 2: Grid Node Management

## Scope delivered

- Added persistent `GridNode` entity with unique node code, name, latitude/longitude, operational status, description, rated capacity, and audit timestamps.
- Added `GridNodeStatus` enum (`ACTIVE`, `WARNING`, `OFFLINE`). These values preserve the existing dashboard's status vocabulary.
- Added request/response DTOs with coordinate, name, code, description, and capacity validation.
- Added repository search with optional status and name/code filters.
- Added service operations for create, retrieve, paginated search, update, status update, and delete.
- Added authenticated REST endpoints under `/grid-nodes`.
- Replaced the dashboard's hardcoded `mockNodes` initial state with backend loading.
- Added React grid-node registration, editing, deletion, status filtering, search, and pagination UI.
- Map markers now use database-backed node coordinates and status. With no saved nodes, the map opens at a Hyderabad fallback center rather than displaying fabricated nodes.
- Added service-layer tests for create, duplicate code, not-found, status update, and delete-not-found cases.

## REST API

All endpoints require a valid JWT under the existing stateless security configuration.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/grid-nodes` | Register a node (201 Created) |
| GET | `/grid-nodes` | Search/list nodes with pagination |
| GET | `/grid-nodes/{id}` | Get one node |
| PUT | `/grid-nodes/{id}` | Update node details |
| PATCH | `/grid-nodes/{id}/status` | Update operational status |
| DELETE | `/grid-nodes/{id}` | Delete node (204 No Content) |

List query parameters:

- `page` (default 0, minimum 0)
- `size` (default 20, range 1–100)
- `q` (optional search against node name and code)
- `status` (optional `ACTIVE`, `WARNING`, or `OFFLINE`)
- `sortBy` (allowed: `id`, `code`, `name`, `status`, `createdAt`, `updatedAt`)
- `direction` (`asc` or `desc`)

Example create request:

```json
{
  "code": "HYD-SUB-001",
  "name": "Hyderabad Substation 1",
  "latitude": 17.3850,
  "longitude": 78.4867,
  "status": "ACTIVE",
  "description": "North distribution substation",
  "ratedCapacityKw": 250.0
}
```

Example status request:

```json
{ "status": "WARNING" }
```

## Run and verify

From `backend`:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

From `frontend`:

```powershell
npm install
npm run build
npm run dev
```

Set `VITE_API_BASE_URL` if the backend is not at `http://localhost:8080`. The browser must have a valid login token before using grid-node endpoints.

## Important verification boundary

The implementation and tests are included, but this delivery environment could not download Maven 3.9.16 from Maven Central, so the Phase 2 Maven test suite could not be executed here. The frontend build was also blocked by an incomplete platform-specific Rolldown native optional dependency in the supplied `node_modules`. Run the commands above on the development machine and report failures before treating Phase 2 as runtime-verified.

## Git preservation

The original `.git` directory from the supplied Phase 1 archive is retained in this cumulative archive. No repository reinitialization or commit-history rewrite was performed. Phase 1's existing working-tree modifications remain present; Phase 2 changes are added on top of them.
