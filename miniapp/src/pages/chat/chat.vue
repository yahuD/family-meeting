<template>
  <view class="fm-chat-page">
    <view v-if="isOffline" class="fm-offline-banner" :style="{ paddingTop: statusBarHeight + 'px' }">
      <text class="fm-offline-text">当前网络不可用</text>
    </view>

    <view class="fm-chat-header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="fm-chat-header-bar">
        <text class="fm-header-title" v-if="!chatStore.isInChat">家晤</text>
        <view class="fm-header-actions" v-else>
          <button class="fm-header-back" @click="goHome" hover-class="none">
            <app-icon name="arrow-right" :size="28" color="#E8815A" />
            <text>返回</text>
          </button>
          <view class="fm-child-context-wrapper">
            <view class="fm-child-context-trigger" @click="toggleChildPicker">
              <app-icon name="user-doodle" :size="24" color="#FFFFFF" />
              <text v-if="chatStore.currentChildContext" class="fm-trigger-text">{{ chatStore.currentChildContext.name }}</text>
              <text v-else>通用</text>
              <text class="fm-arrow-down">▾</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <scroll-view class="fm-chat-content" scroll-y :scroll-into-view="scrollToId" :scroll-with-animation="true">
      <view v-if="!chatStore.isInChat" class="fm-cold-start">
        <!-- Welcome Section -->
        <view class="fm-welcome-section fm-fade-in">
          <view class="fm-welcome-icon-wrap">
            <app-icon name="sparkle" :size="64" color="#E8815A" />
          </view>
          <text class="fm-welcome-title">你好，我是你的亲子沟通顾问</text>
          <text class="fm-welcome-sub">有什么我可以帮你的吗？轻触下方卡片或直接输入 ↓</text>
        </view>

        <!-- Cold Child Picker -->
        <view class="fm-cold-child-wrapper fm-fade-in">
          <view class="fm-cold-trigger" @click="toggleColdChildPicker">
            <app-icon name="user-doodle" :size="28" color="#E8815A" />
            <text class="fm-cold-trigger-label">参考对象</text>
            <text v-if="coldSelectedChild" class="fm-cold-trigger-name">{{ coldSelectedChild.name }}（{{ coldSelectedChild.age }}岁）</text>
            <text v-else class="fm-cold-trigger-name">通用模式</text>
            <text class="fm-cold-trigger-arrow">▾</text>
          </view>
        </view>

        <!-- Book Flip Section -->
        <view class="fm-book-section fm-fade-in">
          <view class="fm-book-arrow fm-book-arrow-left" :class="{ disabled: currentCardIndex >= scenarioCards.length - 1 }" @tap="flipTo(1)">
            <app-icon name="chevron-right" :size="36" color="#C4A882" />
          </view>
          <view class="fm-book-stage" @touchstart="onTouchStart" @touchend="onTouchEnd">
            <view class="fm-book-page" :class="{ folded: isFolded, forward: flipForward, backward: !flipForward }" @tap="selectCurrentCard">
              <image class="fm-bp-img" :src="currentCard.img" mode="aspectFill" />
              <view class="fm-bp-hint">
                <app-icon name="chat-heart" :size="24" color="#E8815A" />
                <text>轻触开始对话</text>
                <app-icon name="arrow-right" :size="24" color="#E8815A" />
              </view>
            </view>
          </view>
          <view class="fm-book-arrow fm-book-arrow-right" :class="{ disabled: currentCardIndex === 0 }" @tap="flipTo(-1)">
            <app-icon name="chevron-right" :size="36" color="#C4A882" />
          </view>
        </view>

        <view class="fm-book-dots fm-fade-in">
          <view v-for="(card, i) in scenarioCards" :key="i" class="fm-book-dot" :class="{ active: i === currentCardIndex, seen: i < currentCardIndex }" @tap="jumpToCard(i)" />
        </view>
        <text class="fm-book-counter fm-fade-in">{{ currentCardIndex + 1 }} / {{ scenarioCards.length }}</text>

        <!-- 隐藏预加载池：视图层提前下载 8 张场景插画，翻页零延迟（image 的 preload 属性为 Skyline 特有，WebView 下无效） -->
        <view class="fm-bp-preload">
          <image v-for="card in scenarioCards" :key="card.id" :src="card.img" mode="scaleToFill" />
        </view>

        <!-- Free Chat Entry -->
        <view class="fm-free-chat-entry fm-fade-in" @click="onFreeChat">
          <app-icon name="pencil-doodle" :size="28" color="#E8815A" />
          <text>直接说说我的困扰</text>
          <app-icon name="arrow-right" :size="24" color="#E8815A" />
        </view>

        <!-- Assessment Banner -->
        <view class="fm-assessment-banner fm-fade-in" @click="goToAssessment">
          <view class="fm-ab-icon-wrap">
            <app-icon name="compass" :size="40" color="#E8815A" />
          </view>
          <view class="fm-ab-texts">
            <text class="fm-ab-title">{{ assessmentLabel ? `我的育儿风格：${assessmentLabel}` : '2 分钟测一测你的育儿风格' }}</text>
            <text class="fm-ab-desc">{{ assessmentLabel ? '点击回顾结果与沟通建议' : '让 AI 的建议更懂你' }}</text>
          </view>
          <app-icon name="chevron-right" :size="28" color="#C4A882" />
        </view>

        <!-- Seed Banner -->
        <view class="fm-seed-banner fm-fade-in" v-if="showSeedBanner" @click="goToSeedRecruit">
          <view class="fm-seed-icon-wrap">
            <app-icon name="sparkle" :size="36" color="#D49A4F" />
          </view>
          <view class="fm-seed-texts">
            <text class="fm-seed-title">成为种子用户，解锁无限对话</text>
            <text class="fm-seed-desc">限时招募中 →</text>
          </view>
          <view class="fm-seed-close" @click.stop="dismissSeedBanner">
            <text>✕</text>
          </view>
        </view>

        <!-- Dual Cards -->
        <view class="fm-dual-cards fm-fade-in">
          <view class="fm-dual-card">
            <view class="fm-dual-card-icon">
              <app-icon name="moment-flower" :size="36" color="#7EB8A0" />
            </view>
            <text class="fm-dual-card-headline">你留下的，都会被看见</text>
            <text class="fm-dual-card-desc">每次对话与记录，都在帮你把模糊的焦虑，变成清晰的答案。</text>
          </view>
          <view class="fm-dual-card" @click="goToWeeklyReports">
            <view class="fm-dual-card-icon">
              <app-icon name="report-book" :size="36" color="#7EB8A0" />
            </view>
            <text class="fm-dual-card-headline">每周日，成长自动归档</text>
            <text class="fm-dual-card-desc">一周记录 2 次以上，自动生成专属周报，把散落的日常串成清晰的成长脉络。</text>
          </view>
        </view>
      </view>

      <view v-else class="fm-chat-area" id="chat-messages">
        <message-bubble v-for="msg in chatStore.messages" :key="msg.id" :message="msg" :id="'msg-' + msg.id" @favorite="onFavoriteInsight" @copy="onCopyScript" @refClick="onRefClick" />
        <view v-if="lastAiMsg && !lastAiMsg.isStreaming" class="fm-msg-actions fm-fade-in">
          <button v-if="lastAiMsg.isError" class="fm-msg-action-btn retry" @click="chatStore.retryMessage(lastAiMsg.messageId || lastAiMsg.id)" hover-class="none">重试发送</button>
          <button v-else class="fm-msg-action-btn" @click="chatStore.regenerateLast()" hover-class="none">重新生成</button>
        </view>
      </view>

      <view id="chat-bottom" style="height: 16rpx;"></view>
    </scroll-view>

    <view v-if="chatStore.isInChat" class="fm-input-spacer" :style="{ height: inputBarHeight + 'px' }" />

    <view class="fm-chat-input-wrapper" :class="{ visible: chatStore.isInChat && appStore.aiChatEnabled }" :style="{ bottom: keyboardHeight + 'px' }">
      <view class="fm-chat-input-bar">
        <view class="fm-input-mode-toggle" :class="{ disabled: chatStore.isLoading }" @click="toggleInputMode">
          <app-icon :name="inputMode === 'voice' ? 'pencil-doodle' : 'mic-doodle'" :size="28" :color="inputMode === 'voice' ? '#E8815A' : '#C4A882'" />
        </view>
        <text class="fm-quota-hint" v-if="chatStore.isInChat && quotaRemaining <= 3 && quotaRemaining >= 0">剩余{{ quotaRemaining }}次</text>
        <input v-if="inputMode === 'text'" class="fm-chat-input" v-model="inputText" type="text" placeholder="输入你的困扰..." confirm-type="send" :disabled="chatStore.isLoading" @confirm="onSend" :adjust-position="false" @focus="onInputFocus" @blur="onInputBlur" />
        <view
          v-if="inputMode === 'voice'"
          class="fm-voice-hold-btn"
          :class="{ recording: isRecording, 'cancel-zone': isCancelZone, disabled: chatStore.isLoading }"
          @touchstart="startVoiceInput"
          @touchend="stopVoiceInput"
          @touchcancel="cancelVoiceInput"
          @touchmove="handleVoiceTouchMove"
        >
          <text class="fm-voice-hold-text">
            {{ isCancelZone ? '松开 取消' : (isRecording ? '松开 发送' : '按住 说话') }}
          </text>
        </view>
        <button v-if="chatStore.isLoading" class="fm-stop-btn" @click="chatStore.abortStream()" hover-class="none">停止</button>
        <button v-else-if="inputMode === 'text'" class="fm-send-btn" :class="{ active: inputText.trim() }" :disabled="!inputText.trim()" @click="onSend" hover-class="none">发送</button>
      </view>
    </view>

    <!-- Onboarding -->
    <view v-if="showOnboarding" class="fm-ob-overlay" @click.stop="() => {}">
      <view class="fm-ob-mask" />
      <view class="fm-ob-card">
        <text class="fm-ob-close" @click="skipOnboarding">跳过</text>
        <swiper class="fm-ob-swiper" :current="onboardingStep" @change="onOnboardingChange" :indicator-dots="false" :touchable="true">
          <swiper-item>
            <view class="fm-ob-slide">
              <view class="fm-ob-icon-wrap">
                <app-icon name="chat-bubble-doodle" :size="56" color="#E8815A" />
              </view>
              <text class="fm-ob-title">你好，我是你的\nAI 亲子沟通教练</text>
              <view class="fm-ob-features">
                <text class="fm-ob-feat">分析孩子的情绪和行为</text>
                <text class="fm-ob-feat">给出分步骤的沟通话术</text>
                <text class="fm-ob-feat">提醒常见的育儿误区</text>
                <text class="fm-ob-feat">越来越了解你的家庭情况</text>
              </view>
            </view>
          </swiper-item>
          <swiper-item>
            <view class="fm-ob-slide">
              <view class="fm-ob-icon-wrap">
                <app-icon name="user-doodle" :size="56" color="#E8815A" />
              </view>
              <text class="fm-ob-title">设置孩子年龄\n我会给出更匹配的建议</text>
              <view class="fm-ob-child-form">
                <input class="fm-ob-input" v-model="obChildName" placeholder="孩子昵称（选填）" @click.stop />
                <input class="fm-ob-input" v-model="obChildAge" type="number" placeholder="年龄" @click.stop />
                <view class="fm-ob-gender-row">
                  <view class="fm-ob-gender-chip" :class="{ active: obChildGender === 'boy' }" @click="obChildGender = 'boy'">男孩</view>
                  <view class="fm-ob-gender-chip" :class="{ active: obChildGender === 'girl' }" @click="obChildGender = 'girl'">女孩</view>
                </view>
              </view>
            </view>
          </swiper-item>
          <swiper-item>
            <view class="fm-ob-slide">
              <view class="fm-ob-icon-wrap">
                <app-icon name="compass" :size="56" color="#E8815A" />
              </view>
              <text class="fm-ob-title">2 分钟\n了解你的育儿风格</text>
              <text class="fm-ob-desc">回答 12 个日常小场景，\n让我的建议更贴合你的沟通习惯</text>
              <text class="fm-ob-hint-text">凭第一感觉选择，没有对错之分</text>
            </view>
          </swiper-item>
          <swiper-item>
            <view class="fm-ob-slide">
              <view class="fm-ob-icon-wrap">
                <app-icon name="check-circle" :size="56" color="#E8815A" />
              </view>
              <text class="fm-ob-title">准备好了吗？</text>
              <text class="fm-ob-desc">试试告诉我你的困扰，\n或者点击下方卡片选择常见场景</text>
              <text class="fm-ob-hint-text">不用担心问得不好——\n你越具体，我能帮得越到位</text>
            </view>
          </swiper-item>
        </swiper>
        <view class="fm-ob-dots">
          <view v-for="s in 4" :key="s" class="fm-ob-dot" :class="{ active: onboardingStep === s - 1 }" />
        </view>
        <view class="fm-ob-btn-row">
          <view class="fm-btn-primary fm-ob-btn" @click="onboardingNext"><text>{{ obBtnText }}</text></view>
        </view>
        <text v-if="onboardingStep === 2" class="fm-ob-skip-link" @click="onboardingStep = 3">稍后再说</text>
      </view>
    </view>

    <!-- Picker Sheet -->
    <view v-if="showPicker" class="fm-picker-overlay" @click="closePicker">
      <view class="fm-picker-sheet" @click.stop>
        <text class="fm-picker-sheet-title">选择参考对象</text>
        <scroll-view class="fm-picker-sheet-list" scroll-y>
          <view v-for="child in userStore.children" :key="child.id" class="fm-picker-sheet-item" @click="handlePickerSelect(child)">
            <text>{{ child.avatar }} {{ child.name }}（{{ child.age }}岁）</text>
            <text v-if="isPickerSelected(child)" class="fm-check-mark">✓</text>
          </view>
          <view class="fm-picker-sheet-item" @click="handlePickerSelect(null)">
            <text>通用模式</text>
            <text v-if="isPickerSelected(null)" class="fm-check-mark">✓</text>
          </view>
        </scroll-view>
        <view class="fm-picker-cancel" @click="closePicker">取消</view>
      </view>
    </view>

    <!-- Voice Recording Overlay -->
    <view v-if="isRecording" class="fm-voice-overlay">
      <view class="fm-voice-overlay-mask" />
      <view class="fm-voice-overlay-content" :class="{ 'cancel-state': isCancelZone }">
        <!-- Waveform animation -->
        <view class="fm-voice-wave-container">
          <view class="fm-voice-wave-bar" v-for="i in 7" :key="i" :style="{ animationDelay: (i * 0.12) + 's' }" />
        </view>
        <!-- Mic icon -->
        <view class="fm-voice-mic-icon">
          <app-icon name="mic-doodle" :size="52" :color="isCancelZone ? '#D97676' : '#E8815A'" />
        </view>
        <text class="fm-voice-overlay-tip">{{ isCancelZone ? '松开 取消' : '松开 发送' }}</text>
        <text class="fm-voice-overlay-hint">上滑可取消发送</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted } from 'vue'
