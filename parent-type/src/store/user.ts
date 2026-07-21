import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref('')
  const userInfo = ref<any>(null)
  const familyId = ref('')

  const isLogin = computed(() => !!token.value)
  const hasFamily = computed(() => !!familyId.value)

  function setToken(t: string) {
    token.value = t
    uni.setStorageSync('token', t)
  }

  function setUserInfo(info: any) {
    userInfo.value = info
    uni.setStorageSync('userInfo', info)
  }

  function setFamilyId(id: string) {
    familyId.value = id
    uni.setStorageSync('familyId', id)
  }

  function restore() {
    token.value = uni.getStorageSync('token') || ''
    userInfo.value = uni.getStorageSync('userInfo') || null
    familyId.value = uni.getStorageSync('familyId') || ''
  }

  return { token, userInfo, familyId, isLogin, hasFamily, setToken, setUserInfo, setFamilyId, restore }
})
