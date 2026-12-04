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
                <div class="stat-value">{{ loadingJiawu ? '-' : jiawuStats.totalUsers.toLocaleString() }}</div>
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
                <div class="stat-value">{{ loadingJiawu ? '-' : jiawuStats.todayChats.toLocaleString() }}</div>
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
                <div class="stat-value">{{ loadingJiawu ? '-' : jiawuStats.weeklyObservations.toLocaleString() }}</div>
                <div class="stat-label">本周观察记录</div>
              </div>
            </div>
          </t-card>
        </div>
        <div class="stat-card stat-card--feedback">
          <t-card :bordered="false" class="stat-card-inner">
            <div class="stat-item">
              <div class="stat-icon" style="background: linear-gradient(135deg, #EDF4FC, #D6EBFF);">
                <t-icon name="thumb-up" size="26px" style="color: #4A90D9;" />
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ loadingJiawu ? '-' : jiawuStats.feedbackTotal.toLocaleString() }}</div>
                <div class="stat-label flex-between">
                  <span>AI 反馈总数</span>
                  <span class="feedback-rate" v-if="jiawuStats.feedbackTotal > 0">
                    👍 {{ jiawuStats.feedbackPositive }} / 👎 {{ jiawuStats.feedbackNegative }}
                  </span>
                </div>
              </div>
            </div>
          </t-card>
        </div>
      </div>

      <!-- Charts -->
      <div class="charts-row">
        <div class="chart-card chart-card--line">
          <t-card :bordered="false" title="近7天对话趋势">
            <div ref="lineChartRef" class="chart-box"></div>
          </t-card>
        </div>
        <div class="chart-card chart-card--doughnut">
          <t-card :bordered="false" title="观察记录心情分布">
            <div ref="moodChartRef" class="chart-box"></div>
          </t-card>
        </div>
      </div>
      <div class="charts-row">
        <div class="chart-card chart-card--bar">
          <t-card :bordered="false" title="近7天每日观察记录">
            <div ref="barChartRef" class="chart-box"></div>
          </t-card>
        </div>
      </div>

      <!-- Recent Conversations -->
      <t-card :bordered="false" title="最近对话" class="mt-24">
        <t-table
          :data="recentConversations"
          :columns="conversationColumns"
          row-key="id"
          hover
          size="medium"
          :pagination="false"
          :loading="loadingJiawu"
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

// ── 家晤 ──
const loadingJiawu = ref(true)
const jiawuStats = reactive({
  totalUsers: 0, todayChats: 0, weeklyObservations: 0,
  feedbackPositive: 0, feedbackNegative: 0, feedbackTotal: 0
})
const recentConversations = ref([])
const conversationColumns = [
  { colKey: 'id', title: 'ID', width: 60 },
  { colKey: 'user', title: '用户', width: 100 },
  { colKey: 'title', title: '对话标题', ellipsis: true },
  { colKey: 'messageCount', title: '消息数', width: 80, align: 'center' },
  { colKey: 'lastMessageTime', title: '最后消息时间', width: 170, cell: 'lastMessageTime' },
  { colKey: 'status', title: '状态', width: 90, cell: 'status', align: 'center' }
]

const aiChatEnabled = ref(false)
const switchLoading = ref(false)
const aiConfigId = ref(0)

// ── Charts ──
const lineChartRef = ref(null)
const moodChartRef = ref(null)
const barChartRef = ref(null)

let lineChart = null, moodChart = null, barChart = null

const CHART_COLORS = ['#FF6B5B', '#7C3AED', '#5B9A8B', '#F59E4B', '#0052D9', '#E37318']

function build7DayDateMap(dbData) {
  const map = {}
  for (let i = 6; i >= 0; i--) {
    map[dayjs().subtract(i, 'day').format('YYYY-MM-DD')] = 0
  }
  if (dbData) {
    dbData.forEach(item => {
      const key = typeof item.date === 'string' ? item.date.split(' ')[0] : item.date
      if (map.hasOwnProperty(key)) map[key] = item.count || 0
    })
  }
  return map
}

// ── 家晤 Charts ──
function initJiawuCharts() {
  initLineChart()
  initMoodChart()
  initBarChart()
}

function initLineChart() {
  if (!lineChartRef.value) return
  if (lineChart) lineChart.dispose()
  lineChart = echarts.init(lineChartRef.value)
  // placeholder — will be populated by fetchJiawuData
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['对话数'], bottom: 0 },
    grid: { top: 20, right: 20, bottom: 40, left: 50 },
    xAxis: { type: 'category', data: [], axisLine: { lineStyle: { color: '#DCDCDC' } } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#F3F3F3' } } },
    series: [{ name: '对话数', type: 'line', smooth: true, data: [], itemStyle: { color: '#FF6B5B' } }]
  })
}