import { onHide, onShow, onLoad, onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { captureSourceChannel } from '@/utils/source-channel'
import { useChatStore } from '@/store/chat'
import { useUserStore } from '@/store/user'
import { useAppStore } from '@/store/app'
import { addChild } from '@/api/profile'
import { getLatestAssessment } from '@/api/assessment'
import recruitmentApi from '@/api/recruitment'
import shareApi from '@/api/share'
import MessageBubble from '@/components/message-bubble/message-bubble.vue'
import AppIcon from '@/components/app-icon/app-icon.vue'
import insightApi from '@/api/insight'

const chatStore = useChatStore()
const userStore = useUserStore()
const appStore = useAppStore()

const inputText = ref('')
const scrollToId = ref('')
const pickerMode = ref(null)
const showPicker = computed(() => pickerMode.value !== null)
const coldSelectedChild = ref(null)
const statusBarHeight = ref(0)
const inputBarHeight = ref(108)
const keyboardHeight = ref(0)
const quotaRemaining = ref(99)
const isOffline = ref(false)

// Voice input state
const inputMode = ref('text')       // 'text' | 'voice'
const isRecording = ref(false)      // 是否正在录音
const isCancelZone = ref(false)     // 手指是否滑到取消区域
const voiceStartY = ref(0)          // 录音起始 Y 坐标
let voiceManager = null             // 微信同声传译插件实例
let voiceInitFailed = false         // 插件初始化是否失败

const showOnboarding = ref(false)
const onboardingStep = ref(0)
const obChildName = ref('')
const obChildAge = ref('')
const obChildGender = ref('')

async function checkOnboarding() {
  console.log('[Onboarding] checkOnboarding 开始 — token:', !!userStore.token, 'userId:', userStore.userInfo?.id, 'children:', userStore.children?.length, 'flag:', uni.getStorageSync('onboarding_completed'))

  // 1. 已有孩子数据（缓存或 login 中的 fetchProfile 已返回），直接跳过引导
  if (userStore.children && userStore.children.length > 0) {
    console.log('[Onboarding] ✅ step1: children 已存在，跳过引导')
    uni.setStorageSync('onboarding_completed', true)
    showOnboarding.value = false
    return
  }

  // 2. 之前已完成过引导，跳过
  try {
    if (uni.getStorageSync('onboarding_completed')) {
      console.log('[Onboarding] ✅ step2: onboarding_completed 标记存在，跳过引导')
      showOnboarding.value = false
      return
    }
  } catch (_) {}

  // 3. 孩子数据未加载，等待 fetchProfile 返回
  try {
    console.log('[Onboarding] step3: 开始 fetchProfile...')
    await userStore.fetchProfile()
    console.log('[Onboarding] step3: fetchProfile 完成 — children:', userStore.children?.length, 'userId:', userStore.userInfo?.id)
    if (userStore.children && userStore.children.length > 0) {
      console.log('[Onboarding] ✅ step3: fetchProfile 返回了 children，跳过引导')
      uni.setStorageSync('onboarding_completed', true)
      showOnboarding.value = false
      return
    }
  } catch (e) {
    console.warn('[Onboarding] step3 catch:', e)
  }

  // 4. 已登录用户（有 userId）不应再看引导
  if (userStore.userInfo && userStore.userInfo.id) {
    console.log('[Onboarding] ✅ step4: 已登录用户(userId=' + userStore.userInfo.id + ')，跳过引导')
    uni.setStorageSync('onboarding_completed', true)
    showOnboarding.value = false
    return
  }

  // 5. 真正的新用户：显示引导
  console.log('[Onboarding] ⚠️ step5: 新用户，显示引导')
  showOnboarding.value = true
}
function onOnboardingChange(e) { onboardingStep.value = e.detail.current }
const obBtnText = computed(() => { if (onboardingStep.value === 2) return '去测一测'; if (onboardingStep.value === 3) return '开始对话'; return '下一步' })
async function onboardingNext() {
  if (onboardingStep.value === 1) {
    const ageVal = obChildAge.value ? obChildAge.value.trim() : ''
    if (!ageVal) { uni.showToast({ title: '请填写孩子年龄', icon: 'none' }); return }
    const ageNum = parseInt(ageVal, 10)
    if (isNaN(ageNum) || ageNum < 1 || ageNum > 18 || String(ageNum) !== ageVal) { uni.showToast({ title: '请填写正确的年龄（1-18岁）', icon: 'none' }); return }
    try { await addChild({ name: obChildName.value || '我的孩子', age: ageNum, gender: obChildGender.value || 'boy' }); await userStore.fetchProfile(); uni.showToast({ title: '孩子信息已保存', icon: 'success' }) } catch (e) { uni.showToast({ title: '保存失败，请稍后重试', icon: 'none' }); return }
  }
  if (onboardingStep.value === 2) { finishOnboarding(); uni.navigateTo({ url: '/subpackages/assessment/assessment?from=onboarding' }); return }
  if (onboardingStep.value < 3) onboardingStep.value++; else finishOnboarding()
}
function skipOnboarding() { finishOnboarding() }
function finishOnboarding() { showOnboarding.value = false; uni.setStorageSync('onboarding_completed', true) }

const assessmentLabel = ref('')
const showSeedBanner = ref(false)
function goToAssessment() { if (assessmentLabel.value) uni.navigateTo({ url: '/subpackages/assessment/result' }); else uni.navigateTo({ url: '/subpackages/assessment/assessment' }) }
function goToSeedRecruit() { uni.navigateTo({ url: '/subpackages/profile/seed-recruitment' }) }
function dismissSeedBanner() { showSeedBanner.value = false; uni.setStorageSync('seed_banner_closed_at', Date.now()) }
function checkSeedBanner() {
  try { recruitmentApi.getSeedStatus().then(res => { if (res && res.data && res.data.seedStatus) { showSeedBanner.value = false; return }; const closedAt = uni.getStorageSync('seed_banner_closed_at'); if (closedAt && Date.now() - closedAt < 7 * 24 * 3600 * 1000) { showSeedBanner.value = false; return }; showSeedBanner.value = true }).catch(() => { const closedAt = uni.getStorageSync('seed_banner_closed_at'); if (!closedAt || Date.now() - closedAt >= 7 * 24 * 3600 * 1000) showSeedBanner.value = true }) } catch (_) {}
}
async function refreshAssessmentStatus() { try { const cached = uni.getStorageSync('assessment_primary_label'); if (cached) { assessmentLabel.value = cached; return } } catch (_) {} try { const res = await getLatestAssessment(); if (res && res.data && res.data.primaryLabel) { assessmentLabel.value = res.data.primaryLabel; uni.setStorageSync('assessment_primary_label', res.data.primaryLabel) } } catch (_) {} }
function consumePendingStyleChat() { let pending = ''; try { pending = uni.getStorageSync('pending_style_chat') } catch (_) {} if (!pending) return; uni.removeStorageSync('pending_style_chat'); let styleLabel = ''; try { styleLabel = JSON.parse(pending).styleLabel || '' } catch (_) {} if (!styleLabel || !appStore.aiChatEnabled) return; const message = `我刚完成了育儿风格探索，主导风格是「${styleLabel}」。请结合我的风格，聊聊日常沟通中我可以怎么发挥优势、需要注意什么。`; chatStore.setChildContext(coldSelectedChild.value); chatStore.startNewChat('育儿风格探索', message, coldSelectedChild.value, null) }

const lastAiMsg = computed(() => { const msgs = chatStore.messages; if (msgs.length === 0) return null; const last = msgs[msgs.length - 1]; if (last.role === 'ai') return last; if (msgs.length >= 2) { const prev = msgs[msgs.length - 2]; if (prev.role === 'ai') return prev }; return null })

const currentCardIndex = ref(0)
const isFlipping = ref(false)
const isFolded = ref(false)
const flipForward = ref(true)
const touchStartX = ref(0)
const touchStartY = ref(0)
// 场景卡插画托管于 Nginx 站点根目录 /static/（与分享图 family-meeting.png 同通道），文件名按卡片 id 编号
const scenarioImgBase = `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting`
const scenarioCards = ref([
  { id: 1, title: '孩子不听话', img: `${scenarioImgBase}/scenario-01.jpg` },
  { id: 2, title: '情绪爆发', img: `${scenarioImgBase}/scenario-02.jpg` },
  { id: 3, title: '手机/游戏沉迷', img: `${scenarioImgBase}/scenario-03.jpg` },
  { id: 4, title: '学习动力不足', img: `${scenarioImgBase}/scenario-04.jpg` },
  { id: 5, title: '兄弟姐妹冲突', img: `${scenarioImgBase}/scenario-05.jpg` },
  { id: 6, title: '睡眠问题', img: `${scenarioImgBase}/scenario-06.jpg` },
  { id: 7, title: '社交困难', img: `${scenarioImgBase}/scenario-07.jpg` },
  { id: 8, title: '撒谎问题', img: `${scenarioImgBase}/scenario-08.jpg` }
])
const currentCard = computed(() => scenarioCards.value[currentCardIndex.value])
function onTouchStart(e) { touchStartX.value = e.touches[0].clientX; touchStartY.value = e.touches[0].clientY }
function onTouchEnd(e) { if (isFlipping.value) return; const dx = e.changedTouches[0].clientX - touchStartX.value; const dy = e.changedTouches[0].clientY - touchStartY.value; if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > 40) flipTo(dx < 0 ? 1 : -1) }
function flipTo(direction) { if (isFlipping.value) return; const newIndex = currentCardIndex.value + direction; if (newIndex < 0 || newIndex >= scenarioCards.value.length) return; flipForward.value = direction > 0; isFlipping.value = true; isFolded.value = true; setTimeout(() => { currentCardIndex.value = newIndex; isFolded.value = false; setTimeout(() => { isFlipping.value = false }, 280) }, 240) }
function jumpToCard(index) { if (isFlipping.value || index === currentCardIndex.value) return; const direction = index > currentCardIndex.value ? 1 : -1; flipTo(direction); if (Math.abs(index - currentCardIndex.value) > 1) { const remaining = index - (currentCardIndex.value + direction); if (remaining !== 0) setTimeout(() => { jumpToCard(index) }, 550) } }
function selectCurrentCard() { if (isFlipping.value) return; onScenarioSelect(currentCard.value) }

