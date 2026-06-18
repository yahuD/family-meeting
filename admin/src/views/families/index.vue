<script setup lang="ts">
// 家庭管理页 - 后续对接 API
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-header__title">家庭管理</h2>
      <p class="page-header__description">管理所有注册家庭，查看家庭成员和活动情况</p>
    </div>

    <div class="empty-state-card">
      <div class="empty-icon">
        <t-icon name="home" size="48px" />
      </div>
      <h3 class="empty-title">家庭管理模块即将上线</h3>
      <p class="empty-desc">家庭列表、成员管理和家庭数据统计将在业务模块搭建完成后展示</p>
    </div>
  </div>
</template>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.empty-state-card {
  text-align: center;
  padding: 100px 24px;
  background: $color-bg-white;
  border-radius: $radius-lg;
  border: 1px solid $color-border-light;

  .empty-icon {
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

  .empty-title {
    font-size: $font-size-md;
    font-weight: 600;
    color: var(--color-text-primary);
    margin-bottom: 8px;
  }

  .empty-desc {
    font-size: $font-size-base;
    color: var(--color-text-tertiary);
    max-width: 400px;
    margin: 0 auto;
    line-height: 1.6;
  }
}
</style>
