import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import authApi from '@/api/auth'
import profileApi from '@/api/profile'

export const useUserStore = defineStore('user', () => {
  // ── State ──
  const token = ref('')
  const userInfo = ref({})
  const children = ref([])
  const isInitialized = ref(false)

  // ── Getters ──
  const isLoggedIn = computed(() => !!token.value)
  const currentChildContext = computed(() => {
    if (children.value.length === 0) return null
    const first = children.value[0]
    return { name: first.name, age: first.age, gender: first.gender }
  })
  const defaultChild = computed(() => (children.value.length > 0 ? children.value[0] : null))

  // ── Actions ──

  /**
   * 登录：优先微信登录，失败则用 mock
   */
  async function login() {
    uni.showLoading({ title: '登录中...' })
    try {
      const res = await authApi.wechatLogin()
      token.value = res.token || 'mock-token-dev-2024'
      if (res.userInfo) {
        userInfo.value = res.userInfo
      }
      // 持久化
      persistToStorage()
      await fetchProfile()
      uni.hideLoading()
      return true
    } catch (e) {
      uni.hideLoading()
      console.error('[UserStore] 登录失败:', e)
      // 仍然设置 mock token
      token.value = 'mock-token-dev-2024'
      persistToStorage()
      return false
    }
  }

  /**
   * 获取用户资料（含孩子列表）
   */
  async function fetchProfile() {
    try {
      const res = await profileApi.getProfile()
      const data = res.data || res
      userInfo.value = {
        id: data.id || userInfo.value.id,
        nickname: data.nickname || userInfo.value.nickname || '演示用户',
        avatar: data.avatar || userInfo.value.avatar || '',
        phone: data.phone || ''
      }
      if (data.children) {
        children.value = data.children.map(c => ({
          id: c.id,
          name: c.name,
          age: c.age,
          gender: c.gender,
          avatar: c.avatar || (c.gender === 'girl' ? '👧' : '👦')
        }))
      }
      isInitialized.value = true
    } catch (e) {
      console.error('[UserStore] 获取资料失败:', e)
      // Mock 数据
      children.value = [
        { id: 'c1', name: '小明', age: 7, gender: 'boy', avatar: '👦' },
        { id: 'c2', name: '小红', age: 4, gender: 'girl', avatar: '👧' }
      ]
      isInitialized.value = true
    }
  }

  /**
   * 更新用户资料
   */
  async function updateProfile(data) {
    try {
      await profileApi.updateProfile(data)
      Object.assign(userInfo.value, data)
      persistToStorage()
    } catch (e) {
      // Mock 更新
      Object.assign(userInfo.value, data)
      persistToStorage()
    }
  }

  /**
   * 添加孩子
   */
  async function addChild(data) {
    try {
      const res = await profileApi.addChild(data)
      const newChild = { ...data, id: res.data?.id || Date.now().toString() }
      children.value.push(newChild)
      persistToStorage()
      return newChild
    } catch (e) {
      const newChild = { ...data, id: Date.now().toString() }
      children.value.push(newChild)
      persistToStorage()
      return newChild
    }
  }

  /**
   * 更新孩子信息
   */
  async function updateChild(id, data) {
    try {
      await profileApi.updateChild(id, data)
      const index = children.value.findIndex(c => c.id === id)
      if (index !== -1) {
        children.value[index] = { ...children.value[index], ...data }
      }
      persistToStorage()
    } catch (e) {
      const index = children.value.findIndex(c => c.id === id)
      if (index !== -1) {
        children.value[index] = { ...children.value[index], ...data }
      }
      persistToStorage()
    }
  }

  /**
   * 删除孩子
   */
  async function deleteChild(id) {
    try {
      await profileApi.deleteChild(id)
      children.value = children.value.filter(c => c.id !== id)
      persistToStorage()
    } catch (e) {
      children.value = children.value.filter(c => c.id !== id)
      persistToStorage()
    }
  }

  /**
   * 登出
   */
  function logout() {
    token.value = ''
    userInfo.value = {}
    children.value = []
    isInitialized.value = false
    clearStorage()
  }

  // ── 持久化 ──
  function persistToStorage() {
    try {
      uni.setStorageSync('user-store', JSON.stringify({
        token: token.value,
        userInfo: userInfo.value,
        children: children.value
      }))
    } catch (e) {
      // ignore
    }
  }

  function clearStorage() {
    try {
      uni.removeStorageSync('user-store')
    } catch (e) {
      // ignore
    }
  }

  /**
   * 从存储恢复状态
   */
  function restoreFromStorage() {
    try {
      const stored = uni.getStorageSync('user-store')
      if (stored) {
        const parsed = JSON.parse(stored)
        token.value = parsed.token || ''
        userInfo.value = parsed.userInfo || {}
        children.value = parsed.children || []
        isInitialized.value = true
        return true
      }
    } catch (e) {
      // ignore
    }
    return false
  }

  return {
    // State
    token,
    userInfo,
    children,
    isInitialized,
    // Getters
    isLoggedIn,
    currentChildContext,
    defaultChild,
    // Actions
    login,
    fetchProfile,
    updateProfile,
    addChild,
    updateChild,
    deleteChild,
    logout,
    restoreFromStorage,
    persistToStorage,
    clearStorage
  }
})
