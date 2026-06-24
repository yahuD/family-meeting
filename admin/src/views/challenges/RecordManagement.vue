<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">挑战记录</h2>
      <p class="page-header__description">查看用户的挑战参与记录和每日打卡详情</p>
    </div>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-input
            v-model="filterUser"
            placeholder="搜索用户..."
            clearable
            style="width: 180px"
          >
            <template #prefix-icon><t-icon name="search" /></template>
          </t-input>
        </t-form-item>
        <t-form-item>
          <t-select
            v-model="filterStatus"
            placeholder="选择状态"
            clearable
            style="width: 140px"
          >
            <t-option value="all" label="全部状态" />
            <t-option value="active" label="进行中" />
            <t-option value="completed" label="已完成" />
          </t-select>
        </t-form-item>
        <t-form-item>
          <t-button theme="default" @click="fetchRecords">
            <template #icon><t-icon name="refresh" /></template>
            刷新
          </t-button>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- Table -->
    <t-card :bordered="false">
      <t-table
        :data="filteredRecords"
        :columns="columns"
        row-key="id"
        hover
        :loading="loading"
        :empty="'暂无挑战记录'"
        :expanded-row-keys="expandedRowKeys"
        @expanded-row-keys-change="handleExpandChange"
      >
        <template #user="{ row }">
          <div class="user-cell">
            <t-avatar :image="getUserAvatar(row.userId)" size="small">{{ getUserName(row.userId).charAt(0) }}</t-avatar>
            <span>{{ getUserName(row.userId) }}</span>
          </div>
        </template>
        <template #completionRate="{ row }">
          <t-progress
            :percentage="Math.round(((row.checkedDays || 0) / (row.totalDays || 7)) * 100)"
            :label="`${row.checkedDays || 0}/${row.totalDays || 7}`"
            :color="getProgressColor(row)"
            size="small"
          />
        </template>
        <template #status="{ row }">
          <t-tag
            :theme="row.status === 'active' ? 'primary' : 'success'"
            variant="light"
          >
            {{ row.status === 'active' ? '进行中' : row.status === 'completed' ? '已完成' : row.status }}
          </t-tag>
        </template>
        <template #operation="{ row }">
          <t-space>
            <t-link theme="primary" @click="viewAiReview(row)">AI 点评</t-link>
          </t-space>
        </template>

        <template #expandedRow="{ row }">
          <div class="expanded-content">
            <h4 class="expanded-title">每日打卡详情</h4>
            <t-table
              :data="checkinDetails[row.id] || []"
              :columns="checkinColumns"
              row-key="id"
              size="small"
              :bordered="true"
              :pagination="false"
            >
              <template #status="{ row: c }">
                <t-tag
                  :theme="c.completed === 1 ? 'success' : 'default'"
                  variant="light"
                  size="small"
                >
                  {{ c.completed === 1 ? '已完成' : '未完成' }}
                </t-tag>
              </template>
              <template #note="{ row: c }">
                {{ c.note || '-' }}
              </template>
            </t-table>
          </div>
        </template>
      </t-table>

      <!-- Pagination -->
      <div class="pagination-wrapper">
        <t-pagination
          v-model="currentPage"
          :total="totalRecords"
          :page-size="pageSize"
          @change="handlePageChange"
        />
      </div>
    </t-card>

    <!-- AI Review Dialog -->
    <t-dialog
      v-model:visible="reviewDialogVisible"
      header="AI 点评"
      width="600px"
      :footer="false"
    >
      <div v-if="currentReview" class="review-dialog">
        <div class="review-meta">
          <span><strong>用户：</strong>{{ getUserName(currentReview.userId) }}</span>
          <span><strong>挑战：</strong>{{ currentReview.title }}</span>
          <span><strong>周范围：</strong>{{ currentReview.weekStart }} 至 {{ currentReview.weekEnd }}</span>
        </div>
        <t-divider />
        <div class="review-score">
          <span class="review-score-label">完成情况</span>
          <span>{{ currentReview.checkedDays }}/{{ currentReview.totalDays }} 天</span>
        </div>
        <div class="review-content" v-if="currentReview.aiReview">
          <h4>AI 点评内容</h4>
          <p>{{ currentReview.aiReview }}</p>
        </div>
      </div>
      <t-loading v-else text="加载中..." />
    </t-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import { getRecords, getCheckins } from '@/api/challenge'
import { getWechatUsers } from '@/api/user'

const records = ref([])
const loading = ref(false)
const userMap = ref({})
const filterUser = ref('')
const filterStatus = ref('all')
const currentPage = ref(1)
const pageSize = ref(10)
const totalRecords = ref(0)
const expandedRowKeys = ref([])
const checkinDetails = ref({})
const loadingCheckins = ref({})

const columns = [
  { colKey: 'user', title: '用户', width: 120, cell: 'user' },
  { colKey: 'title', title: '挑战标题', ellipsis: true },
  { colKey: 'weekStart', title: '开始日期', width: 120 },
  { colKey: 'weekEnd', title: '结束日期', width: 120 },
  { colKey: 'completionRate', title: '完成率', width: 200, cell: 'completionRate' },
  { colKey: 'status', title: '状态', width: 90, align: 'center', cell: 'status' },
  { colKey: 'operation', title: '操作', width: 100, align: 'center', cell: 'operation' }
]

