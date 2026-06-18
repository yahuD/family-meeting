<template>
  <view class="chat-page">
    <!-- Header -->
    <view class="chat-header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="chat-header-bar">
        <text class="header-title" v-if="!chatStore.isInChat">家晤</text>
        <view class="header-actions" v-else>
          <button class="header-btn" @click="goHome" hover-class="none">
            ← 返回首页
          </button>
          <view class="child-context-wrapper">
            <text class="context-label">🎯 聊的是：</text>
            <view class="child-picker-trigger" @click="toggleChildPicker">
              <text v-if="chatStore.currentChildContext">
                {{ chatStore.currentChildContext.name }}（{{ chatStore.currentChildContext.age }}岁）
              </text>
              <text v-else>通用模式</text>
              <text class="arrow-down">▾</text>
            </view>
            <view v-if="showChildPicker" class="child-picker-dropdown">
              <view
                v-for="child in userStore.children"
                :key="child.id"
                class="child-picker-item"
                @click="selectChatChild(child)"
              >
                {{ child.avatar }} {{ child.name }}（{{ child.age }}岁）
                <text v-if="isSelectedChild(child)" class="check-mark">✓</text>
              </view>
              <view class="child-picker-item" @click="selectChatChild(null)">
                🌐 通用模式
                <text v-if="!chatStore.currentChildContext" class="check-mark">✓</text>
              </view>
            </view>
          </view>
          <button class="header-btn new-chat" @click="handleNewChat" hover-class="none">新对话</button>
        </view>
      </view>
    </view>

    <!-- Content -->
    <scroll-view
      class="chat-content"
      scroll-y
      :scroll-into-view="scrollToId"
      :scroll-with-animation="true"
    >
      <!-- Cold Start State -->
      <view v-if="!chatStore.isInChat" class="cold-start fade-in">
        <text class="welcome-icon">🧸</text>
        <text class="welcome-title">你好，我是你的 AI 亲子沟通教练</text>
        <text class="welcome-sub">
          有什么我可以帮你的吗？\n选择一个常见场景快速开始，或在下方直接输入 ↓
        </text>

        <!-- Child context picker (cold start) -->
        <view class="cold-child-wrapper">
          <view class="child-picker-trigger cold-trigger" @click="toggleColdChildPicker">
            🎯 参考
            <text v-if="coldSelectedChild" style="font-weight:600;">
              {{ coldSelectedChild.name }}（{{ coldSelectedChild.age }}岁）
            </text>
            <text v-else>通用模式</text>
            · 切换 ▾
          </view>
          <view v-if="showColdChildPicker" class="child-picker-dropdown cold-dropdown">
            <view
              v-for="child in userStore.children"
              :key="child.id"
              class="child-picker-item"
              @click="selectColdChild(child)"
            >
              {{ child.avatar }} {{ child.name }}（{{ child.age }}岁）
              <text v-if="coldSelectedChild?.id === child.id" class="check-mark">✓</text>
            </view>
            <view class="child-picker-item" @click="selectColdChild(null)">
              🌐 通用模式
              <text v-if="!coldSelectedChild" class="check-mark">✓</text>
            </view>
          </view>
        </view>

        <!-- Scenario Cards -->
        <scenario-cards :cards="scenarioCards" @select="onScenarioSelect" />

        <!-- Free chat entry -->
        <view class="free-chat-entry" @click="onFreeChat">
          💬 直接说说我的困扰 →
        </view>
      </view>

      <!-- Chat Messages State -->
      <view v-else class="chat-area" id="chat-messages">
        <message-bubble
          v-for="msg in chatStore.messages"
          :key="msg.id"
          :message="msg"
          :id="'msg-' + msg.id"
          @favorite="onFavoriteInsight"
          @copy="onCopyScript"
        />
      </view>

      <view id="chat-bottom" style="height: 16rpx;"></view>
    </scroll-view>

    <!-- Input Bar (visible in chat mode) -->
    <view class="chat-input-wrapper" :class="{ visible: chatStore.isInChat }">
      <view class="chat-input-bar">
        <voice-recorder
          v-if="showVoiceRecorder"
          @transcribed="onVoiceTranscribed"
        />
        <button
          v-else
          class="voice-trigger-btn"
          @click="showVoiceRecorder = true"
          hover-class="none"
        >
          🎤
        </button>
        <input
          class="chat-input"
          v-model="inputText"
          type="text"
          placeholder="输入你的困扰..."
          confirm-type="send"
          :disabled="chatStore.isLoading"
          @confirm="onSend"
          :adjust-position="true"
        />
        <button
          class="send-btn"
          :class="{ active: inputText.trim() }"
          :disabled="!inputText.trim() || chatStore.isLoading"
          @click="onSend"
          hover-class="none"
        >
          发送
        </button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, watch, nextTick, onMounted } from 'vue'
import { onHide } from '@dcloudio/uni-app'
import { useChatStore } from '@/store/chat'
import { useUserStore } from '@/store/user'
import ScenarioCards from '@/components/scenario-cards/scenario-cards.vue'
import MessageBubble from '@/components/message-bubble/message-bubble.vue'
import VoiceRecorder from '@/components/voice-recorder/voice-recorder.vue'

