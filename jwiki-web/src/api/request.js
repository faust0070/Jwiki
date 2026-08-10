import axios from 'axios'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

let isRefreshing = false
let failedQueue = []

request.interceptors.request.use(config => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
})

request.interceptors.response.use(
  response => {
    if (response.data && response.data.code && response.data.code !== 200) {
      return Promise.reject(new Error(response.data.msg || 'Request failed'))
    }
    return response.data
  },
  async error => {
    const response = error.response
    const status = response?.status
    const msg = response?.data?.msg || 'Request failed'
    const originalRequest = error.config

    if (status === 401 && originalRequest.url !== '/auth/refresh' && originalRequest.url !== '/auth/login') {
      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject })
        }).then(token => {
          originalRequest.headers.Authorization = `Bearer ${token}`
          return request(originalRequest)
        }).catch(err => Promise.reject(err))
      }

      isRefreshing = true
      try {
        const userStore = useUserStore()
        const data = await userStore.refresh()
        originalRequest.headers.Authorization = `Bearer ${data.accessToken}`
        failedQueue.forEach(({ resolve }) => resolve(data.accessToken))
        failedQueue = []
        return request(originalRequest)
      } catch (e) {
        failedQueue.forEach(({ reject }) => reject(e))
        failedQueue = []
        const userStore = useUserStore()
        userStore.logout()
        router.push('/login')
        return Promise.reject(new Error('Login expired, please sign in again'))
      } finally {
        isRefreshing = false
      }
    }

    if (status === 401) {
      const userStore = useUserStore()
      // 避免重复跳转：如果已经在跳转或当前已经是登录页，不再 push
      if (userStore.token || window.location.pathname !== '/login') {
        userStore.logout()
        router.push('/login')
      }
      return Promise.reject(new Error('Login expired, please sign in again'))
    }

    if (status === 403) {
      return Promise.reject(new Error('Permission denied'))
    }

    if (status === 404) {
      return Promise.reject(new Error('Resource not found'))
    }

    if (status === 429) {
      return Promise.reject(new Error(msg))
    }

    if (status === 413) {
      return Promise.reject(new Error('File too large (max 10MB)'))
    }

    if (status >= 500) {
      return Promise.reject(new Error('Server error, please try again later'))
    }

    return Promise.reject(new Error(msg))
  }
)

export default request
