import { useCallback, useEffect, useState } from 'react'

import StatCard from './StatCard'
import GridMap from './GridMap'
import EventLog from './EventLog'
import RegionalBalancing from './RegionalBalancing'
import GridNodeManagement from './GridNodeManagement'

import {
  getBatteries,
  processTelemetry,
  getGridNodes
} from '../services/api'

import {
  connectGridWebSocket,
  disconnectGridWebSocket
} from '../services/websocket'


function Dashboard({ onUnauthorized }) {

  const [batteries, setBatteries] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')
  const [processingId, setProcessingId] = useState(null)

  const [nodes, setNodes] = useState([])
  const [nodesLoading, setNodesLoading] = useState(true)
  const [nodesError, setNodesError] = useState('')

  const [events, setEvents] = useState([])


  const totalNodes = nodes.length

  const activeNodes = nodes.filter(
    (node) => node.status === 'ACTIVE'
  ).length

  const warningNodes = nodes.filter(
    (node) => node.status === 'WARNING'
  ).length

  const offlineNodes = nodes.filter(
    (node) => node.status === 'OFFLINE'
  ).length


  const fetchBatteries = useCallback(async () => {

    try {

      setLoading(true)
      setError('')

      const data = await getBatteries()

      console.log(
        'Battery data from backend:',
        data
      )

      setBatteries(data)

    } catch (error) {

      console.error(
        'Error fetching batteries:',
        error
      )

      if (error.message === 'UNAUTHORIZED') {
        onUnauthorized()
        return
      }

      setError('Unable to load battery data')

    } finally {

      setLoading(false)
    }
  }, [onUnauthorized])


  const fetchGridNodes = useCallback(async () => {
    try {
      setNodesLoading(true)
      setNodesError('')
      const result = await getGridNodes({ page: 0, size: 100 })
      setNodes(result.content || [])
    } catch (err) {
      if (err.message === 'UNAUTHORIZED') onUnauthorized()
      else setNodesError(err.message || 'Unable to load grid nodes')
    } finally {
      setNodesLoading(false)
    }
  }, [onUnauthorized])

  useEffect(() => {
    Promise.resolve().then(() => { fetchBatteries(); fetchGridNodes() })
  }, [fetchBatteries, fetchGridNodes])


  useEffect(() => {

    connectGridWebSocket((update) => {

      console.log(
        'Grid update received in Dashboard:',
        update
      )


      setNodes((currentNodes) => {

        const currentNode =
          currentNodes.find(
            (node) => node.id === update.nodeId
          )

        const previousStatus =
          currentNode
            ? currentNode.status
            : 'UNKNOWN'


        const updatedNodes = currentNodes.map((node) =>
          node.id === update.nodeId
            ? { ...node, status: update.status, powerOutput: update.powerOutput,
                powerConsumption: update.powerConsumption, powerGeneration: update.powerGeneration }
            : node
        )


        const newEvent = {

          id:
            Date.now() +
            Math.random(),

          nodeId: update.nodeId,

          previousStatus:
            previousStatus,

          status: update.status,

          powerConsumption:
            update.powerConsumption,

          powerGeneration:
            update.powerGeneration,

          time:
            new Date().toLocaleTimeString()
        }


		if (previousStatus !== update.status) {

		  setEvents((currentEvents) =>
		    [
		      newEvent,
		      ...currentEvents
		    ].slice(0, 10)
		  )

		}


        return updatedNodes
      })
    })


    return () => {

      disconnectGridWebSocket()

    }

  }, [])


  const handleTelemetry = async (batteryId) => {

    try {

      setProcessingId(batteryId)
      setError('')
      setSuccessMessage('')

      await processTelemetry(batteryId)

      await fetchBatteries()

      setSuccessMessage(
        `Telemetry processed successfully for Battery ${batteryId}`
      )

    } catch (error) {

      console.error(
        'Error processing telemetry:',
        error
      )

      if (error.message === 'UNAUTHORIZED') {
        onUnauthorized()
        return
      }

      setError(
        'Unable to process battery telemetry'
      )

    } finally {

      setProcessingId(null)
    }
  }


  return (
    <main className="dashboard">

      <h2>Grid Overview</h2>

      <div className="stats-container">

        <StatCard
          title="Total Nodes"
          value={totalNodes}
        />

        <StatCard
          title="Active Nodes"
          value={activeNodes}
        />

        <StatCard
          title="Warning Nodes"
          value={warningNodes}
        />

        <StatCard
          title="Offline Nodes"
          value={offlineNodes}
        />

      </div>


      <section className="battery-section">

        <h2>Battery Overview</h2>

        {successMessage && (
          <p className="battery-success">
            {successMessage}
          </p>
        )}

        {loading && (
          <p className="battery-message">
            Loading battery data...
          </p>
        )}

        {error && (
          <p className="battery-error">
            {error}
          </p>
        )}

        {!loading && !error && (

          <div className="battery-table-container">

            <table className="battery-table">

              <thead>

                <tr>
                  <th>ID</th>
                  <th>Battery Name</th>
                  <th>Battery Type</th>
                  <th>Capacity</th>
                  <th>Voltage</th>
                  <th>State</th>
                  <th>Action</th>
                </tr>

              </thead>


              <tbody>

                {batteries.map((battery) => (

                  <tr key={battery.id}>

                    <td>{battery.id}</td>

                    <td>
                      {battery.batteryName}
                    </td>

                    <td>
                      {battery.batteryType}
                    </td>

                    <td>
                      {battery.capacity}
                    </td>

                    <td>
                      {battery.voltage} V
                    </td>

                    <td>

                      <span
                        className={`battery-state ${
                          battery.state
                            ? battery.state.toLowerCase()
                            : 'not-assigned'
                        }`}
                      >
                        {battery.state ??
                          'Not Assigned'}
                      </span>

                    </td>

                    <td>

                      <button
                        className="telemetry-button"
                        onClick={() =>
                          handleTelemetry(
                            battery.id
                          )
                        }
                        disabled={
                          processingId ===
                          battery.id
                        }
                      >

                        {processingId ===
                        battery.id
                          ? 'Processing...'
                          : 'Process Telemetry'}

                      </button>

                    </td>

                  </tr>

                ))}

              </tbody>

            </table>

          </div>

        )}

      </section>


      {nodesLoading && <p className="battery-message">Loading grid nodes…</p>}
      {nodesError && <p className="battery-error">{nodesError}</p>}
      <GridNodeManagement onUnauthorized={onUnauthorized} onNodesChanged={fetchGridNodes} />
	  <GridMap nodes={nodes} />

	  <RegionalBalancing
	    onUnauthorized={onUnauthorized}
	  />

	  <EventLog events={events} />

    </main>
  )
}

export default Dashboard