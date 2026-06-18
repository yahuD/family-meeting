import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('admin_user') || 'null'))
  const roles = ref([])
  const permissions = ref([])

  async function login(username, password, code, uuid) {
    try {
      // Try real login first
      const res = await loginApi(username, password, code, uuid)
      if (res.token) {
        token.value = res.token
        localStorage.setItem('admin_token', res.token)
      }
      return res
    } catch (error) {
      // 后端不可用时，仅允许默认管理员账号 mock 登录
      console.warn('Login API unavailable, using mock:', error.message)
      if (username === 'admin' && password === 'admin123') {
        const mockToken = 'mock_admin_token_' + Date.now()
        token.value = mockToken
        localStorage.setItem('admin_token', mockToken)
        const mockUser = {
          user: {
            userId: 1,
            userName: 'admin',
            nickName: '管理员',
            avatar: '',
            phonenumber: '',
            email: '',
            dept: { deptName: '管理员' }
          },
          roles: ['admin'],
          permissions: ['*:*:*']
        }
        userInfo.value = mockUser
        roles.value = mockUser.roles
        permissions.value = mockUser.permissions
        localStorage.setItem('admin_user', JSON.stringify(mockUser))
        return { code: 200, token: mockToken }
      }
      throw new Error(error.message || '用户不存在或密码错误')
    }
  }

  async function getInfo() {
    try {
      const res = await getUserInfo()
      userInfo.value = res.data || res
      roles.value = res.roles || []
      permissions.value = res.permissions || []
      localStorage.setItem('admin_user', JSON.stringify(userInfo.value))
      return res
    } catch (error) {
      console.warn('GetUserInfo API unavailable, using cached:', error.message)
      if (userInfo.value) {
        roles.value = userInfo.value.roles || ['admin']
        permissions.value = userInfo.value.permissions || ['*:*:*']
      } else {
        // Create basic mock data
        userInfo.value = {
          user: { userId: 1, userName: 'admin', nickName: '管理员' },
          roles: ['admin'],
          permissions: ['*:*:*']
        }
        roles.value = ['admin']
        permissions.value = ['*:*:*']
      }
      return userInfo.value
    }
  }

  async function logout() {
    try {
      await logoutApi()
    } catch (e) {
      console.warn('Logout API call failed:', e.message)
    } finally {
      token.value = ''
      userInfo.value = null
      roles.value = []
      permissions.value = []
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_user')
      router.push('/login')
    }
  }

  return {
    token,
    userInfo,
    roles,
    permissions,
    login,
    getInfo,
    logout
  }
})
