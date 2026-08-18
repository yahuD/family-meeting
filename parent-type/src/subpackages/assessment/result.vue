<template>
  <view class="rs-page">
    <scroll-view v-if="result" class="rs-content" scroll-y>
      <!-- 主型大卡 — 历史人物型格卡 -->
      <view class="rs-main-card" :class="'style-' + (result.primaryStyle || 'mixed')">
        <!-- 人物形象图 -->
        <view class="rs-char-image-wrap" v-if="primaryCard.figure?.image">
          <image class="rs-char-image" :src="primaryCard.figure.image" mode="aspectFit" />
        </view>

        <!-- 人物称号区 -->
        <view class="rs-figure-badge" v-if="primaryCard.figure">
          <text class="rs-figure-name">{{ primaryCard.figure.name }}</text>
        </view>
        <text class="rs-figure-title" v-if="primaryCard.figure">{{ primaryCard.figure.title }}</text>
        <text class="rs-figure-tagline" v-if="primaryCard.figure">{{ primaryCard.figure.tagline }}</text>

        <!-- 正向特质标签 -->
        <view class="rs-traits" v-if="primaryCard.figure">
          <text class="rs-trait-tag" v-for="trait in primaryCard.figure.traits" :key="trait">{{ trait }}</text>
        </view>

        <!-- 温暖提醒 -->
        <view class="rs-reminder" v-if="primaryCard.figure">
          <AppIcon name="sparkle" :size="14" color="#E8815A" />
          <text>{{ primaryCard.figure.reminder }}</text>
        </view>

        <!-- 风格描述（折叠） -->
        <view class="rs-desc-toggle" @click="showDesc = !showDesc">
          <text>了解你的育儿风格</text>
          <AppIcon :name="showDesc ? 'chevron-down' : 'chevron-right'" :size="14" color="#8B7D6E" />
        </view>
        <text class="rs-desc" v-if="showDesc">{{ primaryCard.description }}</text>
      </view>

      <view v-if="secondaryCard" class="rs-secondary-row">
        <AppIcon name="sparkle" :size="16" color="#E8815A" />
        <text class="rs-secondary-text">你身上还有几分「{{ secondaryCard.label }}」的影子</text>
      </view>

      <view class="rs-section">
        <text class="rs-section-label">
          <AppIcon name="pencil-doodle" :size="16" color="#8B7D6E" />
          可以试试的沟通方式
        </text>
        <view v-for="(tip, i) in primaryCard.tips" :key="i" class="rs-tip" :class="`tip-accent-${i % 4}`">
          <text class="rs-tip-num">{{ i + 1 }}</text>
          <text class="rs-tip-text">{{ tip }}</text>
        </view>
      </view>

      <view class="rs-cta-section">
        <text class="rs-cta-hint">{{ ctaText }}</text>
        <view class="btn-primary rs-cta-btn" @click="goToSceneCoach">
          <AppIcon name="sparkle" :size="18" color="#fff" />
          <text>试试你的风格在真实场景中表现如何</text>
        </view>
        <view class="btn-outline rs-cta-btn" @click="invitePartner" v-if="!hasPartner">
          <AppIcon name="heart-doodle" :size="18" color="#E8815A" />
          <text>邀请伴侣测一测</text>
        </view>
        <button class="rs-share-btn" @click="openSharePanel">
          <AppIcon name="star-outline" :size="16" color="#8B7D6E" />
          分享给好友，一起测一测
        </button>
        <text class="rs-retest" @click="retest">重新测一测</text>
        <view class="rs-crosslink" v-if="!isFirstAssessment" @click="openFamilyMeeting">
          <AppIcon name="chat-bubble-doodle" :size="18" color="#E8815A" />
          <text class="rs-crosslink-text">基于你的风格，获得每日育儿建议</text>
        </view>
      </view>

      <text class="rs-disclaimer">{{ disclaimer }}</text>
      <view class="rs-bottom-space" />
    </scroll-view>

    <view v-else class="rs-loading">
      <view class="loading-dots">
        <view class="dot dot-peach"></view>
        <view class="dot dot-mint"></view>
        <view class="dot dot-lavender"></view>
      </view>
      <text>加载中...</text>
    </view>

    <!-- 分享面板：转发好友 / 保存海报发朋友圈 -->
    <view class="share-overlay" v-if="showSharePanel" @click="closeSharePanel">
      <view class="share-sheet" @click.stop>
        <text class="share-sheet-title">分享你的育儿风格</text>
        <button class="share-sheet-item share-to-friend" open-type="share" @click="closeSharePanel">
          <AppIcon name="chat-bubble-doodle" :size="20" color="#E8815A" />
          <text>分享给微信好友</text>
        </button>
        <button class="share-sheet-item share-to-moments" @click="savePoster">
          <AppIcon name="sparkle" :size="20" color="#5A8A74" />
          <text>保存图片，分享到朋友圈</text>
        </button>
        <text class="share-sheet-cancel" @click="closeSharePanel">取消</text>
      </view>
    </view>

    <!-- 离线海报画布（移出屏幕，用于生成朋友圈图片） -->
    <canvas canvas-id="sharePoster" class="poster-canvas" />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { getLatestAssessment } from '@/api/assessment'