onMounted(() => { if (!userStore.isInitialized) userStore.restoreFromStorage(); coldSelectedChild.value = userStore.children[0] || null; checkOnboarding(); fetchQuota(); refreshAssessmentStatus(); checkSeedBanner(); const sysInfo = uni.getSystemInfoSync(); statusBarHeight.value = sysInfo.statusBarHeight || 20; uni.getNetworkType({ success: (res) => { isOffline.value = !res.networkType || res.networkType === 'none' } }); uni.onNetworkStatusChange((res) => { isOffline.value = !res.isConnected }) })
watch(() => userStore.children, (newChildren) => {
    if (!coldSelectedChild.value && newChildren && newChildren.length > 0) coldSelectedChild.value = newChildren[0]
    if (!newChildren || newChildren.length === 0) coldSelectedChild.value = null
    // 兜底：children 数据到达时自动关闭引导页
    if (showOnboarding.value && newChildren && newChildren.length > 0) {
      console.log('[Onboarding] watch: children 已到达，自动关闭引导')
      showOnboarding.value = false
      uni.setStorageSync('onboarding_completed', true)
    }
  }, { immediate: false })
watch(() => chatStore.isLoading, (loading, prevLoading) => { if (prevLoading && !loading) setTimeout(() => fetchQuota(), 500) })
onHide(() => { if (chatStore.isInChat) { chatStore.clearMessages(); uni.showTabBar({ animation: false }) } })
onLoad((options) => captureSourceChannel(options))
onShow((options) => { captureSourceChannel(options); fetchQuota(); try { const cached = uni.getStorageSync('assessment_primary_label'); if (cached) assessmentLabel.value = cached } catch (_) {}; consumePendingStyleChat() })
onShareAppMessage(() => ({ title: '每日家晤，让爱清晰', path: '/pages/chat/chat', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting.png` }))
onShareTimeline(() => ({ title: '每日家晤，让爱清晰', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting.png` }))
watch(() => chatStore.isInChat, (inChat) => { nextTick(() => { if (inChat) uni.hideTabBar({ animation: false }); else uni.showTabBar({ animation: false }) }) })
watch(() => chatStore.messages.length, () => { nextTick(() => { scrollToId.value = 'chat-bottom'; nextTick(() => { scrollToId.value = '' }) }) })
watch(() => { const msgs = chatStore.messages; if (msgs.length > 0) { const last = msgs[msgs.length - 1]; return last.content?.length || 0 }; return 0 }, () => { nextTick(() => { scrollToId.value = 'chat-bottom'; nextTick(() => { scrollToId.value = '' }) }) })