const chatStore = useChatStore()
const userStore = useUserStore()

// ── Local State ──
const inputText = ref('')
const scrollToId = ref('')
const showChildPicker = ref(false)
const showColdChildPicker = ref(false)
const coldSelectedChild = ref(null)
const showVoiceRecorder = ref(false)
const statusBarHeight = ref(0)

// ── Scenario Cards Data ──
const scenarioCards = ref([
  { id: 1, emoji: '😤', title: '孩子不听话', desc: '说了很多遍还是不改' },
  { id: 2, emoji: '😭', title: '情绪爆发', desc: '动不动就大哭大闹' },
  { id: 3, emoji: '📱', title: '手机/游戏沉迷', desc: '回家就抱着手机不放' },
  { id: 4, emoji: '📚', title: '学习动力不足', desc: '不愿写作业、拖延' },
  { id: 5, emoji: '🥊', title: '兄弟姐妹冲突', desc: '天天吵架争抢' },
  { id: 6, emoji: '😴', title: '睡眠问题', desc: '晚上不肯睡、入睡困难' },
  { id: 7, emoji: '🫣', title: '社交困难', desc: '不敢交朋友、内向' },
  { id: 8, emoji: '🤥', title: '撒谎问题', desc: '孩子开始撒谎' }
])

// ── Init ──
onMounted(() => {
  if (!userStore.isInitialized) {
    userStore.restoreFromStorage()
  }
  coldSelectedChild.value = userStore.children[0] || null
  const sysInfo = uni.getSystemInfoSync()
  statusBarHeight.value = sysInfo.statusBarHeight || 20
})

// 离开聊天页时重置到冷启动状态（返回首页效果）
onHide(() => {
  if (chatStore.isInChat) {
    chatStore.clearMessages()
    uni.showTabBar({ animation: false })
  }
})

// 进入对话 → 隐藏 tab 栏；退出对话 → 显示 tab 栏
watch(
  () => chatStore.isInChat,
  (inChat) => {
    nextTick(() => {
      if (inChat) {
        uni.hideTabBar({ animation: false })
      } else {
        uni.showTabBar({ animation: false })
      }
    })
  }
)

// Watch messages to auto-scroll
watch(
  () => chatStore.messages.length,
  () => {
    nextTick(() => {
      scrollToId.value = 'chat-bottom'
      nextTick(() => {
        scrollToId.value = ''
      })
    })
  }
)

// Watch for streaming content changes
watch(
  () => {
    const msgs = chatStore.messages
    if (msgs.length > 0) {
      const last = msgs[msgs.length - 1]
      return last.content?.length || 0
    }
    return 0
  },
  () => {
    nextTick(() => {
      scrollToId.value = 'chat-bottom'
      nextTick(() => {
        scrollToId.value = ''
      })
    })
  }
)

// ── Methods ──

function onScenarioSelect(card) {
  const promptTexts = {
    '孩子不听话': '我的孩子最近总是我说什么都不听，怎么办？',
    '情绪爆发': '孩子最近情绪很不稳定，稍微不顺心就大哭大闹...',
    '手机/游戏沉迷': '孩子一回家就抱着手机，怎么沟通比较好？',
    '学习动力不足': '孩子对学习完全提不起兴趣，每天作业都拖到很晚...',
    '兄弟姐妹冲突': '家里两个孩子总是因为小事争吵，我该怎么处理？',
    '睡眠问题': '孩子每天晚上都要折腾很久才肯睡觉...',
    '社交困难': '孩子在幼儿园不太敢和其他小朋友玩...',
    '撒谎问题': '发现孩子最近总是撒谎，我不知道该怎么处理...'
  }

  const message = promptTexts[card.title] || `关于${card.title}的问题，我想请教一下...`
  chatStore.setChildContext(coldSelectedChild.value)
  chatStore.startNewChat(card.title, message, coldSelectedChild.value)
  showVoiceRecorder.value = false
  inputText.value = ''

  // 收起子级选择器
  showColdChildPicker.value = false
}

function onFreeChat() {
  chatStore.setChildContext(coldSelectedChild.value)
  chatStore.startFreeChat()
  showVoiceRecorder.value = false
  inputText.value = ''

  if (coldSelectedChild.value) {
    chatStore.setChildContext(coldSelectedChild.value)
  }
}

function onSend() {
  const text = inputText.value.trim()
  if (!text || chatStore.isLoading) return

  chatStore.sendMessage(text)
  inputText.value = ''
}

function goHome() {
  chatStore.clearMessages()
  showChildPicker.value = false
  showVoiceRecorder.value = false
  coldSelectedChild.value = userStore.children[0] || null
  uni.showTabBar({ animation: false })
}

function handleNewChat() {
  chatStore.clearMessages()
  // 立即进入自由对话模式
  chatStore.startFreeChat()
  if (coldSelectedChild.value) {
    chatStore.setChildContext(coldSelectedChild.value)
  }
  showChildPicker.value = false
}

function toggleChildPicker() {
  showChildPicker.value = !showChildPicker.value
  showColdChildPicker.value = false
}

