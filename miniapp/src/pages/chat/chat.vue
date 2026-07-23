<template>
  <view class="chat-page">
    <view v-if="isOffline" class="offline-banner" :style="{ paddingTop: statusBarHeight + 'px' }">
      <text class="offline-text">当前网络不可用</text>
    </view>

    <view class="chat-header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="chat-header-bar">
        <text class="header-title" v-if="!chatStore.isInChat">家晤</text>
        <view class="header-actions" v-else>
          <button class="header-btn" @click="goHome" hover-class="none">← 返回</button>
          <view class="child-context-wrapper">
            <view class="child-picker-trigger" @click="toggleChildPicker">
              <text v-if="chatStore.currentChildContext" class="trigger-text">{{ chatStore.currentChildContext.name }}</text>
              <text v-else>通用</text>
              <text class="arrow-down">▾</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <scroll-view class="chat-content" scroll-y :scroll-into-view="scrollToId" :scroll-with-animation="true">
      <view v-if="!chatStore.isInChat" class="cold-start">
        <view class="welcome-section fade-in">
          <view class="welcome-icon">
            <view class="icon-coach"></view>
          </view>
          <text class="welcome-title">你好，我是你的亲子沟通顾问</text>
          <text class="welcome-sub">有什么我可以帮你的吗？轻触下方卡片或直接输入 ↓</text>
        </view>

        <view class="cold-child-wrapper fade-in">
          <view class="child-picker-trigger cold-trigger" @click="toggleColdChildPicker">
            <view class="cold-trigger-label">参考对象</view>
            <view v-if="coldSelectedChild" class="cold-trigger-name">{{ coldSelectedChild.name }}（{{ coldSelectedChild.age }}岁）</view>
            <view v-else class="cold-trigger-name">通用模式</view>
            <view class="cold-trigger-arrow">▾</view>
          </view>
        </view>

        <view class="book-section fade-in">
          <view class="book-arrow book-arrow-left" :class="{ disabled: currentCardIndex >= scenarioCards.length - 1 }" @tap="flipTo(1)"><text>‹</text></view>
          <view class="book-stage" @touchstart="onTouchStart" @touchend="onTouchEnd">
            <view class="book-page" :class="{ folded: isFolded, forward: flipForward, backward: !flipForward }" @tap="selectCurrentCard">
              <view class="bp-inner">
                <text class="bp-headline">{{ currentCard.title }}</text>
                <text class="bp-desc">{{ currentCard.desc }}</text>
              </view>
              <view class="bp-hint"><text>轻触开始对话</text><text class="bp-hint-arrow">→</text></view>
            </view>
          </view>
          <view class="book-arrow book-arrow-right" :class="{ disabled: currentCardIndex === 0 }" @tap="flipTo(-1)"><text>›</text></view>
        </view>

        <view class="book-dots fade-in">
          <view v-for="(card, i) in scenarioCards" :key="i" class="book-dot" :class="{ active: i === currentCardIndex, seen: i < currentCardIndex }" @tap="jumpToCard(i)" />
        </view>
        <text class="book-counter fade-in">{{ currentCardIndex + 1 }} / {{ scenarioCards.length }}</text>

        <view v-if="appStore.aiChatEnabled" class="free-chat-entry fade-in" @click="onFreeChat">
          <text>直接说说我的困扰</text>
          <text class="free-chat-arrow">→</text>
        </view>

        <view class="assessment-banner fade-in" @click="goToAssessment">
          <view class="ab-icon-box"><view class="icon-compass"></view></view>
          <view class="ab-texts">
            <text class="ab-title">{{ assessmentLabel ? `我的育儿风格：${assessmentLabel}` : '2 分钟测一测你的育儿风格' }}</text>
            <text class="ab-desc">{{ assessmentLabel ? '点击回顾结果与沟通建议' : '让 AI 的建议更懂你' }}</text>
          </view>
          <text class="ab-arrow">›</text>
        </view>

        <view class="seed-banner fade-in" v-if="showSeedBanner" @click="goToSeedRecruit">
          <view class="sb-icon-box"><view class="icon-seed"></view></view>
          <view class="sb-texts">
            <text class="sb-title">成为种子用户，解锁无限对话</text>
            <text class="sb-desc">限时招募中 →</text>
          </view>
          <view class="sb-close" @click.stop="dismissSeedBanner"><text>✕</text></view>
        </view>

        <view class="dual-cards fade-in">
          <view class="dual-card">
            <text class="dual-card-headline">你留下的，都会被看见</text>
            <text class="dual-card-desc">每次对话与记录，都在帮你把模糊的焦虑，变成清晰的答案。</text>
          </view>
          <view class="dual-card" @click="goToWeeklyReports">
            <text class="dual-card-headline">每周日，成长自动归档</text>
            <text class="dual-card-desc">一周记录 2 次以上，自动生成专属周报，把散落的日常串成清晰的成长脉络。</text>
          </view>
        </view>
      </view>

      <view v-else class="chat-area" id="chat-messages">
        <message-bubble v-for="msg in chatStore.messages" :key="msg.id" :message="msg" :id="'msg-' + msg.id" @favorite="onFavoriteInsight" @copy="onCopyScript" />
        <view v-if="lastAiMsg && !lastAiMsg.isStreaming" class="msg-actions fade-in">
          <button v-if="lastAiMsg.isError" class="msg-action-btn retry" @click="chatStore.retryMessage(lastAiMsg.messageId || lastAiMsg.id)" hover-class="none">重试发送</button>
          <button v-else class="msg-action-btn regenerate" @click="chatStore.regenerateLast()" hover-class="none">重新生成</button>
        </view>
      </view>

      <view id="chat-bottom" style="height: 16rpx;"></view>
    </scroll-view>

    <view v-if="chatStore.isInChat" class="input-spacer" :style="{ height: inputBarHeight + 'px' }" />

    <view class="chat-input-wrapper" :class="{ visible: chatStore.isInChat && appStore.aiChatEnabled }" :style="{ bottom: keyboardHeight + 'px' }">
      <view class="chat-input-bar">
        <text class="quota-hint" v-if="chatStore.isInChat && quotaRemaining <= 3 && quotaRemaining >= 0">剩余{{ quotaRemaining }}次</text>
        <input class="chat-input" v-model="inputText" type="text" placeholder="输入你的困扰..." confirm-type="send" :disabled="chatStore.isLoading" @confirm="onSend" :adjust-position="false" @focus="onInputFocus" @blur="onInputBlur" />
        <button v-if="chatStore.isLoading" class="stop-btn" @click="chatStore.abortStream()" hover-class="none">停止</button>
        <button v-else class="send-btn" :class="{ active: inputText.trim() }" :disabled="!inputText.trim()" @click="onSend" hover-class="none">发送</button>
      </view>
    </view>

    <view v-if="showOnboarding" class="ob-overlay" @click.stop="() => {}">
      <view class="ob-mask" />
      <view class="ob-card">
        <text class="ob-close" @click="skipOnboarding">跳过</text>
        <swiper class="ob-swiper" :current="onboardingStep" @change="onOnboardingChange" :indicator-dots="false" :touchable="true">
          <swiper-item>
            <view class="ob-slide">
              <view class="ob-icon-box"><view class="icon-coach-lg"></view></view>
              <text class="ob-title">你好，我是你的\nAI 亲子沟通教练</text>
              <view class="ob-features">
                <text class="ob-feat">分析孩子的情绪和行为</text>
                <text class="ob-feat">给出分步骤的沟通话术</text>
                <text class="ob-feat">提醒常见的育儿误区</text>
                <text class="ob-feat">越来越了解你的家庭情况</text>
              </view>
            </view>
          </swiper-item>
          <swiper-item>
            <view class="ob-slide">
              <view class="ob-icon-box"><view class="icon-child"></view></view>
              <text class="ob-title">设置孩子年龄\n我会给出更匹配的建议</text>
              <view class="ob-child-form">
                <input class="ob-input" v-model="obChildName" placeholder="孩子昵称（选填）" @click.stop />
                <input class="ob-input" v-model="obChildAge" type="number" placeholder="年龄" @click.stop />
                <view class="ob-gender-row">
                  <view class="ob-gender-chip" :class="{ active: obChildGender === 'boy' }" @click="obChildGender = 'boy'">男孩</view>
                  <view class="ob-gender-chip" :class="{ active: obChildGender === 'girl' }" @click="obChildGender = 'girl'">女孩</view>
                </view>
              </view>
            </view>
          </swiper-item>
          <swiper-item>
            <view class="ob-slide">
              <view class="ob-icon-box"><view class="icon-explore"></view></view>
              <text class="ob-title">2 分钟\n了解你的育儿风格</text>
              <text class="ob-desc">回答 12 个日常小场景，\n让我的建议更贴合你的沟通习惯</text>
              <text class="ob-hint-text">凭第一感觉选择，没有对错之分</text>
            </view>
          </swiper-item>
          <swiper-item>
            <view class="ob-slide">
              <view class="ob-icon-box"><view class="icon-ready"></view></view>
              <text class="ob-title">准备好了吗？</text>
              <text class="ob-desc">试试告诉我你的困扰，\n或者点击下方卡片选择常见场景</text>
              <text class="ob-hint-text">不用担心问得不好——\n你越具体，我能帮得越到位</text>
            </view>
          </swiper-item>
        </swiper>
        <view class="ob-dots">
          <view v-for="s in 4" :key="s" class="ob-dot" :class="{ active: onboardingStep === s - 1 }" />
        </view>
        <view class="ob-btn-row">
          <view class="btn-primary ob-btn" @click="onboardingNext"><text>{{ obBtnText }}</text></view>
        </view>
        <text v-if="onboardingStep === 2" class="ob-skip-link" @click="onboardingStep = 3">稍后再说</text>
      </view>
    </view>

    <view v-if="showPicker" class="picker-overlay" @click="closePicker">
      <view class="picker-sheet" @click.stop>
        <text class="picker-sheet-title">选择参考对象</text>
        <scroll-view class="picker-sheet-list" scroll-y>
          <view v-for="child in userStore.children" :key="child.id" class="picker-sheet-item" @click="handlePickerSelect(child)">
            <text>{{ child.avatar }} {{ child.name }}（{{ child.age }}岁）</text>
            <text v-if="isPickerSelected(child)" class="check-mark">✓</text>
          </view>
          <view class="picker-sheet-item" @click="handlePickerSelect(null)">
            <text>通用模式</text>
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

