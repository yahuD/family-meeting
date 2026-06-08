import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const systemInfo = ref<UniApp.GetSystemInfoResult | null>(null)
  const isReady = ref(false)

  function init() {
    uni.getSystemInfo({
      success: (info) => {
        systemInfo.value = info
        isReady.value = true
      },
    })
  }

  return { systemInfo, isReady, init }
})
