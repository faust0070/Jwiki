<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-2xl font-semibold tracking-tight dark:text-white">{{ $t('category.categories') }}</h2>
      <button class="btn-primary" @click="openCreate(null)">{{ $t('category.newCategory') }}</button>
    </div>

    <EmptyState v-if="categories.length === 0" :title="$t('category.noCategories')" :description="$t('category.createFirst')" />

    <div v-else class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg overflow-hidden">
      <table class="w-full">
        <thead>
          <tr class="border-b border-border dark:border-white/10">
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3 w-12">#</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('category.name') }}</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('category.sortOrder') }}</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('user.created') }}</th>
            <th class="text-right text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">{{ $t('article.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <template v-for="node in categories" :key="node.id">
            <tr class="border-b border-border dark:border-white/5 last:border-0 hover:bg-gray-50 dark:hover:bg-white/5 transition-colors">
              <td class="px-5 py-3 text-sm text-muted dark:text-white/50">{{ node.id }}</td>
              <td class="px-5 py-3"><span :style="{ paddingLeft: (node.depth || 0) * 20 + 'px' }" class="text-sm font-medium dark:text-white">{{ node.name }}</span></td>
              <td class="px-5 py-3 text-sm text-muted dark:text-white/50">{{ node.sortOrder }}</td>
              <td class="px-5 py-3 text-sm text-muted dark:text-white/50">{{ formatDate(node.createTime) }}</td>
              <td class="px-5 py-3 text-right">
                <div class="flex items-center justify-end gap-2">
                  <button class="text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white" @click="openCreate(node.id)">{{ $t('category.addSub') }}</button>
                  <button class="text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white" @click="openEdit(node)">{{ $t('common.edit') }}</button>
                  <button class="text-sm text-muted dark:text-white/50 hover:text-red-600 dark:hover:text-red-400" @click="handleDelete(node)">{{ $t('common.delete') }}</button>
                </div>
              </td>
            </tr>
          </template>
        </tbody>
      </table>
    </div>

    <div v-if="showModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/20 dark:bg-black/50" @click.self="closeModal">
      <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-6 w-full max-w-sm">
        <h3 class="text-lg font-semibold mb-4 dark:text-white">{{ editingId ? $t('category.editCategory') : $t('category.newCategory') }}</h3>
        <div class="mb-4"><label class="label">{{ $t('category.name') }}</label><input v-model="modalForm.name" class="input-field" :placeholder="$t('category.namePlaceholder')" /></div>
        <div class="mb-4"><label class="label">{{ $t('category.sortOrder') }}</label><input v-model.number="modalForm.sortOrder" type="number" class="input-field" /></div>
        <div class="mb-6"><label class="label">{{ $t('category.parent') }}</label>
          <select v-model="modalForm.parentId" class="input-field">
            <option :value="0">{{ $t('category.parentNone') }}</option>
            <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ '--'.repeat(cat.depth) }} {{ cat.name }}</option>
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
import { categoryApi } from '@/api/category'
import EmptyState from '@/components/EmptyState.vue'
import { useNotifyStore } from '@/stores/notification'

const notify = useNotifyStore()

const categories = ref([])
const showModal = ref(false)
const editingId = ref(null)
const saving = ref(false)
const modalForm = ref({ name: '', sortOrder: 0, parentId: 0 })

function flatten(tree, depth = 0) { const result = []; for (const node of tree) { result.push({ ...node, depth }); if (node.children) result.push(...flatten(node.children, depth + 1)) } return result }

async function fetchCategories() { const res = await categoryApi.getTree(); categories.value = flatten(res.data || []) }

function openCreate(parentId = null) { editingId.value = null; modalForm.value = { name: '', sortOrder: 0, parentId: parentId || 0 }; showModal.value = true }
function openEdit(node) { editingId.value = node.id; modalForm.value = { name: node.name, sortOrder: node.sortOrder || 0, parentId: node.parentId || 0 }; showModal.value = true }
function closeModal() { showModal.value = false }

async function handleSave() { if (!modalForm.value.name.trim()) { notify.warn('Name is required'); return }; saving.value = true; try { if (editingId.value) { await categoryApi.update(editingId.value, modalForm.value) } else { await categoryApi.create(modalForm.value) }; closeModal(); fetchCategories() } catch (e) { notify.error(e.message) } finally { saving.value = false } }

async function handleDelete(node) { if (!confirm(`Delete "${node.name}"?`)) return; try { await categoryApi.delete(node.id); fetchCategories() } catch (e) { notify.error(e.message) } }

function formatDate(dateStr) { return dateStr ? dateStr.substring(0, 10) : '' }

onMounted(fetchCategories)
</script>
