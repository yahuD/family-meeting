// package-ai/pages/ai-home/ai-home.js
const api = require('../../utils/api')
const app = getApp()

Page({
  data: {
    loading: true,
    userPlan: 'free',
    topicsUsed: 0,
    recentTopics: [],
    showCreatePanel: false,
    inputText: '',
    childAge: '',
    ageOptions: [3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18],
    ageIndex: 0,
    submitting: false
  },

  onLoad() {
    // Ensure login
    app.onLoginReady(() => {
      this.loadData()
    })
  },

  onShow() {
    if (app._loginReady) {
      this.loadData()
    }
  },

  async loadData() {
    this.setData({ loading: true })
    try {
      const userId = wx.getStorageSync('userId')
      if (!userId) {
        this.setData({ loading: false })
        return
      }

      const [profileRes, topicsRes] = await Promise.all([
        api.getUserProfile().catch(() => ({ data: { plan: 'free', topicsUsed: 0 } })),
        api.getTopics(userId, 1, 5).catch(() => ({ data: { records: [] } }))
      ])

      this.setData({
        userPlan: (profileRes.data && profileRes.data.plan) || 'free',
        topicsUsed: (profileRes.data && profileRes.data.topicsUsed) || 0,
        recentTopics: (topicsRes.data && topicsRes.data.records) || [],
        loading: false
      })
    } catch (e) {
      this.setData({ loading: false })
      wx.showToast({ title: '加载失败', icon: 'none' })
    }
  },

  // 打开创建面板
  openCreatePanel() {
    this.setData({ showCreatePanel: true, inputText: '', childAge: '', ageIndex: 0 })
  },

  closeCreatePanel() {
    this.setData({ showCreatePanel: false })
  },

  onInputChange(e) {
    this.setData({ inputText: e.detail.value })
  },

  onAgeChange(e) {
    const idx = parseInt(e.detail.value)
    this.setData({ ageIndex: idx, childAge: this.data.ageOptions[idx] })
  },

  // 提交文字议题
  async submitTopic() {
    const { inputText, childAge } = this.data
    if (!inputText.trim()) {
      wx.showToast({ title: '请输入议题内容', icon: 'none' })
      return
    }
    if (inputText.trim().length < 5) {
      wx.showToast({ title: '议题内容至少5个字', icon: 'none' })
      return
    }

    this.setData({ submitting: true })
    try {
      const res = await api.createTopic(inputText.trim(), childAge || null)
      wx.showToast({ title: '分析完成', icon: 'success' })

      // Navigate to detail
      const topicId = (res.data && res.data.id)
      if (topicId) {
        wx.navigateTo({
          url: `/package-ai/pages/topic-detail/topic-detail?id=${topicId}`
        })
      }

      this.setData({ showCreatePanel: false, submitting: false })
      this.loadData()
    } catch (e) {
      this.setData({ submitting: false })
      wx.showModal({
        title: '提交失败',
        content: e.message || '请稍后重试',
        showCancel: false
      })
    }
  },

  // 跳转录音页面
  goToVoiceRecord() {
    wx.navigateTo({
      url: '/package-ai/pages/topic-create/topic-create?mode=voice'
    })
  },

  // 跳转议题详情
  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/package-ai/pages/topic-detail/topic-detail?id=${id}`
    })
  },

  // 跳转历史
  goToHistory() {
    wx.navigateTo({
      url: '/package-ai/pages/topic-history/topic-history'
    })
  },

  // 跳转关联分析
  goToCorrelation() {
    wx.navigateTo({
      url: '/package-ai/pages/correlation/correlation'
    })
  },

  onPullDownRefresh() {
    this.loadData().then(() => wx.stopPullDownRefresh())
  }
})
