const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

async function request(path, options = {}) {
  const token = localStorage.getItem('token')
  const headers = { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...(token ? { Authorization: `Bearer ${token}` } : {}), ...options.headers }
  const response = await fetch(`${BASE_URL}${path}`, { ...options, headers })
  if (response.status === 401) {
    localStorage.removeItem('token')
    throw new Error('UNAUTHORIZED')
  }
  if (!response.ok) {
    let message = `Request failed (${response.status})`
    try { const body = await response.json(); message = body.message || message } catch { /* response has no JSON body */ }
    throw new Error(message)
  }
  if (response.status === 204) return null
  const contentType = response.headers.get('content-type') || ''
  return contentType.includes('application/json') ? response.json() : response.text()
}

export async function loginUser(email, password) {
  const response = await fetch(`${BASE_URL}/auth/login`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password }),
  })
  if (!response.ok) throw new Error('Login failed')
  return response.json()
}

export function getBatteries() { return request('/battery') }
export function processTelemetry(batteryId) { return request(`/telemetry/${batteryId}`, { method: 'POST' }) }
export function balancePower(zones) { return request('/balancing', { method: 'POST', body: JSON.stringify(zones) }) }

export function getGridNodes({ page = 0, size = 100, q = '', status = '' } = {}) {
  const params = new URLSearchParams({ page: String(page), size: String(size), sortBy: 'name', direction: 'asc' })
  if (q.trim()) params.set('q', q.trim())
  if (status) params.set('status', status)
  return request(`/grid-nodes?${params.toString()}`)
}
export function createGridNode(payload) { return request('/grid-nodes', { method: 'POST', body: JSON.stringify(payload) }) }
export function updateGridNode(id, payload) { return request(`/grid-nodes/${id}`, { method: 'PUT', body: JSON.stringify(payload) }) }
export function updateGridNodeStatus(id, status) { return request(`/grid-nodes/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }) }
export function deleteGridNode(id) { return request(`/grid-nodes/${id}`, { method: 'DELETE' }) }

export function getLatestTelemetry(nodeId) {
  return request(`/telemetry/nodes/${nodeId}/latest`)
}
export function getTelemetryHistory(nodeId, { page = 0, size = 10 } = {}) {
  const params = new URLSearchParams({ page: String(page), size: String(size) })
  return request(`/telemetry/nodes/${nodeId}/readings?${params.toString()}`)
}
export function simulateNodeTelemetry(nodeId) {
  return request(`/telemetry/nodes/${nodeId}/simulate`, { method: 'POST' })
}
export function submitNodeTelemetry(nodeId, payload) {
  return request(`/telemetry/nodes/${nodeId}/readings`, { method: 'POST', body: JSON.stringify(payload) })
}

export function submitBatteryTelemetry(batteryId, payload) {
  return request(`/battery/${batteryId}/intelligence/telemetry`, { method: 'POST', body: JSON.stringify(payload) })
}
export function simulateBatteryTelemetry(batteryId) {
  return request(`/battery/${batteryId}/intelligence/simulate`, { method: 'POST' })
}
export function getLatestBatteryTelemetry(batteryId) {
  return request(`/battery/${batteryId}/intelligence/latest`)
}
export function getBatteryTelemetryHistory(batteryId, { page = 0, size = 10 } = {}) {
  const params = new URLSearchParams({ page: String(page), size: String(size) })
  return request(`/battery/${batteryId}/intelligence/history?${params.toString()}`)
}
export function changeBatteryState(batteryId, action) {
  return request(`/battery/${batteryId}/intelligence/state`, { method: 'PATCH', body: JSON.stringify({ action }) })
}