function onScenarioSelect(card) { const promptTexts = { '孩子不听话': '我的孩子最近总是我说什么都不听，怎么办？', '情绪爆发': '孩子最近情绪很不稳定，稍微不顺心就大哭大闹...', '手机/游戏沉迷': '孩子一回家就抱着手机，怎么沟通比较好？', '学习动力不足': '孩子对学习完全提不起兴趣，每天作业都拖到很晚...', '兄弟姐妹冲突': '家里两个孩子总是因为小事争吵，我该怎么处理？', '睡眠问题': '孩子每天晚上都要折腾很久才肯睡觉...', '社交困难': '孩子不太敢和其他小朋友玩...', '撒谎问题': '发现孩子最近总是撒谎，我不知道该怎么处理...' }; const message = promptTexts[card.title] || `关于${card.title}的问题，我想请教一下...`; chatStore.setChildContext(coldSelectedChild.value); chatStore.startNewChat(card.title, message, coldSelectedChild.value, card.id); inputText.value = ''; pickerMode.value = null }
function onFreeChat() { chatStore.setChildContext(coldSelectedChild.value); chatStore.startFreeChat(); inputText.value = ''; if (coldSelectedChild.value) chatStore.setChildContext(coldSelectedChild.value) }
function onSend() { const text = inputText.value.trim(); if (!text || chatStore.isLoading) return; chatStore.sendMessage(text); inputText.value = ''; setTimeout(() => fetchQuota(), 1000) }
async function fetchQuota() { try { const res = await shareApi.getShareStatus(); if (res && res.data) quotaRemaining.value = res.data.remaining } catch (e) {} }
function goHome() { chatStore.clearMessages(); pickerMode.value = null; coldSelectedChild.value = userStore.children[0] || null; uni.showTabBar({ animation: false }) }
function goToWeeklyReports() { uni.navigateTo({ url: '/subpackages/profile/weekly-reports' }) }
function toggleChildPicker() { pickerMode.value = pickerMode.value === 'chat' ? null : 'chat' }
function toggleColdChildPicker() { pickerMode.value = pickerMode.value === 'cold' ? null : 'cold' }
function closePicker() { pickerMode.value = null }
function handlePickerSelect(child) { if (pickerMode.value === 'chat') chatStore.setChildContext(child); else if (pickerMode.value === 'cold') coldSelectedChild.value = child; pickerMode.value = null }
function isPickerSelected(child) { if (pickerMode.value === 'chat') { if (!child) return !chatStore.currentChildContext; const ctx = chatStore.currentChildContext; return ctx && ctx.name === child.name && ctx.age === child.age }; if (pickerMode.value === 'cold') { if (!child) return !coldSelectedChild.value; return coldSelectedChild.value?.id === child.id }; return false }
function onInputFocus(e) { if (inputMode.value === 'voice') return; keyboardHeight.value = e.detail?.height || 0 }
function onInputBlur() { keyboardHeight.value = 0 }

