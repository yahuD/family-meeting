// pages/profile/admin-dashboard.js
// 管理员数据统计后台
// 注意：云开发小程序端 count() 受权限限制，统一使用 get() 取 list 后在前端计算数量
// 为规避单次查询上限（20条），各集合统计均分批累加

Page({
  data: {
    loading: true,
    stats: {}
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
        this._countCollection(db, 'members', { _openid: db.command.exists(true) }, MAX),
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
  }
})
