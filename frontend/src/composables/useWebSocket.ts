import { ref, onUnmounted } from 'vue'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import type { WsMessage, WsSensorData, WsAlarmPayload, WsDispatchUpdate, WsBroadcast, WsSlipRisk } from '@/types'

type MessageHandler = {
  sensorData?: (data: WsSensorData) => void
  alarm?: (data: WsAlarmPayload) => void
  dispatchUpdate?: (data: WsDispatchUpdate) => void
  broadcast?: (data: WsBroadcast) => void
  slipRisk?: (data: WsSlipRisk) => void
}

export function useWebSocket() {
  const connected = ref(false)
  const error = ref<string | null>(null)
  let stompClient: Client | null = null
  let handlers: MessageHandler = {}

  function connect(url: string = '/ws') {
    if (stompClient?.active) return

    stompClient = new Client({
      webSocketFactory: () => new SockJS(url),
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        connected.value = true
        error.value = null
        subscribeAll()
      },
      onDisconnect: () => {
        connected.value = false
      },
      onStompError: (frame) => {
        error.value = frame.headers['message'] || 'STOMP error'
        connected.value = false
      },
    })

    stompClient.activate()
  }

  function subscribeAll() {
    if (!stompClient) return

    stompClient.subscribe('/topic/sensor-data', (message) => {
      try {
        const wsMsg: WsMessage = JSON.parse(message.body)
        if (wsMsg.type === 'SENSOR_DATA') {
          handlers.sensorData?.(wsMsg.payload as WsSensorData)
        }
      } catch (e) {
        console.error('Failed to parse sensor data message', e)
      }
    })

    stompClient.subscribe('/topic/alarm', (message) => {
      try {
        const wsMsg: WsMessage = JSON.parse(message.body)
        if (wsMsg.type === 'ALARM') {
          handlers.alarm?.(wsMsg.payload as WsAlarmPayload)
        }
      } catch (e) {
        console.error('Failed to parse alarm message', e)
      }
    })

    stompClient.subscribe('/topic/dispatch', (message) => {
      try {
        const wsMsg: WsMessage = JSON.parse(message.body)
        if (wsMsg.type === 'DISPATCH_UPDATE') {
          handlers.dispatchUpdate?.(wsMsg.payload as WsDispatchUpdate)
        }
      } catch (e) {
        console.error('Failed to parse dispatch message', e)
      }
    })

    stompClient.subscribe('/topic/broadcast', (message) => {
      try {
        const wsMsg: WsMessage = JSON.parse(message.body)
        if (wsMsg.type === 'BROADCAST') {
          handlers.broadcast?.(wsMsg.payload as WsBroadcast)
        }
      } catch (e) {
        console.error('Failed to parse broadcast message', e)
      }
    })

    stompClient.subscribe('/topic/slip-risk', (message) => {
      try {
        const wsMsg: WsMessage = JSON.parse(message.body)
        if (wsMsg.type === 'SLIP_RISK') {
          handlers.slipRisk?.(wsMsg.payload as WsSlipRisk)
        }
      } catch (e) {
        console.error('Failed to parse slip risk message', e)
      }
    })
  }

  function disconnect() {
    if (stompClient?.active) {
      stompClient.deactivate()
    }
    stompClient = null
    connected.value = false
  }

  function onMessage(newHandlers: MessageHandler) {
    handlers = { ...handlers, ...newHandlers }
  }

  onUnmounted(() => {
    disconnect()
  })

  return {
    connected,
    error,
    connect,
    disconnect,
    onMessage,
  }
}
