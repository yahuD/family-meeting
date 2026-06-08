<script setup lang="ts">
import { useAuthStore } from '@/store/auth'

const auth = useAuthStore()
</script>

<template>
  <t-layout class="app-layout">
    <!-- 侧边栏 -->
    <t-aside :width="220" class="sidebar">
      <div class="sidebar-logo">
        <span class="logo-text">🏠 家晤管理</span>
      </div>
      <t-menu
        :value="currentRoute"
        theme="light"
        @change="onMenuChange"
      >
        <t-menu-item value="dashboard">
          <template #icon><t-icon name="dashboard" /></template>
          数据看板
        </t-menu-item>
        <t-menu-item value="users">
          <template #icon><t-icon name="user" /></template>
          用户管理
        </t-menu-item>
        <t-menu-item value="families">
          <template #icon><t-icon name="home" /></template>
          家庭管理
        </t-menu-item>
        <t-menu-item value="activities">
          <template #icon><t-icon name="gift" /></template>
          活动管理
        </t-menu-item>
        <t-menu-item value="settings">
          <template #icon><t-icon name="setting" /></template>
          系统设置
        </t-menu-item>
      </t-menu>
    </t-aside>

    <!-- 内容区 -->
    <t-layout>
      <t-header class="topbar">
        <span class="topbar-title">家晤 - 家庭亲子关系成长平台</span>
        <t-space>
          <t-tag theme="primary" variant="light">{{ auth.isLogin ? '已登录' : '未登录' }}</t-tag>
        </t-space>
      </t-header>
      <t-content class="main-content">
        <router-view />
      </t-content>
    </t-layout>
  </t-layout>
</template>

<script lang="ts">
export default {
  computed: {
    currentRoute() {
      const path = this.$route.path.replace('/', '')
      return path || 'dashboard'
    },
  },
  methods: {
    onMenuChange(value: string) {
      this.$router.push('/' + value)
    },
  },
}
</script>

<style scoped>
.app-layout { height: 100vh; }

.sidebar {
  background: #fff;
  border-right: 1px solid #e7e7e7;
  overflow-y: auto;
}

.sidebar-logo {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 24px;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #ff8c42;
}

.topbar {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #fff;
  border-bottom: 1px solid #e7e7e7;
}

.topbar-title {
  font-size: 14px;
  color: #666;
}

.main-content {
  padding: 24px;
  background: #f5f6f8;
  overflow-y: auto;
}
</style>
