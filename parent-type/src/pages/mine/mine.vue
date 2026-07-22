<template>
  <view class="page-container">
    <!-- 个人信息卡片 -->
    <view class="user-header-card">
      <button class="user-avatar-btn" open-type="chooseAvatar" @chooseavatar="onChooseAvatar">
        <image v-if="userStore.userInfo.avatarUrl" class="avatar-image" :src="userStore.userInfo.avatarUrl" mode="aspectFill" />
        <text v-else class="avatar-text">{{ avatarEmoji }}</text>
      </button>
      <text class="user-nickname" @click="openNicknamePopup">
        {{ userStore.userInfo.nickname || '父母型格用户' }}<text class="nickname-edit-icon"> ✎</text>
      </text>
      <text class="user-tagline">懂你，不定义你</text>
    </view>

    <!-- 昵称弹窗 -->
    <view class="popup-mask" v-if="showNicknamePopup" @click="showNicknamePopup = false">
      <view class="popup-box" @click.stop>
        <text class="popup-title">修改昵称</text>
        <input
          class="nickname-input"
          type="nickname"
          v-model="editingNickname"
          placeholder="输入昵称"
          focus
        />
        <view class="popup-actions">
          <view class="popup-btn cancel-btn" @click="showNicknamePopup = false">取消</view>
          <view class="popup-btn confirm-btn" @click="saveNickname">完成</view>
        </view>
      </view>
    </view>

    <!-- 风格画像卡片 -->
    <view class="profile-card" v-if="hasAssessment && assessmentResult" :class="'style-' + (assessmentResult.primaryStyle || 'mixed')">
      <view class="profile-inner">
        <view class="profile-emoji">{{ styleEmoji }}</view>
        <view class="profile-info">
          <text class="profile-label">你的育儿风格</text>
          <text class="profile-style-type">{{ styleLabel }}</text>
          <text class="profile-tagline">{{ styleTagline }}</text>
        </view>
        <text class="profile-arrow">›</text>
      </view>
      <view class="profile-action-row" @click="goToResult">
        <text>查看完整报告</text>
      </view>
    </view>

    <view class="profile-card empty-card" v-else-if="!loading" @click="startAssessment">
      <view class="profile-inner">
        <view class="profile-emoji">🔍</view>
        <view class="profile-info">
          <text class="profile-label">认识一下你的育儿风格</text>
          <text class="profile-tagline">花 2 分钟，让 AI 的建议更懂你</text>
        </view>
        <text class="profile-arrow">›</text>
      </view>
    </view>

    <!-- 加载骨架 -->
    <view class="profile-card skeleton-profile" v-else>
      <view class="profile-inner">
        <view class="skeleton-avatar"></view>
        <view class="profile-info">
          <view class="skeleton-line skeleton-label"></view>
          <view class="skeleton-line skeleton-style"></view>
        </view>
      </view>
    </view>

    <!-- 伴侣匹配 -->
    <view class="section-card">
      <text class="section-title">👫 伴侣匹配</text>

      <!-- 已匹配 -->
      <view v-if="partnerMatched" class="partner-matched">
        <view class="partner-row">
          <view class="partner-item">
            <text class="partner-role">你</text>
            <text class="partner-style-tag">{{ styleLabel }}</text>
          </view>
          <view class="partner-vs">
            <text class="vs-icon">×</text>
          </view>
          <view class="partner-item">
            <text class="partner-role">伴侣</text>
            <text class="partner-style-tag partner-tag">{{ partnerStyleLabel }}</text>
          </view>
        </view>
        <view class="partner-report-btn" @click="goToMatchReport">
          <text>查看匹配报告 →</text>
        </view>
      </view>

      <!-- 已收到伴侣邀请，待完成评估 -->
      <view v-else-if="receivedInvite" class="partner-waiting">
        <text class="waiting-icon">💌</text>
        <text class="waiting-text">伴侣邀请你进行风格匹配</text>
        <text class="waiting-sub" v-if="receivedPartnerStyle">伴侣的风格：{{ receivedPartnerStyle }}</text>
        <view class="invite-actions">
          <view class="invite-btn" @click="startAssessment">
            <text>开始评估</text>
          </view>
          <view class="invite-again-btn" @click="clearReceivedInvite">
            <text>忽略</text>
          </view>
        </view>
      </view>

      <!-- 已邀请等待中 -->
      <view v-else-if="partnerInvited" class="partner-waiting">
        <text class="waiting-icon">📨</text>
        <text class="waiting-text">已发送邀请，等待伴侣完成评估</text>
        <view class="invite-again-btn" @click="doGenerateCode">
          <text>再次邀请</text>
        </view>
      </view>

      <!-- 未邀请 -->
      <view v-else class="partner-invite">
        <text class="invite-desc">邀请伴侣测一测，看看你们的匹配度</text>
        <view class="invite-btn" @click="doGenerateCode">
          <text>📤 邀请伴侣测一测</text>
        </view>
        <!-- 已测评用户可以绑定已有伴侣账号 -->
        <view v-if="hasAssessment" class="bind-entry" @click="openBindModal">
          <text class="bind-entry-text">伴侣已测过？绑定已有账号 →</text>
        </view>
      </view>
    </view>

    <!-- 训练数据卡片 -->
    <view class="stats-row" v-if="!loading">
      <view class="stat-item">
        <text class="stat-num">{{ weeklyStats.totalScenes || 0 }}</text>
        <text class="stat-label">本周训练</text>
      </view>
      <view class="stat-item">
        <text class="stat-num">{{ weeklyStats.totalCollections || assessmentCount }}</text>
        <text class="stat-label">累计收藏 / 评估</text>
      </view>
      <view class="stat-item">
        <text class="stat-num">{{ weeklyStats.triedStrategies || 0 }}</text>
        <text class="stat-label">已尝试策略</text>
      </view>
    </view>

    <!-- 设置区 -->
    <view class="menu-section">
      <view class="menu-item" @click="startAssessment">
        <text class="menu-icon">🔄</text>
        <text class="menu-label">重新评估</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @click="openFamilyMeeting">
        <text class="menu-icon">💬</text>
        <text class="menu-label">育儿困惑？问家晤</text>
        <text class="menu-arrow">›</text>
      </view>
      <button class="menu-item contact-btn" open-type="contact" hover-class="menu-item-active">
        <text class="menu-icon">🎧</text>
        <text class="menu-label">联系客服</text>
        <text class="menu-arrow">›</text>
      </button>
      <view class="menu-item" @click="showAbout = true">
        <text class="menu-icon">ℹ️</text>
        <text class="menu-label">关于父母型格</text>
        <text class="menu-arrow">›</text>
      </view>
    </view>

    <!-- 绑定伴侣弹窗 -->
    <view class="share-overlay" v-if="showBindModal" @click="showBindModal = false">
      <view class="share-modal" @click.stop>
        <text class="share-modal-title">绑定已有伴侣</text>
        <text class="share-modal-desc">输入伴侣的邀请码，立即建立匹配关系</text>
        <view class="share-code-box" style="padding: 16rpx 28rpx;">
          <input
            class="nickname-input"
            style="text-align:center; margin-bottom:0; background:transparent; border:none; font-size:36rpx; font-weight:700; color:#4A6CF7; letter-spacing:6rpx;"
            v-model="bindInviteCode"
            placeholder="输入6位邀请码"
            maxlength="6"
          />
        </view>
        <view class="share-modal-btn" @click="doBindMatch">
          <text>{{ bindSubmitting ? '绑定中...' : '立即绑定' }}</text>
        </view>
        <view class="share-modal-close" @click="showBindModal = false">
          <text>取消</text>
        </view>
      </view>
    </view>

    <!-- 关于弹窗 -->
    <view class="share-overlay" v-if="showAbout" @click="showAbout = false">
      <view class="about-modal" @click.stop>
        <text class="about-title">🧸 父母型格</text>
        <text class="about-desc">发现你的育儿风格，通过每日场景训练优化亲子沟通方式。</text>
        <text class="about-version">版本 {{ appVersion }}</text>
        <view class="about-close" @click="showAbout = false">
          <text>关闭</text>
        </view>
      </view>
    </view>

    <!-- 分享码弹窗 -->
    <view class="share-overlay" v-if="showShareModal" @click="showShareModal = false">
      <view class="share-modal" @click.stop>
        <text class="share-modal-title">邀请伴侣</text>
        <text class="share-modal-desc">将此邀请码发送给伴侣</text>
        <view class="share-code-box">
          <text class="share-code">{{ inviteCode }}</text>
        </view>
        <view class="share-modal-hint">
          <text>请伴侣在小程序首页点击"收到伴侣邀请"入口，输入此码开始评估</text>
        </view>
        <view class="share-modal-btn" @click="copyInviteCode">
          <text>复制邀请码</text>
        </view>
        <view class="share-modal-close" @click="showShareModal = false">
          <text>关闭</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getLatestAssessment } from '@/api/assessment'
