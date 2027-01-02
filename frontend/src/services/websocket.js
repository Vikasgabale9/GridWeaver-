import { Client } from '@stomp/stompjs'

let stompClient = null

function getBrokerUrl() {
  if (import.meta.env.VITE_WS_URL) return import.meta.env.VITE_WS_URL
  const apiUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
  return `${apiUrl.replace(/^http/, 'ws').replace(/\/$/, '')}/ws`
}

export function connectGridWebSocket(onGridUpdate, onTelemetryUpdate = () => {}, onBatteryEvent = () => {}) {
  if (stompClient?.active) return

  stompClient = new Client({
    brokerURL: getBrokerUrl(),
    reconnectDelay: 5000,
    onConnect: () => {
      stompClient.subscribe('/topic/grid', (message) => {
        try { onGridUpdate(JSON.parse(message.body)) }
        catch (error) { console.error('Invalid grid update message', error) }
      })
      stompClient.subscribe('/topic/telemetry', (message) => {
        try { onTelemetryUpdate(JSON.parse(message.body)) }
        catch (error) { console.error('Invalid telemetry message', error) }
      })
      stompClient.subscribe('/topic/batteries', (message) => {
        try { onBatteryEvent(JSON.parse(message.body)) }
        catch (error) { console.error('Invalid battery event message', error) }
      })
    },
    onStompError: (frame) => console.error('WebSocket STOMP error:', frame.headers.message),
    onWebSocketError: (error) => console.error('WebSocket error:', error),
  })

  stompClient.activate()
}

export function disconnectGridWebSocket() {
  if (stompClient) {
    stompClient.deactivate()
    stompClient = null
  }
}
