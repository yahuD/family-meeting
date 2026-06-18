<script setup lang="ts">
// 活动管理页 - 后续对接 API
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-header__title">活动管理</h2>
        <p class="page-header__description">管理亲子活动库、活动分类和参与记录</p>
      </div>
      <t-button theme="primary" class="brand-btn">
        <template #icon><t-icon name="add" /></template>
        添加活动
      </t-button>
    </div>

    <div class="empty-state-card">
      <div class="empty-icon">
        <t-icon name="gift" size="48px" />
      </div>
      <h3 class="empty-title">活动管理模块即将上线</h3>
      <p class="empty-desc">活动库管理和参与记录将在业务模块搭建完成后展示</p>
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
    background: linear-gradient(135deg, #EDF4FC, #D6EBFF);
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 20px;
    color: $color-info;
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
