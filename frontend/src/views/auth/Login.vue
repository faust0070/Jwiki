<template>
  <div class="auth-page">
    <div class="auth-card">
      <h1 class="auth-title">{{ t('auth.loginTitle') }}</h1>
      <el-form ref="formRef" :model="form" :rules="rules" @submit.prevent="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" :placeholder="t('auth.username')" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" :placeholder="t('auth.password')" prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="btn-primary auth-btn" :loading="loading" @click="handleLogin">
            {{ t('auth.loginBtn') }}
          </el-button>
        </el-form-item>
      </el-form>
      <div class="auth-footer">
        {{ t('auth.noAccount') }}
        <router-link to="/register">{{ t('auth.goRegister') }}</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/store/user'

const { t } = useI18n()
const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: 'Required', trigger: 'blur' }],
  password: [{ required: true, message: 'Required', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(form)
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.auth-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--jwiki-bg-secondary);
}

.auth-card {
  width: 400px;
  padding: var(--jwiki-spacing-2xl);
  background: var(--jwiki-bg);
  border: 1px solid var(--jwiki-border);
  border-radius: var(--jwiki-radius);
}

.auth-title {
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -1px;
  margin-bottom: var(--jwiki-spacing-xl);
  color: var(--jwiki-text);
}

.auth-btn {
  width: 100%;
}

.auth-footer {
  text-align: center;
  font-size: 14px;
  color: var(--jwiki-text-secondary);
  margin-top: var(--jwiki-spacing-md);
}
</style>
