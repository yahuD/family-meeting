<template>
  <view class="page-container">
    <!-- 个人信息卡片 — 虚线头像圈 -->
    <view class="user-header">
      <button class="avatar-btn" open-type="chooseAvatar" @chooseavatar="onChooseAvatar">
        <image v-if="userStore.userInfo.avatarUrl" class="avatar-image" :src="userStore.userInfo.avatarUrl" mode="aspectFill" />
        <text v-else class="avatar-placeholder">{{ initial }}</text>
      </button>
      <text class="user-nickname" @click="openNicknamePopup">
        {{ userStore.userInfo.nickname || '父母型格用户' }}
        <text class="nickname-edit">
          <AppIcon name="pencil-doodle" :size="16" color="#E8815A" />
        </text>
      </text>
      <text class="user-tagline">懂你，不定义你</text>
    </view>

    <!-- 昵称弹窗 -->
    <view class="overlay" v-if="showNicknamePopup" @click="showNicknamePopup = false">
      <view class="popup-box" @click.stop>
        <text class="popup-title">修改昵称</text>
        <input class="nickname-input" type="nickname" v-model="editingNickname" placeholder="输入昵称" focus />
        <view class="popup-actions">
          <view class="popup-btn cancel-btn" @click="showNicknamePopup = false">取消</view>
          <view class="popup-btn confirm-btn" @click="saveNickname">完成</view>
        </view>
      </view>
    </view>

    <!-- 风格画像卡片 — 顶部彩色铅笔涂抹 -->
    <view class="card profile-card card-tilt-left" v-if="hasAssessment && assessmentResult" :class="'style-' + (assessmentResult.primaryStyle || 'mixed')" @click="goToResult">
      <view class="profile-inner">
        <view class="profile-icon">
          <AppIcon name="style" :size="38" color="#E8815A" />
        </view>
        <view class="profile-info">
          <text class="profile-label">你的育儿风格</text>
          <text class="profile-style-type">{{ styleLabel }}</text>
          <text class="profile-tagline">{{ styleTagline }}</text>
        </view>
        <AppIcon name="chevron-right" :size="22" color="#C4A882" />
      </view>
    </view>

    <view class="card profile-card profile-empty card-tilt-left" v-else-if="!loading" @click="startAssessment">
      <view class="profile-inner">
        <view class="profile-icon profile-icon-empty">
          <AppIcon name="search" :size="34" color="#8b7d72" />
        </view>
        <view class="profile-info">
          <text class="profile-label">认识一下你的育儿风格</text>
          <text class="profile-tagline">花 2 分钟，让 AI 的建议更懂你</text>
        </view>
        <AppIcon name="chevron-right" :size="22" color="#C4A882" />
      </view>
    </view>

    <!-- 加载骨架 -->
    <view class="card sketchy-skeleton card-tilt-left" v-else>
      <view class="skel-row">
        <view class="skel-avatar"></view>
        <view class="skel-info">
          <view class="skel-line skel-label"></view>
          <view class="skel-line skel-style-name"></view>
        </view>
      </view>
    </view>

    <!-- 成长雷达图 — 7 维太阳光芒图 -->
    <view class="radar-section" v-if="!loading">
      <RadarChart
        :dimensions="radarDimensions"
        :avatarUrl="userStore.userInfo.avatarUrl"
        :showGuide="showRadarGuide"
        clickable
        @avatarChange="onChooseAvatar"
        @dimensionClick="onRadarDimensionClick"
        @guideAction="goToIndex"
      />
    </view>
    <view class="card sketchy-skeleton card-tilt-left" v-else style="height: 560rpx;">
      <view class="skel-row" style="align-items:center;justify-content:center;height:100%;">
        <view class="skel-avatar" style="width:108rpx;height:108rpx;border-radius:50%;" />
      </view>
    </view>

    <!-- 伴侣匹配 — 涂鸦风格 -->
    <view class="card section-card card-tilt-right">
      <text class="section-title">
        <AppIcon name="heart-doodle" :size="20" color="#E8815A" />
        伴侣匹配
      </text>

      <view v-if="partnerMatched" class="partner-matched">
        <view class="partner-row">
          <view class="partner-item">
            <text class="partner-role">你</text>
            <text class="partner-tag mine">{{ styleLabel }}</text>
          </view>
          <AppIcon name="match" :size="24" color="#C4A882" />
          <view class="partner-item">
            <text class="partner-role">伴侣</text>
            <text class="partner-tag partner">{{ partnerStyleLabel }}</text>
          </view>
        </view>
        <view class="btn-primary partner-report-btn" @click="goToMatchReport">
          <AppIcon name="star-outline" :size="18" color="#fff" />
          <text>查看匹配报告</text>
        </view>
      </view>

      <view v-else-if="receivedInvite" class="partner-waiting">
        <text class="waiting-text">伴侣邀请你进行风格匹配</text>
        <text class="waiting-sub" v-if="receivedPartnerStyle">伴侣的风格：{{ receivedPartnerStyle }}</text>
        <view class="invite-actions">
          <view class="btn-primary invite-accept-btn" @click="startAssessment">
            <AppIcon name="sparkle" :size="16" color="#fff" />
            <text>开始评估</text>
          </view>
          <view class="btn-outline invite-ignore-btn" @click="clearReceivedInvite">
            <text>忽略</text>
          </view>
        </view>
      </view>

      <view v-else-if="partnerInvited" class="partner-waiting">
        <text class="waiting-text">已发送邀请，等待伴侣完成评估</text>
        <view class="btn-outline invite-retry-btn" @click="doGenerateCode">
          <text>再次邀请</text>
        </view>
      </view>

      <view v-else class="partner-invite">
        <text class="invite-desc">邀请伴侣测一测，看看你们的匹配度</text>
        <view class="btn-primary invite-btn" @click="doGenerateCode">
          <AppIcon name="heart-doodle" :size="18" color="#fff" />
          <text>邀请伴侣测一测</text>
        </view>
        <view v-if="hasAssessment" class="bind-entry" @click="openBindModal">
          <text class="bind-entry-text">伴侣已测过？绑定已有账号</text>
        </view>
      </view>
    </view>

    <!-- 菜单 — 波浪分隔线 -->
    <view class="menu-section">
      <view class="menu-item" @click="startAssessment">
        <text class="menu-label">重新评估</text>
        <AppIcon name="chevron-right" :size="18" color="#C4A882" />
      </view>
      <view class="doodle-menu-divider" />
      <view class="menu-item" @click="openFamilyMeeting">
        <text class="menu-label">育儿困惑？问家晤</text>
        <AppIcon name="chat-bubble-doodle" :size="18" color="#7EA8C7" />
      </view>
      <view class="doodle-menu-divider" />
      <button class="menu-item contact-btn" open-type="contact" hover-class="menu-item-active">
        <text class="menu-label">联系客服</text>
        <AppIcon name="chevron-right" :size="18" color="#C4A882" />
      </button>
      <view class="doodle-menu-divider" />
      <view class="menu-item" @click="showAbout = true">
        <text class="menu-label">关于父母型格</text>
        <AppIcon name="chevron-right" :size="18" color="#C4A882" />
      </view>
    </view>

    <!-- 绑定伴侣弹窗 -->
    <view class="overlay" v-if="showBindModal" @click="showBindModal = false">
      <view class="modal-box" @click.stop>
        <text class="modal-title">绑定已有伴侣</text>
        <text class="modal-desc">输入伴侣的邀请码，立即建立匹配关系</text>
        <input class="code-input" v-model="bindInviteCode" placeholder="输入 6 位邀请码" maxlength="6" />
        <view class="btn-primary modal-btn" @click="doBindMatch">
          <text>{{ bindSubmitting ? '绑定中...' : '立即绑定' }}</text>
        </view>
        <view class="modal-close" @click="showBindModal = false">
          <text>取消</text>
        </view>
      </view>
    </view>

    <!-- 关于弹窗 -->
    <view class="overlay" v-if="showAbout" @click="showAbout = false">
      <view class="modal-box about-modal" @click.stop>
        <text class="about-title">父母型格</text>
        <text class="about-desc">发现你的育儿风格，通过每日场景训练优化亲子沟通方式。</text>
        <text class="about-version">版本 {{ appVersion }}</text>
        <view class="btn-primary about-close" @click="showAbout = false">
          <text>关闭</text>
        </view>
      </view>
    </view>

    <!-- 分享码弹窗 -->
    <view class="overlay" v-if="showShareModal" @click="showShareModal = false">
      <view class="modal-box share-modal" @click.stop>
        <text class="modal-title">邀请伴侣</text>
        <text class="modal-desc">将此邀请码发送给伴侣</text>
        <view class="code-box">
          <text class="code-text">{{ inviteCode }}</text>
        </view>
        <text class="code-hint">请伴侣在小程序首页点击"收到伴侣邀请"入口，输入此码开始评估</text>
        <view class="btn-primary modal-btn" @click="copyInviteCode">
          <text>复制邀请码</text>
        </view>
        <view class="modal-close" @click="showShareModal = false">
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
import profileApi, { getRadarData } from '@/api/profile'
import { useUserStore } from '@/store/user'
import AppIcon from '@/components/app-icon/app-icon.vue'
import RadarChart from '@/components/radar-chart/radar-chart.vue'
import manifest from '@/manifest.json'

