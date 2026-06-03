// pages/family/review-requests.js
const app = getApp()
const db = require('../../utils/db.js')

Page({
  data: {
    requests: [],
    loading: true,
    familyId: ''
  },

  // 防重入标志，避免 onLoad + onShow 同时触发两次请求
  _loading: false,

  onLoad() {
    const familyId = wx.getStorageSync('familyId')
    this.setData({ familyId })
    // 实际加载由 onShow 统一触发
  },

  onShow() {
    this.loadRequests()
  },

  async loadRequests() {
    console.log('[loadRequests] 开始加载申请列表')
    if (this._loading) {
      console.log('[loadRequests] 正在加载中，跳过')
      return
    }
    this._loading = true
    const { familyId } = this.data
    if (!familyId) {
      this.setData({ loading: false })
      this._loading = false
      return
    }
    this.setData({ loading: true })
    try {
      // 只查询待审核的申请
      const res = await db.query(db.COLLECTIONS_JOIN_REQUESTS, { familyId, status: 'pending' }, {
        orderBy: { field: 'createTime', order: 'desc' },
        limit: 50
      })
      console.log('[loadRequests] 查询结果:', res.data?.length, '条记录')
      // 构建 memberRole → label 映射表
      const roleLabelMap = {}
      ;(db.ROLES || []).forEach(r => { roleLabelMap[r.key] = r.label })

      const requests = (res.data || []).map(item => {
        // 格式化申请时间
        let applyTimeStr = ''
        try {
          let ts
          if (item.createTime && typeof item.createTime === 'object' && item.createTime.$date) {
            ts = item.createTime.$date
          } else if (typeof item.createTime === 'number') {
            ts = item.createTime
          } else {
            ts = new Date(item.createTime).getTime()
          }
          const d = new Date(ts)
          const mo = String(d.getMonth() + 1).padStart(2, '0')
          const dd = String(d.getDate()).padStart(2, '0')
          const hh = String(d.getHours()).padStart(2, '0')
          const mm = String(d.getMinutes()).padStart(2, '0')
          applyTimeStr = `${mo}月${dd}日 ${hh}:${mm}`
        } catch (e) { applyTimeStr = '' }

        // 格式化状态
        const statusMap = {
          'pending': { text: '待审核', class: 'pending' },
          'approved': { text: '已通过', class: 'approved' },
          'rejected': { text: '已拒绝', class: 'rejected' }
        }
        const statusInfo = statusMap[item.status] || { text: '未知', class: '' }
        console.log(`[loadRequests] 记录 ${item._id} 状态:`, item.status, '→', statusInfo.text)

        // 格式化身份为中文
        const memberRoleLabel = roleLabelMap[item.memberRole] || item.memberRole || ''

        // 格式化审核时间
        let reviewTimeStr = ''
        if (item.reviewTime) {
          try {
            let ts
            if (typeof item.reviewTime === 'object' && item.reviewTime.$date) {
              ts = item.reviewTime.$date
            } else if (typeof item.reviewTime === 'number') {
              ts = item.reviewTime
            } else {
              ts = new Date(item.reviewTime).getTime()
            }
            const d = new Date(ts)
            const mo = String(d.getMonth() + 1).padStart(2, '0')
            const dd = String(d.getDate()).padStart(2, '0')
            const hh = String(d.getHours()).padStart(2, '0')
            const mm = String(d.getMinutes()).padStart(2, '0')
            reviewTimeStr = `${mo}月${dd}日 ${hh}:${mm}`
          } catch (e) { reviewTimeStr = '' }
        }

        return {
          ...item,
          applyTimeStr,
          statusText: statusInfo.text,
          statusClass: statusInfo.class,
          reviewTimeStr,
          canAction: item.status === 'pending',
          memberRoleLabel
        }
      })
      console.log('[loadRequests] 格式化后的数据:', requests.map(r => ({ id: r._id, status: r.status, canAction: r.canAction })))
      this.setData({ requests, loading: false })
    } catch (error) {
      console.error('[loadRequests] 加载申请列表失败：', db.safeStringify(error))
      // 集合不存在时，视为暂无申请记录（集合会在第一条申请提交时自动创建）
      const isCollectionNotExist =
        error.errCode === -502005 ||
        (error.message && error.message.includes('collection not exists')) ||
        (error.message && error.message.includes('not exist'))
      if (isCollectionNotExist) {
        // 集合还未创建说明还没有任何申请，展示空列表即可
        this.setData({ requests: [], loading: false })
      } else {
        wx.showToast({ title: '加载失败，请重试', icon: 'none' })
        this.setData({ loading: false })
      }
    } finally {
      this._loading = false
    }
  },

  /** 通过申请 */
  async approveRequest(e) {
    const requestId = e.currentTarget.dataset.id
    const applicantName = e.currentTarget.dataset.name
    console.log('[approveRequest] 开始处理申请:', requestId, applicantName)

    wx.showModal({
      title: '确认通过',
      content: `确认通过 "${applicantName}" 的加入申请？`,
      success: async (res) => {
        if (!res.confirm) return
        wx.showLoading({ title: '处理中...' })
        try {
          console.log('[approveRequest] 调用云函数 reviewRequest')
          const cloudRes = await wx.cloud.callFunction({
            name: 'reviewRequest',
            data: { requestId, action: 'approve' }
          })
          console.log('[approveRequest] 云函数返回:', cloudRes)

          const result = cloudRes.result
          if (!result.success) {
            throw new Error(result.error || '审核失败')
          }

          wx.hideLoading()
          wx.showToast({ title: '已通过申请', icon: 'success', duration: 1500 })

          // 延迟刷新，确保数据库更新完成
          setTimeout(() => {
            console.log('[approveRequest] 开始刷新列表')
            this.loadRequests()
          }, 1000)
        } catch (error) {
          wx.hideLoading()
          console.error('[approveRequest] 审核失败:', error)
          wx.showToast({ title: String(error.message || error.errMsg || '操作失败').slice(0, 20), icon: 'none' })
        }
      }
    })
  },

  /** 拒绝申请 */
  async rejectRequest(e) {
    const requestId = e.currentTarget.dataset.id
    const applicantName = e.currentTarget.dataset.name
    console.log('[rejectRequest] 开始处理申请:', requestId, applicantName)

    wx.showModal({
      title: '确认拒绝',
      content: `确认拒绝 "${applicantName}" 的加入申请？`,
      success: async (res) => {
        if (!res.confirm) return
        wx.showLoading({ title: '处理中...' })
        try {
          console.log('[rejectRequest] 调用云函数 reviewRequest')
          const cloudRes = await wx.cloud.callFunction({
            name: 'reviewRequest',
            data: { requestId, action: 'reject' }
          })
          console.log('[rejectRequest] 云函数返回:', cloudRes)

          const result = cloudRes.result
          if (!result.success) {
            throw new Error(result.error || '审核失败')
          }

          wx.hideLoading()
          wx.showToast({ title: '已拒绝申请', icon: 'none' })

          // 延迟刷新，确保数据库更新完成
          setTimeout(() => {
            console.log('[rejectRequest] 开始刷新列表')
            this.loadRequests()
          }, 1000)
        } catch (error) {
          wx.hideLoading()
          console.error('[rejectRequest] 审核失败:', error)
          wx.showToast({ title: String(error.message || error.errMsg || '操作失败').slice(0, 20), icon: 'none' })
        }
      }
    })
  },

  onPullDownRefresh() {
    this.loadRequests().then(() => wx.stopPullDownRefresh())
  }
})
