<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-header__title">仪表盘</h2>
      <p class="page-header__description">家晤平台数据概览</p>
    </div>

    <!-- 功能开关 -->
    <div class="feature-toggles">
      <t-card :bordered="false" class="toggle-card">
        <div class="toggle-item">
          <div class="toggle-left">
            <div class="toggle-icon" :style="{ background: aiChatEnabled ? '#E8F8F2' : '#FFF8F0' }">
              <t-icon name="chat" size="22px" :style="{ color: aiChatEnabled ? '#2BA471' : '#E37318' }" />
            </div>
            <div class="toggle-text">
              <div class="toggle-label">AI 对话功能</div>
              <div class="toggle-desc">
                {{ aiChatEnabled ? '小程序正常显示"AI对话"菜单' : '小程序已隐藏"AI对话"菜单（审核模式）' }}
              </div>
            </div>
          </div>
          <t-switch
            :value="aiChatEnabled"
            :loading="switchLoading"
            @change="onAiChatToggle"
            size="large"
          />
        </div>
      </t-card>
    </div>

    <!-- Stats Cards -->
    <div class="stats-row">
      <div class="stat-card">
        <t-card :bordered="false" class="stat-card-inner">
          <div class="stat-item">
            <div class="stat-icon" style="background: linear-gradient(135deg, #E8F4FF, #D6EBFF);">
              <t-icon name="user" size="26px" style="color: #4A90D9;" />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ loading ? '-' : stats.totalUsers.toLocaleString() }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
        </t-card>
      </div>

      <div class="stat-card">
        <t-card :bordered="false" class="stat-card-inner">
          <div class="stat-item">
            <div class="stat-icon" style="background: linear-gradient(135deg, #E8F8F2, #D1F2E2);">
              <t-icon name="chat" size="26px" style="color: #2BA471;" />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ loading ? '-' : stats.todayChats.toLocaleString() }}</div>
              <div class="stat-label">今日活跃对话</div>
            </div>
          </div>
        </t-card>
      </div>

      <div class="stat-card">
        <t-card :bordered="false" class="stat-card-inner">
          <div class="stat-item">
            <div class="stat-icon" style="background: linear-gradient(135deg, #FFF5F3, #FFE8E4);">
              <t-icon name="calendar" size="26px" style="color: #E55A4A;" />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ loading ? '-' : stats.weeklyObservations.toLocaleString() }}</div>
              <div class="stat-label">本周观察记录</div>
            </div>
          </div>
        </t-card>
      </div>

      <!-- AI 反馈概览 (PRD P0-1) -->
      <div class="stat-card stat-card--feedback">
        <t-card :bordered="false" class="stat-card-inner">
          <div class="stat-item">
            <div class="stat-icon" style="background: linear-gradient(135deg, #EDF4FC, #D6EBFF);">
              <t-icon name="thumb-up" size="26px" style="color: #4A90D9;" />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ loading ? '-' : stats.feedbackTotal.toLocaleString() }}</div>
              <div class="stat-label flex-between">
                <span>AI 反馈总数</span>
                <span class="feedback-rate" v-if="stats.feedbackTotal > 0">
                  👍 {{ stats.feedbackPositive }} / 👎 {{ stats.feedbackNegative }}
                </span>
              </div>
            </div>
          </div>
        </t-card>
      </div>
    </div>

    <!-- Charts Row -->
    <div class="charts-row">
      <div class="chart-card chart-card--line">
        <t-card :bordered="false" title="近7天对话趋势">
          <div ref="lineChartRef" class="chart-box"></div>
        </t-card>
      </div>

      <div class="chart-card chart-card--doughnut">
        <t-card :bordered="false" title="观察记录心情分布">
          <div ref="doughnutChartRef" class="chart-box"></div>
        </t-card>
      </div>
    </div>

    <!-- Second Charts Row -->
    <div class="charts-row">
      <div class="chart-card chart-card--bar">
        <t-card :bordered="false" title="近7天每日观察记录">
          <div ref="barChartRef" class="chart-box"></div>
        </t-card>
      </div>
    </div>

    <!-- Recent Conversations Table -->
    <t-card :bordered="false" title="最近对话" class="mt-24">
      <t-table
        :data="recentConversations"
        :columns="conversationColumns"
        row-key="id"
        hover
        size="medium"
        :pagination="false"
        :loading="loading"
      >
        <template #status="{ row }">
          <t-tag :theme="row.status === 'active' ? 'success' : 'default'" variant="light">
            {{ row.status === 'active' ? '活跃中' : '已结束' }}
          </t-tag>
        </template>
        <template #lastMessageTime="{ row }">
          {{ formatTime(row.lastMessageTime) }}
        </template>
      </t-table>
    </t-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { getAiChatSwitch, updateAiChatSwitch } from '@/api/app'
