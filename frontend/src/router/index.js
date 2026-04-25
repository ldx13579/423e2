import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/garbage-guide'
  },
  {
    path: '/garbage-guide',
    name: 'GarbageGuide',
    component: () => import('@/views/GarbageGuide.vue'),
    meta: { title: '垃圾分类指南' }
  },
  {
    path: '/drop-point-map',
    name: 'DropPointMap',
    component: () => import('@/views/DropPointMap.vue'),
    meta: { title: '投放点地图' }
  },
  {
    path: '/points-center',
    name: 'PointsCenter',
    component: () => import('@/views/PointsCenter.vue'),
    meta: { title: '积分中心' }
  },
  {
    path: '/appointment',
    name: 'Appointment',
    component: () => import('@/views/Appointment.vue'),
    meta: { title: '预约上门回收' }
  },
  {
    path: '/collection-task',
    name: 'CollectionTask',
    component: () => import('@/views/CollectionTask.vue'),
    meta: { title: '清运调度管理' }
  },
  {
    path: '/vehicle-management',
    name: 'VehicleManagement',
    component: () => import('@/views/VehicleManagement.vue'),
    meta: { title: '车辆管理' }
  },
  {
    path: '/driver-management',
    name: 'DriverManagement',
    component: () => import('@/views/DriverManagement.vue'),
    meta: { title: '司机管理' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title || '生活垃圾管理平台'
  next()
})

export default router
