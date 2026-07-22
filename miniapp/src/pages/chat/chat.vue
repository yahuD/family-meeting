<template>
  <view class="chat-page">
    <!-- Network offline banner -->
    <view v-if="isOffline" class="offline-banner" :style="{ paddingTop: statusBarHeight + 'px' }">
      <text class="offline-text">当前网络不可用</text>
    </view>

    <!-- Header -->
    <view class="chat-header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="chat-header-bar">
        <text class="header-title" v-if="!chatStore.isInChat">家晤</text>
        <view class="header-actions" v-else>
          <button class="header-btn" @click="goHome" hover-class="none">
            ← 返回
          </button>
          <view class="child-context-wrapper">
            <text class="context-label">🎯</text>
            <view class="child-picker-trigger" @click="toggleChildPicker">
              <text v-if="chatStore.currentChildContext" class="trigger-text">
                {{ chatStore.currentChildContext.name }}
              </text>
              <text v-else>通用</text>
              <text class="arrow-down">▾</text>
            </view>
          </view>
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
      <view v-if="!chatStore.isInChat" class="cold-start">
        <!-- Welcome -->
        <view class="welcome-section fade-in">
          <view class="welcome-icon">
            <text>🧸</text>
          </view>
          <text class="welcome-title">你好，我是你的亲子沟通顾问</text>
          <text class="welcome-sub">有什么我可以帮你的吗？轻触下方卡片或直接输入 ↓</text>
        </view>

        <!-- Child context picker (cold start) -->
        <view class="cold-child-wrapper fade-in">
          <view class="child-picker-trigger cold-trigger" @click="toggleColdChildPicker">
            <view class="cold-trigger-label">🎯 参考</view>
            <view v-if="coldSelectedChild" class="cold-trigger-name">
              {{ coldSelectedChild.name }}（{{ coldSelectedChild.age }}岁）
            </view>
            <view v-else class="cold-trigger-name">通用模式</view>
            <view class="cold-trigger-arrow">▾</view>
          </view>
        </view>

        <!-- Book Flip Card Area -->
        <view class="book-section fade-in">
          <!-- Left arrow → next card -->
          <view
            class="book-arrow book-arrow-left"
            :class="{ disabled: currentCardIndex >= scenarioCards.length - 1 }"
            @tap="flipTo(1)"
          >
            <text>‹</text>
          </view>

          <!-- Book Stage -->
          <view
            class="book-stage"
            @touchstart="onTouchStart"
            @touchend="onTouchEnd"
          >
            <!-- Page shadow that changes during flip -->
            <view class="book-page-shadow" :class="{ flipping: isFlipping }" />

            <!-- The card page -->
            <view
              class="book-page"
              :class="{ folded: isFolded, forward: flipForward, backward: !flipForward }"
              @tap="selectCurrentCard"
            >
              <!-- Page curl effect (top-right corner) -->
              <view class="page-curl" />

              <view class="bp-inner">
                <text class="bp-emoji">{{ currentCard.emoji }}</text>
                <text class="bp-title">{{ currentCard.title }}</text>
                <text class="bp-desc">{{ currentCard.desc }}</text>
              </view>

              <!-- Bottom tap hint -->
              <view class="bp-hint">
                <text>轻触开始对话</text>
                <text class="bp-hint-arrow">→</text>
              </view>
            </view>

            <!-- Page edge gradient (right side, simulates stacked pages) -->
            <view class="book-edge" />
          </view>

          <!-- Right arrow → previous card -->
          <view
            class="book-arrow book-arrow-right"
            :class="{ disabled: currentCardIndex === 0 }"
            @tap="flipTo(-1)"
          >
            <text>›</text>
          </view>
        </view>

        <!-- Page Dots -->
        <view class="book-dots fade-in">
          <view
            v-for="(card, i) in scenarioCards"
            :key="i"
            class="book-dot"
            :class="{ active: i === currentCardIndex, seen: i < currentCardIndex }"
            @tap="jumpToCard(i)"
          />
        </view>

        <!-- Page counter -->
        <text class="book-counter fade-in">{{ currentCardIndex + 1 }} / {{ scenarioCards.length }}</text>

        <!-- Free chat entry — 审核模式下隐藏 -->
        <view v-if="appStore.aiChatEnabled" class="free-chat-entry fade-in" @click="onFreeChat">
          <text>💬 直接说说我的困扰</text>
          <text class="free-chat-arrow">→</text>
        </view>

        <!-- 育儿风格探索入口横幅 -->
        <view class="assessment-banner fade-in" @click="goToAssessment">
          <text class="ab-icon">🧭</text>
          <view class="ab-texts">
            <text class="ab-title">{{ assessmentLabel ? `我的育儿风格：${assessmentLabel}` : '2 分钟测一测你的育儿风格' }}</text>
            <text class="ab-desc">{{ assessmentLabel ? '点击回顾结果与沟通建议' : '让 AI 的建议更懂你' }}</text>
          </view>
          <text class="ab-arrow">›</text>
        </view>

        <!-- 种子用户招募横幅 -->
        <view class="seed-banner fade-in" v-if="showSeedBanner" @click="goToSeedRecruit">
          <text class="sb-icon">🌱</text>
          <view class="sb-texts">
            <text class="sb-title">成为种子用户，解锁无限对话</text>
            <text class="sb-desc">限时招募中 →</text>
          </view>
          <view class="sb-close" @click.stop="dismissSeedBanner">
            <text>✕</text>
          </view>
        </view>

        <!-- 双卡片区域 -->
        <view class="dual-cards fade-in">
          <view class="dual-card">
            <text class="dual-card-icon">🌱</text>
            <text class="dual-card-title">你留下的，都会被看见</text>
            <text class="dual-card-desc">每次对话与记录，都在帮你把模糊的焦虑，变成清晰的答案。</text>
          </view>
          <view class="dual-card" @click="goToWeeklyReports">
            <text class="dual-card-icon">📊</text>
            <text class="dual-card-title">每周日，成长自动归档</text>
            <text class="dual-card-desc">一周记录 2 次以上，自动生成专属周报，把散落的日常串成清晰的成长脉络。</text>
          </view>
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

        <!-- Message actions: regenerate / retry -->
        <view v-if="lastAiMsg && !lastAiMsg.isStreaming" class="msg-actions fade-in">
          <button
            v-if="lastAiMsg.isError"
            class="msg-action-btn retry"
            @click="chatStore.retryMessage(lastAiMsg.messageId || lastAiMsg.id)"
            hover-class="none"
          >
            🔄 重试发送
          </button>
          <button
            v-else
            class="msg-action-btn regenerate"
            @click="chatStore.regenerateLast()"
            hover-class="none"
          >
            🔄 重新生成
          </button>
        </view>
      </view>

      <view id="chat-bottom" style="height: 16rpx;"></view>
    </scroll-view>

    <!-- Keyboard spacer (pushes messages up when input is visible) -->
    <view v-if="chatStore.isInChat" class="input-spacer" :style="{ height: inputBarHeight + 'px' }" />

    <!-- Input Bar (fixed at bottom, visible in chat mode) -->
    <view
      class="chat-input-wrapper"
      :class="{ visible: chatStore.isInChat && appStore.aiChatEnabled }"
      :style="{ bottom: keyboardHeight + 'px' }"
    >
      <view class="chat-input-bar">
        <text class="quota-hint" v-if="chatStore.isInChat && quotaRemaining <= 3 && quotaRemaining >= 0">
          剩余{{ quotaRemaining }}次
        </text>
        <input
          class="chat-input"
          v-model="inputText"
          type="text"
          placeholder="输入你的困扰..."
          confirm-type="send"
          :disabled="chatStore.isLoading"
          @confirm="onSend"
          :adjust-position="false"
          @focus="onInputFocus"
          @blur="onInputBlur"
        />
        <button
          v-if="chatStore.isLoading"
          class="stop-btn"
          @click="chatStore.abortStream()"
          hover-class="none"
        >
          停止
        </button>
        <button
          v-else
          class="send-btn"
          :class="{ active: inputText.trim() }"
          :disabled="!inputText.trim()"
          @click="onSend"
          hover-class="none"
        >
          发送
        </button>
      </view>
    </view>

    <!-- Onboarding Overlay (全屏遮罩 + 居中卡片) -->
    <view v-if="showOnboarding" class="ob-overlay" @click.stop="() => {}">
      <view class="ob-mask" />
      <view class="ob-card">
        <!-- Close / Skip at top-right -->
        <text class="ob-close" @click="skipOnboarding">跳过</text>

        <swiper
          class="ob-swiper"
          :current="onboardingStep"
          @change="onOnboardingChange"
          :indicator-dots="false"
          :touchable="true"
        >
          <!-- Step 1: 价值主张 -->
          <swiper-item>
            <view class="ob-slide">
              <view class="ob-icon">🧸</view>
              <text class="ob-title">你好，我是你的\nAI 亲子沟通教练</text>
              <view class="ob-features">
                <text class="ob-feat">分析孩子的情绪和行为</text>
                <text class="ob-feat">给出分步骤的沟通话术</text>
                <text class="ob-feat">提醒常见的育儿误区</text>
                <text class="ob-feat">越来越了解你的家庭情况</text>
              </view>
            </view>
          </swiper-item>

          <!-- Step 2: 设置孩子信息 -->
          <swiper-item>
            <view class="ob-slide">
              <view class="ob-icon">👶</view>
              <text class="ob-title">设置孩子年龄\n我会给出更匹配的建议</text>
              <view class="ob-child-form">
                <input
                  class="ob-input"
                  v-model="obChildName"
                  placeholder="孩子昵称（选填）"
                  @click.stop
                />
                <input
                  class="ob-input"
                  v-model="obChildAge"
                  type="number"
                  placeholder="年龄"
                  @click.stop
                />
                <view class="ob-gender-row">
                  <view
                    class="ob-gender-chip"
                    :class="{ active: obChildGender === 'boy' }"
                    @click="obChildGender = 'boy'"
                  >男孩</view>
                  <view
                    class="ob-gender-chip"
                    :class="{ active: obChildGender === 'girl' }"
                    @click="obChildGender = 'girl'"
                  >女孩</view>
                </view>
              </view>
            </view>
          </swiper-item>

          <!-- Step 3: 育儿风格探索（可跳过） -->
          <swiper-item>
            <view class="ob-slide">
              <view class="ob-icon">🧭</view>
              <text class="ob-title">2 分钟\n了解你的育儿风格</text>
              <text class="ob-desc">回答 12 个日常小场景，\n让我的建议更贴合你的沟通习惯</text>
              <text class="ob-hint-text">凭第一感觉选择，没有对错之分</text>
            </view>
          </swiper-item>

          <!-- Step 4: 准备对话 -->
          <swiper-item>
            <view class="ob-slide">
              <view class="ob-icon">✨</view>
              <text class="ob-title">准备好了吗？</text>
              <text class="ob-desc">试试告诉我你的困扰，\n或者点击下方卡片选择常见场景</text>
              <text class="ob-hint-text">不用担心问得不好——\n你越具体，我能帮得越到位</text>
            </view>
          </swiper-item>
        </swiper>

        <!-- Dots -->
        <view class="ob-dots">
          <view v-for="s in 4" :key="s" class="ob-dot" :class="{ active: onboardingStep === s - 1 }" />
        </view>

        <!-- Bottom button -->
        <view class="ob-btn-row">
          <view class="ob-btn" @click="onboardingNext">
            <text>{{ obBtnText }}</text>
          </view>
        </view>
        <text v-if="onboardingStep === 2" class="ob-skip-link" @click="onboardingStep = 3">稍后再说</text>
      </view>
    </view>

    <!-- Picker Overlay (bottom sheet) -->
    <view v-if="showPicker" class="picker-overlay" @click="closePicker">
      <view class="picker-sheet" @click.stop>
        <text class="picker-sheet-title">选择参考对象</text>
        <scroll-view class="picker-sheet-list" scroll-y>
          <view
            v-for="child in userStore.children"
            :key="child.id"
            class="picker-sheet-item"
            @click="handlePickerSelect(child)"
          >
            <text>{{ child.avatar }} {{ child.name }}（{{ child.age }}岁）</text>
            <text v-if="isPickerSelected(child)" class="check-mark">✓</text>
          </view>
          <view class="picker-sheet-item" @click="handlePickerSelect(null)">
            <text>🌐 通用模式</text>
            <text v-if="isPickerSelected(null)" class="check-mark">✓</text>
          </view>
        </scroll-view>
        <view class="picker-cancel" @click="closePicker">取消</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted } from 'vue'