const userStore = useUserStore()
const appVersion = manifest.versionName
const loading = ref(true)
const showNicknamePopup = ref(false)
const editingNickname = ref('')
const hasAssessment = ref(false)
const assessmentResult = ref(null)
const assessmentCount = ref(0)
const radarDimensions = ref({})

// 是否显示新用户引导：有评估但训练数据几乎为零
const showRadarGuide = computed(() => {
  const dims = radarDimensions.value
  if (!dims || !dims.styleAwareness || dims.styleAwareness < 1) return false // 未评估
  const scenarioPractice = dims.scenarioPractice || 0
  const strategyCollection = dims.strategyCollection || 0
  return scenarioPractice < 0.5 && strategyCollection < 0.5
})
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

const dataReady = ref(false)
onMounted(async () => { await loadData(); dataReady.value = true })
onShow(async () => {
  if (!dataReady.value) return  // onMounted 的 loadData 已覆盖首次加载
  // 回访时并行刷新匹配状态和训练统计，任一失败不影响另一个
  Promise.allSettled([
    loadMatchStatus(),
    getRadarData().then(res => { if (res && res.data && res.data.dimensions) radarDimensions.value = res.data.dimensions }).catch(() => {})
  ])
})

async function loadData() {
  loading.value = true
  try {
    const res = await getLatestAssessment()
    if (res && res.data) { hasAssessment.value = true; assessmentResult.value = res.data; assessmentCount.value = res.data.assessmentCount || 1; try { const radarRes = await getRadarData(); if (radarRes && radarRes.data && radarRes.data.dimensions) radarDimensions.value = radarRes.data.dimensions } catch (_) {} }
    else { hasAssessment.value = false }
    await loadMatchStatus()
  } catch (e) { console.warn('[父母型格] 加载数据失败:', e); const cached = uni.getStorageSync('assessment_result'); if (cached) { hasAssessment.value = true; assessmentResult.value = cached }; checkLocalInviteState() }
  finally { loading.value = false }
}

