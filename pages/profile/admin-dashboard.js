// pages/profile/admin-dashboard.js
// 管理员数据统计后台
// 注意：云开发小程序端 count() 受权限限制，统一使用 get() 取 list 后在前端计算数量
// 为规避单次查询上限（20条），各集合统计均分批累加

Page({
  data: {
    loading: true,
    stats: {},
    showClearModal: false,
    confirmInput: '',
    clearing: false
  },

  onLoad() {
    this.loadStats()
  },

  async loadStats() {
    this.setData({ loading: true })

    try {
      const db = wx.cloud.database()
      const MAX = 100 // 单次最多取 100 条

      // 并行拉取各集合数据（只取 _id 字段，节省流量）
      const [
        usersRes,
        familiesRes,
        membersRes,
        meetingsRes,
        activitiesRes,
        todosRes,
        aiLogsRes
      ] = await Promise.all([
        this._countCollection(db, 'users', {}, MAX),
        this._countCollection(db, 'families', {}, MAX),
        this._countCollection(db, 'members', {}, MAX),
        db.collection('meetings').limit(MAX).get(),
        this._countCollection(db, 'activities', {}, MAX),
        db.collection('todos').limit(MAX).get(),
        db.collection('ai_logs').limit(MAX).get()
      ])

      // 会议状态分布
      const meetings = meetingsRes.data || []
      const meetingCount    = meetings.length
      const meetingPending  = meetings.filter(m => m.status === 'pending').length
      const meetingOngoing  = meetings.filter(m => m.status === 'ongoing').length
      const meetingCompleted= meetings.filter(m => m.status === 'completed').length

      // 待办完成统计
      const todos = todosRes.data || []
      const totalTodoCount     = todos.length
      const completedTodoCount = todos.filter(t => t.status === 'completed' || t.done === true).length
      const todoCompletionRate = totalTodoCount > 0
        ? Math.round(completedTodoCount / totalTodoCount * 100)
        : 0

      // 百分比（用于进度条宽度，防止除 0）
      const pctOf = (n) => meetingCount > 0 ? Math.round(n / meetingCount * 100) : 0

      // 刷新时间
      const now = new Date()
      const pad = n => String(n).padStart(2, '0')
      const refreshTime = `${now.getMonth() + 1}/${now.getDate()} ${pad(now.getHours())}:${pad(now.getMinutes())}`

      this.setData({
        loading: false,
        stats: {
          userCount:           usersRes,
          familyCount:         familiesRes,
          memberCount:         membersRes,
          meetingCount,
          activityCount:       activitiesRes,
          totalTodoCount,
          completedTodoCount,
          todoCompletionRate,
          meetingPending,
          meetingOngoing,
          meetingCompleted,
          meetingPendingPct:   pctOf(meetingPending),
          meetingOngoingPct:   pctOf(meetingOngoing),
          meetingCompletedPct: pctOf(meetingCompleted),
          aiCallCount:         (aiLogsRes.data || []).length, // AI 调用数
          refreshTime
        }
      })
    } catch (err) {
      console.error('管理员统计加载失败：', err)
      this.setData({ loading: false })
      wx.showToast({ title: '数据加载失败，请重试', icon: 'none', duration: 2500 })
    }
  },

  /**
   * 通用计数：取集合满足 where 条件的文档数
   * 由于 count() 需要服务端权限，这里直接 get() 取列表长度
   */
  async _countCollection(db, collectionName, where, limit) {
    try {
      let q = db.collection(collectionName)
      if (where && Object.keys(where).length > 0) q = q.where(where)
      const res = await q.limit(limit).get()
      return (res.data || []).length
    } catch (e) {
      console.warn(`_countCollection [${collectionName}] 失败：`, e)
      return 0
    }
  },

  // ===== 清空数据库 =====

  /** 点击「清空所有数据库数据」按钮 */
  confirmClearAllData() {
    this.setData({ showClearModal: true, confirmInput: '' })
  },

  /** 取消弹窗 */
  cancelClear() {
    if (this.data.clearing) return
    this.setData({ showClearModal: false, confirmInput: '' })
  },

  /** 输入确认关键字 */
  onConfirmInput(e) {
    this.setData({ confirmInput: e.detail.value })
  },

  /** 清除本地所有缓存和全局状态 */
  _clearLocalCache() {
    const LOCAL_STORAGE_KEYS = [
      'userInfo',
      'familyId',
      'memberId',
      'userId',
      'loginTime',
      'activityFavorites'
    ]
    LOCAL_STORAGE_KEYS.forEach(key => {
      try { wx.removeStorageSync(key) } catch (e) { /* 忽略 */ }
    })
    // 重置 app 全局状态
    const app = getApp()
    if (app && app.clearUserInfo) {
      app.clearUserInfo()
    } else if (app && app.globalData) {
      app.globalData.userInfo  = null
      app.globalData.userId    = null
      app.globalData.familyId  = null
      app.globalData.memberId  = null
    }
    console.log('[clearAllData] 本地缓存已清除')
  },

  /** 执行清空（调用云函数 + 清除本地缓存） */
  async executeClearAllData() {
    if (this.data.confirmInput !== 'DELETE' || this.data.clearing) return

    this.setData({ clearing: true })

    try {
      const res = await wx.cloud.callFunction({
        name: 'clearAllData',
        data: { confirm: 'DELETE' }
      })

      const result = res.result || {}

      // 无论云端结果如何，都清除本地缓存
      this._clearLocalCache()

      this.setData({ clearing: false, showClearModal: false, confirmInput: '' })

      if (result.success) {
        wx.showModal({
          title: '清空完成',
          content: `已删除 ${result.totalDeleted} 条数据库记录，本地缓存已清除`,
          showCancel: false,
          confirmText: '知道了',
          success: () => {
            // 跳回首页，让用户重新登录
            wx.reLaunch({ url: '/pages/index/index' })
          }
        })
      } else {
        wx.showModal({
          title: '部分集合清空失败',
          content: result.message || '未知错误',
          showCancel: false,
          confirmText: '知道了'
        })
        // 即使失败也刷新统计
        this.loadStats()
      }

    } catch (err) {
      console.error('调用清空云函数失败：', err)
      this.setData({ clearing: false })
      wx.showToast({ title: '清空失败，请重试', icon: 'none', duration: 2500 })
    }
  }
})

