<template>
  <view class="fm-ai-profile-page">
    <scroll-view class="fm-ai-profile-content" scroll-y>
      <!-- Hero Intro -->
      <view class="fm-ai-intro fm-fade-in">
        <view class="fm-ai-intro-deco">
          <app-icon name="sparkle" :size="32" color="#F0D875" />
        </view>
        <view class="fm-ai-icon-wrap">
          <app-icon name="ai-brain-doodle" :size="72" color="#9B8EC7" />
        </view>
        <text class="fm-ai-intro-title">AI 了解的我</text>
        <text class="fm-ai-intro-desc">以下信息从你的对话中自动整理，用于提供更贴心的建议</text>

        <!-- Squiggle 分隔 -->
        <view class="fm-ai-squiggle">
          <app-icon name="squiggle-divider" width="560" :height="18" color="rgba(155, 142, 199, 0.5)" />
        </view>
      </view>

      <!-- Loading -->
      <view class="fm-loading-box" v-if="loading">
        <view class="fm-loading-dots"><view class="fm-dot" /><view class="fm-dot" /><view class="fm-dot" /></view>
        <text class="fm-loading-text">加载中...</text>
      </view>

      <!-- Empty -->
      <empty-state
        v-else-if="!profileData"
        icon-name="chat-bubble-doodle"
        icon-color="#9B8EC7"
        title="暂无画像数据"
        description="多在对话中聊聊你和孩子的情况，系统会逐渐了解你们，并在这里展示整理到的信息"
      />

      <!-- Profile Cards -->
      <view class="fm-profile-cards" v-else>
        <!-- Children · Peach -->
        <view class="fm-profile-card fm-card-peach" v-if="profileData.children">
          <view class="fm-pcard-header">
            <view class="fm-pcard-icon-wrap peach-bg">
              <app-icon name="user-doodle" :size="32" color="#E8815A" />
            </view>
            <text class="fm-pcard-title">孩子信息</text>
          </view>
          <view class="fm-pcard-body">
            <view class="fm-child-item" v-for="(info, name) in profileData.children" :key="name">
              <text class="fm-child-name">{{ name }}</text>
              <view class="fm-child-tags">
                <text class="fm-child-tag" v-if="info.age">{{ info.age }}岁</text>
                <text class="fm-child-tag" v-if="info.grade">{{ info.grade }}</text>
                <text class="fm-child-tag" v-if="info.gender">{{ formatGender(info.gender) }}</text>
                <text class="fm-child-tag" v-for="t in info.personality" :key="t">{{ t }}</text>
              </view>
            </view>
          </view>
        </view>

        <!-- Concerns · Mint -->
        <view class="fm-profile-card fm-card-mint" v-if="profileData.parentingConcerns && profileData.parentingConcerns.length">
          <view class="fm-pcard-header">
            <view class="fm-pcard-icon-wrap mint-bg">
              <app-icon name="compass" :size="32" color="#7EB8A0" />
            </view>
            <text class="fm-pcard-title">育儿关注点</text>
          </view>
          <view class="fm-pcard-body">
            <view class="fm-tag-list">
              <text class="fm-concern-tag mint-tag" v-for="c in profileData.parentingConcerns" :key="c">{{ c }}</text>
            </view>
          </view>
        </view>

        <!-- Family Structure · Rose -->
        <view class="fm-profile-card fm-card-rose" v-if="profileData.familyStructure">
          <view class="fm-pcard-header">
            <view class="fm-pcard-icon-wrap rose-bg">
              <app-icon name="heart-doodle" :size="32" color="#D98B9E" />
            </view>
            <text class="fm-pcard-title">家庭结构</text>
          </view>
          <view class="fm-pcard-body">
            <text class="fm-pcard-text">{{ profileData.familyStructure }}</text>
          </view>
        </view>

        <!-- Communication Style · Sky -->
        <view class="fm-profile-card fm-card-sky" v-if="profileData.communicationStyle">
          <view class="fm-pcard-header">
            <view class="fm-pcard-icon-wrap sky-bg">
              <app-icon name="chat-bubble-doodle" :size="32" color="#7EA8C7" />
            </view>
            <text class="fm-pcard-title">沟通风格</text>
          </view>
          <view class="fm-pcard-body">
            <text class="fm-pcard-text">{{ profileData.communicationStyle }}</text>
          </view>
        </view>

        <!-- Values · Butter -->
        <view class="fm-profile-card fm-card-butter" v-if="profileData.parentingValues">
          <view class="fm-pcard-header">
            <view class="fm-pcard-icon-wrap butter-bg">
              <app-icon name="sparkle" :size="32" color="#D49A4F" />
            </view>
            <text class="fm-pcard-title">养育价值观</text>
          </view>
          <view class="fm-pcard-body">
            <text class="fm-pcard-text">{{ profileData.parentingValues }}</text>
          </view>
        </view>

        <!-- Summary · Lavender -->
        <view class="fm-profile-card fm-card-lavender" v-if="profileData.interactionSummary">
          <view class="fm-pcard-header">
            <view class="fm-pcard-icon-wrap lavender-bg">
              <app-icon name="document" :size="32" color="#9B8EC7" />
            </view>
            <text class="fm-pcard-title">近期互动摘要</text>
          </view>
          <view class="fm-pcard-body">
            <text class="fm-pcard-text">{{ profileData.interactionSummary }}</text>
          </view>
        </view>

        <!-- Updated time -->
        <view class="fm-profile-footer" v-if="updatedAt">
          <text class="fm-footer-text">最后更新：{{ updatedAt }}</text>
          <text class="fm-footer-text">版本 #{{ version }}</text>
        </view>
      </view>

      <!-- Disclaimer -->
      <view class="fm-disclaimer">
        <app-icon name="pencil-doodle" :size="24" color="#B89A6E" />
        <text class="fm-disclaimer-text">这些信息由系统自动整理，仅用于优化对话体验。如有不准确之处，可通过对话自然纠正</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAiProfile } from '@/api/profile'
