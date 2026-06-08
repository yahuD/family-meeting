<script setup lang="ts">
// 用户管理页 - 后续对接 API
</script>

<template>
  <div class="users-page">
    <div class="page-header">
      <h2 class="page-title">用户管理</h2>
      <t-input placeholder="搜索用户..." style="width: 240px">
        <template #prefix-icon><t-icon name="search" /></template>
      </t-input>
    </div>

    <div class="page-card" style="text-align: center; padding: 80px 0; color: #999">
      <t-icon name="user" size="48px" style="margin-bottom: 16px" />
      <p>用户列表将在数据库对接后展示</p>
    </div>
  </div>
</template>
