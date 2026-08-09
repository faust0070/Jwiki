<template>
  <aside
    :class="[
      'flex flex-col border-r border-border bg-white transition-all duration-200',
      collapsed ? 'w-16' : 'w-56'
    ]"
  >
    <div class="flex items-center h-14 px-4 border-b border-border">
      <h1 v-if="!collapsed" class="text-lg font-semibold tracking-tight">JWIKI</h1>
      <button
        v-else
        class="text-lg font-semibold tracking-tight mx-auto"
        @click="$emit('toggle')"
      >J</button>
    </div>
    <nav class="flex-1 py-4 space-y-0.5 px-2">
      <router-link
        v-for="item in menuItems"
        :key="item.path"
        :to="item.path"
        class="flex items-center gap-3 px-3 py-2 rounded-md text-sm text-muted hover:bg-gray-50 hover:text-text-primary transition-colors"
        :class="{ 'bg-gray-50 text-text-primary': isActive(item.path) }"
      >
        <component :is="item.icon" :size="18" weight="duotone" />
        <span v-if="!collapsed">{{ item.label }}</span>
      </router-link>
    </nav>
    <div class="border-t border-border p-3">
      <button
        class="flex items-center gap-3 px-3 py-2 rounded-md text-sm text-muted hover:bg-gray-50 w-full"
        @click="toggleCollapse"
      >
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
import { PhArticle, PhTreeStructure, PhUsers, PhCaretLeft, PhCaretRight } from '@phosphor-icons/vue'

const route = useRoute()
const appStore = useAppStore()
const userStore = useUserStore()

const collapsed = computed(() => appStore.sidebarCollapsed)

const allItems = [
  { path: '/admin/articles', label: 'Articles', icon: PhArticle, roles: ['EDITOR', 'ADMIN'] },
  { path: '/admin/categories', label: 'Categories', icon: PhTreeStructure, roles: ['EDITOR', 'ADMIN'] },
  { path: '/admin/users', label: 'Users', icon: PhUsers, roles: ['ADMIN'] },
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
