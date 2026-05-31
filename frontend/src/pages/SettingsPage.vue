<template>
  <div class="h-full flex flex-col p-6 gap-6">
    <header class="shrink-0">
      <h1 class="text-xl font-bold text-white">系统设置</h1>
    </header>

    <div class="flex-1 overflow-auto card-glow rounded-xl bg-dark-card p-6">
      <h2 class="text-sm font-medium text-gray-400 mb-4">阈值配置</h2>
      <table class="w-full text-sm">
        <thead>
          <tr class="border-b border-dark-border">
            <th class="text-left px-4 py-3 text-gray-400 font-medium">区域</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">积水深度阈值 (mm)</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">湿度阈值 (%)</th>
            <th class="text-left px-4 py-3 text-gray-400 font-medium">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="(threshold, index) in editThresholds"
            :key="threshold.areaName"
            class="border-b border-dark-border/50"
          >
            <td class="px-4 py-3 text-gray-300">{{ threshold.areaName }}</td>
            <td class="px-4 py-3">
              <input
                v-model.number="editThresholds[index].water_level_threshold"
                type="number"
                step="0.1"
                min="0"
                class="w-32 bg-dark-bg border border-dark-border rounded-lg px-3 py-1.5 text-sm text-gray-200 mono-num focus:outline-none focus:border-cyan-accent/50"
              />
            </td>
            <td class="px-4 py-3">
              <input
                v-model.number="editThresholds[index].humidityThreshold"
                type="number"
                step="1"
                min="0"
                max="100"
                class="w-32 bg-dark-bg border border-dark-border rounded-lg px-3 py-1.5 text-sm text-gray-200 mono-num focus:outline-none focus:border-cyan-accent/50"
              />
            </td>
            <td class="px-4 py-3">
              <button
                @click="saveThreshold(index)"
                class="px-4 py-1.5 rounded-lg text-xs bg-cyan-accent/10 border border-cyan-accent/30 text-cyan-accent hover:bg-cyan-accent/20 transition-colors"
              >
                保存
              </button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="editThresholds.length === 0" class="text-center text-gray-500 py-8">
        暂无阈值配置
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { onMounted } from 'vue'
import { useSensorStore } from '@/stores/sensor'
import type { ThresholdConfig } from '@/types'

const store = useSensorStore()
const editThresholds = ref<ThresholdConfig[]>([])

watch(() => store.thresholdList, (val) => {
  editThresholds.value = val.map(t => ({ ...t }))
}, { deep: true })

async function saveThreshold(index: number) {
  const item = editThresholds.value[index]
  await store.updateThreshold(item)
}

onMounted(async () => {
  await store.fetchThresholds()
  editThresholds.value = store.thresholdList.map(t => ({ ...t }))
})
</script>