import AppIcon from '@/components/app-icon/app-icon.vue'

const loading = ref(true)
const profileData = ref(null)
const updatedAt = ref('')
const version = ref(0)

function formatGender(g) {
  if (!g) return ''
  if (g === 'boy') return '男'
  if (g === 'girl') return '女'
  return g
}

async function loadProfile() {
  loading.value = true
  try {
    const res = await getAiProfile()
    const data = (res && res.data) ? res.data : res
    if (data && data.profile) {
      profileData.value = data.profile
      updatedAt.value = data.updatedAt || ''
      version.value = data.version || 0
    } else {
      profileData.value = null
    }
  } catch (e) {
    console.error('加载AI画像失败:', e)
    profileData.value = null
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style lang="scss" scoped>
.fm-ai-profile-page {
  min-height: 100vh;
  background: $fm-paper;
}

.fm-ai-profile-content {
  padding: 24rpx 32rpx 80rpx;
}

/* ─── Hero Intro ─── */
.fm-ai-intro {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 32rpx 24rpx;
}

.fm-ai-intro-deco {
  position: absolute;
  top: 24rpx;
  right: 32rpx;
  transform: rotate(15deg);
  opacity: 0.8;
}

.fm-ai-icon-wrap {
  width: 128rpx;
  height: 128rpx;
  border-radius: var(--fm-radius-hero);
  background: $fm-lavender-soft;
  border: 2rpx dashed $fm-lavender;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
  transform: var(--fm-tilt-left);
  box-shadow: var(--fm-shadow-card);
  animation: fmWiggle 3s ease-in-out infinite;
}

.fm-ai-intro-title {
  font-size: 36rpx;
  font-weight: 700;
  color: $fm-lavender;
  margin-bottom: 12rpx;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-ai-intro-desc {
  font-size: 26rpx;
  color: $fm-ink-soft;
  text-align: center;
  line-height: 1.6;
  max-width: 500rpx;
}

.fm-ai-squiggle {
  margin-top: 20rpx;
  opacity: 0.8;
}

/* ─── Loading ─── */
.fm-loading-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20rpx;
  padding: 80rpx 32rpx;
}

.fm-loading-text {
  font-size: var(--fm-font-sm);
  color: $fm-pencil;
}

/* ─── Profile Cards Grid ─── */
.fm-profile-cards {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.fm-profile-card {
  padding: 28rpx;
  border-radius: var(--fm-radius-record);
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
}

.fm-pcard-header {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 16rpx;
  padding-bottom: 14rpx;
  border-bottom: 1.5rpx dashed rgba(196, 168, 130, 0.3);
}

.fm-pcard-icon-wrap {
  width: 56rpx;
  height: 56rpx;
  border-radius: var(--fm-radius-badge);
  background: $fm-card;
  border: 1.5rpx dashed currentColor;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transform: var(--fm-tilt-left);

  &.peach-bg { color: $fm-peach; }
  &.mint-bg { color: $fm-mint; }
  &.rose-bg { color: $fm-rose; }
  &.sky-bg { color: $fm-sky; }
  &.butter-bg { color: $fm-butter; }
  &.lavender-bg { color: $fm-lavender; }
}

.fm-pcard-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-pcard-body {
  .fm-pcard-text {
    font-size: 28rpx;
    color: $fm-ink;
    line-height: 1.7;
  }
}

/* ─── Child Items ─── */
.fm-child-item {
  margin-bottom: 16rpx;

  &:last-child {
    margin-bottom: 0;
  }

  .fm-child-name {
    font-size: 30rpx;
    font-weight: 700;
    color: $fm-peach-deep;
    display: block;
    margin-bottom: 10rpx;
    letter-spacing: var(--fm-tracking-tight);
  }

  .fm-child-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8rpx;
  }

  .fm-child-tag {
    font-size: 22rpx;
    color: $fm-peach-deep;
    background: $fm-card;
    border: 1.5rpx dashed $fm-peach;
    padding: 4rpx 16rpx;
    border-radius: var(--fm-radius-badge);
    font-weight: 600;
  }
}

/* ─── Concern Tags ─── */
.fm-tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
}

.fm-concern-tag {
  font-size: 24rpx;
  padding: 8rpx 20rpx;
  border-radius: var(--fm-radius-badge);
  font-weight: 600;
  border: 1.5rpx dashed currentColor;
  background: $fm-card;

  &.mint-tag { color: $fm-mint-deep; }
}

/* ─── Footer ─── */
.fm-profile-footer {
  display: flex;
  justify-content: space-between;
  padding: 20rpx 8rpx 0;
}

.fm-footer-text {
  font-size: 22rpx;
  color: $fm-pencil;
}

/* ─── Disclaimer ─── */
.fm-disclaimer {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  margin-top: 48rpx;
  padding: 24rpx 28rpx;
  background: $fm-kraft-soft;
  border: 1.5rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-record);
}

.fm-disclaimer-text {
  flex: 1;
  font-size: 22rpx;
  color: $fm-ink-soft;
  line-height: 1.6;
}
</style>
