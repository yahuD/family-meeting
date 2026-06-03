// pages/records/records.js
const db = require('../../utils/db.js')

/**
 * 将云开发时间戳/对象格式化为 "MM月DD日 HH:mm"
 */
function formatTime(val) {
  if (!val) return ''
  let ts = null
  if (val instanceof Date)          ts = val.getTime()
  else if (typeof val === 'number') ts = val
  else if (typeof val === 'string') ts = new Date(val).getTime()
  else if (typeof val === 'object') ts = val.$date || null
  if (!ts || isNaN(ts)) return ''
  const d = new Date(ts)
  const mo  = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h   = String(d.getHours()).padStart(2, '0')
  const m   = String(d.getMinutes()).padStart(2, '0')
  return `${mo}月${day}日 ${h}:${m}`
}

Page({
  data: {
    // Tab：'meetings' | 'todos' | 'activities'
    activeTab: 'meetings',

    // 会议记录
    records: [],
    recordsLoading: true,

    // 我的待办（分配给我 或 未指定的）
    todos: [],
    todosLoading: true,

    // 待办筛选后的列表（计算属性，避免 wxml 内联 filter）
    filteredTodos: [],

    // 未完成待办数量（Tab 角标）
    pendingCount: 0,

    // 待办筛选：'all' | 'pending' | 'done'
    todoFilter: 'all',

    // 活动参与记录
    activityRecords: [],
    activityLoading: true
  },

  _loading: false,

  onLoad() {
    // 实际加载由 onShow 触发
  },

  onShow() {
    this.loadAll()
  },

  // ── 计算 filteredTodos 和 pendingCount ──
  _computeTodos(todos, filter) {
    const pendingCount = todos.filter(t => !t.done).length
    let filteredTodos
    if (filter === 'pending') {
      filteredTodos = todos.filter(t => !t.done)
    } else if (filter === 'done') {
      filteredTodos = todos.filter(t => t.done)
    } else {
      filteredTodos = todos
    }
    this.setData({ filteredTodos, pendingCount })
  },

  async loadAll() {
    if (this._loading) return
    this._loading = true
    this.setData({ recordsLoading: true, todosLoading: true, activityLoading: true })

    const familyId = wx.getStorageSync('familyId')
    const memberId = wx.getStorageSync('memberId')

    if (!familyId) {
      this.setData({
        records: [],
        todos: [],
        filteredTodos: [],
        pendingCount: 0,
        activityRecords: [],
        recordsLoading: false,
        todosLoading: false,
        activityLoading: false
      })
      this._loading = false
      return
    }

    try {
      const [meetingsRes, todosRes, activityRes] = await Promise.all([
        db.query(db.COLLECTIONS.MEETINGS, { familyId, status: 'completed' }, {
          orderBy: { field: 'endTime', order: 'desc' }
        }),
        db.getTodosByFamily(familyId),
        db.getActivityParticipations(familyId)
      ])

      // 格式化会议记录
      const records = (meetingsRes.data || []).map(item => ({
        ...item,
        endTimeStr: formatTime(item.endTime)
      }))

      // 待办：只展示分配给"我"或"未指定"的
      const allTodos = todosRes.data || []
      const todos = allTodos
        .filter(t => !t.assigneeId || t.assigneeId === memberId)
        .map(t => ({ ...t, createTimeStr: formatTime(t.createTime) }))

      // 活动参与记录
      const activityRecords = (activityRes.data || []).map(item => ({
        ...item,
        createTimeStr: formatTime(item.createTime)
      }))

      this.setData({ records, todos, activityRecords, recordsLoading: false, todosLoading: false, activityLoading: false })
      this._computeTodos(todos, this.data.todoFilter)
    } catch (error) {
      console.error('加载记录失败：', db.safeStringify(error))
      this.setData({ recordsLoading: false, todosLoading: false, activityLoading: false })
    } finally {
      this._loading = false
    }
  },

  // ── Tab 切换（原生 bindtap 方式）──
  switchTab(e) {
    this.setData({ activeTab: e.currentTarget.dataset.tab })
  },

  // ── Tab 切换（TDesign Tabs bind:change 事件）──
  onTabChange(e) {
    this.setData({ activeTab: e.detail.value })
  },

  // ── 待办筛选 ──
  setTodoFilter(e) {
    const filter = e.currentTarget.dataset.filter
    this.setData({ todoFilter: filter })
    this._computeTodos(this.data.todos, filter)
  },

  // ── 标记待办完成/未完成 ──
  async toggleDone(e) {
    const todoId = e.currentTarget.dataset.id
    const done   = e.currentTarget.dataset.done === true || e.currentTarget.dataset.done === 'true'
    try {
      await db.setTodoDone(todoId, !done)
      const todos = this.data.todos.map(t =>
        t._id === todoId ? { ...t, done: !done } : t
      )
      this.setData({ todos })
      this._computeTodos(todos, this.data.todoFilter)
    } catch (err) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  },

  // ── 跳转会议详情 ──
  viewDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/meeting/meeting-detail?id=${id}` })
  },

  // ── 从待办跳转到对应会议 ──
  viewTodoMeeting(e) {
    const meetingId = e.currentTarget.dataset.meetingid
    if (meetingId) {
      wx.navigateTo({ url: `/package-meeting/pages/meeting-detail?id=${meetingId}` })
    }
  },

  // ── 预览活动照片 ──
  previewRecordPhoto(e) {
    const urls = e.currentTarget.dataset.urls
    const current = e.currentTarget.dataset.current
    wx.previewImage({
      current,
      urls
    })
  },

  onPullDownRefresh() {
    this._loading = false
    this.loadAll().then(() => wx.stopPullDownRefresh())
  }
})
