<template>
  <view class="fm-page">
    <view class="fm-header-bar" :style="{ paddingTop: (statusBarHeight + 12) + 'px' }"><text class="fm-header-title">我的</text></view>

    <scroll-view class="fm-content" scroll-y>
      <!-- User Card - Hero 卡纸风格 -->
      <view class="fm-user-card fm-fade-in">
        <view class="fm-user-doodle-deco">
          <app-icon name="sparkle" :size="36" color="#F0D875" />
        </view>
        <button class="fm-avatar-btn" open-type="chooseAvatar" @chooseavatar="onChooseAvatar">
          <image v-if="userStore.userInfo.avatarUrl" class="fm-avatar-img" :src="userStore.userInfo.avatarUrl" mode="aspectFill" />
          <text v-else class="fm-avatar-text">{{ initial }}</text>
        </button>
        <view class="fm-user-name-row" @click="showNicknamePopup = true">
          <text class="fm-user-name">{{ userStore.userInfo.nickname || '家晤用户' }}</text>
          <text class="fm-edit-hint">编辑</text>
          <view v-if="seedStatus === 'approved'" class="fm-seed-badge">
            <app-icon name="sparkle" :size="20" color="#D0704A" />
            <text>种子</text>
          </view>
        </view>
        <text class="fm-user-tagline">每日家晤，让爱清晰</text>
      </view>

      <!-- Nickname Popup -->
      <view class="fm-overlay" v-if="showNicknamePopup" @click="showNicknamePopup = false">
        <view class="fm-popup" @click.stop>
          <text class="fm-popup-title">修改昵称</text>
          <input class="fm-popup-input" type="nickname" :value="userStore.userInfo.nickname" @blur="onNicknameBlur" @confirm="onNicknameConfirm" placeholder="输入昵称" focus />
          <view class="fm-popup-btns">
            <view class="fm-popup-btn cancel" @click="showNicknamePopup = false">取消</view>
            <view class="fm-popup-btn confirm" @click="showNicknamePopup = false">完成</view>
          </view>
        </view>
      </view>

      <!-- 育儿风格实验室：高亮涂鸦卡（跳父母型格）-->
      <view class="fm-lab-card fm-fade-in" @click="openParentType">
        <view class="fm-lab-icon-wrap">
          <app-icon name="ai-brain-doodle" :size="52" color="#9B8EC7" />
        </view>
        <view class="fm-lab-info">
          <view class="fm-lab-title-row">
            <text class="fm-lab-title">育儿风格实验室</text>
            <view class="fm-lab-new-badge"><text>NEW</text></view>
          </view>
          <text class="fm-lab-desc">发现你的育儿风格，每日场景练习</text>
        </view>
        <app-icon name="chevron-right" :size="28" color="#9B8EC7" />
      </view>

      <!-- Menu 主组 -->
      <view class="fm-menu-section fm-fade-in">
        <button class="fm-menu-item share-btn" open-type="share" hover-class="menu-active">
          <view class="fm-mi-icon-wrap peach-bg">
            <app-icon name="share-doodle" :size="36" color="#E8815A" />
          </view>
          <view class="fm-mi-left">
            <text class="fm-mi-label">分享给好友</text>
            <text class="fm-mi-sub">每日分享可获额外对话次数</text>
          </view>
          <view class="fm-mi-right">
            <view class="fm-mi-badge" v-if="shareStatus && !shareStatus.sharedToday">
              <text>+{{ shareStatus.rewardCount }}</text>
            </view>
            <app-icon name="chevron-right" :size="24" color="#C4A882" />
          </view>
        </button>

        <button class="fm-menu-item" open-type="contact" hover-class="menu-active">
          <view class="fm-mi-icon-wrap mint-bg">
            <app-icon name="chat-bubble-doodle" :size="36" color="#7EB8A0" />
          </view>
          <view class="fm-mi-left">
            <text class="fm-mi-label">联系客服</text>
            <text class="fm-mi-sub">遇到问题？随时联系我们</text>
          </view>
          <app-icon name="chevron-right" :size="24" color="#C4A882" />
        </button>

        <view class="fm-menu-item" @click="goToPage('/subpackages/profile/conversation-history')">
          <view class="fm-mi-icon-wrap sky-bg">
            <app-icon name="chat-heart" :size="36" color="#7EA8C7" />
          </view>
          <text class="fm-mi-label">对话历史</text>
          <app-icon name="chevron-right" :size="24" color="#C4A882" />
        </view>

        <view class="fm-menu-item" @click="goToPage('/subpackages/profile/weekly-reports')">
          <view class="fm-mi-icon-wrap butter-bg">
            <app-icon name="report-book" :size="36" color="#D49A4F" />
          </view>
          <text class="fm-mi-label">成长周报</text>
          <app-icon name="chevron-right" :size="24" color="#C4A882" />
        </view>

        <view class="fm-menu-item" @click="goToPage('/subpackages/profile/my-favorites')">
          <view class="fm-mi-icon-wrap rose-bg">
            <app-icon name="heart-doodle" :size="36" color="#D98B9E" />
          </view>
          <text class="fm-mi-label">收藏洞察</text>
          <app-icon name="chevron-right" :size="24" color="#C4A882" />
        </view>

        <view class="fm-menu-item" @click="goToPage('/subpackages/profile/child-profile')">
          <view class="fm-mi-icon-wrap peach-bg">
            <app-icon name="style" :size="36" color="#E8815A" />
          </view>
          <text class="fm-mi-label">孩子资料</text>
          <app-icon name="chevron-right" :size="24" color="#C4A882" />
        </view>

        <view class="fm-menu-item" @click="goToPage('/subpackages/profile/ai-profile')">
          <view class="fm-mi-icon-wrap lavender-bg">
            <app-icon name="ai-brain-doodle" :size="36" color="#9B8EC7" />
          </view>
          <text class="fm-mi-label">AI 了解的我</text>
          <app-icon name="chevron-right" :size="24" color="#C4A882" />
        </view>
      </view>

      <!-- Menu 系统组 -->
      <view class="fm-menu-section fm-fade-in">
        <!-- 系统设置暂屏蔽，后续完善后再开放
        <view class="fm-menu-item" @click="goToPage('/subpackages/profile/settings')">
          <view class="fm-mi-icon-wrap kraft-bg">
            <app-icon name="gear-doodle" :size="36" color="#B89A6E" />
          </view>
          <text class="fm-mi-label">系统设置</text>
          <app-icon name="chevron-right" :size="24" color="#C4A882" />
        </view>
        -->

        <view class="fm-menu-item" @click="goToPage('/subpackages/profile/about')">
          <view class="fm-mi-icon-wrap kraft-bg">
            <app-icon name="document" :size="36" color="#B89A6E" />
          </view>
          <text class="fm-mi-label">关于家晤</text>
          <app-icon name="chevron-right" :size="24" color="#C4A882" />
        </view>
      </view>

      <!-- 底部涂鸦分隔 -->
      <view class="fm-bottom-deco">
        <app-icon name="squiggle-divider" width="560" :height="18" color="rgba(196, 168, 130, 0.4)" />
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
import AppIcon from '@/components/app-icon/app-icon.vue'
const userStore = useUserStore()

