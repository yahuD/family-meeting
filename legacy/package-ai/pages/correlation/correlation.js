// package-ai/pages/correlation/correlation.js
const api = require('../../utils/api')

Page({
  data: {
    topicIds: [],
    childAge: null,
    loading: false,
    result: null,
    error: null
  },

  onLoad(options) {
    if (options.ids) {
      this.setData({ topicIds: options.ids.split(',').map(Number) })
      this.loadCorrelation()
    }
  },

  async loadCorrelation() {
    const { topicIds, childAge } = this.data
    if (topicIds.length < 2) {
      this.setData({ error: '请至少选择2个议题' })
      return
    }

    this.setData({ loading: true, error: null, result: null })

    try {
      const res = await api.getCorrelation(topicIds, childAge || null)
      this.setData({ result: res.data, loading: false })
    } catch (e) {
      this.setData({
        error: e.message || '分析失败，请稍后重试',
        loading: false
      })
    }
  },

  retry() {
    this.loadCorrelation()
  },

  onShareAppMessage() {
    return {
      title: '亲子沟通议题关联分析',
      path: `/package-ai/pages/correlation/correlation?ids=${this.data.topicIds.join(',')}`
    }
  }
})
