<template>
  <div class="h-full flex flex-col p-4 gap-4">
    <header class="flex items-center justify-between shrink-0">
      <div class="flex items-center gap-4">
        <h1 class="text-xl font-bold text-white">超市安全防范监控大屏</h1>
        <div class="flex items-center gap-2 px-3 py-1 rounded-full bg-alarm-red/10 border border-alarm-red/30" v-if="store.pendingAlarmCount > 0">
          <Bell class="w-4 h-4 text-alarm-red animate-pulse" />
          <span class="text-alarm-red text-sm font-medium">{{ store.pendingAlarmCount }} 条报警</span>
        </div>
        <div class="flex items-center gap-2 px-3 py-1 rounded-full bg-warn-yellow/10 border border-warn-yellow/30 animate-pulse" v-if="store.slipRiskActive">
          <AlertTriangle class="w-4 h-4 text-warn-yellow" />
          <span class="text-warn-yellow text-sm font-medium">滑倒风险预警</span>
        </div>
      </div>
      <div class="flex items-center gap-4">
        <div class="flex items-center gap-2">
          <CloudRain class="w-4 h-4" :class="weatherInfo.rainyOrPlum ? 'text-cyan-accent' : 'text-gray-500'" />
          <span class="text-sm" :class="weatherInfo.rainyOrPlum ? 'text-cyan-accent' : 'text-gray-400'">
            {{ weatherInfo.weather === 'rainy' ? '雨天' : weatherInfo.plumRainSeason ? '梅雨季' : '晴天' }}
          </span>
        </div>
        <div class="flex items-center gap-2">
          <div class="w-2 h-2 rounded-full" :class="wsConnected ? 'bg-safe-green' : 'bg-alarm-red'"></div>
          <span class="text-sm text-gray-400">{{ wsConnected ? '已连接' : '未连接' }}</span>
        </div>
        <span class="mono-num text-cyan-accent text-lg">{{ currentTime }}</span>
      </div>
    </header>

    <div class="flex-1 flex gap-4 min-h-0">
      <div class="flex-1 card-glow rounded-xl bg-dark-card p-4 overflow-hidden">
        <h2 class="text-sm font-medium text-gray-400 mb-3">超市平面布局</h2>
        <svg viewBox="0 0 800 550" class="w-full h-full" preserveAspectRatio="xMidYMid meet">
          <rect x="0" y="0" width="800" height="550" fill="#0A1628" rx="8" />

          <rect
            x="250"
            y="480"
            width="300"
            height="60"
            :fill="store.slipRiskActive ? '#FFD60033' : '#111D33'"
            :stroke="store.slipRiskActive ? '#FFD600' : '#1A2D4A'"
            stroke-width="2"
            rx="6"
            :class="{ 'animate-pulse': store.slipRiskActive }"
          />
          <text x="400" y="518" text-anchor="middle" :fill="store.slipRiskActive ? '#FFD600' : '#8B9AB5'" font-size="16" font-weight="bold">
            超市大门口
          </text>
          <text x="400" y="535" text-anchor="middle" fill="#667892" font-size="11">
            {{ store.slipRiskActive ? '⚠️ 请铺设防滑地毯' : '入口区域' }}
          </text>

          <rect x="30" y="30" width="360" height="420" fill="#111D33" rx="6" stroke="#1A2D4A" stroke-width="1" />
          <text x="210" y="60" text-anchor="middle" fill="#00E5FF" font-size="18" font-weight="bold">A区</text>

          <rect x="410" y="30" width="360" height="420" fill="#111D33" rx="6" stroke="#1A2D4A" stroke-width="1" />
          <text x="590" y="60" text-anchor="middle" fill="#00E5FF" font-size="18" font-weight="bold">B区</text>

          <g v-for="sensor in store.sensorDataList" :key="sensor.sensorId">
            <rect
              :x="getSensorX(sensor.sensorId) - 40"
              :y="getSensorY(sensor.sensorId) - 20"
              width="80"
              height="40"
              :fill="getStatusFill(sensor.status)"
              :stroke="getStatusStroke(sensor.status)"
              stroke-width="2"
              rx="6"
              class="transition-all duration-500"
            />
            <text
              :x="getSensorX(sensor.sensorId)"
              :y="getSensorY(sensor.sensorId) - 2"
              text-anchor="middle"
              fill="white"
              font-size="10"
              font-weight="bold"
            >{{ sensor.sensorId }}</text>
            <text
              :x="getSensorX(sensor.sensorId)"
              :y="getSensorY(sensor.sensorId) + 12"
              text-anchor="middle"
              fill="white"
              font-size="9"
            >{{ (sensor.water_level ?? 0).toFixed(1) }}mm</text>
          </g>

          <g v-for="sensor in store.sensorList" :key="'info-' + sensor.sensorId">
            <circle
              :cx="sensor.x * 0.9 + 30"
              :cy="sensor.y * 0.75 + 60"
              r="6"
              :fill="getStatusFill(getSensorStatus(sensor.sensorId))"
              :class="{ 'animate-ping': getSensorStatus(sensor.sensorId) === 'alarm' }"
              class="transition-all duration-500"
            />
          </g>
        </svg>
      </div>

      <div class="w-[420px] flex flex-col gap-4 shrink-0">
        <div class="flex-1 overflow-auto">
          <h2 class="text-sm font-medium text-gray-400 mb-3">传感器实时数据</h2>
          <div class="grid grid-cols-2 gap-3">
            <SensorCard
              v-for="sensor in store.sensorDataList"
              :key="sensor.sensorId"
              :data="sensor"
            />
          </div>
          <div v-if="store.sensorDataList.length === 0" class="text-center text-gray-500 py-8">
            暂无传感器数据
          </div>
        </div>

        <div class="card-glow rounded-xl bg-dark-card p-4 max-h-[120px] overflow-auto shrink-0" v-if="store.slipRiskActive && store.slipRiskData">
          <h2 class="text-sm font-medium text-warn-yellow mb-2">
            <AlertTriangle class="w-4 h-4 inline mr-2" />
            滑倒风险预警
          </h2>
          <p class="text-sm text-gray-300">{{ store.slipRiskData.message }}</p>
          <p class="text-xs text-gray-500 mt-1">
            天气: {{ store.slipRiskData.weather_condition }} |
            人流: {{ store.slipRiskData.foot_traffic }}次 |
            湿度趋势: +{{ store.slipRiskData.humidity_trend.toFixed(1) }}%
          </p>
        </div>

        <div class="card-glow rounded-xl bg-dark-card p-4 max-h-[180px] overflow-auto shrink-0">
          <h2 class="text-sm font-medium text-gray-400 mb-3">最近派单</h2>
          <div class="space-y-2">
            <div
              v-for="dispatch in recentDispatches"
              :key="dispatch.id"
              class="flex items-center justify-between py-2 px-3 rounded-lg bg-dark-bg/50"
            >
              <div class="flex items-center gap-2">
                <div class="w-2 h-2 rounded-full" :class="dispatchStatusDot(dispatch.status)"></div>
                <span class="text-sm text-gray-300">{{ dispatch.areaName }}</span>
              </div>
              <div class="flex items-center gap-3">
                <span class="text-xs text-gray-500">{{ dispatch.cleanerName }}</span>
                <StatusBadge :status="dispatch.status" />
              </div>
            </div>
          </div>
          <div v-if="recentDispatches.length === 0" class="text-center text-gray-500 py-4 text-sm">
            暂无派单记录
          </div>
        </div>
      </div>
    </div>

    <AlarmPopup
      :visible="alarmPopupVisible"
      :alarm="currentAlarm"
      @close="alarmPopupVisible = false"
      @confirm="handleConfirmAlarm"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { Bell, AlertTriangle, CloudRain } from 'lucide-vue-next'
