// pages/profile/about.js

const ADMIN_PWD = '861018'
// 点击超时阈值：两次点击间隔超过此值则重置计数（毫秒）
const TAP_TIMEOUT = 1500

Page({
  data: {
    tapCount: 0,       // 当前连续点击次数
    showPwdModal: false,
    adminPwd: '',
    pwdError: '',
    version: ''        // 小程序版本号
  },

  onLoad() {
    try {
      const accountInfo = wx.getAccountInfoSync()
      const ver = accountInfo.miniProgram.version
      // 正式版有 version 字段；开发版/体验版该字段为空字符串
      this.setData({ version: ver || '开发版' })
    } catch (e) {
      this.setData({ version: '' })
    }
  },

  _tapTimer: null,     // 超时计时器

  /** 连续点击标题 5 次，出现密码弹窗 */
  onTitleTap() {
    // 清除上一个超时计时器，重新计时
    if (this._tapTimer) clearTimeout(this._tapTimer)

    const newCount = this.data.tapCount + 1

    if (newCount >= 5) {
      // 达到 5 次，弹出密码框，重置计数
      this.setData({ tapCount: 0, showPwdModal: true, adminPwd: '', pwdError: '' })
      return
    }

    this.setData({ tapCount: newCount })

    // 超过 TAP_TIMEOUT 毫秒无点击则重置
    this._tapTimer = setTimeout(() => {
      this.setData({ tapCount: 0 })
    }, TAP_TIMEOUT)
  },

  closePwdModal() {
    this.setData({ showPwdModal: false, adminPwd: '', pwdError: '' })
  },

  onPwdInput(e) {
    this.setData({ adminPwd: e.detail.value, pwdError: '' })
  },

  confirmPwd() {
    const { adminPwd } = this.data
    if (!adminPwd) {
      this.setData({ pwdError: '请输入密码' })
      return
    }
    if (adminPwd !== ADMIN_PWD) {
      this.setData({ pwdError: '密码错误，请重试', adminPwd: '' })
      return
    }
    // 密码正确 → 跳转管理员后台
    this.setData({ showPwdModal: false, adminPwd: '', pwdError: '' })
    wx.navigateTo({ url: '/package-profile/pages/admin-dashboard' })
  },

  onUnload() {
    if (this._tapTimer) clearTimeout(this._tapTimer)
  }
})