// ── Voice Input ──
function toggleInputMode() {
  if (chatStore.isLoading) return
  if (inputMode.value === 'text') {
    // #ifdef MP-WEIXIN
    if (voiceInitFailed) {
      uni.showToast({ title: '语音功能暂不可用，请使用文字输入', icon: 'none', duration: 2000 })
      return
    }
    initVoiceRecognizer()
    // 切换语音模式时立即请求录音权限，避免按住说话时才弹出权限弹窗
    wx.authorize({ scope: 'scope.record' })
      .then(() => {
        inputMode.value = 'voice'
      })
      .catch(() => {
        // 用户拒绝授权，保持文字输入模式
        uni.showToast({ title: '需要录音权限才能使用语音输入', icon: 'none', duration: 2000 })
      })
    // #endif
  } else {
    inputMode.value = 'text'
  }
}

function initVoiceRecognizer() {
  // #ifdef MP-WEIXIN
  if (voiceManager || voiceInitFailed) return
  try {
    const plugin = requirePlugin("WechatSI")
    voiceManager = plugin.getRecordRecognitionManager()

    voiceManager.onStart = (res) => {
      console.log("[语音识别] 开始录音:", res.msg)
    }

    voiceManager.onRecognize = (res) => {
      console.log("[语音识别] 实时结果:", res.result)
    }

    voiceManager.onStop = (res) => {
      console.log("[语音识别] 最终结果:", res.result)
      isRecording.value = false
      const text = res.result || ''
      if (text.trim() && !isCancelZone.value) {
        inputText.value = text.trim()
        onSend()
      }
      isCancelZone.value = false
    }

    voiceManager.onError = (res) => {
      console.error("[语音识别] 错误:", res.msg)
      isRecording.value = false
      isCancelZone.value = false

      const isServerError = res.msg && res.msg.includes("server failed")
      const isDevTools = res.msg && res.msg.includes("create session message")

      if (isServerError || isDevTools) {
        uni.showModal({
          title: "提示",
          content: "语音识别功能需要在真机上使用，开发者工具暂不支持。请在真机预览时再试。",
          showCancel: false,
          confirmText: "知道了",
          success: () => {
            inputMode.value = 'text'
          }
        })
      } else {
        uni.showToast({
          title: res.msg || '语音识别失败，请重试',
          icon: 'none',
          duration: 2000
        })
      }
    }
  } catch (e) {
    console.error("[语音识别] 插件初始化失败:", e)
    voiceInitFailed = true
    uni.showToast({ title: '语音功能暂不可用', icon: 'none' })
  }
  // #endif
}

function startVoiceInput(e) {
  // #ifdef MP-WEIXIN
  if (chatStore.isLoading || isRecording.value) return
  if (voiceInitFailed) {
    uni.showToast({ title: '语音功能暂不可用，请使用文字输入', icon: 'none', duration: 2000 })
    return
  }
  initVoiceRecognizer()
  if (!voiceManager) {
    isRecording.value = false
    return
  }

  isRecording.value = true
  isCancelZone.value = false
  voiceStartY.value = e.touches[0].clientY

  // 触觉反馈
  wx.vibrateShort({ type: 'medium' })

  voiceManager.start({
    lang: 'zh_CN',
    duration: 60000, // 最长 60 秒
  })
  // #endif
}

function stopVoiceInput() {
  // #ifdef MP-WEIXIN
  if (!voiceManager || !isRecording.value) return

  if (isCancelZone.value) {
    // 取消发送
    voiceManager.stop()
    isRecording.value = false
    isCancelZone.value = false
    uni.showToast({ title: '已取消', icon: 'none', duration: 1000 })
  } else {
    voiceManager.stop()
  }
  // #endif
}

function cancelVoiceInput() {
  // #ifdef MP-WEIXIN
  if (!voiceManager || !isRecording.value) return
  voiceManager.stop()
  isRecording.value = false
  isCancelZone.value = false
  // #endif
}

function handleVoiceTouchMove(e) {
  if (!isRecording.value) return
  const moveY = e.touches[0].clientY
  const diffY = voiceStartY.value - moveY
  // 上滑超过 40px 进入取消区域（与微信原生语音消息 UX 一致）
  isCancelZone.value = diffY > 40
}
async function onFavoriteInsight(insight) { const scenario = chatStore.currentScenario || ''; const prefix = scenario ? `当孩子${scenario}的时候` : `当需要「${insight.goal}」的时候`; const formattedContent = `${prefix}，我们可以和孩子说："${insight.content}"`; try { await insightApi.save({ messageId: chatStore.messages.find(m => m.role === 'ai' && m.content)?.id, content: formattedContent }) } catch (e) { console.warn('[Chat] 收藏失败:', e) } }
function onCopyScript(text) { uni.setClipboardData({ data: text, success: () => { uni.showToast({ title: '已复制', icon: 'success', duration: 1500 }) } }) }
function onRefClick(seg) { if (!seg) return; uni.switchTab({ url: '/pages/moment/moment' }); uni.showToast({ title: '查看「一刻」中的这条观察记录', icon: 'none', duration: 1500 }) }
</script>

<style lang="scss" scoped>
.fm-chat-page { display: flex; flex-direction: column; height: 100vh; background: $fm-paper; }

// ── Header ──
.fm-chat-header { flex-shrink: 0; background: $fm-card; border-bottom: 1.5rpx dashed rgba(196, 168, 130, 0.3); }
.fm-chat-header-bar { display: flex; align-items: center; justify-content: center; height: 88rpx; padding: 0 16rpx; position: relative; }
.fm-header-title { font-size: var(--fm-font-xl); font-weight: 700; color: $fm-ink; letter-spacing: var(--fm-tracking-tight); }
.fm-header-actions { display: flex; align-items: center; width: 100%; gap: 12rpx; }
.fm-header-back {
  display: flex; align-items: center; gap: 4rpx;
  font-size: 26rpx; color: $fm-peach; background: none; border: none; padding: 8rpx 12rpx;
  white-space: nowrap; line-height: 1.5; border-radius: var(--fm-radius-badge);
  transition: background 0.15s; &:active { background: $fm-peach-soft; }
}
.fm-child-context-wrapper { display: flex; align-items: center; gap: 6rpx; font-size: 22rpx; color: $fm-pencil; position: relative; }
.fm-child-context-trigger {
  display: flex; align-items: center; gap: 6rpx;
  background: $fm-peach; color: #ffffff; padding: 6rpx 16rpx 6rpx 12rpx;
  border-radius: var(--fm-radius-btn); font-weight: 600; font-size: 22rpx;
  white-space: nowrap; box-shadow: var(--fm-shadow-xs);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  &:active { background: $fm-peach-deep; transform: translate(1rpx, 2rpx); }
}
.fm-trigger-text { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 120rpx; }
.fm-arrow-down { font-size: 18rpx; }

