<template>
  <div class="weekly-report-page page-container table-page">
    <div class="page-header">
      <h2 class="page-title">周报管理</h2>
      <p class="page-desc">查看所有用户生成的成长周报，内容与小程序端展示完全一致</p>
    </div>

    <!-- 筛选栏 -->
    <t-card class="filter-card" :bordered="false">
      <t-form layout="inline" @submit="handleSearch" @reset="handleReset">
        <t-form-item label="用户ID">
          <t-input v-model="filters.userId" placeholder="输入用户ID" clearable style="width: 180px" />
        </t-form-item>
        <t-form-item label="状态">
          <t-select v-model="filters.status" placeholder="全部" clearable style="width: 150px">
            <t-option value="READY" label="已生成" />
            <t-option value="PENDING" label="生成中" />
            <t-option value="FAILED" label="失败" />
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
        <template #user="{ row }">
          <span>{{ row.user_nickname || '-' }}</span>
          <span class="user-id-tag">{{ row.user_id }}</span>
        </template>
        <template #week="{ row }">
          <span class="week-range">{{ row.week_start }} ~ {{ row.week_end }}</span>
        </template>
        <template #keywords="{ row }">
          <t-tag
            v-for="(tag, i) in parseKeywords(row.keywords)"
            :key="i"
            theme="primary"
            variant="light"
            size="small"
            style="margin: 2px"
          >
            {{ tag }}
          </t-tag>
          <span v-if="!parseKeywords(row.keywords).length" class="text-muted">-</span>
        </template>
        <template #activity_count="{ row }">
          <t-tag theme="default" variant="light">{{ row.activity_count }} 条记录</t-tag>
        </template>
        <template #status="{ row }">
          <t-tag :theme="statusTheme(row.status)" variant="light">
            {{ statusLabel(row.status) }}
          </t-tag>
        </template>
        <template #is_manual="{ row }">
          <t-tag v-if="row.is_manual === 1" theme="warning" variant="light">手动</t-tag>
          <span v-else class="text-muted">自动</span>
        </template>
        <template #created_at="{ row }">
          <span class="text-muted">{{ formatTime(row.created_at) }}</span>
        </template>
        <template #op="{ row }">
          <t-button theme="primary" variant="text" size="small" @click="openDetail(row)">
            详情
          </t-button>
        </template>
      </t-table>
    </t-card>

    <!-- 详情 Drawer -->
    <t-drawer
      v-model:visible="drawerVisible"
      header="周报详情"
      size="600px"
      :footer="false"
    >
      <div v-if="detail" class="report-detail">
        <!-- 头部信息 -->
        <div class="detail-header">
          <div class="detail-meta">
            <span class="detail-user">{{ detail.user_nickname || '用户' + detail.user_id }}</span>
            <t-tag :theme="statusTheme(detail.status)" variant="light" size="small">
              {{ statusLabel(detail.status) }}
            </t-tag>
            <t-tag v-if="detail.is_manual === 1" theme="warning" variant="light" size="small">手动生成</t-tag>
            <t-tag v-else theme="default" variant="light" size="small">自动生成</t-tag>
          </div>
          <div class="detail-week">{{ detail.week_start }} ~ {{ detail.week_end }}</div>
          <div class="detail-activity">
            <t-icon name="file-text" size="14px" />
            本周 {{ detail.activity_count }} 条活动记录
          </div>
        </div>

        <!-- 关键词 -->
        <div v-if="parseKeywords(detail.keywords).length" class="detail-section">
          <div class="detail-tags">
            <t-tag
              v-for="(tag, i) in parseKeywords(detail.keywords)"
              :key="i"
              theme="primary"
              variant="light"
            >
              {{ tag }}
            </t-tag>
          </div>
        </div>

        <t-divider />

        <!-- 你关注了什么 -->
        <div v-if="detail.concerns_summary" class="detail-section">
          <h4 class="section-title">你关注了什么</h4>
          <p class="section-text">{{ detail.concerns_summary }}</p>
        </div>

        <!-- 你观察到了什么 -->
        <div v-if="detail.observations_summary" class="detail-section">
          <h4 class="section-title">你观察到了什么</h4>
          <p class="section-text">{{ detail.observations_summary }}</p>
        </div>

        <!-- 智能观察（Markdown 渲染） -->
        <div v-if="detail.ai_insight" class="detail-section">
          <h4 class="section-title">智能观察</h4>
          <div class="markdown-content" v-html="mdToHtml(detail.ai_insight)" />
        </div>

        <!-- 下周建议（Markdown 渲染 + 高亮背景） -->
        <div v-if="detail.weekly_tip" class="detail-section">
          <h4 class="section-title">下周建议</h4>
          <div class="tip-content markdown-content" v-html="mdToHtml(detail.weekly_tip)" />
        </div>

        <!-- 完整周报（Markdown 渲染） -->
        <div v-if="detail.full_content" class="detail-section">
          <h4 class="section-title">完整周报</h4>
          <div class="markdown-content full-report" v-html="mdToHtml(detail.full_content)" />
        </div>
      </div>
      <t-loading v-else :loading="detailLoading" text="加载中..." />
    </t-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getReportList, getReportDetail } from '@/api/weekly-report'
import { mdToHtml, parseKeywords } from '@/utils/markdown'

