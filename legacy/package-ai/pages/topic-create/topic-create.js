// package-ai/pages/topic-create/topic-create.js
const api = require('../../utils/api')

Page({
  data: {
    mode: 'voice',  // voice / text
    // 录音状态
    recording: false,
    recordTime: 0,
    recordTimer: null,
    voicePath: '',
    voiceDuration: 0,
    // 文字状态
    inputText: '',
    childAge: null,
    ageOptions: [3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18],
    ageIndex: 0,
    submitting: false
  },

  onLoad(options) {
    if (options.mode) {
      this.setData({ mode: options.mode })
    }
  },

  // 切换输入模式
  switchMode(e) {
    this.setData({ mode: e.currentTarget.dataset.mode })
  },

  // ========== 录音 ==========

  startRecord() {
    this.setData({ recording: true, recordTime: 0, voicePath: '' })

    const recorderManager = wx.getRecorderManager()
    recorderManager.start({
      duration: 300000,  // 最大5分钟
      sampleRate: 16000,
      numberOfChannels: 1,
      encodeBitRate: 48000,
      format: 'mp3'
    })

    this.setData({ recorderManager })

    // 开始计时
    const timer = setInterval(() => {
      this.setData({ recordTime: this.data.recordTime + 1 })
    }, 1000)
    this.setData({ recordTimer: timer })

    // 录音结束回调
    recorderManager.onStop((res) => {
      clearInterval(this.data.recordTimer)
      this.setData({
        recording: false,
        voicePath: res.tempFilePath,
        voiceDuration: Math.round(res.duration / 1000)
      })
    })

    recorderManager.onError((err) => {
      clearInterval(this.data.recordTimer)
      this.setData({ recording: false })
      wx.showToast({ title: '录音失败', icon: 'none' })
    })
  },

  stopRecord() {
    const { recorderManager, recordTimer } = this.data
    if (recorderManager) {
      recorderManager.stop()
    }
    if (recordTimer) {
      clearInterval(recordTimer)
    }
    this.setData({ recording: false })
  },

  formatTime(seconds) {
    const m = Math.floor(seconds / 60)
    const s = seconds % 60
    return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
  },

  deleteVoice() {
    this.setData({ voicePath: '', voiceDuration: 0 })
  },

  // ========== 文字输入 ==========

  onInputChange(e) {
    this.setData({ inputText: e.detail.value })
  },

  onAgeChange(e) {
    const idx = parseInt(e.detail.value)
    this.setData({ ageIndex: idx, childAge: this.data.ageOptions[idx] })
  },

  // ========== 提交 ==========

  async submitVoice() {
    const { voicePath } = this.data
    if (!voicePath) {
      wx.showToast({ title: '请先录音', icon: 'none' })
      return
    }

    this.setData({ submitting: true })
    wx.showLoading({ title: '上传分析中...' })

    try {
      const userId = wx.getStorageSync('userId')
      const res = await new Promise((resolve, reject) => {
        wx.uploadFile({
          url: 'http://localhost:8080/api/v1/ai/topics/voice',
          filePath: voicePath,
          name: 'file',
          formData: {
            userId: userId,
            duration: String(this.data.voiceDuration),
            childAge: String(this.data.childAge || '')
          },
          success(res) {
            try { resolve(JSON.parse(res.data)) } catch(e) { reject(new Error('解析失败')) }
          },
          fail(err) { reject(err) }
        })
      })

      wx.hideLoading()
      const topicId = (res.data && res.data.id)
      if (topicId) {
        wx.showToast({ title: '已提交，转写中...', icon: 'success' })
        wx.redirectTo({
          url: `/package-ai/pages/topic-detail/topic-detail?id=${topicId}`
        })
      } else {
        throw new Error('创建失败')
      }
    } catch (e) {
      wx.hideLoading()
      this.setData({ submitting: false })
      wx.showModal({
        title: '提交失败',
        content: e.message || '请检查网络连接',
        showCancel: false
      })
    }
  },

  async submitText() {
    const { inputText, childAge } = this.data
    if (!inputText.trim()) {
      wx.showToast({ title: '请输入内容', icon: 'none' })
      return
    }

    this.setData({ submitting: true })
    try {
      const res = await api.createTopic(inputText.trim(), childAge || null)
      const topicId = (res.data && res.data.id)
      if (topicId) {
        wx.redirectTo({
          url: `/package-ai/pages/topic-detail/topic-detail?id=${topicId}`
        })
      }
    } catch (e) {
      this.setData({ submitting: false })
      wx.showToast({ title: e.message || '提交失败', icon: 'none' })
    }
  }
})
