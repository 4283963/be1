import { ref } from 'vue'
import type { ApiResponse, SensorDataLatest, AlarmItem, DispatchItem, SensorInfo, ThresholdConfig, PaginatedData, SensorDataResponse } from '@/types'

const BASE_URL = import.meta.env.VITE_API_BASE_URL || ''

async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${BASE_URL}${url}`, {
    headers: {
      'Content-Type': 'application/json',
    },
    ...options,
  })
  if (!res.ok) {
    throw new Error(`HTTP ${res.status}: ${res.statusText}`)
  }
  return res.json()
}

export function useApi() {
  const loading = ref(false)

  async function getLatestSensorData(): Promise<ApiResponse<SensorDataLatest[]>> {
    loading.value = true
    try {
      return await request<ApiResponse<SensorDataLatest[]>>('/api/sensor-data/latest')
    } finally {
      loading.value = false
    }
  }

  async function getAlarms(params: { page?: number; size?: number; area?: string; status?: string }): Promise<ApiResponse<PaginatedData<AlarmItem>>> {
    loading.value = true
    try {
      const query = new URLSearchParams()
      if (params.page) query.set('page', String(params.page))
      if (params.size) query.set('size', String(params.size))
      if (params.area) query.set('area', params.area)
      if (params.status) query.set('status', params.status)
      return await request<ApiResponse<PaginatedData<AlarmItem>>>(`/api/alarms?${query.toString()}`)
    } finally {
      loading.value = false
    }
  }

  async function confirmAlarm(id: number, confirmedBy: string): Promise<ApiResponse<null>> {
    return request<ApiResponse<null>>((`/api/alarms/${id}/confirm`), {
      method: 'PUT',
      body: JSON.stringify({ confirmedBy }),
    })
  }

  async function getDispatches(params: { page?: number; size?: number; status?: string }): Promise<ApiResponse<PaginatedData<DispatchItem>>> {
    loading.value = true
    try {
      const query = new URLSearchParams()
      if (params.page) query.set('page', String(params.page))
      if (params.size) query.set('size', String(params.size))
      if (params.status) query.set('status', params.status)
      return await request<ApiResponse<PaginatedData<DispatchItem>>>(`/api/dispatches?${query.toString()}`)
    } finally {
      loading.value = false
    }
  }

  async function updateDispatchStatus(id: number, status: 'processing' | 'completed', remark?: string): Promise<ApiResponse<null>> {
    return request<ApiResponse<null>>(`/api/dispatches/${id}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status, remark }),
    })
  }

  async function getSensors(): Promise<ApiResponse<SensorInfo[]>> {
    loading.value = true
    try {
      return await request<ApiResponse<SensorInfo[]>>('/api/sensors')
    } finally {
      loading.value = false
    }
  }

  async function updateSensor(id: number, data: Partial<Pick<SensorInfo, 'areaName' | 'threshold' | 'x' | 'y'>>): Promise<ApiResponse<null>> {
    return request<ApiResponse<null>>(`/api/sensors/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    })
  }

  async function getThresholds(): Promise<ApiResponse<ThresholdConfig[]>> {
    loading.value = true
    try {
      return await request<ApiResponse<ThresholdConfig[]>>('/api/settings/thresholds')
    } finally {
      loading.value = false
    }
  }

  async function updateThreshold(data: ThresholdConfig): Promise<ApiResponse<null>> {
    return request<ApiResponse<null>>('/api/settings/thresholds', {
      method: 'PUT',
      body: JSON.stringify(data),
    })
  }

  return {
    loading,
    getLatestSensorData,
    getAlarms,
    confirmAlarm,
    getDispatches,
    updateDispatchStatus,
    getSensors,
    updateSensor,
    getThresholds,
    updateThreshold,
  }
}