import { onHide, onShow, onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { useChatStore } from '@/store/chat'
import { useUserStore } from '@/store/user'
import { useAppStore } from '@/store/app'
import { addChild } from '@/api/profile'
import { getLatestAssessment } from '@/api/assessment'
import recruitmentApi from '@/api/recruitment'
import shareApi from '@/api/share'
import MessageBubble from '@/components/message-bubble/message-bubble.vue'
import insightApi from '@/api/insight'


const chatStore = useChatStore()
const userStore = useUserStore()
const appStore = useAppStore()

// ── Local State ──
const inputText = ref('')
const scrollToId = ref('')
const pickerMode = ref(null) // 'chat' | 'cold' | null
const showPicker = computed(() => pickerMode.value !== null)
const coldSelectedChild = ref(null)

const statusBarHeight = ref(0)
const inputBarHeight = ref(108)
const keyboardHeight = ref(0)
const quotaRemaining = ref(99) // 今日剩余对话次数，大值避免初始闪烁
const isOffline = ref(false)

// ── Onboarding State (PRD P0-2) ──
const showOnboarding = ref(false)
const onboardingStep = ref(0)
const obChildName = ref('')
const obChildAge = ref('')
const obChildGender = ref('')

async function checkOnboarding() {
  // 1. 优先从服务器获取最新数据，确保清缓存后仍能正确判断
  try {
    await userStore.fetchProfile()
    if (userStore.children && userStore.children.length > 0) {
      // 服务器确认用户已维护孩子信息，跳过引导
      uni.setStorageSync('onboarding_completed', true)
      showOnboarding.value = false
      return
    }
  } catch (e) {
    // 网络异常：如果缓存标记存在则跳过，否则继续走后续逻辑
    try {
      if (uni.getStorageSync('onboarding_completed')) {
        showOnboarding.value = false
        return
      }
    } catch (_) {}
  }

  // 2. 服务器无孩子数据，清除过期标记后显示引导
  try {
    uni.removeStorageSync('onboarding_completed')
  } catch (_) {}
  showOnboarding.value = true
}

function onOnboardingChange(e) {
  onboardingStep.value = e.detail.current
}

const obBtnText = computed(() => {
  if (onboardingStep.value === 2) return '去测一测'
  if (onboardingStep.value === 3) return '开始对话'
  return '下一步'
})

async function onboardingNext() {
  if (onboardingStep.value === 1) {
    // 校验年龄
    const ageVal = obChildAge.value ? obChildAge.value.trim() : ''
    if (!ageVal) {
      uni.showToast({ title: '请填写孩子年龄', icon: 'none' })
      return
    }
    const ageNum = parseInt(ageVal, 10)
    if (isNaN(ageNum) || ageNum < 1 || ageNum > 18 || String(ageNum) !== ageVal) {
      uni.showToast({ title: '请填写正确的年龄（1-18岁）', icon: 'none' })
      return
    }

    // 保存孩子信息
    try {
      await addChild({
        name: obChildName.value || '我的孩子',
        age: ageNum,
        gender: obChildGender.value || 'boy'
      })
      await userStore.fetchProfile()
      uni.showToast({ title: '孩子信息已保存', icon: 'success' })
    } catch (e) {
      uni.showToast({ title: '保存失败，请稍后重试', icon: 'none' })
      return
    }
  }

  if (onboardingStep.value === 2) {
    // 测评引导步：完成引导并跳转答题页
    finishOnboarding()
    uni.navigateTo({ url: '/subpackages/assessment/assessment?from=onboarding' })
    return
  }

  if (onboardingStep.value < 3) {
    onboardingStep.value++
  } else {
    finishOnboarding()
  }
}

function skipOnboarding() {
  finishOnboarding()
}

function finishOnboarding() {
  showOnboarding.value = false
  uni.setStorageSync('onboarding_completed', true)
}

// ── 育儿风格探索 ──
const assessmentLabel = ref('')
const showSeedBanner = ref(false)

function goToAssessment() {
  if (assessmentLabel.value) {
    uni.navigateTo({ url: '/subpackages/assessment/result' })
  } else {
    uni.navigateTo({ url: '/subpackages/assessment/assessment' })
  }
}

function goToSeedRecruit() {
  uni.navigateTo({ url: '/subpackages/profile/seed-recruitment' })
}

function dismissSeedBanner() {
  showSeedBanner.value = false
  uni.setStorageSync('seed_banner_closed_at', Date.now())
}

function checkSeedBanner() {
  // 已申请/已通过的种子用户不显示
  try {
    recruitmentApi.getSeedStatus().then(res => {
      if (res && res.data && res.data.seedStatus) {
        showSeedBanner.value = false
        return
      }
      // 7 天内关闭过则不显示
      const closedAt = uni.getStorageSync('seed_banner_closed_at')
      if (closedAt && Date.now() - closedAt < 7 * 24 * 3600 * 1000) {
        showSeedBanner.value = false
        return
      }
      showSeedBanner.value = true
    }).catch(() => {
      // API 不可用时也显示
      const closedAt = uni.getStorageSync('seed_banner_closed_at')
      if (!closedAt || Date.now() - closedAt >= 7 * 24 * 3600 * 1000) {
        showSeedBanner.value = true
      }
    })
  } catch (_) {
    // ignore
  }
}

async function refreshAssessmentStatus() {
  try {
    const cached = uni.getStorageSync('assessment_primary_label')
    if (cached) {
      assessmentLabel.value = cached
      return
    }
  } catch (_) {}
  try {
    const res = await getLatestAssessment()
    if (res && res.data && res.data.primaryLabel) {
      assessmentLabel.value = res.data.primaryLabel
      uni.setStorageSync('assessment_primary_label', res.data.primaryLabel)
    }
  } catch (_) { /* 静默失败 */ }
}

function consumePendingStyleChat() {
  let pending = ''
  try {
    pending = uni.getStorageSync('pending_style_chat')
  } catch (_) {}
  if (!pending) return
  uni.removeStorageSync('pending_style_chat')

  let styleLabel = ''
  try {
    styleLabel = JSON.parse(pending).styleLabel || ''
  } catch (_) {}
  if (!styleLabel || !appStore.aiChatEnabled) return

  const message = `我刚完成了育儿风格探索，主导风格是「${styleLabel}」。请结合我的风格，聊聊日常沟通中我可以怎么发挥优势、需要注意什么。`
  chatStore.setChildContext(coldSelectedChild.value)
  // scenarioId 传 null：不命中场景缓存，保证个性化回复
  chatStore.startNewChat('育儿风格探索', message, coldSelectedChild.value, null)
}

const lastAiMsg = computed(() => {
  const msgs = chatStore.messages
  if (msgs.length === 0) return null
  const last = msgs[msgs.length - 1]
  if (last.role === 'ai') return last
  // 如果最后一条是用户消息，找倒数第二条
  if (msgs.length >= 2) {
    const prev = msgs[msgs.length - 2]
    if (prev.role === 'ai') return prev
  }
  return null
})

// ── Book Flip State ──
const currentCardIndex = ref(0)
const isFlipping = ref(false)
const isFolded = ref(false)
const flipForward = ref(true)
const touchStartX = ref(0)
const touchStartY = ref(0)

// ── Scenario Cards Data ──
const scenarioCards = ref([
  { id: 1, emoji: '😤', title: '孩子不听话', desc: '说了一百遍，像没听见一样' },
  { id: 2, emoji: '😭', title: '情绪爆发', desc: '我也想冷静，可每次都忍不住吼' },
  { id: 3, emoji: '📱', title: '手机/游戏沉迷', desc: '抢走手机会恨我，不抢又怕害了他' },
  { id: 4, emoji: '📚', title: '学习动力不足', desc: '陪写作业陪到心累，他比我还痛苦' },
  { id: 5, emoji: '🥊', title: '兄弟姐妹冲突', desc: '每天都当裁判，哪个都舍不得委屈' },
  { id: 6, emoji: '😴', title: '睡眠问题', desc: '哄了两小时还没睡，我先崩溃了' },
  { id: 7, emoji: '🫣', title: '社交困难', desc: '看别的小朋友一起玩，替 ta 心疼' },
  { id: 8, emoji: '🤥', title: '撒谎问题', desc: '不是气他撒谎，是担心他为什么不敢说' }
])

const currentCard = computed(() => scenarioCards.value[currentCardIndex.value])

// ── Touch handlers for swipe ──
function onTouchStart(e) {
  touchStartX.value = e.touches[0].clientX
  touchStartY.value = e.touches[0].clientY
}

function onTouchEnd(e) {
  if (isFlipping.value) return
  const dx = e.changedTouches[0].clientX - touchStartX.value
  const dy = e.changedTouches[0].clientY - touchStartY.value

  if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > 40) {
    flipTo(dx < 0 ? 1 : -1)
  }
}

