// 开发环境使用本地后端，实际部署时需替换为正式服务器地址
const BASE_URL = uni.getStorageSync('apiBaseUrl') || 'http://localhost:8080/api/v1'

function request(options) {
  const { silent = false, ...rest } = options
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')

    uni.request({
      url: BASE_URL + rest.url,
      method: rest.method || 'GET',
      data: rest.data || {},
      header: {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {})
      },
      success: (res) => {
        if (res.statusCode === 200) {
          const data = res.data
          if (data.code === 0) {
            resolve(data.data)
          } else {
            if (!silent) {
              uni.showToast({ title: data.message || '请求失败', icon: 'none' })
            }
            reject(data)
          }
        } else if (res.statusCode === 401) {
          uni.removeStorageSync('token')
          uni.removeStorageSync('refreshToken')
          uni.removeStorageSync('userInfo')
          uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          setTimeout(() => { uni.reLaunch({ url: '/pages/login/index' }) }, 1500)
          reject(res)
        } else {
          if (!silent) {
            uni.showToast({ title: '网络请求失败', icon: 'none' })
          }
          reject(res)
        }
      },
      fail: (err) => {
        if (!silent) {
          uni.showToast({ title: '网络连接失败，请检查后端服务是否启动', icon: 'none' })
        }
        reject(err)
      }
    })
  })
}

export function get(url, data, silent = false) {
  return request({ url, method: 'GET', data, silent })
}

export function post(url, data, silent = false) {
  return request({ url, method: 'POST', data, silent })
}

export function put(url, data, silent = false) {
  return request({ url, method: 'PUT', data, silent })
}

export function del(url, data, silent = false) {
  return request({ url, method: 'DELETE', data, silent })
}

export default {
  get,
  post,
  put,
  delete: del
}
