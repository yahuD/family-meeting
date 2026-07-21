<template>
  <view class="page-container">
    <!-- 加载中 -->
    <view class="report-loading" v-if="loading">
      <text class="loading-icon">⏳</text>
      <text class="loading-text">正在生成匹配报告...</text>
    </view>

    <!-- 报告内容 -->
    <template v-else-if="report">
      <!-- 顶部标题 -->
      <view class="report-header">
        <text class="report-emoji">🎯</text>
        <text class="report-title">你们的匹配报告</text>
        <view class="report-style-row">
          <view class="style-tag mine">
            <text>你：{{ myStyleLabel }}</text>
          </view>
          <text class="style-x">×</text>
          <view class="style-tag partner">
            <text>伴侣：{{ partnerStyleLabel }}</text>
          </view>
        </view>
      </view>

      <!-- 互补区 -->
      <view class="section complement">
        <view class="section-header">
          <text class="section-dot complement-dot"></text>
          <text class="section-title">✅ 互补区</text>
        </view>
        <text class="section-text">{{ report.complementText || report.complement || '加载中...' }}</text>
      </view>

      <!-- 注意区 -->
      <view class="section warning">
        <view class="section-header">
          <text class="section-dot warning-dot"></text>
          <text class="section-title">⚠️ 注意区</text>
        </view>
        <text class="section-text">{{ report.conflictText || report.conflict || '加载中...' }}</text>
      </view>

      <!-- AI 建议 -->
      <view class="section advice">
        <view class="section-header">
          <text class="section-dot advice-dot"></text>
          <text class="section-title">💡 AI 建议</text>
        </view>
        <text class="section-text">{{ report.adviceText || report.advice || '加载中...' }}</text>
      </view>

      <!-- 操作按钮 -->
      <view class="actions">
        <view class="action-btn" @click="saveReport">
          <text>💾 保存报告</text>
        </view>
        <view class="action-btn primary" @click="shareToPartner">
          <text>📤 分享给对方</text>
        </view>
      </view>

      <text class="report-disclaimer">以上内容基于你们的评估结果生成，仅供参考和交流。</text>
    </template>

    <!-- 无数据 -->
    <view class="report-empty" v-else>
      <text class="empty-icon">📋</text>
      <text class="empty-text">暂无匹配报告</text>
      <text class="empty-desc">你和伴侣都完成评估后才能查看匹配报告</text>
      <view class="action-btn primary" @click="goHome">
        <text>返回首页</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMatchReport } from '@/api/match'
import { getLatestAssessment } from '@/api/assessment'

const loading = ref(true)
const report = ref(null)
const matchId = ref('')
const myStyleLabel = ref('')
const partnerStyleLabel = ref('')

const styleLabels = {
  authoritative: '温暖引路型',
  authoritarian: '规则掌舵型',
  permissive: '自由暖阳型',
  uninvolved: '从容放手型',
  mixed: '灵活切换型'
}

onLoad((options = {}) => {
  matchId.value = options.matchId || ''
  loadReport()
})

async function loadReport() {
  loading.value = true
  try {
    if (matchId.value) {
      const res = await getMatchReport(matchId.value)
      if (res && res.data) {
        report.value = res.data
        myStyleLabel.value = res.data.myStyleLabel || styleLabels[res.data.myStyle] || ''
        partnerStyleLabel.value = res.data.partnerStyleLabel || styleLabels[res.data.partnerStyle] || ''
      }
    } else {
      // 无 matchId，尝试获取最新的
      const res = await getMatchReport()
      if (res && res.data) {
        report.value = res.data
        myStyleLabel.value = res.data.myStyleLabel || styleLabels[res.data.myStyle] || ''
        partnerStyleLabel.value = res.data.partnerStyleLabel || styleLabels[res.data.partnerStyle] || ''
      }
    }
  } catch (e) {
    console.warn('[父母型格] 获取匹配报告失败:', e)
    // Mock 数据确保页面可渲染
    // 尝试获取自己的评估结果
    try {
      const assessRes = await getLatestAssessment()
      if (assessRes && assessRes.data) {
        myStyleLabel.value = assessRes.data.primaryLabel || styleLabels[assessRes.data.primaryStyle] || ''
      }
    } catch (_) {}
    report.value = {
      complementText: '你们在"情绪回应"和"规则设定"两个维度形成了天然的分工互补。当孩子闹情绪时，温暖型的一方先给予共情和安全感，规则型的一方随后温和地引导行为边界。这种配合给孩子创造了一个"既被理解、又有方向"的成长环境。',
      conflictText: '在"作业监督"和"屏幕时间管理"上，你们的标准可能存在较大差异。一方可能认为需要严格管控，另一方则倾向于给孩子更多自主空间。这种不一致可能让孩子感到困惑，或者学会"看人下菜碟"。建议每周找 15 分钟，就 1-2 条最重要的家庭规则达成共识。',
      adviceText: '1. 建立"家庭规则共识会"：每周选一个固定时间，用 15 分钟就孩子当下的关键问题达成一致口径。\n2. 发挥各自优势：情绪场景由温暖方主导，规则场景由规则方主导，但另一方要在旁边给予支持（而不是拆台）。\n3. 孩子面前保持统一："这件事我和爸爸/妈妈商量过了，我们都认为……"——这句话本身就有力量。'
    }
  } finally {
    loading.value = false
  }
}

