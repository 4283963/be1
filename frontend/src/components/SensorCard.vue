<template>
  <div :class="cardClass" class="card-glow rounded-lg p-4 bg-dark-card">
    <div class="flex items-center justify-between mb-3">
      <span class="text-cyan-accent text-sm font-medium">{{ data.sensorId }}</span>
      <StatusBadge :status="data.status" />
    </div>
    <div class="text-xs text-gray-400 mb-3">{{ data.areaName }}</div>
    <div class="grid grid-cols-2 gap-3">
      <div>
        <div class="text-xs text-gray-500 mb-1">积水深度</div>
        <div :class="depthColor" class="mono-num text-2xl font-bold">
          {{ (data.water_level ?? 0).toFixed(1) }}
          <span class="text-xs font-normal text-gray-400">mm</span>
        </div>
      </div>
      <div>
        <div class="text-xs text-gray-500 mb-1">地面湿度</div>
        <div :class="humidityColor" class="mono-num text-2xl font-bold">
          {{ (data.humidity ?? 0).toFixed(1) }}
          <span class="text-xs font-normal text-gray-400">%</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { SensorDataLatest } from '@/types'
import StatusBadge from './StatusBadge.vue'

const props = defineProps<{
  data: SensorDataLatest
}>()

const cardClass = computed(() => {
  if (props.data.status === 'alarm') return 'animate-pulse-alarm border-alarm-red/50'
  if (props.data.status === 'warning') return 'border-warn-yellow/30'
  return ''
})

const depthColor = computed(() => {
  if (props.data.status === 'alarm') return 'text-alarm-red'
  if (props.data.status === 'warning') return 'text-warn-yellow'
  return 'text-safe-green'
})

const humidityColor = computed(() => {
  if (props.data.status === 'alarm') return 'text-alarm-red'
  if (props.data.status === 'warning') return 'text-warn-yellow'
  return 'text-safe-green'
})
</script>
