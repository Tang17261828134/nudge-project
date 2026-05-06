import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authApi } from '../api'
import type { AdminInfo, LoginResponse } from '../types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const refreshToken = ref(localStorage.getItem('admin_refresh_token') || '')
  const adminInfo = ref<AdminInfo>(JSON.parse(localStorage.getItem('admin_info') || '{}'))
  const userType = ref<number>(Number(localStorage.getItem('admin_user_type') || '0'))

  async function login(username: string, password: string) {
    const res = await authApi.login(username, password) as LoginResponse

    token.value = res.accessToken
    refreshToken.value = res.refreshToken
    localStorage.setItem('admin_token', res.accessToken)
    localStorage.setItem('admin_refresh_token', res.refreshToken)

    adminInfo.value = { id: res.userId, username: res.username, avatarUrl: res.avatarUrl || '' }
    localStorage.setItem('admin_info', JSON.stringify(adminInfo.value))

    userType.value = res.userType || 0
    localStorage.setItem('admin_user_type', String(res.userType || 0))
  }

  function isSuperAdmin(): boolean {
    return userType.value === 2
  }

  function logout() {
    token.value = ''
    refreshToken.value = ''
    adminInfo.value = {} as AdminInfo
    userType.value = 0
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_refresh_token')
    localStorage.removeItem('admin_info')
    localStorage.removeItem('admin_user_type')
  }

  return { token, refreshToken, adminInfo, userType, login, isSuperAdmin, logout }
})
