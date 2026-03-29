// pages/activity/my-favorites.js
const app = getApp()
const db = require('../../utils/db.js')

Page({
  data: {
    favorites: [],   // 收藏的完整活动列表
    loading: true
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
          await db.toggleActivityFavorite(null, activityId)
          wx.showToast({ title: '已取消收藏', icon: 'none' })
        } catch (err) {
          // 回滚
          this.setData({ favorites: prev })
          wx.showToast({ title: '操作失败，请重试', icon: 'none' })
        }
      }
    })
  },

  // 开始活动
  startActivity(e) {
    const activityId = e.currentTarget.dataset.id
    const activity = this.data.favorites.find(a => a.id === activityId)
    if (!activity) return

    wx.showModal({
      title: '开始活动',
      content: `确定要开始「${activity.title}」吗？完成后可获得 ${activity.points} 积分`,
      confirmText: '开始',
      success: async (res) => {
        if (!res.confirm) return
        const memberId = wx.getStorageSync('memberId')
        if (!memberId) {
          wx.showToast({ title: '请先加入家庭', icon: 'none' })
          return
        }
        wx.showLoading({ title: '记录中...' })
        try {
          await db.addPoints(memberId, activity.points, `完成活动：${activity.title}`)
          wx.hideLoading()
          wx.showToast({ title: `获得 ${activity.points} 积分！`, icon: 'success', duration: 2000 })
        } catch (err) {
          wx.hideLoading()
          wx.showToast({ title: '操作失败，请重试', icon: 'none' })
        }
      }
    })
  },

  // 去活动广场
  goToActivity() {
    wx.switchTab({ url: '/pages/activity/activity' })
  },

  onPullDownRefresh() {
    this.loadFavorites().then(() => wx.stopPullDownRefresh())
  }
})