import { generateMatchCode, getMatchReport, getMyMatchStatus, bindMatch } from '@/api/match'
import { getWeeklySummary } from '@/api/scenario'
import profileApi from '@/api/profile'
import { useUserStore } from '@/store/user'
import manifest from '@/manifest.json'

const userStore = useUserStore()

const appVersion = manifest.versionName
const loading = ref(true)
const showNicknamePopup = ref(false)
const editingNickname = ref('')
const hasAssessment = ref(false)
const assessmentResult = ref(null)
const assessmentCount = ref(0)

const weeklyStats = ref({})
const partnerMatched = ref(false)
const partnerInvited = ref(false)
const partnerStyleLabel = ref('')
const receivedInvite = ref(false)
const receivedPartnerStyle = ref('')
const partnerMatchId = ref('')

const showShareModal = ref(false)
const showAbout = ref(false)
const showBindModal = ref(false)
const bindInviteCode = ref('')
const bindSubmitting = ref(false)
const inviteCode = ref('')
const FAMILY_MEETING_APPID = 'wx55340aa5e9d3729c'

// 从 storage 恢复本地缓存
onMounted(async () => {
  await loadData()
})

// 每次切换到"我的"Tab 时刷新数据（确保从其他页面回来后统计数字是最新的）
onShow(async () => {
  await loadMatchStatus()
  // 轻量刷新统计数字（不重新加载评估结果）
  try {
    const statsRes = await getWeeklySummary()
    if (statsRes && statsRes.data) weeklyStats.value = statsRes.data
  } catch (_) {}
})

