import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')
  const userInfo = ref(null)

  const isLoggedIn = computed(() => {
    if (!token.value) return false
    try {
      const payload = JSON.parse(atob(token.value.split('.')[1]))
      return payload.exp * 1000 > Date.now()
    } catch {
      return false
    }
  })
  const role = computed(() => userInfo.value?.role || '')

  function setToken(val) {
    if (!val) return
    token.value = val
    localStorage.setItem('token', val)
  }

  function setRefreshToken(val) {
    refreshToken.value = val || ''
    if (val) localStorage.setItem('refreshToken', val)
    else localStorage.removeItem('refreshToken')
  }

  async function login(username, password) {
    const res = await authApi.login({ username, password })
    setToken(res.data.accessToken)
    setRefreshToken(res.data.refreshToken)
    return res
  }

  async function fetchUserInfo() {
    if (!token.value) return
    const res = await authApi.getInfo()
    userInfo.value = res.data
  }

  async function logout() {
    try { await authApi.logout() } catch { /* ignore */ }
    token.value = ''
    refreshToken.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
  }

  async function refresh() {
    if (!refreshToken.value) throw new Error('No refresh token')
    const res = await authApi.refresh({ refreshToken: refreshToken.value })
    setToken(res.data.accessToken)
    if (res.data.refreshToken) setRefreshToken(res.data.refreshToken)
    return res.data
  }

  return { token, refreshToken, userInfo, isLoggedIn, role, login, fetchUserInfo, logout, refresh }
})