// 心情词表两套并存：mood-picker 存英文 value（现行），历史数据为中文 value——均需映射为中文标签
const MOOD_META = {
  happy: { label: '开心', emoji: '😊' },
  surprise: { label: '惊喜', emoji: '🤩' },
  calm: { label: '平静', emoji: '😌' },
  sad: { label: '委屈', emoji: '😢' },
  angry: { label: '生气', emoji: '😠' },
  proud: { label: '骄傲', emoji: '💪' },
  '开心': { label: '开心', emoji: '😊' },
  '感动': { label: '感动', emoji: '🥹' },
  '担忧': { label: '担忧', emoji: '😟' },
  '生气': { label: '生气', emoji: '😤' },
  '平常': { label: '平常', emoji: '😌' },
}

function initMoodChart() {
  if (!moodChartRef.value) return
  if (moodChart) moodChart.dispose()
  moodChart = echarts.init(moodChartRef.value)
  moodChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', right: 10, top: 'center' },
    series: [{
      type: 'pie', radius: ['45%', '72%'], center: ['35%', '50%'],
      avoidLabelOverlap: false, label: { show: false },
      data: [{ value: 0, name: '暂无数据', itemStyle: { color: '#E0E0E0' } }]
    }]
  })
}

function initBarChart() {
  if (!barChartRef.value) return
  if (barChart) barChart.dispose()
  barChart = echarts.init(barChartRef.value)
  barChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['观察记录'], bottom: 0 },
    grid: { top: 20, right: 20, bottom: 40, left: 50 },
    xAxis: { type: 'category', data: [], axisLine: { lineStyle: { color: '#DCDCDC' } } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#F3F3F3' } } },
    series: [{ name: '观察记录', type: 'bar', barWidth: 16, data: [] }]
  })
}

function updateLineChart(dailyConversations) {
  if (!lineChart) return
  const dateMap = build7DayDateMap(dailyConversations)
  const dates = Object.keys(dateMap).map(d => dayjs(d).format('MM/DD'))
  const convData = Object.values(dateMap)
  lineChart.setOption({
    xAxis: { data: dates },
    series: [{
      data: convData,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(255, 107, 91, 0.3)' },
          { offset: 1, color: 'rgba(255, 107, 91, 0.02)' }
        ])
      }
    }]
  })
}

function updateMoodChart(moodDistribution) {
  if (!moodChart) return
  // 按中文标签聚合——英文/中文两套词表的同类心情合并为一个扇区
  const merged = new Map()
  for (const item of moodDistribution || []) {
    const meta = MOOD_META[item.name]
    const label = meta ? meta.label : (item.name || '未知')
    const cur = merged.get(label) || { count: 0, emoji: meta ? meta.emoji : '' }
    cur.count += Number(item.count) || 0
    merged.set(label, cur)
  }
  const data = merged.size > 0
    ? [...merged.entries()].map(([label, v], i) => ({
        value: v.count, name: v.emoji + ' ' + label,
        itemStyle: { color: CHART_COLORS[i % CHART_COLORS.length] }
      }))
    : [{ value: 0, name: '暂无数据', itemStyle: { color: '#E0E0E0' } }]
  moodChart.setOption({ series: [{ data }] })
}