import { useSensorStore } from '@/stores/sensor'
import { useWebSocket } from '@/composables/useWebSocket'
import type { WsAlarmPayload } from '@/types'
import SensorCard from '@/components/SensorCard.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import AlarmPopup from '@/components/AlarmPopup.vue'

const store = useSensorStore()
const { connected: wsConnected, connect, onMessage } = useWebSocket()

const currentTime = ref('')
const alarmPopupVisible = ref(false)
const weatherInfo = ref({
  weather: 'sunny',
  plumRainSeason: false,
  rainyOrPlum: false,
})
const currentAlarm = ref<WsAlarmPayload>({
  alarmId: 0,
  sensorId: '',
  areaName: '',
  water_level: 0,
  humidity: 0,
  dispatchId: 0,
  timestamp: '',
})

const recentDispatches = computed(() => store.dispatchList.slice(0, 10))

const sensorPositions: Record<string, { x: number; y: number }> = {
  'SENSOR-A1': { x: 130, y: 150 },
  'SENSOR-A2': { x: 290, y: 150 },
  'SENSOR-A3': { x: 460, y: 150 },
  'SENSOR-A4': { x: 620, y: 150 },
  'SENSOR-B1': { x: 130, y: 300 },
  'SENSOR-B2': { x: 290, y: 300 },
  'SENSOR-B3': { x: 460, y: 300 },
  'SENSOR-B4': { x: 620, y: 300 },
  'SENSOR-ENTRANCE': { x: 400, y: 400 },
}

