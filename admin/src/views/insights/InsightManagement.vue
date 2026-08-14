<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">收藏洞察</h2>
      <p class="page-header__description">查看所有用户从 AI 对话中收藏的洞察</p>
    </div>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16 filter-card">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-input
            v-model="filterUserId"
            placeholder="用户 ID（留空查全部）"
            clearable
            style="width: 200px"
            @enter="fetchData(1)"
          />
        </t-form-item>
        <t-form-item>
          <t-button theme="default" @click="fetchData(1)">
            <template #icon><t-icon name="refresh" /></template>
            刷新
          </t-button>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- Table -->
    <t-card :bordered="false">
      <t-table :data="list" :columns="columns" row-key="id" hover :loading="loading" empty="暂无收藏洞察">
        <template #nickname="{ row }">
          <t-tag theme="primary" variant="light">{{ row.nickname || '用户#' + row.user_id }}</t-tag>
        </template>
        <template #content="{ row }">
          <span class="text-ellipsis" :title="row.content">{{ row.content || '—' }}</span>
        </template>
        <template #source="{ row }">
          <t-tag theme="success" variant="outline" size="small">{{ row.source === 'ai-chat' ? 'AI 对话' : (row.source || '—') }}</t-tag>
        </template>
        <template #time="{ row }">
          {{ row.created_at ? row.created_at.substring(0, 16) : '—' }}
        </template>
      </t-table>

      <div class="pagination-wrapper">
        <t-pagination
          v-model="currentPage"
          :total="totalCount"
          :page-size="pageSize"
          @change="handlePageChange"
        />
      </div>
    </t-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getInsightList } from '@/api/insight'

const columns = [
  { colKey: 'id', title: 'ID', width: 70 },
  { colKey: 'nickname', title: '用户', width: 150, cell: 'nickname' },
  { colKey: 'content', title: '洞察内容', ellipsis: true, cell: 'content' },
  { colKey: 'source', title: '来源', width: 110, align: 'center', cell: 'source' },
  { colKey: 'time', title: '收藏时间', width: 150, cell: 'time' }
]

const list = ref([])
const loading = ref(false)
const filterUserId = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)

function handlePageChange(pageInfo) {
  fetchData(pageInfo.current)
}

async function fetchData(page = 1) {
  loading.value = true
  try {
    const params = { page, pageSize: pageSize.value }
    const uid = filterUserId.value ? Number(filterUserId.value) : undefined
    if (uid) params.userId = uid

    const res = await getInsightList(params)
    const data = res.data || {}
    list.value = data.list || []
    totalCount.value = data.total || 0
    currentPage.value = page
  } catch (e) {
    console.warn('获取收藏洞察失败', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.text-ellipsis {
  display: block;
  max-width: 480px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
