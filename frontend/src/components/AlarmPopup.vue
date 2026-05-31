<template>
  <Teleport to="body">
    <Transition name="fade">
      <div v-if="visible" class="fixed inset-0 z-50 flex items-center justify-center" @click.self="$emit('close')">
        <div class="absolute inset-0 bg-black/60"></div>
        <div class="relative animate-slide-up rounded-xl bg-dark-card border-2 border-alarm-red p-6 w-full max-w-md mx-4 animate-pulse-alarm">
          <div class="flex items-center gap-3 mb-4">
            <div class="w-3 h-3 rounded-full bg-alarm-red animate-ping"></div>
            <h3 class="text-lg font-bold text-alarm-red">积水报警</h3>
          </div>
          <div class="space-y-3 mb-6">
            <div class="flex justify-between">
              <span class="text-gray-400">区域</span>
              <span class="text-white font-medium">{{ alarm.areaName }}</span>
            </div>
            <div class="flex justify-between">
              <span class="text-gray-400">传感器</span>
              <span class="text-cyan-accent font-medium mono-num">{{ alarm.sensorId }}</span>
            </div>
            <div class="flex justify-between">
              <span class="text-gray-400">积水深度</span>
              <span class="text-alarm-red font-bold mono-num">{{ (alarm.water_level ?? 0).toFixed(1) }} mm</span>
            </div>
            <div class="flex justify-between">
              <span class="text-gray-400">湿度</span>
              <span class="text-warn-yellow font-bold mono-num">{{ (alarm.humidity ?? 0).toFixed(1) }}%</span>
            </div>
            <div class="flex justify-between">
              <span class="text-gray-400">时间</span>
              <span class="text-gray-300 text-sm">{{ formatTime(alarm.timestamp) }}</span>
            </div>
          </div>
          <button
            @click="$emit('confirm')"
            class="w-full py-2.5 rounded-lg bg-alarm-red/20 border border-alarm-red text-alarm-red font-medium hover:bg-alarm-red/30 transition-colors"
          >
            确认报警
          </button>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import type { WsAlarmPayload } from '@/types'

defineProps<{
  visible: boolean
  alarm: WsAlarmPayload
}>()

defineEmits<{
  close: []
  confirm: []
}>()

function formatTime(ts: string): string {
  try {
    return new Date(ts).toLocaleString('zh-CN')
  } catch {
    return ts
  }
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
