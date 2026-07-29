<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">策略收藏</h2>
      <p class="page-header__description">查看所有用户在场景训练中收藏的策略</p>
    </div>

    <t-card :bordered="false">
      <t-table :data="list" :columns="columns" row-key="id" hover :loading="loading" empty="暂无收藏记录">
        <template #nickname="{ row }">
          <t-tag theme="primary" variant="light">{{ row.nickname || '用户#' + row.user_id }}</t-tag>
        </template>
        <template #category="{ row }">
          <t-tag theme="default" variant="outline">{{ catLabel(row.category) }}</t-tag>
        </template>
        <template #tried="{ row }">
          <t-tag :theme="row.tried ? 'success' : 'default'" variant="light">
            {{ row.tried ? '已尝试' : '未尝试' }}
          </t-tag>
        </template>
        <template #time="{ row }">
          {{ row.created_at ? row.created_at.substring(0, 16) : '—' }}
        </template>
      </t-table>
    </t-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStrategyCollections } from '@/api/scenario'

const catLabels = { emotion: '情绪冲突', rule: '规则执行', study: '学习习惯', habit: '生活习惯', social: '社交冲突', independence: '自主独立' }
function catLabel(c) { return catLabels[c] || c || '通用' }

const columns = [
  { colKey: 'id', title: 'ID', width: 70 },
  { colKey: 'nickname', title: '用户', width: 120 },
  { colKey: 'strategy_title', title: '策略标题', ellipsis: true, width: 220 },
  { colKey: 'category', title: '类别', width: 100 },
  { colKey: 'tried', title: '状态', width: 90 },
  { colKey: 'time', title: '收藏时间', width: 150 }
]

const list = ref([])
const loading = ref(false)

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await getStrategyCollections()
    const data = res.data || res
    list.value = Array.isArray(data) ? data : (data?.list || data?.rows || [])
  } catch (e) {
    console.warn('获取策略收藏失败', e)
  } finally {
    loading.value = false
  }
}
</script>
