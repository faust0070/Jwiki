import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as apiLogin, register as apiRegister, refreshToken as apiRefresh } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const refreshTokenVal = ref(localStorage.getItem('refreshToken') || '')
  const userId = ref(Number(localStorage.getItem('userId')) || null)
  const username = ref(localStorage.getItem('username') || '')
  const nickname = ref(localStorage.getItem('nickname') || '')
  const avatar = ref(localStorage.getItem('avatar') || '')
  const role = ref(localStorage.getItem('role') || '')

  const isAdmin = computed(() => role.value === 'ADMIN')
  const isEditor = computed(() => role.value === 'EDITOR' || role.value === 'ADMIN')

  function setUserData(data) {
    token.value = data.accessToken
    refreshTokenVal.value = data.refreshToken
    userId.value = data.userId
    username.value = data.username
    nickname.value = data.nickname || data.username
    avatar.value = data.avatar || ''
    role.value = data.role
    localStorage.setItem('token', data.accessToken)
    localStorage.setItem('refreshToken', data.refreshToken)
    localStorage.setItem('userId', data.userId)
    localStorage.setItem('username', data.username)
    localStorage.setItem('nickname', data.nickname || data.username)
    localStorage.setItem('avatar', data.avatar || '')
    localStorage.setItem('role', data.role)
  }

  async function login(credentials) {
    const res = await apiLogin(credentials)
    setUserData(res.data)
  }

  async function register(data) {
    await apiRegister(data)
  }

  async function refresh() {
    const res = await apiRefresh(refreshTokenVal.value)
    setUserData(res.data)
  }

  function logout() {
    token.value = ''
    refreshTokenVal.value = ''
    userId.value = null
    username.value = ''
    nickname.value = ''
    avatar.value = ''
    role.value = ''
    localStorage.clear()
  }

  function updateProfile(data) {
    if (data.nickname) {
      nickname.value = data.nickname
      localStorage.setItem('nickname', data.nickname)
    }
    if (data.avatar) {
      avatar.value = data.avatar
      localStorage.setItem('avatar', data.avatar)
    }
  }

  return {
    token, refreshTokenVal, userId, username, nickname, avatar, role,
    isAdmin, isEditor,
    login, register, refresh, logout, updateProfile
  }
})
