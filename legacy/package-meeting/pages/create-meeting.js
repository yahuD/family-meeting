// pages/meeting/create-meeting.js
const db = require('../../utils/db.js')

Page({
  data: {
    title: '',
    description: '',
    scheduledTime: '',   // 预定计划时间（ISO 字符串），选填
    agendaItems: [],
    newAgendaItem: '',
    loading: false,

    // ===== AI 议程生成 =====
    showAiPanel: false,       // 弹窗是否显示
    aiTopic: '',              // 用户输入的计划主题描述
    aiTopicEmpty: true,       // aiTopic 是否为空（用于 disabled 绑定，小程序不支持内联 .trim()）
    aiLoading: false,         // AI 请求中
    aiSuggestions: [],        // AI 返回的议程建议 [{text, selected}]
    selectedCount: 0,         // 已勾选数量

    // ===== 创建成功引导 =====
    showSuccessGuide: false,  // 是否显示创建成功引导层
    createdTitle: '',         // 刚创建的计划标题
    hasFamily: false          // 是否有家庭（用于引导层逻辑分支）
  },

  // ==================== 表单输入 ====================

  onTitleInput(e) {
    this.setData({ title: e.detail.value })
  },

  // TDesign t-input bind:change 事件
  onTitleChange(e) {
    this.setData({ title: e.detail.value })
  },

  onDescriptionInput(e) {
    this.setData({ description: e.detail.value })
  },

  onScheduledTimeChange(e) {
    this.setData({ scheduledTime: e.detail.value })
  },

  onNewAgendaInput(e) {
    this.setData({ newAgendaItem: e.detail.value })
  },

  // ==================== 手动添加/删除议程 ====================

  addAgendaItem() {
    const { newAgendaItem, agendaItems } = this.data
    if (!newAgendaItem.trim()) {
      wx.showToast({ title: '请输入议程内容', icon: 'none' })
      return
    }
    this.setData({
      agendaItems: [...agendaItems, newAgendaItem.trim()],
      newAgendaItem: ''
    })
  },

  removeAgendaItem(e) {
    const index = e.currentTarget.dataset.index
    const agendaItems = [...this.data.agendaItems]
    agendaItems.splice(index, 1)
    this.setData({ agendaItems })
  },

  // ==================== AI 议程生成 ====================

  /** 打开 AI 弹窗 */
  openAiPanel() {
    if (this.data.aiLoading) return
    this.setData({
      showAiPanel: true,
      aiTopic: '',
      aiTopicEmpty: true,
      aiSuggestions: [],
      selectedCount: 0
    })
  },

  /** 关闭 AI 弹窗 */
  closeAiPanel() {
    this.setData({ showAiPanel: false })
  },

  /** TDesign Popup visible-change 事件适配 */
  onAiPanelVisibleChange(e) {
    if (!e.detail.visible) {
      this.setData({ showAiPanel: false })
    }
  },

  /** 输入计划主题 */
  onAiTopicInput(e) {
    const aiTopic = e.detail.value
    this.setData({ aiTopic, aiTopicEmpty: !aiTopic.trim() })
  },

  /** 点击快速示例标签，填入输入框 */
  fillExample(e) {
    const aiTopic = e.currentTarget.dataset.text
    this.setData({ aiTopic, aiTopicEmpty: !aiTopic.trim() })
  },

  /** 调用云函数生成议程 */
  async generateAgendas() {
    const { aiTopic, aiLoading } = this.data
    if (aiLoading || !aiTopic.trim()) return

    this.setData({ aiLoading: true })

    try {
      const res = await wx.cloud.callFunction({
        name: 'aiAgenda',
        data: { topic: aiTopic.trim() },
        timeout: 25000  // 设置前端超时时间为25秒
      })

      const result = res.result
      if (!result) {
        throw new Error('云函数无返回')
      }

      // 未配置 API Key 或临时使用模拟数据时，仍然正常展示
      const agendas = result.agendas || []

      if (!result.success && !result.mock) {
        wx.showToast({
          title: result.error || 'AI 生成失败，请重试',
          icon: 'none',
          duration: 3000
        })
        return
      }

      if (result.notice) {
        console.log('[AI] 通知:', result.notice)
      }

      if (agendas.length === 0) {
        wx.showToast({ title: '未能生成议程，请换个描述试试', icon: 'none' })
        return
      }

      // 默认全选
      const aiSuggestions = agendas.map(text => ({ text, selected: true }))
      this.setData({
        aiSuggestions,
        selectedCount: aiSuggestions.length
      })

    } catch (err) {
      console.error('AI 生成议程失败：', err)
      const errorMsg = err.errMsg || err.message || '网络异常，请重试'

      // 判断是否是超时错误
      if (errorMsg.includes('timeout') || errorMsg.includes('超时')) {
        wx.showModal({
          title: '生成超时',
          content: 'AI 响应较慢，请稍后再试。您也可以手动添加议程。',
          showCancel: false,
          confirmText: '知道了'
        })
      } else {
        wx.showToast({
          title: errorMsg.slice(0, 20),
          icon: 'none',
          duration: 3000
        })
      }
    } finally {
      this.setData({ aiLoading: false })
    }
  },

  /** 切换单条建议的选中状态 */
  toggleSuggestion(e) {
    const index = Number(e.currentTarget.dataset.index)
    const aiSuggestions = [...this.data.aiSuggestions]
    aiSuggestions[index] = {
      ...aiSuggestions[index],
      selected: !aiSuggestions[index].selected
    }
    const selectedCount = aiSuggestions.filter(s => s.selected).length
    this.setData({ aiSuggestions, selectedCount })
  },

  /** 重新生成：回到输入状态 */
  reGenerate() {
    this.setData({ aiSuggestions: [], selectedCount: 0 })
  },

  /** 确认添加已勾选的议程到列表 */
  confirmSuggestions() {
    const { aiSuggestions, agendaItems } = this.data
    const selected = aiSuggestions.filter(s => s.selected).map(s => s.text)
    if (selected.length === 0) return

    // 去重：已有相同内容的不重复添加
    const existing = new Set(agendaItems)
    const toAdd = selected.filter(s => !existing.has(s))
    const merged = [...agendaItems, ...toAdd]

    this.setData({
      agendaItems: merged,
      showAiPanel: false,
      aiSuggestions: [],
      selectedCount: 0
    })

    const skipped = selected.length - toAdd.length
    const msg = skipped > 0
      ? `已添加 ${toAdd.length} 条（${skipped} 条重复已跳过）`
      : `已添加 ${toAdd.length} 条议程`
    wx.showToast({ title: msg, icon: 'success', duration: 2000 })
  },

  // ==================== 创建计划 ====================

  async createMeeting() {
    const { title, description, scheduledTime, agendaItems } = this.data

    if (!title.trim()) {
      wx.showToast({ title: '请输入计划标题', icon: 'none' })
      return
    }

    if (agendaItems.length === 0) {
      wx.showToast({ title: '请至少添加一项议程', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    try {
      const familyId = wx.getStorageSync('familyId')
      const memberId = wx.getStorageSync('memberId')

      // 允许 familyId 为空（单人模式）

      await db.createMeeting(familyId, {
        title: title.trim(),
        description,
        scheduledTime: scheduledTime || null,
        createMemberId: memberId,
        agendaItems
      })

      // 创建成功，显示引导层
      wx.showToast({ title: '创建成功！', icon: 'success', duration: 800 })
      const hasFamily = !!wx.getStorageSync('familyId')
      this.setData({
        showSuccessGuide: true,
        createdTitle: title.trim(),
        hasFamily
      })
    } catch (error) {
      console.error('创建计划失败：', db.safeStringify(error))
      wx.showToast({
        title: String(error.message || error.errMsg || '创建失败').slice(0, 20),
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 支持从首页 AI 入口直接打开 AI 议程生成弹窗
  onLoad(options) {
    if (options.openAi === 'true') {
      this.openAiPanel()
    }
  },

  // 引导层：直接返回首页
  goBack() {
    wx.navigateBack()
  },

  // 引导层：去创建家庭
  goCreateFamily() {
    wx.navigateTo({ url: '/package-family/pages/create-family' })
  },

  // 分享给朋友（onShareAppMessage 触发）
  onShareAppMessage() {
    const { createdTitle } = this.data
    return {
      title: `我制定了一个家庭计划：${createdTitle}，来一起看看！`,
      path: '/pages/index/index'
    }
  },

  // 分享到朋友圈（onShareTimeline 触发）
  onShareTimeline() {
    const { createdTitle } = this.data
    return {
      title: `我们家的计划：${createdTitle} 🌟`
    }
  }
})
