import { useCallback, useEffect, useState } from 'react'
import { changeBatteryState, getBatteryTelemetryHistory, getLatestBatteryTelemetry, simulateBatteryTelemetry } from '../services/api'

export default function BatteryIntelligencePanel({ batteries, batteryUpdate, onUnauthorized, onBatteriesChanged }) {
  const [selectedId, setSelectedId] = useState('')
  const [latest, setLatest] = useState(null)
  const [history, setHistory] = useState([])
  const [loading, setLoading] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    if (!selectedId && batteries.length) setSelectedId(String(batteries[0].id))
    if (selectedId && !batteries.some((battery) => String(battery.id) === selectedId)) setSelectedId(batteries.length ? String(batteries[0].id) : '')
  }, [batteries, selectedId])

  const load = useCallback(async () => {
    if (!selectedId) return
    setLoading(true); setError('')
    try {
      const [current, records] = await Promise.all([
        getLatestBatteryTelemetry(selectedId),
        getBatteryTelemetryHistory(selectedId, { page: 0, size: 10 }),
      ])
      setLatest(current); setHistory(records.content || [])
    } catch (err) {
      if (err.message === 'UNAUTHORIZED') onUnauthorized()
      else if (!err.message?.toLowerCase().includes('no battery telemetry')) setError(err.message || 'Unable to load battery telemetry')
      else { setLatest(null); setHistory([]) }
    } finally { setLoading(false) }
  }, [selectedId, onUnauthorized])

  useEffect(() => { load() }, [load])
  useEffect(() => { if (batteryUpdate && String(batteryUpdate.batteryId) === selectedId) load() }, [batteryUpdate, selectedId, load])

  const simulate = async () => {
    if (!selectedId) return
    setBusy(true); setError(''); setMessage('')
    try {
      const result = await simulateBatteryTelemetry(selectedId)
      setLatest(result); await load(); await onBatteriesChanged()
      setMessage('Battery sample recorded successfully.')
    } catch (err) { if (err.message === 'UNAUTHORIZED') onUnauthorized(); else setError(err.message) }
    finally { setBusy(false) }
  }

  const transition = async (action) => {
    if (!selectedId) return
    setBusy(true); setError(''); setMessage('')
    try {
      const state = await changeBatteryState(selectedId, action)
      setMessage(`Battery state changed to ${state}.`)
      await onBatteriesChanged(); await load()
    } catch (err) { if (err.message === 'UNAUTHORIZED') onUnauthorized(); else setError(err.message) }
    finally { setBusy(false) }
  }

  const selected = batteries.find((battery) => String(battery.id) === selectedId)
  const soc = latest?.stateOfChargePercent ?? selected?.stateOfChargePercent
  const soh = latest?.stateOfHealthPercent ?? selected?.stateOfHealthPercent
  const temperature = latest?.temperatureC ?? selected?.temperatureC
  const state = latest?.state ?? selected?.state ?? 'IDLE'

  return <section className="battery-section battery-intelligence">
    <h2>Battery Intelligence</h2>
    {!batteries.length ? <p className="battery-message">Register a battery before using battery intelligence.</p> : <>
      <div className="battery-intelligence-controls">
        <label htmlFor="battery-intelligence-select">Battery</label>
        <select id="battery-intelligence-select" value={selectedId} onChange={(event) => setSelectedId(event.target.value)}>
          {batteries.map((battery) => <option key={battery.id} value={battery.id}>{battery.batteryName} (#{battery.id})</option>)}
        </select>
        <button type="button" onClick={simulate} disabled={busy || loading}>{busy ? 'Processing…' : 'Generate BMS sample'}</button>
      </div>
      {error && <p className="battery-error" role="alert">{error}</p>}
      {message && <p className="battery-success" role="status">{message}</p>}
      {loading && <p className="battery-message">Loading battery telemetry…</p>}
      <div className="battery-intelligence-metrics">
        <article><span>State of Charge</span><strong>{soc == null ? 'Not available' : `${Number(soc).toFixed(1)}%`}</strong></article>
        <article><span>State of Health</span><strong>{soh == null ? 'Not measured' : `${Number(soh).toFixed(1)}%`}</strong></article>
        <article><span>Temperature</span><strong>{temperature == null ? 'Not available' : `${Number(temperature).toFixed(1)} °C`}</strong></article>
        <article><span>Operating State</span><strong>{state}</strong></article>
      </div>
      <div className="battery-intelligence-actions">
        <button type="button" disabled={busy || state !== 'IDLE'} onClick={() => transition('START_CHARGING')}>Start charging</button>
        <button type="button" disabled={busy || state !== 'CHARGING'} onClick={() => transition('STOP_CHARGING')}>Stop charging</button>
        <button type="button" disabled={busy || state !== 'IDLE'} onClick={() => transition('START_DISCHARGING')}>Start discharging</button>
        <button type="button" disabled={busy || state !== 'DISCHARGING'} onClick={() => transition('STOP_DISCHARGING')}>Stop discharging</button>
        <button type="button" disabled={busy || state !== 'FAULT'} onClick={() => transition('RESET')}>Reset fault</button>
      </div>
      {latest?.alerts?.length > 0 && <div className="battery-alerts"><strong>Latest alerts</strong><ul>{latest.alerts.map((alert, index) => <li key={`${index}-${alert}`}>{alert}</li>)}</ul></div>}
      <h3>Recent battery measurements</h3>
      <div className="battery-table-container"><table className="battery-table"><thead><tr><th>Time</th><th>Voltage</th><th>Current</th><th>Temperature</th><th>SOC</th><th>SOH</th><th>State</th></tr></thead>
        <tbody>{history.map((item) => <tr key={item.id}><td>{new Date(item.measuredAt).toLocaleString()}</td><td>{item.voltage} V</td><td>{item.currentA} A</td><td>{item.temperatureC} °C</td><td>{item.stateOfChargePercent == null ? '—' : `${item.stateOfChargePercent}%`}</td><td>{item.stateOfHealthPercent == null ? '—' : `${item.stateOfHealthPercent}%`}</td><td>{item.state}</td></tr>)}
          {!history.length && <tr><td colSpan="7">No battery measurements recorded yet.</td></tr>}</tbody></table></div>
    </>}
  </section>
}
