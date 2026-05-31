import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { SensorDataLatest, AlarmItem, DispatchItem, SensorInfo, ThresholdConfig, WsSensorData, WsAlarmPayload, WsDispatchUpdate, WsBroadcast, WsSlipRisk } from '@/types'
import { useApi } from '@/composables/useApi'

function safeNumber(v: unknown, def: number = 0): number {
  if (v === null || v === undefined || typeof v !== 'number' || Number.isNaN(v)) return def
  return v
}

function safeString(v: unknown, def: string = ''): string {
  if (v === null || v === undefined) return def
  return String(v)
}

function sanitizeSensorData(data: unknown): SensorDataLatest {
  const d = data as any || {}
  return {
    sensorId: safeString(d.sensorId),
    areaName: safeString(d.areaName),
    water_level: safeNumber(d.water_level),
    humidity: safeNumber(d.humidity),
    status: d.status === 'warning' || d.status === 'alarm' ? d.status : 'normal',
    timestamp: safeString(d.timestamp),
  }
}

function sanitizeAlarmItem(data: unknown): AlarmItem {
  const d = data as any || {}
  return {
    id: safeNumber(d.id) as number,
    sensorId: safeString(d.sensorId),
    areaName: safeString(d.areaName),
    water_level: safeNumber(d.water_level),
    humidity: safeNumber(d.humidity),
    threshold: safeNumber(d.threshold),
    status: d.status === 'confirmed' || d.status === 'resolved' ? d.status : 'pending',
    createdAt: safeString(d.createdAt),
    confirmedAt: d.confirmedAt ? String(d.confirmedAt) : null,
    confirmedBy: d.confirmedBy ? String(d.confirmedBy) : null,
  }
}

function sanitizeThresholdConfig(data: unknown): ThresholdConfig {
  const d = data as any || {}
  return {
    areaName: safeString(d.areaName),
    water_level_threshold: safeNumber(d.water_level_threshold, 5),
    humidityThreshold: safeNumber(d.humidityThreshold, 80),
  }
}

