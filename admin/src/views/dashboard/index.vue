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
    <div class="empty-placeholder">
      <div class="placeholder-icon">
        <t-icon name="chart-bar" size="32px" />
      </div>
      <h3 class="placeholder-title">图表数据即将上线</h3>
      <p class="placeholder-desc">图表数据将在后端 API 对接后展示</p>
    </div>
  </div>
</template>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.stat-cards { margin-bottom: 24px; }

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: $color-bg-white;
  border-radius: $radius-lg;
  border: 1px solid $color-border-light;
  transition: all $transition-base;

  &:hover {
    box-shadow: $shadow-md;
    transform: translateY(-1px);
    border-color: transparent;
  }
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  letter-spacing: -0.3px;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-tertiary);
  margin-top: 2px;
  font-weight: 500;
}

.empty-placeholder {
  text-align: center;
  padding: 100px 24px;
  background: $color-bg-white;
  border-radius: $radius-lg;
  border: 1px solid $color-border-light;

  .placeholder-icon {
    width: 88px;
    height: 88px;
    border-radius: 22px;
    background: linear-gradient(135deg, $brand-primary-50, $brand-primary-100);
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 20px;
    color: $brand-primary;
  }

  .placeholder-title {
    font-size: $font-size-md;
    font-weight: 600;
    color: var(--color-text-primary);
    margin-bottom: 8px;
  }

  .placeholder-desc {
    font-size: $font-size-base;
    color: var(--color-text-tertiary);
  }
}
</style>
