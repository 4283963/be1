<template>
  <div class="h-full flex flex-col p-6 gap-6">
    <header class="shrink-0">
      <h1 class="text-xl font-bold text-white">传感器管理</h1>
    </header>

    <div class="flex-1 overflow-auto">
      <div class="grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
        <div
          v-for="sensor in store.sensorList"
          :key="sensor.id"
          class="card-glow rounded-xl bg-dark-card p-5"
        >
          <div class="flex items-center justify-between mb-4">
            <span class="text-cyan-accent font-medium mono-num">{{ sensor.sensorId }}</span>
            <div class="flex items-center gap-2">
              <div class="w-2.5 h-2.5 rounded-full" :class="sensor.status === 'online' ? 'bg-safe-green' : 'bg-alarm-red'"></div>
              <StatusBadge :status="sensor.status" />
            </div>
          </div>

          <div class="space-y-2 mb-4">
            <div class="flex justify-between text-sm">
              <span class="text-gray-400">区域</span>
              <span class="text-gray-300">{{ sensor.areaName }}</span>
            </div>
            <div class="flex justify-between text-sm">
              <span class="text-gray-400">类型</span>
              <span class="text-gray-300">{{ sensor.type === 'water_depth' ? '积水深度' : '地面湿度' }}</span>
            </div>
            <div class="flex justify-between text-sm">
              <span class="text-gray-400">阈值</span>
              <span class="mono-num text-gray-300">{{ sensor.threshold }} {{ sensor.type === 'water_depth' ? 'mm' : '%' }}</span>
            </div>
            <div class="flex justify-between text-sm">
              <span class="text-gray-400">位置</span>
              <span class="mono-num text-gray-400 text-xs">({{ sensor.x }}, {{ sensor.y }})</span>
            </div>
          </div>

          <button
            @click="openEdit(sensor)"
            class="w-full py-2 rounded-lg text-sm bg-cyan-accent/10 border border-cyan-accent/30 text-cyan-accent hover:bg-cyan-accent/20 transition-colors"
          >
            编辑
          </button>
        </div>
      </div>

      <div v-if="store.sensorList.length === 0" class="text-center text-gray-500 py-12">
        暂无传感器
      </div>
    </div>

    <Teleport to="body">
      <Transition name="fade">
        <div v-if="editVisible" class="fixed inset-0 z-50 flex items-center justify-center">
          <div class="absolute inset-0 bg-black/60" @click="editVisible = false"></div>
          <div class="relative animate-slide-up rounded-xl bg-dark-card border border-dark-border p-6 w-full max-w-md mx-4">
            <h3 class="text-lg font-bold text-white mb-4">编辑传感器</h3>
            <div class="space-y-4">
              <div>
                <label class="text-sm text-gray-400 mb-1 block">区域名称</label>
                <input
                  v-model="editForm.areaName"
                  class="w-full bg-dark-bg border border-dark-border rounded-lg px-3 py-2 text-sm text-gray-200 focus:outline-none focus:border-cyan-accent/50"
                />
              </div>
              <div>
                <label class="text-sm text-gray-400 mb-1 block">阈值</label>
                <input
                  v-model.number="editForm.threshold"
                  type="number"
                  step="0.1"
                  class="w-full bg-dark-bg border border-dark-border rounded-lg px-3 py-2 text-sm text-gray-200 focus:outline-none focus:border-cyan-accent/50"
                />
              </div>
            </div>
            <div class="flex gap-3 mt-6">
              <button
                @click="editVisible = false"
                class="flex-1 py-2 rounded-lg text-sm bg-dark-border/50 text-gray-400 hover:bg-dark-border transition-colors"
              >
                取消
              </button>
              <button
                @click="saveEdit"
                class="flex-1 py-2 rounded-lg text-sm bg-cyan-accent/10 border border-cyan-accent/30 text-cyan-accent hover:bg-cyan-accent/20 transition-colors"
              >
                保存
              </button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useSensorStore } from '@/stores/sensor'
import StatusBadge from '@/components/StatusBadge.vue'
import type { SensorInfo } from '@/types'

const store = useSensorStore()
const editVisible = ref(false)
const editForm = reactive({ id: 0, areaName: '', threshold: 0 })

function openEdit(sensor: SensorInfo) {
  editForm.id = sensor.id
  editForm.areaName = sensor.areaName
  editForm.threshold = sensor.threshold
  editVisible.value = true
}

async function saveEdit() {
  await store.updateSensor(editForm.id, {
    areaName: editForm.areaName,
    threshold: editForm.threshold,
  })
  editVisible.value = false
}

onMounted(() => {
  store.fetchSensors()
})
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