const statusBarHeight = ref(0)
const showNicknamePopup = ref(false); const seedStatus = ref(''); const shareStatus = ref(null)

const initial = computed(() => { const name = userStore.userInfo.nickname; return name ? name.charAt(0) : '我' })

onMounted(async () => {
  uni.getSystemInfo({ success: (info) => { statusBarHeight.value = info.statusBarHeight || 0 } })
  if (!userStore.isInitialized) userStore.restoreFromStorage(); fetchSeedStatus(); fetchShareStatus()
})
onShow(async () => { fetchShareStatus() })

async function fetchSeedStatus() { try { const res = await getSeedStatus(); seedStatus.value = res?.data?.seedStatus || '' } catch (_) {} }
async function fetchShareStatus() { try { const res = await shareApi.getShareStatus(); if (res && res.data) shareStatus.value = res.data } catch (_) {} }
async function onChooseAvatar(e) { const tempPath = e.detail?.avatarUrl; if (!tempPath) return; uni.showLoading({ title: '上传中...' }); try { const uploadRes = await profileApi.uploadAvatar(tempPath); const permanentUrl = uploadRes.data?.url || uploadRes.url; if (permanentUrl) { const ok = await userStore.updateProfile({ avatarUrl: permanentUrl }); if (ok) uni.showToast({ title: '头像已更新', icon: 'success' }) } } catch (err) { uni.showToast({ title: '上传失败', icon: 'none' }) } finally { uni.hideLoading() } }
function onNicknameBlur(e) { const val = e.detail?.value?.trim(); if (val) userStore.updateProfile({ nickname: val }) }
function onNicknameConfirm(e) { const val = e.detail?.value?.trim(); if (val) userStore.updateProfile({ nickname: val }) }
function goToPage(url) { uni.navigateTo({ url }) }
function openParentType() { uni.navigateToMiniProgram({ appId: 'wxc2208ee33835b8fe', path: '/pages/index/index', fail: (err) => { console.error('[家晤] 跳转父母型格失败:', err) } }) }
onShareAppMessage(() => ({ title: '每日家晤，让爱清晰', path: '/pages/chat/chat', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting.png` }))
onShareTimeline(() => ({ title: '每日家晤，让爱清晰', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting.png` }))
</script>