import { generateMatchCode, getMyMatchStatus } from '@/api/match'
import { styleCards, DISCLAIMER, CTA_TEXT } from './data/parenting-style'
import AppIcon from '@/components/app-icon/app-icon.vue'

const result = ref(null)
const disclaimer = DISCLAIMER
const ctaText = CTA_TEXT
const isFirstAssessment = ref(true)
const hasPartner = ref(false)
const showDesc = ref(false)
const FAMILY_MEETING_APPID = 'wx55340aa5e9d3729c'

const primaryCard = computed(() => { if (!result.value) return styleCards.mixed; return styleCards[result.value.primaryStyle] || styleCards.mixed })
const secondaryCard = computed(() => { if (!result.value || !result.value.secondaryStyle) return null; return styleCards[result.value.secondaryStyle] || null })

onLoad(() => { loadResult(); checkPartner() })

async function loadResult() { try { const res = await getLatestAssessment(); const data = res && res.data; if (!data) { uni.redirectTo({ url: '/subpackages/assessment/assessment' }); return }; result.value = data; isFirstAssessment.value = !data.assessmentCount || data.assessmentCount <= 1; if (data.primaryLabel) uni.setStorageSync('assessment_primary_label', data.primaryLabel) } catch (e) { uni.showToast({ title: '加载失败', icon: 'none' }) } }
function goToSceneCoach() { uni.switchTab({ url: '/pages/index/index' }) }
async function checkPartner() { try { const res = await getMyMatchStatus(); if (res && res.data && res.data.status === 'matched') hasPartner.value = true } catch (_) {} }
function openFamilyMeeting() { uni.navigateToMiniProgram({ appId: FAMILY_MEETING_APPID, path: '/pages/chat/chat', fail: (err) => { console.error('[父母型格] 跳转家晤失败:', err) } }) }
async function invitePartner() { try { const res = await generateMatchCode(); const code = (res && res.data && res.data.inviteCode) || ''; if (!code) throw new Error('未获取到邀请码'); uni.setStorageSync('partner_invited', true); uni.setClipboardData({ data: code, success: () => { uni.showModal({ title: '邀请码已生成', content: `邀请码：${code}\n\n已复制到剪贴板，请发送给伴侣。\n伴侣在小程序首页点击"收到伴侣邀请"入口，输入此码即可。`, showCancel: false, confirmText: '知道了' }) }, fail: () => { uni.showToast({ title: `邀请码：${code}，请截图保存`, icon: 'none', duration: 5000 }) } }) } catch (e) { console.warn('[父母型格] 生成邀请码失败:', e); uni.showToast({ title: '生成邀请码失败，请稍后重试', icon: 'none' }) } }
function retest() { uni.redirectTo({ url: '/subpackages/assessment/assessment' }) }
// 分享卡片标题/图片（好友转发 + 朋友圈共用）
function buildShareCard() {
  const card = result.value ? primaryCard.value : null
  const figure = card && card.figure
  if (figure) {
    return {
      title: `我是「${figure.title}」，你呢？来测测你的育儿风格`,
      imageUrl: figure.image || 'https://fm.demo-dev.cn/static/parent-type.png'
    }
  }
  return {
    title: result.value && result.value.primaryLabel ? `我是「${result.value.primaryLabel}」，你呢？来测测你的育儿风格` : '2 分钟测一测你的育儿风格，让 AI 的建议更懂你',
    imageUrl: 'https://fm.demo-dev.cn/static/parent-type.png'
  }
}