// ── Book Flip Animation ──
function flipTo(direction) {
  if (isFlipping.value) return
  const newIndex = currentCardIndex.value + direction
  if (newIndex < 0 || newIndex >= scenarioCards.value.length) return

  flipForward.value = direction > 0
  isFlipping.value = true
  isFolded.value = true

  setTimeout(() => {
    currentCardIndex.value = newIndex
    isFolded.value = false

    setTimeout(() => {
      isFlipping.value = false
    }, 280)
  }, 240)
}

function jumpToCard(index) {
  if (isFlipping.value || index === currentCardIndex.value) return
  const direction = index > currentCardIndex.value ? 1 : -1
  flipTo(direction)

  // If jumping more than one page, queue additional flips
  if (Math.abs(index - currentCardIndex.value) > 1) {
    const remaining = index - (currentCardIndex.value + direction)
    if (remaining !== 0) {
      setTimeout(() => {
        jumpToCard(index)
      }, 550)
    }
  }
}

function selectCurrentCard() {
  if (isFlipping.value) return
  onScenarioSelect(currentCard.value)
}

// ── Init ──
onMounted(() => {
  if (!userStore.isInitialized) {
    userStore.restoreFromStorage()
  }
  coldSelectedChild.value = userStore.children[0] || null
  checkOnboarding()
  fetchQuota()
  refreshAssessmentStatus()
  checkSeedBanner()
  const sysInfo = uni.getSystemInfoSync()
  statusBarHeight.value = sysInfo.statusBarHeight || 20

  uni.getNetworkType({ success: (res) => { isOffline.value = !res.networkType || res.networkType === 'none' } })
  uni.onNetworkStatusChange((res) => {
    isOffline.value = !res.isConnected
  })
})

