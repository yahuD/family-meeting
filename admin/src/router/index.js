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
    path: '/observations',
    name: 'ObservationRecords',
    component: () => import('@/views/observations/RecordManagement.vue'),
    meta: { title: '观察记录管理', icon: 'browse' },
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
  {
    path: '/reports',
    name: 'WeeklyReports',
    component: () => import('@/views/reports/WeeklyReportManagement.vue'),
    meta: { title: '周报管理', icon: 'file-excel' },
  },
  {
    path: '/insights',
    name: 'InsightManagement',
    component: () => import('@/views/insights/InsightManagement.vue'),
    meta: { title: '收藏洞察', icon: 'star' },
  },
  {
    path: '/assessments',
    name: 'AssessmentOverview',
    component: () => import('@/views/assessments/AssessmentOverview.vue'),
    meta: { title: '评估总览', icon: 'chart-pie' },
  },
  {
    path: '/parent-type/records',
    name: 'ScenarioRecords',
    component: () => import('@/views/parent-type/ScenarioRecords.vue'),
    meta: { title: '场景训练记录', icon: 'play-circle' },
  },
  {
    path: '/parent-type/collections',
    name: 'StrategyCollections',
    component: () => import('@/views/parent-type/StrategyCollections.vue'),
    meta: { title: '策略收藏', icon: 'bookmark' },
  },
  {
    path: '/parent-type/diary',
    name: 'StyleDiary',
    component: () => import('@/views/parent-type/StyleDiary.vue'),
    meta: { title: '风格日记', icon: 'edit' },
  },
  {
    path: '/parent-type/match',
    name: 'MatchManagement',
    component: () => import('@/views/parent-type/MatchManagement.vue'),
    meta: { title: '伴侣匹配', icon: 'heart' },
  },
  {
    path: '/parent-type/radar',
    name: 'RadarDebug',
    component: () => import('@/views/parent-type/RadarDebug.vue'),
    meta: { title: '成长雷达', icon: 'chart-radar' },
  },
  {
    path: '/partners',
    name: 'PartnerManagement',
    component: () => import('@/views/partners/PartnerManagement.vue'),
    meta: { title: '公众号合作', icon: 'usergroup' },
  },
  {
    path: '/parent-type/partners',
    redirect: '/partners',
  },
  {
    path: '/seed-review',
    name: 'SeedReview',
    component: () => import('@/views/seed/SeedReview.vue'),
    meta: { title: '种子用户审核', icon: 'user-checked' },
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
