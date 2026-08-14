<template>
  <div class="auth-page">
    <div class="auth-card">
      <h1 class="auth-title">{{ t('auth.registerTitle') }}</h1>
      <el-form ref="formRef" :model="form" :rules="rules" @submit.prevent="handleRegister">
        <el-form-item prop="username">
          <el-input v-model="form.username" :placeholder="t('auth.username')" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" :placeholder="t('auth.password')" prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input v-model="form.nickname" :placeholder="t('auth.nickname')" prefix-icon="UserFilled" size="large" />
        </el-form-item>
        <el-form-item prop="email">
          <el-input v-model="form.email" :placeholder="t('auth.email')" prefix-icon="Message" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="btn-primary auth-btn" :loading="loading" @click="handleRegister">
            {{ t('auth.registerBtn') }}
          </el-button>
        </el-form-item>
      </el-form>
      <div class="auth-footer">
        {{ t('auth.hasAccount') }}
        <router-link to="/login">{{ t('auth.goLogin') }}</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '', nickname: '', email: '' })
const rules = {
  username: [{ required: true, message: 'Required', trigger: 'blur' }, { min: 3, message: 'Min 3 characters', trigger: 'blur' }],
  password: [{ required: true, message: 'Required', trigger: 'blur' }, { min: 6, message: 'Min 6 characters', trigger: 'blur' }]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.register(form)
    ElMessage.success(t('common.success'))
    router.push('/login')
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
