// pages/family/member-manage.js
const app = getApp()
const db = require('../../utils/db.js')

Page({
  data: {
    members: [],          // 展示用成员列表（带 roleLabel、roleEmoji）
    loading: true,
    familyId: '',
    isAdmin: false,

    // ===== 添加成员弹窗 =====
    showAddModal: false,
    addName: '',
    addRoleIndex: -1,
    roles: db.ROLES.map(r => ({ ...r, disabled: false })),
    adding: false,

    // ===== 编辑成员弹窗 =====
    showEditModal: false,
    editingMemberId: '',
    editName: '',
    editRoleIndex: -1,
    editRoles: db.ROLES.map(r => ({ ...r, disabled: false })),
    editing: false
  },

  // 防重入标志，避免 onLoad + onShow 同时触发两次请求
  _loading: false,

  onLoad() {
    const familyId = wx.getStorageSync('familyId')
    this.setData({ familyId })
    // 实际加载由 onShow 统一触发
  },

  onShow() {
    const familyId = wx.getStorageSync('familyId')
    const memberId = wx.getStorageSync('memberId')
    // 确保 familyId 最新（用户可能在加载期间切换）
    if (familyId !== this.data.familyId) {
      this.setData({ familyId })
    }
    this._loadMembers(familyId, memberId)
  },

  // ==================== 加载成员列表 ====================

  async _loadMembers(familyId, memberId) {
    if (this._loading) return
    this._loading = true
    if (!familyId) {
      this.setData({ loading: false })
      this._loading = false
      return
    }
    this.setData({ loading: true })
    try {
      const res = await db.getFamilyMembers(familyId)
      const rawMembers = res.data || []

      // 查询当前用户是否为管理员
      const currentMember = rawMembers.find(m => m._id === memberId)
      const isAdmin = !!(currentMember && currentMember.role === 'admin')

      // 把 ROLES 映射表转成 key→对象 的字典，方便查找
      const roleMap = {}
      db.ROLES.forEach(r => { roleMap[r.key] = r })

      const members = rawMembers.map(m => {
        const roleInfo = roleMap[m.memberRole] || roleMap['other']
        return {
          ...m,
          roleLabel: roleInfo.label,
          roleEmoji: roleInfo.emoji,
          isSelf: m._id === memberId
        }
      })

      this.setData({ members, isAdmin, loading: false })
    } catch (error) {
      console.error('加载成员失败：', db.safeStringify(error))
      this.setData({ loading: false })
      wx.showToast({ title: '加载失败，请重试', icon: 'none' })
    } finally {
      this._loading = false
    }
  },

  onPullDownRefresh() {
    const familyId = wx.getStorageSync('familyId')
    const memberId = wx.getStorageSync('memberId')
    this._loadMembers(familyId, memberId).then(() => wx.stopPullDownRefresh())
  },

  // ==================== 添加成员弹窗 ====================

  openAddModal() {
    console.log('[openAddModal] 打开弹窗，当前 members：', this.data.members)
    // 重新计算已占用身份
    const takenKeys = this.data.members
      .filter(m => m._openid && m.memberRole && m.memberRole !== 'other')
      .map(m => m.memberRole)
    const roles = db.ROLES.map(r => ({
      ...r,
      disabled: r.key !== 'other' && takenKeys.includes(r.key)
    }))
    console.log('[openAddModal] 设置 data：showAddModal=true, addRoleIndex=-1')
    this.setData({ showAddModal: true, addName: '', addRoleIndex: -1, roles })
  },

  closeAddModal() {
    this.setData({ showAddModal: false })
  },

  onAddNameInput(e) {
    console.log('[onAddNameInput] bindinput 触发，e.detail.value："', e.detail.value, '"')
    this.setData({ addName: e.detail.value })
  },

  selectAddRole(e) {
    console.log('[selectAddRole] 用户选择身份')
    const index = e.currentTarget.dataset.index
    if (this.data.roles[index].disabled) return
    console.log('[selectAddRole] 设置 addRoleIndex =', index)
    this.setData({ addRoleIndex: index })
  },

  /** 管理员手动添加成员（不经过审核，直接写入 members 集合） */
  async confirmAddMember() {
    console.log('[confirmAddMember] 开始执行，当前 data：', this.data)

    const { addName, addRoleIndex, roles, familyId, adding } = this.data
    if (adding) return

    console.log('[confirmAddMember] 从 data 读取到的 addName："', addName, '"，trim 后："', addName.trim(), '"')

    if (!addName.trim()) {
      console.log('[confirmAddMember] addName 为空，提示用户')
      wx.showToast({ title: '请输入成员姓名', icon: 'none' })
      return
    }
    if (addRoleIndex < 0) {
      wx.showToast({ title: '请选择成员身份', icon: 'none' })
      return
    }
    const selectedRole = roles[addRoleIndex]

    this.setData({ adding: true })
    try {
      await db.add(db.COLLECTIONS.MEMBERS, {
        familyId,
        userId: '',          // 手动添加的成员没有 userId，_openid 也会为空
        name: addName.trim(),
        avatar: '',
        role: 'member',
        memberRole: selectedRole.key,
        points: 0,
        joinTime: null       // 离线成员无加入时间
      })
      // 同步更新家庭成员数量
      await db.update(db.COLLECTIONS.FAMILIES, familyId, {
        memberCount: wx.cloud
          ? wx.cloud.database().command.inc(1)
          : (this.data.members.length + 1)
      })
      wx.showToast({ title: '添加成功', icon: 'success' })
      this.setData({ showAddModal: false, adding: false })
      const memberId = wx.getStorageSync('memberId')
      this._loadMembers(familyId, memberId)
    } catch (error) {
      console.error('添加成员失败：', db.safeStringify(error))
      this.setData({ adding: false })
      wx.showToast({ title: String(error.message || '添加失败，请重试').slice(0, 20), icon: 'none' })
    }
  },

  // ==================== 编辑成员弹窗 ====================

  editMember(e) {
    const id = e.currentTarget.dataset.id
    const member = this.data.members.find(m => m._id === id)
    if (!member) return

    // 重新计算已占用身份（排除当前成员）
    const takenKeys = this.data.members
      .filter(m => m._openid && m.memberRole && m.memberRole !== 'other' && m._id !== id)
      .map(m => m.memberRole)
    const editRoles = db.ROLES.map(r => ({
      ...r,
      disabled: r.key !== 'other' && takenKeys.includes(r.key)
    }))

    // 找到当前成员的身份索引
    const editRoleIndex = editRoles.findIndex(r => r.key === member.memberRole)
    const editName = member.name

    this.setData({
      showEditModal: true,
      editingMemberId: id,
      editName,
      editRoleIndex: editRoleIndex >= 0 ? editRoleIndex : -1,
      editRoles,
      editing: false
    })
  },

  closeEditModal() {
    this.setData({ showEditModal: false })
  },

  onEditNameInput(e) {
    this.setData({ editName: e.detail.value })
  },

  selectEditRole(e) {
    const index = e.currentTarget.dataset.index
    if (this.data.editRoles[index].disabled) return
    this.setData({ editRoleIndex: index })
  },

  async confirmEditMember() {
    const editingMemberId = this.data.editingMemberId
    const { editName, editRoleIndex, editRoles, editing } = this.data
    if (editing) return

    if (!editName.trim()) {
      wx.showToast({ title: '请输入昵称', icon: 'none' })
      return
    }
    if (editRoleIndex < 0) {
      wx.showToast({ title: '请选择成员身份', icon: 'none' })
      return
    }
    const selectedRole = editRoles[editRoleIndex]

    this.setData({ editing: true })
    try {
      // 通过云函数更新（服务端不受客户端集合权限限制）
      await wx.cloud.callFunction({
        name: 'deleteMember',
        data: {
          action: 'update',
          memberId: editingMemberId,
          updateData: {
            name: editName.trim(),
            memberRole: selectedRole.key
          }
        }
      })
      wx.showToast({ title: '保存成功', icon: 'success' })
      this.setData({ showEditModal: false, editing: false })
      const memberId = wx.getStorageSync('memberId')
      this._loadMembers(this.data.familyId, memberId)
    } catch (error) {
      console.error('编辑成员失败：', db.safeStringify(error))
      this.setData({ editing: false })
      wx.showToast({ title: String(error.message || '保存失败，请重试').slice(0, 20), icon: 'none' })
    }
  },

  // ==================== 删除成员 ====================

  deleteMember(e) {
    const id = e.currentTarget.dataset.id
    const member = this.data.members.find(m => m._id === id)
    if (!member) return

    wx.showModal({
      title: '确认删除',
      content: `删除「${member.name}」后无法恢复，是否确认？`,
      confirmColor: '#ff4d4f',
      success: (res) => {
        if (res.confirm) {
          this._doDeleteMember(id)
        }
      }
    })
  },

  async _doDeleteMember(id) {
    try {
      // 通过云函数删除（服务端不受客户端集合权限限制）
      await wx.cloud.callFunction({
        name: 'deleteMember',
        data: { memberId: id, familyId: this.data.familyId }
      })
      wx.showToast({ title: '删除成功', icon: 'success' })
      const memberId = wx.getStorageSync('memberId')
      this._loadMembers(this.data.familyId, memberId)
    } catch (error) {
      console.error('删除成员失败：', db.safeStringify(error))
      wx.showToast({ title: String(error.message || '删除失败，请重试').slice(0, 20), icon: 'none' })
    }
  }
})
