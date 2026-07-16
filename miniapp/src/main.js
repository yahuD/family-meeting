import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'

/**
 * 创建 Uni-app 应用实例
 * 使用 SSR 模式兼容小程序端
 */
export function createApp() {
  const app = createSSRApp(App)

  // 安装 Pinia 状态管理
  const pinia = createPinia()
  app.use(pinia)

  // 提供全局属性
  app.config.globalProperties.$api = {
    baseURL: import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'
  }

  return {
    app,
    pinia
  }
}