async function loadMatchStatus() {
  try {
    const res = await getMyMatchStatus(); if (!res || !res.data) return
    const d = res.data
    if (d.status === 'matched') { partnerMatched.value = true; partnerMatchId.value = d.matchId || ''; partnerStyleLabel.value = d.partnerStyleLabel || ''; uni.removeStorageSync('partner_invited'); uni.removeStorageSync('match_invite_code'); uni.removeStorageSync('match_partner_info'); uni.setStorageSync('partner_match_id', d.matchId) }
    else if (d.status === 'pending_sent') { partnerInvited.value = true; inviteCode.value = d.inviteCode || ''; uni.setStorageSync('partner_invited', true) }
    else { checkLocalInviteState() }
  } catch (e) { console.warn('[父母型格] 获取匹配状态失败，使用本地缓存:', e); checkLocalInviteState() }
}

const initial = computed(() => { const name = userStore.userInfo.nickname; return name ? name.charAt(0) : '我' })
function openNicknamePopup() { editingNickname.value = userStore.userInfo.nickname || ''; showNicknamePopup.value = true }
async function saveNickname() { const name = editingNickname.value.trim(); if (name) { await userStore.updateProfile({ nickname: name }) }; showNicknamePopup.value = false }
const styleLabel = computed(() => { if (!assessmentResult.value) return ''; return assessmentResult.value.primaryLabel || styleLabels[assessmentResult.value.primaryStyle] || '' })
const styleTagline = computed(() => { const map = { authoritative: '有规则也有拥抱，孩子心里特有底气', authoritarian: '爱得深、盼得切，希望孩子少走弯路', permissive: '满满的爱与自由，孩子如沐春风', uninvolved: '给孩子空间，相信成长自有节奏', mixed: '看情况出招，你的育儿工具箱很丰富' }; return map[assessmentResult.value?.primaryStyle] || '' })
const styleLabels = { authoritative: '温暖引路型', authoritarian: '规则掌舵型', permissive: '自由暖阳型', uninvolved: '从容放手型', mixed: '灵活切换型' }

