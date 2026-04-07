// pages/activity/activity.js
const app = getApp()
const db = require('../../utils/db.js')

Page({
  data: {
    activities: [],
    filteredActivities: [],
    categories: ['全部', '亲子', '户外', '室内', '学习', '运动', '创意', '其他'],
    currentCategory: 0,
    loading: true,
    favorites: [],       // 已收藏的 activityId 数组（从云端加载）
    showJoinModal: false,
    currentActivity: null,
    familyMembers: [],
    activityPhotos: [],

    // TDesign overlay 遮罩层配置（关闭 preventScrollThrough 防止阻挡点击）
    joinOverlayProps: { preventScrollThrough: false },
    aiOverlayProps: { preventScrollThrough: false },

    // ─── AI 亲子活动推荐 ───
    aiPanelVisible: false,   // AI 推荐 Popup 是否显示
    aiStep: 1,               // 1=填写偏好 2=展示结果
    aiLoading: false,        // AI 请求中
    // 使用独立字段避免嵌套对象导致的数据绑定问题
    aiPrefsTypes: [],        // 偏好类型（多选），如 ['户外','创意']
    aiPrefsState: '',        // 孩子状态：精力充沛 / 普通 / 有点累
    aiPrefsDuration: '',     // 可用时间：30分钟内 / 1小时 / 半天
    aiResults: [],           // AI 推荐结果：[{id, title, category, points, duration, reason}]
    aiStateOptions: ['精力充沛', '普通', '有点累'],
    aiDurationOptions: ['30分钟内', '1小时', '半天'],
    aiTypeOptions: ['亲子', '户外', '室内', '学习', '运动', '创意'],
    // 辅助数据：用于 WXML 中快速判断是否选中（避免调用 indexOf）
    aiTypesSelectedMap: {}    // { '户外': true, '创意': false }
  },

  onLoad() {
    this.loadActivitiesAndFavorites()
  },

  onShow() {
    // 非首次显示时（activities 已有数据），只刷新收藏状态
    if (this.data.activities.length > 0) {
      this.loadFavorites()
    }

    // 检查是否需要自动打开 AI 推荐面板（从首页跳转过来）
    const shouldOpenAiPanel = wx.getStorageSync('openAiActivityPanel')
    if (shouldOpenAiPanel) {
      wx.removeStorageSync('openAiActivityPanel')
      // 确保数据已加载后再打开面板
      if (this.data.activities.length > 0) {
        this.openAiPanel()
      } else {
        // 数据还未加载，等待加载完成后再打开
        this._pendingOpenAiPanel = true
      }
    }
  },

  // 首次加载：并行获取活动列表 + 收藏 ID，合并后一并 setData 避免竞态
  async loadActivitiesAndFavorites() {
    this.setData({ loading: true })
    try {
      const [actResult, favoriteIds] = await Promise.all([
        db.getActivities(),
        this._fetchFavoriteIds()
      ])
      const rawActivities = actResult.data || []
      // 把 isFavorited 直接附加到每个 activity 对象，WXML 直接用 item.isFavorited
      const activities = this._markFavorites(rawActivities, favoriteIds)
      this.setData({
        activities,
        filteredActivities: activities,
        favorites: favoriteIds,
        loading: false
      })

      // 如果有待打开的 AI 面板标记，现在打开
      if (this._pendingOpenAiPanel) {
        this._pendingOpenAiPanel = false
        this.openAiPanel()
      }
    } catch (error) {
      console.error('加载活动失败：', db.safeStringify(error))
      this.setData({ loading: false })
      this._pendingOpenAiPanel = false
    }
  },

  async loadFavorites() {
    const favoriteIds = await this._fetchFavoriteIds()
    const { activities, currentCategory, categories } = this.data
    if (!activities.length) return
    const markedActivities = this._markFavorites(activities, favoriteIds)
    const category = categories[currentCategory]
    const filteredActivities = currentCategory === 0
      ? markedActivities
      : markedActivities.filter(a => a.category === category)
    this.setData({ activities: markedActivities, filteredActivities, favorites: favoriteIds })
  },

  // 将 isFavorited 标记合并到活动数组（统一字符串比较）
  _markFavorites(activities, favoriteIds) {
    const favSet = new Set((favoriteIds || []).map(id => String(id)))
    return activities.map(a => ({
      ...a,
      isFavorited: favSet.has(String(a.id))
    }))
  },

  // 内部方法：获取收藏 ID 字符串数组（不抛异常）
  async _fetchFavoriteIds() {
    try {
      const ids = await db.getMyFavoriteIds()
      wx.removeStorageSync('activityFavorites')
      return (ids || []).map(id => String(id))
    } catch (e) {
      console.error('加载收藏失败：', db.safeStringify(e))
      return []
    }
  },

  async loadActivities() {
    this.setData({ loading: true })
    try {
      const result = await db.getActivities()
      const activities = this._markFavorites(result.data || [], this.data.favorites)
      this.setData({
        activities,
        filteredActivities: activities,
        loading: false
      })
    } catch (error) {
      console.error('加载活动失败：', db.safeStringify(error))
      this.setData({ loading: false })
    }
  },

  switchCategory(e) {
    const index = e.currentTarget.dataset.index
    const category = this.data.categories[index]

    let filteredActivities
    if (index === 0) {
      filteredActivities = this.data.activities
    } else {
      filteredActivities = this.data.activities.filter(a => a.category === category)
    }

    this.setData({
      currentCategory: index,
      filteredActivities
    })
  },

  // 收藏 / 取消收藏活动（双向切换）
  async toggleFavorite(e) {
    const activityId = String(e.currentTarget.dataset.id)
    const appInstance = getApp()
    const userInfo = wx.getStorageSync('userInfo')
    const userId = wx.getStorageSync('userId')

    // 检查登录状态（未登录或登录过期）
    if (!userInfo || !userId || appInstance.isLoginExpired()) {
      // 显示与 profile 页面一致的登录提示
      wx.showModal({
        title: '登录提示',
        content: '您还未登录，登录后可使用完整功能',
        confirmText: '快速登录',
        cancelText: '稍后',
        success: (res) => {
          if (res.confirm) {
            this.performLogin()
          }
        }
      })
      return
    }

    const { favorites, activities } = this.data
    const isFavorited = favorites.includes(activityId)

    // 乐观更新：立即切换该 activity 的 isFavorited 状态
    const newFavorites = isFavorited
      ? favorites.filter(id => id !== activityId)
      : [...favorites, activityId]
    const newActivities = activities.map(a =>
      String(a.id) === activityId ? { ...a, isFavorited: !isFavorited } : a
    )
    const { currentCategory, categories } = this.data
    const category = categories[currentCategory]
    const newFiltered = currentCategory === 0
      ? newActivities
      : newActivities.filter(a => a.category === category)

    this.setData({
      favorites: newFavorites,
      activities: newActivities,
      filteredActivities: newFiltered
    })

    try {
      await db.toggleActivityFavorite(userId, activityId)
      wx.showToast({ title: isFavorited ? '已取消收藏' : '已收藏', icon: 'success' })
    } catch (err) {
      // 云端失败时回滚
      console.error('收藏操作失败：', db.safeStringify(err))
      this.setData({
        favorites,
        activities,
        filteredActivities: this.data.filteredActivities
      })
      wx.showToast({ title: '操作失败，请重试', icon: 'none' })
    }
  },

  // 执行登录操作（与 profile 页面一致）
  async performLogin() {
    wx.showLoading({ title: '登录中...', mask: true })
    const appInstance = getApp()

    try {
      const success = await appInstance.manualLogin()

      wx.hideLoading()

      if (success) {
        wx.showToast({ title: '登录成功', icon: 'success', duration: 2000 })
        // 登录成功后刷新页面数据
        setTimeout(() => {
          this.loadActivitiesAndFavorites()
        }, 1500)
      } else {
        wx.showToast({ title: '登录失败，请重试', icon: 'none', duration: 2000 })
      }
    } catch (error) {
      wx.hideLoading()
      wx.showToast({ title: '登录异常，请重试', icon: 'none', duration: 2000 })
    }
  },

  // 参与活动
  async joinActivity(e) {
    const activityId = e.currentTarget.dataset.id
    const appInstance = getApp()
    const userInfo = wx.getStorageSync('userInfo')
    const userId = wx.getStorageSync('userId')

    // 检查登录状态（未登录或登录过期）
    if (!userInfo || !userId || appInstance.isLoginExpired()) {
      // 显示与 profile 页面一致的登录提示
      wx.showModal({
        title: '登录提示',
        content: '您还未登录，登录后可使用完整功能',
        confirmText: '快速登录',
        cancelText: '稍后',
        success: (res) => {
          if (res.confirm) {
            this.performLogin()
          }
        }
      })
      return
    }

    const activity = this.data.activities.find(a => a.id === activityId)
    if (!activity) return

    const familyId = wx.getStorageSync('familyId')
    if (!familyId) {
      wx.showToast({ title: '请先加入家庭', icon: 'none' })
      return
    }

    // 加载家庭成员列表
    try {
      const membersRes = await db.getFamilyMembers(familyId)
      const familyMembers = (membersRes.data || []).map(m => ({
        ...m,
        selected: false
      }))

      this.setData({
        showJoinModal: true,
        currentActivity: activity,
        familyMembers,
        activityPhotos: []
      })
    } catch (error) {
      console.error('加载家庭成员失败：', db.safeStringify(error))
      wx.showToast({ title: '加载失败，请重试', icon: 'none' })
    }
  },

  // 关闭参与活动弹框
  closeJoinModal() {
    this.setData({
      showJoinModal: false,
      currentActivity: null,
      familyMembers: [],
      activityPhotos: []
    })
  },

  // TDesign Popup visible-change 事件处理
  onPopupVisibleChange(e) {
    if (!e.detail.visible) {
      this.closeJoinModal()
    }
  },

  // 阻止冒泡
  stopPropagation() {
    // 阻止点击弹框内容时关闭弹框
  },

  // 切换家庭成员选择
  toggleMember(e) {
    const memberId = e.currentTarget.dataset.id
    const familyMembers = this.data.familyMembers.map(m =>
      m._id === memberId ? { ...m, selected: !m.selected } : m
    )
    this.setData({ familyMembers })
  },

  // 选择照片
  choosePhoto() {
    wx.chooseMedia({
      count: 1,  // 限制只能选择一张
      mediaType: ['image'],  // 仅允许图片
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePath = res.tempFiles[0].tempFilePath
        this.setData({
          activityPhotos: [tempFilePath]  // 直接替换为一张
        })
      }
    })
  },

  // 预览照片
  previewPhoto(e) {
    const url = e.currentTarget.dataset.url
    wx.previewImage({
      current: url,
      urls: [url]
    })
  },

  // 删除照片
  deletePhoto() {
    this.setData({ activityPhotos: [] })
  },

  // 确认参与活动
  async confirmJoinActivity() {
    const selectedMembers = this.data.familyMembers.filter(m => m.selected)
    if (selectedMembers.length === 0) {
      wx.showToast({ title: '请至少选择一位家庭成员', icon: 'none' })
      return
    }

    const familyId = wx.getStorageSync('familyId')
    if (!familyId) {
      wx.showToast({ title: '请先加入家庭', icon: 'none' })
      return
    }

    const activity = this.data.currentActivity
    const activityPhotos = this.data.activityPhotos

    wx.showLoading({ title: '提交中...' })

    try {
      // 上传照片到云存储
      const photoUrls = []
      for (const photo of activityPhotos) {
        const uploadRes = await wx.cloud.uploadFile({
          cloudPath: `activity-photos/${Date.now()}-${Math.random().toString(36).substr(2)}.jpg`,
          filePath: photo
        })
        photoUrls.push(uploadRes.fileID)
      }

      // 为每个选中的成员增加积分
      const promises = selectedMembers.map(member =>
        db.addPoints(member._id, activity.points, `参与活动：${activity.title}`)
      )
      await Promise.all(promises)

      // 保存活动参与记录
      await db.addActivityParticipation({
        familyId: familyId,
        activityId: activity.id,
        activityTitle: activity.title,
        activityPoints: activity.points,
        memberIds: selectedMembers.map(m => m._id),
        memberNames: selectedMembers.map(m => m.name).join(', '),
        photoUrls: photoUrls
      })

      wx.hideLoading()
      wx.showToast({ title: '活动参与成功！', icon: 'success', duration: 2000 })
      this.closeJoinModal()

      // 刷新资料页积分
      const pages = getCurrentPages()
      const profilePage = pages.find(p => p.route === 'pages/profile/profile')
      if (profilePage) profilePage.loadProfile()
    } catch (error) {
      wx.hideLoading()
      console.error('参与活动失败：', db.safeStringify(error))
      wx.showToast({ title: '操作失败，请重试', icon: 'none' })
    }
  },

  // 获取当前用户 ID（openid，由 app.js autoLogin 写入 storage）
  _getUserId() {
    return wx.getStorageSync('userId') || null
  },

  // ─── AI 亲子活动推荐 ───

  // 打开 AI 推荐面板
  openAiPanel() {
    this.setData({
      aiPanelVisible: true,
      aiStep: 1,
      aiResults: [],
      aiPrefsTypes: [],
      aiPrefsState: '',
      aiPrefsDuration: '',
      aiTypesSelectedMap: {},
      // 防止两个 popup 同时可见（微信 3.14.x 框架 setInterval 计时器 bug）
      showJoinModal: false
    })
  },

  // 关闭 AI 推荐面板
  closeAiPanel() {
    this.setData({ aiPanelVisible: false })
  },

  // TDesign Popup visible-change 回调（AI 面板）
  onAiPanelVisibleChange(e) {
    if (!e.detail.visible) {
      this.closeAiPanel()
    }
  },

  // 切换偏好类型（多选）
  toggleAiType(e) {
    console.log('[toggleAiType] 点击事件触发', e.currentTarget.dataset.type)
    const type = e.currentTarget.dataset.type
    const types = [...this.data.aiPrefsTypes]
    const idx = types.indexOf(type)
    if (idx >= 0) {
      types.splice(idx, 1)
    } else {
      types.push(type)
    }
    console.log('[toggleAiType] 更新后的 types', types)

    // 生成映射对象，方便 WXML 中快速判断
    const selectedMap = {}
    types.forEach(t => selectedMap[t] = true)

    this.setData({
      aiPrefsTypes: types,
      aiTypesSelectedMap: selectedMap
    }, () => {
      console.log('[toggleAiType] setData 回调执行成功', this.data.aiPrefsTypes)
    })
  },

  // 选择孩子状态（单选）
  selectAiState(e) {
    const state = e.currentTarget.dataset.state
    this.setData({ aiPrefsState: state })
  },

  // 选择可用时间（单选）
  selectAiDuration(e) {
    const duration = e.currentTarget.dataset.duration
    this.setData({ aiPrefsDuration: duration })
  },

  // 调用 AI 云函数生成推荐
  async generateAiRecommend() {
    const { aiPrefsState, aiPrefsDuration, aiPrefsTypes, activities } = this.data
    if (!aiPrefsState) {
      wx.showToast({ title: '请选择孩子当前状态', icon: 'none' })
      return
    }
    if (!aiPrefsDuration) {
      wx.showToast({ title: '请选择今天可用时间', icon: 'none' })
      return
    }

    this.setData({ aiLoading: true })

    try {
      // 只传必要字段给云函数，减少传输量
      const activityList = activities.map(a => ({
        id: String(a.id),
        title: a.title,
        category: a.category,
        duration: a.duration || '',
        description: (a.description || '').slice(0, 50),
        points: a.points || 0
      }))

      const res = await wx.cloud.callFunction({
        name: 'aiActivity',
        data: {
          activities: activityList,
          state: aiPrefsState,
          duration: aiPrefsDuration,
          types: aiPrefsTypes
        }
      })

      const result = res.result
      if (!result || !result.success) {
        wx.showToast({ title: result && result.error ? result.error : '推荐失败，请重试', icon: 'none' })
        this.setData({ aiLoading: false })
        return
      }

      // 用推荐的 id 从本地 activities 找到完整数据，附加 reason
      const recommendations = result.recommendations || []
      const aiResults = recommendations.map(rec => {
        const activity = activities.find(a => String(a.id) === String(rec.id))
        if (!activity) return null
        return { ...activity, reason: rec.reason }
      }).filter(Boolean)

      if (aiResults.length === 0) {
        wx.showToast({ title: '暂无合适的活动，换个条件试试', icon: 'none' })
        this.setData({ aiLoading: false })
        return
      }

      this.setData({ aiLoading: false, aiStep: 2, aiResults })

    } catch (err) {
      console.error('[aiActivity] 调用失败：', db.safeStringify(err))
      wx.showToast({ title: '网络异常，请重试', icon: 'none' })
      this.setData({ aiLoading: false })
    }
  },

  // 返回偏好填写步骤
  aiGoBack() {
    this.setData({ aiStep: 1 })
  },

  // 重新生成推荐
  aiRegenerate() {
    this.generateAiRecommend()
  },

  // 从 AI 推荐结果直接参与活动
  async joinActivityFromAi(e) {
    const activityId = e.currentTarget.dataset.id
    // 先关闭 AI panel，等动画帧结束后再打开参与弹窗
    // 防止两个 popup 同帧切换触发微信基础库 setInterval 回调中的 null 访问
    this.setData({ aiPanelVisible: false })
    setTimeout(async () => {
      await this.joinActivity({ currentTarget: { dataset: { id: activityId } } })
    }, 350)
  },

  onPullDownRefresh() {
    Promise.all([this.loadActivities(), this.loadFavorites()])
      .then(() => wx.stopPullDownRefresh())
  }
})
