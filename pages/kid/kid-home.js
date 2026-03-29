// pages/kid/kid-home.js
// 孩子专属页面 - 我的任务 / 抽卡 / 我的卡包

const db = require('../../utils/db')

// 稀有度配置
const RARITY_CONFIG = {
  common: { label: '普通', color: '#9CA3AF', bgColor: '#F3F4F6', borderColor: '#E5E7EB' },
  rare:   { label: '稀有', color: '#3B82F6', bgColor: '#EFF6FF', borderColor: '#BFDBFE' },
  epic:   { label: '史诗', color: '#8B5CF6', bgColor: '#F5F3FF', borderColor: '#DDD6FE' },
  legend: { label: '传说', color: '#F59E0B', bgColor: '#FFFBEB', borderColor: '#FDE68A' }
}

// 分类配置
const CATEGORY_CONFIG = {
  privilege:   { label: '特权卡', icon: '👑' },
  achievement: { label: '成就卡', icon: '🏆' },
  surprise:    { label: '惊喜卡', icon: '🎁' },
  family:      { label: '家庭卡', icon: '💝' }
}

Page({
  data: {
    // 基础信息
    member: null,       // 当前孩子的 member 对象
    memberId: '',
    familyId: '',
    currentPoints: 0,

    // 当前登录者身份（用于判断是否显示「布置任务」按钮）
    currentMemberId: '',
    isParent: false,

    // Tab
    activeTab: 'tasks',  // tasks / draw / cards

    // 我的任务
    tasks: [],
    tasksLoading: false,
    taskFilter: 'pending',   // pending（待完成）/ submitted（等待确认）/ all

    // 布置任务弹窗（家长用）
    showAddTaskModal: false,
    addingTask: false,
    newTask: {
      title: '',
      description: '',
      rewardPoints: 20,
      dueDate: ''
    },

    // 抽卡
    drawLoading: false,
    drawResult: null,    // 抽卡结果，用于展示动画
    showDrawResult: false,
    drawResultCards: [], // 已处理好的结果卡片列表（加入稀有度样式）
    pity: { drawCount: 0, legendCount: 0 },

    // 我的卡包
    userCards: [],
    cardsLoading: false,
    cardFilter: 'all',   // all / privilege / achievement / surprise / family
    filteredCards: [],

    // 卡包筛选 tabs
    cardTabs: [
      { key: 'all', label: '全部' },
      { key: 'privilege', label: '特权' },
      { key: 'achievement', label: '成就' },
      { key: 'surprise', label: '惊喜' },
      { key: 'family', label: '家庭' }
    ],

    // 使用卡片确认弹窗
    showUseCardModal: false,
    usingCard: null,

    DRAW_COST_SINGLE: 50,
    DRAW_COST_MULTI: 220,
    RARITY_CONFIG,
    CATEGORY_CONFIG
  },

  onLoad(options) {
    const { memberId, memberName } = options
    if (!memberId) {
      wx.showToast({ title: '参数错误', icon: 'none' })
      wx.navigateBack()
      return
    }

    const familyId = wx.getStorageSync('familyId')
    const currentMemberId = wx.getStorageSync('memberId')

    // memberName 经过 encodeURIComponent，小程序框架会自动解码，但部分机型可能不解
    const decodedName = (() => {
      try { return decodeURIComponent(memberName || '') } catch (e) { return memberName || '' }
    })()

    this.setData({ memberId, familyId, currentMemberId })

    wx.setNavigationBarTitle({ title: `${decodedName}的世界` })

    this.loadAll()
  },

  // ==================== 数据加载 ====================

  async loadAll() {
    await Promise.all([
      this.loadMemberInfo(),
      this.loadTasks(),
      this.loadUserCards(),
      this.loadPity()
    ])
  },

  async loadMemberInfo() {
    const { memberId, familyId, currentMemberId } = this.data
    try {
      const res = await db.query('members', { _id: memberId, familyId })
      const member = res.data && res.data[0]
      if (!member) return

      // 查询积分
      const pointsRes = await db.query('points', { memberId, familyId })
      const points = pointsRes.data && pointsRes.data[0]
      const currentPoints = points ? (points.totalPoints || 0) : 0

      // 判断当前登录者是否是"家长"角色（非 child 角色即视为家长）
      let isParent = false
      if (currentMemberId && currentMemberId !== memberId) {
        const selfRes = await db.query('members', { _id: currentMemberId, familyId })
        const self = selfRes.data && selfRes.data[0]
        if (self) {
          const childRoles = ['child1', 'child2', 'child3']
          isParent = !childRoles.includes(self.memberRole)
        }
      }

      this.setData({ member, currentPoints, isParent })
    } catch (e) {
      console.error('[kid-home] loadMemberInfo 失败', e.message)
    }
  },

  async loadTasks() {
    const { memberId, familyId, taskFilter } = this.data
    this.setData({ tasksLoading: true })
    try {
      // 查询 tasks 集合中分配给该孩子的任务
      const where = { familyId, assignedTo: memberId }
      if (taskFilter === 'pending') {
        where.status = 'pending'
      } else if (taskFilter === 'submitted') {
        where.status = 'submitted'
      }
      // taskFilter === 'all' 时不加 status 过滤

      const res = await db.query('tasks', where,
        { orderBy: { field: 'createdAt', order: 'desc' }, limit: 30 }
      )

      // 格式化截止日期显示
      const tasks = (res.data || []).map(t => ({
        ...t,
        dueDateStr: t.dueDate ? this._formatDate(t.dueDate) : ''
      }))

      this.setData({ tasks })
    } catch (e) {
      console.error('[kid-home] loadTasks 失败', e.message)
    } finally {
      this.setData({ tasksLoading: false })
    }
  },

  switchTaskFilter(e) {
    const filter = e.currentTarget.dataset.filter
    this.setData({ taskFilter: filter }, () => {
      this.loadTasks()
    })
  },

  _formatDate(ts) {
    if (!ts) return ''
    const d = new Date(ts)
    if (isNaN(d.getTime())) return ''
    return `${d.getMonth() + 1}/${d.getDate()}`
  },

  async loadUserCards() {
    const { memberId, familyId } = this.data
    this.setData({ cardsLoading: true })
    try {
      const res = await db.query('user_cards', {
        memberId,
        familyId,
        status: 'unused'
      }, { orderBy: { field: 'obtainedAt', order: 'desc' }, limit: 100 })

      // 先给每张卡附加样式配置，并过滤掉成就类型卡片
      const cards = (res.data || [])
        .filter(c => c.category !== 'achievement')
        .map(c => ({
          ...c,
          rarityConfig:   RARITY_CONFIG[c.rarity]   || RARITY_CONFIG.common,
          categoryConfig: CATEGORY_CONFIG[c.category] || { label: '卡片', icon: '🃏' }
        }))

      // ── 按 cardId 去重合并，相同卡片只展示一条，count 记录数量 ──
      const groupMap = {}
      cards.forEach(c => {
        const key = c.cardId || c._id  // 有 cardId 用 cardId，否则用文档 _id
        if (groupMap[key]) {
          groupMap[key].count++
          // 保留最新获取时间的那张作为代表（已按 obtainedAt desc 排序，首张即最新）
        } else {
          groupMap[key] = { ...c, count: 1 }
        }
      })
      const mergedCards = Object.values(groupMap)

      this.setData({ userCards: mergedCards })
      this._applyCardFilter(this.data.cardFilter, mergedCards)
    } catch (e) {
      console.error('[kid-home] loadUserCards 失败', e.message)
    } finally {
      this.setData({ cardsLoading: false })
    }
  },

  async loadPity() {
    const { memberId, familyId } = this.data
    try {
      const res = await db.query('draw_records', { memberId, familyId })
      const record = res.data && res.data[0]
      if (record) {
        this.setData({
          pity: {
            drawCount:   record.drawCount   || 0,
            legendCount: record.legendCount || 0
          }
        })
      }
    } catch (e) {
      // 首次抽卡前没有记录，忽略
    }
  },

  // ==================== Tab 切换 ====================

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
  },

  // ==================== 我的任务 ====================

  // 孩子点击"我完成了" → 状态改为 submitted，等家长确认
  async markTaskDone(e) {
    const { id, title } = e.currentTarget.dataset
    wx.showModal({
      title: '提交完成',
      content: `确认已完成「${title}」？提交后等待家长确认，确认后积分会自动到账`,
      confirmText: '确认完成',
      success: async (res) => {
        if (!res.confirm) return
        try {
          await db.update('tasks', id, {
            status: 'submitted',
            submittedAt: Date.now()
          })
          wx.showToast({ title: '已提交，等待家长确认 🎉', icon: 'success' })
          this.loadTasks()
        } catch (err) {
          wx.showToast({ title: '提交失败', icon: 'none' })
        }
      }
    })
  },

  // ==================== 布置任务（家长用）====================

  openAddTaskModal() {
    this.setData({
      showAddTaskModal: true,
      newTask: { title: '', description: '', rewardPoints: 20, dueDate: '' }
    })
  },

  closeAddTaskModal() {
    if (this.data.addingTask) return
    this.setData({ showAddTaskModal: false })
  },

  onTaskInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`newTask.${field}`]: e.detail.value })
  },

  onRewardPointsChange(e) {
    // 积分快捷选择
    this.setData({ 'newTask.rewardPoints': e.currentTarget.dataset.val })
  },

  async saveNewTask() {
    const { newTask, memberId, familyId, currentMemberId } = this.data
    if (!newTask.title || !newTask.title.trim()) {
      wx.showToast({ title: '请填写任务名称', icon: 'none' })
      return
    }

    const points = parseInt(newTask.rewardPoints, 10)
    if (!points || points < 1) {
      wx.showToast({ title: '请设置有效的积分奖励', icon: 'none' })
      return
    }

    this.setData({ addingTask: true })
    try {
      const db_wx = wx.cloud.database()
      await db_wx.collection('tasks').add({
        data: {
          familyId,
          assignedTo: memberId,         // 目标孩子
          assignedBy: currentMemberId,  // 布置者
          title: newTask.title.trim(),
          description: (newTask.description || '').trim(),
          rewardPoints: points,
          dueDate: newTask.dueDate ? new Date(newTask.dueDate).getTime() : null,
          status: 'pending',            // pending / submitted / confirmed / rejected
          createdAt: db_wx.serverDate(),
          submittedAt: null,
          confirmedAt: null,
          confirmedBy: null
        }
      })
      wx.showToast({ title: '任务布置成功 ✅', icon: 'success' })
      this.setData({ showAddTaskModal: false, addingTask: false })
      this.loadTasks()
    } catch (err) {
      this.setData({ addingTask: false })
      wx.showToast({ title: '布置失败，请重试', icon: 'none' })
      console.error('[kid-home] saveNewTask 失败', err)
    }
  },

  // ==================== 抽卡 ====================

  async doDraw(e) {
    const drawType = e.currentTarget.dataset.type  // 'single' | 'multi'
    const { currentPoints, memberId, familyId, DRAW_COST_SINGLE, DRAW_COST_MULTI } = this.data
    const cost = drawType === 'single' ? DRAW_COST_SINGLE : DRAW_COST_MULTI
    const count = drawType === 'single' ? 1 : 5

    if (currentPoints < cost) {
      wx.showToast({ title: `积分不足，需要 ${cost} 分`, icon: 'none' })
      return
    }

    wx.showModal({
      title: drawType === 'single' ? '单抽确认' : '五连抽确认',
      content: `消耗 ${cost} 积分，抽取 ${count} 张卡片`,
      confirmText: '开始抽卡',
      success: async (res) => {
        if (!res.confirm) return
        this.setData({ drawLoading: true })
        try {
          const result = await wx.cloud.callFunction({
            name: 'drawCard',
            data: { memberId, familyId, drawType }
          })
          const data = result.result
          if (!data.success) {
            wx.showToast({ title: data.error || '抽卡失败', icon: 'none' })
            return
          }

          // 处理结果卡片，附加样式配置
          const drawResultCards = data.drawnCards.map(c => ({
            ...c,
            rarityConfig:   RARITY_CONFIG[c.rarity]   || RARITY_CONFIG.common,
            categoryConfig: CATEGORY_CONFIG[c.category] || { label: '卡片', icon: '🃏' }
          }))

          this.setData({
            currentPoints:  data.remainingPoints,
            pity:           data.pity || this.data.pity,
            showDrawResult: true,
            drawResultCards
          })

          // 刷新卡包
          this.loadUserCards()

        } catch (err) {
          console.error('[kid-home] drawCard 失败', err)
          wx.showToast({ title: '网络错误，请重试', icon: 'none' })
        } finally {
          this.setData({ drawLoading: false })
        }
      }
    })
  },

  closeDrawResult() {
    this.setData({ showDrawResult: false, drawResultCards: [] })
  },

  // ==================== 我的卡包 ====================

  switchCardFilter(e) {
    const filter = e.currentTarget.dataset.key
    this.setData({ cardFilter: filter })
    this._applyCardFilter(filter, this.data.userCards)
  },

  _applyCardFilter(filter, cards) {
    const filtered = filter === 'all' ? cards : cards.filter(c => c.category === filter)
    this.setData({ filteredCards: filtered })
  },

  // 点击使用卡片
  tapUseCard(e) {
    const card = e.currentTarget.dataset.card
    this.setData({ showUseCardModal: true, usingCard: card })
  },

  closeUseCardModal() {
    this.setData({ showUseCardModal: false, usingCard: null })
  },

  async confirmUseCard() {
    const { usingCard, memberId, familyId } = this.data
    if (!usingCard) return

    try {
      await db.update('user_cards', usingCard._id, {
        status: 'pending',
        usedAt: Date.now()
      })
      wx.showToast({ title: '已提交兑换，等待家长确认', icon: 'success' })
      this.setData({ showUseCardModal: false, usingCard: null })
      this.loadUserCards()
    } catch (err) {
      wx.showToast({ title: '提交失败', icon: 'none' })
    }
  },

  // ==================== 退出孩子视角 ====================

  exitKidView() {
    wx.navigateBack()
  }
})
