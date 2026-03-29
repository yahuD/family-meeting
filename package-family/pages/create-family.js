// pages/family/create-family.js
const app = getApp()
const db = require('../../utils/db.js')

/** 带超时的 Promise 包装，防止云函数网络异常时长时间卡住 */
function withTimeout(promise, ms = 8000) {
  return Promise.race([
    promise,
    new Promise((_, reject) => setTimeout(() => reject(new Error('request timeout')), ms))
  ])
}

Page({
  data: {
    // Tab 控制：默认展示"加入家庭"
    activeTab: 'join',

    // 所有身份（含禁用标记，运行时动态计算）
    roles: db.ROLES.map(r => ({ ...r, disabled: false })),

    // ===== 加入家庭 =====
    inviteCode: '',
    foundFamily: null,
    joinUserName: '',
    joinAvatar: '',
    joinRoleIndex: -1,   // -1 表示未选择
    joinLoading: false,

    // ===== 创建家庭 =====
    familyName: '',
    createUserName: '',
    createAvatar: '',
    createRoleIndex: -1,
    createLoading: false
  },

  onLoad(options) {
    // 支持通过参数指定默认 Tab：?tab=create
    if (options && options.tab) {
      this.setData({ activeTab: options.tab })
    }
    // 读取已存储的用户昵称
    const userInfo = wx.getStorageSync('userInfo')
    if (userInfo) {
      this.setData({
        joinUserName: userInfo.nickName || '',
        joinAvatar: userInfo.avatarUrl || '',
        createUserName: userInfo.nickName || '',
        createAvatar: userInfo.avatarUrl || ''
      })
    }
  },

  onShow() {
    // 检查是否已有家庭（申请可能已被通过）
    this.checkIfHasFamily()
  },

  // 检查是否已有家庭，有则自动跳转首页
  async checkIfHasFamily() {
    const familyId = wx.getStorageSync('familyId')
    if (familyId) {
      // 已有家庭，直接跳首页
      wx.switchTab({ url: '/pages/index/index' })
      return
    }

    // 没有 familyId，检查申请是否已被通过
    const userId = wx.getStorageSync('userId')
    if (!userId) return

    try {
      const res = await db.getMyJoinRequests(userId)
      const requests = res.data || []
      const approvedRequest = requests.find(r => r.status === 'approved')

      if (approvedRequest) {
        // 申请已被通过，恢复登录态并跳转
        await this.recoverLoginAfterApproval(userId, approvedRequest.familyId)
      }
    } catch (e) {
      console.warn('检查申请状态失败：', e.message || e)
    }
  },

  // 申请通过后恢复登录态
  async recoverLoginAfterApproval(userId, familyId) {
    try {
      const membersRes = await db.getFamilyMembers(familyId)
      const myMember = (membersRes.data || []).find(m => m.userId === userId)
      if (!myMember) return

      const userInfo = wx.getStorageSync('userInfo') || {
        nickName: myMember.name,
        avatarUrl: myMember.avatar || '',
        userId
      }

      // 写入登录态
      wx.setStorageSync('familyId', familyId)
      wx.setStorageSync('memberId', myMember._id)
      app.globalData.familyId = familyId
      app.globalData.memberId = myMember._id

      wx.showToast({ title: '申请已通过', icon: 'success' })
      setTimeout(() => {
        wx.switchTab({ url: '/pages/index/index' })
      }, 1500)
    } catch (e) {
      console.warn('恢复登录态失败：', e.message || e)
    }
  },

  // ==================== Tab 切换 ====================

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
  },

  // ==================== 身份选择 ====================

  /** 选择身份（join 或 create tab 共用，通过 dataset.tab 区分） */
  selectRole(e) {
    const index = e.currentTarget.dataset.index
    const tab = e.currentTarget.dataset.tab
    const role = this.data.roles[index]
    if (role.disabled) return
    if (tab === 'join') {
      this.setData({ joinRoleIndex: index })
    } else {
      this.setData({ createRoleIndex: index })
    }
  },

  /** 用已占用身份列表更新 roles 的 disabled 标记 */
  _applyTakenRoles(takenKeys) {
    const roles = db.ROLES.map(r => ({
      ...r,
      // "其他"永不禁用
      disabled: r.key !== 'other' && takenKeys.includes(r.key)
    }))
    this.setData({ roles })
  },

  // ==================== 加入家庭 ====================

  onInviteCodeInput(e) {
    this.setData({ inviteCode: e.detail.value.toUpperCase() })
  },

  onJoinUserNameInput(e) {
    this.setData({ joinUserName: e.detail.value })
  },

  /** 通过邀请码查询家庭，同时拉取已占用身份 */
  async searchFamily() {
    const { inviteCode } = this.data
    if (!inviteCode || inviteCode.length < 6) {
      wx.showToast({ title: '请输入6位邀请码', icon: 'none' })
      return
    }
    this.setData({ joinLoading: true })
    try {
      const family = await db.findFamilyByCode(inviteCode)
      if (family) {
        // 拉取已占用身份，实时禁用
        const takenKeys = await db.getFamilyTakenRoles(family._id).catch(() => [])
        this._applyTakenRoles(takenKeys)
        this.setData({ foundFamily: family, joinLoading: false, joinRoleIndex: -1 })
      } else {
        wx.showToast({ title: '未找到该家庭，请检查邀请码', icon: 'none' })
        this.setData({ joinLoading: false })
      }
    } catch (error) {
      console.error('查询家庭失败：', db.safeStringify(error))
      wx.showToast({ title: '查询失败，请重试', icon: 'none' })
      this.setData({ joinLoading: false })
    }
  },

  /** 提交加入家庭申请（走审核流程） */
  async applyJoinFamily() {
    const { foundFamily, joinUserName, joinAvatar, joinRoleIndex, roles } = this.data
    if (!joinUserName.trim()) {
      wx.showToast({ title: '请输入您的昵称', icon: 'none' })
      return
    }
    if (joinRoleIndex < 0) {
      wx.showToast({ title: '请选择您的身份', icon: 'none' })
      return
    }
    if (!foundFamily) {
      wx.showToast({ title: '请先查询家庭', icon: 'none' })
      return
    }

    this.setData({ joinLoading: true })
    try {
      let userId
      try {
        const res = await withTimeout(wx.cloud.callFunction({ name: 'login' }))
        userId = res.result && res.result.openid
      } catch (e) {
        userId = null
      }

      if (!userId) {
        wx.showModal({
          title: '网络异常',
          content: '获取用户身份失败，请检查网络连接后重试',
          showCancel: false,
          confirmText: '知道了'
        })
        this.setData({ joinLoading: false })
        return
      }

      await db.submitJoinRequest(foundFamily._id, {
        userId,
        name: joinUserName,
        avatar: joinAvatar,
        memberRole: roles[joinRoleIndex].key
      })

      wx.showModal({
        title: '申请已提交',
        content: '您的加入申请已发送给家庭管理员，审核通过后您将成功加入家庭。',
        showCancel: false,
        confirmText: '知道了',
        success: () => {
          wx.navigateBack({ delta: 1 })
        }
      })
    } catch (error) {
      console.error('提交申请失败：', db.safeStringify(error))
      wx.showToast({ title: String(error.message || error.errMsg || '提交失败，请重试').slice(0, 20), icon: 'none' })
    } finally {
      this.setData({ joinLoading: false })
    }
  },

  /** 重置查询，返回邀请码输入阶段 */
  resetSearch() {
    this.setData({ foundFamily: null, inviteCode: '', joinRoleIndex: -1 })
  },

  // ==================== 创建家庭 ====================

  onFamilyNameInput(e) {
    this.setData({ familyName: e.detail.value })
  },

  onCreateUserNameInput(e) {
    this.setData({ createUserName: e.detail.value })
  },

  /** 获取微信头像昵称 */
  getUserProfile() {
    wx.getUserProfile({
      desc: '用于完善用户资料',
      success: (res) => {
        const userInfo = res.userInfo
        const { activeTab } = this.data
        if (activeTab === 'join') {
          this.setData({ joinUserName: userInfo.nickName, joinAvatar: userInfo.avatarUrl })
        } else {
          this.setData({ createUserName: userInfo.nickName, createAvatar: userInfo.avatarUrl })
        }
      },
      fail: () => {
        wx.showToast({ title: '授权失败，请手动输入昵称', icon: 'none' })
      }
    })
  },

  async createFamily() {
    const { familyName, createUserName, createAvatar, createRoleIndex, roles } = this.data
    if (!familyName.trim()) {
      wx.showToast({ title: '请输入家庭名称', icon: 'none' })
      return
    }
    if (!createUserName.trim()) {
      wx.showToast({ title: '请输入您的昵称', icon: 'none' })
      return
    }
    if (createRoleIndex < 0) {
      wx.showToast({ title: '请选择您的身份', icon: 'none' })
      return
    }

    this.setData({ createLoading: true })
    try {
      let userId
      try {
        const res = await withTimeout(wx.cloud.callFunction({ name: 'login' }))
        userId = res.result && res.result.openid
      } catch (e) {
        userId = null
      }

      if (!userId) {
        wx.showModal({
          title: '网络异常',
          content: '获取用户身份失败，请检查网络连接后重试',
          showCancel: false,
          confirmText: '知道了'
        })
        this.setData({ createLoading: false })
        return
      }

      const familyResult = await db.createFamily(familyName, {
        userId,
        name: createUserName,
        avatar: createAvatar,
        memberRole: roles[createRoleIndex].key
      })

      const userInfo = { nickName: createUserName, avatarUrl: createAvatar, userId }
      app.saveUserInfo(userInfo, familyResult._id, familyResult.memberId)

      wx.showToast({ title: '创建成功！', icon: 'success' })
      setTimeout(() => {
        wx.switchTab({ url: '/pages/index/index' })
      }, 1500)
    } catch (error) {
      console.error('创建家庭失败：', db.safeStringify(error))
      wx.showToast({ title: '创建失败，请重试', icon: 'none' })
    } finally {
      this.setData({ createLoading: false })
    }
  }
})