import { getDashboardStats } from '@/api/dashboard'
import { getConversations } from '@/api/chat'
import { getWechatUsers } from '@/api/user'

const stats = reactive({
  totalUsers: 0,
  todayChats: 0,
  weeklyObservations: 0,
  feedbackPositive: 0,
  feedbackNegative: 0,
  feedbackTotal: 0
})

const recentConversations = ref([])
const loading = ref(true)

// AI 对话开关
const aiChatEnabled = ref(false)
const switchLoading = ref(false)
const aiConfigId = ref(0)

async function fetchAiChatSwitch() {
  try {
    const res = await getAiChatSwitch()
    const data = res?.data || res
    aiChatEnabled.value = data.configValue !== 'false'
    aiConfigId.value = data.configId ?? 0
  } catch (e) {
    console.warn('获取 AI 开关状态失败', e)
  }
}

async function onAiChatToggle(val) {
  switchLoading.value = true
  try {
    await updateAiChatSwitch({
      configId: aiConfigId.value,
      configValue: val ? 'true' : 'false'
    })
    aiChatEnabled.value = val
    MessagePlugin.success(val ? 'AI 对话已开启' : 'AI 对话已关闭（审核模式）')
  } catch (e) {
    aiChatEnabled.value = !val
    MessagePlugin.error('开关切换失败，请重试')
  } finally {
    switchLoading.value = false
  }
}

const conversationColumns = [
  { colKey: 'id', title: 'ID', width: 60 },
  { colKey: 'user', title: '用户', width: 100 },
  { colKey: 'title', title: '对话标题', ellipsis: true },
  { colKey: 'messageCount', title: '消息数', width: 80, align: 'center' },
  { colKey: 'lastMessageTime', title: '最后消息时间', width: 170, cell: 'lastMessageTime' },
  { colKey: 'status', title: '状态', width: 90, cell: 'status', align: 'center' }
]

// Charts
const lineChartRef = ref(null)
const doughnutChartRef = ref(null)
const barChartRef = ref(null)

let lineChart = null
let doughnutChart = null
let barChart = null

const CHART_COLORS = ['#FF6B5B', '#7C3AED', '#5B9A8B', '#F59E4B', '#0052D9', '#E37318']

function build7DayDateMap(dbData) {
  const map = {}
  for (let i = 6; i >= 0; i--) {
    const key = dayjs().subtract(i, 'day').format('YYYY-MM-DD')
    map[key] = 0
  }
  if (dbData) {
    dbData.forEach(item => {
      const key = typeof item.date === 'string' ? item.date.split(' ')[0] : item.date
      if (map.hasOwnProperty(key)) {
        map[key] = item.count || 0
      }
    })
  }
  return map
}

