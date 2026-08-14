<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">场景训练记录</h2>
      <p class="page-header__description">查看所有用户在父母型格中的场景训练记录</p>
    </div>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16 filter-card">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-select v-model="filterCategory" placeholder="场景类别" clearable style="width: 160px" @change="fetchData">
            <t-option value="" label="全部类别" />
            <t-option value="emotion" label="情绪冲突" />
            <t-option value="rule" label="规则执行" />
            <t-option value="study" label="学习习惯" />
            <t-option value="habit" label="生活习惯" />
            <t-option value="social" label="社交冲突" />
            <t-option value="independence" label="自主独立" />
          </t-select>
        </t-form-item>
        <t-form-item>
          <t-button theme="default" @click="fetchData">
            <template #icon><t-icon name="refresh" /></template>
            刷新
          </t-button>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- Table -->
    <t-card :bordered="false">
      <t-table :data="list" :columns="columns" row-key="id" hover :loading="loading" empty="暂无场景训练记录">
        <template #nickname="{ row }">
          <t-tag theme="primary" variant="light">{{ row.nickname || '用户#' + row.user_id }}</t-tag>
        </template>
        <template #category="{ row }">
          <t-tag theme="default" variant="outline">{{ catLabel(row.scenario_category) }}</t-tag>
        </template>
        <template #option="{ row }">
          <t-tag :theme="['success','warning','danger'][row.selected_option] || 'default'" variant="light">
            {{ ['A','B','C'][row.selected_option] || '?' }}
          </t-tag>
        </template>
        <template #feedback="{ row }">
          <span class="text-ellipsis" :title="row.feedback_summary">{{ row.feedback_summary || '—' }}</span>
        </template>
        <template #microAction="{ row }">
          <span class="text-ellipsis micro-action" :title="row.micro_action">{{ row.micro_action || '—' }}</span>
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
import { getScenarioRecords } from '@/api/scenario'

const catLabels = { emotion: '情绪冲突', rule: '规则执行', study: '学习习惯', habit: '生活习惯', social: '社交冲突', independence: '自主独立' }
function catLabel(c) { return catLabels[c] || c || '—' }

const columns = [
  { colKey: 'id', title: 'ID', width: 70 },
  { colKey: 'nickname', title: '用户', width: 120 },
  { colKey: 'scenario_title', title: '场景名称', ellipsis: true, width: 160 },
  { colKey: 'category', title: '类别', width: 100 },
  { colKey: 'option', title: '选项', width: 70 },
  { colKey: 'feedback', title: 'AI 反馈摘要', ellipsis: true },
  { colKey: 'microAction', title: '今晚微行动', ellipsis: true, width: 200, cell: 'microAction' },
  { colKey: 'age_bucket', title: '年龄段', width: 80 },
  { colKey: 'time', title: '时间', width: 140 }
]

const list = ref([])
const loading = ref(false)
const filterCategory = ref('')

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await getScenarioRecords({ category: filterCategory.value || undefined })
    const data = res.data || res
    list.value = Array.isArray(data) ? data : (data?.list || data?.rows || [])
  } catch (e) {
    console.warn('获取场景记录失败', e)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.text-ellipsis { display: block; max-width: 280px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