async function onChooseAvatar(e) {
  const tempPath = e.detail?.avatarUrl; if (!tempPath) return; uni.showLoading({ title: '上传中...' })
  try { const uploadRes = await profileApi.uploadAvatar(tempPath); const permanentUrl = uploadRes.data?.url || uploadRes.url; if (permanentUrl) { const ok = await userStore.updateProfile({ avatarUrl: permanentUrl }); if (ok) uni.showToast({ title: '头像已更新', icon: 'success' }) } }
  catch (err) { uni.showToast({ title: '上传失败，请重试', icon: 'none' }) } finally { uni.hideLoading() }
}

function goToIndex() { uni.switchTab({ url: '/pages/index/index' }) }
function startAssessment() { uni.navigateTo({ url: '/subpackages/assessment/assessment' }) }
function goToResult() { uni.navigateTo({ url: '/subpackages/assessment/result' }) }
async function doGenerateCode() { try { const res = await generateMatchCode(); const code = (res && res.data && res.data.inviteCode) || ''; if (!code) throw new Error('未获取到邀请码'); inviteCode.value = code; showShareModal.value = true; uni.setStorageSync('partner_invited', true); partnerInvited.value = true; if (res.data && res.data.reused) { uni.showToast({ title: '已为你复用邀请码，无需重复生成', icon: 'none' }) } } catch (e) { console.warn('[父母型格] 生成匹配码失败:', e); uni.showToast({ title: '生成邀请码失败，请稍后重试', icon: 'none' }) } }
function checkLocalInviteState() { const pendingInviteCode = uni.getStorageSync('match_invite_code'); if (pendingInviteCode) { receivedInvite.value = true; const partnerInfo = uni.getStorageSync('match_partner_info'); if (partnerInfo) { try { const info = JSON.parse(partnerInfo); receivedPartnerStyle.value = info.userAStyleLabel || '' } catch (_) {} } }; const invited = uni.getStorageSync('partner_invited'); if (invited) partnerInvited.value = true }
function clearReceivedInvite() { uni.removeStorageSync('match_invite_code'); uni.removeStorageSync('match_partner_info'); receivedInvite.value = false; receivedPartnerStyle.value = '' }
function openBindModal() { bindInviteCode.value = ''; showBindModal.value = true }
async function doBindMatch() { const code = bindInviteCode.value.trim().toUpperCase(); if (!code || code.length < 4) { uni.showToast({ title: '请输入有效的邀请码', icon: 'none' }); return }; bindSubmitting.value = true; try { const res = await bindMatch(code); if (res && res.data) { showBindModal.value = false; uni.showToast({ title: '绑定成功！', icon: 'success' }); await loadMatchStatus() } } catch (e) { console.warn('[父母型格] 绑定伴侣失败:', e); uni.showToast({ title: '绑定失败，请检查邀请码是否正确', icon: 'none' }) } finally { bindSubmitting.value = false } }
function copyInviteCode() { uni.setClipboardData({ data: inviteCode.value, success: () => { uni.showToast({ title: '已复制邀请码', icon: 'success' }); showShareModal.value = false } }) }
function goToMatchReport() { if (partnerMatchId.value) { uni.navigateTo({ url: `/subpackages/match/match-report?matchId=${partnerMatchId.value}` }) } }
function openFamilyMeeting() { uni.navigateToMiniProgram({ appId: FAMILY_MEETING_APPID, path: '/pages/chat/chat', fail: (err) => { console.error('[父母型格] 跳转家晤失败:', err) } }) }

