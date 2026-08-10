import { defineStore } from 'pinia'
import { ref } from 'vue'
import i18n from '@/locales'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const theme = ref('light')
  const locale = ref(localStorage.getItem('jwiki-locale') || 'zh-CN')

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function initTheme() {
    const saved = localStorage.getItem('jwiki-theme')
    if (saved) {
      theme.value = saved
    } else if (window.matchMedia('(prefers-color-scheme: dark)').matches) {
      theme.value = 'dark'
    }
    applyTheme()
  }

  function toggleTheme() {
    theme.value = theme.value === 'dark' ? 'light' : 'dark'
    localStorage.setItem('jwiki-theme', theme.value)
    applyTheme()
  }

  function applyTheme() {
    document.documentElement.classList.toggle('dark', theme.value === 'dark')
  }

  function setLocale(loc) {
    locale.value = loc
    localStorage.setItem('jwiki-locale', loc)
    if (i18n && i18n.global && i18n.global.locale) {
      i18n.global.locale.value = loc
    }
  }

  function toggleLocale() {
    setLocale(locale.value === 'zh-CN' ? 'en-US' : 'zh-CN')
  }

  return { sidebarCollapsed, theme, locale, toggleSidebar, initTheme, toggleTheme, setLocale, toggleLocale }
})
