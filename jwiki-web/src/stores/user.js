import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  const role = computed(() => userInfo.value?.role || '')

  function setToken(val) {
    token.value = val
    localStorage.setItem('token', val)
  }

  async function login(username, password) {
    const res = await authApi.login({ username, password })
    setToken(res.data)
    return res
  }

  async function fetchUserInfo() {
    if (!token.value) return
    const res = await authApi.getInfo()
    userInfo.value = res.data
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  return { token, userInfo, isLoggedIn, role, login, fetchUserInfo, logout }
})