// 雷达图维度点击 → 跳转相关功能页
const DIM_ROUTES = {
  styleAwareness: '/subpackages/assessment/result',
  scenarioPractice: '/pages/index/index',
  emotionalWisdom: '/pages/index/index',
  boundarySetting: '/pages/index/index',
  strategyCollection: '/pages/toolbox/toolbox',
  actionConversion: '/pages/toolbox/toolbox',
  partnerResonance: '/pages/mine/mine'
}
function onRadarDimensionClick(dimKey) {
  const url = DIM_ROUTES[dimKey]
  if (!url) return
  if (url === '/pages/mine/mine') {
    // 已经在"我的"页，滚动到匹配区域
    return
  }
  if (url === '/pages/toolbox/toolbox') {
    uni.switchTab({ url })
  } else if (url.startsWith('/subpackages/')) {
    uni.navigateTo({ url })
  } else if (url.startsWith('/pages/')) {
    uni.switchTab({ url })
  }
}
</script>

<style lang="scss" scoped>
.page-container {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 90rpx + 44rpx);
  min-height: 100vh;
  background: transparent;
}

/* ── 个人信息卡片 ── */
.user-header {
  background: $surface;
  border: var(--border-doodle);
  border-radius: var(--radius-sketchy-lg);
  padding: 52rpx 32rpx 40rpx;
  text-align: center;
  margin-bottom: 24rpx;
  box-shadow: var(--shadow-card);
  transform: rotate(-0.3deg);
}
.avatar-btn {
  width: 136rpx;
  height: 136rpx;
  border-radius: 50%;
  background: $accent-soft;
  border: 3rpx dashed $accent;
  margin: 0 auto 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  line-height: 1;
}
.avatar-image { width: 100%; height: 100%; border-radius: 50%; }
.avatar-placeholder { font-size: 52rpx; color: $accent; font-weight: 700; }
.user-nickname { font-size: 36rpx; font-weight: 700; color: $fg; letter-spacing: var(--tracking-normal); display: block; margin-bottom: 6rpx; }
.nickname-edit { display: inline-flex; align-items: center; margin-left: 6rpx; }
.user-tagline { font-size: 24rpx; color: $muted; letter-spacing: 0.01em; }

