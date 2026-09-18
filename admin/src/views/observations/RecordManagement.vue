<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">观察记录管理</h2>
      <p class="page-header__description">查看和管理所有用户的一刻观察记录</p>
    </div>

    <!-- Stats Cards -->
    <t-row :gutter="16" class="mb-16">
      <t-col :span="6">
        <t-card :bordered="false" class="stat-card">
          <div class="stat-value">{{ stats.totalRecords }}</div>
          <div class="stat-label">总记录数</div>
        </t-card>
      </t-col>
      <t-col :span="6">
        <t-card :bordered="false" class="stat-card">
          <div class="stat-value">{{ stats.todayRecords }}</div>
          <div class="stat-label">今日记录</div>
        </t-card>
      </t-col>
    </t-row>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-input
            v-model="filterUserId"
            placeholder="用户ID"
            clearable
            style="width: 140px"
          >
            <template #prefix-icon><t-icon name="user" /></template>
          </t-input>
        </t-form-item>
        <t-form-item>
          <t-date-picker
            v-model="filterDate"
            placeholder="选择日期"
            clearable
            style="width: 160px"
          />
        </t-form-item>
        <t-form-item>
          <t-input
            v-model="filterChildId"
            placeholder="孩子ID"
            clearable
            style="width: 140px"
          >
            <template #prefix-icon><t-icon name="user-child" /></template>
          </t-input>
        </t-form-item>
        <t-form-item>
          <t-button theme="primary" @click="fetchRecords">
            <template #icon><t-icon name="search" /></template>
            查询
          </t-button>
          <t-button theme="default" @click="resetFilter" style="margin-left: 8px">
            重置
          </t-button>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- Table -->
    <t-card :bordered="false">
      <t-table
        :data="records"
        :columns="columns"
        row-key="id"
        hover
        :loading="loading"
        :empty="'暂无观察记录'"
        :pagination="pagination"
        @page-change="onPageChange"
      >
        <template #nickname="{ row }">
          <span>{{ userMap[row.userId] || '用户' + row.userId }}</span>
        </template>

        <template #mood="{ row }">
          <span v-if="row.mood" style="font-size: 20px">{{ moodEmoji(row.mood) }}</span>
          <span v-else style="color: var(--td-text-color-placeholder)">-</span>
        </template>

        <template #child="{ row }">
          <t-tag v-if="row.childProfileId" theme="primary" variant="light" size="small">
            ID:{{ row.childProfileId }}
          </t-tag>
          <span v-else style="color: var(--td-text-color-placeholder)">通用</span>
        </template>

        <template #photo="{ row }">
          <t-image
            v-if="row.thumbUrl"
            :src="row.thumbUrl"
            :preview-src="row.imageUrl"
            fit="cover"
            style="width: 48px; height: 48px; border-radius: 6px; cursor: pointer"
          />
          <span v-else style="color: var(--td-text-color-placeholder)">无</span>
        </template>

        <template #content="{ row }">
          <t-tooltip :content="row.content" placement="top" :show-arrow="false">
            <span class="content-preview">{{ row.content }}</span>
          </t-tooltip>
        </template>

        <template #action="{ row }">
          <t-popconfirm content="确定删除这条观察记录？" @confirm="handleDelete(row.id)">
            <t-button theme="danger" variant="text" size="small">删除</t-button>
          </t-popconfirm>
        </template>
      </t-table>
    </t-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { getRecords, deleteRecord, getStats } from '@/api/observation'
import { getWechatUsers } from '@/api/user'

const loading = ref(false)
const records = ref([])
const userMap = ref({})
const filterUserId = ref('')
const filterDate = ref('')
const filterChildId = ref('')

const stats = reactive({ totalRecords: 0, todayRecords: 0 })

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

const columns = [
  { colKey: 'id', title: 'ID', width: 80 },
  { colKey: 'nickname', title: '用户昵称', width: 120, ellipsis: true },
  { colKey: 'child', title: '孩子', width: 100 },
  { colKey: 'mood', title: '心情', width: 60, align: 'center' },
  { colKey: 'content', title: '内容', ellipsis: true },
  { colKey: 'photo', title: '照片', width: 80, align: 'center' },
  { colKey: 'observedAt', title: '观察日期', width: 120 },
  { colKey: 'action', title: '操作', width: 80, fixed: 'right' }
]

// 现行 mood-picker 存英文 value，历史数据为中文 value——两套都要映射
const moodMap = {
  happy: '😊',
  surprise: '🤩',
  calm: '😌',
  sad: '😢',
  angry: '😠',
  proud: '💪',
  '开心': '😊',
  '感动': '🥹',
  '担忧': '😟',
  '生气': '😤',
  '平常': '😌'
}

function moodEmoji(m) {
  return moodMap[m] || ''
}

function buildParams() {
  const params = {
    pageNum: pagination.current,
    pageSize: pagination.pageSize
  }
  const uid = filterUserId.value.trim()
  if (uid) params.userId = Number(uid)
  if (filterDate.value) params.date = filterDate.value
  const cid = filterChildId.value.trim()
  if (cid) params.childProfileId = Number(cid)
  return params
}

async function fetchRecords() {
  loading.value = true
  try {
    const res = await getRecords(buildParams())
    records.value = res.rows || []
    pagination.total = res.total || 0
  } catch (e) {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

async function fetchStats() {
  try {
    const res = await getStats()
    const data = res.data || res
    stats.totalRecords = data.totalRecords || 0
    stats.todayRecords = data.todayRecords || 0
  } catch (e) {
    // ignore
  }
}

function resetFilter() {
  filterUserId.value = ''
  filterDate.value = ''
  filterChildId.value = ''
  pagination.current = 1
  fetchRecords()
}

function onPageChange(pageInfo) {
  pagination.current = pageInfo.current
  pagination.pageSize = pageInfo.pageSize
  fetchRecords()
}

async function handleDelete(id) {
  try {
    await deleteRecord(id)
    MessagePlugin.success('已删除')
    fetchRecords()
    fetchStats()
  } catch (e) {
    // error handled by interceptor
  }
}

async function fetchUsers() {
  try {
    const res = await getWechatUsers({ page: 1, pageSize: 1000 })
    let list = []
    if (res.data?.list) list = res.data.list
    else if (res.data?.rows) list = res.data.rows
    else if (Array.isArray(res.data)) list = res.data
    const map = {}
    list.forEach(u => {
      map[u.id] = u.nickname || ''
    })
    userMap.value = map
  } catch (e) {
    // ignore
  }
}

onMounted(() => {
  fetchUsers()
  fetchRecords()
  fetchStats()
})
</script>

<style lang="scss" scoped>
.stat-card {
  text-align: center;
  padding: 8px 0;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--td-brand-color);
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: var(--td-text-color-secondary);
  margin-top: 4px;
}

.content-preview {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  max-width: 300px;
}

/* ── Mobile Responsive ── */
@media (max-width: 768px) {
  .stat-card {
    padding: 4px 0;
  }

  .stat-value {
    font-size: 22px;
  }

  .content-preview {
    max-width: 160px;
  }

  :deep(.t-col) {
    width: 100% !important;
  }
}
</style>