const showOnboarding = ref(false)
const onboardingStep = ref(0)
const obChildName = ref('')
const obChildAge = ref('')
const obChildGender = ref('')

async function checkOnboarding() {
  try {
    await userStore.fetchProfile()
    if (userStore.children && userStore.children.length > 0) { uni.setStorageSync('onboarding_completed', true); showOnboarding.value = false; return }
  } catch (e) { try { if (uni.getStorageSync('onboarding_completed')) { showOnboarding.value = false; return } } catch (_) {} }
  try { uni.removeStorageSync('onboarding_completed') } catch (_) {}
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
function onTouchStart(e) { touchStartX.value = e.touches[0].clientX; touchStartY.value = e.touches[0].clientY }
function onTouchEnd(e) { if (isFlipping.value) return; const dx = e.changedTouches[0].clientX - touchStartX.value; const dy = e.changedTouches[0].clientY - touchStartY.value; if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > 40) flipTo(dx < 0 ? 1 : -1) }
function flipTo(direction) { if (isFlipping.value) return; const newIndex = currentCardIndex.value + direction; if (newIndex < 0 || newIndex >= scenarioCards.value.length) return; flipForward.value = direction > 0; isFlipping.value = true; isFolded.value = true; setTimeout(() => { currentCardIndex.value = newIndex; isFolded.value = false; setTimeout(() => { isFlipping.value = false }, 280) }, 240) }
function jumpToCard(index) { if (isFlipping.value || index === currentCardIndex.value) return; const direction = index > currentCardIndex.value ? 1 : -1; flipTo(direction); if (Math.abs(index - currentCardIndex.value) > 1) { const remaining = index - (currentCardIndex.value + direction); if (remaining !== 0) setTimeout(() => { jumpToCard(index) }, 550) } }
function selectCurrentCard() { if (isFlipping.value) return; onScenarioSelect(currentCard.value) }

