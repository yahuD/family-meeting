// pages/kid/task-confirm.js
// 家长端：查看孩子提交的任务完成申请，确认后自动发放积分

Page({
  data: {
    loading: true,
    tasks: [],          // 所有待确认任务
    familyId: '',
    processing: {}      // { [taskId]: true } 防止重复点击
  },

  onLoad() {
    const familyId = wx.getStorageSync('familyId')
    this.setData({ familyId })
    this.loadTasks()
  },

  onShow() {
    this.loadTasks()
  },

  async loadTasks() {
    const { familyId } = this.data
    this.setData({ loading: true })
    try {
      const db = wx.cloud.database()
      const res = await db.collection('tasks')
        .where({ familyId, status: 'submitted' })
        .orderBy('submittedAt', 'desc')
        .limit(50)
        .get()

      // 同时查询对应孩子的名字
      const tasks = res.data || []
      if (tasks.length === 0) {
        this.setData({ tasks: [], loading: false })
        return
      }

      // 批量查孩子名字（去重 memberId）
      const memberIds = [...new Set(tasks.map(t => t.assignedTo).filter(Boolean))]
      const memberMap = {}
      await Promise.all(memberIds.map(async (mid) => {
        try {
          const mRes = await db.collection('members').doc(mid).get()
          const m = mRes.data
          memberMap[mid] = m ? (m.memberName || m.name || '孩子') : '孩子'
        } catch (e) {
          memberMap[mid] = '孩子'
        }
      }))

      const enriched = tasks.map(t => ({
        ...t,
        kidName: memberMap[t.assignedTo] || '孩子',
        submittedAtStr: t.submittedAt ? this._formatDateTime(t.submittedAt) : ''
      }))

      this.setData({ tasks: enriched, loading: false })
    } catch (err) {
      this.setData({ loading: false })
      console.error('[task-confirm] loadTasks 失败', err)
    }
  },

  // 确认完成：更新任务状态 → 发放积分
  confirmTask(e) {
    const { id, title, memberid, points } = e.currentTarget.dataset
    wx.showModal({
      title: '确认任务完成',
      content: `确认「${title}」已完成？确认后将给孩子发放 ${points} 积分`,
      confirmText: '确认完成',
      cancelText: '取消',
      success: async (res) => {
        if (!res.confirm) return
        if (this.data.processing[id]) return
        this.setData({ [`processing.${id}`]: true })
        wx.showLoading({ title: '处理中...' })
        try {
          const db = wx.cloud.database()
          const _ = db.command
          const memberId = memberid
          const familyId = this.data.familyId
          const confirmedBy = wx.getStorageSync('memberId')

          // 1. 更新任务状态
          await db.collection('tasks').doc(id).update({
            data: {
              status: 'confirmed',
              confirmedAt: db.serverDate(),
              confirmedBy
            }
          })

          // 2. 给孩子加积分（查 points 集合，有则 increment，无则新建）
          const pointsRes = await db.collection('points')
            .where({ memberId, familyId })
            .limit(1)
            .get()

          if (pointsRes.data && pointsRes.data.length > 0) {
            await db.collection('points').doc(pointsRes.data[0]._id).update({
              data: {
                totalPoints: _.increment(points),
                updateTime: db.serverDate()
              }
            })
          } else {
            await db.collection('points').add({
              data: {
                memberId,
                familyId,
                totalPoints: points,
                updateTime: db.serverDate()
              }
            })
          }

          wx.hideLoading()
          wx.showToast({ title: `已确认，发放 ${points} 积分 🎉`, icon: 'success' })
          this.setData({ [`processing.${id}`]: false })
          this.loadTasks()
        } catch (err) {
          wx.hideLoading()
          wx.showToast({ title: '操作失败，请重试', icon: 'none' })
          this.setData({ [`processing.${id}`]: false })
          console.error('[task-confirm] confirmTask 失败', err)
        }
      }
    })
  },

  // 退回任务：让孩子重做
  rejectTask(e) {
    const { id, title } = e.currentTarget.dataset
    wx.showModal({
      title: '退回任务',
      content: `将「${title}」退回给孩子重做？`,
      confirmText: '退回',
      confirmColor: '#EF4444',
      cancelText: '取消',
      success: async (res) => {
        if (!res.confirm) return
        if (this.data.processing[id]) return
        this.setData({ [`processing.${id}`]: true })
        wx.showLoading({ title: '处理中...' })
        try {
          await wx.cloud.database().collection('tasks').doc(id).update({
            data: { status: 'rejected' }
          })
          wx.hideLoading()
          wx.showToast({ title: '已退回', icon: 'none' })
          this.setData({ [`processing.${id}`]: false })
          this.loadTasks()
        } catch (err) {
          wx.hideLoading()
          wx.showToast({ title: '操作失败', icon: 'none' })
          this.setData({ [`processing.${id}`]: false })
        }
      }
    })
  },

  _formatDateTime(ts) {
    if (!ts) return ''
    const d = new Date(ts)
    if (isNaN(d.getTime())) return ''
    const pad = n => String(n).padStart(2, '0')
    return `${d.getMonth() + 1}/${d.getDate()} ${pad(d.getHours())}:${pad(d.getMinutes())}`
  }
})