async function loadData() {
  loading.value = true
  try {
    const res = await getLatestAssessment()
    if (res && res.data) {
      hasAssessment.value = true
      assessmentResult.value = res.data
      assessmentCount.value = res.data.assessmentCount || 1

      // 加载每周统计
      try {
        const statsRes = await getWeeklySummary()
        if (statsRes && statsRes.data) weeklyStats.value = statsRes.data
      } catch (_) {}
    } else {
      hasAssessment.value = false
    }

    // 从服务端获取匹配状态
    await loadMatchStatus()
  } catch (e) {
    console.warn('[父母型格] 加载数据失败:', e)
    // 从本地缓存恢复
    const cached = uni.getStorageSync('assessment_result')
    if (cached) {
      hasAssessment.value = true
      assessmentResult.value = cached
    }
    checkLocalInviteState()
  } finally {
    loading.value = false
  }
}

/**
 * 从服务端获取匹配状态（服务端唯一真相来源）。
 * 服务端返回 none 时回退到本地缓存（覆盖 pending_received 场景）。
 */
async function loadMatchStatus() {
  try {
    const res = await getMyMatchStatus()
    if (!res || !res.data) return

    const d = res.data
    if (d.status === 'matched') {
      partnerMatched.value = true
      partnerMatchId.value = d.matchId || ''
      partnerStyleLabel.value = d.partnerStyleLabel || ''
      // 同步清理本地旧缓存
      uni.removeStorageSync('partner_invited')
      uni.removeStorageSync('match_invite_code')
      uni.removeStorageSync('match_partner_info')
      uni.setStorageSync('partner_match_id', d.matchId)
    } else if (d.status === 'pending_sent') {
      partnerInvited.value = true
      inviteCode.value = d.inviteCode || ''
      uni.setStorageSync('partner_invited', true)
    } else {
      // status = none：回退到本地缓存（覆盖 pending_received 场景）
      checkLocalInviteState()
    }
  } catch (e) {
    console.warn('[父母型格] 获取匹配状态失败，使用本地缓存:', e)
    checkLocalInviteState()
  }
}

