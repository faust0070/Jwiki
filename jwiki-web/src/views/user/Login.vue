<template>
  <div class="min-h-screen flex items-center justify-center bg-canvas px-4">
    <div class="w-full max-w-sm">
      <div class="mb-8 text-center">
        <h1 class="text-2xl font-semibold tracking-tight mb-1">Sign in</h1>
        <p class="text-sm text-muted">Welcome back to JWIKI</p>
      </div>
      <div class="bg-white border border-border rounded-lg p-6">
        <form @submit.prevent="handleLogin">
          <div class="mb-4">
            <label class="label">Username</label>
            <input v-model="form.username" class="input-field" placeholder="Username" />
          </div>
          <div class="mb-6">
            <label class="label">Password</label>
            <input
              v-model="form.password"
              type="password"
              class="input-field"
              placeholder="Password"
            />
          </div>
          <p v-if="error" class="text-sm text-red-600 mb-4">{{ error }}</p>
          <button type="submit" class="btn-primary w-full" :disabled="loading">
            {{ loading ? 'Signing in...' : 'Sign in' }}
          </button>
        </form>
      </div>
      <p class="text-sm text-center text-muted mt-6">
        No account? <router-link to="/register" class="text-text-primary underline underline-offset-2">Sign up</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const form = ref({ username: '', password: '' })
const error = ref('')
const loading = ref(false)

async function handleLogin() {
  error.value = ''
  if (!form.value.username || !form.value.password) {
    error.value = 'Please fill in all fields'
    return
  }
  loading.value = true
  try {
    await userStore.login(form.value.username, form.value.password)
    await userStore.fetchUserInfo()
    router.push('/')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>
