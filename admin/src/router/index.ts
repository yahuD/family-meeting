import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory('/admin'),
  routes: [
    {
      path: '/',
      redirect: '/dashboard',
    },
    {
      path: '/dashboard',
      name: 'dashboard',
      component: () => import('@/views/dashboard/index.vue'),
      meta: { title: '数据看板' },
    },
    {
      path: '/users',
      name: 'users',
      component: () => import('@/views/users/index.vue'),
      meta: { title: '用户管理' },
    },
    {
      path: '/families',
      name: 'families',
      component: () => import('@/views/families/index.vue'),
      meta: { title: '家庭管理' },
    },
    {
      path: '/activities',
      name: 'activities',
      component: () => import('@/views/activities/index.vue'),
      meta: { title: '活动管理' },
    },
    {
      path: '/settings',
      name: 'settings',
      component: () => import('@/views/settings/index.vue'),
      meta: { title: '系统设置' },
    },
  ],
})

export default router
