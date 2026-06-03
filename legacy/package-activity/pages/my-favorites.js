// package-activity/pages/my-favorites.js
const app = getApp()
const db = require('../../utils/db.js')

Page({
  data: {
    favorites: [],   // 收藏的完整活动列表
    loading: true,

    // ─── 参与活动弹窗 ───
    showJoinModal: false,
    currentActivity: null,
    familyMembers: [],
    activityPhotos: []
  },

  // 防重入标志，避免 onLoad + onShow 同时触发两次请求
  _loading: false,

  onLoad() {
    // 实际加载由 onShow 统一触发，onLoad 仅做初始化操作
  },

  onShow() {
    this.loadFavorites()
  },

  // 获取当前用户 ID（openid，由 app.js autoLogin 写入 storage）
  _getUserId() {
    return wx.getStorageSync('userId') || null
  },

  async loadFavorites() {
    if (this._loading) return
    this._loading = true
    this.setData({ loading: true })
    try {
      const res = await db.getMyFavorites()
      this.setData({ favorites: res.data || [], loading: false })
    } catch (err) {
      console.error('加载收藏失败：', db.safeStringify(err))
      wx.showToast({ title: '加载失败，请重试', icon: 'none' })
      this.setData({ loading: false })
    } finally {
      this._loading = false
    }
  },

  // 取消收藏
  async removeFavorite(e) {
    const activityId = e.currentTarget.dataset.id
    const activityTitle = e.currentTarget.dataset.title

    wx.showModal({
      title: '取消收藏',
      content: `确定取消收藏「${activityTitle}」？`,
      confirmText: '取消收藏',
      confirmColor: '#ff4757',
      success: async (res) => {
        if (!res.confirm) return
        // 乐观更新
        const prev = this.data.favorites
        this.setData({ favorites: prev.filter(a => a.id !== activityId) })
        try {
          const userId = this._getUserId()
          await db.toggleActivityFavorite(userId, activityId)
          wx.showToast({ title: '已取消收藏', icon: 'none' })
        } catch (err) {
          // 回滚
          this.setData({ favorites: prev })
          wx.showToast({ title: '操作失败，请重试', icon: 'none' })
        }
      }
    })
  },

  // 参与活动 —— 与 activity.js joinActivity 逻辑完全一致
  async joinActivity(e) {
    const activityId = e.currentTarget.dataset.id
    const appInstance = getApp()
    const userInfo = wx.getStorageSync('userInfo')
    const userId = wx.getStorageSync('userId')

    // 检查登录状态
    if (!userInfo || !userId || appInstance.isLoginExpired()) {
      wx.showModal({
        title: '登录提示',
        content: '您还未登录，登录后可使用完整功能',
        confirmText: '快速登录',
        cancelText: '稍后',
        success: (res) => {
          if (res.confirm) this.performLogin()
        }
      })
      return
    }

    const activity = this.data.favorites.find(a => a.id === activityId)
    if (!activity) return

    const familyId = wx.getStorageSync('familyId')
    if (!familyId) {
      wx.showToast({ title: '请先加入家庭', icon: 'none' })
      return
    }

    // 加载家庭成员列表
    try {
      const membersRes = await db.getFamilyMembers(familyId)
      const familyMembers = (membersRes.data || []).map(m => ({
        ...m,
        selected: false
      }))

      this.setData({
        showJoinModal: true,
        currentActivity: activity,
        familyMembers,
        activityPhotos: []
      })
    } catch (error) {
      console.error('加载家庭成员失败：', db.safeStringify(error))
      wx.showToast({ title: '加载失败，请重试', icon: 'none' })
    }
  },

  // 关闭参与活动弹窗
  closeJoinModal() {
    this.setData({
      showJoinModal: false,
      currentActivity: null,
      familyMembers: [],
      activityPhotos: []
    })
  },

  // TDesign Popup visible-change 事件处理
  onPopupVisibleChange(e) {
    if (!e.detail.visible) {
      this.closeJoinModal()
    }
  },

  // 切换家庭成员选择
  toggleMember(e) {
    const memberId = e.currentTarget.dataset.id
    const familyMembers = this.data.familyMembers.map(m =>
      m._id === memberId ? { ...m, selected: !m.selected } : m
    )
    this.setData({ familyMembers })
  },

  // 选择照片
  choosePhoto() {
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePath = res.tempFiles[0].tempFilePath
        this.setData({ activityPhotos: [tempFilePath] })
      }
    })
  },

  // 预览照片
  previewPhoto(e) {
    const url = e.currentTarget.dataset.url
    wx.previewImage({ current: url, urls: [url] })
  },

  // 删除照片
  deletePhoto() {
    this.setData({ activityPhotos: [] })
  },

  // 确认参与活动
  async confirmJoinActivity() {
    const selectedMembers = this.data.familyMembers.filter(m => m.selected)
    if (selectedMembers.length === 0) {
      wx.showToast({ title: '请至少选择一位家庭成员', icon: 'none' })
      return
    }

    const familyId = wx.getStorageSync('familyId')
    if (!familyId) {
      wx.showToast({ title: '请先加入家庭', icon: 'none' })
      return
    }

    const activity = this.data.currentActivity
    const activityPhotos = this.data.activityPhotos

    wx.showLoading({ title: '提交中...' })

    try {
      // 上传照片到云存储
      const photoUrls = []
      for (const photo of activityPhotos) {
        const uploadRes = await wx.cloud.uploadFile({
          cloudPath: `activity-photos/${Date.now()}-${Math.random().toString(36).substr(2)}.jpg`,
          filePath: photo
        })
        photoUrls.push(uploadRes.fileID)
      }

      // 为每个选中的成员增加积分
      const promises = selectedMembers.map(member =>
        db.addPoints(member._id, activity.points, `参与活动：${activity.title}`)
      )
      await Promise.all(promises)

      // 保存活动参与记录
      await db.addActivityParticipation({
        familyId: familyId,
        activityId: activity.id,
        activityTitle: activity.title,
        activityPoints: activity.points,
        memberIds: selectedMembers.map(m => m._id),
        memberNames: selectedMembers.map(m => m.name).join(', '),
        photoUrls: photoUrls
      })

      wx.hideLoading()
      wx.showToast({ title: '活动参与成功！', icon: 'success', duration: 2000 })
      this.closeJoinModal()

      // 刷新资料页积分
      const pages = getCurrentPages()
      const profilePage = pages.find(p => p.route === 'pages/profile/profile')
      if (profilePage) profilePage.loadProfile()
    } catch (error) {
      wx.hideLoading()
      console.error('参与活动失败：', db.safeStringify(error))
      wx.showToast({ title: '操作失败，请重试', icon: 'none' })
    }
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
        setTimeout(() => { this.loadFavorites() }, 1500)
      } else {
        wx.showToast({ title: '登录失败，请重试', icon: 'none', duration: 2000 })
      }
    } catch (error) {
      wx.hideLoading()
      wx.showToast({ title: '登录异常，请重试', icon: 'none', duration: 2000 })
    }
  },

  // 去活动广场
  goToActivity() {
    wx.switchTab({ url: '/pages/activity/activity' })
  },

  onPullDownRefresh() {
    this.loadFavorites().then(() => wx.stopPullDownRefresh())
  }
})