onMounted(() => { if (!userStore.isInitialized) userStore.restoreFromStorage(); coldSelectedChild.value = userStore.children[0] || null; checkOnboarding(); fetchQuota(); refreshAssessmentStatus(); checkSeedBanner(); const sysInfo = uni.getSystemInfoSync(); statusBarHeight.value = sysInfo.statusBarHeight || 20; uni.getNetworkType({ success: (res) => { isOffline.value = !res.networkType || res.networkType === 'none' } }); uni.onNetworkStatusChange((res) => { isOffline.value = !res.isConnected }) })
watch(() => userStore.children, (newChildren) => { if (!coldSelectedChild.value && newChildren && newChildren.length > 0) coldSelectedChild.value = newChildren[0]; if (!newChildren || newChildren.length === 0) coldSelectedChild.value = null }, { immediate: false })
watch(() => chatStore.isLoading, (loading, prevLoading) => { if (prevLoading && !loading) setTimeout(() => fetchQuota(), 500) })
onHide(() => { if (chatStore.isInChat) { chatStore.clearMessages(); uni.showTabBar({ animation: false }) } })
onShow(() => { fetchQuota(); try { const cached = uni.getStorageSync('assessment_primary_label'); if (cached) assessmentLabel.value = cached } catch (_) {}; consumePendingStyleChat() })
onShareAppMessage(() => ({ title: '每日家晤，让爱清晰', path: '/pages/chat/chat', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png` }))
onShareTimeline(() => ({ title: '每日家晤，让爱清晰', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png` }))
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
function onInputFocus(e) { keyboardHeight.value = e.detail?.height || 0 }
function onInputBlur() { keyboardHeight.value = 0 }
async function onFavoriteInsight(insight) { const scenario = chatStore.currentScenario || ''; const prefix = scenario ? `当孩子${scenario}的时候` : `当需要「${insight.goal}」的时候`; const formattedContent = `${prefix}，我们可以和孩子说："${insight.content}"`; try { await insightApi.save({ messageId: chatStore.messages.find(m => m.role === 'ai' && m.content)?.id, content: formattedContent }) } catch (e) { console.warn('[Chat] 收藏失败:', e) } }
function onCopyScript(text) { uni.setClipboardData({ data: text, success: () => { uni.showToast({ title: '已复制', icon: 'success', duration: 1500 }) } }) }
</script>

