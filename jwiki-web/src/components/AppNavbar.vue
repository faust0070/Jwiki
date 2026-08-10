<template>
  <header class="flex items-center justify-between h-14 px-6 bg-white dark:bg-[#1a1a1a] border-b border-border dark:border-white/10">
    <div class="flex items-center gap-4">
      <router-link to="/" class="flex items-center gap-2 text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white transition-colors">
        <PhHouse :size="16" weight="duotone" />
        <span>{{ $t('common.home') }}</span>
      </router-link>
    </div>
    <div class="flex items-center gap-3">
      <button class="text-xs text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white transition-colors font-medium" @click="appStore.toggleLocale">
        {{ appStore.locale === 'zh-CN' ? 'EN' : '中' }}
      </button>
      <button class="text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white transition-colors" @click="appStore.toggleTheme">
        <PhSun v-if="appStore.theme === 'dark'" :size="16" />
        <PhMoon v-else :size="16" />
      </button>
      <router-link to="/admin/profile" class="flex items-center gap-2 text-sm group">
        <div class="w-6 h-6 rounded-full bg-[#111] dark:bg-white flex items-center justify-center text-white dark:text-[#111] text-[10px] font-medium">
          {{ userStore.userInfo?.nickname?.charAt(0)?.toUpperCase() || 'U' }}
        </div>
        <span class="text-muted dark:text-white/50 group-hover:text-text-primary dark:group-hover:text-white hidden sm:inline">{{ userStore.userInfo?.nickname }}</span>
      </router-link>
      <span class="tag" :class="roleTagClass">{{ userStore.role }}</span>
      <button class="text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white transition-colors" @click="handleLogout">{{ $t('common.signOut') }}</button>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import { PhHouse, PhSun, PhMoon } from '@phosphor-icons/vue'

const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

const roleTagClass = computed(() => {
  switch (userStore.role) {
    case 'ADMIN': return 'tag-published'
    case 'EDITOR': return 'tag-draft'
    default: return 'bg-gray-100 dark:bg-white/10 text-muted dark:text-white/50'
  }
})

async function handleLogout() {
  try {
    await userStore.logout()
  } catch {}
  router.replace('/login')
}
</script>
