<template>
  <header class="flex items-center justify-between h-14 px-6 bg-white border-b border-border">
    <div class="flex items-center gap-3">
      <router-link to="/" class="flex items-center gap-2 text-sm text-muted hover:text-text-primary transition-colors">
        <PhHouse :size="16" weight="duotone" />
        <span>Home</span>
      </router-link>
    </div>
    <div class="flex items-center gap-3">
      <span class="text-sm text-muted">{{ userStore.userInfo?.nickname }}</span>
      <span class="tag" :class="roleTagClass">{{ userStore.role }}</span>
      <button
        class="text-sm text-muted hover:text-text-primary transition-colors"
        @click="handleLogout"
      >Sign out</button>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { PhHouse } from '@phosphor-icons/vue'

const router = useRouter()
const userStore = useUserStore()

const roleTagClass = computed(() => {
  switch (userStore.role) {
    case 'ADMIN': return 'tag-published'
    case 'EDITOR': return 'tag-draft'
    default: return 'bg-gray-100 text-muted'
  }
})

function handleLogout() {
  userStore.logout()
  router.push('/')
}
</script>