function initLineChart(dailyConversations, todayActiveUsers) {
  if (!lineChartRef.value) return
  if (lineChart) lineChart.dispose()
  lineChart = echarts.init(lineChartRef.value)

  const dateMap = build7DayDateMap(dailyConversations)
  const dates = Object.keys(dateMap).map(d => dayjs(d).format('MM/DD'))
  const convData = Object.values(dateMap)

  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['对话数'], bottom: 0 },
    grid: { top: 20, right: 20, bottom: 40, left: 50 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#DCDCDC' } }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#F3F3F3' } }
    },
    series: [
      {
        name: '对话数',
        type: 'line',
        smooth: true,
        data: convData,
        itemStyle: { color: '#FF6B5B' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255, 107, 91, 0.3)' },
            { offset: 1, color: 'rgba(255, 107, 91, 0.02)' }
          ])
        }
      }
    ]
  })
}

const MOOD_EMOJI = { '开心': '😊', '感动': '🥹', '担忧': '😟', '生气': '😤', '平常': '😌' }

function initDoughnutChart(moodDistribution) {
  if (!doughnutChartRef.value) return
  if (doughnutChart) doughnutChart.dispose()
  doughnutChart = echarts.init(doughnutChartRef.value)

  const data = (moodDistribution && moodDistribution.length > 0)
    ? moodDistribution.map((item, i) => ({
        value: item.count,
        name: (MOOD_EMOJI[item.name] || '') + ' ' + item.name,
        itemStyle: { color: CHART_COLORS[i % CHART_COLORS.length] }
      }))
    : [{ value: 0, name: '暂无数据', itemStyle: { color: '#E0E0E0' } }]

  doughnutChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', right: 10, top: 'center' },
    series: [{
      type: 'pie',
      radius: ['45%', '72%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data
    }]
  })
}