<style lang="scss" scoped>
.chat-page { display: flex; flex-direction: column; height: 100vh; background: $bg; }

// ── Header ──
.chat-header { flex-shrink: 0; background: $surface; border-bottom: 1px solid $border-soft; }
.chat-header-bar { display: flex; align-items: center; justify-content: center; height: 88rpx; padding: 0 16rpx; position: relative; }
.header-title { font-size: var(--font-xl); font-weight: 700; color: $fg; letter-spacing: -0.01em; }
.header-actions { display: flex; align-items: center; width: 100%; gap: 12rpx; }
.header-btn { font-size: 26rpx; color: $accent; background: none; border: none; padding: 8rpx 12rpx; white-space: nowrap; line-height: 1.5; border-radius: var(--radius-sm); transition: background 0.15s; &:active { background: $accent-soft; } }
.child-context-wrapper { display: flex; align-items: center; gap: 6rpx; font-size: 22rpx; color: $muted; position: relative; }
.child-picker-trigger { background: $accent; color: #ffffff; padding: 8rpx 20rpx; border-radius: var(--radius-full); font-weight: 600; font-size: 22rpx; white-space: nowrap; display: flex; align-items: center; gap: 4rpx; max-width: 160rpx; transition: all 0.15s; &:active { background: $accent-deep; } }
.trigger-text { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.arrow-down { font-size: 18rpx; }

// ── Picker ──
.picker-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.45); z-index: 200; display: flex; align-items: flex-end; animation: fadeIn 0.2s ease-out; }
.picker-sheet { width: 100%; background: $surface; border-radius: 24rpx 24rpx 0 0; padding: 32rpx 32rpx calc(32rpx + env(safe-area-inset-bottom)); animation: slideUpSheet 0.25s ease-out; }
@keyframes slideUpSheet { from { transform: translateY(100%); } to { transform: translateY(0); } }
.picker-sheet-title { font-size: 30rpx; font-weight: 700; color: $fg; text-align: center; display: block; margin-bottom: 24rpx; }
.picker-sheet-list { max-height: 480rpx; }
.picker-sheet-item { display: flex; align-items: center; justify-content: space-between; padding: 28rpx 16rpx; font-size: 28rpx; color: $fg; border-bottom: 1px solid $border-soft; transition: background 0.15s; &:active { background: $accent-soft; } }
.picker-cancel { margin-top: 24rpx; padding: 24rpx; text-align: center; font-size: 28rpx; color: $muted; background: $bg; border-radius: var(--radius-full); &:active { background: $border-soft; } }
.check-mark { color: $accent; font-size: 24rpx; font-weight: 700; }