export const useSensorStore = defineStore('sensor', () => {
  const api = useApi()

  const sensorDataList = ref<SensorDataLatest[]>([])
  const alarmList = ref<AlarmItem[]>([])
  const dispatchList = ref<DispatchItem[]>([])
  const sensorList = ref<SensorInfo[]>([])
  const thresholdList = ref<ThresholdConfig[]>([])
  const broadcastList = ref<WsBroadcast[]>([])
  const slipRiskActive = ref(false)
  const slipRiskData = ref<WsSlipRisk | null>(null)

  const pendingAlarms = computed(() => alarmList.value.filter(a => a.status === 'pending'))
  const pendingAlarmCount = computed(() => pendingAlarms.value.length)

  const pendingDispatches = computed(() => dispatchList.value.filter(d => d.status === 'pending'))
  const processingDispatches = computed(() => dispatchList.value.filter(d => d.status === 'processing'))
  const completedDispatches = computed(() => dispatchList.value.filter(d => d.status === 'completed'))

  async function fetchLatestSensorData() {
    try {
      const res = await api.getLatestSensorData()
      if (res.code === 0 && Array.isArray(res.data)) {
        sensorDataList.value = res.data.map(sanitizeSensorData)
      } else {
        sensorDataList.value = []
      }
    } catch (e) {
      console.error('Failed to fetch sensor data', e)
      sensorDataList.value = []
    }
  }

  async function fetchAlarms(params?: { page?: number; size?: number; area?: string; status?: string }) {
    try {
      const res = await api.getAlarms(params || {})
      if (res.code === 0) {
        let arr: unknown[] = []
        if (Array.isArray(res.data)) {
          arr = res.data
        } else if (res.data && Array.isArray((res.data as any).items)) {
          arr = (res.data as any).items
        }
        alarmList.value = arr.map(sanitizeAlarmItem)
      } else {
        alarmList.value = []
      }
    } catch (e) {
      console.error('Failed to fetch alarms', e)
      alarmList.value = []
    }
  }

  async function confirmAlarm(id: number, confirmedBy: string = 'admin') {
    try {
      const res = await api.confirmAlarm(id, confirmedBy)
      if (res.code === 0) {
        const alarm = alarmList.value.find(a => a.id === id)
        if (alarm) {
          alarm.status = 'confirmed'
          alarm.confirmedBy = confirmedBy
          alarm.confirmedAt = new Date().toISOString()
        }
      }
    } catch (e) {
      console.error('Failed to confirm alarm', e)
    }
  }

  async function fetchDispatches(params?: { page?: number; size?: number; status?: string }) {
    try {
      const res = await api.getDispatches(params || {})
      if (res.code === 0) {
        let arr: unknown[] = []
        if (Array.isArray(res.data)) {
          arr = res.data
        } else if (res.data && Array.isArray((res.data as any).items)) {
          arr = (res.data as any).items
        }
        dispatchList.value = arr as DispatchItem[]
      } else {
        dispatchList.value = []
      }
    } catch (e) {
      console.error('Failed to fetch dispatches', e)
      dispatchList.value = []
    }
  }

  async function updateDispatchStatus(id: number, status: 'processing' | 'completed', remark?: string) {
    try {
      const res = await api.updateDispatchStatus(id, status, remark)
      if (res.code === 0) {
        const dispatch = dispatchList.value.find(d => d.id === id)
        if (dispatch) {
          dispatch.status = status
          if (status === 'processing') dispatch.startedAt = new Date().toISOString()
          if (status === 'completed') dispatch.completedAt = new Date().toISOString()
          if (remark) dispatch.remark = remark
        }
      }
    } catch (e) {
      console.error('Failed to update dispatch status', e)
    }
  }

  async function fetchSensors() {
    try {
      const res = await api.getSensors()
      if (res.code === 0 && Array.isArray(res.data)) {
        sensorList.value = res.data as SensorInfo[]
      } else {
        sensorList.value = []
      }
    } catch (e) {
      console.error('Failed to fetch sensors', e)
      sensorList.value = []
    }
  }

  async function updateSensor(id: number, data: Partial<Pick<SensorInfo, 'areaName' | 'threshold' | 'x' | 'y'>>) {
    try {
      const res = await api.updateSensor(id, data)
      if (res.code === 0) {
        const sensor = sensorList.value.find(s => s.id === id)
        if (sensor) {
          Object.assign(sensor, data)
        }
      }
    } catch (e) {
      console.error('Failed to update sensor', e)
    }
  }

  async function fetchThresholds() {
    try {
      const res = await api.getThresholds()
      if (res.code === 0 && Array.isArray(res.data)) {
        thresholdList.value = res.data.map(sanitizeThresholdConfig)
      } else {
        thresholdList.value = []
      }
    } catch (e) {
      console.error('Failed to fetch thresholds', e)
      thresholdList.value = []
    }
  }

  async function updateThreshold(data: ThresholdConfig) {
    try {
      const res = await api.updateThreshold(data)
      if (res.code === 0) {
        const idx = thresholdList.value.findIndex(t => t.areaName === data.areaName)
        if (idx !== -1) {
          thresholdList.value[idx] = sanitizeThresholdConfig(data)
        }
      }
    } catch (e) {
      console.error('Failed to update threshold', e)
    }
  }

  function handleWsSensorData(data: unknown) {
    const clean = sanitizeSensorData(data)
    if (!clean.sensorId) return
    const idx = sensorDataList.value.findIndex(s => s.sensorId === clean.sensorId)
    if (idx !== -1) {
      sensorDataList.value[idx] = clean
    } else {
      sensorDataList.value.push(clean)
    }
  }

  function handleWsAlarm(data: unknown) {
    const d = data as any || {}
    if (!d || d.alarmId === null || d.alarmId === undefined) return
    const cleanData = sanitizeAlarmItem({
      id: d.alarmId,
      sensorId: d.sensorId,
      areaName: d.areaName,
      water_level: d.water_level,
      humidity: d.humidity,
      threshold: 0,
      status: 'pending',
      createdAt: d.timestamp,
      confirmedAt: null,
      confirmedBy: null,
    })
    const exists = alarmList.value.some(a => a.id === cleanData.id)
    if (!exists) {
      alarmList.value.unshift(cleanData)
    }
  }

  function handleWsDispatchUpdate(data: unknown) {
    const d = data as any || {}
    if (!d || d.dispatchId === null || d.dispatchId === undefined) return
    const dispatch = dispatchList.value.find(dd => dd.id === d.dispatchId)
    if (dispatch) {
      dispatch.status = d.status === 'processing' || d.status === 'completed' ? d.status : dispatch.status
      if (d.status === 'processing') dispatch.startedAt = d.timestamp || new Date().toISOString()
      if (d.status === 'completed') dispatch.completedAt = d.timestamp || new Date().toISOString()
    }
  }

  function handleWsBroadcast(data: unknown) {
    const d = data as any || {}
    const clean = {
      id: safeNumber(d.id),
      type: safeString(d.type),
      message: safeString(d.message),
      level: safeString(d.level),
      areaName: safeString(d.areaName),
      createdAt: safeString(d.createdAt) || safeString(d.timestamp),
    }
    if (!clean.id) return
    const exists = broadcastList.value.some(b => b.id === clean.id)
    if (!exists) {
      broadcastList.value.unshift(clean)
      if (broadcastList.value.length > 50) {
        broadcastList.value.pop()
      }
    }
  }

  function handleWsSlipRisk(data: unknown) {
    const d = data as any || {}
    slipRiskData.value = {
      area_name: safeString(d.area_name),
      risk_level: (d.risk_level === 'high' || d.risk_level === 'medium') ? d.risk_level : 'low',
      humidity_trend: safeNumber(d.humidity_trend),
      foot_traffic: safeNumber(d.foot_traffic),
      weather_condition: safeString(d.weather_condition),
      message: safeString(d.message),
      timestamp: safeString(d.timestamp),
    }
    slipRiskActive.value = d.risk_level === 'high'
  }

  function dismissSlipRisk() {
    slipRiskActive.value = false
  }

  return {
    sensorDataList,
    alarmList,
    dispatchList,
    sensorList,
    thresholdList,
    broadcastList,
    slipRiskActive,
    slipRiskData,
    pendingAlarms,
    pendingAlarmCount,
    pendingDispatches,
    processingDispatches,
    completedDispatches,
    fetchLatestSensorData,
    fetchAlarms,
    confirmAlarm,
    fetchDispatches,
    updateDispatchStatus,
    fetchSensors,
    updateSensor,
    fetchThresholds,
    updateThreshold,
    handleWsSensorData,
    handleWsAlarm,
    handleWsDispatchUpdate,
    handleWsBroadcast,
    handleWsSlipRisk,
    dismissSlipRisk,
    loading: api.loading,
  }
})