const loading = ref(false)
const list = ref([])
const filters = reactive({ userId: '', status: '' })
const pagination = reactive({ current: 1, pageSize: 10, total: 0 })

const columns = [
  { colKey: 'user', title: '用户', width: 140 },
  { colKey: 'week', title: '周范围', width: 200 },
  { colKey: 'keywords', title: '关键词', width: 200 },
  { colKey: 'activity_count', title: '活跃度', width: 100 },
  { colKey: 'status', title: '状态', width: 80 },
  { colKey: 'is_manual', title: '生成方式', width: 80 },
  { colKey: 'created_at', title: '生成时间', width: 160 },
  { colKey: 'op', title: '操作', width: 80, fixed: 'right' }
]

// Drawer state
const drawerVisible = ref(false)
const detail = ref(null)
const detailLoading = ref(false)

function statusTheme(status) {
  const map = { READY: 'success', PENDING: 'warning', FAILED: 'danger' }
  return map[status] || 'default'
}

function statusLabel(status) {
  const map = { READY: '已生成', PENDING: '生成中', FAILED: '失败' }
  return map[status] || status || '-'
}

function formatTime(dateStr) {
  if (!dateStr) return '-'
  // 兼容 ISO 格式和 MySQL 格式
  return dateStr.replace('T', ' ').substring(0, 19)
}

async function fetchList() {
  loading.value = true
  try {
    const params = {
      page: pagination.current,
      pageSize: pagination.pageSize
    }
    if (filters.userId) params.userId = filters.userId
    if (filters.status) params.status = filters.status

    const res = await getReportList(params)
    list.value = res.rows || []
    pagination.total = res.total || 0
  } catch {
    // 错误由 request interceptor 统一处理
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  fetchList()
}

function handleReset() {
  filters.userId = ''
  filters.status = ''
  pagination.current = 1
  fetchList()
}

function onPageChange(pageInfo) {
  pagination.current = pageInfo.current
  pagination.pageSize = pageInfo.pageSize
  fetchList()
}

async function openDetail(row) {
  drawerVisible.value = true
  detail.value = null
  detailLoading.value = true
  try {
    const res = await getReportDetail(row.id)
    detail.value = res.data || res
  } catch {
    // 错误由 request interceptor 统一处理
  } finally {
    detailLoading.value = false
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style lang="scss" scoped>
.weekly-report-page {
  // 布局由 page-container 全局样式提供
}

.page-header {
  margin-bottom: 20px;

  .page-title {
    font-size: 22px;
    font-weight: 700;
    color: var(--color-text-primary);
    margin: 0 0 6px 0;
  }

  .page-desc {
    font-size: 13px;
    color: var(--color-text-secondary);
    margin: 0;
  }
}

.filter-card {
  margin-bottom: 16px;
}

.list-card {
  .user-id-tag {
    font-size: 11px;
    color: var(--color-text-placeholder);
    margin-left: 6px;
    background: var(--color-bg-secondary);
    padding: 1px 6px;
    border-radius: 4px;
  }

  .week-range {
    font-size: 13px;
    color: var(--color-text-secondary);
    white-space: nowrap;
  }

  .text-muted {
    color: var(--color-text-placeholder);
    font-size: 13px;
  }
}

/* ── Drawer Detail ── */
.report-detail {
  padding-bottom: 24px;
}

.detail-header {
  margin-bottom: 16px;

  .detail-meta {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;

    .detail-user {
      font-size: 16px;
      font-weight: 600;
      color: var(--color-text-primary);
    }
  }

  .detail-week {
    font-size: 14px;
    color: var(--color-text-secondary);
    margin-bottom: 4px;
  }

  .detail-activity {
    font-size: 13px;
    color: var(--color-text-placeholder);
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.detail-section {
  margin-bottom: 20px;

  .section-title {
    font-size: 15px;
    font-weight: 600;
    color: var(--color-text-primary);
    margin: 0 0 10px 0;
    padding-left: 10px;
    border-left: 3px solid var(--brand-primary, #ff8c42);
  }

  .section-text {
    font-size: 14px;
    color: var(--color-text-secondary);
    line-height: 1.7;
    white-space: pre-wrap;
  }
}

/* Markdown 渲染内容 */
.markdown-content {
  font-size: 14px;
  color: var(--color-text-primary);
  line-height: 1.8;

  :deep(h1), :deep(h2), :deep(h3), :deep(h4), :deep(h5), :deep(h6) {
    font-weight: 600;
    margin: 16px 0 8px 0;
    color: var(--color-text-primary);
  }
  :deep(h3) { font-size: 16px; }
  :deep(h4) { font-size: 15px; }

  :deep(p) {
    margin: 8px 0;
  }

  :deep(strong) {
    font-weight: 600;
    color: var(--color-text-primary);
  }

  :deep(ul), :deep(ol) {
    padding-left: 20px;
    margin: 8px 0;
  }

  :deep(li) {
    margin: 4px 0;
  }

  :deep(hr) {
    border: none;
    border-top: 1px solid var(--color-border-light);
    margin: 16px 0;
  }
}

/* 下周建议高亮 */
.tip-content {
  background: #fff8e1;
  border: 1px solid #ffe0b2;
  border-radius: 8px;
  padding: 12px 16px;
}

/* 完整周报 */
.full-report {
  background: var(--color-bg-secondary);
  border-radius: 8px;
  padding: 16px;
}
</style>
