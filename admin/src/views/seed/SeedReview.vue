<template>
  <div class="seed-review-page page-container table-page">
    <div class="page-header">
      <h2 class="page-title">种子用户审核</h2>
      <p class="page-desc">管理种子用户申请，审核通过后用户可享无限对话等权益</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row" v-if="counts">
      <t-card class="stat-card" :bordered="false">
        <div class="stat-value pending">{{ counts.applied || 0 }}</div>
        <div class="stat-label">待审核</div>
      </t-card>
      <t-card class="stat-card" :bordered="false">
        <div class="stat-value success">{{ counts.approved || 0 }}</div>
        <div class="stat-label">已通过</div>
      </t-card>
      <t-card class="stat-card" :bordered="false">
        <div class="stat-value default">{{ counts.rejected || 0 }}</div>
        <div class="stat-label">已拒绝</div>
      </t-card>
    </div>

    <!-- 筛选栏 -->
    <t-card class="filter-card" :bordered="false">
      <t-form layout="inline" @submit="handleSearch" @reset="handleReset">
        <t-form-item label="状态">
          <t-select v-model="filters.seedStatus" placeholder="全部" clearable style="width: 150px">
            <t-option value="applied" label="待审核" />
            <t-option value="approved" label="已通过" />
            <t-option value="rejected" label="已拒绝" />
          </t-select>
        </t-form-item>
        <t-form-item>
          <t-button theme="primary" type="submit">查询</t-button>
          <t-button theme="default" type="reset" style="margin-left: 8px">重置</t-button>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- 列表 -->
    <t-card class="list-card" :bordered="false">
      <t-table
        :data="list"
        :columns="columns"
        :loading="loading"
        row-key="id"
        :pagination="pagination"
        @page-change="onPageChange"
      >
        <template #avatar="{ row }">
          <t-avatar v-if="row.avatarUrl" :image="row.avatarUrl" size="small" />
          <t-avatar v-else size="small">👤</t-avatar>
        </template>
        <template #nickname="{ row }">
          <span class="user-name">{{ row.nickname || '-' }}</span>
          <span class="user-id-tag">ID: {{ row.id }}</span>
        </template>
        <template #seedStatus="{ row }">
          <t-tag v-if="row.seedStatus === 'applied'" theme="warning" variant="light" size="small">待审核</t-tag>
          <t-tag v-else-if="row.seedStatus === 'approved'" theme="success" variant="light" size="small">已通过</t-tag>
          <t-tag v-else-if="row.seedStatus === 'rejected'" theme="default" variant="light" size="small">已拒绝</t-tag>
          <span v-else>-</span>
        </template>
        <template #applicationNote="{ row }">
          <span class="note-text">{{ row.seedApplicationNote || '（未填写）' }}</span>
        </template>
        <template #createdAt="{ row }">
          <span>{{ formatTime(row.createdAt) }}</span>
        </template>
        <template #operation="{ row }">
          <t-space v-if="row.seedStatus === 'applied'" size="small">
            <t-popconfirm content="确认通过该申请？" @confirm="handleReview(row.id, true)">
              <t-button theme="success" variant="text" size="small">通过</t-button>
            </t-popconfirm>
            <t-popconfirm content="确认拒绝该申请？" @confirm="handleReview(row.id, false)">
              <t-button theme="danger" variant="text" size="small">拒绝</t-button>
            </t-popconfirm>
          </t-space>
          <span v-else-if="row.seedStatus === 'approved'" class="reviewed-text">
            通过于 {{ formatTime(row.seedJoinedAt) }}
          </span>
          <span v-else class="reviewed-text">-</span>
        </template>
      </t-table>
    </t-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { getApplicants, reviewApplicant } from '@/api/seed-review'
import dayjs from 'dayjs'

const loading = ref(false)
const list = ref([])
const counts = ref(null)

const filters = reactive({
  seedStatus: ''
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

const columns = [
  { colKey: 'avatar', title: '头像', width: 70, cell: 'avatar' },
  { colKey: 'nickname', title: '用户', width: 160, cell: 'nickname' },
  { colKey: 'seedStatus', title: '状态', width: 100, align: 'center', cell: 'seedStatus' },
  { colKey: 'applicationNote', title: '申请理由', cell: 'applicationNote', ellipsis: true },
  { colKey: 'createdAt', title: '申请时间', width: 160, cell: 'createdAt' },
  { colKey: 'operation', title: '操作', width: 180, align: 'center', cell: 'operation', fixed: 'right' }
]

onMounted(() => {
  fetchData()
})

async function fetchData() {
  loading.value = true
  try {
    const res = await getApplicants({
      page: pagination.current,
      pageSize: pagination.pageSize,
      seedStatus: filters.seedStatus || undefined
    })
    if (res && res.data) {
      list.value = res.data.list || []
      pagination.total = res.data.total || 0
      counts.value = res.data.counts || null
    }
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  fetchData()
}

function handleReset() {
  filters.seedStatus = ''
  pagination.current = 1
  fetchData()
}

function onPageChange(pageInfo) {
  pagination.current = pageInfo.current
  pagination.pageSize = pageInfo.pageSize
  fetchData()
}

async function handleReview(userId, approved) {
  try {
    await reviewApplicant(userId, { approved })
    MessagePlugin.success(approved ? '已通过' : '已拒绝')
    fetchData()
  } catch {
    // handled by interceptor
  }
}

function formatTime(dateStr) {
  if (!dateStr) return '-'
  return dayjs(dateStr).format('YYYY-MM-DD HH:mm')
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.seed-review-page {
  .page-header {
    margin-bottom: 20px;

    .page-title {
      font-size: 22px;
      font-weight: 700;
      color: $color-text-primary;
      margin: 0 0 8px 0;
    }

    .page-desc {
      font-size: 14px;
      color: $color-text-secondary;
      margin: 0;
    }
  }

  .stats-row {
    display: flex;
    gap: 16px;
    margin-bottom: 16px;

    .stat-card {
      flex: 1;
      text-align: center;

      :deep(.t-card__body) {
        padding: 24px;
      }

      .stat-value {
        font-size: 32px;
        font-weight: 700;
        margin-bottom: 4px;

        &.pending { color: #F59E0B; }
        &.success { color: #10B981; }
        &.default { color: #6B7280; }
      }

      .stat-label {
        font-size: 13px;
        color: $color-text-secondary;
      }
    }
  }

  .filter-card {
    margin-bottom: 16px;
  }

  .user-name {
    display: block;
    font-weight: 500;
  }

  .user-id-tag {
    font-size: 12px;
    color: $color-text-placeholder;
  }

  .note-text {
    color: $color-text-secondary;
    font-size: 13px;
  }

  .reviewed-text {
    font-size: 12px;
    color: $color-text-placeholder;
  }
}
</style>
