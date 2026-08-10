<template>
  <div :class="{ dark: isDark }">
    <div class="min-h-screen bg-canvas dark:bg-[#0f0f0f] text-text-primary dark:text-white/85 transition-colors duration-300">
      <router-view v-slot="{ Component, route }">
        <transition name="page" mode="out-in">
          <component :is="Component" :key="route.fullPath" />
        </transition>
      </router-view>
      <AppToast />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useAppStore } from '@/stores/app'
import AppToast from '@/components/AppToast.vue'

const appStore = useAppStore()
const isDark = computed(() => appStore.theme === 'dark')

onMounted(() => {
  appStore.initTheme()
})
</script>

<style>
.page-enter-active,
.page-leave-active {
  transition: opacity 0.15s ease;
}
.page-enter-from,
.page-leave-to {
  opacity: 0;
}
</style>
