<template>
  <view class="my-favorites-page">
    <scroll-view class="fav-content" scroll-y>
      <!-- Info tip -->
      <view class="info-tip">
        <text class="tip-text">
          💡 在对话中，每条沟通脚本下方都有<text class="highlight">"收藏"</text>按钮，点击后话术自动保存到这里，方便反复练习。
        </text>
      </view>

      <!-- Favorites list -->
      <view v-if="favorites.length === 0">
        <empty-state
          icon="⭐"
          title="暂无收藏"
          description="在对话中点击沟通脚本旁的收藏按钮，\n话术就会出现在这里"
        />
      </view>

      <view
        v-for="fav in favorites"
        :key="fav.id"
        class="fav-item"
      >
        <text class="fav-content-text">{{ fav.content }}</text>
        <view class="fav-footer">
          <text class="fav-source">{{ fav.source }}</text>
          <view class="fav-actions">
            <button class="fav-btn share" open-type="share" @click="prepareShare(fav)" hover-class="none">
              📤 分享
            </button>
            <button class="fav-btn copy" @click="copyFav(fav)" hover-class="none">
              📋 复制
            </button>
            <button class="fav-btn unfav" @click="removeFav(fav)" hover-class="none">
              取消收藏
            </button>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import EmptyState from '@/components/empty-state/empty-state.vue'
import insightApi from '@/api/insight'

const favorites = ref([])
const sharingContent = ref('')

onMounted(async () => {
  uni.setNavigationBarTitle({ title: '我的收藏' })

  try {
    const res = await insightApi.list({ page: 1, size: 50 })
    const data = res?.data || res
    // 后端返回 PageInfo { list, total, ... }，也可能直接是数组
    const items = data?.list || (Array.isArray(data) ? data : [])
    if (items.length > 0) {
      favorites.value = items
    }
  } catch (e) {
    // 接口异常时使用 Mock 数据兜底
    favorites.value = [
      {
        id: 'fav-1',
        content: '当孩子情绪激动时，先说"我看你很生气"，而不是问"你为什么生气"——前者是共情，后者是质问。',
        source: '育儿问答 · 情绪爆发场景',
        createTime: '2026-06-15T10:30:00'
      },
      {
        id: 'fav-2',
        content: '每天至少一次具体的行为表扬，比如"今天你主动帮妹妹收拾玩具，让妈妈很感动"——比说"你真棒"有效 10 倍。',
        source: '挑战任务 · 每日具体表扬',
        createTime: '2026-06-12T09:15:00'
      },
      {
        id: 'fav-3',
        content: '在纠正孩子行为之前，先确认你们之间有情感连接。一句"我知道你现在很难过"比十句"不许哭"更有效。',
        source: '育儿问答 · 情绪爆发场景',
        createTime: '2026-06-08T14:20:00'
      }
    ]
  }
})

function prepareShare(fav) {
  sharingContent.value = fav.content || ''
}

onShareAppMessage(() => {
  const content = sharingContent.value
  sharingContent.value = ''
  return {
    title: content
      ? (content.length > 30 ? content.substring(0, 30) + '…' : content)
      : '每日家晤，让爱清晰',
    path: '/pages/chat/chat',
    imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png`
  }
})

onShareTimeline(() => {
  return {
    title: '家晤 — 每日家晤，让爱清晰',
    imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png`
  }
})

function copyFav(fav) {
  uni.setClipboardData({
    data: fav.content,
    success: () => {
      uni.showToast({ title: '已复制到剪贴板', icon: 'success', duration: 1500 })
    }
  })
}

async function removeFav(fav) {
  uni.showModal({
    title: '取消收藏',
    content: '确定要取消收藏这条洞察吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await insightApi.remove(fav.id)
        } catch (e) {
          // ignore
        }
        favorites.value = favorites.value.filter(f => f.id !== fav.id)
        uni.showToast({ title: '已取消收藏', icon: 'success' })
      }
    }
  })
}
</script>

<style scoped>
.my-favorites-page {
  height: 100vh;
  background: var(--bg);
}

.fav-content {
  height: 100%;
  padding: 32rpx;
}

.info-tip {
  margin-bottom: 24rpx;
  padding: 20rpx 24rpx;
  background: linear-gradient(135deg, var(--color-primary-50), #FFF7F0);
  border-radius: var(--radius-md);
  border: 1rpx solid var(--color-primary-100);
  line-height: 1.6;
}

.tip-text {
  font-size: var(--font-sm);
  color: var(--text-secondary);
}

.highlight {
  color: var(--color-primary-dark);
  font-weight: 700;
}

.fav-item {
  background: #FFFFFF;
  border-radius: var(--radius-md);
  padding: 28rpx;
  box-shadow: var(--shadow-card);
  border: 1rpx solid var(--border-light);
  margin-bottom: 16rpx;
}

.fav-content-text {
  font-size: var(--font-base);
  color: var(--text-primary);
  line-height: 1.7;
  display: block;
  margin-bottom: 18rpx;
}

.fav-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16rpx;
  border-top: 1rpx solid var(--border-light);
}

.fav-source {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  flex: 1;
}

.fav-actions {
  display: flex;
  gap: 10rpx;
  flex-shrink: 0;
}

.fav-btn {
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  font-size: 20rpx;
  border: none;
  display: flex;
  align-items: center;
  gap: 4rpx;
  font-weight: 600;
  transition: all 0.15s;
}

.fav-btn:active {
  transform: scale(0.95);
}

.fav-btn.share {
  background: var(--color-secondary, #F59E4B);
  color: #FFFFFF;
}

.fav-btn.copy {
  background: var(--color-primary);
  color: #FFFFFF;
}

.fav-btn.unfav {
  background: var(--color-primary-50);
  color: var(--color-primary-dark);
}
</style>
