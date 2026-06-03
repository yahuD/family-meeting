// package-ai/pages/topic-detail/topic-detail.js
const api = require('../../utils/api')

Page({
  data: {
    topicId: null,
    topic: null,
    loading: true,
    // Expand/collapse state
    showEmotion: true,
    showScript: true,
    showPitfalls: true
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ topicId: options.id })
      this.loadDetail()
    }
  },

  async loadDetail() {
    this.setData({ loading: true })
    try {
      const res = await api.getTopicDetail(this.data.topicId)
      this.setData({ topic: res.data, loading: false })
    } catch (e) {
      this.setData({ loading: false })
      wx.showToast({ title: '加载失败', icon: 'none' })
    }
  },

  // 切换展开/收起
  toggleSection(e) {
    const key = e.currentTarget.dataset.key
    this.setData({ [key]: !this.data[key] })
  },

  // 复制话术
  copyScript(e) {
    const text = e.currentTarget.dataset.text
    wx.setClipboardData({
      data: text,
      success() {
        wx.showToast({ title: '已复制', icon: 'success' })
      }
    })
  },

  // 删除议题
  async deleteTopic() {
    const res = await new Promise(r => {
      wx.showModal({
        title: '确认删除',
        content: '删除后无法恢复，确定要删除该议题吗？',
        success: r
      })
    })
    if (!res.confirm) return

    try {
      await api.deleteTopic(this.data.topicId)
      wx.showToast({ title: '已删除', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 1500)
    } catch (e) {
      wx.showToast({ title: '删除失败', icon: 'none' })
    }
  },

  // 分享
  onShareAppMessage() {
    const { topic } = this.data
    return {
      title: topic ? (topic.analysis ? topic.analysis.summary : topic.title) : 'AI亲子沟通分析',
      path: `/package-ai/pages/topic-detail/topic-detail?id=${this.data.topicId}`
    }
  },

  // 返回首页
  goHome() {
    wx.switchTab({ url: '/pages/index/index' })
  }
})
