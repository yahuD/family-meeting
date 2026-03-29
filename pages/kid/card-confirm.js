// pages/kid/card-confirm.js
// 家长端：卡片兑换审核页面

const db = require('../../utils/db')

const RARITY_CONFIG = {
  common: { label: '普通', color: '#9CA3AF', bgColor: '#F3F4F6', borderColor: '#E5E7EB' },
  rare:   { label: '稀有', color: '#3B82F6', bgColor: '#EFF6FF', borderColor: '#BFDBFE' },
  epic:   { label: '史诗', color: '#8B5CF6', bgColor: '#F5F3FF', borderColor: '#DDD6FE' },
  legend: { label: '传说', color: '#F59E0B', bgColor: '#FFFBEB', borderColor: '#FDE68A' }
}

Page({
  data: {
    loading: true,
    pendingCards: [],   // 待确认的卡片列表
    members: {},        // memberId → memberName 映射
    RARITY_CONFIG
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    this.loadData()
  },

  async loadData() {
    const familyId = wx.getStorageSync('familyId')
    this.setData({ loading: true })

    try {
      // 并行查询待确认卡片 + 成员列表
      const [cardsRes, membersRes] = await Promise.all([
        db.query('user_cards', { familyId, status: 'pending' },
          { orderBy: { field: 'usedAt', order: 'asc' }, limit: 50 }),
        db.query('members', { familyId }, { limit: 50 })
      ])

      // 构建 memberId → name 映射
      const membersMap = {}
      ;(membersRes.data || []).forEach(m => {
        membersMap[m._id] = m.memberName || m.name || '未知成员'
      })

      // 给卡片附加样式配置和成员名称，过滤掉成就类型卡片
      const pendingCards = (cardsRes.data || [])
        .filter(c => c.category !== 'achievement')
        .map(c => ({
          ...c,
          rarityConfig: RARITY_CONFIG[c.rarity] || RARITY_CONFIG.common,
          memberName: membersMap[c.memberId] || '未知成员',
          usedAtStr: c.usedAt ? _formatDate(c.usedAt) : '未知时间'
        }))

      this.setData({ pendingCards, members: membersMap, loading: false })
    } catch (e) {
      console.error('[card-confirm] 加载失败', e.message)
      this.setData({ loading: false })
    }
  },

  // 确认兑换
  async confirmCard(e) {
    const { id, name, membername } = e.currentTarget.dataset
    wx.showModal({
      title: '确认兑换',
      content: `确认为「${membername}」兑现「${name}」卡片的权益？`,
      confirmText: '确认兑换',
      confirmColor: '#10B981',
      success: async (res) => {
        if (!res.confirm) return
        try {
          await db.update('user_cards', id, {
            status: 'used',
            confirmedBy: wx.getStorageSync('memberId') || 'parent',
            confirmedAt: Date.now()
          })
          wx.showToast({ title: '已确认兑换', icon: 'success' })
          this.loadData()
        } catch (err) {
          wx.showToast({ title: '操作失败', icon: 'none' })
        }
      }
    })
  },

  // 拒绝兑换（卡片退回未使用状态）
  async rejectCard(e) {
    const { id, name, membername } = e.currentTarget.dataset
    wx.showModal({
      title: '拒绝兑换',
      content: `拒绝「${membername}」使用「${name}」，卡片将退回卡包`,
      confirmText: '确认拒绝',
      confirmColor: '#EF4444',
      success: async (res) => {
        if (!res.confirm) return
        try {
          await db.update('user_cards', id, {
            status: 'unused',
            usedAt: null
          })
          wx.showToast({ title: '已退回卡包', icon: 'none' })
          this.loadData()
        } catch (err) {
          wx.showToast({ title: '操作失败', icon: 'none' })
        }
      }
    })
  }
})

function _formatDate(ts) {
  if (!ts) return ''
  const d = new Date(typeof ts === 'object' ? (ts.$date || Date.now()) : ts)
  const M = String(d.getMonth() + 1).padStart(2, '0')
  const D = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const m = String(d.getMinutes()).padStart(2, '0')
  return `${M}/${D} ${h}:${m}`
}
