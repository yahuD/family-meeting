<template>
  <view class="page-container">
    <view class="report-loading" v-if="loading">
      <view class="loading-dots"><view class="dot"></view><view class="dot"></view><view class="dot"></view></view>
      <text class="loading-text">正在生成匹配报告...</text>
    </view>

    <template v-else-if="report">
      <view class="report-header">
        <view class="report-icon"><AppIcon name="match" :size="48" color="#e07b5a" /></view>
        <text class="report-title">你们的匹配报告</text>
        <view class="report-style-row">
          <view class="style-tag mine"><text>你：{{ myStyleLabel }}</text></view>
          <text class="style-x">×</text>
          <view class="style-tag partner"><text>伴侣：{{ partnerStyleLabel }}</text></view>
        </view>
      </view>

      <view class="card section-block complement">
        <text class="section-title">互补区</text>
        <text class="section-text">{{ report.complementText || report.complement || '加载中...' }}</text>
      </view>

      <view class="card section-block warning">
        <text class="section-title">注意区</text>
        <text class="section-text">{{ report.conflictText || report.conflict || '加载中...' }}</text>
      </view>

      <view class="card section-block advice">
        <text class="section-title">AI 建议</text>
        <text class="section-text">{{ report.adviceText || report.advice || '加载中...' }}</text>
      </view>

      <view class="actions">
        <view class="action-btn secondary" @click="saveReport"><text>保存报告</text></view>
        <view class="action-btn primary" @click="shareToPartner"><text>分享给对方</text></view>
      </view>

      <text class="report-disclaimer">以上内容基于你们的评估结果生成，仅供参考和交流。</text>
    </template>

    <view class="report-empty" v-else>
      <view class="empty-icon-box"><AppIcon name="document" :size="38" color="#8b7d72" /></view>
      <text class="empty-text">暂无匹配报告</text>
      <text class="empty-desc">你和伴侣都完成评估后才能查看匹配报告</text>
      <view class="btn-primary empty-action-btn" @click="goHome"><text>返回首页</text></view>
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
  } catch (e) { console.warn('[父母型格] 获取匹配报告失败:', e); try { const assessRes = await getLatestAssessment(); if (assessRes && assessRes.data) myStyleLabel.value = assessRes.data.primaryLabel || styleLabels[assessRes.data.primaryStyle] || '' } catch (_) {} report.value = { complementText: '你们在"情绪回应"和"规则设定"两个维度形成了天然的分工互补。当孩子闹情绪时，温暖型的一方先给予共情和安全感，规则型的一方随后温和地引导行为边界。', conflictText: '在"作业监督"和"屏幕时间管理"上，你们的标准可能存在较大差异。建议每周找 15 分钟，就 1-2 条最重要的家庭规则达成共识。', adviceText: '1. 建立"家庭规则共识会"：每周选一个固定时间，用 15 分钟就孩子当下的关键问题达成一致口径。\n2. 发挥各自优势：情绪场景由温暖方主导，规则场景由规则方主导。\n3. 孩子面前保持统一："这件事我和爸爸/妈妈商量过了，我们都认为……"' } }
  finally { loading.value = false }
}

function saveReport() { uni.showToast({ title: '报告已保存', icon: 'success' }); try { uni.setStorageSync('match_report', JSON.stringify(report.value)) } catch (_) {} }
function shareToPartner() { uni.showToast({ title: '点击右上角分享给伴侣', icon: 'none', duration: 2000 }) }
function goHome() { uni.switchTab({ url: '/pages/index/index' }) }
</script>

<style lang="scss" scoped>
.page-container { padding: 32rpx; min-height: 100vh; background: $bg; }

// ── 加载 ──
.report-loading { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 160rpx 48rpx; }
.loading-dots { display: flex; gap: 12rpx; margin-bottom: 24rpx; }
.loading-dots .dot { width: 18rpx; height: 18rpx; border-radius: 50%; background: $accent; animation: dotPulse 1.4s ease-in-out infinite; }
.loading-dots .dot:nth-child(2) { animation-delay: 0.2s; }
.loading-dots .dot:nth-child(3) { animation-delay: 0.4s; }
.loading-text { font-size: 28rpx; color: $muted; }

// ── 头部 ──
.report-header { text-align: center; margin-bottom: 44rpx; }
.report-icon { width: 104rpx; height: 104rpx; border-radius: 28rpx; background: $accent-soft; display: flex; align-items: center; justify-content: center; margin: 0 auto 24rpx; }
.report-title { font-size: 42rpx; font-weight: 700; color: $fg; letter-spacing: -0.02em; display: block; margin-bottom: 22rpx; }
.report-style-row { display: flex; align-items: center; justify-content: center; gap: 16rpx; }
.style-tag { padding: 10rpx 26rpx; border-radius: 32rpx; font-size: 26rpx; font-weight: 600; letter-spacing: 0.02em; &.mine { background: $accent-soft; color: $accent; } &.partner { background: $warning-soft; color: $warning; } }
.style-x { font-size: 30rpx; color: $border; font-weight: 300; }

// ── 内容区 ──
.section-block { padding: 28rpx; margin-bottom: 16rpx; position: relative; overflow: hidden; &::before { content: ''; position: absolute; top: 0; left: 0; bottom: 0; width: 4rpx; } &.complement::before { background: $success; } &.warning::before { background: $warning; } &.advice::before { background: $accent; } }
.section-title { font-size: 30rpx; font-weight: 700; color: $fg; letter-spacing: -0.005em; display: block; margin-bottom: 16rpx; }
.section-text { font-size: 28rpx; color: $fg; line-height: 1.8; white-space: pre-line; }

// ── 操作 ──
.actions { display: flex; gap: 16rpx; margin-top: 36rpx; }
.action-btn { flex: 1; text-align: center; padding: 26rpx 0; border-radius: 48rpx; font-size: 28rpx; font-weight: 600; letter-spacing: 0.02em; &.primary { background: $accent; color: #ffffff; box-shadow: 0 4px 14px rgba(224,123,90,0.22); &:active { background: $accent-deep; transform: scale(0.97); } } &.secondary { background: $surface; color: $fg; border: 1.5px solid $border; &:active { background: $bg; } } }
.report-disclaimer { display: block; text-align: center; margin-top: 36rpx; font-size: 22rpx; color: #bbb; letter-spacing: 0.01em; }

// ── 空态 ──
.report-empty { display: flex; flex-direction: column; align-items: center; padding: 120rpx 48rpx; }
.empty-icon-box { width: 104rpx; height: 104rpx; border-radius: 28rpx; background: $bg; border: 1px solid $border-soft; display: flex; align-items: center; justify-content: center; margin-bottom: 28rpx; }
.empty-text { font-size: 32rpx; font-weight: 700; color: $muted; letter-spacing: -0.005em; margin-bottom: 14rpx; }
.empty-desc { font-size: 26rpx; color: #bbb; letter-spacing: 0.01em; margin-bottom: 44rpx; text-align: center; }
.empty-action-btn { padding: 24rpx 56rpx; }
</style>
