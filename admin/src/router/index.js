import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { title: '登录', noAuth: true },
  },
  {
    path: '/',
    redirect: '/dashboard',
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/dashboard/DashboardView.vue'),
    meta: { title: '仪表盘', icon: 'dashboard' },
  },
  {
    path: '/challenges/templates',
    name: 'ChallengeTemplates',
    component: () => import('@/views/challenges/TemplateManagement.vue'),
    meta: { title: '挑战模板管理', icon: 'task' },
  },
  {
    path: '/challenges/records',
    name: 'ChallengeRecords',
    component: () => import('@/views/challenges/RecordManagement.vue'),
    meta: { title: '挑战记录', icon: 'chart-bar' },
  },
  {
    path: '/chats',
    name: 'ChatMonitor',
    component: () => import('@/views/chats/ChatMonitor.vue'),
    meta: { title: '对话监控', icon: 'chat' },
  },
  {
    path: '/users',
    name: 'UserManagement',
    component: () => import('@/views/users/UserManagement.vue'),
    meta: { title: '用户管理', icon: 'user' },
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/profile/ProfileView.vue'),
    meta: { title: '个人中心', icon: 'user-circle' },
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('@/views/settings/SettingsView.vue'),
    meta: { title: '系统设置', icon: 'setting' },
  },
]

const router = createRouter({
  history: createWebHistory('/'),
  routes,
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('admin_token')
  if (!to.meta.noAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.name === 'Login' && token) {
    next({ name: 'Dashboard' })
  } else {
    next()
  }
})

export default router