// ── Picker Sheet ──
.fm-picker-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: var(--fm-overlay); z-index: 200; display: flex; align-items: flex-end; animation: fmFadeIn 0.2s ease-out; }
.fm-picker-sheet { width: 100%; background: $fm-card; border-radius: var(--fm-radius-hero) var(--fm-radius-hero) 0 0; padding: 32rpx 32rpx calc(32rpx + env(safe-area-inset-bottom)); border-top: var(--fm-border); }
.fm-picker-sheet-title { font-size: 30rpx; font-weight: 700; color: $fm-ink; text-align: center; display: block; margin-bottom: 24rpx; }
.fm-picker-sheet-list { max-height: 480rpx; }
.fm-picker-sheet-item { display: flex; align-items: center; justify-content: space-between; padding: 28rpx 16rpx; font-size: 28rpx; color: $fm-ink; border-bottom: 1.5rpx dashed rgba(196, 168, 130, 0.3); transition: background 0.15s; &:active { background: $fm-peach-soft; } }
.fm-picker-cancel { margin-top: 24rpx; padding: 24rpx; text-align: center; font-size: 28rpx; color: $fm-pencil; background: $fm-kraft-soft; border-radius: var(--fm-radius-btn); &:active { background: $fm-kraft-soft; } }
.fm-check-mark { color: $fm-peach; font-size: 24rpx; font-weight: 700; }

// ── Content ──
.fm-chat-content { flex: 1; overflow-y: auto; overflow-x: hidden; }

// ── Cold Start ──
.fm-cold-start { padding: 48rpx 32rpx 64rpx; display: flex; flex-direction: column; align-items: center; }

// ── Welcome ──
.fm-welcome-section { text-align: center; margin-bottom: 32rpx; }
.fm-welcome-icon-wrap {
  width: 120rpx; height: 120rpx; border-radius: var(--fm-radius-hero);
  background: $fm-peach-soft; border: var(--fm-border-light);
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 24rpx; box-shadow: var(--fm-shadow-xs);
  transform: var(--fm-tilt-left);
}
.fm-welcome-title { font-size: var(--fm-font-xl); font-weight: 700; color: $fm-ink; letter-spacing: var(--fm-tracking-tight); display: block; margin-bottom: 10rpx; line-height: 1.4; }
.fm-welcome-sub { font-size: var(--fm-font-sm); color: $fm-pencil; letter-spacing: 0.01em; display: block; line-height: 1.6; }

// ── Cold Child Picker ──
.fm-cold-child-wrapper { position: relative; display: flex; justify-content: center; align-items: flex-start; margin-bottom: 44rpx; }
.fm-cold-trigger {
  display: flex; align-items: center; flex-shrink: 0; gap: 8rpx; max-width: none;
  background: $fm-peach-soft; color: $fm-peach-deep;
  padding: 14rpx 28rpx; border-radius: var(--fm-radius-btn);
  font-size: 26rpx; font-weight: 600;
  border: 1.5rpx dashed $fm-peach;
  box-shadow: var(--fm-shadow-xs);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  &:active { background: $fm-peach-soft; transform: scale(0.97); }
}
.fm-cold-trigger-label { font-size: 24rpx; }
.fm-cold-trigger-name { font-weight: 700; }
.fm-cold-trigger-arrow { font-size: 20rpx; opacity: 0.7; }

// ── Book Flip ──
.fm-book-section { display: flex; align-items: center; justify-content: center; gap: 8rpx; margin-bottom: 24rpx; width: 100%; }
.fm-book-arrow {
  width: 64rpx; height: 64rpx; border-radius: 50%;
  background: $fm-card; border: var(--fm-border-light);
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0; transition: all var(--fm-duration-fast) var(--fm-ease-out);
  box-shadow: var(--fm-shadow-xs);
  &:active:not(.disabled) { background: $fm-peach-soft; transform: scale(0.92); }
  &.disabled { opacity: 0.25; pointer-events: none; }
}
.fm-book-arrow-left { transform: rotate(180deg); }
.fm-book-stage { flex: 1; position: relative; height: 420rpx; max-width: 560rpx; }
.fm-book-page {
  position: absolute; top: 0; left: 0; right: 0; bottom: 0;
  background: $fm-card; border-radius: var(--fm-radius-hero);
  border: var(--fm-border); box-shadow: var(--fm-shadow-hero);
  display: flex; flex-direction: column;
  transform-origin: left center;
  transition: transform 0.24s var(--fm-ease-out), opacity 0.20s ease;
  z-index: 2; overflow: hidden;
  &.forward.folded { transform: rotateY(-82deg) scale(0.96); opacity: 0.3; }
  &.backward.folded { transform: rotateY(82deg) scale(0.96); opacity: 0.3; transform-origin: right center; }
}
.fm-bp-img { position: absolute; top: 0; left: 0; width: 100%; height: 100%; }
.fm-bp-preload {
  position: fixed; top: -9999rpx; left: 0; width: 1rpx; height: 1rpx;
  overflow: hidden; opacity: 0; pointer-events: none;
  image { width: 1rpx; height: 1rpx; }
}
.fm-bp-hint {
  margin-top: auto;
  display: flex; align-items: center; justify-content: center; gap: 8rpx;
  font-size: var(--fm-font-xs); color: $fm-peach; font-weight: 600;
  letter-spacing: 0.02em; padding: 14rpx 12rpx;
  background: rgba(255, 252, 245, 0.93);
  border-top: 2rpx dashed $fm-kraft-border;
  position: relative; z-index: 1;
}

// ── Dots ──
.fm-book-dots { display: flex; gap: 14rpx; justify-content: center; margin-bottom: 4rpx; }
.fm-book-dot {
  width: 14rpx; height: 14rpx; border-radius: 50%;
  background: $fm-kraft-soft; border: 1.5rpx dashed $fm-kraft-border;
  transition: all 0.3s ease;
  &.active {
    background: $fm-peach; border-color: $fm-peach;
    transform: scale(1.15); border-style: solid;
  }
  &.seen { background: $fm-peach-soft; border-color: $fm-peach-soft; }
}
.fm-book-counter { font-size: var(--fm-font-xs); color: $fm-pencil; margin-bottom: 36rpx; font-weight: 500; }

// ── Free Chat Entry ──
.fm-free-chat-entry {
  display: inline-flex; align-items: center; gap: 10rpx;
  color: $fm-peach; font-size: var(--fm-font-md);
  padding: 24rpx 44rpx; background: $fm-card;
  border-radius: var(--fm-radius-btn); font-weight: 600;
  letter-spacing: var(--fm-tracking-wide);
  border: var(--fm-border-dashed);
  box-shadow: var(--fm-shadow-card);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  &:active { background: $fm-peach-soft; transform: scale(0.97); }
}

