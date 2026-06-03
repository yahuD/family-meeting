// pages/profile/admin-dashboard.js
// 管理员数据统计后台

const DEFAULT_ACTIVITY = {
  title: '',
  category: '亲子',
  estimatedTime: '',
  points: 10,
  description: ''
}

const DEFAULT_CARD = {
  name: '',
  category: 'privilege',
  rarity: 'common',
  description: '',
  icon: '🎁',
  requiresConfirm: true,
  isActive: true,
  legendPrize: ''   // 仅传说卡使用
}

Page({
  data: {
    loading: true,
    activeTab: 'stats',

    // 概览数据
    stats: {},

    // 家庭列表
    families: [],
    filteredFamilies: [],
    familyKeyword: '',

    // 活动库
    activities: [],
    showActivityModal: false,
    editingActivity: { ...DEFAULT_ACTIVITY },
    savingActivity: false,
    activityCategories: ['亲子', '户外', '室内', '学习', '运动', '创意', '其他'],
    activityDifficulties: ['简单', '中等', '困难'],

    // 卡片库
    cards: [],
    showCardModal: false,
    editingCard: { ...DEFAULT_CARD },
    savingCard: false,
    cardCategories: [
      { value: 'privilege', label: '特权卡' },
      { value: 'achievement', label: '成就卡' },
      { value: 'surprise', label: '惊喜卡' },
      { value: 'family', label: '家庭连接卡' }
    ],
    cardRarities: [
      { value: 'common', label: '⭐ 普通' },
      { value: 'rare', label: '⭐⭐ 稀有' },
      { value: 'epic', label: '⭐⭐⭐ 史诗' },
      { value: 'legend', label: '⭐⭐⭐⭐ 传说' }
    ],
    cardFilterRarity: 'all',

    // AI 日志
    aiLogs: [],

    // 清空确认弹窗
    showClearModal: false,
    confirmInput: '',
    clearing: false
  },

  onLoad() {
    this.loadAll()
  },

  // 切换 Tab
  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
  },

  // 一次性加载所有数据
  async loadAll() {
    this.setData({ loading: true })
    try {
      await Promise.all([
        this.loadStats(),
        this.loadFamilies(),
        this.loadActivities(),
        this.loadCards(),
        this.loadAiLogs()
      ])
    } catch (err) {
      console.error('loadAll 失败：', err)
    } finally {
      this.setData({ loading: false })
    }
  },

  // ===== 概览统计 =====
  async loadStats() {
    const db = wx.cloud.database()
    const MAX = 100

    const [
      userCount, familyCount, memberCount,
      meetingsRes, activityCount,
      todosRes, aiLogsRes
    ] = await Promise.all([
      this._count(db, 'users', MAX),
      this._count(db, 'families', MAX),
      this._count(db, 'members', MAX),
      db.collection('meetings').limit(MAX).get(),
      this._count(db, 'activities', MAX),
      db.collection('todos').limit(MAX).get(),
      db.collection('ai_logs').limit(MAX).get()
    ])

    const meetings = meetingsRes.data || []
    const todos = todosRes.data || []

    const meetingCount     = meetings.length
    const meetingPending   = meetings.filter(m => m.status === 'pending').length
    const meetingOngoing   = meetings.filter(m => m.status === 'ongoing').length
    const meetingCompleted = meetings.filter(m => m.status === 'completed').length
    const totalTodoCount       = todos.length
    const completedTodoCount   = todos.filter(t => t.status === 'completed' || t.done === true).length
    const todoCompletionRate   = totalTodoCount > 0 ? Math.round(completedTodoCount / totalTodoCount * 100) : 0
    const pct = n => meetingCount > 0 ? Math.round(n / meetingCount * 100) : 0

    const now = new Date()
    const pad = n => String(n).padStart(2, '0')
    const refreshTime = `${now.getMonth() + 1}/${now.getDate()} ${pad(now.getHours())}:${pad(now.getMinutes())}`

    this.setData({
      stats: {
        userCount, familyCount, memberCount, meetingCount, activityCount,
        totalTodoCount, completedTodoCount, todoCompletionRate,
        meetingPending, meetingOngoing, meetingCompleted,
        meetingPendingPct: pct(meetingPending),
        meetingOngoingPct: pct(meetingOngoing),
        meetingCompletedPct: pct(meetingCompleted),
        aiCallCount: (aiLogsRes.data || []).length,
        refreshTime
      }
    })
  },

  // ===== 家庭列表 =====
  async loadFamilies() {
    const db = wx.cloud.database()
    try {
      const [familiesRes, membersRes] = await Promise.all([
        db.collection('families').limit(100).get(),
        db.collection('members').limit(200).get()
      ])
      const families = familiesRes.data || []
      const members = membersRes.data || []

      // 统计每个家庭的成员数
      const memberCountMap = {}
      members.forEach(m => {
        memberCountMap[m.familyId] = (memberCountMap[m.familyId] || 0) + 1
      })

      const list = families.map(f => ({
        ...f,
        memberCount: memberCountMap[f._id] || 0,
        createdAtStr: this._formatDate(f.createdAt)
      }))

      this.setData({ families: list, filteredFamilies: list })
    } catch (err) {
      console.warn('loadFamilies 失败：', err)
    }
  },

  // 搜索家庭
  onFamilySearch(e) {
    const kw = e.detail.value
    const filtered = this.data.families.filter(f =>
      f.name && f.name.includes(kw)
    )
    this.setData({ familyKeyword: kw, filteredFamilies: filtered })
  },

  clearFamilySearch() {
    this.setData({ familyKeyword: '', filteredFamilies: this.data.families })
  },

  // 解散家庭
  dissolveFamily(e) {
    const { id, name } = e.currentTarget.dataset
    wx.showModal({
      title: '解散家庭',
      content: `确定要解散「${name}」吗？此操作不可恢复，家庭内所有数据将被删除。`,
      confirmText: '确认解散',
      confirmColor: '#EF4444',
      cancelText: '取消',
      success: async (res) => {
        if (!res.confirm) return
        wx.showLoading({ title: '解散中...' })
        try {
          await wx.cloud.callFunction({
            name: 'dissolveFamily',
            data: { familyId: id }
          })
          wx.hideLoading()
          wx.showToast({ title: '解散成功', icon: 'success' })
          await this.loadFamilies()
          await this.loadStats()
        } catch (err) {
          wx.hideLoading()
          wx.showToast({ title: '解散失败，请重试', icon: 'none' })
          console.error('dissolveFamily 失败：', err)
        }
      }
    })
  },

  // ===== 活动库管理 =====
  async loadActivities() {
    const db = wx.cloud.database()
    try {
      const res = await db.collection('activities').limit(100).get()
      this.setData({ activities: res.data || [] })
    } catch (err) {
      console.warn('loadActivities 失败：', err)
    }
  },

  openAddActivity() {
    this.setData({
      editingActivity: { ...DEFAULT_ACTIVITY },
      showActivityModal: true
    })
  },

  editActivity(e) {
    const item = e.currentTarget.dataset.item
    this.setData({
      editingActivity: { ...item },
      showActivityModal: true
    })
  },

  closeActivityModal() {
    if (this.data.savingActivity) return
    this.setData({ showActivityModal: false })
  },

  onActivityInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`editingActivity.${field}`]: e.detail.value })
  },

  selectActivityCategory(e) {
    this.setData({ 'editingActivity.category': e.currentTarget.dataset.val })
  },

  selectActivityDifficulty(e) {
    this.setData({ 'editingActivity.difficulty': e.currentTarget.dataset.val })
  },

  async saveActivity() {
    const act = this.data.editingActivity
    if (!act.title || !act.title.trim()) {
      wx.showToast({ title: '请填写活动名称', icon: 'none' })
      return
    }

    this.setData({ savingActivity: true })
    const db = wx.cloud.database()

    try {
      const payload = {
        title: act.title.trim(),
        category: act.category || '其他',
        estimatedTime: act.estimatedTime || '',
        points: parseInt(act.points) || 10,
        description: act.description || ''
      }

      if (act._id) {
        // 编辑
        await db.collection('activities').doc(act._id).update({ data: payload })
        wx.showToast({ title: '更新成功', icon: 'success' })
      } else {
        // 新增
        payload.createdAt = db.serverDate()
        payload.favoriteCount = 0
        await db.collection('activities').add({ data: payload })
        wx.showToast({ title: '添加成功', icon: 'success' })
      }

      this.setData({ savingActivity: false, showActivityModal: false })
      await this.loadActivities()
    } catch (err) {
      this.setData({ savingActivity: false })
      wx.showToast({ title: '保存失败，请重试', icon: 'none' })
      console.error('saveActivity 失败：', err)
    }
  },

  deleteActivity(e) {
    const { id, title } = e.currentTarget.dataset
    wx.showModal({
      title: '删除活动',
      content: `确定要删除「${title}」吗？`,
      confirmText: '删除',
      confirmColor: '#EF4444',
      cancelText: '取消',
      success: async (res) => {
        if (!res.confirm) return
        wx.showLoading({ title: '删除中...' })
        try {
          await wx.cloud.database().collection('activities').doc(id).remove()
          wx.hideLoading()
          wx.showToast({ title: '删除成功', icon: 'success' })
          await this.loadActivities()
        } catch (err) {
          wx.hideLoading()
          wx.showToast({ title: '删除失败', icon: 'none' })
          console.error('deleteActivity 失败：', err)
        }
      }
    })
  },

  // ===== 卡片库管理 =====
  async loadCards() {
    const db = wx.cloud.database()
    try {
      const res = await db.collection('cards').orderBy('rarity', 'asc').limit(100).get()
      const rarityOrder = { common: 1, rare: 2, epic: 3, legend: 4 }
      const rarityLabel = { common: '普通', rare: '稀有', epic: '史诗', legend: '传说' }
      const categoryLabel = { privilege: '特权卡', achievement: '成就卡', surprise: '惊喜卡', family: '家庭连接卡' }
      const cards = (res.data || []).map(c => ({
        ...c,
        rarityLabel: rarityLabel[c.rarity] || c.rarity,
        categoryLabel: categoryLabel[c.category] || c.category
      }))
      // 按稀有度排序（低→高方便查看）
      cards.sort((a, b) => (rarityOrder[a.rarity] || 0) - (rarityOrder[b.rarity] || 0))
      this.setData({ cards })
    } catch (err) {
      console.warn('loadCards 失败：', err)
    }
  },

  // 筛选稀有度
  filterCardRarity(e) {
    this.setData({ cardFilterRarity: e.currentTarget.dataset.val })
  },

  openAddCard() {
    this.setData({
      editingCard: { ...DEFAULT_CARD },
      showCardModal: true
    })
  },

  editCard(e) {
    const item = e.currentTarget.dataset.item
    this.setData({
      editingCard: { ...item },
      showCardModal: true
    })
  },

  closeCardModal() {
    if (this.data.savingCard) return
    this.setData({ showCardModal: false })
  },

  onCardInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`editingCard.${field}`]: e.detail.value })
  },

  selectCardCategory(e) {
    this.setData({ 'editingCard.category': e.currentTarget.dataset.val })
  },

  selectCardRarity(e) {
    this.setData({ 'editingCard.rarity': e.currentTarget.dataset.val })
  },

  toggleCardActive(e) {
    const val = !this.data.editingCard.isActive
    this.setData({ 'editingCard.isActive': val })
  },

  async saveCard() {
    const card = this.data.editingCard
    if (!card.name || !card.name.trim()) {
      wx.showToast({ title: '请填写卡片名称', icon: 'none' })
      return
    }
    if (!card.description || !card.description.trim()) {
      wx.showToast({ title: '请填写权益描述', icon: 'none' })
      return
    }

    this.setData({ savingCard: true })
    const db = wx.cloud.database()

    try {
      const payload = {
        name: card.name.trim(),
        category: card.category || 'surprise',
        rarity: card.rarity || 'common',
        description: card.description.trim(),
        icon: card.icon || '🎁',
        requiresConfirm: card.requiresConfirm !== false,
        isActive: card.isActive !== false,
        legendPrize: card.rarity === 'legend' ? (card.legendPrize || '') : ''
      }

      if (card._id) {
        await db.collection('cards').doc(card._id).update({ data: payload })
        wx.showToast({ title: '更新成功', icon: 'success' })
      } else {
        payload.cardKey = `${payload.category}_${payload.name}`
        payload.createdAt = db.serverDate()
        await db.collection('cards').add({ data: payload })
        wx.showToast({ title: '添加成功', icon: 'success' })
      }

      this.setData({ savingCard: false, showCardModal: false })
      await this.loadCards()
    } catch (err) {
      this.setData({ savingCard: false })
      wx.showToast({ title: '保存失败，请重试', icon: 'none' })
      console.error('saveCard 失败：', err)
    }
  },

  deleteCard(e) {
    const { id, name } = e.currentTarget.dataset
    wx.showModal({
      title: '删除卡片',
      content: `确定要删除「${name}」吗？已发放给用户的卡片不受影响。`,
      confirmText: '删除',
      confirmColor: '#EF4444',
      cancelText: '取消',
      success: async (res) => {
        if (!res.confirm) return
        wx.showLoading({ title: '删除中...' })
        try {
          await wx.cloud.database().collection('cards').doc(id).remove()
          wx.hideLoading()
          wx.showToast({ title: '删除成功', icon: 'success' })
          await this.loadCards()
        } catch (err) {
          wx.hideLoading()
          wx.showToast({ title: '删除失败', icon: 'none' })
          console.error('deleteCard 失败：', err)
        }
      }
    })
  },

  // 一键初始化默认卡片库
  async initDefaultCards() {
    wx.showModal({
      title: '初始化卡片库',
      content: '将写入 22 张默认卡片模板，已存在的卡片不会重复写入，是否继续？',
      confirmText: '初始化',
      cancelText: '取消',
      success: async (res) => {
        if (!res.confirm) return
        wx.showLoading({ title: '初始化中...' })
        try {
          const result = await wx.cloud.callFunction({ name: 'initCards', data: {} })
          wx.hideLoading()
          const r = result.result || {}
          wx.showModal({
            title: '初始化完成',
            content: `新增 ${r.added || 0} 张，跳过 ${r.skipped || 0} 张（已存在）`,
            showCancel: false,
            confirmText: '知道了'
          })
          await this.loadCards()
        } catch (err) {
          wx.hideLoading()
          wx.showToast({ title: '初始化失败，请重试', icon: 'none' })
          console.error('initCards 失败：', err)
        }
      }
    })
  },

  // ===== AI 日志 =====
  async loadAiLogs() {
    const db = wx.cloud.database()
    try {
      const res = await db.collection('ai_logs').orderBy('createTime', 'desc').limit(50).get()
      const logs = (res.data || []).map(log => ({
        ...log,
        createdAtStr: this._formatDateTime(log.createTime),
        // 将 types 数组转换为字符串，方便 WXML 显示
        typesString: (log.types && log.types.length > 0) ? log.types.join('、') : ''
      }))
      this.setData({ aiLogs: logs })
    } catch (err) {
      console.warn('loadAiLogs 失败：', err)
    }
  },

  // ===== 清空数据库 =====
  confirmClearAllData() {
    this.setData({ showClearModal: true, confirmInput: '' })
  },

  cancelClear() {
    if (this.data.clearing) return
    this.setData({ showClearModal: false, confirmInput: '' })
  },

  onConfirmInput(e) {
    this.setData({ confirmInput: e.detail.value })
  },

  _clearLocalCache() {
    const KEYS = ['userInfo', 'familyId', 'memberId', 'userId', 'loginTime', 'activityFavorites']
    KEYS.forEach(k => { try { wx.removeStorageSync(k) } catch (e) {} })
    const app = getApp()
    if (app && app.clearUserInfo) app.clearUserInfo()
    else if (app && app.globalData) {
      app.globalData.userInfo = null
      app.globalData.userId = null
      app.globalData.familyId = null
      app.globalData.memberId = null
    }
  },

  async executeClearAllData() {
    if (this.data.confirmInput !== 'DELETE' || this.data.clearing) return
    this.setData({ clearing: true })
    try {
      const res = await wx.cloud.callFunction({ name: 'clearAllData', data: { confirm: 'DELETE' } })
      const result = res.result || {}
      this._clearLocalCache()
      this.setData({ clearing: false, showClearModal: false, confirmInput: '' })
      if (result.success) {
        wx.showModal({
          title: '清空完成',
          content: `已删除 ${result.totalDeleted} 条数据库记录`,
          showCancel: false,
          confirmText: '知道了',
          success: () => wx.reLaunch({ url: '/pages/index/index' })
        })
      } else {
        wx.showModal({ title: '部分失败', content: result.message || '未知错误', showCancel: false, confirmText: '知道了' })
        this.loadStats()
      }
    } catch (err) {
      this.setData({ clearing: false })
      wx.showToast({ title: '清空失败，请重试', icon: 'none' })
      console.error('executeClearAllData 失败：', err)
    }
  },

  // ===== 工具方法 =====
  async _count(db, collection, limit) {
    try {
      const res = await db.collection(collection).limit(limit).get()
      return (res.data || []).length
    } catch (e) {
      console.warn(`_count [${collection}] 失败：`, e)
      return 0
    }
  },

  _formatDate(date) {
    if (!date) return '-'
    const d = date instanceof Date ? date : new Date(date)
    if (isNaN(d.getTime())) return '-'
    return `${d.getFullYear()}/${d.getMonth() + 1}/${d.getDate()}`
  },

  _formatDateTime(date) {
    if (!date) return '-'
    const d = date instanceof Date ? date : new Date(date)
    if (isNaN(d.getTime())) return '-'
    const pad = n => String(n).padStart(2, '0')
    return `${d.getMonth() + 1}/${d.getDate()} ${pad(d.getHours())}:${pad(d.getMinutes())}`
  }
})
