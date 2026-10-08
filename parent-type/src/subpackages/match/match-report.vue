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

    <!-- 加载失败 -->
    <view class="report-empty" v-else-if="loadFailed">
      <view class="empty-icon-box">
        <AppIcon name="close-circle" :size="38" color="#8b7d72" />
      </view>
      <text class="empty-text">报告加载失败</text>
      <text class="empty-desc">网络似乎不太顺畅，稍后再试一次</text>
      <view class="btn-primary empty-action-btn" @click="loadReport">
        <text>重新加载</text>
      </view>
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

      <!-- 兼容性分析 — 薄荷绿铅笔划线 -->
      <view class="card section-block complement card-tilt-left" v-if="report.compatibility">
        <text class="section-title">
          <AppIcon name="sparkle" :size="16" color="#7EB8A0" />
          你们挺搭的
        </text>
        <text class="section-text">{{ report.compatibility }}</text>
      </view>

      <!-- 组合优势 — 琥珀黄铅笔划线 -->
      <view class="card section-block warning card-tilt-right" v-if="report.strengths && report.strengths.length">
        <text class="section-title">
          <AppIcon name="star-outline" :size="16" color="#E0A860" />
          组合优势
        </text>
        <text class="section-text" v-for="(s, si) in report.strengths" :key="'s' + si">· {{ s }}</text>
      </view>

      <!-- 需要注意 — 玫瑰粉铅笔划线 -->
      <view class="card section-block advice card-tilt-left" v-if="report.challenges && report.challenges.length">
        <text class="section-title">
          <AppIcon name="pencil-doodle" :size="16" color="#D98B9E" />
          需要注意
        </text>
        <text class="section-text" v-for="(c, ci) in report.challenges" :key="'c' + ci">· {{ c }}</text>
      </view>

      <!-- 合作建议 — 珊瑚粉铅笔划线 -->
      <view class="card section-block complement card-tilt-right" v-if="report.tips && report.tips.length">
        <text class="section-title">
          <AppIcon name="heart-doodle" :size="16" color="#E8815A" />
          合作建议
        </text>
        <text class="section-text" v-for="(t, ti) in report.tips" :key="'t' + ti">· {{ t }}</text>
      </view>

      <!-- 一句话概括 -->
      <view class="card section-block complement card-tilt-left" v-if="report.oneWord">
        <text class="section-title">
          <AppIcon name="sparkle" :size="16" color="#7EB8A0" />
          一句话
        </text>
        <text class="section-text">{{ report.oneWord }}</text>
      </view>

      <view class="actions">
        <button class="action-btn primary" open-type="share">
          <AppIcon name="heart-doodle" :size="18" color="#fff" />
          <text>分享给对方</text>
        </button>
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
import { onLoad, onShareAppMessage } from '@dcloudio/uni-app'
import { getMatchReport } from '@/api/match'
import { getLatestAssessment } from '@/api/assessment'
import AppIcon from '@/components/app-icon/app-icon.vue'

const loading = ref(true)
const report = ref(null)
const loadFailed = ref(false)
const matchId = ref('')
const myStyleLabel = ref('')
const partnerStyleLabel = ref('')

onLoad((options = {}) => { matchId.value = options.matchId || ''; loadReport() })

async function loadReport() {
  loading.value = true
  loadFailed.value = false
  try {
    if (matchId.value) {
      const res = await getMatchReport(matchId.value)
      if (res && res.data) {
        const d = res.data
        // 后端报告在 d.report（字段：compatibility/strengths/challenges/tips/oneWord）
        report.value = d.report || null
        // 判断"我"是哪一方：用自己的主导风格对比
        try {
          const assessRes = await getLatestAssessment()
          const myStyle = assessRes && assessRes.data && assessRes.data.primaryStyle
          const myLabel = assessRes && assessRes.data && assessRes.data.primaryLabel
          if (myStyle && d.userAStyle === myStyle) {
            myStyleLabel.value = d.userAStyleLabel || myLabel || ''
            partnerStyleLabel.value = d.userBStyleLabel || ''
          } else if (myStyle && d.userBStyle === myStyle) {
            myStyleLabel.value = d.userBStyleLabel || myLabel || ''
            partnerStyleLabel.value = d.userAStyleLabel || ''
          } else {
            myStyleLabel.value = myLabel || ''
            partnerStyleLabel.value = d.userAStyleLabel || d.userBStyleLabel || ''
          }
        } catch (_) {
          myStyleLabel.value = ''
          partnerStyleLabel.value = d.userAStyleLabel || d.userBStyleLabel || ''
        }
      }
    }
    // matchId 为空时不请求后端（避免拼出 /report/undefined），report 保持 null → 展示空态
  } catch (e) {
    // 拉取失败展示失败态 + 重试，不再展示本地编造的兜底报告（假数据比空态更伤信任）
    console.warn('[父母型格] 获取匹配报告失败:', e)
    loadFailed.value = true
  }
  finally { loading.value = false }
}

function goHome() { uni.switchTab({ url: '/pages/index/index' }) }

onShareAppMessage(() => ({
  title: '我们的匹配报告：看看你们有多搭',
  path: '/subpackages/match/match-report' + (matchId.value ? '?matchId=' + matchId.value : ''),
  imageUrl: 'https://fm.demo-dev.cn/static/parent-type.png'
}))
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
  margin: 0;
  line-height: 1.4;
  border-radius: var(--radius-btn-primary);
  font-size: 28rpx;
  font-weight: 600;
  letter-spacing: var(--tracking-normal);

  &::after { border: none; }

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