// ── Dual Cards ──
.fm-dual-cards { display: flex; gap: 20rpx; margin-top: 32rpx; }
.fm-dual-card {
  flex: 1; min-width: 0;
  padding: 32rpx 24rpx;
  background: $fm-card; border-radius: var(--fm-radius-record);
  border: var(--fm-border-light); box-shadow: var(--fm-shadow-card);
  text-align: center;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  &:active { background: $fm-kraft-soft; transform: scale(0.97); }
}
.fm-dual-card-icon {
  width: 72rpx; height: 72rpx; border-radius: var(--fm-radius-badge);
  background: $fm-mint-soft; border: 1.5rpx dashed $fm-mint;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 16rpx; transform: var(--fm-tilt-left);
}
.fm-dual-card-headline { font-size: 26rpx; font-weight: 700; color: $fm-ink; letter-spacing: var(--fm-tracking-tight); display: block; margin-bottom: 8rpx; line-height: 1.4; }
.fm-dual-card-desc { font-size: 22rpx; color: $fm-ink-soft; letter-spacing: 0.01em; line-height: 1.6; display: block; }

// ── Assessment Banner ──
.fm-assessment-banner {
  display: flex; align-items: center; gap: 20rpx;
  margin-top: 24rpx; padding: 26rpx 28rpx;
  background: $fm-lavender-soft; border-radius: var(--fm-radius-record);
  border: 1.5rpx dashed $fm-lavender;
  box-shadow: var(--fm-shadow-card);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  &:active { background: rgba(155, 142, 199, 0.15); transform: scale(0.98); }
}
.fm-ab-icon-wrap {
  width: 64rpx; height: 64rpx; border-radius: var(--fm-radius-badge);
  background: $fm-card; border: 1.5rpx dashed $fm-lavender;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
  transform: var(--fm-tilt-left);
}
.fm-ab-texts { flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 4rpx; }
.fm-ab-title { font-size: 28rpx; font-weight: 700; color: $fm-lavender; letter-spacing: var(--fm-tracking-tight); line-height: 1.4; }
.fm-ab-desc { font-size: 22rpx; color: $fm-ink-soft; letter-spacing: 0.01em; line-height: 1.5; }

// ── Seed Banner ──
.fm-seed-banner {
  display: flex; align-items: center; gap: 20rpx;
  margin-top: 24rpx; padding: 26rpx 28rpx;
  background: $fm-butter-soft; border-radius: var(--fm-radius-record);
  border: 1.5rpx dashed $fm-butter;
  box-shadow: var(--fm-shadow-card);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  position: relative;
  &:active { background: rgba(240, 216, 117, 0.35); transform: scale(0.98); }
}
.fm-seed-icon-wrap {
  width: 64rpx; height: 64rpx; border-radius: var(--fm-radius-badge);
  background: $fm-card; border: 1.5rpx dashed $fm-butter;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.fm-seed-texts { flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 4rpx; }
.fm-seed-title { font-size: 28rpx; font-weight: 700; color: $fm-peach-deep; letter-spacing: var(--fm-tracking-tight); line-height: 1.4; }
.fm-seed-desc { font-size: 22rpx; color: $fm-peach-deep; letter-spacing: 0.01em; line-height: 1.5; }
.fm-seed-close { flex-shrink: 0; width: 44rpx; height: 44rpx; display: flex; align-items: center; justify-content: center; text { font-size: 26rpx; color: $fm-kraft-warm; } }

// ── Chat Area ──
.fm-chat-area { padding: 32rpx; }

// ── Input Bar ──
.fm-input-spacer { flex-shrink: 0; }
.fm-chat-input-wrapper {
  position: fixed; bottom: 0; left: 0; right: 0;
  background: $fm-card; border-top: 1.5rpx dashed rgba(196, 168, 130, 0.3);
  transform: translateY(100%); transition: transform 0.25s ease, border-color 0.2s; z-index: 100;
  &.visible { transform: translateY(0); }
}
.fm-quota-hint { font-size: 22rpx; color: $fm-warning; margin-right: 12rpx; white-space: nowrap; align-self: center; }
.fm-chat-input-bar { display: flex; align-items: center; gap: 16rpx; padding: 16rpx 24rpx; padding-bottom: calc(16rpx + env(safe-area-inset-bottom)); }
.fm-chat-input {
  flex: 1; height: 76rpx;
  border: 2rpx dashed $fm-kraft-border; border-radius: var(--fm-radius-btn);
  padding: 0 28rpx; font-size: var(--fm-font-base); background: $fm-paper;
  outline: none; transition: border-color 0.2s, background 0.2s;
  &:focus { border-color: $fm-peach; background: $fm-peach-soft; }
}
.fm-send-btn {
  padding: 16rpx 32rpx; border-radius: var(--fm-radius-btn);
  border: none; background: $fm-kraft-border; color: #ffffff;
  font-size: var(--fm-font-base); font-weight: 600; letter-spacing: var(--fm-tracking-wide);
  flex-shrink: 0; transition: all 0.2s ease;
  &.active { background: $fm-peach; box-shadow: var(--fm-shadow-btn); &:active { opacity: 0.85; transform: scale(0.96); } }
}
.fm-stop-btn {
  padding: 16rpx 32rpx; border-radius: var(--fm-radius-btn);
  border: none; background: $fm-danger; color: #ffffff;
  font-size: var(--fm-font-base); font-weight: 600; letter-spacing: var(--fm-tracking-wide);
  flex-shrink: 0; box-shadow: var(--fm-shadow-btn);
  transition: all 0.2s ease; &:active { opacity: 0.85; transform: scale(0.96); }
}

// ── Offline Banner ──
.fm-offline-banner { position: fixed; top: 0; left: 0; right: 0; z-index: 300; background: $fm-danger; text-align: center; padding: 16rpx 32rpx 12rpx; }
.fm-offline-text { color: #ffffff; font-size: 24rpx; font-weight: 600; }

// ── Onboarding ──
.fm-ob-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; z-index: 1000; display: flex; align-items: center; justify-content: center; }
.fm-ob-mask { position: absolute; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.55); }
.fm-ob-card {
  position: relative; width: 640rpx;
  background: $fm-card; border-radius: var(--fm-radius-hero);
  padding: 48rpx 36rpx 36rpx;
  border: var(--fm-border); box-shadow: 0 16rpx 48rpx rgba(0,0,0,0.18);
  animation: obFadeIn 0.35s ease;
}
@keyframes obFadeIn { from { opacity: 0; transform: scale(0.92); } to { opacity: 1; transform: scale(1); } }
.fm-ob-close { position: absolute; top: 20rpx; right: 28rpx; font-size: 26rpx; color: $fm-pencil; z-index: 1; padding: 8rpx 12rpx; }
.fm-ob-swiper { height: 560rpx; }
.fm-ob-slide { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100%; text-align: center; padding: 20rpx 16rpx; }
.fm-ob-icon-wrap {
  width: 104rpx; height: 104rpx; border-radius: var(--fm-radius-hero);
  background: $fm-peach-soft; border: var(--fm-border-light);
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 24rpx; box-shadow: var(--fm-shadow-xs);
}
.fm-ob-title { font-size: 34rpx; font-weight: 700; color: $fm-ink; letter-spacing: var(--fm-tracking-tight); white-space: pre-line; line-height: 1.5; display: block; margin-bottom: 32rpx; }
.fm-ob-desc { font-size: var(--fm-font-base); color: $fm-ink-soft; letter-spacing: 0.01em; white-space: pre-line; line-height: 1.6; display: block; margin-bottom: 16rpx; }
.fm-ob-hint-text { font-size: var(--fm-font-sm); color: $fm-pencil; letter-spacing: 0.01em; white-space: pre-line; line-height: 1.5; display: block; }
.fm-ob-features { display: flex; flex-direction: column; gap: 14rpx; align-items: flex-start; }
.fm-ob-feat { font-size: var(--fm-font-base); color: $fm-ink; padding: 10rpx 24rpx; background: $fm-peach-soft; border: 1.5rpx dashed $fm-peach; border-radius: var(--fm-radius-btn); line-height: 1.5; }
.fm-ob-child-form { width: 100%; display: flex; flex-direction: column; gap: 16rpx; }
.fm-ob-input { width: 100%; height: 76rpx; border: 2rpx dashed $fm-kraft-border; border-radius: var(--fm-radius-input); padding: 0 24rpx; font-size: var(--fm-font-base); background: $fm-paper; box-sizing: border-box; }
.fm-ob-gender-row { display: flex; gap: 16rpx; justify-content: center; }
.fm-ob-gender-chip { padding: 14rpx 36rpx; border-radius: var(--fm-radius-btn); font-size: var(--fm-font-base); background: $fm-kraft-soft; border: 1.5rpx dashed $fm-kraft-border; color: $fm-ink-soft; transition: all 0.15s; &.active { background: $fm-peach-soft; border-color: $fm-peach; color: $fm-peach-deep; font-weight: 600; } }
.fm-ob-dots { display: flex; gap: 12rpx; justify-content: center; margin: 24rpx 0; }
.fm-ob-dot { width: 14rpx; height: 14rpx; border-radius: 50%; background: $fm-kraft-soft; border: 1.5rpx dashed $fm-kraft-border; transition: all 0.3s; &.active { background: $fm-peach; border-color: $fm-peach; border-style: solid; width: 32rpx; border-radius: 7rpx; } }
.fm-ob-btn-row { display: flex; justify-content: center; padding-top: 8rpx; }
.fm-ob-skip-link { display: block; text-align: center; margin-top: 16rpx; font-size: var(--fm-font-sm); color: $fm-pencil; }
.fm-ob-btn { padding: 20rpx 72rpx; display: inline-flex; align-items: center; justify-content: center; text { font-size: 30rpx; font-weight: 700; } }

