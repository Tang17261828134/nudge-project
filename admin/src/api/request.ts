import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api/v1/admin',
  timeout: 60000
})

let isRefreshing = false
let pendingRequests: Array<(token: string) => void> = []

request.interceptors.request.use(config => {
  const token = localStorage.getItem('admin_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  response => {
    const data = response.data
    if (data.code === 0) {
      return data.data
    }
    ElMessage.error(data.message || '请求失败')
    return Promise.reject(new Error(data.message))
  },
  async error => {
    const originalRequest = error.config

    if (error.response?.status === 401 && !originalRequest._retry) {
      const storedRefreshToken = localStorage.getItem('admin_refresh_token')

      if (storedRefreshToken) {
        originalRequest._retry = true

        if (!isRefreshing) {
          isRefreshing = true
          try {
            const res = await axios.post('/api/v1/admin/auth/token/refresh', { refreshToken: storedRefreshToken })
            if (res.data?.code === 0) {
              const newToken = res.data.data.accessToken
              localStorage.setItem('admin_token', newToken)
              pendingRequests.forEach(cb => cb(newToken))
              pendingRequests = []
              isRefreshing = false
              originalRequest.headers.Authorization = `Bearer ${newToken}`
              return request(originalRequest)
            }
          } catch {
            // refresh failed, fall through to logout
          }
          isRefreshing = false
        } else {
          return new Promise(resolve => {
            pendingRequests.push((newToken: string) => {
              originalRequest.headers.Authorization = `Bearer ${newToken}`
              resolve(request(originalRequest))
            })
          })
        }
      }

      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_refresh_token')
      localStorage.removeItem('admin_info')
      localStorage.removeItem('admin_user_type')
      router.push({ name: 'Login' })
      ElMessage.warning('登录已过期，请重新登录')
      return Promise.reject(error)
    }

    if (error.response?.status === 403) {
      ElMessage.error('无权限访问')
    } else if (!error.config?._retry) {
      ElMessage.error('网络异常')
    }
    return Promise.reject(error)
  }
)

export default request
