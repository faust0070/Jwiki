<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ t('profile.title') }}</h1>
    </div>

    <div class="profile-grid">
      <div class="card profile-info">
        <h3 class="card-title">{{ t('profile.updateProfile') }}</h3>
        <el-form :model="profileForm" label-position="top">
          <el-form-item :label="t('user.nickname')">
            <el-input v-model="profileForm.nickname" />
          </el-form-item>
          <el-form-item :label="t('user.email')">
            <el-input v-model="profileForm.email" />
          </el-form-item>
          <el-form-item :label="t('profile.avatar')">
            <el-input v-model="profileForm.avatar" placeholder="URL" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="btn-primary" :loading="savingProfile" @click="handleSaveProfile">
              {{ t('common.save') }}
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="card password-info">
        <h3 class="card-title">{{ t('profile.changePassword') }}</h3>
        <el-form :model="passwordForm" label-position="top">
          <el-form-item :label="t('profile.oldPassword')">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item :label="t('profile.newPassword')">
            <el-input v-model="passwordForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="btn-primary" :loading="savingPassword" @click="handleSavePassword">
              {{ t('common.save') }}
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/store/user'
import { getCurrentUser, updateProfile } from '@/api/user'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const userStore = useUserStore()
const savingProfile = ref(false)
const savingPassword = ref(false)

const profileForm = reactive({ nickname: '', email: '', avatar: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '' })

onMounted(async () => {
  const res = await getCurrentUser()
  const u = res.data
  profileForm.nickname = u.nickname || ''
  profileForm.email = u.email || ''
  profileForm.avatar = u.avatar || ''
})

async function handleSaveProfile() {
  savingProfile.value = true
  try {
    await updateProfile({ nickname: profileForm.nickname, email: profileForm.email, avatar: profileForm.avatar })
    userStore.updateProfile(profileForm)
    ElMessage.success(t('common.success'))
  } finally {
    savingProfile.value = false
  }
}

async function handleSavePassword() {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.warning('Password is required')
    return
  }
  savingPassword.value = true
  try {
    await updateProfile({ oldPassword: passwordForm.oldPassword, newPassword: passwordForm.newPassword })
    ElMessage.success(t('common.success'))
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
  } finally {
    savingPassword.value = false
  }
}
</script>

<style scoped lang="scss">
.profile-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--jwiki-spacing-lg);
}

.card-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: var(--jwiki-spacing-lg);
  letter-spacing: -0.3px;
}
</style>