// ── 计算属性 ──
const avatarEmoji = computed(() => {
  return userStore.userInfo.avatarUrl || '👨‍👩‍👧'
})

// 打开昵称弹窗时同步当前值
function openNicknamePopup() {
  editingNickname.value = userStore.userInfo.nickname || ''
  showNicknamePopup.value = true
}

async function saveNickname() {
  const name = editingNickname.value.trim()
  if (name) {
    await userStore.updateProfile({ nickname: name })
  }
  showNicknamePopup.value = false
}

const styleLabel = computed(() => {
  if (!assessmentResult.value) return ''
  return assessmentResult.value.primaryLabel || styleLabels[assessmentResult.value.primaryStyle] || ''
})

const styleEmoji = computed(() => {
  const map = {
    authoritative: '🤝',
    authoritarian: '⚓',
    permissive: '☀️',
    uninvolved: '🍃',
    mixed: '🎨'
  }
  return map[assessmentResult.value?.primaryStyle] || '🎨'
})

const styleTagline = computed(() => {
  const map = {
    authoritative: '有规则也有拥抱，孩子心里特有底气',
    authoritarian: '爱得深、盼得切，希望孩子少走弯路',
    permissive: '满满的爱与自由，孩子如沐春风',
    uninvolved: '给孩子空间，相信成长自有节奏',
    mixed: '看情况出招，你的育儿工具箱很丰富'
  }
  return map[assessmentResult.value?.primaryStyle] || ''
})

const styleLabels = {
  authoritative: '温暖引路型',
  authoritarian: '规则掌舵型',
  permissive: '自由暖阳型',
  uninvolved: '从容放手型',
  mixed: '灵活切换型'
}

