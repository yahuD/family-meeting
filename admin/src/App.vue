<template>
  <div id="app-root">
    <!-- Login page: no layout -->
    <router-view v-if="$route.meta.noAuth" />

    <!-- Main layout with sidebar -->
    <t-layout v-else class="app-layout">
      <!-- Mobile overlay -->
      <div
        class="sidebar-overlay"
        :class="{ visible: mobileSidebarOpen }"
        @click="closeMobileSidebar"
      />

      <!-- Sidebar -->
      <t-aside
        :width="sidebarCollapsed ? '64px' : '232px'"
        class="app-aside"
        :class="{ 'mobile-open': mobileSidebarOpen }"
      >
        <div class="logo-container" @click="$router.push('/dashboard')">
          <div class="logo-icon">
            <t-icon name="home" size="20px" style="color: #fff;" />
          </div>
          <transition name="fade">
            <span v-show="!sidebarCollapsed" class="logo-text">家晤 · 父母型格</span>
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

          <t-submenu value="jiawu" title="家晤">
            <template #icon>
              <t-icon name="home" />
            </template>
            <t-menu-item value="chats" @click="$router.push('/chats')">
              <template #icon>
                <t-icon name="chat" />
              </template>
              对话监控
            </t-menu-item>
            <t-menu-item value="observations" @click="$router.push('/observations')">
              <template #icon>
                <t-icon name="browse" />
              </template>
              一刻管理
            </t-menu-item>
            <t-menu-item value="reports" @click="$router.push('/reports')">
              <template #icon>
                <t-icon name="file-excel" />
              </template>
              周报管理
            </t-menu-item>
            <t-menu-item value="insights" @click="$router.push('/insights')">
              <template #icon>
                <t-icon name="star" />
              </template>
              收藏洞察
            </t-menu-item>
            <t-menu-item value="seed-review" @click="$router.push('/seed-review')">
              <template #icon>
                <t-icon name="user-checked" />
              </template>
              种子用户审核
            </t-menu-item>
          </t-submenu>

          <t-submenu value="parent-type" title="父母型格">
            <template #icon>
              <t-icon name="compass" />
            </template>
            <t-menu-item value="assessments" @click="$router.push('/assessments')">
              <template #icon>
                <t-icon name="chart-pie" />
              </template>
              评估总览
            </t-menu-item>
            <t-menu-item value="scenario-records" @click="$router.push('/parent-type/records')">
              <template #icon>
                <t-icon name="play-circle" />
              </template>
              场景训练记录
            </t-menu-item>
            <t-menu-item value="strategy-collections" @click="$router.push('/parent-type/collections')">
              <template #icon>
                <t-icon name="bookmark" />
              </template>
              策略收藏
            </t-menu-item>
            <t-menu-item value="style-diary" @click="$router.push('/parent-type/diary')">
              <template #icon>
                <t-icon name="edit" />
              </template>
              风格日记
            </t-menu-item>
            <t-menu-item value="match-management" @click="$router.push('/parent-type/match')">
              <template #icon>
                <t-icon name="heart" />
              </template>
              伴侣匹配
            </t-menu-item>
            <t-menu-item value="radar-debug" @click="$router.push('/parent-type/radar')">
              <template #icon>
                <t-icon name="chart-radar" />
              </template>
              成长雷达
            </t-menu-item>
            <t-menu-item value="partner-management" @click="$router.push('/parent-type/partners')">
              <template #icon>
                <t-icon name="usergroup" />
              </template>
              公众号合作
            </t-menu-item>
          </t-submenu>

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
            <div class="header-notification" title="通知">
              <t-icon name="notification" size="18px" />
            </div>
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
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
const activeMenu = computed(() => appStore.activeMenu)
const mobileSidebarOpen = ref(false)
const isMobile = ref(window.innerWidth < 768)

const currentTitle = computed(() => route.meta?.title || '')

const userDropdownOptions = [
  { content: '个人中心', value: 'profile' },
  { content: '退出登录', value: 'logout', divider: true }
]

function toggleSidebar() {
  if (isMobile.value) {
    mobileSidebarOpen.value = !mobileSidebarOpen.value
  } else {
    appStore.toggleSidebar()
  }
}

function closeMobileSidebar() {
  mobileSidebarOpen.value = false
}

function handleMenuChange(value) {
  appStore.setActiveMenu(value)
}

function handleUserAction(data) {
  if (data.value === 'logout') {
    userStore.logout()
  } else if (data.value === 'profile') {
    appStore.setActiveMenu('')
    router.push('/profile')
  }
}

