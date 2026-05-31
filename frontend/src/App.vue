<template>
  <div class="flex h-screen w-screen bg-dark-bg overflow-hidden">
    <aside class="w-20 hover:w-48 transition-all duration-300 bg-dark-card border-r border-dark-border flex flex-col py-4 overflow-hidden group shrink-0">
      <div class="flex items-center justify-center mb-8 px-4">
        <div class="w-10 h-10 rounded-lg bg-cyan-accent/10 border border-cyan-accent/30 flex items-center justify-center shrink-0">
          <Shield class="w-5 h-5 text-cyan-accent" />
        </div>
        <span class="ml-3 text-sm font-bold text-cyan-accent whitespace-nowrap opacity-0 group-hover:opacity-100 transition-opacity duration-300">安全监控</span>
      </div>

      <nav class="flex-1 flex flex-col gap-1 px-2">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="flex items-center gap-3 px-3 py-3 rounded-lg transition-colors duration-200 shrink-0"
          :class="isActive(item.path) ? 'bg-cyan-accent/10 text-cyan-accent' : 'text-gray-400 hover:text-gray-200 hover:bg-dark-border/50'"
        >
          <component :is="item.icon" class="w-5 h-5 shrink-0" />
          <span class="text-sm whitespace-nowrap opacity-0 group-hover:opacity-100 transition-opacity duration-300">{{ item.label }}</span>
        </router-link>
      </nav>
    </aside>

    <main class="flex-1 overflow-auto">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
import { Monitor, Bell, ClipboardList, Cpu, Settings, Shield } from 'lucide-vue-next'

const route = useRoute()

const navItems = [
  { path: '/', label: '监控大屏', icon: Monitor },
  { path: '/alarms', label: '报警管理', icon: Bell },
  { path: '/dispatches', label: '保洁派单', icon: ClipboardList },
  { path: '/sensors', label: '传感器管理', icon: Cpu },
  { path: '/settings', label: '系统设置', icon: Settings },
]

function isActive(path: string): boolean {
  if (path === '/') return route.path === '/'
  return route.path.startsWith(path)
}
</script>
