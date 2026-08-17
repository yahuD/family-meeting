<template>
  <view class="fm-my-favorites-page">
    <scroll-view class="fm-fav-content" scroll-y>
      <!-- Info tip -->
      <view class="fm-info-tip fm-fade-in">
        <view class="fm-tip-icon-wrap">
          <app-icon name="heart-doodle" :size="36" color="#D98B9E" />
        </view>
        <text class="fm-tip-text">
          在对话中，每条沟通脚本下方都有<text class="fm-tip-highlight">"收藏"</text>按钮，点击后话术自动保存到这里，方便反复练习。
        </text>
      </view>

      <!-- Favorites list -->
      <view v-if="favorites.length === 0">
        <empty-state
          icon-name="heart-doodle"
          icon-color="#D98B9E"
          title="暂无收藏"
          description="在对话中点击沟通脚本旁的收藏按钮，话术就会出现在这里"
        />
      </view>

      <view
        v-for="fav in favorites"
        :key="fav.id"
        class="fm-fav-item fm-fade-in"
      >
        <text class="fm-fav-content-text">{{ fav.content }}</text>
        <view class="fm-fav-footer">
          <text class="fm-fav-source">{{ fav.source }}</text>
          <view class="fm-fav-actions">
            <button class="fm-fav-btn share" open-type="share" @click="prepareShare(fav)" hover-class="none">
              <app-icon name="share-doodle" :size="20" color="#FFFFFF" />
              <text>分享</text>
            </button>
            <button class="fm-fav-btn copy" @click="copyFav(fav)" hover-class="none">
              <text>复制</text>
            </button>
            <button class="fm-fav-btn unfav" @click="removeFav(fav)" hover-class="none">
              <text>取消收藏</text>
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
import AppIcon from '@/components/app-icon/app-icon.vue'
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
    imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting.png`
  }
})

onShareTimeline(() => {
  return {
    title: '家晤 — 每日家晤，让爱清晰',
    imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting.png`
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

<style lang="scss" scoped>
.fm-my-favorites-page {
  height: 100vh;
  background: $fm-paper;
}

.fm-fav-content {
  height: 100%;
  padding: 32rpx;
}

.fm-info-tip {
  display: flex;
  align-items: flex-start;
  gap: 14rpx;
  margin-bottom: 24rpx;
  padding: 20rpx 24rpx;
  background: $fm-rose-soft;
  border-radius: var(--fm-radius-record);
  border: 2rpx dashed $fm-rose;
  line-height: 1.6;
}

.fm-tip-icon-wrap {
  width: 52rpx;
  height: 52rpx;
  border-radius: var(--fm-radius-badge);
  background: $fm-card;
  border: 1.5rpx dashed $fm-rose;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transform: var(--fm-tilt-left);
}

.fm-tip-text {
  flex: 1;
  font-size: 24rpx;
  color: $fm-ink-soft;
  line-height: 1.6;
}

.fm-tip-highlight {
  color: $fm-rose;
  font-weight: 700;
}

.fm-fav-item {
  background: $fm-lavender-soft;
  border-radius: var(--fm-radius-record);
  padding: 28rpx;
  box-shadow: var(--fm-shadow-card);
  border: 1.5rpx dashed rgba(155, 142, 199, 0.4);
  margin-bottom: 16rpx;
}

.fm-fav-content-text {
  font-size: var(--fm-font-base);
  color: $fm-ink;
  line-height: 1.7;
  display: block;
  margin-bottom: 18rpx;
}

.fm-fav-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16rpx;
  border-top: 1.5rpx dashed rgba(155, 142, 199, 0.4);
  flex-wrap: wrap;
  gap: 12rpx;
}

.fm-fav-source {
  font-size: 22rpx;
  color: $fm-lavender;
  flex: 1;
  min-width: 200rpx;
  font-weight: 500;
}

.fm-fav-actions {
  display: flex;
  gap: 10rpx;
  flex-shrink: 0;
}

.fm-fav-btn {
  padding: 8rpx 18rpx;
  border-radius: var(--fm-radius-badge);
  font-size: 20rpx;
  border: none;
  display: flex;
  align-items: center;
  gap: 4rpx;
  font-weight: 600;
  line-height: 1;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  &::after { border: none; }
  &:active { transform: scale(0.95); }
}

.fm-fav-btn.share {
  background: $fm-warning;
  color: #FFFFFF;
  box-shadow: var(--fm-shadow-xs);
}

.fm-fav-btn.copy {
  background: $fm-peach;
  color: #FFFFFF;
  box-shadow: var(--fm-shadow-xs);
}

.fm-fav-btn.unfav {
  background: $fm-card;
  color: $fm-lavender;
  border: 1.5rpx dashed $fm-lavender;
}
</style>
