<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-2xl font-semibold tracking-tight dark:text-white">{{ $t('tag.tags') }}</h2>
      <button class="btn-primary" @click="openCreate">{{ $t('tag.newTag') }}</button>
    </div>

    <EmptyState v-if="tags.length === 0 && !loading" :title="$t('tag.noTags')" :description="$t('tag.createFirst')" />

    <div v-else class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg overflow-hidden">
      <table class="w-full">
        <thead>
          <tr class="border-b border-border dark:border-white/10">
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('tag.name') }}</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('tag.articleCount') }}</th>
            <th class="text-right text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('article.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="tag in tags" :key="tag.id" class="border-b border-border dark:border-white/5 last:border-0 hover:bg-gray-50 dark:hover:bg-white/5 transition-colors">
            <td class="px-5 py-3">
              <span class="text-sm font-medium text-text-primary dark:text-white">{{ tag.name }}</span>
            </td>
            <td class="px-5 py-3 text-sm text-muted dark:text-white/50">{{ tag.articleCount || 0 }}</td>
            <td class="px-5 py-3 text-right">
              <div class="flex items-center justify-end gap-2">
                <button class="text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white" @click="openEdit(tag)">{{ $t('common.edit') }}</button>
                <button class="text-sm text-muted dark:text-white/50 hover:text-red-600 dark:hover:text-red-400" @click="handleDelete(tag)">{{ $t('common.delete') }}</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Modal -->
    <div v-if="showModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50" @click.self="closeModal">
      <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-6 w-full max-w-md">
        <h3 class="text-lg font-semibold dark:text-white mb-4">{{ isEditing ? $t('tag.editTag') : $t('tag.newTag') }}</h3>
        <div class="mb-4">
          <label class="label">{{ $t('tag.name') }}</label>
          <input v-model="form.name" class="input-field" :placeholder="$t('tag.namePlaceholder')" @keyup.enter="handleSave" />
        </div>
        <div class="flex justify-end gap-3">
          <button class="btn-secondary" @click="closeModal">{{ $t('common.cancel') }}</button>
          <button class="btn-primary" :disabled="saving" @click="handleSave">{{ saving ? $t('common.saving') : isEditing ? $t('common.update') : $t('common.create') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { tagApi } from '@/api/tag'
import EmptyState from '@/components/EmptyState.vue'
import { useNotifyStore } from '@/stores/notification'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const notify = useNotifyStore()

const tags = ref([])
const loading = ref(false)
const showModal = ref(false)
const isEditing = ref(false)
const saving = ref(false)
const form = ref({ id: null, name: '' })

async function fetchTags() {
  loading.value = true
  try {
    const res = await tagApi.getList()
    tags.value = res.data || []
  } finally { loading.value = false }
}

function openCreate() {
  isEditing.value = false
  form.value = { id: null, name: '' }
  showModal.value = true
}

function openEdit(tag) {
  isEditing.value = true
  form.value = { id: tag.id, name: tag.name }
  showModal.value = true
}

function closeModal() {
  showModal.value = false
}

async function handleSave() {
  if (!form.value.name.trim()) {
    notify.warn(t('tag.nameRequired'))
    return
  }
  saving.value = true
  try {
    if (isEditing.value) {
      await tagApi.update(form.value.id, { name: form.value.name })
      notify.success(t('common.update') + ' ✓')
    } else {
      await tagApi.create({ name: form.value.name })
      notify.success(t('common.create') + ' ✓')
    }
    closeModal()
    fetchTags()
  } catch (e) {
    notify.error(e.message)
  } finally { saving.value = false }
}

async function handleDelete(tag) {
  if (!confirm(`Delete tag "${tag.name}"?`)) return
  try {
    await tagApi.delete(tag.id)
    fetchTags()
  } catch (e) { notify.error(e.message) }
}

onMounted(fetchTags)
</script>