function toggleColdChildPicker() {
  showColdChildPicker.value = !showColdChildPicker.value
  showChildPicker.value = false
}

function selectChatChild(child) {
  chatStore.setChildContext(child)
  showChildPicker.value = false
}

function selectColdChild(child) {
  coldSelectedChild.value = child
  showColdChildPicker.value = false
}

function isSelectedChild(child) {
  const ctx = chatStore.currentChildContext
  if (!ctx) return false
  return ctx.name === child.name && ctx.age === child.age
}

function onVoiceTranscribed(text) {
  chatStore.sendMessage(text)
  showVoiceRecorder.value = false
}

function onFavoriteInsight(insight) {
  // Save insight to favorites via API
  uni.showToast({ title: '已收藏到我的收藏', icon: 'success', duration: 1500 })
}

function onCopyScript(text) {
  uni.setClipboardData({
    data: text,
    success: () => {
      uni.showToast({ title: '已复制', icon: 'success', duration: 1500 })
    }
  })
}
</script>

<style scoped>
.chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg);
}

/* Header */
.chat-header {
  flex-shrink: 0;
  background: #FFFFFF;
  border-bottom: 1px solid var(--border);
}

.chat-header-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 88rpx;
  padding: 0 16rpx;
  position: relative;
}

.header-title {
  font-size: 34rpx;
  font-weight: 700;
  color: var(--text);
}

.header-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  gap: 8rpx;
}

.header-btn {
  font-size: 26rpx;
  color: var(--primary);
  background: none;
  border: none;
  padding: 4rpx 8rpx;
  white-space: nowrap;
  line-height: 1.5;
}

.header-btn.new-chat {
  color: var(--text-muted);
}

.child-context-wrapper {
  display: flex;
  align-items: center;
  gap: 6rpx;
  font-size: 22rpx;
  color: var(--text-muted);
  position: relative;
}

.context-label {
  white-space: nowrap;
}

.child-picker-trigger {
  background: var(--primary-light);
  color: var(--primary-dark);
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
  font-weight: 500;
  font-size: 22rpx;
  white-space: nowrap;
  display: flex;
  align-items: center;
  gap: 4rpx;
}

.arrow-down {
  font-size: 18rpx;
}

.child-picker-dropdown {
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: #FFFFFF;
  border-radius: 16rpx;
  box-shadow: 0 8rpx 40rpx rgba(0, 0, 0, 0.15);
  z-index: 30;
  min-width: 280rpx;
  overflow: hidden;
  margin-top: 8rpx;
}

.child-picker-item {
  padding: 20rpx 28rpx;
  font-size: 26rpx;
  cursor: pointer;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.child-picker-item:last-child {
  border-bottom: none;
  color: var(--text-muted);
}

.check-mark {
  color: var(--primary);
  font-size: 22rpx;
}

/* Content Area */
.chat-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}

/* Cold Start */
.cold-start {
  padding: 48rpx 32rpx;
  text-align: center;
}

.welcome-icon {
  font-size: 112rpx;
  display: block;
  margin-bottom: 24rpx;
}

.welcome-title {
  font-size: 40rpx;
  font-weight: 700;
  color: var(--text);
  display: block;
  margin-bottom: 16rpx;
}

.welcome-sub {
  font-size: 28rpx;
  color: var(--text-secondary);
  display: block;
  margin-bottom: 48rpx;
  line-height: 1.6;
  white-space: pre-line;
}

.cold-child-wrapper {
  text-align: center;
  margin-bottom: 32rpx;
  position: relative;
  display: flex;
  justify-content: center;
}

.cold-trigger {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  background: var(--primary-light);
  color: var(--primary-dark);
  padding: 12rpx 28rpx;
  border-radius: 40rpx;
  font-size: 26rpx;
}

.cold-dropdown {
  top: 110%;
}

.free-chat-entry {
  margin-top: 32rpx;
  text-align: center;
  color: var(--primary);
  font-size: 28rpx;
  padding: 16rpx 32rpx;
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
}

/* Chat Area */
.chat-area {
  padding: 32rpx;
}

/* Input Bar */
.chat-input-wrapper {
  flex-shrink: 0;
  background: #FFFFFF;
  border-top: 1px solid var(--border);
  display: none;
}

.chat-input-wrapper.visible {
  display: block;
}

.chat-input-bar {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 20rpx 32rpx;
  background: #FFFFFF;
}

.chat-input {
  flex: 1;
  height: 80rpx;
  border: 1px solid var(--border);
  border-radius: 40rpx;
  padding: 0 32rpx;
  font-size: 28rpx;
  background: var(--bg);
  outline: none;
}

.voice-trigger-btn {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  border: none;
  background: var(--bg);
  font-size: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  flex-shrink: 0;
}

.send-btn {
  padding: 16rpx 32rpx;
  border-radius: 40rpx;
  border: none;
  background: #CCC;
  color: #FFFFFF;
  font-size: 28rpx;
  font-weight: 600;
  flex-shrink: 0;
}

.send-btn.active {
  background: var(--primary);
}
</style>
