// pages/profile/profile.js
const app = getApp()
const db = require('../../utils/db.js')

Page({
  data: {
    userInfo: null,
    familyInfo: null,
    memberInfo: null,
    members: [],
    pointsHistory: [],
    isAdmin: false,
    isCreator: false,   // 是否为家庭创建人（仅创建人可注销家庭）
    pendingCount: 0,
    pendingCardCount: 0,  // 待确认的卡片兑换数量
    pendingTaskCount: 0,  // 待确认的任务完成数量
    loading: true,
    dissolving: false   // 注销操作进行中，防止重复点击
  },

  // 防重入标志，避免 onLoad + onShow 同时触发两次完整数据拉取
  _loading: false,

  onLoad() {
    // 实际加载由 onShow 统一触发
  },

  onShow() {
    this.checkLoginAndLoad()
  },

  // 检查登录状态，如果未登录则提示登录
  async checkLoginAndLoad() {
    const appInstance = getApp()

    // 检查是否已登录
    const userInfo = wx.getStorageSync('userInfo')
    const userId = wx.getStorageSync('userId')

    if (!userInfo || !userId || appInstance.isLoginExpired()) {
      // 未登录或登录过期，显示登录提示
      this.showLoginPrompt()
      this.setData({ loading: false, userInfo: null, familyInfo: null })
      this._loading = false
      return
    }

    // 已登录，加载用户资料
    this.loadProfile()
  },

  // 显示登录提示
  showLoginPrompt() {
    wx.showModal({
      title: '登录提示',
      content: '您还未登录，登录后可使用完整功能',
      confirmText: '快速登录',
      cancelText: '稍后',
      success: (res) => {
        if (res.confirm) {
          this.performLogin()
        }
      }
    })
  },

  // 执行登录操作
  async performLogin() {
    wx.showLoading({ title: '登录中...', mask: true })
    const appInstance = getApp()

    try {
      const success = await appInstance.manualLogin()

      wx.hideLoading()

      if (success) {
        wx.showToast({ title: '登录成功', icon: 'success', duration: 2000 })
        // 登录成功后刷新页面
        setTimeout(() => {
          this.loadProfile()
        }, 1500)
      } else {
        wx.showToast({ title: '登录失败，请重试', icon: 'none', duration: 2000 })
      }
    } catch (error) {
      wx.hideLoading()
      wx.showToast({ title: '登录异常，请重试', icon: 'none', duration: 2000 })
    }
  },

  async loadProfile() {
    if (this._loading) return
    this._loading = true

    const userInfo = wx.getStorageSync('userInfo')
    const familyId = wx.getStorageSync('familyId')
    const memberId = wx.getStorageSync('memberId')

    // 如果没有 userInfo，显示未登录状态
    if (!userInfo) {
      this.setData({
        loading: false,
        userInfo: null,
        familyInfo: null
      })
      this._loading = false
      return
    }

    // 如果有 userInfo 但没有 familyId，显示已登录但未加入家庭
    if (!familyId) {
      this.setData({
        loading: false,
        userInfo: userInfo,
        familyInfo: null
      })
      this._loading = false
      return
    }

    try {
      // 先单独获取家庭基本信息（后续逻辑依赖此数据，必须先行）
      const familyRes = await db.getById(db.COLLECTIONS.FAMILIES, familyId)

      if (!familyRes.data) {
        // 家庭不存在
        wx.removeStorageSync('familyId')
        this.setData({
          loading: false,
          userInfo: userInfo,
          familyInfo: null
        })
        return
      }
      
      // memberRes / membersRes / pointsRes 三者互不依赖，并行请求节省时间
      const [memberRes, membersRes, pointsRes] = await Promise.all([
        db.getById(db.COLLECTIONS.MEMBERS, memberId),
        db.getFamilyMembers(familyId),
        db.query(db.COLLECTIONS.POINTS, { memberId }, {
          orderBy: { field: 'createTime', order: 'desc' },
          limit: 10
        })
      ])

      // 若是管理员，查询待审核申请数量
      let pendingCount = 0
      const isAdmin = memberRes.data && memberRes.data.role === 'admin'
      if (isAdmin) {
        try {
          const pendingRes = await db.getPendingJoinRequests(familyId)
          pendingCount = (pendingRes.data || []).length
        } catch (e) { /* ignore */ }
      }

      // 查询待确认卡片兑换数量（所有成员都可见，家长需要处理）
      let pendingCardCount = 0
      try {
        const pendingCardsRes = await db.query('user_cards', { familyId, status: 'pending' })
        pendingCardCount = (pendingCardsRes.data || []).length
      } catch (e) { /* ignore */ }

      // 查询待确认任务完成数量
      let pendingTaskCount = 0
      try {
        const pendingTasksRes = await db.query('tasks', { familyId, status: 'submitted' })
        pendingTaskCount = (pendingTasksRes.data || []).length
      } catch (e) { /* ignore */ }

      // 判断当前成员是否为家庭创建人
      // 双重校验：memberId 匹配 OR userId(openid) 匹配（兜底，防止 Storage 中 memberId 与数据库不一致）
      const userId = wx.getStorageSync('userId')
      const byMemberId = !!(familyRes.data.createMemberId && memberId &&
        familyRes.data.createMemberId === memberId)
      const byUserId = !!(familyRes.data.createUserId && userId &&
        familyRes.data.createUserId === userId)
      const isCreator = byMemberId || byUserId

      console.log('[profile] isCreator 判断:', {
        memberId,
        userId,
        createMemberId: familyRes.data.createMemberId,
        createUserId: familyRes.data.createUserId,
        byMemberId,
        byUserId,
        isCreator
      })

      this.setData({
        userInfo: userInfo,
        familyInfo: familyRes.data,
        memberInfo: memberRes.data,
        members: membersRes.data || [],
        pointsHistory: pointsRes.data || [],
        isAdmin,
        isCreator,
        pendingCount,
        pendingCardCount,
        pendingTaskCount,
        loading: false
      })
    } catch (error) {
      console.error('加载资料失败：', db.safeStringify(error))
      this.setData({ 
        loading: false, 
        userInfo: userInfo 
      })
      wx.showToast({
        title: '加载失败: ' + String(error.message || error.errMsg || '未知错误').slice(0, 14),
        icon: 'none',
        duration: 3000
      })
    } finally {
      this._loading = false
    }
  },

  // 跳转到创建/加入家庭（默认展示"加入家庭" Tab）
  goToCreateFamily() {
    // 检查登录状态
    const appInstance = getApp()
    const userInfo = wx.getStorageSync('userInfo')
    const userId = wx.getStorageSync('userId')

    if (!userInfo || !userId || appInstance.isLoginExpired()) {
      // 未登录或登录过期，显示登录提示
      wx.showModal({
        title: '登录提示',
        content: '加入或创建家庭需要先登录',
        confirmText: '快速登录',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            this.performLogin()
          }
        }
      })
      return
    }

    // 已登录，直接跳转
    wx.navigateTo({
      url: '/pages/family/create-family'
    })
  },

  // 跳转到审核管理页面
  goToReviewRequests() {
    wx.navigateTo({
      url: '/pages/family/review-requests'
    })
  },

  // 跳转到卡片兑换审核页面
  goToCardConfirm() {
    wx.navigateTo({ url: '/pages/kid/card-confirm' })
  },

  // 跳转到任务完成确认页面
  goToTaskConfirm() {
    wx.navigateTo({ url: '/pages/kid/task-confirm' })
  },

  // 复制邀请码
  copyInviteCode() {
    const { familyInfo } = this.data
    if (!familyInfo || !familyInfo.inviteCode) return
    
    wx.setClipboardData({
      data: familyInfo.inviteCode,
      success: () => {
        wx.showToast({ title: '邀请码已复制', icon: 'success' })
      }
    })
  },

  // 跳转到成员管理
  goToMemberManage() {
    wx.navigateTo({
      url: '/pages/family/member-manage'
    })
  },

  // 跳转到积分排行
  goToRanking() {
    wx.showToast({ title: '积分排行功能开发中', icon: 'none' })
  },

  // 跳转到我的收藏
  goToMyFavorites() {
    wx.navigateTo({
      url: '/pages/activity/my-favorites'
    })
  },

  // 跳转到系统设置
  goToSettings() {
    wx.navigateTo({ url: '/pages/profile/settings' })
  },

  // 家庭足迹（功能开发中）
  viewFamilyTimeline() {
    wx.showToast({
      title: '家庭足迹功能开发中',
      icon: 'none',
      duration: 2000
    })
  },

  // 注销家庭（仅家庭创建人可操作）
  async dissolveFamily() {
    console.log('[dissolveFamily] 方法被调用，dissolving:', this.data.dissolving, 'familyInfo:', this.data.familyInfo && this.data.familyInfo._id)
    const { familyInfo, dissolving } = this.data
    if (dissolving) return
    if (!familyInfo) return

    // wx.showModal 用 Promise 封装，避免嵌套回调不触发的问题
    const confirmed = await new Promise(resolve => {
      wx.showModal({
        title: '注销家庭',
        content: '注销后家庭数据将永久删除，无法恢复，确认继续？',
        confirmText: '确认注销',
        confirmColor: '#ff4757',
        cancelText: '取消',
        success: res => resolve(res.confirm),
        fail: () => resolve(false)
      })
    })

    if (!confirmed) return
    this._doDissolve()
  },

  async _doDissolve() {
    const { familyInfo } = this.data
    if (!familyInfo) return

    console.log('[_doDissolve] 开始注销家庭:', familyInfo._id)
    this.setData({ dissolving: true })
    wx.showLoading({ title: '注销中...', mask: true })

    try {
      console.log('[_doDissolve] 调用 db.dissolveFamily...')
      await db.dissolveFamily(familyInfo._id)
      console.log('[_doDissolve] db.dissolveFamily 执行完成')

      // 清除本地登录态中的家庭信息（保留 userId/openid，不清除登录账号）
      wx.removeStorageSync('familyId')
      wx.removeStorageSync('memberId')
      const appInstance = getApp()
      if (appInstance) {
        appInstance.globalData.familyId = null
        appInstance.globalData.memberId = null
      }

      wx.hideLoading()
      wx.showToast({ title: '家庭已注销', icon: 'success', duration: 2000 })

      // 稍作延迟后刷新页面（让 Toast 显示完毕）
      setTimeout(() => {
        this.setData({
          familyInfo: null,
          memberInfo: null,
          members: [],
          pointsHistory: [],
          isAdmin: false,
          isCreator: false,
          pendingCount: 0,
          dissolving: false
        })
      }, 1800)
    } catch (error) {
      wx.hideLoading()
      this.setData({ dissolving: false })
      console.error('注销家庭失败：', db.safeStringify(error))
      wx.showModal({
        title: '注销失败',
        content: '注销过程中出现错误，部分数据可能未被清除，请重试或联系管理员。\n' +
          db.safeStringify(error).slice(0, 50),
        showCancel: false,
        confirmText: '知道了'
      })
    }
  },

  onPullDownRefresh() {
    this.loadProfile().then(() => wx.stopPullDownRefresh())
  },

  // 选择头像
  async chooseAvatar() {
    const userInfo = this.data.userInfo
    if (!userInfo) return

    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: async (res) => {
        const tempFilePath = res.tempFiles[0].tempFilePath

        wx.showLoading({ title: '上传中...', mask: true })

        try {
          // 上传图片到云存储
          const cloudPath = `avatars/${wx.getStorageSync('userId')}_${Date.now()}.jpg`
          const uploadRes = await wx.cloud.uploadFile({
            cloudPath: cloudPath,
            filePath: tempFilePath
          })

          const fileID = uploadRes.fileID

          // 更新用户信息
          const newUserInfo = {
            ...userInfo,
            avatarUrl: fileID
          }

          // 更新本地存储
          wx.setStorageSync('userInfo', newUserInfo)
          this.setData({ userInfo: newUserInfo })

          // 如果已加入家庭，更新成员表中的头像
          const memberId = wx.getStorageSync('memberId')
          if (memberId) {
            await db.update(db.COLLECTIONS.MEMBERS, memberId, { avatar: fileID })
          }

          wx.hideLoading()
          wx.showToast({ title: '头像设置成功', icon: 'success' })
        } catch (error) {
          wx.hideLoading()
          console.error('上传头像失败：', error)
          wx.showToast({ title: '上传失败，请重试', icon: 'none' })
        }
      }
    })
  },

  // 编辑昵称
  editNickname() {
    const userInfo = this.data.userInfo
    if (!userInfo) return

    wx.showModal({
      title: '编辑昵称',
      editable: true,
      placeholderText: '请输入昵称',
      content: userInfo.nickName || '',
      success: async (res) => {
        if (res.confirm && res.content && res.content.trim()) {
          const newNickName = res.content.trim()

          try {
            // 更新用户信息
            const newUserInfo = {
              ...userInfo,
              nickName: newNickName
            }

            // 更新本地存储
            wx.setStorageSync('userInfo', newUserInfo)
            this.setData({ userInfo: newUserInfo })

            // 如果已加入家庭，更新成员表中的昵称
            const memberId = wx.getStorageSync('memberId')
            if (memberId) {
              await db.update(db.COLLECTIONS.MEMBERS, memberId, { name: newNickName })
            }

            wx.showToast({ title: '昵称修改成功', icon: 'success' })
          } catch (error) {
            console.error('修改昵称失败：', error)
            wx.showToast({ title: '修改失败，请重试', icon: 'none' })
          }
        }
      }
    })
  }
})
