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
  let loginPromise = null // 正在进行的登录 Promise，供 request 层等待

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
  async function login(force = false, opts = {}) {
    // 非强制时，如果已有 token 则跳过
    if (!force && token.value) return true
    // 如果已有正在进行的登录，直接返回该 Promise
    if (loginPromise) return loginPromise

    // 有缓存用户数据时静默登录（不显示 loading 遮罩阻挡 UI）
    const hasCachedProfile = userInfo.value && userInfo.value.id
    const silent = opts.silent === true || hasCachedProfile

    if (!silent) uni.showLoading({ title: '登录中...' })

    const promise = (async () => {
      try {
        const res = await authApi.wechatLogin()
        if (!res.token) {
          throw new Error('登录未返回 token')
        }
        token.value = res.token
        if (res.userInfo) {
          userInfo.value = { ...userInfo.value, ...res.userInfo }
        }
        isInitialized.value = true
        persistToStorage()

        // 后台刷新 profile，不阻塞 login 返回
        fetchProfile().catch(() => {})

        return true
      } catch (e) {
        console.error('[UserStore] 登录失败:', e)
        return false
      } finally {
        if (!silent) uni.hideLoading()
        loginPromise = null
      }
    })()

    loginPromise = promise
    return promise
  }

  /**
   * 确保已登录：如果已有 token 直接返回，否则等待/发起登录
   * request 层在发请求前调用，避免竞态条件下带空 token 请求
   */
  async function ensureLogin() {
    if (token.value) return true
    if (loginPromise) return loginPromise
    return login()
  }

  /**
   * 获取用户资料（含孩子列表）
   */
  async function fetchProfile() {
    try {
      const res = await profileApi.getProfile()
      const data = res.data || res
      // 后端返回 { user: {...}, children: [...] }，数据在 user 下
      const profile = data.user || data
      userInfo.value = {
        id: profile.id || userInfo.value.id,
        nickname: profile.nickname || userInfo.value.nickname,
        avatarUrl: profile.avatarUrl || userInfo.value.avatarUrl || '',
        phone: profile.phone || ''
      }
      const childList = data.children || profile.children
      if (childList) {
        children.value = childList.map(c => ({
          id: c.id,
          name: c.name,
          age: c.age,
          gender: c.gender,
          avatar: c.avatar || (c.gender === 'girl' ? '👧' : '👦')
        }))
      }
      isInitialized.value = true
      persistToStorage()

      // 以下情况需要强制重新登录以更新后端数据：
      // 1. 开放平台绑定后 unionid 缺失的老用户
      // 2. 超过一天未登录，需刷新 last_login_at
      // 注意：如果微信尚未返回 unionid（开放平台绑定未生效），只尝试一次，避免死循环
      if (data.needsUnionidUpdate || data.needsLoginDateUpdate) {
        const KEY = 're_login_attempted_at'
        const lastAttempt = uni.getStorageSync(KEY)
        // 1 小时内只尝试一次，防止微信不返 unionid 时死循环
        if (lastAttempt && Date.now() - lastAttempt < 3600000) {
          console.log('[UserStore] 1 小时内已尝试重新登录，跳过')
          return
        }
        uni.setStorageSync(KEY, Date.now())

        const reason = data.needsUnionidUpdate ? 'unionid 缺失' : '登录超过一天'
        console.log('[UserStore]', reason + '，强制重新登录')
        try {
          const res = await authApi.wechatLogin()
          if (res && res.token) {
            token.value = res.token
            if (res.userInfo) userInfo.value = { ...userInfo.value, ...res.userInfo }
            persistToStorage()
            await fetchProfile()
          }
        } catch (e) {
          console.warn('[UserStore] 重新登录失败:', e)
        }
        return
      }
    } catch (e) {
      // 忽略认证错误（可能是 token 过期），静默处理，后续请求会自动触发重登录
      if (e && e.message === '认证失效') {
        console.log('[UserStore] 获取资料时 token 过期，后续请求将自动重登录')
      } else {
        console.error('[UserStore] 获取资料失败:', e)
      }
      if (!userInfo.value.id) {
        userInfo.value = {}
      }
      // 只有之前没有孩子数据时才清空，避免并发 fetchProfile 失败覆盖已有数据
      if (children.value.length === 0) {
        children.value = []
      }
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
      console.error('[UserStore] 更新资料失败:', e)
      uni.showToast({ title: '保存失败，请重试', icon: 'none' })
      return false
    }
    return true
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
      console.error('[UserStore] 添加孩子失败:', e)
      uni.showToast({ title: '添加失败，请重试', icon: 'none' })
      return null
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
      return true
    } catch (e) {
      console.error('[UserStore] 更新孩子失败:', e)
      uni.showToast({ title: '保存失败，请重试', icon: 'none' })
      return false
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
      return true
    } catch (e) {
      console.error('[UserStore] 删除孩子失败:', e)
      uni.showToast({ title: '删除失败，请重试', icon: 'none' })
      return false
    }
  }

  /**
   * 登出
   */
  function logout() {
    loginPromise = null
    token.value = ''
    userInfo.value = {}
    children.value = []
    isInitialized.value = false
    clearStorage()
  }

  const CACHE_TTL = 5 * 60 * 1000 // 5 分钟

  // ── 持久化 ──
  function persistToStorage() {
    try {
      uni.setStorageSync('user-store', JSON.stringify({
        token: token.value,
        userInfo: userInfo.value,
        children: children.value,
        cachedAt: Date.now()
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
   * 从存储恢复状态，缓存超过 5 分钟自动从服务端刷新
   */
  function restoreFromStorage() {
    try {
      const stored = uni.getStorageSync('user-store')
      if (stored) {
        const parsed = JSON.parse(stored)
        // 清理旧版 mock token 残骸，避免带假 token 触发 401 绕路
        if (parsed.token && parsed.token.startsWith('mock-')) {
          parsed.token = ''
        }
        token.value = parsed.token || ''
        userInfo.value = parsed.userInfo || {}
        children.value = parsed.children || []
        isInitialized.value = true

        // 缓存超过 5 分钟，且 token 有效时后台刷新（token 无效时 login 会处理）
        const cacheAge = Date.now() - (parsed.cachedAt || 0)
        if (token.value && cacheAge > CACHE_TTL) {
          fetchProfile().catch(() => {})
        }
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
    ensureLogin,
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