// 当用户孩子数据异步加载完成后，自动补填 coldSelectedChild
watch(() => userStore.children, (newChildren) => {
  if (!coldSelectedChild.value && newChildren && newChildren.length > 0) {
    coldSelectedChild.value = newChildren[0]
  }
  // 服务端数据清空后，本地的 coldSelectedChild 也应同步清除
  if (!newChildren || newChildren.length === 0) {
    coldSelectedChild.value = null
  }
}, { immediate: false })

// AI 回复完成后刷新配额
watch(() => chatStore.isLoading, (loading, prevLoading) => {
  if (prevLoading && !loading) {
    setTimeout(() => fetchQuota(), 500)
  }
})

onHide(() => {
  if (chatStore.isInChat) {
    chatStore.clearMessages()
    uni.showTabBar({ animation: false })
  }
})

onShow(() => {
  // 从其他页面返回时刷新配额（如分享后返回）
  fetchQuota()
  // 测评完成后返回：同步横幅卡状态
  try {
    const cached = uni.getStorageSync('assessment_primary_label')
    if (cached) assessmentLabel.value = cached
  } catch (_) {}
  // 结果页 CTA「让 AI 结合你的风格聊聊」的跳转意图
  consumePendingStyleChat()
})

onShareAppMessage(() => {
  return {
    title: '每日家晤，让爱清晰',
    path: '/pages/chat/chat',
    imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png`
  }
})

onShareTimeline(() => {
  return {
    title: '每日家晤，让爱清晰',
    imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png`
  }
})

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

