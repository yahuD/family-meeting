// pages/meeting/meeting-detail.js
const db = require('../../utils/db.js')

Page({
  data: {
    meeting: null,
    loading: true,
    currentAgendaIndex: 0,

    // 待办相关
    todos: [],             // 当前议程的待办列表（从 allTodos 过滤）
    allTodos: [],          // 本次会议所有待办（已按议程分组过滤）
    members: [],           // 家庭成员列表（用于选择待办人）

    // 新增待办弹窗
    showAddTodo: false,
    newTodoContent: '',
    newTodoAssigneeIndex: 0,   // 0 = 不指定
    adding: false
  },

  onLoad(options) {
    const meetingId = options.id
    if (meetingId) {
      this.loadAll(meetingId)
    }
  },

  // ==================== 数据加载 ====================

  async loadAll(meetingId) {
    this.setData({ loading: true })
    try {
      const [meetingRes, todosRes, membersRes] = await Promise.all([
        db.getById(db.COLLECTIONS.MEETINGS, meetingId),
        db.getTodosByMeeting(meetingId),
        db.getFamilyMembers(wx.getStorageSync('familyId') || '')
      ])

      const meeting = meetingRes.data
      if (meeting) {
        meeting.startTimeStr = this.formatTime(meeting.startTime)
        meeting.endTimeStr   = this.formatTime(meeting.endTime)
      }

      // 成员列表，前置"不指定"选项；displayName 格式：身份-姓名（如"爸爸-张三"）
      const memberOptions = [{ _id: '', name: '不指定', displayName: '不指定' }].concat(
        (membersRes.data || []).map(m => {
          const roleLabel = (db.ROLES && db.ROLES.find(r => r.key === m.memberRole) || {}).label || m.memberRole || ''
          const displayName = roleLabel ? `${roleLabel}-${m.name}` : m.name
          return { _id: m._id, name: m.name, roleLabel, displayName }
        })
      )

      const allTodos = todosRes.data || []
      const currentIdx = this.data.currentAgendaIndex

      this.setData({
        meeting,
        allTodos,
        todos: allTodos.filter(t => t.agendaIndex === currentIdx),
        members: memberOptions,
        loading: false
      })
    } catch (error) {
      console.error('加载会议详情失败：', db.safeStringify(error))
      this.setData({ loading: false })
    }
  },

  // 刷新待办（不重新请求会议/成员）
  async reloadTodos() {
    const { meeting, currentAgendaIndex } = this.data
    if (!meeting) return
    try {
      const res = await db.getTodosByMeeting(meeting._id)
      const allTodos = res.data || []
      this.setData({
        allTodos,
        todos: allTodos.filter(t => t.agendaIndex === currentAgendaIndex)
      })
    } catch (e) {
      console.warn('刷新待办失败', db.safeStringify(e))
    }
  },

  // ==================== 时间格式化 ====================

  formatTime(timeValue) {
    if (!timeValue) return ''
    let timestamp = null
    if (timeValue instanceof Date) {
      timestamp = timeValue.getTime()
    } else if (typeof timeValue === 'number') {
      timestamp = timeValue
    } else if (typeof timeValue === 'string') {
      timestamp = new Date(timeValue).getTime()
    } else if (typeof timeValue === 'object') {
      timestamp = timeValue.$date || null
    }
    if (!timestamp || isNaN(timestamp)) return ''
    const d = new Date(timestamp)
    const mo = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    const h   = String(d.getHours()).padStart(2, '0')
    const m   = String(d.getMinutes()).padStart(2, '0')
    return `${mo}月${day}日 ${h}:${m}`
  },

  // ==================== 会议控制 ====================

  async startMeeting() {
    const { meeting } = this.data
    try {
      await db.update(db.COLLECTIONS.MEETINGS, meeting._id, {
        status: 'ongoing',
        startTime: new Date()
      })
      wx.showToast({ title: '会议已开始', icon: 'success' })
      this.loadAll(meeting._id)
    } catch (error) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  },

  async endMeeting() {
    const confirmed = await new Promise(resolve => {
      wx.showModal({
        title: '结束会议',
        content: '确认结束会议？结束后待办事项将锁定，不可再添加。',
        confirmText: '结束',
        confirmColor: '#ff4757',
        cancelText: '取消',
        success: res => resolve(res.confirm),
        fail: () => resolve(false)
      })
    })
    if (!confirmed) return

    const { meeting } = this.data
    try {
      await db.update(db.COLLECTIONS.MEETINGS, meeting._id, {
        status: 'completed',
        endTime: new Date()
      })
      wx.showToast({ title: '会议已结束', icon: 'success' })
      this.loadAll(meeting._id)
    } catch (error) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  },

  // ==================== 议程切换 ====================

  switchAgenda(e) {
    const index = Number(e.currentTarget.dataset.index)
    const { allTodos } = this.data
    this.setData({
      currentAgendaIndex: index,
      todos: allTodos.filter(t => t.agendaIndex === index),
      showAddTodo: false,
      newTodoContent: '',
      newTodoAssigneeIndex: 0
    })
  },

  // ==================== 待办事项 ====================

  openAddTodo() {
    this.setData({ showAddTodo: true, newTodoContent: '', newTodoAssigneeIndex: 0 })
  },

  closeAddTodo() {
    this.setData({ showAddTodo: false })
  },

  // TDesign Popup visible-change 事件适配
  onAddTodoVisibleChange(e) {
    if (!e.detail.visible) {
      this.setData({ showAddTodo: false })
    }
  },

  onTodoContentInput(e) {
    this.setData({ newTodoContent: e.detail.value })
  },

  onAssigneeChange(e) {
    this.setData({ newTodoAssigneeIndex: Number(e.detail.value) })
  },

  async confirmAddTodo() {
    const { newTodoContent, newTodoAssigneeIndex, members, meeting, currentAgendaIndex, adding } = this.data
    if (adding) return
    if (!newTodoContent.trim()) {
      wx.showToast({ title: '请输入待办内容', icon: 'none' })
      return
    }

    const assignee = members[newTodoAssigneeIndex] || members[0]
    this.setData({ adding: true })

    try {
      const agendaTitle = (meeting.agendaItems && meeting.agendaItems[currentAgendaIndex]) || `议程 ${currentAgendaIndex + 1}`
      await db.addTodo({
        familyId:     meeting.familyId,
        meetingId:    meeting._id,
        meetingTitle: meeting.title,
        agendaIndex:  currentAgendaIndex,
        agendaTitle,
        content:      newTodoContent.trim(),
        assigneeId:   assignee._id,
        assigneeName: assignee._id ? (assignee.displayName || assignee.name) : ''
      })
      this.setData({ showAddTodo: false, newTodoContent: '', newTodoAssigneeIndex: 0 })
      await this.reloadTodos()
      wx.showToast({ title: '待办已添加', icon: 'success' })
    } catch (e) {
      wx.showToast({ title: '添加失败，请重试', icon: 'none' })
      console.error('添加待办失败', db.safeStringify(e))
    } finally {
      this.setData({ adding: false })
    }
  },

  async deleteTodo(e) {
    const todoId   = e.currentTarget.dataset.id
    const content  = e.currentTarget.dataset.content

    const confirmed = await new Promise(resolve => {
      wx.showModal({
        title: '删除待办',
        content: `确认删除「${content}」？`,
        confirmText: '删除',
        confirmColor: '#ff4757',
        cancelText: '取消',
        success: res => resolve(res.confirm),
        fail: () => resolve(false)
      })
    })
    if (!confirmed) return

    try {
      await db.deleteTodo(todoId)
      await this.reloadTodos()
      wx.showToast({ title: '已删除', icon: 'success' })
    } catch (e) {
      wx.showToast({ title: '删除失败', icon: 'none' })
    }
  },

  async toggleDone(e) {
    const todoId = e.currentTarget.dataset.id
    const done   = e.currentTarget.dataset.done === true || e.currentTarget.dataset.done === 'true'
    try {
      await db.setTodoDone(todoId, !done)
      await this.reloadTodos()
    } catch (err) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  }
})
