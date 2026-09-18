<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-header__title">仪表盘</h2>
      <p class="page-header__description">{{ activeTab === 'jiawu' ? '家晤平台数据概览' : '父母型格平台数据概览' }}</p>
    </div>

    <!-- Tab 切换 -->
    <div class="dashboard-tabs">
      <div
        class="tab-item"
        :class="{ active: activeTab === 'jiawu' }"
        @click="switchTab('jiawu')"
      >
        <t-icon name="home" size="16px" />
        <span>家晤</span>
      </div>
      <div
        class="tab-item"
        :class="{ active: activeTab === 'parent-type' }"
        @click="switchTab('parent-type')"
      >
        <t-icon name="compass" size="16px" />
        <span>父母型格</span>
      </div>
    </div>

    <!-- ==================== 家晤 Tab ==================== -->
    <template v-if="activeTab === 'jiawu'">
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
    </template>

    <!-- ==================== 父母型格 Tab ==================== -->
    <template v-if="activeTab === 'parent-type'">
      <!-- Stats Cards -->
      <div class="stats-row stats-row--4col">
        <div class="stat-card">
          <t-card :bordered="false" class="stat-card-inner">
            <div class="stat-item">
              <div class="stat-icon" style="background: linear-gradient(135deg, #EDE9FE, #DDD6FE);">
                <t-icon name="user-checked" size="26px" style="color: #7C3AED;" />
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ loadingParentType ? '-' : ptStats.assessedUsers.toLocaleString() }}</div>
                <div class="stat-label">已测评用户</div>
              </div>
            </div>
          </t-card>
        </div>
        <div class="stat-card">
          <t-card :bordered="false" class="stat-card-inner">
            <div class="stat-item">
              <div class="stat-icon" style="background: linear-gradient(135deg, #FFF0E8, #FFE4D6);">
                <t-icon name="play-circle" size="26px" style="color: #E37318;" />
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ loadingParentType ? '-' : ptStats.totalScenarioRecords.toLocaleString() }}</div>
                <div class="stat-label">场景训练次数</div>
              </div>
            </div>
          </t-card>
        </div>
        <div class="stat-card">
          <t-card :bordered="false" class="stat-card-inner">
            <div class="stat-item">
              <div class="stat-icon" style="background: linear-gradient(135deg, #FFF8E8, #FFEFC6);">
                <t-icon name="bookmark" size="26px" style="color: #D4A017;" />
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ loadingParentType ? '-' : ptStats.totalStrategyCollections.toLocaleString() }}</div>
                <div class="stat-label">策略收藏数</div>
              </div>
            </div>
          </t-card>
        </div>
        <div class="stat-card">
          <t-card :bordered="false" class="stat-card-inner">
            <div class="stat-item">
              <div class="stat-icon" style="background: linear-gradient(135deg, #FDE8F0, #FBD4E3);">
                <t-icon name="heart" size="26px" style="color: #E84A7A;" />
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ loadingParentType ? '-' : ptStats.totalMatchedPairs.toLocaleString() }}</div>
                <div class="stat-label">匹配伴侣对</div>
              </div>
            </div>
          </t-card>
        </div>
      </div>

      <!-- Charts -->
      <div class="charts-row">
        <div class="chart-card chart-card--doughnut">
          <t-card :bordered="false" title="育儿风格分布">
            <div ref="styleChartRef" class="chart-box"></div>
          </t-card>
        </div>
        <div class="chart-card chart-card--bar">
          <t-card :bordered="false" title="四型得分概览">
            <div ref="styleBarRef" class="chart-box"></div>
          </t-card>
        </div>
      </div>

      <!-- Recent Assessments -->
      <t-card :bordered="false" title="最近测评" class="mt-24">
        <t-table
          :data="recentAssessments"
          :columns="assessmentColumns"
          row-key="id"
          hover
          size="medium"
          :pagination="false"
          :loading="loadingParentType"
        >
          <template #avatar="{ row }">
            <t-avatar :image="row.avatar_url" size="small">
              {{ (row.nickname || '').charAt(0) }}
            </t-avatar>
          </template>
          <template #primaryStyle="{ row }">
            <t-tag :theme="styleTheme(row.primary_style)" variant="light" size="small">
              {{ row.primary_label || row.primary_style }}
            </t-tag>
          </template>
          <template #secondaryStyle="{ row }">
            <span v-if="row.secondary_label">{{ row.secondary_label }}</span>
            <span v-else style="color: var(--color-text-tertiary)">-</span>
          </template>
          <template #completedAt="{ row }">
            {{ formatTime(row.created_at) }}
          </template>
        </t-table>
      </t-card>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { getAiChatSwitch, updateAiChatSwitch } from '@/api/app'
import { getDashboardStats, getParentTypeDashboardStats } from '@/api/dashboard'
import { getConversations } from '@/api/chat'
import { getWechatUsers } from '@/api/user'
import { getAssessmentList } from '@/api/assessment'

// ── Tab ──
const activeTab = ref('jiawu')

function switchTab(tab) {
  if (activeTab.value === tab) return
  activeTab.value = tab
  nextTick(() => {
    if (tab === 'jiawu') initJiawuCharts()
    else initParentTypeCharts()
  })
}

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

// ── 父母型格 ──
const loadingParentType = ref(true)
const ptStats = reactive({
  assessedUsers: 0, totalScenarioRecords: 0,
  totalStrategyCollections: 0, totalMatchedPairs: 0,
  styleDistribution: []
})
const recentAssessments = ref([])
const assessmentColumns = [
  { colKey: 'avatar', title: '', width: 50, cell: 'avatar' },
  { colKey: 'nickname', title: '用户', width: 120 },
  { colKey: 'primaryStyle', title: '主导风格', width: 130, align: 'center', cell: 'primaryStyle' },
  { colKey: 'secondaryStyle', title: '次要风格', width: 120, align: 'center', cell: 'secondaryStyle' },
  { colKey: 'completedAt', title: '测评时间', width: 170, cell: 'completedAt' }
]