// ── Chat Methods ──
function onScenarioSelect(card) {
  const promptTexts = {
    '孩子不听话': '我的孩子最近总是我说什么都不听，怎么办？',
    '情绪爆发': '孩子最近情绪很不稳定，稍微不顺心就大哭大闹...',
    '手机/游戏沉迷': '孩子一回家就抱着手机，怎么沟通比较好？',
    '学习动力不足': '孩子对学习完全提不起兴趣，每天作业都拖到很晚...',
    '兄弟姐妹冲突': '家里两个孩子总是因为小事争吵，我该怎么处理？',
    '睡眠问题': '孩子每天晚上都要折腾很久才肯睡觉...',
    '社交困难': '孩子不太敢和其他小朋友玩...',
    '撒谎问题': '发现孩子最近总是撒谎，我不知道该怎么处理...'
  }

  const message = promptTexts[card.title] || `关于${card.title}的问题，我想请教一下...`
  chatStore.setChildContext(coldSelectedChild.value)
  chatStore.startNewChat(card.title, message, coldSelectedChild.value, card.id)

  inputText.value = ''
  pickerMode.value = null
}

function onFreeChat() {
  chatStore.setChildContext(coldSelectedChild.value)
  chatStore.startFreeChat()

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
  // 发送后异步刷新配额
  setTimeout(() => fetchQuota(), 1000)
}

async function fetchQuota() {
  try {
    const res = await shareApi.getShareStatus()
    if (res && res.data) {
      quotaRemaining.value = res.data.remaining
    }
  } catch (e) { /* 静默失败 */ }
}

function goHome() {
  chatStore.clearMessages()
  pickerMode.value = null

  coldSelectedChild.value = userStore.children[0] || null
  uni.showTabBar({ animation: false })
}

function goToWeeklyReports() {
  uni.navigateTo({ url: '/subpackages/profile/weekly-reports' })
}

function handleNewChat() {
  chatStore.clearMessages()
  chatStore.startFreeChat()
  if (coldSelectedChild.value) {
    chatStore.setChildContext(coldSelectedChild.value)
  }
  pickerMode.value = null
}

function toggleChildPicker() {
  pickerMode.value = pickerMode.value === 'chat' ? null : 'chat'
}

function toggleColdChildPicker() {
  pickerMode.value = pickerMode.value === 'cold' ? null : 'cold'
}

function closePicker() {
  pickerMode.value = null
}

function handlePickerSelect(child) {
  if (pickerMode.value === 'chat') {
    chatStore.setChildContext(child)
  } else if (pickerMode.value === 'cold') {
    coldSelectedChild.value = child
  }
  pickerMode.value = null
}

function isPickerSelected(child) {
  if (pickerMode.value === 'chat') {
    if (!child) return !chatStore.currentChildContext
    const ctx = chatStore.currentChildContext
    return ctx && ctx.name === child.name && ctx.age === child.age
  }
  if (pickerMode.value === 'cold') {
    if (!child) return !coldSelectedChild.value
    return coldSelectedChild.value?.id === child.id
  }
  return false
}

function onInputFocus(e) {
  keyboardHeight.value = e.detail?.height || 0
}

function onInputBlur() {
  keyboardHeight.value = 0
}

async function onFavoriteInsight(insight) {
  const scenario = chatStore.currentScenario || ''
  const prefix = scenario
    ? `当孩子${scenario}的时候`
    : `当需要「${insight.goal}」的时候`
  const formattedContent = `${prefix}，我们可以和孩子说："${insight.content}"`
  try {
    await insightApi.save({
      messageId: chatStore.messages.find(m => m.role === 'ai' && m.content)?.id,
      content: formattedContent
    })
  } catch (e) {
    console.warn('[Chat] 收藏失败:', e)
  }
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
  background-image:
    radial-gradient(circle at 15% 10%, var(--deco-primary, rgba(255, 107, 91, 0.06)) 0%, transparent 50%),
    radial-gradient(circle at 85% 85%, var(--deco-secondary, rgba(245, 158, 75, 0.05)) 0%, transparent 50%),
    radial-gradient(circle at 50% 50%, var(--deco-accent, rgba(167, 139, 250, 0.03)) 0%, transparent 60%);
}

/* ── Header ── */
.chat-header {
  flex-shrink: 0;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-bottom: 2rpx solid var(--color-primary-200);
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
  font-size: var(--font-xl);
  font-weight: 700;
  color: var(--color-primary-dark);
  letter-spacing: 0.5rpx;
}

.header-actions {
  display: flex;
  align-items: center;
  width: 100%;
  gap: 12rpx;
}

.header-btn {
  font-size: 26rpx;
  color: var(--color-primary);
  background: none;
  border: none;
  padding: 8rpx 12rpx;
  white-space: nowrap;
  line-height: 1.5;
  border-radius: var(--radius-sm);
  transition: background 0.15s;
}

.header-btn:active {
  background: var(--color-primary-50);
}

.header-btn.new-chat {
  color: var(--text-tertiary);
}

.child-context-wrapper {
  display: flex;
  align-items: center;
  gap: 6rpx;
  font-size: 22rpx;
  color: var(--text-tertiary);
  position: relative;
}

.context-label { white-space: nowrap; }

.child-picker-trigger {
  background: var(--color-primary);
  color: #FFFFFF;
  padding: 8rpx 20rpx;
  border-radius: var(--radius-full);
  font-weight: 600;
  font-size: 22rpx;
  white-space: nowrap;
  display: flex;
  align-items: center;
  gap: 4rpx;
  max-width: 160rpx;
  transition: all 0.15s;
}

.trigger-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.child-picker-trigger:active {
  background: var(--color-primary-dark);
}

.arrow-down { font-size: 18rpx; }

/* ── Picker Overlay (bottom sheet) ── */
.picker-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  z-index: 200;
  display: flex;
  align-items: flex-end;
  animation: fadeIn 0.2s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.picker-sheet {
  width: 100%;
  background: #FFFFFF;
  border-radius: 32rpx 32rpx 0 0;
  padding: 32rpx 32rpx calc(32rpx + env(safe-area-inset-bottom));
  animation: slideUp 0.25s ease-out;
}

