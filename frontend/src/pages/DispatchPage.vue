<template>
  <div class="h-full flex flex-col p-6 gap-6">
    <header class="shrink-0">
      <h1 class="text-xl font-bold text-white">保洁派单</h1>
    </header>

    <div class="flex-1 grid grid-cols-3 gap-4 min-h-0 overflow-auto">
      <div class="flex flex-col card-glow rounded-xl bg-dark-card p-4">
        <div class="flex items-center gap-2 mb-4 shrink-0">
          <div class="w-3 h-3 rounded-full bg-warn-yellow"></div>
          <h2 class="text-sm font-medium text-warn-yellow">待处理</h2>
          <span class="text-xs text-gray-500 ml-auto">{{ store.pendingDispatches.length }}</span>
        </div>
        <div class="flex-1 overflow-auto space-y-3">
          <div
            v-for="dispatch in store.pendingDispatches"
            :key="dispatch.id"
            class="card-glow rounded-lg bg-dark-bg/50 p-4"
          >
            <div class="flex items-center justify-between mb-2">
              <span class="text-sm font-medium text-white">{{ dispatch.areaName }}</span>
              <StatusBadge status="pending" />
            </div>
            <div class="text-xs text-gray-400 mb-3">保洁员：{{ dispatch.cleanerName }}</div>
            <div class="text-xs text-gray-500 mb-3">{{ formatTime(dispatch.createdAt) }}</div>
            <button
              @click="store.updateDispatchStatus(dispatch.id, 'processing')"
              class="w-full py-1.5 rounded text-xs bg-cyan-accent/10 border border-cyan-accent/30 text-cyan-accent hover:bg-cyan-accent/20 transition-colors"
            >
              开始处理
            </button>
          </div>
        </div>
      </div>

      <div class="flex flex-col card-glow rounded-xl bg-dark-card p-4">
        <div class="flex items-center gap-2 mb-4 shrink-0">
          <div class="w-3 h-3 rounded-full bg-cyan-accent"></div>
          <h2 class="text-sm font-medium text-cyan-accent">处理中</h2>
          <span class="text-xs text-gray-500 ml-auto">{{ store.processingDispatches.length }}</span>
        </div>
        <div class="flex-1 overflow-auto space-y-3">
          <div
            v-for="dispatch in store.processingDispatches"
            :key="dispatch.id"
            class="card-glow rounded-lg bg-dark-bg/50 p-4"
          >
            <div class="flex items-center justify-between mb-2">
              <span class="text-sm font-medium text-white">{{ dispatch.areaName }}</span>
              <StatusBadge status="processing" />
            </div>
            <div class="text-xs text-gray-400 mb-3">保洁员：{{ dispatch.cleanerName }}</div>
            <div class="text-xs text-gray-500 mb-3">{{ formatTime(dispatch.createdAt) }}</div>
            <button
              @click="store.updateDispatchStatus(dispatch.id, 'completed')"
              class="w-full py-1.5 rounded text-xs bg-safe-green/10 border border-safe-green/30 text-safe-green hover:bg-safe-green/20 transition-colors"
            >
              完成处理
            </button>
          </div>
        </div>
      </div>

      <div class="flex flex-col card-glow rounded-xl bg-dark-card p-4">
        <div class="flex items-center gap-2 mb-4 shrink-0">
          <div class="w-3 h-3 rounded-full bg-safe-green"></div>
          <h2 class="text-sm font-medium text-safe-green">已完成</h2>
          <span class="text-xs text-gray-500 ml-auto">{{ store.completedDispatches.length }}</span>
        </div>
        <div class="flex-1 overflow-auto space-y-3">
          <div
            v-for="dispatch in store.completedDispatches"
            :key="dispatch.id"
            class="card-glow rounded-lg bg-dark-bg/50 p-4"
          >
            <div class="flex items-center justify-between mb-2">
              <span class="text-sm font-medium text-white">{{ dispatch.areaName }}</span>
              <StatusBadge status="completed" />
            </div>
            <div class="text-xs text-gray-400 mb-3">保洁员：{{ dispatch.cleanerName }}</div>
            <div class="text-xs text-gray-500 mb-3">{{ formatTime(dispatch.createdAt) }}</div>
            <div v-if="dispatch.remark" class="text-xs text-gray-400">备注：{{ dispatch.remark }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useSensorStore } from '@/stores/sensor'
import StatusBadge from '@/components/StatusBadge.vue'

const store = useSensorStore()

function formatTime(ts: string): string {
  try {
    return new Date(ts).toLocaleString('zh-CN')
  } catch {
    return ts
  }
}

onMounted(() => {
  store.fetchDispatches({ size: 100 })
})
</script>
