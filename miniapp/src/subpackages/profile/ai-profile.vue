<template>
  <view class="ai-profile-page">
    <scroll-view class="ai-profile-content" scroll-y>
      <!-- Header -->
      <view class="page-intro">
        <text class="intro-icon">🏠</text>
        <text class="intro-title">家庭画像</text>
        <text class="intro-desc">以下信息从你的对话中自动整理，用于提供更贴心的建议。</text>
      </view>

      <!-- Loading -->
      <view class="loading-box" v-if="loading">
        <text class="loading-text">加载中...</text>
      </view>

      <!-- Empty -->
      <view class="empty-box" v-else-if="!profileData">
        <text class="empty-icon">📭</text>
        <text class="empty-title">暂无画像数据</text>
        <text class="empty-desc">多在对话中聊聊你和孩子的情况，系统会逐渐了解你们，并在这里展示整理到的信息。</text>
      </view>

      <!-- Profile Cards -->
      <view class="profile-cards" v-else>
        <!-- Children -->
        <view class="profile-card" v-if="profileData.children">
          <view class="card-header">
            <text class="card-icon">👶</text>
            <text class="card-title">孩子信息</text>
          </view>
          <view class="card-body">
            <view class="child-item" v-for="(info, name) in profileData.children" :key="name">
              <text class="child-name">{{ name }}</text>
              <view class="child-tags">
                <text class="child-tag" v-if="info.age">{{ info.age }}岁</text>
                <text class="child-tag" v-if="info.grade">{{ info.grade }}</text>
                <text class="child-tag" v-if="info.gender">{{ formatGender(info.gender) }}</text>
                <text class="child-tag" v-for="t in info.personality" :key="t">{{ t }}</text>
              </view>
            </view>
          </view>
        </view>

        <!-- Concerns -->
        <view class="profile-card" v-if="profileData.parentingConcerns && profileData.parentingConcerns.length">
          <view class="card-header">
            <text class="card-icon">🎯</text>
            <text class="card-title">育儿关注点</text>
          </view>
          <view class="card-body">
            <view class="tag-list">
              <text class="concern-tag" v-for="c in profileData.parentingConcerns" :key="c">{{ c }}</text>
            </view>
          </view>
        </view>

        <!-- Family Structure -->
        <view class="profile-card" v-if="profileData.familyStructure">
          <view class="card-header">
            <text class="card-icon">👨‍👩‍👧‍👦</text>
            <text class="card-title">家庭结构</text>
          </view>
          <view class="card-body">
            <text class="card-text">{{ profileData.familyStructure }}</text>
          </view>
        </view>

        <!-- Communication Style -->
        <view class="profile-card" v-if="profileData.communicationStyle">
          <view class="card-header">
            <text class="card-icon">💬</text>
            <text class="card-title">沟通风格</text>
          </view>
          <view class="card-body">
            <text class="card-text">{{ profileData.communicationStyle }}</text>
          </view>
        </view>

        <!-- Values -->
        <view class="profile-card" v-if="profileData.parentingValues">
          <view class="card-header">
            <text class="card-icon">💡</text>
            <text class="card-title">养育价值观</text>
          </view>
          <view class="card-body">
            <text class="card-text">{{ profileData.parentingValues }}</text>
          </view>
        </view>

        <!-- Summary -->
        <view class="profile-card" v-if="profileData.interactionSummary">
          <view class="card-header">
            <text class="card-icon">📝</text>
            <text class="card-title">近期互动摘要</text>
          </view>
          <view class="card-body">
            <text class="card-text">{{ profileData.interactionSummary }}</text>
          </view>
        </view>

        <!-- Updated time -->
        <view class="profile-footer" v-if="updatedAt">
          <text class="footer-text">最后更新：{{ updatedAt }}</text>
          <text class="footer-text">版本 #{{ version }}</text>
        </view>
      </view>

      <!-- Disclaimer -->
      <view class="disclaimer">
        <text class="disclaimer-text">这些信息由系统自动整理，仅用于优化对话体验。如有不准确之处，可通过对话自然纠正。</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAiProfile } from '@/api/profile'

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
.ai-profile-page {
  min-height: 100vh;
  background: var(--bg);
}

.ai-profile-content {
  padding: 24rpx 32rpx 80rpx;
}

.page-intro {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 32rpx 32rpx;

  .intro-icon {
    font-size: 64rpx;
    margin-bottom: 16rpx;
  }

  .intro-title {
    font-size: 36rpx;
    font-weight: 700;
    color: var(--text-primary);
    margin-bottom: 12rpx;
  }

  .intro-desc {
    font-size: 26rpx;
    color: var(--text-tertiary);
    text-align: center;
    line-height: 1.6;
  }
}

.loading-box, .empty-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 32rpx;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 16rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: var(--text-tertiary);
  text-align: center;
  line-height: 1.6;
}

.profile-cards {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.profile-card {
  background: var(--bg-card);
  border-radius: var(--radius-md);
  padding: 28rpx;
  box-shadow: var(--shadow-card);

  .card-header {
    display: flex;
    align-items: center;
    gap: 10rpx;
    margin-bottom: 16rpx;
    padding-bottom: 16rpx;
    border-bottom: 1rpx solid var(--border-light);
  }

  .card-icon {
    font-size: 32rpx;
  }

  .card-title {
    font-size: 30rpx;
    font-weight: 600;
    color: var(--text-primary);
  }

  .card-body {
    .card-text {
      font-size: 28rpx;
      color: var(--text-secondary);
      line-height: 1.6;
    }
  }
}

.child-item {
  margin-bottom: 16rpx;

  &:last-child {
    margin-bottom: 0;
  }

  .child-name {
    font-size: 30rpx;
    font-weight: 600;
    color: var(--color-primary);
    display: block;
    margin-bottom: 8rpx;
  }

  .child-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8rpx;

    .child-tag {
      font-size: 24rpx;
      color: var(--text-secondary);
      background: var(--color-primary-50);
      padding: 4rpx 16rpx;
      border-radius: 20rpx;
    }
  }
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;

  .concern-tag {
    font-size: 26rpx;
    color: var(--color-primary);
    background: var(--color-primary-50);
    padding: 8rpx 20rpx;
    border-radius: 24rpx;
  }
}

.profile-footer {
  display: flex;
  justify-content: space-between;
  padding: 20rpx 8rpx 0;

  .footer-text {
    font-size: 24rpx;
    color: var(--text-placeholder);
  }
}

.disclaimer {
  margin-top: 48rpx;
  padding: 24rpx 32rpx;
  background: var(--color-primary-50);
  border-radius: var(--radius-sm);

  .disclaimer-text {
    font-size: 24rpx;
    color: var(--text-tertiary);
    line-height: 1.6;
    text-align: center;
  }
}
</style>
