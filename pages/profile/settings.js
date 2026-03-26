// pages/profile/settings.js
const db = require('../../utils/db.js')

Page({
  data: {
    isCreator: false,
    familyInfo: null,
    dissolving: false
  },

  onLoad() {
    this._initCreator()
  },

  _initCreator() {
    const familyId  = wx.getStorageSync('familyId')
    const memberId  = wx.getStorageSync('memberId')
    const userId    = wx.getStorageSync('userId')

    if (!familyId) return

    db.getById(db.COLLECTIONS.FAMILIES, familyId).then(res => {
      if (!res.data) return
      const byMemberId = !!(res.data.createMemberId && memberId && res.data.createMemberId === memberId)
      const byUserId   = !!(res.data.createUserId   && userId   && res.data.createUserId   === userId)
      this.setData({ familyInfo: res.data, isCreator: byMemberId || byUserId })
    }).catch(() => {})
  },

  goToAbout() {
    wx.navigateTo({ url: '/pages/profile/about' })
  },

  // 客服消息回调（可选）
  handleContact(e) {
    console.log('客服消息回调：', e.detail)
    // 可以在这里记录客服会话的开始时间等信息
  },

  logout() {
    wx.showModal({
      title: '退出登录',
      content: '退出后需要重新登录才能使用',
      confirmText: '确认退出',
      confirmColor: '#ff4757',
      success: (res) => {
        if (res.confirm) {
          // 清除本地存储
          wx.clearStorageSync()
          // 清除 globalData
          const app = getApp()
          if (app) {
            app.globalData.userId = null
            app.globalData.userInfo = null
            app.globalData.familyId = null
            app.globalData.memberId = null
          }
          wx.showToast({ title: '已退出登录', icon: 'success' })
          // 跳转到首页
          setTimeout(() => {
            wx.reLaunch({ url: '/pages/index/index' })
          }, 1500)
        }
      }
    })
  },

  // ===== 注销家庭（从 profile.js 迁移过来） =====
  async dissolveFamily() {
    const { familyInfo, dissolving } = this.data
    if (dissolving || !familyInfo) return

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

    this.setData({ dissolving: true })
    wx.showLoading({ title: '注销中...', mask: true })

    try {
      await db.dissolveFamily(familyInfo._id)

      wx.removeStorageSync('familyId')
      wx.removeStorageSync('memberId')
      const appInstance = getApp()
      if (appInstance) {
        appInstance.globalData.familyId = null
        appInstance.globalData.memberId = null
      }

      wx.hideLoading()
      wx.showToast({ title: '家庭已注销', icon: 'success', duration: 2000 })

      setTimeout(() => {
        wx.navigateBack()
      }, 1800)
    } catch (error) {
      wx.hideLoading()
      this.setData({ dissolving: false })
      wx.showModal({
        title: '注销失败',
        content: '注销过程中出现错误，请重试或联系管理员。\n' +
          db.safeStringify(error).slice(0, 50),
        showCancel: false,
        confirmText: '知道了'
      })
    }
  }
})
