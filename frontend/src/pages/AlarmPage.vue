<template>
  <div class="h-full flex flex-col p-6 gap-6">
    <header class="flex items-center justify-between shrink-0">
      <h1 class="text-xl font-bold text-white">报警管理</h1>
    </header>

    <div class="flex items-center gap-4 shrink-0">
      <select
        v-model="filterArea"
        class="bg-dark-card border border-dark-border rounded-lg px-3 py-2 text-sm text-gray-300 focus:outline-none focus:border-cyan-accent/50"
      >
        <option value="">全部区域</option>
        <option value="A区">A区</option>
        <option value="B区">B区</option>
      </select>
      <select
        v-model="filterStatus"
        class="bg-dark-card border border-dark-border rounded-lg px-3 py-2 text-sm text-gray-300 focus:outline-none focus:border-cyan-accent/50"
      >
        <option value="">全部状态</option>
        <option value="pending">待处理</option>
        <option value="confirmed">已确认</option>
        <option value="resolved">已解决</option>
      </select>
      <button
        @click="loadAlarms"
        class="px-4 py-2 rounded-lg bg-cyan-accent/10 border border-cyan-accent/30 text-cyan-accent text-sm hover:bg-cyan-accent/20 transition-colors"
      >
        查询
      </button>
    </div>

    <div class="flex-1 overflow-auto card-glow rounded-xl bg-dark-card">
      <table class="w-full text-sm">
        <thead class="sticky top-0 bg-dark-card z-10">
          <tr class="border-b border-dark-border">
            <th class="text-left px-4 py-3 text-gray-400 font-medium">ID</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">传感器</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">区域</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">积水深度</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">湿度</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">阈值</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">状态</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">时间</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="alarm in store.alarmList"
            :key="alarm.id"
            class="border-b border-dark-border/50 hover:bg-dark-border/20 transition-colors"
          >
            <td class="px-4 py-3 text-gray-400 mono-num">{{ alarm.id }}</td>
            <td class="px-4 py-3 text-cyan-accent mono-num">{{ alarm.sensorId }}</td>
            <td class="px-4 py-3 text-gray-300">{{ alarm.areaName }}</td>
            <td class="px-4 py-3 mono-num" :class="(alarm.water_level ?? 0) > (alarm.threshold ?? 0) ? 'text-alarm-red font-bold' : 'text-gray-300'">
              {{ (alarm.water_level ?? 0).toFixed(1) }} mm
            </td>
            <td class="px-4 py-3 mono-num text-gray-300">{{ (alarm.humidity ?? 0).toFixed(1) }}%</td>
            <td class="px-4 py-3 mono-num text-gray-400">{{ (alarm.threshold ?? 0).toFixed(1) }} mm</td>
            <td class="px-4 py-3">
              <StatusBadge :status="alarm.status" />
            </td>
            <td class="px-4 py-3 text-gray-400 text-xs">{{ formatTime(alarm.createdAt) }}</td>
            <td class="px-4 py-3">
              <button
                v-if="alarm.status === 'pending'"
                @click="store.confirmAlarm(alarm.id)"
                class="px-3 py-1 rounded text-xs bg-warn-yellow/10 border border-warn-yellow/30 text-warn-yellow hover:bg-warn-yellow/20 transition-colors"
              >
                确认
              </button>
              <span v-else class="text-gray-600 text-xs">-</span>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="store.alarmList.length === 0" class="text-center text-gray-500 py-12">
        暂无报警记录
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useSensorStore } from '@/stores/sensor'
import StatusBadge from '@/components/StatusBadge.vue'

const store = useSensorStore()
const filterArea = ref('')
const filterStatus = ref('')

function loadAlarms() {
  store.fetchAlarms({
    area: filterArea.value || undefined,
    status: filterStatus.value || undefined,
    size: 50,
  })
}

function formatTime(ts: string): string {
  try {
    return new Date(ts).toLocaleString('zh-CN')
  } catch {
    return ts
  }
}

onMounted(() => {
  loadAlarms()
})
</script>