function initBarChart(dailyObservations) {
  if (!barChartRef.value) return
  if (barChart) barChart.dispose()
  barChart = echarts.init(barChartRef.value)

  const dateMap = build7DayDateMap(dailyObservations)
  const dates = Object.keys(dateMap).map(d => dayjs(d).format('MM/DD'))
  const obsValues = Object.values(dateMap)

  barChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['观察记录'], bottom: 0 },
    grid: { top: 20, right: 20, bottom: 40, left: 50 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#DCDCDC' } }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#F3F3F3' } }
    },
    series: [{
      name: '观察记录',
      type: 'bar',
      barWidth: 16,
      data: obsValues,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#4DB8FF' },
          { offset: 1, color: '#0052D9' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
}

function formatTime(date) {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

async function fetchDashboardData() {
  loading.value = true
  try {
    const [statsRes, convRes, usersRes] = await Promise.all([
      getDashboardStats(),
      getConversations({ page: 1, pageSize: 10 }),
      getWechatUsers({ page: 1, pageSize: 1000 })
    ])

    const data = statsRes?.data || statsRes
    stats.totalUsers = data.totalUsers || 0
    stats.todayChats = data.todayChats || 0
    stats.weeklyObservations = data.weeklyObservations || 0

    // Feedback stats (PRD P0-1)
    const fb = data.feedbackStats || {}
    stats.feedbackPositive = fb.positive || 0
    stats.feedbackNegative = fb.negative || 0
    stats.feedbackTotal = fb.total || 0

    // Build user name map
    let userList = []
    if (usersRes.data?.list) userList = usersRes.data.list
    else if (usersRes.data?.rows) userList = usersRes.data.rows
    else if (Array.isArray(usersRes.data)) userList = usersRes.data
    const userMap = {}
    userList.forEach(u => {
      userMap[u.id] = u.nickname || `用户${u.id}`
    })

    // Recent conversations
    let convList = []
    if (convRes.data?.list) convList = convRes.data.list
    else if (convRes.data?.rows) convList = convRes.data.rows
    else if (Array.isArray(convRes.data)) convList = convRes.data

    recentConversations.value = convList.slice(0, 10).map(c => ({
      id: c.id,
      user: userMap[c.userId] || `用户${c.userId}`,
      title: c.title || '未命名对话',
      messageCount: c.messageCount || 0,
      lastMessageTime: c.updatedAt || c.createdAt,
      status: c.isDeleted ? 'ended' : 'active'
    }))

    // Init charts with real data
    initLineChart(data.dailyConversations, data.todayActiveUsers)
    initDoughnutChart(data.moodDistribution)
    initBarChart(data.dailyObservations)
  } catch (e) {
    console.error('获取仪表盘数据失败:', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchAiChatSwitch()
  fetchDashboardData()

  window.addEventListener('resize', () => {
    lineChart?.resize()
    doughnutChart?.resize()
    barChart?.resize()
  })
})

onBeforeUnmount(() => {
  lineChart?.dispose()
  doughnutChart?.dispose()
  barChart?.dispose()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

/* ── Feature Toggles ── */
.feature-toggles {
  margin-bottom: 24px;
}

.toggle-card {
  border-radius: $radius-lg;
  border: 1px solid $color-border-light;

  :deep(.t-card__body) {
    padding: 16px 24px;
  }
}

.toggle-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.toggle-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.toggle-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.toggle-text {
  display: flex;
  flex-direction: column;
}

.toggle-label {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.toggle-desc {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-top: 2px;
}

/* ── Stats Row ── */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;

  @media (max-width: 1400px) { grid-template-columns: repeat(3, 1fr); }
  @media (max-width: 1024px) { grid-template-columns: repeat(2, 1fr); }
  @media (max-width: 768px) { grid-template-columns: 1fr; }
}

.stat-card {
  transition: all 0.25s ease;

  &:hover {
    transform: translateY(-2px);
  }
}

.stat-card-inner {
  border-radius: $radius-lg;
  border: 1px solid $color-border-light;
  transition: box-shadow 0.25s ease;

  &:hover {
    box-shadow: $shadow-md;
  }

  :deep(.t-card__body) {
    padding: 20px 24px;
  }
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: transform 0.2s ease;

  .stat-card:hover & {
    transform: scale(1.05);
  }
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1.2;
  letter-spacing: -0.3px;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-tertiary);
  margin-top: 2px;
  font-weight: 500;
}

.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.feedback-rate {
  font-size: 12px;
  color: var(--brand-primary);
  font-weight: 600;
}

/* ── Charts ── */
.charts-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 24px;

  @media (max-width: 1024px) { grid-template-columns: 1fr; }
}

.charts-row:last-of-type {
  grid-template-columns: 1fr;
}

.chart-card {
  :deep(.t-card) {
    border-radius: $radius-lg;
    border: 1px solid $color-border-light;
  }

  :deep(.t-card__title) {
    font-weight: 600;
    font-size: 15px;
  }
}

.chart-box {
  height: 320px;
}

/* ── Recent Conversations Table ── */
.mt-24 {
  :deep(.t-card) {
    border-radius: $radius-lg;
    border: 1px solid $color-border-light;
  }

  :deep(.t-card__title) {
    font-weight: 600;
    font-size: 15px;
  }
}

/* ── Mobile Responsive ── */
@media (max-width: 768px) {
  .feature-toggles {
    margin-bottom: 16px;
  }

  .toggle-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .toggle-left {
    gap: 10px;
  }

  .toggle-icon {
    width: 36px;
    height: 36px;
    border-radius: 10px;
  }

  .toggle-card :deep(.t-card__body) {
    padding: 14px 16px;
  }

  .stats-row {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .stat-card-inner :deep(.t-card__body) {
    padding: 14px 16px;
  }

  .stat-icon {
    width: 44px;
    height: 44px;
    border-radius: 12px;
  }

  .stat-value {
    font-size: 22px;
  }

  .stat-label {
    font-size: 12px;
  }

  .feedback-rate {
    font-size: 11px;
  }

  .charts-row {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .chart-box {
    height: 260px;
  }

  .mt-24 {
    :deep(.t-card__body) {
      padding: 12px;
    }
  }
}

@media (max-width: 480px) {
  .stats-row {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .stat-item {
    gap: 12px;
  }

  .stat-value {
    font-size: 20px;
  }

  .chart-box {
    height: 220px;
  }
}
</style>