@keyframes slideUp {
  from { transform: translateY(100%); }
  to { transform: translateY(0); }
}

.picker-sheet-title {
  font-size: 30rpx;
  font-weight: 700;
  color: var(--text-primary);
  text-align: center;
  display: block;
  margin-bottom: 24rpx;
}

.picker-sheet-list {
  max-height: 480rpx;
}

.picker-sheet-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 16rpx;
  font-size: 28rpx;
  color: var(--text-primary);
  border-bottom: 1rpx solid var(--border-light);
  transition: background 0.15s;
}

.picker-sheet-item:active {
  background: var(--color-primary-50);
}

.picker-cancel {
  margin-top: 24rpx;
  padding: 24rpx;
  text-align: center;
  font-size: 28rpx;
  color: var(--text-tertiary);
  background: var(--bg);
  border-radius: var(--radius-full);
  transition: background 0.15s;
}

.picker-cancel:active {
  background: var(--border-light);
}

.check-mark {
  color: var(--color-primary);
  font-size: 24rpx;
  font-weight: 700;
}

/* ── Content ── */
.chat-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}

/* ── Cold Start ── */
.cold-start {
  padding: 48rpx 32rpx 64rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* ── Welcome Section ── */
.welcome-section {
  text-align: center;
  margin-bottom: 32rpx;
}

.welcome-icon {
  width: 128rpx;
  height: 128rpx;
  border-radius: 32rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24rpx;
  font-size: 64rpx;
  box-shadow: 0 8px 32px var(--deco-glow, rgba(255, 107, 91, 0.2)), 0 2px 8px var(--deco-glow-sm, rgba(255, 107, 91, 0.1));
  animation: breathe 3s ease-in-out infinite;
}

.welcome-title {
  font-size: var(--font-xl);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 10rpx;
  line-height: 1.4;
}

.welcome-sub {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  display: block;
  line-height: 1.6;
}

/* ── Cold Child Picker ── */
.cold-child-wrapper {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  margin-bottom: 44rpx;
}

.cold-trigger {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  gap: 10rpx;
  max-width: none;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-fun-50, #FFFCF0));
  color: var(--color-primary-dark);
  padding: 16rpx 32rpx;
  border-radius: var(--radius-full);
  font-size: 26rpx;
  font-weight: 600;
  border: 2rpx solid var(--color-fun-100, #FFF8D6);
  transition: all 0.15s ease;
  box-shadow: 0 2px 8px var(--deco-glow-sm, rgba(255, 107, 91, 0.08));
}

.cold-trigger:active {
  background: var(--color-primary-100);
  transform: scale(0.97);
}

.cold-trigger-label {
  font-size: 24rpx;
}

.cold-trigger-name {
  font-weight: 700;
}

.cold-trigger-arrow {
  font-size: 20rpx;
  opacity: 0.7;
}

/* ── Book Flip Section ── */
.book-section {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  margin-bottom: 24rpx;
  width: 100%;
}

/* Left/Right arrows */
.book-arrow {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: #FFFFFF;
  box-shadow: var(--shadow-sm);
  border: 2rpx solid var(--border-card);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all 0.15s ease;
}

.book-arrow text {
  font-size: 44rpx;
  color: var(--text-primary);
  font-weight: 300;
  line-height: 1;
  margin-top: -4rpx;
}

.book-arrow:active:not(.disabled) {
  background: var(--color-primary-50);
  border-color: var(--color-primary-200);
  transform: scale(0.92);
}

.book-arrow.disabled {
  opacity: 0.25;
  pointer-events: none;
}

/* Book Stage */
.book-stage {
  flex: 1;
  position: relative;
  perspective: 1000px;
  height: 340rpx;
  max-width: 560rpx;
}

/* The card page */
.book-page {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(155deg, #FFFCF8 0%, #FFFFFF 20%, #FFFBF7 100%);
  border-radius: var(--radius-lg);
  padding: 36rpx 32rpx 28rpx;
  box-shadow:
    0 12px 40px var(--deco-shadow-card, rgba(255, 107, 91, 0.12)),
    0 4px 12px var(--deco-shadow-base, rgba(28, 25, 23, 0.06)),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  border: 2rpx solid var(--border-card);
  display: flex;
  flex-direction: column;
  transform-origin: left center;
  transition: transform 0.24s cubic-bezier(0.22, 0.61, 0.36, 1),
              opacity 0.20s ease;
  z-index: 2;
  overflow: hidden;
}

.book-page.forward.folded {
  transform: rotateY(-82deg) scale(0.96);
  opacity: 0.3;
}

.book-page.backward.folded {
  transform: rotateY(82deg) scale(0.96);
  opacity: 0.3;
  transform-origin: right center;
}

/* Page curl decoration (top-right) */
.page-curl {
  position: absolute;
  top: 0;
  right: 0;
  width: 48rpx;
  height: 48rpx;
  background: linear-gradient(135deg, transparent 50%, rgba(28, 25, 23, 0.04) 50%, rgba(28, 25, 23, 0.06) 100%);
  border-radius: 0 var(--radius-lg) 0 0;
}

.bp-inner {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  position: relative;
  z-index: 1;
}

.bp-emoji {
  font-size: 80rpx;
  display: block;
  margin-bottom: 16rpx;
  filter: drop-shadow(0 2px 4px rgba(0,0,0,0.08));
}

.bp-title {
  font-size: var(--font-xl);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 8rpx;
}

.bp-desc {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  line-height: 1.5;
}

.bp-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  font-size: var(--font-xs);
  color: var(--color-secondary, #F59E4B);
  font-weight: 600;
  padding-top: 12rpx;
  border-top: 1rpx solid var(--color-primary-50);
  position: relative;
  z-index: 1;
}

.bp-hint-arrow {
  transition: transform 0.2s;
}

.book-page:active .bp-hint-arrow {
  transform: translateX(4rpx);
}

/* Page shadow — simulates the shadow cast by the page being turned */
.book-page-shadow {
  position: absolute;
  top: 8rpx;
  left: 8rpx;
  right: 8rpx;
  bottom: 8rpx;
  border-radius: var(--radius-lg);
  background: transparent;
  transition: box-shadow 0.24s ease;
  z-index: 1;
  pointer-events: none;
}

.book-page-shadow.flipping {
  box-shadow:
    12px 0 28px rgba(28, 25, 23, 0.08),
    4px 0 12px rgba(28, 25, 23, 0.04);
}

/* Book edge — simulates stacked pages on the right */
.book-edge {
  position: absolute;
  right: -3rpx;
  top: 12rpx;
  bottom: 12rpx;
  width: 8rpx;
  border-radius: 0 4rpx 4rpx 0;
  background: linear-gradient(to left,
    rgba(28, 25, 23, 0.05) 0%,
    rgba(28, 25, 23, 0.02) 50%,
    transparent 100%
  );
  z-index: 0;
  pointer-events: none;
}

/* ── Page Dots ── */
.book-dots {
  display: flex;
  gap: 14rpx;
  justify-content: center;
  margin-bottom: 4rpx;
}

.book-dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: var(--border);
  transition: all 0.3s ease;
}

.book-dot.active {
  background: var(--color-primary);
  box-shadow: 0 0 0 6rpx var(--deco-breathe, rgba(255, 107, 91, 0.22)), 0 2px 8px var(--deco-glow-sm, rgba(255, 107, 91, 0.15));
  transform: scale(1.15);
}

.book-dot.seen {
  background: var(--color-primary-200);
}

/* ── Page Counter ── */
.book-counter {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  margin-bottom: 36rpx;
  font-weight: 500;
}

/* ── Free Chat Entry ── */
.free-chat-entry {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  color: var(--color-primary);
  font-size: var(--font-md);
  padding: 24rpx 44rpx;
  background: linear-gradient(135deg, #FFFFFF, #FFFBF7);
  border-radius: var(--radius-full);
  font-weight: 600;
  border: 2rpx solid var(--color-secondary, #F59E4B);
  box-shadow: 0 2px 16px var(--deco-glow-sm, rgba(255, 107, 91, 0.08));
  transition: all 0.15s ease;
}

.free-chat-entry:active {
  background: var(--color-primary-50);
  transform: scale(0.97);
}

.free-chat-arrow {
  transition: transform 0.2s;
}

.free-chat-entry:active .free-chat-arrow {
  transform: translateX(4rpx);
}

/* ── 双卡片区域 ── */
.dual-cards {
  display: flex;
  gap: 20rpx;
  margin-top: 32rpx;
}

/* ── 育儿风格探索入口横幅 ── */
.assessment-banner {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-top: 24rpx;
  padding: 26rpx 28rpx;
  background: #FFFFFF;
  border-radius: var(--radius-lg);
  border: 1rpx solid var(--border-light);
  box-shadow: var(--shadow-sm);
  transition: all 0.15s;
}

.assessment-banner:active {
  background: var(--bg-warm, #FFFBF7);
  transform: scale(0.98);
}

.ab-icon {
  font-size: 44rpx;
  flex-shrink: 0;
}

.ab-texts {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.ab-title {
  font-size: 28rpx;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.4;
}

.ab-desc {
  font-size: 22rpx;
  color: var(--text-tertiary);
  line-height: 1.5;
}

.ab-arrow {
  font-size: 40rpx;
  color: var(--text-tertiary);
  flex-shrink: 0;
}

/* 种子用户招募横幅 */
.seed-banner {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-top: 24rpx;
  padding: 26rpx 28rpx;
  background: linear-gradient(135deg, #FFFBEB, #FFF7ED);
  border-radius: var(--radius-lg);
  border: 1rpx solid rgba(245, 158, 11, 0.2);
  box-shadow: var(--shadow-sm);
  transition: all 0.15s;
  position: relative;
}

.seed-banner:active {
  background: linear-gradient(135deg, #FFF7ED, #FFEDD5);
  transform: scale(0.98);
}

.sb-icon {
  font-size: 44rpx;
  flex-shrink: 0;
}

.sb-texts {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.sb-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #92400E;
  line-height: 1.4;
}

.sb-desc {
  font-size: 22rpx;
  color: #B45309;
  line-height: 1.5;
}

.sb-close {
  flex-shrink: 0;
  width: 44rpx;
  height: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sb-close text {
  font-size: 26rpx;
  color: #D97706;
}

.dual-card {
  flex: 1;
  min-width: 0;
  padding: 28rpx 24rpx;
  background: #FFFFFF;
  border-radius: var(--radius-lg);
  border: 1rpx solid var(--border-light);
  box-shadow: var(--shadow-sm);
  text-align: center;
  transition: all 0.15s;
}

.dual-card:active {
  background: var(--bg-warm, #FFFBF7);
  transform: scale(0.97);
}

.dual-card-icon {
  font-size: 40rpx;
  display: block;
  margin-bottom: 10rpx;
}

.dual-card-title {
  font-size: 26rpx;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 8rpx;
  line-height: 1.4;
}

.dual-card-desc {
  font-size: 22rpx;
  color: var(--text-tertiary);
  line-height: 1.6;
  display: block;
}

/* ── Chat Area ── */
.chat-area {
  padding: 32rpx;
}

/* ── Input Spacer ── */
.input-spacer {
  flex-shrink: 0;
}

/* ── Input Bar ── */
.chat-input-wrapper {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-top: 2rpx solid transparent;
  transform: translateY(100%);
  transition: transform 0.25s ease, border-color 0.2s;
  z-index: 100;
}

.chat-input-wrapper.visible {
  transform: translateY(0);
  border-top-color: var(--border-card);
}

.quota-hint {
  font-size: 22rpx;
  color: var(--color-warning, #f59e0b);
  margin-right: 12rpx;
  white-space: nowrap;
  align-self: center;
}

.chat-input-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 24rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
}

.chat-input {
  flex: 1;
  height: 76rpx;
  border: 2rpx solid var(--border-card);
  border-radius: var(--radius-full);
  padding: 0 28rpx;
  font-size: var(--font-base);
  background: var(--bg);
  outline: none;
  transition: border-color 0.2s, background 0.2s;
}

.chat-input:focus {
  border-color: var(--color-primary-light);
  background: #FFFFFF;
  box-shadow: 0 0 0 6rpx var(--deco-primary, rgba(255, 107, 91, 0.06));
}

.send-btn {
  padding: 16rpx 32rpx;
  border-radius: var(--radius-full);
  border: none;
  background: #DDD9D2;
  color: #FFFFFF;
  font-size: var(--font-base);
  font-weight: 700;
  flex-shrink: 0;
  transition: all 0.2s ease;
}

.send-btn.active {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  box-shadow: 0 6px 24px var(--deco-shadow, rgba(255, 107, 91, 0.35));
}

.send-btn.active:active {
  opacity: 0.85;
  transform: scale(0.96);
}

/* ── Stop Button ── */
.stop-btn {
  padding: 16rpx 32rpx;
  border-radius: var(--radius-full);
  border: none;
  background: linear-gradient(135deg, #E53E3E, #C53030);
  color: #FFFFFF;
  font-size: var(--font-base);
  font-weight: 700;
  flex-shrink: 0;
  box-shadow: 0 4px 16px rgba(229, 62, 62, 0.35);
  transition: all 0.2s ease;
  animation: pulseStop 1.8s ease-in-out infinite;
}

@keyframes pulseStop {
  0%, 100% { box-shadow: 0 4px 16px rgba(229, 62, 62, 0.35); }
  50% { box-shadow: 0 4px 24px rgba(229, 62, 62, 0.55); }
}

.stop-btn:active {
  opacity: 0.85;
  transform: scale(0.96);
}

/* ── Offline Banner ── */
.offline-banner {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 300;
  background: linear-gradient(135deg, #FC8181, #E53E3E);
  text-align: center;
  padding: 16rpx 32rpx 12rpx;
}

.offline-text {
  color: #FFFFFF;
  font-size: 24rpx;
  font-weight: 600;
}

/* ── Onboarding Overlay (全屏遮罩) ── */
.ob-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ob-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.55);
  /* backdrop-filter disabled for WeChat mini-program compatibility */
}

.ob-card {
  position: relative;
  width: 640rpx;
  background: #FFFFFF;
  border-radius: 32rpx;
  padding: 48rpx 36rpx 36rpx;
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.18);
  animation: obFadeIn 0.35s ease;
}

@keyframes obFadeIn {
  from { opacity: 0; transform: scale(0.92); }
  to { opacity: 1; transform: scale(1); }
}

.ob-close {
  position: absolute;
  top: 20rpx;
  right: 28rpx;
  font-size: 26rpx;
  color: var(--text-tertiary);
  z-index: 1;
  padding: 8rpx 12rpx;
}

.ob-swiper {
  height: 560rpx;
}

.ob-slide {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
  padding: 20rpx 16rpx;
}

.ob-icon {
  font-size: 96rpx;
  margin-bottom: 24rpx;
}

.ob-title {
  font-size: 34rpx;
  font-weight: 700;
  color: var(--text-primary);
  white-space: pre-line;
  line-height: 1.5;
  display: block;
  margin-bottom: 32rpx;
}

.ob-desc {
  font-size: var(--font-base);
  color: var(--text-secondary);
  white-space: pre-line;
  line-height: 1.6;
  display: block;
  margin-bottom: 16rpx;
}

.ob-hint-text {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  white-space: pre-line;
  line-height: 1.5;
  display: block;
}

.ob-features {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  align-items: flex-start;
}

.ob-feat {
  font-size: var(--font-base);
  color: var(--text-secondary);
  padding: 10rpx 24rpx;
  background: var(--color-primary-50);
  border-radius: var(--radius-full);
  line-height: 1.5;
}

.ob-child-form {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.ob-input {
  width: 100%;
  height: 76rpx;
  border: 2rpx solid var(--border-card);
  border-radius: var(--radius-md);
  padding: 0 24rpx;
  font-size: var(--font-base);
  background: var(--bg);
  box-sizing: border-box;
}

.ob-gender-row {
  display: flex;
  gap: 16rpx;
  justify-content: center;
}

.ob-gender-chip {
  padding: 14rpx 36rpx;
  border-radius: var(--radius-full);
  font-size: var(--font-base);
  background: var(--bg);
  border: 2rpx solid var(--border-card);
  color: var(--text-tertiary);
  transition: all 0.15s;
}

.ob-gender-chip.active {
  background: var(--color-primary-50);
  border-color: var(--color-primary);
  color: var(--color-primary-dark);
  font-weight: 600;
}

.ob-dots {
  display: flex;
  gap: 12rpx;
  justify-content: center;
  margin: 24rpx 0;
}

.ob-dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: var(--border);
  transition: all 0.3s;
}

.ob-dot.active {
  background: var(--color-primary);
  width: 28rpx;
  border-radius: 6rpx;
}

.ob-btn-row {
  display: flex;
  justify-content: center;
  padding-top: 8rpx;
}

.ob-skip-link {
  display: block;
  text-align: center;
  margin-top: 16rpx;
  font-size: var(--font-sm);
  color: var(--text-tertiary);
}

.ob-btn {
  padding: 20rpx 72rpx;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  border-radius: var(--radius-full);
  box-shadow: 0 6px 20px rgba(255, 107, 91, 0.35);
  transition: all 0.2s;
}

.ob-btn:active {
  transform: scale(0.96);
  opacity: 0.9;
}

.ob-btn text {
  color: #FFFFFF;
  font-size: 30rpx;
  font-weight: 700;
}

/* ── Message Actions ── */
.msg-actions {
  display: flex;
  justify-content: flex-start;
  padding: 0 0 24rpx 0;
}

.msg-action-btn {
  padding: 14rpx 28rpx;
  border-radius: var(--radius-full);
  border: 2rpx solid var(--border-card);
  background: var(--bg-card);
  color: var(--text-secondary);
  font-size: 24rpx;
  font-weight: 600;
  transition: all 0.15s ease;
}

.msg-action-btn:active {
  background: var(--color-primary-50);
  border-color: var(--color-primary-200);
}

.msg-action-btn.retry {
  border-color: #FC8181;
  color: #E53E3E;
  background: #FFF5F5;
}

.msg-action-btn.retry:active {
  background: #FED7D7;
}
</style>
