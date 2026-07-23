<template>
  <view class="page">
    <view class="header-bar"><text class="header-title">我的</text></view>

    <scroll-view class="content" scroll-y>
      <!-- User Card -->
      <view class="user-card">
        <button class="avatar-btn" open-type="chooseAvatar" @chooseavatar="onChooseAvatar">
          <image v-if="userStore.userInfo.avatarUrl" class="avatar-img" :src="userStore.userInfo.avatarUrl" mode="aspectFill" />
          <text v-else class="avatar-text">{{ initial }}</text>
        </button>
        <text class="user-name" @click="showNicknamePopup = true">{{ userStore.userInfo.nickname || '家晤用户' }}<text class="edit-hint"> 编辑</text><text class="seed-badge" v-if="seedStatus === 'approved'">种子</text></text>
        <text class="user-tagline">每日家晤，让爱清晰</text>
      </view>

      <!-- Nickname Popup -->
      <view class="overlay" v-if="showNicknamePopup" @click="showNicknamePopup = false">
        <view class="popup" @click.stop>
          <text class="popup-title">修改昵称</text>
          <input class="popup-input" type="nickname" :value="userStore.userInfo.nickname" @blur="onNicknameBlur" @confirm="onNicknameConfirm" placeholder="输入昵称" focus />
          <view class="popup-btns">
            <view class="popup-btn cancel" @click="showNicknamePopup = false">取消</view>
            <view class="popup-btn confirm" @click="showNicknamePopup = false">完成</view>
          </view>
        </view>
      </view>

      <!-- Menu -->
      <view class="menu">
        <button class="menu-item share-btn" open-type="share" hover-class="menu-active">
          <view class="mi-left"><text class="mi-label">分享给好友</text><text class="mi-sub">每日分享可获额外对话次数</text></view>
          <view class="mi-right"><text class="mi-badge" v-if="shareStatus && !shareStatus.sharedToday">+{{ shareStatus.rewardCount }}</text><text class="mi-arrow">›</text></view>
        </button>
        <button class="menu-item" open-type="contact" hover-class="menu-active">
          <view class="mi-left"><text class="mi-label">联系客服</text><text class="mi-sub">遇到问题？随时联系我们</text></view><text class="mi-arrow">›</text>
        </button>
        <view class="menu-item" @click="goToPage('/subpackages/profile/conversation-history')"><text class="mi-label">对话历史</text><text class="mi-arrow">›</text></view>
        <view class="menu-item" @click="goToPage('/subpackages/profile/weekly-reports')"><text class="mi-label">成长周报</text><text class="mi-arrow">›</text></view>
        <view class="menu-item menu-hl" @click="openParentType">
          <view class="mi-left"><text class="mi-label">育儿风格实验室</text><text class="mi-sub">发现你的育儿风格，每日场景练习</text></view>
          <text class="mi-badge new-badge">NEW</text><text class="mi-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToPage('/subpackages/profile/my-favorites')"><text class="mi-label">收藏洞察</text><text class="mi-arrow">›</text></view>
        <view class="menu-item" @click="goToPage('/subpackages/profile/child-profile')"><text class="mi-label">孩子资料</text><text class="mi-arrow">›</text></view>
        <view class="menu-item" @click="goToPage('/subpackages/profile/ai-profile')"><text class="mi-label">AI 了解的我</text><text class="mi-arrow">›</text></view>
        <view class="menu-item" @click="goToPage('/subpackages/profile/settings')"><text class="mi-label">系统设置</text><text class="mi-arrow">›</text></view>
        <view class="menu-item" @click="goToPage('/subpackages/profile/about')"><text class="mi-label">关于家晤</text><text class="mi-arrow">›</text></view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow, onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import profileApi from '@/api/profile'
import shareApi from '@/api/share'
import { getSeedStatus } from '@/api/recruitment'
const userStore = useUserStore()

const showNicknamePopup = ref(false); const seedStatus = ref(''); const shareStatus = ref(null)

const initial = computed(() => { const name = userStore.userInfo.nickname; return name ? name.charAt(0) : '我' })

onMounted(async () => { if (!userStore.isInitialized) userStore.restoreFromStorage(); fetchSeedStatus(); fetchShareStatus() })
onShow(async () => { fetchShareStatus() })