const STYLE_THEMES = {
  authoritative: 'success', authoritarian: 'warning',
  permissive: 'primary', uninvolved: 'default', mixed: 'primary'
}
function styleTheme(code) { return STYLE_THEMES[code] || 'default' }

// ── Charts ──
const lineChartRef = ref(null)
const moodChartRef = ref(null)
const barChartRef = ref(null)
const styleChartRef = ref(null)
const styleBarRef = ref(null)

let lineChart = null, moodChart = null, barChart = null
let styleChart = null, styleBarChart = null

const CHART_COLORS = ['#FF6B5B', '#7C3AED', '#5B9A8B', '#F59E4B', '#0052D9', '#E37318']
const STYLE_COLORS = {
  authoritative: '#2BA471', authoritarian: '#E37318',
  permissive: '#0052D9', uninvolved: '#999999', mixed: '#7C3AED'
}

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

// ── 父母型格 Charts ──
function initParentTypeCharts() {
  initStyleChart()
  initStyleBarChart()
}

function initStyleChart() {
  if (!styleChartRef.value) return
  if (styleChart) styleChart.dispose()
  styleChart = echarts.init(styleChartRef.value)
  styleChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', right: 10, top: 'center' },
    series: [{
      type: 'pie', radius: ['45%', '72%'], center: ['35%', '50%'],
      avoidLabelOverlap: false, label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data: [{ value: 0, name: '暂无数据', itemStyle: { color: '#E0E0E0' } }]
    }]
  })
}

function initStyleBarChart() {
  if (!styleBarRef.value) return
  if (styleBarChart) styleBarChart.dispose()
  styleBarChart = echarts.init(styleBarRef.value)
  styleBarChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { show: false },
    grid: { top: 20, right: 20, bottom: 40, left: 50 },
    xAxis: { type: 'category', data: ['权威型', '专制型', '宽容型', '忽视型', '灵活切换'], axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#F3F3F3' } } },
    series: [{
      type: 'bar', barWidth: 20, data: [0, 0, 0, 0, 0],
      itemStyle: { borderRadius: [4, 4, 0, 0] },
      label: { show: true, position: 'top', fontSize: 12, fontWeight: 600 }
    }]
  })
}

function updateStylePie(distribution) {
  if (!styleChart) return
  const codes = ['authoritative', 'authoritarian', 'permissive', 'uninvolved', 'mixed']
  const data = codes
    .map(code => {
      const item = distribution.find(d => d.style === code)
      return {
        value: item ? item.cnt : 0,
        name: item ? item.label : code,
        itemStyle: { color: STYLE_COLORS[code] || '#CCCCCC' }
      }
    })
    .filter(d => d.value > 0)
  styleChart.setOption({
    series: [{ data: data.length > 0 ? data : [{ value: 0, name: '暂无数据', itemStyle: { color: '#E0E0E0' } }] }]
  })
}

function updateStyleBar(distribution) {
  if (!styleBarChart) return
  const codes = ['authoritative', 'authoritarian', 'permissive', 'uninvolved', 'mixed']
  const data = codes.map(code => {
    const item = distribution.find(d => d.style === code)
    return (item ? item.cnt : 0) || 0
  })
  const colors = codes.map(code => STYLE_COLORS[code] || '#CCC')
  styleBarChart.setOption({
    series: [{ data, itemStyle: { color: params => colors[params.dataIndex] } }]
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

async function fetchParentTypeData() {
  loadingParentType.value = true
  try {
    const [statsRes, listRes] = await Promise.all([
      getParentTypeDashboardStats(),
      getAssessmentList({})
    ])
    const data = statsRes?.data || statsRes
    ptStats.assessedUsers = data.assessedUsers || 0
    ptStats.totalScenarioRecords = data.totalScenarioRecords || 0
    ptStats.totalStrategyCollections = data.totalStrategyCollections || 0
    ptStats.totalMatchedPairs = data.totalMatchedPairs || 0
    ptStats.styleDistribution = data.styleDistribution || []

    const list = listRes.data
    const rows = Array.isArray(list) ? list : (list?.list || list?.rows || [])
    recentAssessments.value = rows.slice(0, 10)

    updateStylePie(ptStats.styleDistribution)
    updateStyleBar(ptStats.styleDistribution)
  } catch (e) {
    console.error('获取父母型格仪表盘数据失败:', e)
  } finally {
    loadingParentType.value = false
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
  styleChart?.resize(); styleBarChart?.resize()
}

onMounted(() => {
  fetchAiChatSwitch()
  initJiawuCharts()
  fetchJiawuData()
  initParentTypeCharts()
  fetchParentTypeData()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  lineChart?.dispose(); moodChart?.dispose(); barChart?.dispose()
  styleChart?.dispose(); styleBarChart?.dispose()
  window.removeEventListener('resize', onResize)
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

/* ── Tabs ── */
.dashboard-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  border-radius: 10px;
  background: #fff;
  border: 1px solid $color-border-light;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  transition: all 0.2s ease;

  &:hover { border-color: $brand-primary; color: $brand-primary; }

  &.active {
    background: $brand-primary;
    border-color: $brand-primary;
    color: #fff;
  }
}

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
  .dashboard-tabs { gap: 6px; }
  .tab-item { padding: 8px 14px; font-size: 13px; }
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