// Sync active menu from route (watch handles both init + navigation)
watch(
  () => route.path,
  (path) => {
    if (path.includes('/dashboard')) appStore.setActiveMenu('dashboard')
    else if (path.includes('/observations')) appStore.setActiveMenu('observations')
    else if (path.includes('/chats')) appStore.setActiveMenu('chats')
    else if (path.includes('/users')) appStore.setActiveMenu('users')
    else if (path.includes('/settings')) appStore.setActiveMenu('settings')
    else if (path.includes('/reports')) appStore.setActiveMenu('reports')
    else if (path.includes('/insights')) appStore.setActiveMenu('insights')
    else if (path.includes('/seed-review')) appStore.setActiveMenu('seed-review')
    else if (path.includes('/assessments')) appStore.setActiveMenu('assessments')
    else if (path.includes('/parent-type/records')) appStore.setActiveMenu('scenario-records')
    else if (path.includes('/parent-type/collections')) appStore.setActiveMenu('strategy-collections')
    else if (path.includes('/parent-type/diary')) appStore.setActiveMenu('style-diary')
    else if (path.includes('/parent-type/match')) appStore.setActiveMenu('match-management')
    else if (path.includes('/parent-type/radar')) appStore.setActiveMenu('radar-debug')
    else if (path.includes('/parent-type/partners')) appStore.setActiveMenu('partner-management')
  },
  { immediate: true }
)

function onResize() {
  isMobile.value = window.innerWidth < 768
  if (!isMobile.value) {
    mobileSidebarOpen.value = false
  }
}

onMounted(() => {
  // Load user info
  if (userStore.token) {
    userStore.getInfo()
  }
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.app-layout {
  height: 100vh;
  overflow: hidden;
}

/* ── Sidebar ── */
.app-aside {
  background: $sidebar-bg;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  transition: width 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;

  &::after {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    width: 1px;
    background: linear-gradient(
      180deg,
      rgba(255, 255, 255, 0.06) 0%,
      rgba(255, 255, 255, 0.02) 50%,
      rgba(255, 255, 255, 0.06) 100%
    );
  }
}

.logo-container {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  cursor: pointer;
  border-bottom: 1px solid $sidebar-divider;
  padding: 0 20px;
  transition: padding 0.25s cubic-bezier(0.4, 0, 0.2, 1);

  .logo-icon {
    width: 36px;
    height: 36px;
    border-radius: 10px;
    background: linear-gradient(135deg, $brand-primary, $brand-primary-dark);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    flex-shrink: 0;
    box-shadow: 0 2px 8px rgba(255, 140, 66, 0.3);
  }

  .logo-text {
    font-size: 18px;
    font-weight: 700;
    color: #fff;
    white-space: nowrap;
    overflow: hidden;
    letter-spacing: 1px;
    background: linear-gradient(135deg, #fff, rgba(255, 255, 255, 0.85));
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.sidebar-menu {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px 0;

  :deep(.t-menu__item),
  :deep(.t-submenu__title) {
    margin: 2px 8px;
    border-radius: 8px;
    transition: all 0.2s ease;

    &:hover {
      background: $sidebar-bg-hover;
    }
  }

  :deep(.t-menu__item.t-is-active) {
    background: $sidebar-bg-active !important;
    color: $sidebar-text-active !important;
    box-shadow: 0 2px 8px rgba(255, 140, 66, 0.3);
    font-weight: 600;

    .t-icon {
      color: $sidebar-text-active !important;
    }
  }

  :deep(.t-submenu) {
    .t-submenu__title {
      margin: 2px 8px;
      border-radius: 8px;
    }

    .t-menu__item {
      padding-left: 56px !important;
    }
  }
}

/* ── Content Layout ── */
.app-content-layout {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* ── Header ── */
.app-header {
  height: var(--header-height);
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  border-bottom: 1px solid $color-border-light;
  flex-shrink: 0;
  z-index: 40;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-breadcrumb {
  :deep(.t-breadcrumb__item) {
    font-size: 14px;
    color: var(--color-text-secondary);
  }

  :deep(.t-breadcrumb__item:last-child) {
    color: var(--color-text-primary);
    font-weight: 500;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-notification {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  color: var(--color-text-secondary);

  &:hover {
    background: $color-bg-secondary;
    color: var(--color-text-primary);
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 10px;
  transition: all 0.2s ease;
  border: 1px solid transparent;

  &:hover {
    background: $brand-primary-50;
    border-color: $brand-primary-100;
  }

  .user-name {
    font-size: 14px;
    font-weight: 500;
    color: var(--color-text-primary);
  }
}

/* ── Content ── */
.app-content {
  flex: 1;
  overflow-y: auto;
  background: linear-gradient(180deg, #F8F9FB 0%, $color-bg 100%);
}

/* ── Transitions ── */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* ── Mobile Responsive ── */
@media (max-width: 768px) {
  .app-aside {
    position: fixed;
    top: 0;
    left: 0;
    bottom: 0;
    z-index: 1000;
    width: 232px !important;
    transform: translateX(-100%);
    transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);

    &.mobile-open {
      transform: translateX(0);
      box-shadow: 4px 0 24px rgba(0, 0, 0, 0.3);
    }
  }

  /* overlay backdrop */
  .sidebar-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.45);
    z-index: 999;
    opacity: 0;
    pointer-events: none;
    transition: opacity 0.3s ease;

    &.visible {
      opacity: 1;
      pointer-events: auto;
    }
  }

  .app-header {
    padding: 0 12px;
  }

  .header-breadcrumb {
    display: none;
  }

  .user-info .user-name {
    display: none;
  }

  .logo-container {
    padding: 0 16px;
  }
}

@media (max-width: 480px) {
  .user-info {
    padding: 6px 8px;
  }
}
</style>
