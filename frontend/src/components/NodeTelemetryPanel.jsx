import { useCallback, useEffect, useState } from 'react'
import { getLatestTelemetry, getTelemetryHistory, simulateNodeTelemetry } from '../services/api'

function formatValue(value, digits = 2) {
  return value === null || value === undefined ? '—' : Number(value).toFixed(digits)
}

function NodeTelemetryPanel({ nodes, onUnauthorized, telemetryUpdate }) {
  const [selectedNodeId, setSelectedNodeId] = useState('')
  const [latest, setLatest] = useState(null)
  const [history, setHistory] = useState([])
  const [loading, setLoading] = useState(false)
  const [simulating, setSimulating] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    if (!nodes.length) { setSelectedNodeId(''); setLatest(null); setHistory([]); return }
    if (!nodes.some((node) => String(node.id) === String(selectedNodeId))) {
      setSelectedNodeId(String(nodes[0].id))
    }
  }, [nodes, selectedNodeId])

  const loadTelemetry = useCallback(async (nodeId) => {
    if (!nodeId) return
    setLoading(true)
    setError('')
    try {
      const [latestResult, historyResult] = await Promise.all([
        getLatestTelemetry(nodeId).catch((err) => {
          if (err.message === 'UNAUTHORIZED') throw err
          if (err.message.includes('(404)') || err.message.toLowerCase().includes('no telemetry')) return null
          throw err
        }),
        getTelemetryHistory(nodeId, { page: 0, size: 10 }),
      ])
      setLatest(latestResult)
      setHistory(historyResult.content || [])
    } catch (err) {
      if (err.message === 'UNAUTHORIZED') onUnauthorized()
      else setError(err.message || 'Unable to load telemetry')
    } finally {
      setLoading(false)
    }
  }, [onUnauthorized])

  useEffect(() => {
    if (selectedNodeId) loadTelemetry(selectedNodeId)
  }, [selectedNodeId, loadTelemetry])

  useEffect(() => {
    if (telemetryUpdate && String(telemetryUpdate.nodeId) === String(selectedNodeId)) {
      loadTelemetry(selectedNodeId)
    }
  }, [telemetryUpdate, selectedNodeId, loadTelemetry])

  const handleSimulate = async () => {
    if (!selectedNodeId) return
    setSimulating(true)
    setError('')
    setMessage('')
    try {
      await simulateNodeTelemetry(selectedNodeId)
      await loadTelemetry(selectedNodeId)
      setMessage('A simulated measurement was recorded successfully.')
    } catch (err) {
      if (err.message === 'UNAUTHORIZED') onUnauthorized()
      else setError(err.message || 'Unable to generate telemetry')
    } finally {
      setSimulating(false)
    }
  }

  const selectedNode = nodes.find((node) => String(node.id) === String(selectedNodeId))

  return (
    <section className="telemetry-panel">
      <div className="telemetry-panel-heading">
        <div>
          <h2>Grid Telemetry</h2>
          <p>Live measurements and recent telemetry history for registered grid nodes.</p>
        </div>
        <div className="telemetry-controls">
          <label htmlFor="telemetry-node-select">Grid node</label>
          <select id="telemetry-node-select" value={selectedNodeId} onChange={(event) => setSelectedNodeId(event.target.value)} disabled={!nodes.length}>
            {nodes.map((node) => <option key={node.id} value={node.id}>{node.code} — {node.name}</option>)}
          </select>
          <button type="button" className="telemetry-button" onClick={handleSimulate} disabled={!selectedNodeId || simulating || selectedNode?.status === 'OFFLINE'}>
            {simulating ? 'Generating…' : 'Generate sample reading'}
          </button>
        </div>
      </div>

      {!nodes.length && <p className="battery-message">Register a grid node before collecting telemetry.</p>}
      {error && <p className="battery-error">{error}</p>}
      {message && <p className="battery-success">{message}</p>}
      {loading && <p className="battery-message">Loading telemetry…</p>}

      {selectedNodeId && !loading && (
        <>
          {latest ? (
            <>
              <div className="telemetry-summary">
                <div className="telemetry-reading"><span>Voltage</span><strong>{formatValue(latest.voltage)} V</strong></div>
                <div className="telemetry-reading"><span>Current</span><strong>{formatValue(latest.current)} A</strong></div>
                <div className="telemetry-reading"><span>Active power</span><strong>{formatValue(latest.activePowerW / 1000)} kW</strong></div>
                <div className="telemetry-reading"><span>Frequency</span><strong>{formatValue(latest.frequency)} Hz</strong></div>
                <div className="telemetry-reading"><span>Temperature</span><strong>{formatValue(latest.temperature)} °C</strong></div>
                <div className="telemetry-reading"><span>Power factor</span><strong>{formatValue(latest.powerFactor, 3)}</strong></div>
              </div>
              <div className="telemetry-latest-meta">
                <span className={`telemetry-severity ${latest.severity?.toLowerCase()}`}>{latest.severity}</span>
                <span>Phase: {latest.phaseType?.replace('_', ' ')}</span>
                <span>Source: {latest.source}</span>
                <span>Measured: {new Date(latest.measuredAt).toLocaleString()}</span>
              </div>
              {latest.anomalies?.length > 0 && (
                <ul className="telemetry-anomalies">{latest.anomalies.map((anomaly) => <li key={anomaly}>{anomaly}</li>)}</ul>
              )}
            </>
          ) : <p className="battery-message">No measurements recorded for this node yet. Generate a sample reading or submit sensor data through the API.</p>}

          <h3 className="telemetry-history-title">Recent measurements</h3>
          <div className="battery-table-container">
            <table className="battery-table telemetry-history-table">
              <thead><tr><th>Measured at</th><th>Voltage</th><th>Current</th><th>Power (kW)</th><th>Frequency</th><th>Temperature</th><th>Severity</th></tr></thead>
              <tbody>
                {history.map((reading) => (
                  <tr key={reading.id}>
                    <td>{new Date(reading.measuredAt).toLocaleString()}</td>
                    <td>{formatValue(reading.voltage)} V</td>
                    <td>{formatValue(reading.current)} A</td>
                    <td>{formatValue(reading.activePowerW / 1000)} kW</td>
                    <td>{formatValue(reading.frequency)} Hz</td>
                    <td>{formatValue(reading.temperature)} °C</td>
                    <td><span className={`telemetry-severity ${reading.severity?.toLowerCase()}`}>{reading.severity}</span></td>
                  </tr>
                ))}
                {!history.length && <tr><td colSpan="7">No telemetry history available.</td></tr>}
              </tbody>
            </table>
          </div>
        </>
      )}
    </section>
  )
}

export default NodeTelemetryPanel
