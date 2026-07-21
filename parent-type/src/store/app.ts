import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const systemInfo = ref<UniApp.GetSystemInfoResult | null>(null)
  const isReady = ref(false)
  const aiChatEnabled = ref(true)

  function init() {
    uni.getSystemInfo({
      success: (info) => {
        systemInfo.value = info
        isReady.value = true
      },
    })
  }

  function setAiChatEnabled(val: boolean) {
    aiChatEnabled.value = val
    uni.setStorageSync('ai_chat_enabled', val)
  }

  function restoreFlags() {
    const stored = uni.getStorageSync('ai_chat_enabled')
    if (stored !== '' && stored !== undefined && stored !== null) {
      aiChatEnabled.value = stored
    }
  }

  return {
    systemInfo, isReady, aiChatEnabled,
    init, setAiChatEnabled, restoreFlags
  }
})