const checkinColumns = [
  { colKey: 'checkinDate', title: '日期', width: 120 },
  { colKey: 'status', title: '状态', width: 90, align: 'center', cell: 'status' },
  { colKey: 'note', title: '打卡备注', ellipsis: true, cell: 'note' }
]

const filteredRecords = computed(() => {
  let data = records.value
  if (filterStatus.value && filterStatus.value !== 'all') {
    data = data.filter(item => item.status === filterStatus.value)
  }
  return data
})

async function fetchUsers() {
  try {
    const res = await getWechatUsers({ page: 1, pageSize: 1000 })
    let list = []
    if (res.data && res.data.list) {
      list = res.data.list
    } else if (res.data && res.data.rows) {
      list = res.data.rows
    } else if (Array.isArray(res.data)) {
      list = res.data
    }
    const map = {}
    list.forEach(u => {
      map[u.id] = { nickname: u.nickname || '', avatarUrl: u.avatarUrl || '' }
    })
    userMap.value = map
  } catch (e) {
    console.error('获取用户列表失败:', e)
  }
}

function getUserName(userId) {
  const u = userMap.value[userId]
  return u ? u.nickname : `用户${userId}`
}

function getUserAvatar(userId) {
  const u = userMap.value[userId]
  return u?.avatarUrl || ''
}

async function fetchRecords() {
  loading.value = true
  try {
    const res = await getRecords({ page: currentPage.value, pageSize: pageSize.value })
    const list = res.data?.rows || res.data?.list || (Array.isArray(res.data) ? res.data : [])
    if (Array.isArray(list)) {
      records.value = list
      totalRecords.value = res.data?.total || list.length
    }
  } catch (e) {
    console.error('获取挑战记录失败:', e)
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  currentPage.value = page
  fetchRecords()
}

async function handleExpandChange(keys) {
  expandedRowKeys.value = keys
  // 预加载打卡详情
  for (const key of keys) {
    if (!checkinDetails.value[key]) {
      loadingCheckins.value[key] = true
      try {
        const res = await getCheckins(key)
        checkinDetails.value[key] = Array.isArray(res.data) ? res.data : (res.data?.rows || [])
      } catch (e) {
        console.error('获取打卡详情失败:', e)
        checkinDetails.value[key] = []
      } finally {
        loadingCheckins.value[key] = false
      }
    }
  }
}

function getProgressColor(row) {
  const rate = (row.checkedDays || 0) / (row.totalDays || 7)
  if (rate >= 0.8) return { from: '#FF6B5B', to: '#FF8E7A' }
  if (rate >= 0.5) return { from: '#0052D9', to: '#4DB8FF' }
  return { from: '#DCDCDC', to: '#BBBBBB' }
}

const reviewDialogVisible = ref(false)
const currentReview = ref(null)

function viewAiReview(row) {
  currentReview.value = row
  reviewDialogVisible.value = true
}

onMounted(async () => {
  await fetchUsers()
  fetchRecords()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.expanded-content {
  padding: 20px 24px;
  background: linear-gradient(135deg, #FAFBFC, $color-bg);
  border-radius: $radius-md;
  padding: 20px 24px;
  background: linear-gradient(135deg, #FAFBFC, $color-bg);
  border-radius: $radius-md;
}

.expanded-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.mb-16 {
  :deep(.t-card) {
    border-radius: $radius-lg;
    border: 1px solid $color-border-light;
  }
}

.review-dialog {
  .review-meta {
    display: flex;
    flex-wrap: wrap;
    flex-wrap: wrap;
    gap: 24px;
    font-size: 14px;
    color: var(--color-text-secondary);

    span strong {
      color: var(--color-text-primary);
    }

    span strong {
      color: var(--color-text-primary);
    }
  }

  .review-score {
    display: flex;
    align-items: center;
    gap: 12px;
    margin: 20px 0;
    padding: 12px 16px;
    background: $brand-primary-50;
    border-radius: $radius-md;
    margin: 20px 0;
    padding: 12px 16px;
    background: $brand-primary-50;
    border-radius: $radius-md;

    &-label {
      font-weight: 600;
      font-size: 14px;
      color: var(--color-text-primary);
      color: var(--color-text-primary);
    }
  }

  .review-content {
    h4 {
      font-size: 14px;
      font-weight: 600;
      margin-bottom: 8px;
      color: var(--color-text-primary);
      display: flex;
      align-items: center;
      gap: 6px;

      &::before {
        content: '';
        width: 3px;
        height: 14px;
        background: $brand-primary;
        border-radius: 2px;
      }
      display: flex;
      align-items: center;
      gap: 6px;

      &::before {
        content: '';
        width: 3px;
        height: 14px;
        background: $brand-primary;
        border-radius: 2px;
      }
    }

    p {
      font-size: 14px;
      line-height: 1.8;
      color: var(--color-text-secondary);
    }
  }
}
</style>
