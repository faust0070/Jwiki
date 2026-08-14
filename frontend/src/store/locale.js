import { defineStore } from 'pinia'
import { ref } from 'vue'
import i18n from '@/i18n'

export const useLocaleStore = defineStore('locale', () => {
  const locale = ref(localStorage.getItem('locale') || 'zh-CN')

  function setLocale(val) {
    locale.value = val
    i18n.global.locale.value = val
    localStorage.setItem('locale', val)
  }

  return { locale, setLocale }
})
