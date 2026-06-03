// package-ai/pages/topic-history/topic-history.js
const api = require('../../utils/api')

Page({
  data: {
    topics: [],
    page: 1,
    hasMore: true,
    loading: false,
    // Multi-select for correlation
    selectMode: false,
    selectedIds: []
  },

  onLoad() {
    this.loadTopics()
  },

  async loadTopics() {
    if (this.data.loading || !this.data.hasMore) return
    this.setData({ loading: true })

    try {
      const userId = wx.getStorageSync('userId')
      const res = await api.getTopics(userId, this.data.page, 20)
      const records = (res.data && res.data.records) || []
      this.setData({
        topics: this.data.page === 1 ? records : [...this.data.topics, ...records],
        hasMore: records.length === 20,
        page: this.data.page + 1,
        loading: false
      })
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  // 下拉加载更多
  onReachBottom() {
    this.loadTopics()
  },

  onPullDownRefresh() {
    this.setData({ page: 1, hasMore: true, topics: [] })
    this.loadTopics().then(() => wx.stopPullDownRefresh())
  },

  // 跳转详情
  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/package-ai/pages/topic-detail/topic-detail?id=${id}`
    })
  },

  // 删除
  async deleteTopic(e) {
    const id = e.currentTarget.dataset.id
    const res = await new Promise(r => {
      wx.showModal({ title: '确认删除', content: '删除后无法恢复', success: r })
    })
    if (!res.confirm) return

    try {
      await api.deleteTopic(id)
      wx.showToast({ title: '已删除', icon: 'success' })
      // Remove from list
      this.setData({
        topics: this.data.topics.filter(t => t.id !== id)
      })
    } catch (err) {
      wx.showToast({ title: '删除失败', icon: 'none' })
    }
  },

  // 进入关联分析选择模式
  enterSelectMode() {
    this.setData({ selectMode: true, selectedIds: [] })
  },

  exitSelectMode() {
    this.setData({ selectMode: false, selectedIds: [] })
  },

  toggleSelect(e) {
    const id = e.currentTarget.dataset.id
    const { selectedIds } = this.data
    const idx = selectedIds.indexOf(id)
    if (idx >= 0) {
      selectedIds.splice(idx, 1)
    } else {
      if (selectedIds.length >= 5) {
        wx.showToast({ title: '最多选择5个议题', icon: 'none' })
        return
      }
      selectedIds.push(id)
    }
    this.setData({ selectedIds: [...selectedIds] })
  },

  goCorrelation() {
    const { selectedIds } = this.data
    if (selectedIds.length < 2) {
      wx.showToast({ title: '请至少选择2个议题', icon: 'none' })
      return
    }
    wx.navigateTo({
      url: `/package-ai/pages/correlation/correlation?ids=${selectedIds.join(',')}`
    })
  }
})
