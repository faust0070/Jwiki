<template>
  <aside
    :class="[
      'flex flex-col border-r border-border dark:border-white/10 bg-white dark:bg-[#1a1a1a] transition-all duration-200',
      collapsed ? 'w-16' : 'w-56'
    ]"
  >
    <div class="flex items-center h-14 px-4 border-b border-border dark:border-white/10">
      <h1 v-if="!collapsed" class="text-lg font-semibold tracking-tight dark:text-white">{{ $t('home.title') }}</h1>
      <button v-else class="text-lg font-semibold tracking-tight dark:text-white mx-auto" @click="toggleCollapse">J</button>
    </div>
    <nav class="flex-1 py-4 space-y-0.5 px-2">
      <router-link
        v-for="item in menuItems"
        :key="item.path"
        :to="item.path"
        class="flex items-center gap-3 px-3 py-2 rounded-md text-sm text-muted dark:text-white/50 hover:bg-gray-50 dark:hover:bg-white/5 hover:text-text-primary dark:hover:text-white transition-colors"
        :class="{ 'bg-gray-50 dark:bg-white/5 text-text-primary dark:text-white': isActive(item.path) }"
      >
        <component :is="item.icon" :size="18" weight="duotone" />
        <span v-if="!collapsed">{{ item.label }}</span>
      </router-link>
    </nav>
    <div class="border-t border-border dark:border-white/10 p-3">
      <button class="flex items-center gap-3 px-3 py-2 rounded-md text-sm text-muted dark:text-white/50 hover:bg-gray-50 dark:hover:bg-white/5 w-full" @click="toggleCollapse">
        <PhCaretLeft v-if="!collapsed" :size="18" />
        <PhCaretRight v-else :size="18" class="mx-auto" />
      </button>
    </div>
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { useI18n } from 'vue-i18n'
import { PhArticle, PhTreeStructure, PhTag, PhUsers, PhCaretLeft, PhCaretRight, PhUser } from '@phosphor-icons/vue'

const route = useRoute()
const appStore = useAppStore()
const userStore = useUserStore()
const { t } = useI18n()

const collapsed = computed(() => appStore.sidebarCollapsed)

const allItems = [
  { path: '/admin/articles', label: t('article.articles'), icon: PhArticle, roles: ['EDITOR', 'ADMIN'] },
  { path: '/admin/categories', label: t('category.categories'), icon: PhTreeStructure, roles: ['EDITOR', 'ADMIN'] },
  { path: '/admin/tags', label: t('tag.tags'), icon: PhTag, roles: ['EDITOR', 'ADMIN'] },
  { path: '/admin/users', label: t('user.users'), icon: PhUsers, roles: ['ADMIN'] },
  { path: '/admin/profile', label: t('common.profile'), icon: PhUser, roles: ['READER', 'EDITOR', 'ADMIN'] },
]

const menuItems = computed(() =>
  allItems.filter(item => item.roles.includes(userStore.role))
)

function isActive(path) {
  return route.path.startsWith(path)
}

function toggleCollapse() {
  appStore.toggleSidebar()
}
</script>
