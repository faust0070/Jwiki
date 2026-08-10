<template>
  <div>
    <h2 class="text-2xl font-semibold tracking-tight dark:text-white mb-6">{{ $t('user.users') }}</h2>

    <div class="mb-6 w-64">
      <div class="relative">
        <PhMagnifyingGlass :size="16" class="absolute left-3 top-1/2 -translate-y-1/2 text-muted dark:text-white/40" />
        <input v-model="keyword" class="input-field pl-9" :placeholder="$t('common.search')" @keyup.enter="search" />
      </div>
    </div>

    <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg overflow-hidden">
      <table class="w-full">
        <thead>
          <tr class="border-b border-border dark:border-white/10">
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('user.username') }}</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('user.nickname') }}</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('user.role') }}</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('user.status') }}</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('user.created') }}</th>
            <th class="text-right text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('user.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id" class="border-b border-border dark:border-white/5 last:border-0 hover:bg-gray-50 dark:hover:bg-white/5 transition-colors">
            <td class="px-5 py-3 text-sm font-medium dark:text-white">{{ user.username }}</td>
            <td class="px-5 py-3 text-sm text-muted dark:text-white/50">{{ user.nickname || '-' }}</td>
            <td class="px-5 py-3"><span class="tag" :class="user.role === 'ADMIN' ? 'tag-published' : user.role === 'EDITOR' ? 'tag-draft' : 'bg-gray-100 dark:bg-white/10 text-muted dark:text-white/50'">{{ $t('user.' + user.role.toLowerCase()) }}</span></td>
            <td class="px-5 py-3"><span class="text-sm" :class="user.status === 1 ? 'text-[#346538] dark:text-[#5FD96A]' : 'text-red-600 dark:text-red-400'">{{ user.status === 1 ? $t('user.active') : $t('user.disabled') }}</span></td>
            <td class="px-5 py-3 text-sm text-muted dark:text-white/50">{{ formatDate(user.createTime) }}</td>
            <td class="px-5 py-3 text-right">
              <div class="flex items-center justify-end gap-2">
                <button class="text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white" @click="openEdit(user)">{{ $t('user.edit') }}</button>
                <button class="text-sm hover:text-text-primary dark:hover:text-white" :class="user.status === 1 ? 'text-muted dark:text-white/50' : 'text-[#346538] dark:text-[#5FD96A]'" @click="handleToggleStatus(user)">{{ user.status === 1 ? $t('user.disable') : $t('user.enable') }}</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="total > pageSize" class="flex justify-center mt-8">
      <div class="flex items-center gap-2">
        <button :disabled="pageNum <= 1" class="btn-secondary text-xs px-3 py-1.5" @click="changePage(pageNum - 1)">{{ $t('common.prev') }}</button>
        <span class="text-sm text-muted dark:text-white/50 px-2">{{ pageNum }} / {{ Math.ceil(total / pageSize) }}</span>
        <button :disabled="pageNum >= Math.ceil(total / pageSize)" class="btn-secondary text-xs px-3 py-1.5" @click="changePage(pageNum + 1)">{{ $t('common.next') }}</button>
      </div>
    </div>

    <div v-if="showModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/20 dark:bg-black/50" @click.self="closeModal">
      <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-6 w-full max-w-sm">
        <h3 class="text-lg font-semibold mb-4 dark:text-white">{{ $t('user.editUser') }}</h3>
        <div class="mb-4"><label class="label">{{ $t('user.nickname') }}</label><input v-model="editForm.nickname" class="input-field" /></div>
        <div class="mb-4"><label class="label">{{ $t('auth.email') }}</label><input v-model="editForm.email" class="input-field" /></div>
        <div class="mb-6"><label class="label">{{ $t('user.role') }}</label>
          <select v-model="editForm.role" class="input-field">
            <option value="READER">{{ $t('user.reader') }}</option><option value="EDITOR">{{ $t('user.editor') }}</option><option value="ADMIN">{{ $t('user.admin') }}</option>
          </select>
        </div>
        <div class="flex items-center gap-3 justify-end">
          <button class="btn-secondary" @click="closeModal">{{ $t('common.cancel') }}</button>
          <button class="btn-primary" :disabled="saving" @click="handleSave">{{ saving ? $t('common.saving') : $t('common.save') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '@/api/user'
import { PhMagnifyingGlass } from '@phosphor-icons/vue'
import { useNotifyStore } from '@/stores/notification'

const notify = useNotifyStore()

const users = ref([])
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const showModal = ref(false)
const editForm = ref({ nickname: '', email: '', role: '' })
const editingUserId = ref(null)
const saving = ref(false)

async function fetchUsers() { const res = await userApi.getList({ keyword: keyword.value || undefined, pageNum: pageNum.value, pageSize: pageSize.value }); users.value = res.data.records || []; total.value = res.data.total || 0 }
function search() { pageNum.value = 1; fetchUsers() }
function changePage(n) { pageNum.value = n; fetchUsers() }
function openEdit(user) { editingUserId.value = user.id; editForm.value = { nickname: user.nickname || '', email: user.email || '', role: user.role || 'READER' }; showModal.value = true }
function closeModal() { showModal.value = false }
async function handleSave() { saving.value = true; try { await userApi.update(editingUserId.value, editForm.value); closeModal(); fetchUsers() } catch (e) { notify.error(e.message) } finally { saving.value = false } }
async function handleToggleStatus(user) { try { await userApi.toggleStatus(user.id); fetchUsers() } catch (e) { notify.error(e.message) } }
function formatDate(dateStr) { return dateStr ? dateStr.substring(0, 10) : '' }

onMounted(fetchUsers)
</script>
