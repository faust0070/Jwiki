<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="sidebar-header">
        <h1 class="logo">Jwiki</h1>
      </div>
      <nav class="sidebar-nav">
        <router-link to="/" class="nav-item" exact-active-class="active">
          <el-icon><Odometer /></el-icon>
          <span>{{ t('nav.dashboard') }}</span>
        </router-link>
        <router-link to="/articles" class="nav-item" active-class="active">
          <el-icon><Document /></el-icon>
          <span>{{ t('nav.articles') }}</span>
        </router-link>
        <router-link v-if="userStore.isEditor" to="/categories" class="nav-item" active-class="active">
          <el-icon><Folder /></el-icon>
          <span>{{ t('nav.categories') }}</span>
        </router-link>
        <router-link v-if="userStore.isEditor" to="/tags" class="nav-item" active-class="active">
          <el-icon><PriceTag /></el-icon>
          <span>{{ t('nav.tags') }}</span>
        </router-link>
        <router-link v-if="userStore.isAdmin" to="/users" class="nav-item" active-class="active">
          <el-icon><User /></el-icon>
          <span>{{ t('nav.users') }}</span>
        </router-link>
        <router-link v-if="userStore.isEditor" to="/attachments" class="nav-item" active-class="active">
          <el-icon><Paperclip /></el-icon>
          <span>{{ t('nav.attachments') }}</span>
        </router-link>
        <router-link v-if="userStore.isAdmin" to="/editor-applications" class="nav-item" active-class="active">
          <el-icon><Stamp /></el-icon>
          <span>{{ t('nav.editorApplications') }}</span>
        </router-link>
        <router-link v-if="userStore.role === 'USER'" to="/apply-editor" class="nav-item" active-class="active">
          <el-icon><Edit /></el-icon>
          <span>{{ t('nav.applyEditor') }}</span>
        </router-link>
      </nav>
    </aside>

    <div class="main-area">
      <header class="navbar">
        <div class="navbar-left">
          <el-input
            v-model="searchQuery"
            :placeholder="t('common.search')"
            prefix-icon="Search"
            class="search-input"
            @keyup.enter="handleSearch"
          />
        </div>
        <div class="navbar-right">
          <el-button :icon="themeStore.isDark ? 'Sunny' : 'Moon'" text @click="themeStore.toggle()" />
          <el-dropdown @command="handleLocale">
            <el-button text>
              {{ localeStore.locale === 'zh-CN' ? '中文' : 'EN' }}
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="zh-CN">中文</el-dropdown-item>
                <el-dropdown-item command="en-US">English</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-dropdown @command="handleUserMenu">
            <div class="user-info">
              <el-avatar :size="28" :src="userStore.avatar || undefined">
                {{ userStore.nickname?.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ userStore.nickname }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon> {{ t('nav.profile') }}
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon> {{ t('nav.logout') }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/store/user'
import { useThemeStore } from '@/store/theme'
import { useLocaleStore } from '@/store/locale'

const { t } = useI18n()
const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()
const localeStore = useLocaleStore()
const searchQuery = ref('')

function handleSearch() {
  if (searchQuery.value.trim()) {
    router.push({ name: 'Search', query: { q: searchQuery.value.trim() } })
  }
}

function handleLocale(val) {
  localeStore.setLocale(val)
}

function handleUserMenu(cmd) {
  if (cmd === 'profile') {
    router.push({ name: 'Profile' })
  } else if (cmd === 'logout') {
    userStore.logout()
    router.push({ name: 'Login' })
  }
}
</script>

<style scoped lang="scss">
.layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: var(--jwiki-sidebar-width);
  background: var(--jwiki-bg-secondary);
  border-right: 1px solid var(--jwiki-border);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.sidebar-header {
  height: var(--jwiki-navbar-height);
  display: flex;
  align-items: center;
  padding: 0 var(--jwiki-spacing-lg);
  border-bottom: 1px solid var(--jwiki-border);
}

.logo {
  font-size: 20px;
  font-weight: 800;
  letter-spacing: -1px;
  color: var(--jwiki-text);
}

.sidebar-nav {
  padding: var(--jwiki-spacing-md) 0;
  flex: 1;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: var(--jwiki-spacing-sm);
  padding: 10px var(--jwiki-spacing-lg);
  color: var(--jwiki-text-secondary);
  font-size: 14px;
  font-weight: 500;
  transition: all 0.15s;
  border-left: 3px solid transparent;

  &:hover {
    color: var(--jwiki-text);
    background: var(--jwiki-bg-tertiary);
  }

  &.active {
    color: var(--jwiki-text);
    background: var(--jwiki-bg);
    border-left-color: var(--jwiki-primary);
  }
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.navbar {
  height: var(--jwiki-navbar-height);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--jwiki-spacing-lg);
  border-bottom: 1px solid var(--jwiki-border);
  background: var(--jwiki-bg);
  flex-shrink: 0;
}

.navbar-left {
  flex: 1;
  max-width: 400px;
}

.search-input {
  width: 100%;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: var(--jwiki-spacing-sm);
}

.user-info {
  display: flex;
  align-items: center;
  gap: var(--jwiki-spacing-sm);
  cursor: pointer;
  padding: var(--jwiki-spacing-xs) var(--jwiki-spacing-sm);
  border-radius: var(--jwiki-radius);

  &:hover {
    background: var(--jwiki-bg-secondary);
  }
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--jwiki-text);
}

.content {
  flex: 1;
  overflow-y: auto;
  background: var(--jwiki-bg-secondary);
}
</style>
