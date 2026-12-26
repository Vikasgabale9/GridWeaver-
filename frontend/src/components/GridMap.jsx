import { useEffect, useState } from 'react'

import {
  MapContainer,
  TileLayer,
  CircleMarker,
  Popup,
  useMap
} from 'react-leaflet'

import 'leaflet/dist/leaflet.css'
import L from 'leaflet'

import MapLegend from './MapLegend'
import HeatmapLayer from './HeatmapLayer'



function FitGridNodes({ nodes }) {
  const map = useMap()
  const coordinateKey = nodes.map(node => `${node.id}:${node.latitude}:${node.longitude}`).join('|')

  useEffect(() => {
    if (!coordinateKey) return
    const points = coordinateKey.split('|').map(entry => {
      const [, latitude, longitude] = entry.split(':')
      return [Number(latitude), Number(longitude)]
    })
    const bounds = L.latLngBounds(points)
    if (!bounds.isValid()) return
    if (points.length === 1) map.setView(bounds.getCenter(), 12)
    else map.fitBounds(bounds.pad(0.15), { maxZoom: 12 })
  }, [map, coordinateKey])

  return null
}

function GridMap({ nodes }) {

  const [heatmapMode, setHeatmapMode] =
    useState('consumption')

  const [showHeatmap, setShowHeatmap] =
    useState(false)


  const getStatusColor = (status) => {

    if (status === 'ACTIVE') {
      return 'green'
    }

    if (status === 'WARNING') {
      return 'orange'
    }

    if (status === 'OFFLINE') {
      return 'red'
    }

    return 'gray'
  }


  return (
    <div className="map-section">

      <div className="map-header">

        <h2>Microgrid Map</h2>

        <div className="heatmap-controls">

          <button
            className="heatmap-button"
            onClick={() =>
              setShowHeatmap(
                (current) => !current
              )
            }
          >
            {showHeatmap
              ? 'Hide Heatmap'
              : 'Show Heatmap'}
          </button>


          {showHeatmap && (

            <select
              className="heatmap-select"
              value={heatmapMode}
              onChange={(event) =>
                setHeatmapMode(
                  event.target.value
                )
              }
            >

              <option value="consumption">
                Power Consumption
              </option>

              <option value="generation">
                Power Generation
              </option>

            </select>

          )}

        </div>

      </div>


      <MapContainer
        center={nodes.length > 0 ? [nodes[0].latitude, nodes[0].longitude] : [17.3850, 78.4867]}
        zoom={12}
        style={{
          height: '450px',
          width: '100%'
        }}
      >

        <FitGridNodes nodes={nodes} />

        <TileLayer
          attribution='&copy; OpenStreetMap contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />


        {showHeatmap && (

          <HeatmapLayer
            nodes={nodes}
            mode={heatmapMode}
          />

        )}


        {nodes.map((node) => (

          <CircleMarker
            key={node.id}
            center={[
              node.latitude,
              node.longitude
            ]}
            radius={10}
            pathOptions={{
              color:
                getStatusColor(node.status),

              fillColor:
                getStatusColor(node.status),

              fillOpacity: 0.8
            }}
          >

            <Popup>

              <strong>
                {node.name}
              </strong>

              <br />

              Status: {node.status}


              {node.powerOutput !== undefined && (
                <>
                  <br />
                  Power Output: {node.powerOutput}
                </>
              )}


              {node.powerConsumption !== undefined && (
                <>
                  <br />
                  Power Consumption:{' '}
                  {node.powerConsumption}
                </>
              )}


              {node.powerGeneration !== undefined && (
                <>
                  <br />
                  Power Generation:{' '}
                  {node.powerGeneration}
                </>
              )}

            </Popup>

          </CircleMarker>

        ))}

      </MapContainer>

      <MapLegend />

    </div>
  )
}

export default GridMap