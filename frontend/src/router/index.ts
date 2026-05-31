import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'dashboard',
    component: () => import('@/pages/DashboardPage.vue'),
  },
  {
    path: '/alarms',
    name: 'alarms',
    component: () => import('@/pages/AlarmPage.vue'),
  },
  {
    path: '/dispatches',
    name: 'dispatches',
    component: () => import('@/pages/DispatchPage.vue'),
  },
  {
    path: '/sensors',
    name: 'sensors',
    component: () => import('@/pages/SensorPage.vue'),
  },
  {
    path: '/settings',
    name: 'settings',
    component: () => import('@/pages/SettingsPage.vue'),
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
