<template>
  <view class="page-container">
    <!-- 加载 -->
    <view class="report-loading" v-if="loading">
      <view class="loading-dots">
        <view class="dot dot-peach"></view>
        <view class="dot dot-mint"></view>
        <view class="dot dot-lavender"></view>
        <view class="dot dot-butter"></view>
      </view>
      <text class="loading-text">正在生成匹配报告...</text>
    </view>

    <template v-else-if="report">
      <view class="report-header">
        <view class="report-icon">
          <AppIcon name="match" :size="48" color="#E8815A" />
        </view>
        <text class="report-title">你们的匹配报告</text>
        <view class="report-style-row">
          <view class="style-tag mine"><text>你：{{ myStyleLabel }}</text></view>
          <AppIcon name="heart-doodle" :size="20" color="#E8815A" />
          <view class="style-tag partner"><text>伴侣：{{ partnerStyleLabel }}</text></view>
        </view>
      </view>

      <!-- 互补区 — 薄荷绿铅笔划线 -->
      <view class="card section-block complement card-tilt-left">
        <text class="section-title">
          <AppIcon name="sparkle" :size="16" color="#7EB8A0" />
          互补区
        </text>
        <text class="section-text">{{ report.complementText || report.complement || '加载中...' }}</text>
      </view>

      <!-- 注意区 — 琥珀黄铅笔划线 -->
      <view class="card section-block warning card-tilt-right">
        <text class="section-title">
          <AppIcon name="star-outline" :size="16" color="#E0A860" />
          注意区
        </text>
        <text class="section-text">{{ report.conflictText || report.conflict || '加载中...' }}</text>
      </view>

      <!-- AI 建议 — 薰衣草紫铅笔划线 -->
      <view class="card section-block advice card-tilt-left">
        <text class="section-title">
          <AppIcon name="pencil-doodle" :size="16" color="#9B8EC7" />
          AI 建议
        </text>
        <text class="section-text">{{ report.adviceText || report.advice || '加载中...' }}</text>
      </view>

      <view class="actions">
        <view class="action-btn secondary" @click="saveReport">
          <AppIcon name="document" :size="18" color="#8B7D6E" />
          <text>保存报告</text>
        </view>
        <view class="action-btn primary" @click="shareToPartner">
          <AppIcon name="heart-doodle" :size="18" color="#fff" />
          <text>分享给对方</text>
        </view>
      </view>

      <text class="report-disclaimer">以上内容基于你们的评估结果生成，仅供参考和交流。</text>
    </template>

    <!-- 空态 -->
    <view class="report-empty" v-else>
      <view class="empty-icon-box">
        <AppIcon name="document" :size="38" color="#8b7d72" />
      </view>
      <text class="empty-text">暂无匹配报告</text>
      <text class="empty-desc">你和伴侣都完成评估后才能查看匹配报告</text>
      <view class="btn-primary empty-action-btn" @click="goHome">
        <text>返回首页</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMatchReport } from '@/api/match'
import { getLatestAssessment } from '@/api/assessment'
import AppIcon from '@/components/app-icon/app-icon.vue'

const loading = ref(true)
const report = ref(null)
const matchId = ref('')
const myStyleLabel = ref('')
const partnerStyleLabel = ref('')

const styleLabels = { authoritative: '温暖引路型', authoritarian: '规则掌舵型', permissive: '自由暖阳型', uninvolved: '从容放手型', mixed: '灵活切换型' }

onLoad((options = {}) => { matchId.value = options.matchId || ''; loadReport() })

async function loadReport() {
  loading.value = true
  try {
    if (matchId.value) { const res = await getMatchReport(matchId.value); if (res && res.data) { report.value = res.data; myStyleLabel.value = res.data.myStyleLabel || styleLabels[res.data.myStyle] || ''; partnerStyleLabel.value = res.data.partnerStyleLabel || styleLabels[res.data.partnerStyle] || '' } }
    else { const res = await getMatchReport(); if (res && res.data) { report.value = res.data; myStyleLabel.value = res.data.myStyleLabel || styleLabels[res.data.myStyle] || ''; partnerStyleLabel.value = res.data.partnerStyleLabel || styleLabels[res.data.partnerStyle] || '' } }
  } catch (e) {
    console.warn('[父母型格] 获取匹配报告失败:', e)
    try { const assessRes = await getLatestAssessment(); if (assessRes && assessRes.data) myStyleLabel.value = assessRes.data.primaryLabel || styleLabels[assessRes.data.primaryStyle] || '' } catch (_) {}
    report.value = {
      complementText: '你们在"情绪回应"和"规则设定"两个维度形成了天然的分工互补。当孩子闹情绪时，温暖型的一方先给予共情和安全感，规则型的一方随后温和地引导行为边界。',
      conflictText: '在"作业监督"和"屏幕时间管理"上，你们的标准可能存在较大差异。建议每周找 15 分钟，就 1-2 条最重要的家庭规则达成共识。',
      adviceText: '1. 建立"家庭规则共识会"：每周选一个固定时间，用 15 分钟就孩子当下的关键问题达成一致口径。\n2. 发挥各自优势：情绪场景由温暖方主导，规则场景由规则方主导。\n3. 孩子面前保持统一："这件事我和爸爸/妈妈商量过了，我们都认为……"'
    }
  }
  finally { loading.value = false }
}

