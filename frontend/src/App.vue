<template>
  <router-view />
</template>

<script setup>
import { useThemeStore } from '@/store/theme'
import { watch } from 'vue'

const themeStore = useThemeStore()

watch(() => themeStore.isDark, (val) => {
  document.documentElement.classList.toggle('dark', val)
}, { immediate: true })
</script>
