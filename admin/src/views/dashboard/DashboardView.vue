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
              <div class="stat-value">{{ stats.totalUsers.toLocaleString() }}</div>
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
              <div class="stat-value">{{ stats.todayChats.toLocaleString() }}</div>
              <div class="stat-label">今日活跃对话</div>
            </div>
          </div>
        </t-card>
      </div>

      <div class="stat-card">
        <t-card :bordered="false" class="stat-card-inner">
          <div class="stat-item">
            <div class="stat-icon" style="background: linear-gradient(135deg, #FFF5F3, #FFE8E4);">
              <t-icon name="chart-bar" size="26px" style="color: #E55A4A;" />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.weeklyChallenges.toLocaleString() }}</div>
              <div class="stat-label">本周挑战参与数</div>
            </div>
          </div>
        </t-card>
      </div>

      <div class="stat-card">
        <t-card :bordered="false" class="stat-card-inner">
          <div class="stat-item">
            <div class="stat-icon" style="background: linear-gradient(135deg, #FDECEE, #F9D7DA);">
              <t-icon name="task" size="26px" style="color: #D54941;" />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalTemplates.toLocaleString() }}</div>
              <div class="stat-label">总挑战模板数</div>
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
        <t-card :bordered="false" title="挑战模板使用分布">
          <div ref="doughnutChartRef" class="chart-box"></div>
        </t-card>
      </div>
    </div>

    <!-- Second Charts Row -->
    <div class="charts-row">
      <div class="chart-card chart-card--bar">
        <t-card :bordered="false" title="本周每日打卡统计">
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

// Stats data (mock)
const stats = reactive({
  totalUsers: 1248,
  todayChats: 89,
  weeklyChallenges: 342,
  totalTemplates: 8
})

// Recent conversations (mock)
const recentConversations = ref([
  { id: 1, user: '张妈妈', title: '孩子总是不听话怎么办', messageCount: 12, lastMessageTime: new Date(Date.now() - 12 * 60000), status: 'active' },
  { id: 2, user: '李爸爸', title: '如何鼓励孩子主动学习', messageCount: 8, lastMessageTime: new Date(Date.now() - 35 * 60000), status: 'active' },
  { id: 3, user: '王妈妈', title: '老二总是嫉妒老大', messageCount: 15, lastMessageTime: new Date(Date.now() - 60 * 60000), status: 'ended' },
  { id: 4, user: '赵爸爸', title: '孩子沉迷手机游戏', messageCount: 10, lastMessageTime: new Date(Date.now() - 82 * 60000), status: 'active' },
  { id: 5, user: '刘妈妈', title: '睡前哭闹怎么办', messageCount: 6, lastMessageTime: new Date(Date.now() - 120 * 60000), status: 'ended' },
  { id: 6, user: '陈爸爸', title: '孩子不愿意分享玩具', messageCount: 9, lastMessageTime: new Date(Date.now() - 150 * 60000), status: 'active' },
  { id: 7, user: '周妈妈', title: '如何建立规律的作息', messageCount: 7, lastMessageTime: new Date(Date.now() - 180 * 60000), status: 'ended' },
  { id: 8, user: '吴爸爸', title: '孩子在学校被欺负', messageCount: 14, lastMessageTime: new Date(Date.now() - 200 * 60000), status: 'ended' },
  { id: 9, user: '郑妈妈', title: '大宝和二宝总是吵架', messageCount: 11, lastMessageTime: new Date(Date.now() - 240 * 60000), status: 'active' },
  { id: 10, user: '孙爸爸', title: '教孩子学会感恩', messageCount: 5, lastMessageTime: new Date(Date.now() - 300 * 60000), status: 'ended' }
])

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

function initLineChart() {
  if (!lineChartRef.value) return
  lineChart = echarts.init(lineChartRef.value)

  const dates = []
  for (let i = 6; i >= 0; i--) {
    dates.push(dayjs().subtract(i, 'day').format('MM/DD'))
  }

  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: {
      data: ['对话数', '活跃用户'],
      bottom: 0
    },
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
        data: [45, 52, 38, 67, 59, 73, 89],
        itemStyle: { color: '#FF6B5B' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255, 107, 91, 0.3)' },
            { offset: 1, color: 'rgba(255, 107, 91, 0.02)' }
          ])
        }
      },
      {
        name: '活跃用户',
        type: 'line',
        smooth: true,
        data: [18, 22, 15, 28, 24, 31, 36],
        itemStyle: { color: '#0052D9' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(0, 82, 217, 0.2)' },
            { offset: 1, color: 'rgba(0, 82, 217, 0.02)' }
          ])
        }
      }
    ]
  })
}

function initDoughnutChart() {
  if (!doughnutChartRef.value) return
  doughnutChart = echarts.init(doughnutChartRef.value)

  doughnutChart.setOption({
    tooltip: { trigger: 'item' },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['45%', '72%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold' }
        },
        data: [
          { value: 128, name: '沟通类', itemStyle: { color: '#FF6B5B' } },
          { value: 96, name: '情绪类', itemStyle: { color: '#7C3AED' } },
          { value: 72, name: '习惯类', itemStyle: { color: '#5B9A8B' } },
          { value: 46, name: '联结类', itemStyle: { color: '#F59E4B' } }
        ]
      }
    ]
  })
}

function initBarChart() {
  if (!barChartRef.value) return
  barChart = echarts.init(barChartRef.value)

  const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

  barChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: {
      data: ['应打卡', '已打卡'],
      bottom: 0
    },
    grid: { top: 20, right: 20, bottom: 40, left: 50 },
    xAxis: {
      type: 'category',
      data: days,
      axisLine: { lineStyle: { color: '#DCDCDC' } }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#F3F3F3' } }
    },
    series: [
      {
        name: '应打卡',
        type: 'bar',
        barWidth: 16,
        barGap: '30%',
        data: [58, 65, 72, 63, 70, 55, 42],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#FF8E7A' },
            { offset: 1, color: '#FF6B5B' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '已打卡',
        type: 'bar',
        barWidth: 16,
        data: [48, 55, 63, 52, 58, 45, 38],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#4DB8FF' },
            { offset: 1, color: '#0052D9' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }
    ]
  })
}

function formatTime(date) {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

onMounted(() => {
  fetchAiChatSwitch()
  initLineChart()
  initDoughnutChart()
  initBarChart()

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

  @media (max-width: 1200px) { grid-template-columns: repeat(2, 1fr); }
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
</style>