// ── Content ──
.chat-content { flex: 1; overflow-y: auto; overflow-x: hidden; }

// ── Cold Start ──
.cold-start { padding: 48rpx 32rpx 64rpx; display: flex; flex-direction: column; align-items: center; }

// ── Welcome ──
.welcome-section { text-align: center; margin-bottom: 32rpx; }
.welcome-icon { width: 120rpx; height: 120rpx; border-radius: 32rpx; background: $accent-soft; display: flex; align-items: center; justify-content: center; margin: 0 auto 24rpx; }
.icon-coach { width: 52rpx; height: 52rpx; border: 2.5px solid $accent; border-radius: 50%; position: relative; &::after { content: ''; position: absolute; top: 50%; left: 50%; width: 14rpx; height: 14rpx; border-radius: 50%; background: $accent; transform: translate(-50%,-50%); } }
.welcome-title { font-size: var(--font-xl); font-weight: 700; color: $fg; letter-spacing: -0.015em; display: block; margin-bottom: 10rpx; line-height: 1.4; }
.welcome-sub { font-size: var(--font-sm); color: $muted; letter-spacing: 0.01em; display: block; line-height: 1.6; }

// ── Cold Child Picker ──
.cold-child-wrapper { position: relative; display: flex; justify-content: center; align-items: flex-start; margin-bottom: 44rpx; }
.cold-trigger { display: flex; align-items: center; flex-shrink: 0; gap: 10rpx; max-width: none; background: $accent-soft; color: $accent; padding: 16rpx 32rpx; border-radius: var(--radius-full); font-size: 26rpx; font-weight: 600; border: 1.5px solid $accent; transition: all 0.15s ease; &:active { background: $accent-soft; transform: scale(0.97); } }
.cold-trigger-label { font-size: 24rpx; }
.cold-trigger-name { font-weight: 700; }
.cold-trigger-arrow { font-size: 20rpx; opacity: 0.7; }

// ── Book Flip ──
.book-section { display: flex; align-items: center; justify-content: center; gap: 8rpx; margin-bottom: 24rpx; width: 100%; }
.book-arrow { width: 64rpx; height: 64rpx; border-radius: 50%; background: $surface; border: 1px solid $border-soft; display: flex; align-items: center; justify-content: center; flex-shrink: 0; transition: all 0.15s ease; text { font-size: 44rpx; color: $fg; font-weight: 300; line-height: 1; margin-top: -4rpx; } &:active:not(.disabled) { background: $accent-soft; transform: scale(0.92); } &.disabled { opacity: 0.25; pointer-events: none; } }
.book-stage { flex: 1; position: relative; height: 340rpx; max-width: 560rpx; }
.book-page { position: absolute; top: 0; left: 0; right: 0; bottom: 0; background: $surface; border-radius: var(--radius-lg); padding: 36rpx 32rpx 28rpx; border: 1px solid $border-soft; box-shadow: 0 4px 20px rgba(45,36,32,0.06); display: flex; flex-direction: column; transform-origin: left center; transition: transform 0.24s cubic-bezier(0.22,0.61,0.36,1), opacity 0.20s ease; z-index: 2; overflow: hidden; &.forward.folded { transform: rotateY(-82deg) scale(0.96); opacity: 0.3; } &.backward.folded { transform: rotateY(82deg) scale(0.96); opacity: 0.3; transform-origin: right center; } }
.bp-inner { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; position: relative; z-index: 1; }
.bp-headline { font-size: var(--font-xl); font-weight: 700; color: $fg; letter-spacing: -0.015em; display: block; margin-bottom: 12rpx; }
.bp-desc { font-size: var(--font-sm); color: $muted; letter-spacing: 0.01em; line-height: 1.5; }
.bp-hint { display: flex; align-items: center; justify-content: center; gap: 8rpx; font-size: var(--font-xs); color: $accent; font-weight: 600; letter-spacing: 0.02em; padding-top: 12rpx; border-top: 1px solid $border-soft; position: relative; z-index: 1; }
.bp-hint-arrow { transition: transform 0.2s; }