function getSensorX(id: string): number {
  return sensorPositions[id]?.x ?? 100
}

function getSensorY(id: string): number {
  return sensorPositions[id]?.y ?? 200
}

function getSensorStatus(id: string): string {
  const data = store.sensorDataList.find(s => s.sensorId === id)
  return data?.status ?? 'normal'
}

function getStatusFill(status: string): string {
  if (status === 'alarm') return '#FF174433'
  if (status === 'warning') return '#FFD60033'
  return '#00C85333'
}

function getStatusStroke(status: string): string {
  if (status === 'alarm') return '#FF1744'
  if (status === 'warning') return '#FFD600'
  return '#00C853'
}

function dispatchStatusDot(status: string): string {
  if (status === 'completed') return 'bg-safe-green'
  if (status === 'processing') return 'bg-cyan-accent'
  return 'bg-warn-yellow'
}

function handleConfirmAlarm() {
  if (currentAlarm.value.alarmId) {
    store.confirmAlarm(currentAlarm.value.alarmId)
  }
  alarmPopupVisible.value = false
}

let timer: ReturnType<typeof setInterval>
let weatherTimer: ReturnType<typeof setInterval>

function updateTime() {
  currentTime.value = new Date().toLocaleString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false,
  })
}

async function fetchWeatherStatus() {
  try {
    const res = await fetch('/api/weather-status')
    const json = await res.json()
    if (json.code === 0 && json.data) {
      weatherInfo.value = json.data
    }
  } catch (e) {
    console.error('Failed to fetch weather status', e)
  }
}

onMounted(async () => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  weatherTimer = setInterval(fetchWeatherStatus, 30000)

  await Promise.all([
    store.fetchLatestSensorData(),
    store.fetchDispatches(),
    store.fetchAlarms({ status: 'pending' }),
    store.fetchSensors(),
    fetchWeatherStatus(),
  ])

  onMessage({
    sensorData: (data) => store.handleWsSensorData(data),
    alarm: (data) => {
      store.handleWsAlarm(data)
      currentAlarm.value = data
      alarmPopupVisible.value = true
    },
    dispatchUpdate: (data) => store.handleWsDispatchUpdate(data),
    broadcast: (data) => store.handleWsBroadcast(data),
    slipRisk: (data) => store.handleWsSlipRisk(data),
  })

  connect('/ws')
})

onUnmounted(() => {
  clearInterval(timer)
  clearInterval(weatherTimer)
})
</script>
