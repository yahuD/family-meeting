<template>
  <div id="app-root">
    <!-- Login page: no layout -->
    <router-view v-if="$route.meta.noAuth" />

    <!-- Main layout with sidebar -->
    <t-layout v-else class="app-layout">
      <!-- Sidebar -->
      <t-aside :width="sidebarCollapsed ? '64px' : '232px'" class="app-aside">
        <div class="logo-container" @click="$router.push('/dashboard')">
          <span class="logo-icon">🧸</span>
          <transition name="fade">
            <span v-show="!sidebarCollapsed" class="logo-text">家晤管理</span>
          </transition>
        </div>

        <t-menu
          :value="activeMenu"
          :collapsed="sidebarCollapsed"
          theme="dark"
          class="sidebar-menu"
          @change="handleMenuChange"
        >
          <t-menu-item value="dashboard" @click="$router.push('/dashboard')">
            <template #icon>
              <t-icon name="dashboard" />
            </template>
            仪表盘
          </t-menu-item>

          <t-submenu value="challenges" title="挑战管理">
            <template #icon>
              <t-icon name="task" />
            </template>
            <t-menu-item value="challenge-templates" @click="$router.push('/challenges/templates')">
              挑战模板管理
            </t-menu-item>
            <t-menu-item value="challenge-records" @click="$router.push('/challenges/records')">
              挑战记录
            </t-menu-item>
          </t-submenu>

          <t-menu-item value="chats" @click="$router.push('/chats')">
            <template #icon>
              <t-icon name="chat" />
            </template>
            对话监控
          </t-menu-item>

          <t-menu-item value="users" @click="$router.push('/users')">
            <template #icon>
              <t-icon name="user" />
            </template>
            用户管理
          </t-menu-item>

          <t-menu-item value="settings" @click="$router.push('/settings')">
            <template #icon>
              <t-icon name="setting" />
            </template>
            系统设置
          </t-menu-item>
        </t-menu>
      </t-aside>

      <!-- Main content area -->
      <t-layout class="app-content-layout">
        <!-- Header -->
        <t-header class="app-header">
          <div class="header-left">
            <t-button
              variant="text"
              shape="square"
              @click="toggleSidebar"
            >
              <template #icon>
                <t-icon :name="sidebarCollapsed ? 'menu-fold' : 'menu-unfold'" />
              </template>
            </t-button>
            <t-breadcrumb class="header-breadcrumb">
              <t-breadcrumb-item :to="{ path: '/dashboard' }">首页</t-breadcrumb-item>
              <t-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</t-breadcrumb-item>
            </t-breadcrumb>
          </div>

          <div class="header-right">
            <t-dropdown :options="userDropdownOptions" @click="handleUserAction">
              <div class="user-info">
                <t-avatar size="small">{{ userStore.userInfo?.user?.nickName?.charAt(0) || '管' }}</t-avatar>
                <span class="user-name">{{ userStore.userInfo?.user?.nickName || '管理员' }}</span>
                <t-icon name="chevron-down" size="16px" />
              </div>
            </t-dropdown>
          </div>
        </t-header>

        <!-- Page content -->
        <t-content class="app-content">
          <router-view />
        </t-content>
      </t-layout>
    </t-layout>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
const activeMenu = computed(() => appStore.activeMenu)

const currentTitle = computed(() => route.meta?.title || '')

const userDropdownOptions = [
  { content: '个人中心', value: 'profile' },
  { content: '退出登录', value: 'logout', divider: true }
]

function toggleSidebar() {
  appStore.toggleSidebar()
}

function handleMenuChange(value) {
  appStore.setActiveMenu(value)
}

function handleUserAction(data) {
  if (data.value === 'logout') {
    userStore.logout()
  } else if (data.value === 'profile') {
    // Profile page navigation could go here
  }
}

onMounted(() => {
  // Sync active menu from route
  const path = route.path
  if (path.includes('/dashboard')) appStore.setActiveMenu('dashboard')
  else if (path.includes('/challenges/templates')) appStore.setActiveMenu('challenge-templates')
  else if (path.includes('/challenges/records')) appStore.setActiveMenu('challenge-records')
  else if (path.includes('/chats')) appStore.setActiveMenu('chats')
  else if (path.includes('/users')) appStore.setActiveMenu('users')
  else if (path.includes('/settings')) appStore.setActiveMenu('settings')

  // Load user info
  if (userStore.token) {
    userStore.getInfo()
  }
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.app-layout {
  height: 100vh;
  overflow: hidden;
}

.app-aside {
  background: $sidebar-bg;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  transition: width 0.2s ease;
}

.logo-container {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);

  .logo-icon {
    font-size: 28px;
    flex-shrink: 0;
  }

  .logo-text {
    font-size: 18px;
    font-weight: 600;
    color: #fff;
    white-space: nowrap;
    overflow: hidden;
  }
}

.sidebar-menu {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;

  :deep(.t-menu__item),
  :deep(.t-submenu__title) {
    &:hover {
      background: rgba(255, 255, 255, 0.08);
    }
  }

  :deep(.t-is-active) {
    background: $sidebar-active-bg !important;
    color: $sidebar-active-text !important;
  }
}

.app-content-layout {
  flex: 1;
  overflow: hidden;
}

.app-header {
  height: var(--header-height);
  background: $header-bg;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  border-bottom: 1px solid var(--color-border);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-breadcrumb {
  :deep(.t-breadcrumb__item) {
    font-size: 14px;
  }
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: var(--radius-small);
  transition: background 0.2s;

  &:hover {
    background: var(--color-bg);
  }

  .user-name {
    font-size: 14px;
    color: var(--color-text-primary);
  }
}

.app-content {
  flex: 1;
  overflow-y: auto;
  background: var(--color-bg);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