function updateBarChart(dailyObservations) {
  if (!barChart) return
  const dateMap = build7DayDateMap(dailyObservations)
  const dates = Object.keys(dateMap).map(d => dayjs(d).format('MM/DD'))
  const obsValues = Object.values(dateMap)
  barChart.setOption({
    xAxis: { data: dates },
    series: [{
      data: obsValues,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#4DB8FF' }, { offset: 1, color: '#0052D9' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
}

// ── Data Fetching ──
function formatTime(date) {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

async function fetchJiawuData() {
  loadingJiawu.value = true
  try {
    const [statsRes, convRes, usersRes] = await Promise.all([
      getDashboardStats(),
      getConversations({ page: 1, pageSize: 10 }),
      getWechatUsers({ page: 1, pageSize: 1000 })
    ])
    const data = statsRes?.data || statsRes
    jiawuStats.totalUsers = data.totalUsers || 0
    jiawuStats.todayChats = data.todayChats || 0
    jiawuStats.weeklyObservations = data.weeklyObservations || 0
    const fb = data.feedbackStats || {}
    jiawuStats.feedbackPositive = fb.positive || 0
    jiawuStats.feedbackNegative = fb.negative || 0
    jiawuStats.feedbackTotal = fb.total || 0

    let userList = []
    if (usersRes.data?.list) userList = usersRes.data.list
    else if (usersRes.data?.rows) userList = usersRes.data.rows
    else if (Array.isArray(usersRes.data)) userList = usersRes.data
    const userMap = {}
    userList.forEach(u => { userMap[u.id] = u.nickname || `用户${u.id}` })

    let convList = []
    if (convRes.data?.list) convList = convRes.data.list
    else if (convRes.data?.rows) convList = convRes.data.rows
    else if (Array.isArray(convRes.data)) convList = convRes.data
    recentConversations.value = convList.slice(0, 10).map(c => ({
      id: c.id, user: userMap[c.userId] || `用户${c.userId}`,
      title: c.title || '未命名对话', messageCount: c.messageCount || 0,
      lastMessageTime: c.updatedAt || c.createdAt,
      status: c.isDeleted ? 'ended' : 'active'
    }))

    updateLineChart(data.dailyConversations)
    updateMoodChart(data.moodDistribution)
    updateBarChart(data.dailyObservations)
  } catch (e) {
    console.error('获取家晤仪表盘数据失败:', e)
  } finally {
    loadingJiawu.value = false
  }
}

async function fetchAiChatSwitch() {
  try {
    const res = await getAiChatSwitch()
    const d = res?.data || res
    aiChatEnabled.value = d.configValue !== 'false'
    aiConfigId.value = d.configId ?? 0
  } catch (e) { console.warn('获取 AI 开关状态失败', e) }
}

async function onAiChatToggle(val) {
  switchLoading.value = true
  try {
    await updateAiChatSwitch({ configId: aiConfigId.value, configValue: val ? 'true' : 'false' })
    aiChatEnabled.value = val
    MessagePlugin.success(val ? 'AI 对话已开启' : 'AI 对话已关闭（审核模式）')
  } catch (e) {
    aiChatEnabled.value = !val
    MessagePlugin.error('开关切换失败，请重试')
  } finally { switchLoading.value = false }
}

// ── Responsive ──
function onResize() {
  lineChart?.resize(); moodChart?.resize(); barChart?.resize()
}

onMounted(() => {
  fetchAiChatSwitch()
  initJiawuCharts()
  fetchJiawuData()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  lineChart?.dispose(); moodChart?.dispose(); barChart?.dispose()
  window.removeEventListener('resize', onResize)
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

/* ── Feature Toggles ── */
.feature-toggles { margin-bottom: 24px; }
.toggle-card {
  border-radius: $radius-lg; border: 1px solid $color-border-light;
  :deep(.t-card__body) { padding: 16px 24px; }
}
.toggle-item { display: flex; align-items: center; justify-content: space-between; }
.toggle-left { display: flex; align-items: center; gap: 14px; }
.toggle-icon {
  width: 44px; height: 44px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.toggle-text { display: flex; flex-direction: column; }
.toggle-label { font-size: 15px; font-weight: 600; color: var(--color-text-primary); }
.toggle-desc { font-size: 12px; color: var(--color-text-tertiary); margin-top: 2px; }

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
  &:hover { transform: translateY(-2px); }
}
.stat-card-inner {
  border-radius: $radius-lg; border: 1px solid $color-border-light;
  transition: box-shadow 0.25s ease;
  &:hover { box-shadow: $shadow-md; }
  :deep(.t-card__body) { padding: 20px 24px; }
}
.stat-item { display: flex; align-items: center; gap: 16px; }
.stat-icon {
  width: 56px; height: 56px; border-radius: 14px;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
  transition: transform 0.2s ease;
  .stat-card:hover & { transform: scale(1.05); }
}
.stat-info { flex: 1; }
.stat-value {
  font-size: 28px; font-weight: 700; color: var(--color-text-primary);
  line-height: 1.2; letter-spacing: -0.3px;
}
.stat-label {
  font-size: 13px; color: var(--color-text-tertiary); margin-top: 2px; font-weight: 500;
}
.flex-between { display: flex; align-items: center; justify-content: space-between; width: 100%; }
.feedback-rate { font-size: 12px; color: $brand-primary; font-weight: 600; }

/* ── Charts ── */
.charts-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 24px;
  @media (max-width: 1024px) { grid-template-columns: 1fr; }
}
.chart-card {
  :deep(.t-card) { border-radius: $radius-lg; border: 1px solid $color-border-light; }
  :deep(.t-card__title) { font-weight: 600; font-size: 15px; }
}
.chart-box { height: 320px; }

.mt-24 {
  :deep(.t-card) { border-radius: $radius-lg; border: 1px solid $color-border-light; }
  :deep(.t-card__title) { font-weight: 600; font-size: 15px; }
}

/* ── Mobile ── */
@media (max-width: 768px) {
  .toggle-item { flex-direction: column; align-items: flex-start; gap: 12px; }
  .toggle-icon { width: 36px; height: 36px; border-radius: 10px; }
  .toggle-card :deep(.t-card__body) { padding: 14px 16px; }
  .stats-row { gap: 12px; }
  .stat-card-inner :deep(.t-card__body) { padding: 14px 16px; }
  .stat-icon { width: 44px; height: 44px; border-radius: 12px; }
  .stat-value { font-size: 22px; }
  .stat-label { font-size: 12px; }
  .charts-row { grid-template-columns: 1fr; gap: 12px; }
  .chart-box { height: 260px; }
}
@media (max-width: 480px) {
  .stats-row { grid-template-columns: 1fr; gap: 10px; }
  .stat-value { font-size: 20px; }
  .chart-box { height: 220px; }
}
</style>