// ── Dots ──
.book-dots { display: flex; gap: 14rpx; justify-content: center; margin-bottom: 4rpx; }
.book-dot { width: 12rpx; height: 12rpx; border-radius: 50%; background: $border; transition: all 0.3s ease; &.active { background: $accent; transform: scale(1.15); } &.seen { background: $accent-soft; } }
.book-counter { font-size: var(--font-xs); color: $muted; margin-bottom: 36rpx; font-weight: 500; }

// ── Free Chat Entry ──
.free-chat-entry { display: inline-flex; align-items: center; gap: 8rpx; color: $accent; font-size: var(--font-md); padding: 24rpx 44rpx; background: $surface; border-radius: var(--radius-full); font-weight: 600; letter-spacing: 0.02em; border: 1.5px solid $accent; transition: all 0.15s ease; &:active { background: $accent-soft; transform: scale(0.97); } }
.free-chat-arrow { transition: transform 0.2s; }

// ── Dual Cards ──
.dual-cards { display: flex; gap: 20rpx; margin-top: 32rpx; }
.dual-card { flex: 1; min-width: 0; padding: 28rpx 24rpx; background: $surface; border-radius: var(--radius-lg); border: 1px solid $border-soft; box-shadow: 0 2px 8px rgba(45,36,32,0.04); text-align: center; transition: all 0.15s; &:active { background: $bg; transform: scale(0.97); } }
.dual-card-headline { font-size: 26rpx; font-weight: 700; color: $fg; letter-spacing: -0.005em; display: block; margin-bottom: 8rpx; line-height: 1.4; }
.dual-card-desc { font-size: 22rpx; color: $muted; letter-spacing: 0.01em; line-height: 1.6; display: block; }