/* ── Overlay / 弹窗 ── */
.overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: var(--overlay); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.popup-box { background: $surface; border-radius: var(--radius-sketchy-lg); border: var(--border-doodle); padding: 40rpx 36rpx; width: 560rpx; box-shadow: var(--shadow-doodle-md); }
.popup-title { font-size: 32rpx; font-weight: 700; color: $fg; letter-spacing: var(--tracking-tight); display: block; text-align: center; margin-bottom: 24rpx; }
.nickname-input { width: 100%; height: 80rpx; border: var(--border-doodle-dashed); border-radius: var(--radius-sketchy-sm); padding: 0 24rpx; font-size: 28rpx; background: $bg; box-sizing: border-box; margin-bottom: 24rpx; }
.popup-actions { display: flex; gap: 16rpx; }
.popup-btn { flex: 1; text-align: center; padding: 22rpx 0; border-radius: var(--radius-btn-outline); font-size: 28rpx; font-weight: 600; letter-spacing: var(--tracking-normal); }
.cancel-btn { background: $bg; color: $fg; border: var(--border-doodle-dashed); }
.confirm-btn { background: $accent; color: #ffffff; box-shadow: var(--shadow-btn-press); }

/* ── 骨架 ── */
.sketchy-skeleton { padding: 32rpx; margin-bottom: 24rpx; }
.skel-row { display: flex; align-items: center; gap: 24rpx; }
.skel-avatar { width: 80rpx; height: 80rpx; border-radius: 50%; background: linear-gradient(90deg, $crayon-peach-soft 0%, $crayon-lavender-soft 50%, $crayon-peach-soft 100%); background-size: 300% 100%; animation: crayonShimmer 2s ease-in-out infinite; flex-shrink: 0; }
.skel-line { height: 22rpx; background: linear-gradient(90deg, $crayon-mint-soft 0%, $crayon-sky-soft 50%, $crayon-mint-soft 100%); background-size: 300% 100%; animation: crayonShimmer 2s ease-in-out infinite; border-radius: var(--radius-sketchy-xs); margin-bottom: 16rpx; }
.skel-label { width: 160rpx; }
.skel-style-name { width: 220rpx; height: 34rpx; }

/* ── 风格画像卡 ── */
.profile-card {
  padding: 32rpx;
  margin-bottom: 24rpx;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 6rpx;
    border-radius: 3rpx;
  }

  &.style-authoritative::before { background: $crayon-peach; }
  &.style-authoritarian::before { background: $crayon-lavender; }
  &.style-permissive::before { background: $crayon-warning; }
  &.style-uninvolved::before { background: $crayon-mint; }
  &.style-mixed::before { background: $crayon-sky; }
}
.profile-empty { &::before { background: $border; } }
.profile-inner { display: flex; align-items: center; gap: 24rpx; }
.profile-icon {
  width: 84rpx; height: 84rpx;
  border-radius: var(--radius-sketchy-lg);
  background: $accent-soft;
  border: var(--border-doodle-dashed);
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.profile-icon-empty { background: $bg; }
.profile-info { flex: 1; min-width: 0; }
.profile-label { font-size: 22rpx; color: $muted; letter-spacing: var(--tracking-normal); display: block; margin-bottom: 6rpx; }
.profile-style-type { font-size: 40rpx; font-weight: 700; color: $fg; letter-spacing: var(--tracking-tight); display: block; margin-bottom: 6rpx; }
.profile-tagline { font-size: 24rpx; color: $muted; letter-spacing: 0.01em; display: block; line-height: 1.4; }

/* ── 伴侣匹配 ── */
.section-card { padding: 28rpx; margin-bottom: 16rpx; }
.section-title {
  font-size: 30rpx; font-weight: 700; color: $fg;
  letter-spacing: var(--tracking-tight);
  display: flex; align-items: center; gap: 8rpx;
  margin-bottom: 22rpx;
}
.partner-matched { display: flex; flex-direction: column; align-items: center; }
.partner-row { display: flex; align-items: center; gap: 20rpx; margin-bottom: 24rpx; }
.partner-item { display: flex; flex-direction: column; align-items: center; gap: 8rpx; }
.partner-role { font-size: 24rpx; color: $muted; letter-spacing: var(--tracking-normal); }
.partner-tag {
  font-size: 26rpx; font-weight: 600;
  padding: 8rpx 22rpx;
  border-radius: var(--radius-sketchy-sm);
  letter-spacing: var(--tracking-normal);

  &.mine { color: $crayon-peach; background: $crayon-peach-soft; border: 1.5rpx dashed $crayon-peach; }
  &.partner { color: $crayon-lavender; background: $crayon-lavender-soft; border: 1.5rpx dashed $crayon-lavender; }
}
.partner-report-btn { padding: 22rpx 52rpx; gap: 8rpx; }
.partner-waiting { text-align: center; padding: 16rpx 0; }
.waiting-text { font-size: 26rpx; color: $muted; letter-spacing: 0.01em; display: block; margin-bottom: 12rpx; }
.waiting-sub { font-size: 26rpx; color: $accent; font-weight: 600; display: block; margin-bottom: 22rpx; }
.invite-actions { display: flex; gap: 16rpx; justify-content: center; }
.invite-accept-btn { padding: 20rpx 44rpx; gap: 8rpx; }
.invite-ignore-btn, .invite-retry-btn { padding: 20rpx 36rpx; }
.partner-invite { text-align: center; padding: 12rpx 0; }
.invite-desc { font-size: 26rpx; color: $muted; letter-spacing: 0.01em; display: block; margin-bottom: 22rpx; }
.invite-btn { padding: 22rpx 44rpx; display: inline-flex; gap: 8rpx; }
.bind-entry { margin-top: 22rpx; padding: 12rpx 0; }
.bind-entry-text { font-size: 24rpx; color: $muted; letter-spacing: 0.01em; }

/* ── 成长雷达 — 太阳光芒图 ── */
.radar-section {
  margin-bottom: 24rpx;
  padding: 16rpx;
  background: $surface;
  border-radius: var(--radius-sketchy-md);
  border: 2rpx dashed rgba($color: #C4A882, $alpha: 0.35);
  box-shadow: var(--shadow-doodle-sm);
  transform: rotate(-0.3deg);
}

/* ── 菜单 ── */
.menu-section {
  background: $surface;
  border: var(--border-doodle);
  border-radius: var(--radius-sketchy-lg);
  overflow: hidden;
  box-shadow: var(--shadow-card);
  transform: rotate(0.2deg);
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 30rpx 28rpx;
}
.menu-label { flex: 1; font-size: 28rpx; color: $fg; letter-spacing: 0.01em; }
.doodle-menu-divider {
  height: 4rpx;
  margin: 0 28rpx;
  background: repeating-linear-gradient(90deg, transparent, transparent 4rpx, $border-soft 4rpx, $border-soft 12rpx);
}
.contact-btn {
  display: flex; align-items: center;
  margin: 0; padding: 30rpx 28rpx;
  background: $surface; border-radius: 0;
  font-size: inherit; line-height: inherit;
  width: 100%; box-sizing: border-box; text-align: left;

  &::after { border: none; }
}
.menu-item-active { background: $bg; }

/* ── 弹窗 ── */
.modal-box {
  background: $surface;
  border-radius: var(--radius-sketchy-lg);
  border: var(--border-doodle);
  padding: 48rpx 40rpx;
  width: 580rpx;
  text-align: center;
  box-shadow: var(--shadow-doodle-md);
}
.modal-title { font-size: 34rpx; font-weight: 700; color: $fg; letter-spacing: var(--tracking-tight); display: block; margin-bottom: 8rpx; }
.modal-desc { font-size: 26rpx; color: $muted; letter-spacing: 0.01em; display: block; margin-bottom: 32rpx; }
.code-box {
  background: $accent-soft;
  border: 2rpx dashed $accent;
  border-radius: var(--radius-sketchy-md);
  padding: 32rpx;
  margin-bottom: 20rpx;
}
.code-text { font-size: 48rpx; font-weight: 700; color: $accent; letter-spacing: 8rpx; font-family: var(--font-mono); }
.code-input {
  width: 100%; height: 84rpx;
  border: var(--border-doodle-dashed);
  border-radius: var(--radius-sketchy-md);
  padding: 0 24rpx;
  font-size: 36rpx; font-weight: 700; color: $accent;
  letter-spacing: 8rpx; text-align: center;
  background: $bg; box-sizing: border-box;
  margin-bottom: 32rpx;
}
.code-hint { font-size: 24rpx; color: $muted; line-height: 1.5; display: block; margin-bottom: 32rpx; }
.modal-btn { margin-bottom: 16rpx; }
.modal-close { padding: 16rpx; font-size: 26rpx; color: $muted; letter-spacing: var(--tracking-normal); }

/* ── 关于弹窗 ── */
.about-modal { padding: 48rpx 40rpx 32rpx; width: 560rpx; }
.about-title { font-size: 38rpx; font-weight: 700; color: $fg; letter-spacing: var(--tracking-tight); display: block; margin-bottom: 18rpx; }
.about-desc { font-size: 26rpx; color: $muted; line-height: 1.6; letter-spacing: 0.01em; display: block; margin-bottom: 28rpx; }
.about-version { font-size: 24rpx; color: $muted; display: block; margin-bottom: 36rpx; }
.about-close { padding: 22rpx 56rpx; display: inline-flex; }
</style>