// 转发给好友
onShareAppMessage(() => {
  const card = buildShareCard()
  return {
    title: card.title,
    path: '/subpackages/assessment/assessment?from=share',
    imageUrl: card.imageUrl
  }
})

// 分享到朋友圈（path 不能带参数，参数放 query；朋友圈图片建议 5:4）
onShareTimeline(() => {
  const card = buildShareCard()
  return {
    title: card.title,
    query: 'from=timeline',
    imageUrl: card.imageUrl
  }
})

// ── 分享面板：转发好友 / 保存海报发朋友圈 ──
const showSharePanel = ref(false)
function openSharePanel() { showSharePanel.value = true }
function closeSharePanel() { showSharePanel.value = false }

// 生成风格海报并保存到相册，供用户发朋友圈
function savePoster() {
  const card = result.value ? primaryCard.value : null
  const figure = card && card.figure
  const styleLabel = (result.value && result.value.primaryLabel) || (card && card.label) || '灵活切换型'
  const figureTitle = figure ? figure.title : ''
  const W = 375
  const H = 500
  const ctx = uni.createCanvasContext('sharePoster')
  ctx.setFillStyle('#FFFDF6')
  ctx.fillRect(0, 0, W, H)
  // 顶部色条
  ctx.setFillStyle('#E8815A')
  ctx.fillRect(0, 0, W, 6)
  // 品牌
  ctx.setFillStyle('#8B7D6E')
  ctx.setFontSize(13)
  ctx.fillText('父母型格 · 育儿风格探索', 36, 56)
  // "我是"
  ctx.setFillStyle('#5A4A3A')
  ctx.setFontSize(17)
  ctx.fillText('我是', 36, 150)
  // 风格名（大）
  ctx.setFillStyle('#E8815A')
  ctx.setFontSize(40)
  ctx.fillText('「' + styleLabel + '」', 36, 210)
  // 人物称号
  if (figureTitle) {
    ctx.setFillStyle('#8B7D6E')
    ctx.setFontSize(15)
    ctx.fillText(figureTitle, 36, 250)
  }
  // 引导语
  ctx.setFillStyle('#5A4A3A')
  ctx.setFontSize(18)
  ctx.fillText('你呢？来测测你的育儿风格', 36, 380)
  // 底部品牌
  ctx.setFillStyle('#8B7D6E')
  ctx.setFontSize(12)
  ctx.fillText('父母型格 · 2分钟测一测', 36, 470)

  ctx.draw(false, () => {
    uni.canvasToTempFilePath({
      canvasId: 'sharePoster',
      destWidth: W * 2,
      destHeight: H * 2,
      success: (res) => {
        uni.saveImageToPhotosAlbum({
          filePath: res.tempFilePath,
          success: () => {
            showSharePanel.value = false
            uni.showToast({ title: '已保存，去朋友圈分享吧', icon: 'none', duration: 2500 })
          },
          fail: (err) => handleSavePosterFail(err)
        })
      },
      fail: () => { uni.showToast({ title: '海报生成失败，请重试', icon: 'none' }) }
    })
  })
}

function handleSavePosterFail(err) {
  const msg = (err && err.errMsg) || ''
  if (msg.includes('auth deny') || msg.includes('auth denied') || msg.includes('authorize')) {
    uni.showModal({
      title: '需要相册权限',
      content: '保存海报需要访问你的相册，请在设置中开启权限',
      confirmText: '去设置',
      success: (r) => { if (r.confirm) uni.openSetting() }
    })
  } else {
    uni.showToast({ title: '保存失败，请重试', icon: 'none' })
  }
}
</script>

<style lang="scss" scoped>
.rs-page { display: flex; flex-direction: column; height: 100vh; background: transparent; }
.rs-content { flex: 1; padding: 44rpx 32rpx; box-sizing: border-box; }

/* ── 主型大卡 — 历史人物型格卡 ── */
.rs-main-card {
  background: $surface;
  border: var(--border-doodle);
  border-radius: var(--radius-sketchy-lg);
  padding: 44rpx 36rpx 36rpx;
  text-align: center;
  box-shadow: var(--shadow-doodle-md);
  transform: rotate(-0.4deg);
  position: relative;
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    top: -20rpx;
    right: -20rpx;
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
    opacity: 0.08;
  }

  &.style-authoritative::after { background: $crayon-peach; }
  &.style-authoritarian::after { background: $crayon-lavender; }
  &.style-permissive::after { background: $crayon-butter; }
  &.style-uninvolved::after { background: $crayon-mint; }
  &.style-mixed::after { background: $crayon-sky; }
}

