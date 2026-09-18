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
import { captureSourceChannel, reportPendingSourceChannel } from '@/utils/source-channel'

onLaunch((options) => {
  console.log('[家晤] App 启动')
  // 先捕获归因来源（公众号合作小程序码 scene / 图文卡片 ref），确保后台自动登录携带来源
  captureSourceChannel(options)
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
    console.log('[家晤] 发起后台自动登录...')
    userStore.login()
  }

  // 2. 服务端配置 — 与登录并行，不依赖 token
  getAppConfig().then(res => {
    const aiChatEnabled = res?.data?.aiChatEnabled ?? res?.aiChatEnabled ?? true
    appStore.setAiChatEnabled(aiChatEnabled)
    console.log('[家晤] AI对话开关:', aiChatEnabled)
  }).catch(e => {
    console.warn('[家晤] 获取功能开关失败，使用本地缓存或默认值', e)
  })

  // 3. 系统信息（fire-and-forget）
  uni.getSystemInfo({
    success: (res) => {
      console.log('[家晤] 系统信息:', res.platform, res.version)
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
      console.warn('[家晤] 新版本下载失败')
    })
  }
})

onShow((options) => {
  console.log('[家晤] App 显示')
  // 热启动兜底：已登录用户扫码进入不触发登录，靠补写端点落归因
  captureSourceChannel(options)
  setTimeout(() => reportPendingSourceChannel(), 300)
})

onHide(() => {
  console.log('[家晤] App 隐藏')
})

onError((err) => {
  console.error('[家晤] 全局错误:', err)
})
</script>

<style lang="scss">
/* ═══════════════════════════════════════════════════════════
   全局样式入口 —— 仅在此处引入一次，输出到 app.wxss
   SCSS 变量已通过 vite additionalData（_inject.scss）注入各组件
   global.scss 内部按序导入 fm-tokens / fm-components / fm-animations
   =========================================================== */
@import '@/styles/global.scss';

.app-root {
  min-height: 100vh;
}
</style>