// ── Assessment Banner ──
.assessment-banner { display: flex; align-items: center; gap: 20rpx; margin-top: 24rpx; padding: 26rpx 28rpx; background: $surface; border-radius: var(--radius-lg); border: 1px solid $border-soft; box-shadow: 0 2px 8px rgba(45,36,32,0.04); transition: all 0.15s; &:active { background: $bg; transform: scale(0.98); } }
.ab-icon-box { width: 56rpx; height: 56rpx; border-radius: 16rpx; background: $accent-soft; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.icon-compass { width: 28rpx; height: 28rpx; border: 2px solid $accent; border-radius: 50%; position: relative; &::before { content: ''; position: absolute; top: 50%; left: 4rpx; right: 4rpx; height: 1.5px; background: $accent; transform: translateY(-50%); } &::after { content: ''; position: absolute; left: 50%; top: 4rpx; bottom: 4rpx; width: 1.5px; background: $accent; transform: translateX(-50%); } }
.ab-texts { flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 4rpx; }
.ab-title { font-size: 28rpx; font-weight: 700; color: $fg; letter-spacing: -0.005em; line-height: 1.4; }
.ab-desc { font-size: 22rpx; color: $muted; letter-spacing: 0.01em; line-height: 1.5; }
.ab-arrow { font-size: 40rpx; color: $border; flex-shrink: 0; }

// ── Seed Banner ──
.seed-banner { display: flex; align-items: center; gap: 20rpx; margin-top: 24rpx; padding: 26rpx 28rpx; background: $warning-soft; border-radius: var(--radius-lg); border: 1px solid rgba(212,140,60,0.2); box-shadow: 0 2px 8px rgba(45,36,32,0.04); transition: all 0.15s; position: relative; &:active { background: #fef0d5; transform: scale(0.98); } }
.sb-icon-box { width: 56rpx; height: 56rpx; border-radius: 16rpx; background: rgba(212,140,60,0.15); display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.icon-seed { width: 24rpx; height: 32rpx; border: 2px solid $warning; border-radius: 12rpx 12rpx 4rpx 4rpx; position: relative; &::after { content: ''; position: absolute; top: 4rpx; left: 50%; width: 2px; height: 10rpx; background: $warning; transform: translateX(-50%); } }
.sb-texts { flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 4rpx; }
.sb-title { font-size: 28rpx; font-weight: 700; color: #92400E; letter-spacing: -0.005em; line-height: 1.4; }
.sb-desc { font-size: 22rpx; color: #B45309; letter-spacing: 0.01em; line-height: 1.5; }
.sb-close { flex-shrink: 0; width: 44rpx; height: 44rpx; display: flex; align-items: center; justify-content: center; text { font-size: 26rpx; color: #D97706; } }

// ── Chat Area ──
.chat-area { padding: 32rpx; }

// ── Input Bar ──
.input-spacer { flex-shrink: 0; }
.chat-input-wrapper { position: fixed; bottom: 0; left: 0; right: 0; background: $surface; border-top: 1px solid transparent; transform: translateY(100%); transition: transform 0.25s ease, border-color 0.2s; z-index: 100; &.visible { transform: translateY(0); border-top-color: $border-soft; } }
.quota-hint { font-size: 22rpx; color: $warning; margin-right: 12rpx; white-space: nowrap; align-self: center; }
.chat-input-bar { display: flex; align-items: center; gap: 16rpx; padding: 16rpx 24rpx; padding-bottom: calc(16rpx + env(safe-area-inset-bottom)); }
.chat-input { flex: 1; height: 76rpx; border: 1.5px solid $border; border-radius: var(--radius-full); padding: 0 28rpx; font-size: var(--font-base); background: $bg; outline: none; transition: border-color 0.2s, background 0.2s; &:focus { border-color: $accent; background: $surface; } }
.send-btn { padding: 16rpx 32rpx; border-radius: var(--radius-full); border: none; background: $border; color: #ffffff; font-size: var(--font-base); font-weight: 600; letter-spacing: 0.02em; flex-shrink: 0; transition: all 0.2s ease; &.active { background: $accent; box-shadow: 0 4px 14px rgba(224,123,90,0.22); &:active { opacity: 0.85; transform: scale(0.96); } } }
.stop-btn { padding: 16rpx 32rpx; border-radius: var(--radius-full); border: none; background: $danger; color: #ffffff; font-size: var(--font-base); font-weight: 600; letter-spacing: 0.02em; flex-shrink: 0; box-shadow: 0 4px 16px rgba(217,92,92,0.35); transition: all 0.2s ease; &:active { opacity: 0.85; transform: scale(0.96); } }

// ── Offline Banner ──
.offline-banner { position: fixed; top: 0; left: 0; right: 0; z-index: 300; background: $danger; text-align: center; padding: 16rpx 32rpx 12rpx; }
.offline-text { color: #ffffff; font-size: 24rpx; font-weight: 600; }

// ── Onboarding Overlay ──
.ob-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; z-index: 1000; display: flex; align-items: center; justify-content: center; }
.ob-mask { position: absolute; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.55); }
.ob-card { position: relative; width: 640rpx; background: $surface; border-radius: 24rpx; padding: 48rpx 36rpx 36rpx; box-shadow: 0 16px 48px rgba(0,0,0,0.18); animation: obFadeIn 0.35s ease; }
@keyframes obFadeIn { from { opacity: 0; transform: scale(0.92); } to { opacity: 1; transform: scale(1); } }
.ob-close { position: absolute; top: 20rpx; right: 28rpx; font-size: 26rpx; color: $muted; z-index: 1; padding: 8rpx 12rpx; }
.ob-swiper { height: 560rpx; }
.ob-slide { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100%; text-align: center; padding: 20rpx 16rpx; }
.ob-icon-box { width: 104rpx; height: 104rpx; border-radius: 28rpx; background: $accent-soft; display: flex; align-items: center; justify-content: center; margin-bottom: 24rpx; }
.icon-coach-lg { width: 48rpx; height: 48rpx; border: 2.5px solid $accent; border-radius: 50%; position: relative; &::after { content: ''; position: absolute; top: 50%; left: 50%; width: 14rpx; height: 14rpx; border-radius: 50%; background: $accent; transform: translate(-50%,-50%); } }
.icon-child { width: 48rpx; height: 48rpx; border: 2.5px solid $accent; border-radius: 50%; position: relative; &::before { content: ''; position: absolute; top: 10rpx; left: 50%; width: 16rpx; height: 16rpx; border-radius: 50%; background: $accent; transform: translateX(-50%); } &::after { content: ''; position: absolute; bottom: 6rpx; left: 50%; width: 30rpx; height: 14rpx; border-radius: 14rpx 14rpx 0 0; border: 2.5px solid $accent; border-bottom: none; transform: translateX(-50%); } }
.icon-explore { width: 48rpx; height: 48rpx; border: 2.5px solid $accent; border-radius: 50%; position: relative; &::before { content: ''; position: absolute; top: 50%; left: 4rpx; right: 4rpx; height: 1.5px; background: $accent; transform: translateY(-50%); } &::after { content: ''; position: absolute; left: 50%; top: 4rpx; bottom: 4rpx; width: 1.5px; background: $accent; transform: translateX(-50%); } }
.icon-ready { width: 36rpx; height: 48rpx; border: 2.5px solid $accent; border-radius: 18rpx; position: relative; &::after { content: ''; position: absolute; top: 10rpx; left: 50%; width: 2.5px; height: 14rpx; background: $accent; border-radius: 2px; transform: translateX(-50%); } }
.ob-title { font-size: 34rpx; font-weight: 700; color: $fg; letter-spacing: -0.015em; white-space: pre-line; line-height: 1.5; display: block; margin-bottom: 32rpx; }
.ob-desc { font-size: var(--font-base); color: $muted; letter-spacing: 0.01em; white-space: pre-line; line-height: 1.6; display: block; margin-bottom: 16rpx; }
.ob-hint-text { font-size: var(--font-sm); color: $muted; letter-spacing: 0.01em; white-space: pre-line; line-height: 1.5; display: block; }
.ob-features { display: flex; flex-direction: column; gap: 14rpx; align-items: flex-start; }
.ob-feat { font-size: var(--font-base); color: $fg; padding: 10rpx 24rpx; background: $accent-soft; border-radius: var(--radius-full); line-height: 1.5; }
.ob-child-form { width: 100%; display: flex; flex-direction: column; gap: 16rpx; }
.ob-input { width: 100%; height: 76rpx; border: 1.5px solid $border; border-radius: var(--radius-md); padding: 0 24rpx; font-size: var(--font-base); background: $bg; box-sizing: border-box; }
.ob-gender-row { display: flex; gap: 16rpx; justify-content: center; }
.ob-gender-chip { padding: 14rpx 36rpx; border-radius: var(--radius-full); font-size: var(--font-base); background: $bg; border: 1.5px solid $border; color: $muted; transition: all 0.15s; &.active { background: $accent-soft; border-color: $accent; color: $accent; font-weight: 600; } }
.ob-dots { display: flex; gap: 12rpx; justify-content: center; margin: 24rpx 0; }
.ob-dot { width: 12rpx; height: 12rpx; border-radius: 50%; background: $border; transition: all 0.3s; &.active { background: $accent; width: 28rpx; border-radius: 6rpx; } }
.ob-btn-row { display: flex; justify-content: center; padding-top: 8rpx; }
.ob-skip-link { display: block; text-align: center; margin-top: 16rpx; font-size: var(--font-sm); color: $muted; }
.ob-btn { padding: 20rpx 72rpx; display: inline-flex; align-items: center; justify-content: center; text { font-size: 30rpx; font-weight: 700; } }

// ── Message Actions ──
.msg-actions { display: flex; justify-content: flex-start; padding: 0 0 24rpx 0; }
.msg-action-btn { padding: 14rpx 28rpx; border-radius: var(--radius-full); border: 1.5px solid $border; background: $surface; color: $fg; font-size: 24rpx; font-weight: 600; letter-spacing: 0.02em; transition: all 0.15s ease; &:active { background: $accent-soft; border-color: $accent; } &.retry { border-color: $danger; color: $danger; background: $danger-soft; &:active { background: #fdd; } } }
</style>