<style lang="scss" scoped>
.fm-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: $fm-paper;
}

.fm-header-bar {
  flex-shrink: 0;
  padding: 0 32rpx 20rpx;  /* top 由动态 statusBarHeight 处理 */
  display: flex;
  align-items: center;
}

.fm-header-title {
  font-size: var(--fm-font-2xl);
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-content {
  flex: 1;
  overflow-y: auto;
  padding: 8rpx 24rpx 40rpx;
}

/* ─── User Card ─── */
.fm-user-card {
  position: relative;
  background: $fm-card;
  border: var(--fm-border);
  border-radius: var(--fm-radius-hero);
  padding: 56rpx 32rpx 36rpx;
  text-align: center;
  margin-bottom: 24rpx;
  box-shadow: var(--fm-shadow-hero);
}

.fm-user-doodle-deco {
  position: absolute;
  top: 20rpx;
  right: 28rpx;
  opacity: 0.8;
  transform: rotate(15deg);
}

.fm-avatar-btn {
  width: 128rpx;
  height: 128rpx;
  border-radius: var(--fm-radius-avatar);
  background: $fm-peach-soft;
  border: 3rpx solid $fm-peach;
  margin: 0 auto 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  line-height: 1;
  box-shadow: var(--fm-shadow-card);
  transform: var(--fm-tilt-right);

  &::after { border: none; }
}

.fm-avatar-img {
  width: 100%;
  height: 100%;
  border-radius: var(--fm-radius-avatar);
}

.fm-avatar-text {
  font-size: 52rpx;
  color: $fm-peach;
  font-weight: 700;
}

.fm-user-name-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  margin-bottom: 8rpx;
}

.fm-user-name {
  font-size: 34rpx;
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-edit-hint {
  font-size: 22rpx;
  color: $fm-peach;
  padding: 2rpx 12rpx;
  border: 1.5rpx dashed $fm-peach;
  border-radius: var(--fm-radius-badge);
}

.fm-seed-badge {
  display: inline-flex;
  align-items: center;
  gap: 4rpx;
  padding: 4rpx 14rpx;
  background: $fm-butter-soft;
  color: $fm-peach-deep;
  border: 1.5rpx dashed $fm-butter;
  border-radius: var(--fm-radius-badge);
  font-size: 20rpx;
  font-weight: 700;
}

.fm-user-tagline {
  font-size: 24rpx;
  color: $fm-pencil;
  letter-spacing: 0.01em;
}

/* ─── Nickname Popup ─── */
.fm-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: var(--fm-overlay);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.fm-popup {
  background: $fm-card;
  border: var(--fm-border);
  border-radius: var(--fm-radius-hero);
  padding: 40rpx 36rpx;
  width: 560rpx;
  box-shadow: var(--fm-shadow-hero);
}

.fm-popup-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
  display: block;
  text-align: center;
  margin-bottom: 24rpx;
}

.fm-popup-input {
  width: 100%;
  height: 80rpx;
  border: 2rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-input);
  padding: 0 24rpx;
  font-size: 28rpx;
  background: $fm-paper;
  box-sizing: border-box;
  margin-bottom: 24rpx;
}

.fm-popup-btns {
  display: flex;
  gap: 16rpx;
}