async function fetchSeedStatus() { try { const res = await getSeedStatus(); seedStatus.value = res?.data?.seedStatus || '' } catch (_) {} }
async function fetchShareStatus() { try { const res = await shareApi.getShareStatus(); if (res && res.data) shareStatus.value = res.data } catch (_) {} }
async function onChooseAvatar(e) { const tempPath = e.detail?.avatarUrl; if (!tempPath) return; uni.showLoading({ title: '上传中...' }); try { const uploadRes = await profileApi.uploadAvatar(tempPath); const permanentUrl = uploadRes.data?.url || uploadRes.url; if (permanentUrl) { const ok = await userStore.updateProfile({ avatarUrl: permanentUrl }); if (ok) uni.showToast({ title: '头像已更新', icon: 'success' }) } } catch (err) { uni.showToast({ title: '上传失败', icon: 'none' }) } finally { uni.hideLoading() } }
function onNicknameBlur(e) { const val = e.detail?.value?.trim(); if (val) userStore.updateProfile({ nickname: val }) }
function onNicknameConfirm(e) { const val = e.detail?.value?.trim(); if (val) userStore.updateProfile({ nickname: val }) }
function goToPage(url) { uni.navigateTo({ url }) }
function openParentType() { uni.navigateToMiniProgram({ appId: 'wxc2208ee33835b8fe', path: '/pages/index/index', fail: (err) => { console.error('[家晤] 跳转父母型格失败:', err) } }) }
onShareAppMessage(() => ({ title: '每日家晤，让爱清晰', path: '/pages/chat/chat', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png` }))
onShareTimeline(() => ({ title: '每日家晤，让爱清晰', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png` }))
</script>

<style lang="scss" scoped>
.page { display: flex; flex-direction: column; height: 100vh; background: $bg; }
.header-bar { flex-shrink: 0; background: $surface; border-bottom: 1px solid $border-soft; height: 88rpx; display: flex; align-items: center; justify-content: center; }
.header-title { font-size: var(--font-xl); font-weight: 700; color: $fg; letter-spacing: -0.01em; }
.content { flex: 1; overflow-y: auto; padding: 24rpx; }

// ── User Card ──
.user-card { background: $surface; border: 1px solid $border-soft; border-radius: var(--radius-lg); padding: 48rpx 32rpx 36rpx; text-align: center; margin-bottom: 24rpx; box-shadow: 0 2px 12px rgba(45,36,32,0.04); }
.avatar-btn { width: 128rpx; height: 128rpx; border-radius: 50%; background: $accent-soft; border: 3px solid $accent; margin: 0 auto 20rpx; display: flex; align-items: center; justify-content: center; padding: 0; line-height: 1; }
.avatar-img { width: 100%; height: 100%; border-radius: 50%; }
.avatar-text { font-size: 52rpx; color: $accent; font-weight: 700; }
.user-name { font-size: 34rpx; font-weight: 700; color: $fg; letter-spacing: -0.01em; display: block; margin-bottom: 6rpx; }
.edit-hint { font-size: 24rpx; color: $accent; font-weight: 450; }
.seed-badge { display: inline-block; padding: 2rpx 12rpx; background: $success-soft; color: $success; border-radius: var(--radius-full); font-size: 20rpx; font-weight: 600; margin-left: 8rpx; }
.user-tagline { font-size: 24rpx; color: $muted; letter-spacing: 0.01em; }

// ── Popup ──
.overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: var(--overlay); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.popup { background: $surface; border-radius: 24rpx; padding: 40rpx 36rpx; width: 560rpx; }
.popup-title { font-size: 32rpx; font-weight: 700; color: $fg; letter-spacing: -0.01em; display: block; text-align: center; margin-bottom: 24rpx; }
.popup-input { width: 100%; height: 80rpx; border: 1.5px solid $border; border-radius: var(--radius-md); padding: 0 24rpx; font-size: 28rpx; background: $bg; box-sizing: border-box; margin-bottom: 24rpx; }
.popup-btns { display: flex; gap: 16rpx; }
.popup-btn { flex: 1; text-align: center; padding: 22rpx 0; border-radius: var(--radius-full); font-size: 28rpx; font-weight: 600; letter-spacing: 0.02em; }
.cancel { background: $bg; color: $fg; border: 1.5px solid $border; }
.confirm { background: $accent; color: #ffffff; }

// ── Menu ──
.menu { background: $surface; border: 1px solid $border-soft; border-radius: var(--radius-lg); overflow: hidden; box-shadow: 0 2px 8px rgba(45,36,32,0.03); }
.menu-item { display: flex; align-items: center; padding: 28rpx 24rpx; border-bottom: 1px solid $border-soft; font-size: 28rpx; color: $fg; &:last-child { border-bottom: none; } }
.menu-active { background: $bg; }
.menu-hl { background: $accent-soft; }
.mi-left { flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 4rpx; }
.mi-label { font-size: 28rpx; color: $fg; }
.mi-sub { font-size: 22rpx; color: $muted; letter-spacing: 0.01em; }
.mi-right { display: flex; align-items: center; gap: 8rpx; margin-left: 12rpx; }
.mi-arrow { font-size: 34rpx; color: $border; }
.mi-badge { padding: 4rpx 14rpx; background: $accent-soft; color: $accent; border-radius: var(--radius-full); font-size: 22rpx; font-weight: 600; }
.new-badge { background: $danger-soft; color: $danger; }
.share-btn { display: flex; align-items: center; margin: 0; padding: 28rpx 24rpx; background: $surface; border-radius: 0; font-size: inherit; line-height: inherit; width: 100%; box-sizing: border-box; text-align: left; &::after { border: none; } }
</style>
