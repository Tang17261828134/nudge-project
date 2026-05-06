import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, refreshToken } from '@/api/auth'
import { getUserProfile, updateProfile } from '@/api/user'

function safeJsonParse(str) {
  if (!str) return null
  try {
    return JSON.parse(str)
  } catch {
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(uni.getStorageSync('token') || '')
  const refreshTokenValue = ref(uni.getStorageSync('refreshToken') || '')
  const userInfo = ref(safeJsonParse(uni.getStorageSync('userInfo')))

  const username = computed(() => {
    if (userInfo.value && userInfo.value.username) {
      return userInfo.value.username
    }
    return userInfo.value?.nickname || '学习者'
  })

  const isLoggedIn = computed(() => !!token.value)

  function setToken(accessToken, refreshTokenStr) {
    token.value = accessToken
    refreshTokenValue.value = refreshTokenStr
    uni.setStorageSync('token', accessToken)
    uni.setStorageSync('refreshToken', refreshTokenStr)
  }

  function setUserInfo(info) {
    userInfo.value = info
    if (info) {
      uni.setStorageSync('userInfo', JSON.stringify(info))
    } else {
      uni.removeStorageSync('userInfo')
    }
  }

  async function checkLogin() {
    if (token.value && !userInfo.value) {
      try {
        const profile = await getUserProfile()
        setUserInfo(profile)
      } catch (err) {
        console.error('获取用户信息失败', err)
      }
    }
  }

  async function login(username, password) {
    const res = await loginApi(username, password)
    setToken(res.accessToken, res.refreshToken)
    setUserInfo({
      id: res.userId,
      username: username,
      avatarUrl: res.avatarUrl
    })
    return res
  }

  async function register(username, password) {
    const res = await registerApi(username, password)
    setToken(res.accessToken, res.refreshToken)
    setUserInfo({
      id: res.userId,
      username: username,
      avatarUrl: res.avatarUrl
    })
    return res
  }

  async function updateUserInfo(data) {
    await updateProfile(data)
    if (userInfo.value) {
      userInfo.value = { ...userInfo.value, ...data }
      setUserInfo(userInfo.value)
    }
  }

  function setUsername(newUsername) {
    if (userInfo.value) {
      userInfo.value.username = newUsername
      setUserInfo(userInfo.value)
    }
  }

  function setAvatar(url) {
    if (userInfo.value) {
      userInfo.value.avatarUrl = url
      setUserInfo(userInfo.value)
    }
  }

  async function refreshProfile() {
    if (!token.value) return
    try {
      const profile = await getUserProfile()
      setUserInfo({
        id: profile.id,
        username: profile.username,
        avatarUrl: profile.avatarUrl,
        phone: profile.phone
      })
    } catch (err) {
      console.error('刷新用户信息失败', err)
    }
  }

  function logout() {
    token.value = ''
    refreshTokenValue.value = ''
    userInfo.value = null
    uni.removeStorageSync('token')
    uni.removeStorageSync('refreshToken')
    uni.removeStorageSync('userInfo')
    uni.reLaunch({
      url: '/pages/login/index'
    })
  }

  return {
    token,
    refreshTokenValue,
    userInfo,
    username,
    isLoggedIn,
    checkLogin,
    login,
    register,
    updateUserInfo,
    setUsername,
    setAvatar,
    refreshProfile,
    logout,
    setToken,
    setUserInfo
  }
})
