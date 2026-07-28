<template>
  <view class="app-root">
    <!-- uni-app automatically routes pages based on pages.json -->
    <!-- This is a wrapper for global layout/state -->
  </view>
</template>

<script setup>
import { onLaunch, onShow, onHide, onError } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { useAppStore } from '@/store/app'
import { getAppConfig } from '@/api/app'

onLaunch(() => {
  console.log('[父母型格] App 启动')
  const userStore = useUserStore()
  const appStore = useAppStore()

  // ── 同步阶段：立即恢复本地状态，让页面能渲染 ──
  const restored = userStore.restoreFromStorage()
  uni.showShareMenu({
    withShareTicket: true,
    menus: ['shareAppMessage', 'shareTimeline']
  })
  appStore.restoreFlags()

  // ── 异步阶段：后台并行执行，不阻塞页面渲染 ──
  // 1. 登录（需要时）— request.js 的 ensureLogin() 会自动等待
  if (!restored || !userStore.token) {
    console.log('[父母型格] 发起后台自动登录...')
    userStore.login()
  }

  // 2. 服务端配置 — 与登录并行，不依赖 token
  getAppConfig().then(res => {
    const aiChatEnabled = res?.data?.aiChatEnabled ?? res?.aiChatEnabled ?? true
    appStore.setAiChatEnabled(aiChatEnabled)
    console.log('[父母型格] AI对话开关:', aiChatEnabled)
  }).catch(e => {
    console.warn('[父母型格] 获取功能开关失败，使用本地缓存或默认值', e)
  })

  // 3. 系统信息（fire-and-forget）
  uni.getSystemInfo({
    success: (res) => {
      console.log('[父母型格] 系统信息:', res.platform, res.version)
    }
  })

  // 强制更新
  if (uni.getUpdateManager) {
    const updateManager = uni.getUpdateManager()
    updateManager.onUpdateReady(() => {
      uni.showModal({
        title: '版本更新',
        content: '新版本已就绪，即将重启应用',
        showCancel: false,
        confirmText: '立即更新',
        success: () => {
          updateManager.applyUpdate()
        }
      })
    })
    updateManager.onUpdateFailed(() => {
      console.warn('[父母型格] 新版本下载失败')
    })
  }
})

onShow(() => {
  console.log('[父母型格] App 显示')
})

onHide(() => {
  console.log('[父母型格] App 隐藏')
})

onError((err) => {
  console.error('[父母型格] 全局错误:', err)
})
</script>

<style lang="scss">
/* Global styles — handdrawn-tokens + global.scss 已通过 vite.config.ts additionalData 全局注入 */
.app-root {
  min-height: 100vh;
}

/* 页面背景 — 彩铅素描纸纹理由 global.scss 的 page 选择器提供 */
page {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC',
    'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}
</style>