.fm-popup-btn {
  flex: 1;
  text-align: center;
  padding: 22rpx 0;
  border-radius: var(--fm-radius-btn);
  font-size: 28rpx;
  font-weight: 600;
  letter-spacing: var(--fm-tracking-wide);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &.cancel {
    background: $fm-kraft-soft;
    color: $fm-ink;
    border: 2rpx dashed $fm-kraft-border;
  }
  &.confirm {
    background: $fm-peach;
    color: #ffffff;
    box-shadow: var(--fm-shadow-btn);
    &:active { background: $fm-peach-deep; transform: translate(1rpx, 2rpx); }
  }
}

/* ─── 育儿风格实验室 Highlight Card ─── */
.fm-lab-card {
  display: flex;
  align-items: center;
  gap: 20rpx;
  background: $fm-lavender-soft;
  border: 2rpx dashed $fm-lavender;
  border-radius: var(--fm-radius-record);
  padding: 24rpx 20rpx 24rpx 24rpx;
  margin-bottom: 24rpx;
  box-shadow: var(--fm-shadow-card);
  transition: transform var(--fm-duration-fast) var(--fm-ease-out);

  &:active { transform: scale(0.98); }
}

.fm-lab-icon-wrap {
  width: 84rpx;
  height: 84rpx;
  border-radius: var(--fm-radius-record);
  background: $fm-card;
  border: 1.5rpx dashed $fm-lavender;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transform: var(--fm-tilt-left);
}

.fm-lab-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.fm-lab-title-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.fm-lab-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fm-lavender;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-lab-new-badge {
  padding: 2rpx 12rpx;
  background: $fm-danger-soft;
  color: $fm-danger;
  border: 1.5rpx dashed $fm-danger;
  border-radius: var(--fm-radius-badge);
  font-size: 18rpx;
  font-weight: 700;
  letter-spacing: 0.5rpx;
}

.fm-lab-desc {
  font-size: 22rpx;
  color: $fm-ink-soft;
  letter-spacing: 0.01em;
}

/* ─── Menu ─── */
.fm-menu-section {
  background: $fm-card;
  border: var(--fm-border-light);
  border-radius: var(--fm-radius-record);
  overflow: hidden;
  box-shadow: var(--fm-shadow-card);
  margin-bottom: 24rpx;
}

.fm-menu-item {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 22rpx 22rpx;
  border-bottom: 1.5rpx dashed rgba(196, 168, 130, 0.3);
  font-size: 28rpx;
  color: $fm-ink;
  background: transparent;
  line-height: 1.4;
  text-align: left;
  width: 100%;
  box-sizing: border-box;

  &:last-child { border-bottom: none; }
  &::after { border: none; }
}

.menu-active { background: $fm-kraft-soft; }

.fm-mi-icon-wrap {
  width: 64rpx;
  height: 64rpx;
  border-radius: var(--fm-radius-badge);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transform: var(--fm-tilt-right);

  &.peach-bg { background: $fm-peach-soft; }
  &.mint-bg { background: $fm-mint-soft; }
  &.lavender-bg { background: $fm-lavender-soft; }
  &.butter-bg { background: $fm-butter-soft; }
  &.sky-bg { background: $fm-sky-soft; }
  &.rose-bg { background: $fm-rose-soft; }
  &.kraft-bg { background: $fm-kraft-soft; }
}

.fm-mi-left {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.fm-mi-label {
  flex: 1;
  font-size: 28rpx;
  color: $fm-ink;
  font-weight: 500;
}

.fm-mi-sub {
  font-size: 22rpx;
  color: $fm-pencil;
  letter-spacing: 0.01em;
}

.fm-mi-right {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-left: auto;
}

.fm-mi-badge {
  padding: 4rpx 14rpx;
  background: $fm-peach-soft;
  color: $fm-peach;
  border: 1.5rpx dashed $fm-peach;
  border-radius: var(--fm-radius-badge);
  font-size: 22rpx;
  font-weight: 700;
}

.share-btn {
  &:active { background: $fm-kraft-soft; }
}

/* ─── Bottom Decoration ─── */
.fm-bottom-deco {
  display: flex;
  justify-content: center;
  padding: 20rpx 0 60rpx;
  opacity: 0.6;
}
</style>
