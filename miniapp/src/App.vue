<template>
  <view class="app-root">
    <!-- uni-app automatically routes pages based on pages.json -->
    <!-- This is a wrapper for global layout/state -->
  </view>
</template>

<script setup>
import { onLaunch, onShow, onHide, onError } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'

onLaunch(async () => {
  console.log('[家晤] App 启动')
  // 初始化用户状态
  const userStore = useUserStore()
  const restored = userStore.restoreFromStorage()

  // 如果没有 token 或需要刷新，自动登录
  if (!restored || !userStore.token) {
    console.log('[家晤] 发起自动登录...')
    await userStore.login()
  }

  // 获取系统信息
  uni.getSystemInfo({
    success: (res) => {
      console.log('[家晤] 系统信息:', res.platform, res.version)
    }
  })

  // 检查更新
  if (uni.getUpdateManager) {
    const updateManager = uni.getUpdateManager()
    updateManager.onCheckForUpdate((res) => {
      if (res.hasUpdate) {
        updateManager.onUpdateReady(() => {
          uni.showModal({
            title: '更新提示',
            content: '新版本已经准备好，是否重启应用？',
            success: (modalRes) => {
              if (modalRes.confirm) {
                updateManager.applyUpdate()
              }
            }
          })
        })
      }
    })
  }
})

onShow(() => {
  console.log('[家晤] App 显示')
})

onHide(() => {
  console.log('[家晤] App 隐藏')
})

onError((err) => {
  console.error('[家晤] 全局错误:', err)
})
</script>

<style lang="scss">
/* Global styles — 这里放置全局样式 */
.app-root {
  min-height: 100vh;
}

/* 全局页面过渡 */
page {
  background-color: $bg;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC',
    'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}
</style>
