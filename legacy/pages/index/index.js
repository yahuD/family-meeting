// pages/index/index.js
const app = getApp()
const db = require('../../utils/db.js')

/**
 * 将云开发时间戳对象格式化为 "MM月DD日 HH:mm" 字符串
 * 云开发返回的时间字段可能是：
 *   - Date 对象
 *   - { $date: number } 对象
 *   - 数字时间戳
 *   - ISO 字符串
 * 直接在 WXML 中渲染对象会输出 [object Object]，必须提前转字符串
 */
function formatCloudTime(val) {
  if (!val) return ''
  let ts = null
  if (val instanceof Date) {
    ts = val.getTime()
  } else if (typeof val === 'number') {
    ts = val
  } else if (typeof val === 'string') {
    ts = new Date(val).getTime()
  } else if (typeof val === 'object') {
    // 云开发 ServerDate 序列化后的格式
    ts = val.$date || val.getTime && val.getTime() || null
  }
  if (!ts || isNaN(ts)) return String(val) === '[object Object]' ? '' : String(val)
  const d = new Date(ts)
  const M = String(d.getMonth() + 1).padStart(2, '0')
  const D = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const m = String(d.getMinutes()).padStart(2, '0')
  return `${M}月${D}日 ${h}:${m}`
}


Page({
  data: {
    hasFamily: false,
    familyInfo: null,
    nextMeeting: null,
    members: [],
    userInfo: null,
    loading: true,
    // 申请状态：null=未申请 / 'pending'=待审核 / 'approved'=已通过 / 'rejected'=已拒绝
    applyStatus: null,
    applyFamilyName: ''
  },

  // 标记当前是否有加载请求正在进行，防止并发重复触发
  _loading: false,

  onLoad() {
    // onLoad 只做登录态监听注册；实际加载由 onShow 统一负责
    // 监听自动登录完成（应对云端恢复登录态的场景）
    app.onLoginReady(() => {
      // autoLogin 完成后，若 globalData 里才有 familyId（本地缓存原本为空），刷新一次
      const newFamilyId = app.globalData.familyId
      if (newFamilyId && !this.data.hasFamily) {
        this.checkFamilyStatus()
      }
    })
  },

  onShow() {
    // 每次页面显示时触发一次加载（包含首次进入）
    this.checkFamilyStatus()
  },

  // 检查用户是否有家庭（同时检查申请状态）
  async checkFamilyStatus() {
    const userInfo = wx.getStorageSync('userInfo')
    const familyId = wx.getStorageSync('familyId')

    if (!userInfo || !familyId) {
      this.setData({ hasFamily: false, loading: false, userInfo: userInfo || null })
      // 无家庭时检查是否有待审核申请
      this.checkApplyStatus()
      return
    }

    this.setData({ userInfo, hasFamily: true })
    await this.loadFamilyData()
  },

  // 加载家庭数据
  async loadFamilyData() {
    // 防止并发重复调用：若已有请求正在进行，直接返回
    if (this._loading) return
    this._loading = true

    try {
      this.setData({ loading: true })

      const familyId = wx.getStorageSync('familyId')
      if (!familyId) {
        this.setData({ hasFamily: false, loading: false })
        return
      }

      // 先单独获取家庭基本信息（需要判断是否存在）
      const familyRes = await db.getById(db.COLLECTIONS.FAMILIES, familyId)

      if (!familyRes.data) {
        wx.removeStorageSync('familyId')
        this.setData({ hasFamily: false, loading: false, familyInfo: null })
        return
      }

      // 成员列表和下一次会议并行请求，减少等待时间
      const [membersRes, meetingsRes] = await Promise.all([
        db.getFamilyMembers(familyId),
        db.getFamilyMeetings(familyId, 'pending')
      ])

      let nextMeeting = meetingsRes.data && meetingsRes.data.length > 0
        ? meetingsRes.data[0] : null

      // 将 scheduledTime（云开发时间戳对象）格式化为可展示的字符串
      // 直接渲染时间戳对象会导致 WXML 输出 [object Object]
      if (nextMeeting && nextMeeting.scheduledTime) {
        nextMeeting = {
          ...nextMeeting,
          scheduledTimeStr: formatCloudTime(nextMeeting.scheduledTime)
        }
      }

      const members = membersRes.data || []

      // ── 并行查询各成员的活动积分和任务积分 ──
      const enrichedMembers = await this._enrichMembersWithPoints(members, familyId)

      // 使用实际的成员数量，而不是 familyInfo 中可能过期的 memberCount
      const familyInfo = {
        ...familyRes.data,
        memberCount: members.length
      }

      this.setData({
        familyInfo,
        members: enrichedMembers,
        nextMeeting,
        loading: false
      })
    } catch (error) {
      // 将错误对象格式化为可读字符串，避免控制台输出 [object Object]
      const errMsg = db.safeStringify(error) || '未知错误'
      console.error('加载家庭数据失败：', errMsg)
      this.setData({ loading: false })
      wx.showToast({ title: '加载失败: ' + errMsg.slice(0, 20), icon: 'none', duration: 3000 })
    } finally {
      this._loading = false
    }
  },

  /**
   * 给成员列表附加活动积分和任务积分
   * @param {Array} members  成员列表
   * @param {string} familyId
   * @returns {Promise<Array>}
   */
  async _enrichMembersWithPoints(members, familyId) {
    if (!members || members.length === 0) return members

    // 构建 memberRole → label 映射表（用 db.ROLES）
    const roleLabelMap = {}
    ;(db.ROLES || []).forEach(r => { roleLabelMap[r.key] = r.label })

    try {
      const cloud = wx.cloud.database()

      // 并行查：活动参与记录 + 已确认任务
      const [participRes, taskRes] = await Promise.all([
        cloud.collection('activity_participations')
          .where({ familyId })
          .limit(500)
          .get(),
        cloud.collection('tasks')
          .where({ familyId, status: 'confirmed' })
          .limit(500)
          .get()
      ])

      // 活动积分：按 memberId 汇总 activityPoints
      const activityPointsMap = {}
      ;(participRes.data || []).forEach(p => {
        const ids = Array.isArray(p.memberIds) ? p.memberIds : [p.memberId].filter(Boolean)
        const pts = Number(p.activityPoints) || 0
        ids.forEach(mid => {
          activityPointsMap[mid] = (activityPointsMap[mid] || 0) + pts
        })
      })

      // 任务积分：按 assignedTo 汇总 rewardPoints
      const taskPointsMap = {}
      ;(taskRes.data || []).forEach(t => {
        const mid = t.assignedTo
        if (!mid) return
        taskPointsMap[mid] = (taskPointsMap[mid] || 0) + (Number(t.rewardPoints) || 0)
      })

      return members.map(m => ({
        ...m,
        memberRoleLabel: roleLabelMap[m.memberRole] || m.memberRoleLabel || '',
        activityPoints: activityPointsMap[m._id] || 0,
        taskPoints:     taskPointsMap[m._id]     || 0,
        isChild: ['child1', 'child2', 'child3'].includes(m.memberRole)
      }))
    } catch (e) {
      console.warn('[index] enrichMembersWithPoints 失败，降级展示', e.message || e)
      return members
    }
  },

  /**
   * 检查当前用户的加入申请状态
   * 若申请已通过（approved），自动完成登录态绑定并刷新页面
   */
  async checkApplyStatus() {
    const userId = wx.getStorageSync('userId') || (app.globalData && app.globalData.userId)
    if (!userId) return

    try {
      const res = await db.getMyJoinRequests(userId)
      const requests = res.data || []
      if (requests.length === 0) {
        this.setData({ applyStatus: null })
        return
      }

      const latest = requests[0] // 按 createTime desc 排序，取最新一条
      this.setData({ applyStatus: latest.status })

      if (latest.status === 'approved') {
        // 申请已通过：从成员数据库查找对应记录，补全登录态
        await this.recoverLoginAfterApproval(userId, latest.familyId)
      } else if (latest.status === 'pending') {
        // 查询家庭名称用于展示
        try {
          const familyRes = await db.getById(db.COLLECTIONS.FAMILIES, latest.familyId)
          if (familyRes.data) {
            this.setData({ applyFamilyName: familyRes.data.name })
          }
        } catch (e) { /* ignore */ }
      }
    } catch (e) {
      const msg = db.safeStringify(e) || '未知错误'
      console.warn('查询申请状态失败：', msg)
    }
  },

  /**
   * 申请通过后，自动查找成员记录并写入登录态
   */
  async recoverLoginAfterApproval(userId, familyId) {
    try {
      const membersRes = await db.getFamilyMembers(familyId)
      const myMember = (membersRes.data || []).find(m => m.userId === userId)
      if (!myMember) return

      const userInfo = wx.getStorageSync('userInfo') || {
        nickName: myMember.name,
        avatarUrl: myMember.avatar || '',
        userId
      }
      app.saveUserInfo(userInfo, familyId, myMember._id)

      // 刷新页面
      this.setData({ hasFamily: true, applyStatus: null, userInfo })
      await this.loadFamilyData()
    } catch (e) {
      console.warn('恢复申请通过后的登录态失败：', db.safeStringify(e))
    }
  },

  // ==================== 跳转 ====================

  goToCreateFamily() {
    // 检查登录状态
    const appInstance = getApp()
    const userInfo = wx.getStorageSync('userInfo')
    const userId = wx.getStorageSync('userId')

    if (!userInfo || !userId || appInstance.isLoginExpired()) {
      // 未登录或登录过期，显示登录提示
      wx.showModal({
        title: '登录提示',
        content: '加入或创建家庭需要先登录',
        confirmText: '快速登录',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            this.performLogin()
          }
        }
      })
      return
    }

    // 已登录，直接跳转
    wx.navigateTo({ url: '/package-family/pages/create-family' })
  },

  // 跳转到加入家庭页（通过邀请码）
  goToJoinFamily() {
    const userInfo = wx.getStorageSync('userInfo')
    const userId = wx.getStorageSync('userId')
    const appInstance = getApp()

    if (!userInfo || !userId || appInstance.isLoginExpired()) {
      wx.showModal({
        title: '登录提示',
        content: '加入家庭需要先登录',
        confirmText: '快速登录',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            this.performLogin()
          }
        }
      })
      return
    }

    wx.navigateTo({ url: '/package-family/pages/join-family' })
  },

  goToCreateMeeting() {
    wx.navigateTo({ url: '/package-meeting/pages/create-meeting' })
  },

  // AI 智能助手入口
  goToAiAgenda() {
    // 跳转到创建会议页面，自动打开 AI 议程生成弹窗
    wx.navigateTo({ url: '/package-meeting/pages/create-meeting?openAi=true' })
  },

  // 智能选活动入口
  goToAiActivity() {
    // 跳转到活动页面，自动打开 AI 推荐弹窗
    wx.switchTab({ url: '/pages/activity/activity' })
    // 由于 switchTab 不能带参数，需要在 activity 页面通过其他方式触发
    // 这里使用全局数据或 storage 来标记需要打开 AI 面板
    wx.setStorageSync('openAiActivityPanel', true)
  },

  // AI 沟通助手入口
  goToAiCommunication() {
    wx.navigateTo({ url: '/package-ai/pages/ai-home/ai-home' })
  },

  goToMeetingDetail(e) {
    const meetingId = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/package-meeting/pages/meeting-detail?id=${meetingId}` })
  },

  goToMeeting()  { wx.navigateTo({ url: '/package-meeting/pages/create-meeting' }) },
  goToRecords()  { wx.switchTab({ url: '/pages/records/records' }) },
  goToActivity() { wx.switchTab({ url: '/pages/activity/activity' }) },

  // 点击家庭成员头像 → 权限判断后进入儿童专属页面
  // 规则：
  //   1. 非儿童角色（家长/管理员）：可进入所有儿童专属页面
  //   2. 儿童角色：只能进入自己的专属页面，不能查看其他小朋友的页面
  //   3. 点击非儿童成员（爸爸/妈妈等）：不跳转，提示无专属页面
  goToKidHome(e) {
    const { id, name, role } = e.currentTarget.dataset
    const CHILD_ROLES = ['child1', 'child2', 'child3']

    // 点击的是非儿童成员（爸爸/妈妈等）：没有专属页面
    if (!CHILD_ROLES.includes(role)) {
      wx.showToast({ title: '该成员暂无专属页面', icon: 'none', duration: 2000 })
      return
    }

    // 获取当前登录者的 memberId，从已加载的成员列表中找到自己的角色
    const currentMemberId = wx.getStorageSync('memberId')
    const { members } = this.data
    const myself = members.find(m => m._id === currentMemberId)
    const myRole = myself ? myself.memberRole : ''

    // 如果当前登录者也是儿童角色，则只能进自己的页面
    if (CHILD_ROLES.includes(myRole)) {
      if (currentMemberId !== id) {
        wx.showToast({ title: '只能查看自己的专属页面哦', icon: 'none', duration: 2000 })
        return
      }
    }
    // 家长/管理员可以进入任何儿童专属页面

    wx.navigateTo({
      url: `/package-kid/pages/kid-home?memberId=${id}&memberName=${encodeURIComponent(name || '')}`
    })
  },

  // 执行登录操作
  async performLogin() {
    wx.showLoading({ title: '登录中...', mask: true })
    const appInstance = getApp()

    try {
      const success = await appInstance.manualLogin()

      wx.hideLoading()

      if (success) {
        wx.showToast({ title: '登录成功', icon: 'success', duration: 2000 })
        // 登录成功后刷新页面
        setTimeout(() => {
          this.checkFamilyStatus()
        }, 1500)
      } else {
        wx.showToast({ title: '登录失败，请重试', icon: 'none', duration: 2000 })
      }
    } catch (error) {
      wx.hideLoading()
      wx.showToast({ title: '登录异常，请重试', icon: 'none', duration: 2000 })
    }
  },

  onPullDownRefresh() {
    this.checkFamilyStatus().then(() => wx.stopPullDownRefresh())
  }
})
