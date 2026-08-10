<template>
  <div class="max-w-lg mx-auto">
    <h2 class="text-2xl font-semibold tracking-tight dark:text-white mb-8">{{ $t('profile.title') }}</h2>

    <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-6 mb-6">
      <h3 class="text-base font-semibold dark:text-white mb-4">{{ $t('profile.personalInfo') }}</h3>
      <div class="mb-4">
        <label class="label">{{ $t('user.username') }}</label>
        <input :value="userStore.userInfo?.username" class="input-field" disabled />
      </div>
      <div class="mb-4">
        <label class="label">{{ $t('user.nickname') }}</label>
        <input v-model="profile.nickname" class="input-field" />
      </div>
      <div class="mb-4">
        <label class="label">{{ $t('auth.email') }}</label>
        <input v-model="profile.email" class="input-field" type="email" />
      </div>
      <p v-if="profileMsg" class="text-sm mb-4" :class="profileSuccess ? 'text-[#346538] dark:text-[#5FD96A]' : 'text-red-600 dark:text-red-400'">{{ profileMsg }}</p>
      <button class="btn-primary" :disabled="profileSaving" @click="handleUpdateProfile">{{ profileSaving ? $t('common.saving') : $t('common.save') }}</button>
    </div>

    <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-6">
      <h3 class="text-base font-semibold dark:text-white mb-4">{{ $t('profile.changePassword') }}</h3>
      <div class="mb-4"><label class="label">{{ $t('profile.currentPassword') }}</label><input v-model="pwd.oldPassword" type="password" class="input-field" /></div>
      <div class="mb-4"><label class="label">{{ $t('profile.newPassword') }}</label><input v-model="pwd.newPassword" type="password" class="input-field" /></div>
      <div class="mb-4"><label class="label">{{ $t('profile.confirmPassword') }}</label><input v-model="pwd.confirmPassword" type="password" class="input-field" /></div>
      <p v-if="pwdMsg" class="text-sm mb-4" :class="pwdSuccess ? 'text-[#346538] dark:text-[#5FD96A]' : 'text-red-600 dark:text-red-400'">{{ pwdMsg }}</p>
      <button class="btn-primary" :disabled="pwdSaving" @click="handleChangePassword">{{ pwdSaving ? $t('profile.changing') : $t('profile.changePassword') }}</button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/api/auth'
import { useNotifyStore } from '@/stores/notification'

const notify = useNotifyStore()

const userStore = useUserStore()

const profile = ref({ nickname: userStore.userInfo?.nickname || '', email: userStore.userInfo?.email || '' })
const profileSaving = ref(false)
const profileMsg = ref('')
const profileSuccess = ref(false)

const pwd = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdSaving = ref(false)
const pwdMsg = ref('')
const pwdSuccess = ref(false)

async function handleUpdateProfile() { profileMsg.value = ''; profileSaving.value = true; try { await authApi.updateProfile(profile.value); await userStore.fetchUserInfo(); profileSuccess.value = true; profileMsg.value = 'Profile updated' } catch (e) { profileSuccess.value = false; profileMsg.value = e.message; notify.error(e.message) } finally { profileSaving.value = false } }

async function handleChangePassword() { pwdMsg.value = ''; if (!pwd.value.oldPassword || !pwd.value.newPassword) { pwdMsg.value = 'All fields are required'; pwdSuccess.value = false; return }; if (pwd.value.newPassword !== pwd.value.confirmPassword) { pwdMsg.value = 'Passwords do not match'; pwdSuccess.value = false; return }; if (pwd.value.newPassword.length < 6) { pwdMsg.value = 'Password must be at least 6 characters'; pwdSuccess.value = false; return }; pwdSaving.value = true; try { await authApi.changePassword({ oldPassword: pwd.value.oldPassword, newPassword: pwd.value.newPassword }); pwdSuccess.value = true; pwdMsg.value = 'Password changed'; pwd.value = { oldPassword: '', newPassword: '', confirmPassword: '' } } catch (e) { pwdSuccess.value = false; pwdMsg.value = e.message; notify.error(e.message) } finally { pwdSaving.value = false } }
</script>
