import { useCallback, useEffect, useState } from 'react'
import { createGridNode, deleteGridNode, getGridNodes, updateGridNode } from '../services/api'

const emptyForm = { code: '', name: '', latitude: '', longitude: '', status: 'ACTIVE', description: '', ratedCapacityKw: '' }

export default function GridNodeManagement({ onUnauthorized, onNodesChanged }) {
  const [nodes, setNodes] = useState([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [query, setQuery] = useState('')
  const [status, setStatus] = useState('')
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  const load = useCallback(async () => {
    try {
      setBusy(true); setError('')
      const result = await getGridNodes({ page, size: 10, q: query, status })
      setNodes(result.content || [])
      setTotalPages(result.totalPages || 0)
    } catch (err) {
      if (err.message === 'UNAUTHORIZED') onUnauthorized?.()
      else setError(err.message || 'Unable to load grid nodes')
    } finally { setBusy(false) }
  }, [page, query, status, onUnauthorized])

  useEffect(() => { Promise.resolve().then(load) }, [load])

  const change = (event) => setForm(current => ({ ...current, [event.target.name]: event.target.value }))
  const submit = async (event) => {
    event.preventDefault(); setError('')
    const payload = { ...form, latitude: Number(form.latitude), longitude: Number(form.longitude), ratedCapacityKw: form.ratedCapacityKw === '' ? null : Number(form.ratedCapacityKw) }
    try {
      setBusy(true)
      if (editingId) await updateGridNode(editingId, payload)
      else await createGridNode(payload)
      setForm(emptyForm); setEditingId(null); await load(); onNodesChanged?.()
    } catch (err) {
      if (err.message === 'UNAUTHORIZED') onUnauthorized?.()
      else setError(err.message || 'Unable to save grid node')
    } finally { setBusy(false) }
  }

  const edit = (node) => {
    setEditingId(node.id)
    setForm({ code: node.code, name: node.name, latitude: String(node.latitude), longitude: String(node.longitude), status: node.status, description: node.description || '', ratedCapacityKw: node.ratedCapacityKw == null ? '' : String(node.ratedCapacityKw) })
  }

  const remove = async (node) => {
    if (!window.confirm(`Delete grid node ${node.code} (${node.name})?`)) return
    try { setBusy(true); await deleteGridNode(node.id); await load(); onNodesChanged?.() }
    catch (err) { if (err.message === 'UNAUTHORIZED') onUnauthorized?.(); else setError(err.message || 'Unable to delete grid node') }
    finally { setBusy(false) }
  }

  return <section className="grid-node-management">
    <div className="grid-node-heading"><div><h2>Grid Node Management</h2><p>Register, search, update and remove grid infrastructure nodes.</p></div></div>
    {error && <p className="grid-node-error" role="alert">{error}</p>}
    <form className="grid-node-form" onSubmit={submit}>
      <label>Node code<input name="code" value={form.code} onChange={change} maxLength="40" required placeholder="HYD-SUB-001" /></label>
      <label>Node name<input name="name" value={form.name} onChange={change} maxLength="120" required placeholder="Hyderabad Substation 1" /></label>
      <label>Latitude<input name="latitude" type="number" min="-90" max="90" step="any" value={form.latitude} onChange={change} required /></label>
      <label>Longitude<input name="longitude" type="number" min="-180" max="180" step="any" value={form.longitude} onChange={change} required /></label>
      <label>Status<select name="status" value={form.status} onChange={change}><option value="ACTIVE">ACTIVE</option><option value="WARNING">WARNING</option><option value="OFFLINE">OFFLINE</option></select></label>
      <label>Rated capacity (kW)<input name="ratedCapacityKw" type="number" min="0.01" step="any" value={form.ratedCapacityKw} onChange={change} /></label>
      <label className="grid-node-description">Description<input name="description" value={form.description} onChange={change} maxLength="500" /></label>
      <div className="grid-node-form-actions"><button type="submit" disabled={busy}>{busy ? 'Saving…' : editingId ? 'Update node' : 'Add node'}</button>{editingId && <button type="button" className="secondary" onClick={() => { setEditingId(null); setForm(emptyForm) }}>Cancel</button>}</div>
    </form>
    <div className="grid-node-toolbar"><input aria-label="Search nodes" placeholder="Search by node name or code" value={query} onChange={e => { setPage(0); setQuery(e.target.value) }} /><select aria-label="Filter by status" value={status} onChange={e => { setPage(0); setStatus(e.target.value) }}><option value="">All statuses</option><option value="ACTIVE">Active</option><option value="WARNING">Warning</option><option value="OFFLINE">Offline</option></select></div>
    <div className="battery-table-container"><table className="battery-table"><thead><tr><th>Code</th><th>Name</th><th>Coordinates</th><th>Status</th><th>Capacity (kW)</th><th>Actions</th></tr></thead><tbody>
      {nodes.map(node => <tr key={node.id}><td>{node.code}</td><td>{node.name}</td><td>{node.latitude}, {node.longitude}</td><td><span className={`node-status ${node.status.toLowerCase()}`}>{node.status}</span></td><td>{node.ratedCapacityKw ?? '—'}</td><td><button className="node-action" onClick={() => edit(node)}>Edit</button><button className="node-action danger" onClick={() => remove(node)} disabled={busy}>Delete</button></td></tr>)}
      {!busy && nodes.length === 0 && <tr><td colSpan="6">No grid nodes found.</td></tr>}
    </tbody></table></div>
    <div className="grid-node-pagination"><span>Page {totalPages === 0 ? 0 : page + 1} of {totalPages}</span><div><button className="secondary" disabled={page <= 0 || busy} onClick={() => setPage(p => p - 1)}>Previous</button><button className="secondary" disabled={page + 1 >= totalPages || busy} onClick={() => setPage(p => p + 1)}>Next</button></div></div>
  </section>
}