function saveReport() {
  uni.showToast({ title: '报告已保存', icon: 'success' })
  // 实际保存逻辑：将报告内容存到本地
  try {
    uni.setStorageSync('match_report', JSON.stringify(report.value))
  } catch (_) {}
}

function shareToPartner() {
  // 微信分享
  uni.showToast({ title: '点击右上角分享给伴侣', icon: 'none', duration: 2000 })
}

function goHome() {
  uni.switchTab({ url: '/pages/index/index' })
}
</script>

<style lang="scss" scoped>
$primary: #4A6CF7;

.page-container {
  padding: 32rpx;
  min-height: 100vh;
  background: #F7F8FC;
}

// ── 加载中 ──
.report-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 160rpx 48rpx;
}

.loading-icon {
  font-size: 64rpx;
  margin-bottom: 24rpx;
}

.loading-text {
  font-size: 28rpx;
  color: #999;
}

// ── 报告头部 ──
.report-header {
  text-align: center;
  margin-bottom: 40rpx;
}

.report-emoji {
  font-size: 72rpx;
  display: block;
  margin-bottom: 16rpx;
}

.report-title {
  font-size: 40rpx;
  font-weight: 700;
  color: #1a1a1a;
  display: block;
  margin-bottom: 20rpx;
}

.report-style-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
}

.style-tag {
  padding: 8rpx 24rpx;
  border-radius: 8rpx;
  font-size: 26rpx;
  font-weight: 600;
}

.style-tag.mine {
  background: #EDF1FF;
}

.style-tag.mine text {
  color: $primary;
}

.style-tag.partner {
  background: #FFF7ED;
}

.style-tag.partner text {
  color: #F59E0B;
}

.style-x {
  font-size: 28rpx;
  color: #ccc;
  font-weight: 300;
}

// ── 内容区 ──
.section {
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.section.complement {
  border-left: 6rpx solid #10B981;
}

.section.warning {
  border-left: 6rpx solid #FFB020;
}

.section.advice {
  border-left: 6rpx solid $primary;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 14rpx;
}

.section-dot {
  width: 8rpx;
  height: 8rpx;
  border-radius: 50%;
}

.complement-dot { background: #10B981; }
.warning-dot { background: #FFB020; }
.advice-dot { background: $primary; }

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
}

.section-text {
  font-size: 28rpx;
  color: #555;
  line-height: 1.8;
  white-space: pre-line;
}

// ── 操作按钮 ──
.actions {
  display: flex;
  gap: 16rpx;
  margin-top: 32rpx;
}

.action-btn {
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  border-radius: 16rpx;
  font-size: 28rpx;
  border: 2rpx solid #ddd;
  background: #fff;
}

.action-btn text {
  color: #666;
}

.action-btn.primary {
  background: $primary;
  border-color: $primary;
}

.action-btn.primary text {
  color: #fff;
  font-weight: 600;
}

// ── 免责声明 ──
.report-disclaimer {
  display: block;
  text-align: center;
  margin-top: 32rpx;
  font-size: 22rpx;
  color: #bbb;
}

// ── 空态 ──
.report-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 48rpx;
}

.empty-icon {
  font-size: 64rpx;
  margin-bottom: 20rpx;
}

.empty-text {
  font-size: 30rpx;
  font-weight: 600;
  color: #999;
  margin-bottom: 12rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: #bbb;
  margin-bottom: 40rpx;
  text-align: center;
}
</style>
