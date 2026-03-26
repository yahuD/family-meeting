// app.js - 家庭会议小程序入口文件（云开发版）
const db = require('./utils/db.js')

if (wx.cloud) {
  wx.cloud.init({
    env: 'family-meeting-1gqrg61m913ef94c',
    traceUser: true,
  })
} else {
  console.error('[App] 当前环境不支持微信云开发，请确认基础库版本 >= 2.2.3')
}

/**
 * 带超时的 Promise 包装，防止云函数调用因网络问题无限挂起
 */
function withTimeout(promise, ms = 8000) {
  const timeout = new Promise((_, reject) =>
    setTimeout(() => reject(new Error('request timeout')), ms)
  )
  return Promise.race([promise, timeout])
}

App({
  globalData: {
    userInfo: null,
    familyId: null,
    memberId: null,
    userId: null,        // 微信 openid，登录后写入
    autoLoginDone: false // 标记自动登录是否完成，避免重复执行
  },

  onLaunch() {
    // 从本地缓存恢复数据（用于检查登录态，但首次进入不自动登录）
    this.restoreFromStorage()
  },

  /**
   * 从本地缓存同步恢复登录态到 globalData
   * 用于 app.onLaunch 阶段快速恢复，无网络请求
   */
  restoreFromStorage() {
    const userInfo = wx.getStorageSync('userInfo')
    const familyId = wx.getStorageSync('familyId')
    const memberId = wx.getStorageSync('memberId')
    const userId   = wx.getStorageSync('userId')

    // 检查登录是否过期
    if (this.isLoginExpired()) {
      console.log('[restoreFromStorage] 登录已过期，清除缓存')
      wx.removeStorageSync('userInfo')
      wx.removeStorageSync('familyId')
      wx.removeStorageSync('memberId')
      wx.removeStorageSync('userId')
      wx.removeStorageSync('loginTime')
      return
    }

    if (userInfo) this.globalData.userInfo = userInfo
    if (familyId) this.globalData.familyId = familyId
    if (memberId) this.globalData.memberId = memberId
    if (userId)   this.globalData.userId   = userId
  },

  /**
   * 手动登录
   * 调用 wx.login() → 云函数 login 获取 openid（无需用户任何操作）
   * 若该 openid 已绑定家庭且本地无缓存，则自动恢复登录态
   */
  async manualLogin() {
    if (this.globalData.autoLoginDone) return
    this.globalData.autoLoginDone = true

    // 若不支持云开发则跳过，直接通知就绪
    if (!wx.cloud) {
      console.warn('[ManualLogin] wx.cloud 不可用，跳过登录')
      this._notifyLoginReady()
      return
    }

    try {
      // 获取 openid，设置 8s 超时防止 Failed to fetch 长时间卡住
      const loginRes = await withTimeout(
        wx.cloud.callFunction({ name: 'login' }),
        8000
      )
      const openid = loginRes.result && loginRes.result.openid

      if (!openid) {
        this._notifyLoginReady()
        return false
      }

      this.globalData.userId = openid
      wx.setStorageSync('userId', openid)

      // 保存登录时间戳，用于7天有效期检查
      const loginTime = Date.now()
      wx.setStorageSync('loginTime', loginTime)

      // 如果本地已有完整登录态，无需再查数据库
      if (this.globalData.familyId && this.globalData.memberId) {
        console.log('[ManualLogin] 本地缓存完整，跳过数据库查询')
        // 通知已监听的页面登录完成
        this._notifyLoginReady()
        return true
      }

      // 本地缓存不完整，尝试从数据库查找该 openid 绑定的家庭成员记录
      console.log('[ManualLogin] 尝试从云端恢复登录态...')
      const wxdb = wx.cloud.database()   // 注意：避免与顶部 require('./utils/db.js') 的 db 变量同名
      const memberRes = await wxdb.collection('members')
        .where({ userId: openid })
        .limit(1)
        .get()

      // 云开发返回的数据含 ServerDate 对象，存入 globalData / Storage 前需转换为普通值
      // 否则后续 setData 时框架会打印 "[] [object Object]"
      const memberData = (memberRes.data || []).map(item => db.sanitize(item))

      if (memberData.length > 0) {
        const member = memberData[0]

        // 恢复登录态
        const userInfo = {
          nickName: member.name,
          avatarUrl: member.avatar || '',
          userId: openid
        }
        this.globalData.userInfo = userInfo
        this.globalData.familyId = member.familyId
        this.globalData.memberId = member._id

        wx.setStorageSync('userInfo', userInfo)
        wx.setStorageSync('familyId', member.familyId)
        wx.setStorageSync('memberId', member._id)

        console.log('[ManualLogin] 云端恢复成功，familyId:', member.familyId)
      } else {
        console.log('[ManualLogin] 该用户尚未加入任何家庭')
        // 为未加入家庭的用户也设置基本的 userInfo，避免 profile 页面显示未登录
        const randomSuffix = Math.floor(Math.random() * 10000).toString().padStart(4, '0')
        const userInfo = {
          nickName: '新用户' + randomSuffix,
          avatarUrl: '',
          userId: openid
        }
        this.globalData.userInfo = userInfo
        wx.setStorageSync('userInfo', userInfo)
        console.log('[ManualLogin] 设置基础用户信息')
      }

      // 通知页面登录态已就绪（页面可监听此事件刷新 UI）
      this._notifyLoginReady()

      return true
    } catch (err) {
      // 网络异常等情况不影响正常使用（本地缓存仍然有效）
      console.warn('[ManualLogin] 登录异常：', db.safeStringify(err))
      this._notifyLoginReady()
      return false
    }
  },

  /**
   * 检查登录是否过期（7天）
   */
  isLoginExpired() {
    const loginTime = wx.getStorageSync('loginTime')
    if (!loginTime) return true

    const sevenDaysMs = 7 * 24 * 60 * 60 * 1000
    const expired = Date.now() - loginTime > sevenDaysMs
    return expired
  },

  /**
   * 触发登录就绪回调
   * 页面通过 app.onLoginReady(callback) 注册监听
   */
  _loginReadyCallbacks: [],

  _notifyLoginReady() {
    this._loginReady = true
    this._loginReadyCallbacks.forEach(cb => {
      try { cb() } catch (e) { /* ignore */ }
    })
    this._loginReadyCallbacks = []
  },

  /**
   * 页面调用此方法注册"登录就绪"回调
   * 如果已经就绪则立即执行
   */
  onLoginReady(callback) {
    if (this._loginReady) {
      callback()
    } else {
      this._loginReadyCallbacks.push(callback)
    }
  },

  // 保存用户信息（创建/加入家庭后调用）
  saveUserInfo(userInfo, familyId, memberId) {
    this.globalData.userInfo = userInfo
    this.globalData.familyId = familyId
    this.globalData.memberId = memberId

    wx.setStorageSync('userInfo', userInfo)
    wx.setStorageSync('familyId', familyId)
    wx.setStorageSync('memberId', memberId)
  },

  // 清除登录信息（退出登录时使用）
  clearUserInfo() {
    this.globalData.userInfo = null
    this.globalData.familyId = null
    this.globalData.memberId = null
    this.globalData.userId   = null
    this.globalData.autoLoginDone = false
    this._loginReady = false

    wx.removeStorageSync('userInfo')
    wx.removeStorageSync('familyId')
    wx.removeStorageSync('memberId')
    wx.removeStorageSync('userId')
    wx.removeStorageSync('loginTime')  // 清除登录时间戳，避免过期计算残留
  },

  // 兼容旧方法名
  checkLoginStatus() {
    this.restoreFromStorage()
  }
})
