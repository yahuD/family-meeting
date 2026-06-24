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
    const res = await loginApi(username, password, code, uuid)
    if (res.token) {
      token.value = res.token
      localStorage.setItem('admin_token', res.token)
    }
    return res
  }

  async function getInfo() {
    const res = await getUserInfo()
    userInfo.value = res.data || res
    roles.value = res.roles || []
    permissions.value = res.permissions || []
    localStorage.setItem('admin_user', JSON.stringify(userInfo.value))
    return res
  }

  async function logout() {
    try {
      await logoutApi()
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