/* 人物形象图 */
.rs-char-image-wrap {
  width: 420rpx;
  height: 420rpx;
  margin: 0 auto 24rpx;
  border-radius: var(--radius-sketchy-lg);
  overflow: hidden;
  border: 3rpx dashed #C4A882;
  background: #FFFEF9;
  box-shadow: var(--shadow-doodle-sm);
}
.rs-char-image {
  width: 100%;
  height: 100%;
}

/* 人物称号徽章 */
.rs-figure-badge {
  display: inline-block;
  background: $accent;
  color: #ffffff;
  font-size: 38rpx;
  font-weight: 800;
  padding: 10rpx 36rpx;
  border-radius: 40rpx;
  letter-spacing: 2rpx;
  margin-bottom: 16rpx;
  box-shadow: var(--shadow-btn-press);
}

.rs-figure-title {
  display: block;
  font-size: 48rpx;
  font-weight: 700;
  color: $fg;
  letter-spacing: -0.025em;
  margin-bottom: 8rpx;
}

.rs-figure-tagline {
  display: block;
  font-size: 26rpx;
  color: $accent;
  font-weight: 600;
  margin-bottom: 24rpx;
}

/* 正向特质标签 */
.rs-traits {
  display: flex;
  justify-content: center;
  gap: 16rpx;
  margin-bottom: 24rpx;
  flex-wrap: wrap;
}

.rs-trait-tag {
  font-size: 24rpx;
  font-weight: 600;
  color: $fg;
  background: $crayon-butter-soft;
  border: 1.5rpx dashed $crayon-warning;
  padding: 10rpx 22rpx;
  border-radius: var(--radius-sketchy-sm);
  letter-spacing: 0.02em;
}

/* 温暖提醒 */
.rs-reminder {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 20rpx 24rpx;
  background: $accent-soft;
  border-radius: var(--radius-sketchy-sm);
  border: 1.5rpx dashed $accent;
  font-size: 24rpx;
  color: $accent;
  font-weight: 550;
  margin-bottom: 20rpx;
  line-height: 1.5;
}

/* 风格描述切换 */
.rs-desc-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  padding: 12rpx 0;
  font-size: 24rpx;
  color: $muted;
  letter-spacing: 0.01em;
}

.rs-desc {
  display: block;
  font-size: 28rpx;
  color: $muted;
  line-height: 1.8;
  text-align: left;
  margin-top: 12rpx;
  padding: 20rpx 16rpx;
  background: $bg;
  border-radius: var(--radius-sketchy-sm);
}

/* ── 副型 ── */
.rs-secondary-row {
  margin-top: 22rpx;
  padding: 20rpx 24rpx;
  background: $accent-soft;
  border-radius: var(--radius-sketchy-sm);
  border: 1.5rpx dashed $accent;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  transform: rotate(0.3deg);
}
.rs-secondary-text { font-size: 24rpx; color: $accent; font-weight: 550; letter-spacing: 0.01em; }

/* ── 沟通建议 ── */
.rs-section { margin-top: 44rpx; }
.rs-section-label {
  font-size: 24rpx; font-weight: 700; color: $muted;
  letter-spacing: var(--tracking-normal);
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
  gap: 6rpx;
}
.rs-tip {
  display: flex; align-items: flex-start; gap: 18rpx;
  padding: 24rpx 26rpx;
  background: $surface;
  border: var(--border-doodle-light);
  border-radius: var(--radius-sketchy-md);
  margin-bottom: 16rpx;
  box-shadow: var(--shadow-doodle-xs);
}
.tip-accent-0 { border-left: 4rpx solid $crayon-peach; }
.tip-accent-1 { border-left: 4rpx solid $crayon-mint; }
.tip-accent-2 { border-left: 4rpx solid $crayon-lavender; }
.tip-accent-3 { border-left: 4rpx solid $crayon-butter; }
.rs-tip-num {
  flex-shrink: 0; width: 40rpx; height: 40rpx; line-height: 40rpx; text-align: center;
  border-radius: 50%;
  font-size: 22rpx; font-weight: 700;
}
.tip-accent-0 .rs-tip-num { background: $crayon-peach-soft; color: $crayon-peach; }
.tip-accent-1 .rs-tip-num { background: $crayon-mint-soft; color: $crayon-mint; }
.tip-accent-2 .rs-tip-num { background: $crayon-lavender-soft; color: $crayon-lavender; }
.tip-accent-3 .rs-tip-num { background: $crayon-butter-soft; color: $crayon-warning-deep; }
.rs-tip-text { flex: 1; font-size: 28rpx; color: $fg; line-height: 1.7; }

