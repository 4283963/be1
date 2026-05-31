export interface SensorDataReport {
  sensorId: string
  water_level: number
  humidity: number
  timestamp: string
}

export interface SensorDataLatest {
  sensorId: string
  areaName: string
  water_level: number
  humidity: number
  status: 'normal' | 'warning' | 'alarm'
  timestamp: string
}

export interface AlarmItem {
  id: number
  sensorId: string
  areaName: string
  water_level: number
  humidity: number
  threshold: number
  status: 'pending' | 'confirmed' | 'resolved'
  createdAt: string
  confirmedAt: string | null
  confirmedBy: string | null
}

export interface DispatchItem {
  id: number
  alarmId: number
  areaName: string
  cleanerName: string
  status: 'pending' | 'processing' | 'completed'
  createdAt: string
  startedAt: string | null
  completedAt: string | null
  remark: string | null
}

export interface SensorInfo {
  id: number
  sensorId: string
  areaName: string
  type: 'water_depth' | 'humidity'
  status: 'online' | 'offline'
  threshold: number
  x: number
  y: number
}

export interface ThresholdConfig {
  areaName: string
  water_level_threshold: number
  humidityThreshold: number
}

export interface ApiResponse<T> {
  code: number
  message?: string
  data: T
}

export interface PaginatedData<T> {
  total: number
  items: T[]
}

export interface SensorDataResponse {
  code: number
  message: string
  alarmTriggered: boolean
}

export interface WsSensorData {
  sensorId: string
  areaName: string
  water_level: number
  humidity: number
  status: 'normal' | 'warning' | 'alarm'
  timestamp: string
}

export interface WsAlarmPayload {
  alarmId: number
  sensorId: string
  areaName: string
  water_level: number
  humidity: number
  dispatchId: number
  timestamp: string
}

export interface WsDispatchUpdate {
  dispatchId: number
  status: 'pending' | 'processing' | 'completed'
  timestamp: string
}

export interface WsBroadcast {
  id: number
  type: string
  message: string
  level: string
  areaName: string
  createdAt: string
}

export interface WsSlipRisk {
  area_name: string
  risk_level: 'low' | 'medium' | 'high'
  humidity_trend: number
  foot_traffic: number
  weather_condition: string
  message: string
  timestamp: string
}

export interface WsMessage {
  type: 'SENSOR_DATA' | 'ALARM' | 'DISPATCH_UPDATE' | 'BROADCAST' | 'SLIP_RISK'
  payload: WsSensorData | WsAlarmPayload | WsDispatchUpdate | WsBroadcast | WsSlipRisk
}