// ── 操作 ──
async function onChooseAvatar(e) {
  const tempPath = e.detail?.avatarUrl
  if (!tempPath) return
  uni.showLoading({ title: '上传中...' })
  try {
    const uploadRes = await profileApi.uploadAvatar(tempPath)
    const permanentUrl = uploadRes.data?.url || uploadRes.url
    if (permanentUrl) {
      const ok = await userStore.updateProfile({ avatarUrl: permanentUrl })
      if (ok) uni.showToast({ title: '头像已更新', icon: 'success' })
    }
  } catch (err) {
    uni.showToast({ title: '上传失败，请重试', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

function startAssessment() {
  uni.navigateTo({ url: '/subpackages/assessment/assessment' })
}

function goToResult() {
  uni.navigateTo({ url: '/subpackages/assessment/result' })
}

async function doGenerateCode() {
  try {
    const res = await generateMatchCode()
    const code = (res && res.data && res.data.inviteCode) || ''
    if (!code) throw new Error('未获取到邀请码')
    inviteCode.value = code
    showShareModal.value = true
    uni.setStorageSync('partner_invited', true)
    partnerInvited.value = true
    // 复用已有邀请码时提示用户
    if (res.data && res.data.reused) {
      uni.showToast({ title: '已为你复用邀请码，无需重复生成', icon: 'none' })
    }
  } catch (e) {
    console.warn('[父母型格] 生成匹配码失败:', e)
    uni.showToast({ title: '生成邀请码失败，请稍后重试', icon: 'none' })
  }
}

// 从本地缓存检查邀请状态（适用于未完成评估等场景）
function checkLocalInviteState() {
  // 检查是否收到了伴侣邀请（通过邀请码进入）
  const pendingInviteCode = uni.getStorageSync('match_invite_code')
  if (pendingInviteCode) {
    receivedInvite.value = true
    const partnerInfo = uni.getStorageSync('match_partner_info')
    if (partnerInfo) {
      try {
        const info = JSON.parse(partnerInfo)
        receivedPartnerStyle.value = info.userAStyleLabel || ''
      } catch (_) {}
    }
  }
  // 检查是否已发出邀请
  const invited = uni.getStorageSync('partner_invited')
  if (invited) partnerInvited.value = true
}

function clearReceivedInvite() {
  uni.removeStorageSync('match_invite_code')
  uni.removeStorageSync('match_partner_info')
  receivedInvite.value = false
  receivedPartnerStyle.value = ''
}

function openBindModal() {
  bindInviteCode.value = ''
  showBindModal.value = true
}

async function doBindMatch() {
  const code = bindInviteCode.value.trim().toUpperCase()
  if (!code || code.length < 4) {
    uni.showToast({ title: '请输入有效的邀请码', icon: 'none' })
    return
  }
  bindSubmitting.value = true
  try {
    const res = await bindMatch(code)
    if (res && res.data) {
      showBindModal.value = false
      uni.showToast({ title: '绑定成功！', icon: 'success' })
      // 刷新匹配状态
      await loadMatchStatus()
    }
  } catch (e) {
    console.warn('[父母型格] 绑定伴侣失败:', e)
    uni.showToast({ title: '绑定失败，请检查邀请码是否正确', icon: 'none' })
  } finally {
    bindSubmitting.value = false
  }
}

function copyInviteCode() {
  uni.setClipboardData({
    data: inviteCode.value,
    success: () => {
      uni.showToast({ title: '已复制邀请码', icon: 'success' })
      showShareModal.value = false
    }
  })
}

function goToMatchReport() {
  if (partnerMatchId.value) {
    uni.navigateTo({ url: `/subpackages/match/match-report?matchId=${partnerMatchId.value}` })
  }
}

function openFamilyMeeting() {
  // #ifdef MP-WEIXIN
  uni.navigateToMiniProgram({
    appId: FAMILY_MEETING_APPID,
    path: '/pages/chat/chat',
    fail: (err) => {
      console.error('[父母型格] 跳转家晤失败:', err)
    }
  })
  // #endif
}
</script>

<style lang="scss" scoped>
$primary: #4A6CF7;
$primary-light: #EDF1FF;

.page-container {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 90rpx + 24rpx);
  min-height: 100vh;
  background: #F7F8FC;
}

// ── 骨架屏 ──
.skeleton-profile {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  margin-bottom: 24rpx;
}

.skeleton-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  flex-shrink: 0;
}

.skeleton-line {
  height: 22rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  border-radius: 8rpx;
  margin-bottom: 16rpx;
}

.skeleton-label { width: 160rpx; }
.skeleton-style { width: 220rpx; height: 36rpx; }

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

// ── 个人信息卡片 ──
.user-header-card {
  background: linear-gradient(135deg, #4A6CF7, #6B8AFF);
  border-radius: 24rpx;
  padding: 48rpx;
  text-align: center;
  color: #fff;
  margin-bottom: 24rpx;
  position: relative;
  overflow: hidden;
  box-shadow: 0 8rpx 32rpx rgba(74, 108, 247, 0.25);
}

.user-header-card::after {
  content: '';
  position: absolute;
  top: -80rpx;
  right: -60rpx;
  width: 240rpx;
  height: 240rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
}

.user-avatar-btn {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  margin: 0 auto 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 4rpx solid rgba(255, 255, 255, 0.3);
  position: relative;
  z-index: 1;
  padding: 0;
  line-height: 1;
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.avatar-text {
  font-size: 64rpx;
}

.user-nickname {
  font-size: 34rpx;
  font-weight: 700;
  display: block;
  margin-bottom: 8rpx;
  position: relative;
  z-index: 1;
}

.nickname-edit-icon {
  font-size: 26rpx;
  opacity: 0.6;
  font-weight: 400;
}

.user-tagline {
  font-size: 24rpx;
  opacity: 0.7;
  position: relative;
  z-index: 1;
}

// ── 昵称弹窗 ──
.popup-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.popup-box {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx 36rpx;
  width: 560rpx;
}

.popup-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #1a1a1a;
  display: block;
  text-align: center;
  margin-bottom: 24rpx;
}

.nickname-input {
  width: 100%;
  height: 80rpx;
  border: 1px solid #eee;
  border-radius: 16rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  background: #f8f8f8;
  box-sizing: border-box;
  margin-bottom: 24rpx;
}

.popup-actions {
  display: flex;
  gap: 16rpx;
}

.popup-btn {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  border-radius: 16rpx;
  font-size: 28rpx;
  font-weight: 600;
}

.cancel-btn {
  background: #f5f5f5;
  color: #666;
}

.confirm-btn {
  background: $primary;
  color: #fff;
}

// ── 风格画像卡片 ──
.profile-card {
  border-radius: 24rpx;
  padding: 40rpx;
  margin-bottom: 24rpx;
  color: #fff;
  position: relative;
  overflow: hidden;

  &:not(.empty-card):not(.skeleton-profile) {
    .profile-emoji { text-shadow: 0 2rpx 8rpx rgba(0,0,0,0.2); }
    .profile-style-type { text-shadow: 0 2rpx 8rpx rgba(0,0,0,0.2); }
    .profile-tagline { text-shadow: 0 2rpx 6rpx rgba(0,0,0,0.15); }
    .profile-label, .profile-arrow { opacity: 0.9; text-shadow: 0 1rpx 4rpx rgba(0,0,0,0.15); }
    .profile-action-row text { color: rgba(255,255,255,0.9); text-shadow: 0 1rpx 4rpx rgba(0,0,0,0.15); }
    .profile-action-row { border-top-color: rgba(255,255,255,0.15); }
  }
}
.profile-card.style-authoritative {
  background: linear-gradient(135deg, #4A6CF7, #6B8AFF);
}
.profile-card.style-authoritarian {
  background: linear-gradient(135deg, #3B5998, #5B7EC7);
}
.profile-card.style-permissive {
  background: linear-gradient(135deg, #E07B3C, #F0A060);
}
.profile-card.style-uninvolved {
  background: linear-gradient(135deg, #5A7D6C, #7A9D8C);
}
.profile-card.style-mixed {
  background: linear-gradient(135deg, #6B4EBF, #9578E8);
}

// 默认渐变（兼容未匹配到风格的情况）
.profile-card:not([class*='style-']) {
  background: linear-gradient(135deg, #4A6CF7, #6B8AFF);
}

.profile-card.empty-card {
  background: #fff !important;
  color: #333;

  .profile-label { color: #333; font-weight: 600; }
  .profile-tagline { color: #888; }
  .profile-arrow { color: #ccc; }
}

.profile-inner {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.profile-emoji {
  font-size: 64rpx;
  flex-shrink: 0;
}

.profile-info {
  flex: 1;
  min-width: 0;
}

.profile-label {
  font-size: 24rpx;
  opacity: 0.8;
  display: block;
  margin-bottom: 8rpx;
}

.profile-style-type {
  font-size: 40rpx;
  font-weight: 700;
  display: block;
  margin-bottom: 8rpx;
}

.profile-tagline {
  font-size: 24rpx;
  opacity: 0.85;
  display: block;
  line-height: 1.4;
}

.profile-arrow {
  font-size: 40rpx;
  opacity: 0.6;
  flex-shrink: 0;
}

.profile-action-row {
  margin-top: 24rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid rgba(255, 255, 255, 0.25);
  text-align: right;
}

.profile-action-row text {
  font-size: 24rpx;
  opacity: 0.9;
}

.empty-card .profile-action-row {
  border-top-color: rgba($primary, 0.15);
}

.empty-card .profile-action-row text {
  color: $primary;
  opacity: 1;
}

// ── 通用 Section Card ──
.section-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
  display: block;
  margin-bottom: 20rpx;
}

// ── 伴侣匹配 ──
.partner-matched {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.partner-row {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-bottom: 24rpx;
}

.partner-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.partner-role {
  font-size: 24rpx;
  color: #999;
}

.partner-style-tag {
  font-size: 28rpx;
  font-weight: 600;
  color: $primary;
  background: $primary-light;
  padding: 6rpx 20rpx;
  border-radius: 8rpx;
}

.partner-tag {
  color: #F59E0B;
  background: #FFF7ED;
}

.vs-icon {
  font-size: 40rpx;
  color: #ddd;
  font-weight: 300;
}

.partner-report-btn {
  padding: 16rpx 48rpx;
  background: $primary;
  border-radius: 32rpx;
}

.partner-report-btn text {
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
}

// 等待中
.partner-waiting {
  text-align: center;
  padding: 16rpx 0;
}

.waiting-icon {
  font-size: 48rpx;
  display: block;
  margin-bottom: 12rpx;
}

.waiting-text {
  font-size: 26rpx;
  color: #999;
  display: block;
  margin-bottom: 12rpx;
}

.waiting-sub {
  font-size: 26rpx;
  color: $primary;
  font-weight: 600;
  display: block;
  margin-bottom: 20rpx;
}

.invite-actions {
  display: flex;
  gap: 16rpx;
  justify-content: center;
}

.invite-again-btn {
  display: inline-block;
  padding: 12rpx 32rpx;
  border: 1rpx solid $primary;
  border-radius: 24rpx;
}

.invite-again-btn text {
  font-size: 24rpx;
  color: $primary;
}

// 邀请
.partner-invite {
  text-align: center;
  padding: 12rpx 0;
}

.invite-desc {
  font-size: 26rpx;
  color: #999;
  display: block;
  margin-bottom: 20rpx;
}

.invite-btn {
  display: inline-block;
  padding: 18rpx 40rpx;
  background: $primary;
  border-radius: 32rpx;
}

.invite-btn text {
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
}

.bind-entry {
  margin-top: 20rpx;
  padding: 12rpx 0;
}

.bind-entry-text {
  font-size: 24rpx;
  color: #999;
}

/* ── 数据卡片 ── */
.stats-row {
  display: flex;
  gap: 12rpx;
  margin-bottom: 24rpx;
}

.stat-item {
  flex: 1;
  text-align: center;
  padding: 24rpx 8rpx;
  background: #fff;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}

.stat-num {
  font-size: 36rpx;
  font-weight: 700;
  color: $primary;
  display: block;
  margin-bottom: 4rpx;
}

.stat-label {
  font-size: 22rpx;
  color: #999;
}

/* ── 菜单区 ── */
.menu-section {
  background: #fff;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 24rpx 28rpx;
  border-bottom: 1rpx solid #f5f5f5;

  &:last-child { border-bottom: none; }
}

.menu-icon {
  font-size: 32rpx;
  margin-right: 16rpx;
}

.menu-label {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.menu-arrow {
  font-size: 32rpx;
  color: #ccc;
}

.contact-btn {
  display: flex;
  align-items: center;
  margin: 0;
  padding: 24rpx 28rpx;
  background: #fff;
  border-radius: 0;
  font-size: inherit;
  line-height: inherit;
  width: 100%;
  box-sizing: border-box;
  text-align: left; // 覆盖微信 button 默认的 text-align: center

  &::after { border: none; }
}

.menu-item-active { background: #f5f5f5; }

/* ── 分享码弹窗 ── */
.share-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.share-modal {
  background: #fff;
  border-radius: 24rpx;
  padding: 48rpx 40rpx;
  width: 580rpx;
  text-align: center;
}

.share-modal-title {
  font-size: 34rpx;
  font-weight: 700;
  color: #1a1a1a;
  display: block;
  margin-bottom: 8rpx;
}

.share-modal-desc {
  font-size: 26rpx;
  color: #999;
  display: block;
  margin-bottom: 32rpx;
}

.share-code-box {
  background: $primary-light;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  border: 2rpx dashed $primary;
}

.share-code {
  font-size: 44rpx;
  font-weight: 700;
  color: $primary;
  letter-spacing: 6rpx;
}

.share-modal-hint {
  margin-bottom: 32rpx;
}

.share-modal-hint text {
  font-size: 24rpx;
  color: #bbb;
  line-height: 1.5;
}

.share-modal-btn {
  padding: 22rpx;
  background: $primary;
  border-radius: 16rpx;
  margin-bottom: 16rpx;
}

.share-modal-btn text {
  color: #fff;
  font-size: 30rpx;
  font-weight: 600;
}

.share-modal-close {
  padding: 16rpx;
}

.share-modal-close text {
  font-size: 26rpx;
  color: #999;
}

/* ── 关于弹窗 ── */
.about-modal {
  background: #fff;
  border-radius: 24rpx;
  padding: 48rpx 40rpx 32rpx;
  width: 560rpx;
  text-align: center;
}

.about-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a1a;
  display: block;
  margin-bottom: 16rpx;
}

.about-desc {
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
  display: block;
  margin-bottom: 24rpx;
}

.about-version {
  font-size: 24rpx;
  color: #bbb;
  display: block;
  margin-bottom: 32rpx;
}

.about-close {
  padding: 16rpx 48rpx;
  background: $primary;
  border-radius: 32rpx;
  display: inline-block;
}

.about-close text {
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
}
</style>
