<template>
  <div class="min-h-screen flex items-center justify-center bg-canvas dark:bg-[#0f0f0f] px-4 transition-colors">
    <div class="w-full max-w-sm">
      <div class="flex justify-end mb-4">
        <button class="text-xs text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white transition-colors font-medium" @click="appStore.toggleLocale">
          {{ appStore.locale === 'zh-CN' ? 'EN' : '中' }}
        </button>
      </div>
      <div class="mb-8 text-center">
        <h1 class="text-2xl font-semibold tracking-tight mb-1 dark:text-white">{{ $t('auth.signInTitle') }}</h1>
        <p class="text-sm text-muted dark:text-white/50">{{ $t('auth.signInSubtitle') }}</p>
      </div>
      <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-6">
        <form @submit.prevent="handleLogin">
          <div class="mb-4">
            <label class="label">{{ $t('auth.username') }}</label>
            <input v-model="form.username" class="input-field" :placeholder="$t('auth.username')" />
          </div>
          <div class="mb-6">
            <label class="label">{{ $t('auth.password') }}</label>
            <input v-model="form.password" type="password" class="input-field" :placeholder="$t('auth.password')" />
          </div>
          <p v-if="error" class="text-sm text-red-600 dark:text-red-400 mb-4">{{ error }}</p>
          <button type="submit" class="btn-primary w-full" :disabled="loading">
            {{ loading ? $t('auth.signingIn') : $t('auth.signInBtn') }}
          </button>
        </form>
      </div>
      <p class="text-sm text-center text-muted dark:text-white/50 mt-6">
        {{ $t('auth.noAccount') }} <router-link to="/register" class="text-text-primary dark:text-white underline underline-offset-2">{{ $t('common.signUp') }}</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const appStore = useAppStore()

const form = ref({ username: '', password: '' })
const error = ref('')
const loading = ref(false)

async function handleLogin() {
  error.value = ''
  if (!form.value.username || !form.value.password) { error.value = 'Please fill in all fields'; return }
  loading.value = true
  try {
    await userStore.login(form.value.username, form.value.password)
    try {
      await userStore.fetchUserInfo()
    } catch {
      userStore.logout()
      error.value = 'Failed to load user info, please try again'
      return
    }
    // 忽略 /admin/profile 的重定向，登录后默认跳首页
    const redirect = route.query.redirect
    const finalRedirect = (redirect && redirect !== '/admin/profile') ? redirect : '/'
    router.push(finalRedirect)
  } catch (e) { error.value = e.message } finally { loading.value = false }
}
</script>
