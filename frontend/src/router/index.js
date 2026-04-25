import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layouts/MainLayout.vue'

const routes = [
  {
    path: '/',
    component: Layout,
    redirect: '/garbage-guide',
    children: [
      {
        path: 'garbage-guide',
        name: 'GarbageGuide',
        component: () => import('@/views/garbage-guide/index.vue'),
        meta: { title: '垃圾分类指南', icon: 'Guide' }
      },
      {
        path: 'disposal-map',
        name: 'DisposalMap',
        component: () => import('@/views/disposal-map/index.vue'),
        meta: { title: '投放点地图', icon: 'Location' }
      },
      {
        path: 'points',
        name: 'Points',
        component: () => import('@/views/points/index.vue'),
        meta: { title: '积分中心', icon: 'Coin' }
      },
      {
        path: 'appointment',
        name: 'Appointment',
        component: () => import('@/views/appointment/index.vue'),
        meta: { title: '预约回收', icon: 'Calendar' }
      },
      {
        path: 'admin',
        name: 'Admin',
        component: () => import('@/views/admin/index.vue'),
        meta: { title: '清运调度', icon: 'Operation', roles: ['ADMIN', 'WORKER'] }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 生活垃圾管理平台` : '生活垃圾管理平台'
  next()
})

export default router