// ── Message Actions ──
.fm-msg-actions { display: flex; justify-content: flex-start; padding: 0 0 24rpx 0; }
.fm-msg-action-btn {
  padding: 14rpx 28rpx; border-radius: var(--fm-radius-btn);
  border: 1.5rpx dashed $fm-kraft-border; background: $fm-card;
  color: $fm-ink; font-size: 24rpx; font-weight: 600;
  letter-spacing: var(--fm-tracking-wide);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  &:active { background: $fm-peach-soft; border-color: $fm-peach; }
  &.retry { border-color: $fm-danger; color: $fm-danger; background: $fm-danger-soft; &:active { background: #fdd; } }
}

// ── Voice Input Mode Toggle ──
.fm-input-mode-toggle {
  width: 60rpx; height: 60rpx;
  flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  border-radius: 50%;
  background: $fm-peach-soft;
  border: 1.5rpx dashed $fm-peach;
  margin-right: 8rpx;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  &:active:not(.disabled) {
    background: $fm-peach;
    transform: scale(0.92);
  }
  &.disabled {
    opacity: 0.4;
    pointer-events: none;
  }
}

// ── Voice Hold Button ──
.fm-voice-hold-btn {
  flex: 1; height: 76rpx;
  display: flex; align-items: center; justify-content: center;
  border-radius: var(--fm-radius-btn);
  background: $fm-peach-soft;
  border: 2rpx dashed $fm-kraft-border;
  user-select: none;
  -webkit-user-select: none;
  transition: all 0.2s ease;

  .fm-voice-hold-text {
    font-size: var(--fm-font-base);
    color: $fm-ink-soft;
    font-weight: 600;
    letter-spacing: var(--fm-tracking-wide);
  }

  // 录音中
  &.recording {
    background: $fm-peach;
    border-color: transparent;
    animation: fmVoicePulse 1.5s ease-in-out infinite;
    .fm-voice-hold-text { color: #ffffff; }
  }

  // 取消区域
  &.cancel-zone {
    background: $fm-danger;
    border-color: transparent;
    animation: none;
    .fm-voice-hold-text { color: #ffffff; }
  }

  // 加载中禁用态
  &.disabled {
    background: $fm-kraft-soft;
    border-color: $fm-kraft-border;
    pointer-events: none;
    .fm-voice-hold-text { color: $fm-pencil; }
  }
}

// ── Voice Recording Overlay ──
.fm-voice-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  z-index: 200;
  display: flex; align-items: center; justify-content: center;

  .fm-voice-overlay-mask {
    position: absolute; top: 0; left: 0; right: 0; bottom: 0;
    background: var(--fm-overlay);
  }

  .fm-voice-overlay-content {
    position: relative; z-index: 1;
    display: flex; flex-direction: column; align-items: center; justify-content: center;
    width: 320rpx; height: 320rpx;
    border-radius: var(--fm-radius-hero);
    background: $fm-card;
    border: var(--fm-border);
    box-shadow: var(--fm-shadow-hero);
    padding: 40rpx 30rpx;
    transition: background 0.2s ease, border-color 0.2s ease;

    &.cancel-state {
      background: $fm-danger-soft;
      border-color: $fm-danger;
    }
  }

  // Waveform
  .fm-voice-wave-container {
    display: flex; align-items: flex-end; justify-content: center;
    height: 80rpx; margin-bottom: 24rpx; gap: 8rpx;
  }

  .fm-voice-wave-bar {
    width: 8rpx; border-radius: 4rpx;
    animation: fmWaveBounce 0.8s ease-in-out infinite alternate;

    &:nth-child(odd) { background: $fm-peach; }
    &:nth-child(even) { background: $fm-mint; }
    &:nth-child(4) { background: $fm-lavender; }

    .cancel-state & {
      &:nth-child(odd) { background: $fm-danger; }
      &:nth-child(even) { background: $fm-rose; }
      &:nth-child(3) { background: $fm-danger; }
    }
  }

  // Mic icon circle
  .fm-voice-mic-icon {
    width: 100rpx; height: 100rpx;
    border-radius: 50%;
    background: $fm-peach-soft;
    border: 1.5rpx dashed $fm-peach;
    display: flex; align-items: center; justify-content: center;
    margin-bottom: 20rpx;

    .cancel-state & {
      background: $fm-danger-soft;
      border-color: $fm-danger;
    }
  }

  .fm-voice-overlay-tip {
    font-size: var(--fm-font-lg);
    color: $fm-ink;
    font-weight: 700;
    letter-spacing: var(--fm-tracking-tight);
    margin-bottom: 12rpx;
  }

  .fm-voice-overlay-hint {
    font-size: var(--fm-font-sm);
    color: $fm-pencil;
    letter-spacing: var(--fm-tracking-normal);
  }
}

// Voice animations
@keyframes fmVoicePulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.75; }
}

@keyframes fmWaveBounce {
  0% { height: 16rpx; }
  100% { height: 60rpx; }
}
</style>