/* ── CTA ── */
.rs-cta-section { margin-top: 52rpx; text-align: center; display: flex; flex-direction: column; align-items: center; gap: 22rpx; }
.rs-cta-hint { display: block; font-size: 24rpx; color: $muted; letter-spacing: 0.01em; line-height: 1.7; padding: 0 16rpx; width: 100%; }
.rs-cta-btn { width: 100%; padding: 24rpx 48rpx; gap: 8rpx; &:active { transform: scale(0.97); } text { font-size: 28rpx; font-weight: 600; letter-spacing: var(--tracking-normal); } }
.rs-share-btn {
  display: inline-flex; align-items: center; gap: 6rpx;
  width: auto; margin-top: 8rpx;
  padding: 22rpx 64rpx;
  border-radius: var(--radius-btn-outline);
  font-size: 28rpx; font-weight: 550; letter-spacing: var(--tracking-normal);
  background: $surface; border: var(--border-doodle-dashed); color: $fg;
  line-height: 1.4; transition: all var(--duration-fast);

  &::after { border: none; }
  &:active { transform: scale(0.97); background: $bg; }
}
.rs-retest { display: block; margin-top: 32rpx; font-size: 24rpx; color: $muted; letter-spacing: 0.01em; }
.rs-crosslink {
  margin-top: 24rpx; padding: 28rpx;
  background: $accent-soft;
  border: 1.5rpx dashed $accent;
  border-radius: var(--radius-sketchy-md);
  text-align: center; width: 100%;
  display: flex; align-items: center; justify-content: center; gap: 8rpx;
}
.rs-crosslink-text { font-size: 26rpx; color: $accent; font-weight: 550; letter-spacing: var(--tracking-normal); }
.rs-disclaimer { display: block; margin-top: 52rpx; font-size: 22rpx; color: $muted; letter-spacing: 0.01em; line-height: 1.6; text-align: center; padding: 0 16rpx; }
.rs-bottom-space { height: 80rpx; }

/* ── 加载 ── */
.rs-loading { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; color: $muted; font-size: 28rpx; gap: 16rpx; }
.loading-dots { display: flex; gap: 12rpx; }
.loading-dots .dot { width: 16rpx; height: 16rpx; border-radius: 55% 45% 60% 40%; animation: dotBounce 1.4s ease-in-out infinite; }
.dot-peach { background: $crayon-peach; }
.dot-mint { background: $crayon-mint; animation-delay: 0.15s; }
.dot-lavender { background: $crayon-lavender; animation-delay: 0.3s; }

/* ── 离线海报画布 ── */
.poster-canvas {
  position: fixed;
  left: -9999px;
  top: 0;
  width: 375px;
  height: 500px;
}

/* ── 分享面板 ── */
.share-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(61, 50, 40, 0.45);
  z-index: 1000;
  display: flex;
  align-items: flex-end;
}
.share-sheet {
  width: 100%;
  background: $surface;
  border-radius: 40rpx 40rpx 0 0;
  padding: 40rpx 32rpx calc(40rpx + env(safe-area-inset-bottom));
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}
.share-sheet-title { text-align: center; font-size: 30rpx; font-weight: 700; color: $fg; }
.share-sheet-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 26rpx;
  margin: 0;
  border-radius: var(--radius-sketchy-md);
  font-size: 28rpx;
  font-weight: 600;
  line-height: 1.4;

  &::after { border: none; }
}
.share-to-friend { background: $accent-soft; color: $accent; border: 1.5rpx dashed $accent; }
.share-to-moments { background: $crayon-mint-soft; color: #5A8A74; border: 1.5rpx dashed $crayon-mint; }
.share-sheet-cancel { text-align: center; color: $muted; font-size: 26rpx; padding: 16rpx 0; }
</style>
