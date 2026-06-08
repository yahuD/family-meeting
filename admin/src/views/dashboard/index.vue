<script setup lang="ts">
import { ref, onMounted } from 'vue'

const stats = ref([
  { label: '注册用户', value: '-', icon: 'user', color: '#3b82f6' },
  { label: '家庭数量', value: '-', icon: 'home', color: '#10b981' },
  { label: '今日计划', value: '-', icon: 'calendar', color: '#ff8c42' },
  { label: '活动参与', value: '-', icon: 'gift', color: '#8b5cf6' },
])

onMounted(async () => {
  // TODO: 从 API 加载统计数据
})
</script>

<template>
  <div class="dashboard">
    <div class="page-header">
      <h2 class="page-title">数据看板</h2>
      <t-tag theme="warning" variant="light">数据每 5 分钟刷新</t-tag>
    </div>

    <!-- 统计卡片 -->
    <t-row :gutter="16" class="stat-cards">
      <t-col v-for="s in stats" :key="s.label" :span="6">
        <div class="stat-card page-card">
          <div class="stat-icon" :style="{ background: s.color + '15', color: s.color }">
            <t-icon :name="s.icon" size="28px" />
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ s.value }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
        </div>
      </t-col>
    </t-row>

    <!-- 占位提示 -->
    <div class="page-card" style="text-align: center; padding: 80px 0; color: #999">
      <t-icon name="chart-bar" size="48px" style="margin-bottom: 16px" />
      <p>图表数据将在后端 API 对接后展示</p>
    </div>
  </div>
</template>

<style scoped>
.stat-cards { margin-bottom: 16px; }
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.stat-value { font-size: 28px; font-weight: 700; color: #333; }
.stat-label { font-size: 13px; color: #999; margin-top: 4px; }
</style>
