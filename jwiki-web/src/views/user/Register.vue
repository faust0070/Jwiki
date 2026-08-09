<template>
  <div class="min-h-screen flex items-center justify-center bg-canvas px-4">
    <div class="w-full max-w-sm">
      <div class="mb-8 text-center">
        <h1 class="text-2xl font-semibold tracking-tight mb-1">Sign up</h1>
        <p class="text-sm text-muted">Create your JWIKI account</p>
      </div>
      <div class="bg-white border border-border rounded-lg p-6">
        <form @submit.prevent="handleRegister">
          <div class="mb-4">
            <label class="label">Username</label>
            <input v-model="form.username" class="input-field" placeholder="Username" />
          </div>
          <div class="mb-4">
            <label class="label">Password</label>
            <input v-model="form.password" type="password" class="input-field" placeholder="Password" />
          </div>
          <div class="mb-4">
            <label class="label">Nickname</label>
            <input v-model="form.nickname" class="input-field" placeholder="Optional" />
          </div>
          <div class="mb-6">
            <label class="label">Email</label>
            <input v-model="form.email" class="input-field" type="email" placeholder="Optional" />
          </div>
          <p v-if="error" class="text-sm text-red-600 mb-4">{{ error }}</p>
          <button type="submit" class="btn-primary w-full" :disabled="loading">
            {{ loading ? 'Creating...' : 'Sign up' }}
          </button>
        </form>
      </div>
      <p class="text-sm text-center text-muted mt-6">
        Already have an account? <router-link to="/login" class="text-text-primary underline underline-offset-2">Sign in</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '@/api/auth'

const router = useRouter()

const form = ref({ username: '', password: '', nickname: '', email: '' })
const error = ref('')
const loading = ref(false)

async function handleRegister() {
  error.value = ''
  if (!form.value.username || !form.value.password) {
    error.value = 'Username and password are required'
    return
  }
  loading.value = true
  try {
    await authApi.register(form.value)
    router.push('/login')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>
