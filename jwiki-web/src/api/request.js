import axios from 'axios'
import { useUserStore } from '@/stores/user'
import router from '@/router'

let notifyStore = null
function getNotify() {
  if (!notifyStore) {
    try {
      const { useNotifyStore } = require('@/stores/notification')
      notifyStore = useNotifyStore
    } catch { notifyStore = null }
  }
  return notifyStore
}

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

request.interceptors.request.use(config => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
})

request.interceptors.response.use(
  response => response.data,
  error => {
    const response = error.response
    const status = response?.status
    const msg = response?.data?.msg || 'Request failed'

    if (status === 401) {
      const userStore = useUserStore()
      userStore.logout()
      router.push('/login')
      return Promise.reject(new Error('Login expired, please sign in again'))
    }

    if (status === 403) {
      return Promise.reject(new Error('Permission denied'))
    }

    if (status === 404) {
      return Promise.reject(new Error('Resource not found'))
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
