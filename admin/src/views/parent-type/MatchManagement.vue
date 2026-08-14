<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">伴侣匹配</h2>
      <p class="page-header__description">查看所有用户的伴侣匹配关系与匹配报告</p>
    </div>

    <!-- Stats Cards -->
    <div class="stats-row" v-if="stats">
      <div class="stat-card">
        <span class="stat-value">{{ stats.totalMatched || 0 }}</span>
        <span class="stat-label">已匹配对</span>
      </div>
      <div class="stat-card">
        <span class="stat-value">{{ stats.totalPending || 0 }}</span>
        <span class="stat-label">待匹配</span>
      </div>
    </div>

    <!-- 风格组合分布 -->
    <t-card v-if="stats && stats.styleCombos && stats.styleCombos.length" :bordered="false" class="mb-16 combo-card">
      <div class="combo-title">风格组合分布</div>
      <div class="combo-list">
        <span v-for="(c, i) in stats.styleCombos" :key="i" class="combo-item">
          <t-tag :theme="styleTheme(c.aStyle)" variant="light" size="small">{{ c.aLabel }}</t-tag>
          <span class="combo-cross">×</span>
          <t-tag :theme="styleTheme(c.bStyle)" variant="light" size="small">{{ c.bLabel }}</t-tag>
          <span class="combo-count">{{ c.count }}</span>
        </span>
      </div>
    </t-card>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16 filter-card">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-select v-model="filterStatus" placeholder="匹配状态" clearable style="width: 150px" @change="fetchData">
            <t-option value="" label="全部状态" />
            <t-option value="matched" label="已匹配" />
            <t-option value="pending" label="待匹配" />
          </t-select>
        </t-form-item>
        <t-form-item>
          <t-select v-model="filterStyle" placeholder="任一方风格" clearable style="width: 160px" @change="fetchData">
            <t-option value="" label="全部风格" />
            <t-option value="authoritative" label="温暖引路型" />
            <t-option value="authoritarian" label="规则掌舵型" />
            <t-option value="permissive" label="自由暖阳型" />
            <t-option value="uninvolved" label="从容放手型" />
            <t-option value="mixed" label="灵活切换型" />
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
      <t-table :data="list" :columns="columns" row-key="id" hover :loading="loading" empty="暂无匹配记录">
        <template #userA="{ row }">
          <div class="user-cell">
            <t-avatar :image="row.user_a_avatar" size="small">{{ (row.user_a_nickname || '?').charAt(0) }}</t-avatar>
            <div class="user-meta">
              <span class="user-name">{{ row.user_a_nickname || '用户#' + row.user_a_id }}</span>
              <t-tag :theme="styleTheme(row.user_a_style)" variant="light" size="small">{{ row.user_a_style_label }}</t-tag>
            </div>
          </div>
        </template>
        <template #userB="{ row }">
          <div v-if="row.user_b_id" class="user-cell">
            <t-avatar :image="row.user_b_avatar" size="small">{{ (row.user_b_nickname || '?').charAt(0) }}</t-avatar>
            <div class="user-meta">
              <span class="user-name">{{ row.user_b_nickname || '用户#' + row.user_b_id }}</span>
              <t-tag :theme="styleTheme(row.user_b_style)" variant="light" size="small">{{ row.user_b_style_label }}</t-tag>
            </div>
          </div>
          <span v-else class="text-muted">—</span>
        </template>
        <template #status="{ row }">
          <t-tag :theme="row.status === 'matched' ? 'success' : 'default'" variant="light" size="small">
            {{ row.status === 'matched' ? '已匹配' : '待匹配' }}
          </t-tag>
        </template>
        <template #matchedAt="{ row }">
          {{ row.matched_at ? row.matched_at.substring(0, 16) : '—' }}
        </template>
        <template #action="{ row }">
          <t-button
            theme="primary"
            variant="text"
            size="small"
            :disabled="!row.match_report"
            @click="openReport(row)"
          >
            查看报告
          </t-button>
        </template>
      </t-table>
    </t-card>

    <!-- 匹配报告 Drawer -->
    <t-drawer v-model:visible="reportVisible" header="匹配报告" size="520px" :footer="false">
      <div v-if="currentReport" class="report-body">
        <div class="report-word" v-if="currentReport.oneWord">
          <t-tag theme="primary" variant="light">{{ currentReport.oneWord }}</t-tag>
        </div>
        <div class="report-section" v-if="currentReport.compatibility">
          <div class="report-section-title">兼容性分析</div>
          <p class="report-text">{{ currentReport.compatibility }}</p>
        </div>
        <div class="report-section" v-if="currentReport.strengths && currentReport.strengths.length">
          <div class="report-section-title">组合优势</div>
          <ul class="report-list">
            <li v-for="(s, i) in currentReport.strengths" :key="i">{{ s }}</li>
          </ul>
        </div>
        <div class="report-section" v-if="currentReport.challenges && currentReport.challenges.length">
          <div class="report-section-title">潜在挑战</div>
          <ul class="report-list">
            <li v-for="(s, i) in currentReport.challenges" :key="i">{{ s }}</li>
          </ul>
        </div>
        <div class="report-section" v-if="currentReport.tips && currentReport.tips.length">
          <div class="report-section-title">合作建议</div>
          <ul class="report-list">
            <li v-for="(s, i) in currentReport.tips" :key="i">{{ s }}</li>
          </ul>
        </div>
        <div v-if="!currentReport.compatibility && rawReportText" class="report-section">
          <pre class="report-raw">{{ rawReportText }}</pre>
        </div>
      </div>
    </t-drawer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMatchList, getMatchStats } from '@/api/match'

