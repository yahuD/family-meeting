// pages/family/join-family.js
const app = getApp()
const db = require('../../utils/db.js')

/** 带超时的 Promise 包装，防止云函数网络异常时长时间卡住 */
function withTimeout(promise, ms = 8000) {
  return Promise.race([
    promise,
    new Promise((_, reject) => setTimeout(() => reject(new Error('request timeout')), ms))
  ])
}

Page({
  data: {
    inviteCode: '',
    userName: '',
    avatar: '',
    loading: false,
    foundFamily: null,
    showRoleSelect: false,
    availableRoles: [], // 可选择的身份列表
    selectedRole: null  // 选中的身份
  },

  onLoad() {
    // 预填用户信息
    const userInfo = wx.getStorageSync('userInfo')
    if (userInfo) {
      this.setData({
        userName: userInfo.nickName || '',
        avatar: userInfo.avatarUrl || ''
      })
    }
  },

  // 邀请码输入
  onInviteCodeInput(e) {
    this.setData({
      inviteCode: e.detail.value.toUpperCase()
    })
  },

  // 用户名输入
  onUserNameInput(e) {
    this.setData({
      userName: e.detail.value
    })
  },

  // 获取微信用户信息
  getUserProfile() {
    wx.getUserProfile({
      desc: '用于完善用户资料',
      success: (res) => {
        const userInfo = res.userInfo
        this.setData({
          userName: userInfo.nickName,
          avatar: userInfo.avatarUrl
        })
      },
      fail: (err) => {
        console.log('用户拒绝授权', db.safeStringify(err))
      }
    })
  },

  // 查找家庭
  async searchFamily() {
    const { inviteCode } = this.data

    if (!inviteCode || inviteCode.length < 6) {
      wx.showToast({
        title: '请输入6位邀请码',
        icon: 'none'
      })
      return
    }

    this.setData({ loading: true })

    try {
      // 通过邀请码查询家庭
      const result = await db.query(db.COLLECTIONS.FAMILIES, {
        inviteCode: inviteCode
      })

      if (result.data && result.data.length > 0) {
        const family = result.data[0]
        // 加载家庭成员列表，分析可用身份
        const membersRes = await db.getFamilyMembers(family._id)
        const members = membersRes.data || []

        // 分析可用身份
        const availableRoles = this.analyzeAvailableRoles(members)

        this.setData({
          foundFamily: family,
          loading: false,
          availableRoles,
          showRoleSelect: true
        })
      } else {
        wx.showToast({
          title: '未找到该家庭',
          icon: 'none'
        })
        this.setData({ loading: false })
      }
    } catch (error) {
      console.error('查找家庭失败：', db.safeStringify(error))
      wx.showToast({
        title: '查找失败，请重试',
        icon: 'none'
      })
      this.setData({ loading: false })
    }
  },

  // 分析可用身份
  analyzeAvailableRoles(members) {
    const roles = []
    const memberMap = new Map() // roleKey -> member data

    // 1. 遍历已有成员，建立映射
    members.forEach(m => {
      if (m.memberRole && m.memberRole !== 'other') {
        memberMap.set(m.memberRole, m)
      }
    })

    // 2. 遍历所有预定义身份（排除 other）
    db.ROLES.forEach(role => {
      if (role.key === 'other') {
        // "其他"身份：可以任意添加
        roles.push({
          ...role,
          type: 'create' // 可以创建
        })
      } else {
        const existingMember = memberMap.get(role.key)
        if (existingMember) {
          // 有成员数据
          // 注意：用 userId 判断是否已绑定真实用户，而非 _openid
          // _openid 是云数据库自动写入的「创建者 openid」，管理员手动添加的离线成员
          // 其 _openid 会是管理员自己的，不能用于判断该成员是否已绑定用户账号
          const isBound = existingMember.userId && existingMember.userId.trim()
          if (isBound) {
            // 已绑定真实用户：不可选择
            roles.push({
              ...role,
              type: 'occupied',
              memberName: existingMember.name
            })
          } else {
            // 未绑定用户：可以选择绑定
            roles.push({
              ...role,
              type: 'bind',
              memberId: existingMember._id,
              memberName: existingMember.name
            })
          }
        } else {
          // 无成员数据：可以创建
          roles.push({
            ...role,
            type: 'create'
          })
        }
      }
    })

    return roles
  },

  // 选择身份
  selectRole(e) {
    const role = e.currentTarget.dataset.role
    this.setData({ selectedRole: role })
  },

  // 取消身份选择，重新搜索
  cancelRoleSelect() {
    this.setData({
      showRoleSelect: false,
      selectedRole: null,
      availableRoles: []
    })
  },

  // 加入家庭
  async joinFamily() {
    const { foundFamily, userName, selectedRole } = this.data

    if (!userName.trim()) {
      wx.showToast({
        title: '请输入您的昵称',
        icon: 'none'
      })
      return
    }

    if (!foundFamily) {
      wx.showToast({
        title: '请先查找家庭',
        icon: 'none'
      })
      return
    }

    if (!selectedRole) {
      wx.showToast({
        title: '请选择身份',
        icon: 'none'
      })
      return
    }

    this.setData({ loading: true })

    try {
      // 获取用户 OpenID
      let userId
      try {
        const res = await withTimeout(wx.cloud.callFunction({ name: 'login' }))
        userId = res.result.openid
      } catch (e) {
        userId = 'user_' + Date.now()
      }

      // 根据身份类型处理
      if (selectedRole.type === 'bind') {
        // 绑定已有成员：提交绑定申请
        await db.submitJoinRequest(foundFamily._id, {
          userId,
          name: userName,
          avatar: this.data.avatar,
          memberRole: selectedRole.key,
          requestType: 'bind',
          targetMemberId: selectedRole.memberId
        })

        wx.showToast({
          title: '申请已提交',
          icon: 'success'
        })

        // 申请类型需要等待审核，延迟返回
        setTimeout(() => {
          wx.switchTab({
            url: '/pages/index/index'
          })
        }, 1500)
      } else {
        // 创建新成员：提交创建申请（需要审核）
        await db.submitJoinRequest(foundFamily._id, {
          userId,
          name: userName,
          avatar: this.data.avatar,
          memberRole: selectedRole.key,
          requestType: 'create'
        })

        wx.showToast({
          title: '申请已提交',
          icon: 'success'
        })

        // 申请类型需要等待审核，延迟返回
        setTimeout(() => {
          wx.switchTab({
            url: '/pages/index/index'
          })
        }, 1500)
      }

    } catch (error) {
      console.error('加入家庭失败：', db.safeStringify(error))
      wx.showToast({
        title: String(error.message || error.errMsg || '加入失败，请重试').slice(0, 20),
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 重新查找
  resetSearch() {
    this.setData({
      foundFamily: null,
      inviteCode: ''
    })
  }
})