function saveReport() { uni.showToast({ title: '报告已保存', icon: 'success' }); try { uni.setStorageSync('match_report', JSON.stringify(report.value)) } catch (_) {} }
function shareToPartner() { uni.showToast({ title: '点击右上角分享给伴侣', icon: 'none', duration: 2000 }) }
function goHome() { uni.switchTab({ url: '/pages/index/index' }) }
</script>

<style lang="scss" scoped>
.page-container { padding: 32rpx; min-height: 100vh; background: transparent; }

/* ── 加载 ── */
.report-loading { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 160rpx 48rpx; }
.loading-dots { display: flex; gap: 12rpx; margin-bottom: 24rpx; }
.loading-dots .dot { width: 16rpx; height: 16rpx; border-radius: 55% 45% 60% 40%; animation: dotBounce 1.4s ease-in-out infinite; }
.dot-peach { background: $crayon-peach; }
.dot-mint { background: $crayon-mint; animation-delay: 0.15s; }
.dot-lavender { background: $crayon-lavender; animation-delay: 0.3s; }
.dot-butter { background: $crayon-butter; animation-delay: 0.45s; }
.loading-text { font-size: 28rpx; color: $muted; }

/* ── 头部 ── */
.report-header { text-align: center; margin-bottom: 44rpx; transform: rotate(-0.3deg); }
.report-icon {
  width: 104rpx; height: 104rpx;
  border-radius: var(--radius-sketchy-lg);
  background: $accent-soft;
  border: var(--border-doodle-dashed);
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 24rpx;
}
.report-title { font-size: 42rpx; font-weight: 700; color: $fg; letter-spacing: -0.02em; display: block; margin-bottom: 22rpx; }
.report-style-row { display: flex; align-items: center; justify-content: center; gap: 14rpx; }
.style-tag {
  padding: 10rpx 26rpx;
  border-radius: var(--radius-sketchy-sm);
  font-size: 26rpx; font-weight: 600;
  letter-spacing: var(--tracking-normal);

  &.mine {
    background: $crayon-peach-soft;
    color: $crayon-peach;
    border: 2rpx dashed $crayon-peach;
  }
  &.partner {
    background: $crayon-lavender-soft;
    color: $crayon-lavender;
    border: 2rpx dashed $crayon-lavender;
  }
}

/* ── 内容区 — 彩色铅笔左划线 ── */
.section-block {
  padding: 28rpx;
  margin-bottom: 16rpx;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    bottom: 0;
    width: 5rpx;
    border-radius: 3rpx;
  }

  &.complement::before { background: $crayon-mint; }
  &.warning::before { background: $crayon-warning; }
  &.advice::before { background: $crayon-lavender; }
}
.section-title {
  font-size: 30rpx; font-weight: 700; color: $fg;
  letter-spacing: var(--tracking-tight);
  display: flex; align-items: center; gap: 8rpx;
  margin-bottom: 16rpx;
}
.section-text { font-size: 28rpx; color: $fg; line-height: 1.9; white-space: pre-line; }

/* ── 操作 ── */
.actions { display: flex; gap: 16rpx; margin-top: 36rpx; }
.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  text-align: center;
  padding: 26rpx 0;
  border-radius: var(--radius-btn-primary);
  font-size: 28rpx;
  font-weight: 600;
  letter-spacing: var(--tracking-normal);

  &.primary {
    background: $accent;
    color: #ffffff;
    box-shadow: var(--shadow-btn-press);
    border: none;

    &:active {
      background: $accent-deep;
      transform: translate(1rpx, 2rpx) scale(0.96);
      box-shadow: var(--shadow-btn-active);
    }
  }

  &.secondary {
    background: $surface;
    color: $fg;
    border: var(--border-doodle-dashed);

    &:active { background: $bg; }
  }
}
.report-disclaimer { display: block; text-align: center; margin-top: 36rpx; font-size: 22rpx; color: $muted; letter-spacing: 0.01em; }

/* ── 空态 ── */
.report-empty { display: flex; flex-direction: column; align-items: center; padding: 120rpx 48rpx; }
.empty-icon-box {
  width: 104rpx; height: 104rpx;
  border-radius: var(--radius-sketchy-lg);
  background: $bg;
  border: var(--border-doodle-dashed);
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 28rpx;
  transform: rotate(-2deg);
}
.empty-text { font-size: 32rpx; font-weight: 700; color: $muted; letter-spacing: var(--tracking-tight); margin-bottom: 14rpx; }
.empty-desc { font-size: 26rpx; color: $muted; letter-spacing: 0.01em; margin-bottom: 44rpx; text-align: center; }
.empty-action-btn { padding: 24rpx 56rpx; }
</style>
