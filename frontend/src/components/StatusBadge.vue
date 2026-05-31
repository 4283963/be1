<template>
  <span :class="badgeClass" class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium">
    {{ label }}
  </span>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  status: string
}>()

const config: Record<string, { label: string; cls: string }> = {
  normal: { label: '正常', cls: 'bg-safe-green/20 text-safe-green' },
  warning: { label: '预警', cls: 'bg-warn-yellow/20 text-warn-yellow' },
  alarm: { label: '报警', cls: 'bg-alarm-red/20 text-alarm-red' },
  pending: { label: '待处理', cls: 'bg-alarm-red/20 text-alarm-red' },
  confirmed: { label: '已确认', cls: 'bg-warn-yellow/20 text-warn-yellow' },
  resolved: { label: '已解决', cls: 'bg-safe-green/20 text-safe-green' },
  processing: { label: '处理中', cls: 'bg-cyan-accent/20 text-cyan-accent' },
  completed: { label: '已完成', cls: 'bg-safe-green/20 text-safe-green' },
  online: { label: '在线', cls: 'bg-safe-green/20 text-safe-green' },
  offline: { label: '离线', cls: 'bg-alarm-red/20 text-alarm-red' },
}

const label = computed(() => config[props.status]?.label ?? props.status)
const badgeClass = computed(() => config[props.status]?.cls ?? 'bg-dark-border text-gray-400')
</script>
