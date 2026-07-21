<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">评估总览</h2>
      <p class="page-header__description">查看所有用户的育儿风格测评结果与风格分布</p>
    </div>

    <!-- Stats Cards -->
    <div class="stats-row" v-if="stats">
      <div class="stat-card">
        <span class="stat-value">{{ stats.totalUsers || 0 }}</span>
        <span class="stat-label">已测评用户</span>
      </div>
      <div
        v-for="(item, code) in stats.distribution"
        :key="code"
        class="stat-card stat-card-style"
        :class="'stat-' + code"
      >
        <span class="stat-value stat-value-sm">{{ item.count }}</span>
        <span class="stat-label">{{ item.label }}</span>
      </div>
    </div>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16 filter-card">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-select
            v-model="filterStyle"
            placeholder="主导风格"
            clearable
            style="width: 160px"
            @change="fetchData"
          >
            <t-option value="" label="全部风格" />
            <t-option value="authoritative" label="温暖引路型" />
            <t-option value="authoritarian" label="规则掌舵型" />
            <t-option value="permissive" label="自由暖阳型" />
            <t-option value="uninvolved" label="从容放手型" />
            <t-option value="mixed" label="灵活切换型" />
          </t-select>
        </t-form-item>
        <t-form-item>
          <t-select
            v-model="filterAppSource"
            placeholder="来源小程序"
            clearable
            style="width: 150px"
            @change="fetchData"
          >
            <t-option value="" label="全部来源" />
            <t-option value="family_meeting" label="家晤" />
            <t-option value="parent_type" label="父母型格" />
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
      <t-table
        :data="list"
        :columns="columns"
        row-key="id"
        hover
        :loading="loading"
        :empty="'暂无测评数据'"
      >
        <template #avatar="{ row }">
          <t-avatar :image="row.avatar_url" size="medium">
            {{ (row.nickname || '').charAt(0) }}
          </t-avatar>
        </template>
        <template #appSource="{ row }">
          <t-tag :theme="row.app_source === 'parent_type' ? 'warning' : 'primary'" variant="light" size="small">
            {{ row.app_source === 'parent_type' ? '父母型格' : '家晤' }}
          </t-tag>
        </template>
        <template #primaryStyle="{ row }">
          <t-tag :theme="styleTheme(row.primary_style)" variant="light" size="small">
            {{ row.primary_label || row.primary_style }}
          </t-tag>
        </template>
        <template #secondaryStyle="{ row }">
          <span v-if="row.secondary_label">{{ row.secondary_label }}</span>
          <span v-else class="text-muted">-</span>
        </template>
        <template #scores="{ row }">
          <span class="scores-text">{{ scoresText(row.scores) }}</span>
        </template>
        <template #completedAt="{ row }">
          {{ formatTime(row.created_at) }}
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
import dayjs from 'dayjs'
import { getAssessmentList, getAssessmentStats } from '@/api/assessment'

const list = ref([])
const stats = ref(null)
const loading = ref(false)
const filterStyle = ref('')
const filterAppSource = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)

const STYLE_LABELS = {
  authoritative: '温暖引路型',
  authoritarian: '规则掌舵型',
  permissive: '自由暖阳型',
  uninvolved: '从容放手型',
  mixed: '灵活切换型'
}

const STYLE_THEMES = {
  authoritative: 'success',
  authoritarian: 'warning',
  permissive: 'primary',
  uninvolved: 'default',
  mixed: 'primary'
}

const columns = [
  { colKey: 'avatar', title: '头像', width: 70, cell: 'avatar' },
  { colKey: 'nickname', title: '昵称', width: 120 },
  { colKey: 'appSource', title: '来源', width: 100, align: 'center', cell: 'appSource' },
  { colKey: 'primaryStyle', title: '主导风格', width: 130, align: 'center', cell: 'primaryStyle' },
  { colKey: 'secondaryStyle', title: '次要风格', width: 120, align: 'center', cell: 'secondaryStyle' },
  { colKey: 'scores', title: '四型得分', width: 280, cell: 'scores' },
  { colKey: 'completedAt', title: '测评时间', width: 170, cell: 'completedAt' }
]

function styleTheme(code) {
  return STYLE_THEMES[code] || 'default'
}

function scoresText(scores) {
  if (!scores) return '-'
  return ['authoritative', 'authoritarian', 'permissive', 'uninvolved']
    .map(code => `${STYLE_LABELS[code]} ${scores[code] ?? 0}`)
    .join(' · ')
}

function formatTime(date) {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const paginatedList = ref([])

function paginate() {
  const start = (currentPage.value - 1) * pageSize.value
  paginatedList.value = list.value.slice(start, start + pageSize.value)
}

function handlePageChange(pageInfo) {
  currentPage.value = pageInfo.current
  paginate()
}

async function fetchData() {
  loading.value = true
  try {
    const params = {}
    if (filterStyle.value) params.style = filterStyle.value
    if (filterAppSource.value) params.appSource = filterAppSource.value

    const [listRes, statsRes] = await Promise.all([
      getAssessmentList(params),
      getAssessmentStats()
    ])

    const data = listRes.data
    list.value = Array.isArray(data) ? data : (data?.list || data?.rows || [])
    totalCount.value = list.value.length
    currentPage.value = 1
    paginate()

    stats.value = statsRes.data
  } catch (e) {
    console.error('获取评估数据失败:', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.mb-16 {
  :deep(.t-card) {
    border-radius: $radius-lg;
    border: 1px solid $color-border-light;
  }
}

/* ── Stats Row ── */
.stats-row {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.stat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 20px;
  border-radius: 10px;
  background: #fff;
  border: 1px solid $color-border-light;
  min-width: 100px;
  flex: 1;

  .stat-value {
    font-size: 28px;
    font-weight: 700;
    color: var(--color-text-primary);
  }

  .stat-value-sm {
    font-size: 22px;
  }

  .stat-label {
    font-size: 12px;
    color: var(--color-text-tertiary);
    margin-top: 4px;
    text-align: center;
  }
}

.stat-card-style {
  &.stat-authoritative { border-top: 3px solid var(--td-success-color); }
  &.stat-authoritarian { border-top: 3px solid var(--td-warning-color); }
  &.stat-permissive { border-top: 3px solid var(--td-brand-color); }
  &.stat-uninvolved { border-top: 3px solid var(--td-text-color-placeholder); }
  &.stat-mixed { border-top: 3px solid var(--td-brand-color-7); }
}

/* ── Table ── */
:deep(.t-table) {
  border-radius: $radius-lg;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.text-muted {
  color: var(--color-text-tertiary);
}

.scores-text {
  font-size: 12px;
  color: var(--color-text-secondary);
  white-space: nowrap;
}

/* ── Mobile ── */
@media (max-width: 768px) {
  .stats-row {
    gap: 8px;
  }

  .stat-card {
    padding: 12px 14px;
    min-width: 70px;

    .stat-value { font-size: 22px; }
    .stat-value-sm { font-size: 18px; }
  }

  .filter-card :deep(.t-form-inline) {
    flex-wrap: wrap;
    gap: 8px;
  }

  .pagination-wrapper {
    justify-content: center;
  }
}
</style>