const STYLE_THEMES = {
  authoritative: 'success',
  authoritarian: 'warning',
  permissive: 'primary',
  uninvolved: 'default',
  mixed: 'primary'
}

const columns = [
  { colKey: 'id', title: 'ID', width: 70 },
  { colKey: 'userA', title: '发起方', width: 200, cell: 'userA' },
  { colKey: 'userB', title: '接收方', width: 200, cell: 'userB' },
  { colKey: 'status', title: '状态', width: 100, align: 'center', cell: 'status' },
  { colKey: 'matchedAt', title: '匹配时间', width: 150, cell: 'matchedAt' },
  { colKey: 'action', title: '操作', width: 110, align: 'center', cell: 'action' }
]

const list = ref([])
const stats = ref(null)
const loading = ref(false)
const filterStatus = ref('')
const filterStyle = ref('')

const reportVisible = ref(false)
const currentReport = ref(null)
const rawReportText = ref('')

function styleTheme(code) {
  return STYLE_THEMES[code] || 'default'
}

function openReport(row) {
  currentReport.value = row.match_report_parsed || null
  rawReportText.value = row.match_report || ''
  reportVisible.value = true
}

async function fetchData() {
  loading.value = true
  try {
    const params = {}
    if (filterStatus.value) params.status = filterStatus.value
    if (filterStyle.value) params.style = filterStyle.value

    const [listRes, statsRes] = await Promise.all([
      getMatchList(params),
      getMatchStats()
    ])

    const data = listRes.data
    list.value = Array.isArray(data) ? data : (data?.list || data?.rows || [])
    stats.value = statsRes.data
  } catch (e) {
    console.warn('获取匹配数据失败', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-meta {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-size: 13px;
  color: var(--color-text-primary);
}

.text-muted {
  color: var(--color-text-tertiary);
}

/* 风格组合分布 */
.combo-title {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: 12px;
}

.combo-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.combo-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border: 1px solid var(--color-border-light);
  border-radius: 6px;
}

.combo-cross {
  color: var(--color-text-tertiary);
  font-size: 12px;
}

.combo-count {
  margin-left: 2px;
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
}

/* 报告 Drawer */
.report-body {
  padding: 4px 0;
}

.report-word {
  margin-bottom: 16px;
}

.report-section {
  margin-bottom: 20px;
}

.report-section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 8px;
}

.report-text {
  font-size: 13px;
  line-height: 1.7;
  color: var(--color-text-secondary);
  margin: 0;
}

.report-list {
  margin: 0;
  padding-left: 18px;
}

.report-list li {
  font-size: 13px;
  line-height: 1.8;
  color: var(--color-text-secondary);
}

.report-raw {
  white-space: pre-wrap;
  font-size: 12px;
  color: var(--color-text-secondary);
}
</style>
