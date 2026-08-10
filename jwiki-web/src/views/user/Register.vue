<template>
  <div class="min-h-screen flex items-center justify-center bg-canvas dark:bg-[#0f0f0f] px-4 transition-colors">
    <div class="w-full max-w-sm">
      <div class="flex justify-end mb-4">
        <button class="text-xs text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white transition-colors font-medium" @click="appStore.toggleLocale">
          {{ appStore.locale === 'zh-CN' ? 'EN' : '中' }}
        </button>
      </div>
      <div class="mb-8 text-center">
        <h1 class="text-2xl font-semibold tracking-tight mb-1 dark:text-white">{{ $t('auth.signUpTitle') }}</h1>
        <p class="text-sm text-muted dark:text-white/50">{{ $t('auth.signUpSubtitle') }}</p>
      </div>
      <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-6">
        <form @submit.prevent="handleRegister">
          <div class="mb-4">
            <label class="label">{{ $t('auth.username') }}</label>
            <input v-model="form.username" class="input-field" :placeholder="$t('auth.username')" />
          </div>
          <div class="mb-4">
            <label class="label">{{ $t('auth.password') }}</label>
            <input v-model="form.password" type="password" class="input-field" :placeholder="$t('auth.password')" />
          </div>
          <div class="mb-4">
            <label class="label">{{ $t('auth.nickname') }}</label>
            <input v-model="form.nickname" class="input-field" :placeholder="$t('auth.nicknameOptional')" />
          </div>
          <div class="mb-6">
            <label class="label">{{ $t('auth.email') }}</label>
            <input v-model="form.email" class="input-field" type="email" :placeholder="$t('auth.emailOptional')" />
          </div>
          <p v-if="error" class="text-sm text-red-600 dark:text-red-400 mb-4">{{ error }}</p>
          <button type="submit" class="btn-primary w-full" :disabled="loading">
            {{ loading ? $t('auth.creating') : $t('auth.signUpBtn') }}
          </button>
        </form>
      </div>
      <p class="text-sm text-center text-muted dark:text-white/50 mt-6">
        {{ $t('auth.hasAccount') }} <router-link to="/login" class="text-text-primary dark:text-white underline underline-offset-2">{{ $t('common.signIn') }}</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '@/api/auth'
import { useAppStore } from '@/stores/app'

const router = useRouter()
const appStore = useAppStore()

const form = ref({ username: '', password: '', nickname: '', email: '' })
const error = ref('')
const loading = ref(false)

async function handleRegister() {
  error.value = ''
  if (!form.value.username || !form.value.password) { error.value = 'Username and password are required'; return }
  loading.value = true
  try { await authApi.register(form.value); router.push('/login') } catch (e) { error.value = e.message } finally { loading.value = false }
}
</script>
