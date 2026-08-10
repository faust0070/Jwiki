<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-2xl font-semibold tracking-tight dark:text-white">{{ isEdit ? $t('article.editArticle') : $t('article.newArticle') }}</h2>
    </div>

    <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-6 mb-6">
      <div class="mb-4">
        <label class="label">{{ $t('article.title') }}</label>
        <input v-model="form.title" class="input-field" :placeholder="$t('article.titlePlaceholder')" />
      </div>
      <div class="grid grid-cols-3 gap-4 mb-4">
        <div>
          <label class="label">{{ $t('article.category') }}</label>
          <select v-model="form.categoryId" class="input-field">
            <option :value="null">{{ $t('article.noCategory') }}</option>
            <option v-for="cat in flatCategories" :key="cat.id" :value="cat.id">{{ '--'.repeat(cat.depth) }} {{ cat.name }}</option>
          </select>
        </div>
        <div>
          <label class="label">{{ $t('article.status') }}</label>
          <select v-model="form.status" class="input-field">
            <option value="DRAFT">{{ $t('article.draft') }}</option>
            <option value="PUBLISHED">{{ $t('article.published') }}</option>
          </select>
        </div>
        <div>
          <TagSelector v-model="form.tagIds" />
        </div>
      </div>
      <div class="mb-4">
        <label class="label">{{ $t('article.summary') }}</label>
        <textarea v-model="form.summary" class="input-field" rows="2" :placeholder="$t('article.summaryPlaceholder')" />
      </div>
    </div>

    <div class="grid grid-cols-2 gap-4" style="height: calc(100vh - 420px); min-height: 400px;">
      <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg flex flex-col" :class="{ 'border-text-primary/30 dark:border-white/30': isDragOver }" @dragover.prevent="isDragOver = true" @dragleave="isDragOver = false" @drop.prevent="handleDrop">
        <div class="px-3 py-1.5 border-b border-border dark:border-white/10 flex items-center gap-1 overflow-x-auto">
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Bold" @click="insertMark('**', '**')"><strong>B</strong></button>
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Italic" @click="insertMark('_', '_')"><em>I</em></button>
          <span class="w-px h-4 bg-border dark:bg-white/10 mx-1" />
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Heading 2" @click="insertLine('## ')">H2</button>
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Heading 3" @click="insertLine('### ')">H3</button>
          <span class="w-px h-4 bg-border dark:bg-white/10 mx-1" />
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Link" @click="insertLink">Link</button>
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Image" @click="triggerUpload">Img</button>
          <span class="w-px h-4 bg-border dark:bg-white/10 mx-1" />
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Code" @click="insertMark('`', '`')">&lt;/&gt;</button>
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Blockquote" @click="insertLine('> ')">"</button>
          <span v-if="uploading" class="text-xs text-muted dark:text-white/50 ml-2">{{ $t('article.uploading') }}</span>
        </div>
        <textarea ref="editorRef" v-model="form.content" class="flex-1 p-4 resize-none outline-none text-sm font-mono leading-relaxed bg-white dark:bg-[#1a1a1a] text-text-primary dark:text-white placeholder:text-muted/40" :placeholder="$t('article.editorPlaceholder')" />
        <input ref="fileInputRef" type="file" accept="image/*" class="hidden" @change="handleFileSelect" />
      </div>
      <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg flex flex-col overflow-hidden">
        <div class="px-4 py-2 border-b border-border dark:border-white/10 text-xs font-medium text-muted dark:text-white/50 uppercase tracking-wider">{{ $t('article.preview') }}</div>
        <div class="flex-1 p-6 overflow-auto">
          <MarkdownRenderer v-if="form.content" :content="form.content" />
          <EmptyState v-else :title="$t('article.preview')" :description="$t('article.previewEmpty')" />
        </div>
      </div>
    </div>

    <div class="flex items-center gap-3 mt-6">
      <button class="btn-primary" :disabled="saving" @click="handleSave">{{ saving ? $t('common.saving') : isEdit ? $t('common.update') : $t('common.create') }}</button>
      <router-link to="/admin/articles" class="btn-secondary">{{ $t('common.cancel') }}</router-link>
      <button v-if="isEdit" class="btn-secondary" @click="showVersions = !showVersions">
        <PhClockCounterClockwise :size="16" class="mr-1" />
        {{ showVersions ? $t('article.hideHistory') : $t('article.versionHistory') }} ({{ versions.length }})
      </button>
      <div class="flex-1" />
      <div v-if="hasDraft" class="flex items-center gap-2 text-sm text-muted dark:text-white/50">
        <span>Draft saved {{ formatTime(lastSaved) }}</span>
        <button v-if="!isEdit" class="text-xs text-[#956400] dark:text-[#F5D33B] hover:underline" @click="restoreDraft">Restore</button>
      </div>
    </div>

    <div v-if="showVersions && versions.length" class="mt-6 bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-5">
      <h3 class="text-sm font-semibold dark:text-white mb-3 flex items-center gap-2"><PhClockCounterClockwise :size="16" />{{ $t('article.versionHistory') }}</h3>
      <div class="space-y-2 max-h-64 overflow-auto">
        <div v-for="v in versions" :key="v.id" class="flex items-center justify-between py-2 px-3 rounded-md bg-gray-50 dark:bg-white/5 text-sm">
          <div class="flex items-center gap-3 min-w-0">
            <span class="text-xs font-mono text-muted dark:text-white/50">v{{ v.versionNumber }}</span>
            <span class="text-muted dark:text-white/50 truncate max-w-xs">{{ v.title || $t('article.untitled') }}</span>
            <span class="text-xs text-muted dark:text-white/40">{{ formatDateTime(v.createTime) }}</span>
          </div>
          <div class="flex items-center gap-2 ml-4 shrink-0">
            <button class="text-xs text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white" @click="previewVersion(v)">{{ $t('article.view') }}</button>
            <button class="text-xs text-muted dark:text-white/50 hover:text-[#956400] dark:hover:text-[#F5D33B]" @click="handleRollback(v)">{{ $t('article.rollback') }}</button>
          </div>
        </div>
      </div>
      <div v-if="previewContent !== null" class="mt-4 p-4 border border-border dark:border-white/10 rounded-md bg-gray-50 dark:bg-white/5">
        <div class="flex items-center justify-between mb-2">
          <span class="text-xs text-muted dark:text-white/50 font-mono">{{ $t('article.previewVersion', { version: previewVersionNum }) }}</span>
          <button class="text-xs text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white" @click="previewContent = null">{{ $t('article.close') }}</button>
        </div>
        <MarkdownRenderer v-if="previewContent" :content="previewContent" />
        <p v-else class="text-sm text-muted dark:text-white/50">{{ $t('article.emptyVersion') }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { articleApi } from '@/api/article'
import { categoryApi } from '@/api/category'
import { tagApi } from '@/api/tag'
import { uploadApi } from '@/api/upload'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'
import TagSelector from '@/components/TagSelector.vue'
import { PhClockCounterClockwise } from '@phosphor-icons/vue'
import { useI18n } from 'vue-i18n'
import { useNotifyStore } from '@/stores/notification'
import { useUserStore } from '@/stores/user'
import { useAutoSave } from '@/composables/useAutoSave'

const { t } = useI18n()
const notify = useNotifyStore()
const userStore = useUserStore()

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)

const form = ref({ title: '', content: '', summary: '', categoryId: null, status: 'DRAFT', tagIds: [] })
const flatCategories = ref([])
const saving = ref(false)
const uploading = ref(false)
const isDragOver = ref(false)
const editorRef = ref(null)
const fileInputRef = ref(null)

const showVersions = ref(false)
const versions = ref([])
const previewContent = ref(null)
const previewVersionNum = ref(0)

// Auto-save draft
const { hasDraft, lastSaved, restoreDraft: restoreDraftFromStorage, clearDraft } = useAutoSave(form, () => route.params.id)

function restoreDraft() {
  restoreDraftFromStorage()
  notify.success('Draft restored')
}

function formatTime(date) {
  if (!date) return ''
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  
  if (minutes < 1) return 'just now'
  if (minutes < 60) return `${minutes}m ago`
  if (hours < 24) return `${hours}h ago`
  return date.toLocaleDateString()
}

async function fetchVersions() { if (!isEdit.value) return; try { const res = await articleApi.getVersions(route.params.id); versions.value = res.data || [] } catch { versions.value = [] } }

function flattenCategories(tree, depth = 0) { const result = []; for (const node of tree) { result.push({ ...node, depth }); if (node.children) result.push(...flattenCategories(node.children, depth + 1)) } return result }

async function fetchCategories() { const res = await categoryApi.getTree(); flatCategories.value = flattenCategories(res.data || []) }

async function fetchArticle() {
  if (!isEdit.value) return
  const res = await articleApi.getById(route.params.id)
  const a = res.data
  const role = userStore.role
  if (role !== 'ADMIN' && a.authorId !== userStore.userInfo?.id) {
    notify.error("Cannot edit other's article")
    router.push('/admin/articles')
    return
  }
  form.value = { 
    title: a.title || '', 
    content: a.content || '', 
    summary: a.summary || '', 
    categoryId: a.categoryId || null, 
    status: a.status || 'DRAFT',
    tagIds: a.tags ? a.tags.map(t => t.id) : []
  }
}

function insertAtCursor(startTag, endTag) { const el = editorRef.value; if (!el) return; const start = el.selectionStart; const end = el.selectionEnd; const sel = form.value.content.substring(start, end); form.value.content = form.value.content.substring(0, start) + startTag + sel + endTag + form.value.content.substring(end); setTimeout(() => { el.focus(); el.setSelectionRange(start + startTag.length, start + startTag.length + sel.length) }, 0) }

function insertLine(prefix) { const el = editorRef.value; if (!el) return; const start = el.selectionStart; const before = form.value.content.substring(0, start); const lineStart = before.lastIndexOf('\n') + 1; form.value.content = before.substring(0, lineStart) + prefix + form.value.content.substring(lineStart); setTimeout(() => { el.focus(); el.setSelectionRange(lineStart + prefix.length, lineStart + prefix.length) }, 0) }

function insertMark(startTag, endTag) { insertAtCursor(startTag, endTag) }

function insertLink() { const url = prompt('URL:'); if (url) { const el = editorRef.value; const sel = el ? form.value.content.substring(el.selectionStart, el.selectionEnd) : 'link'; const text = sel || 'link'; insertAtCursor('[' + text + '](' + url + ')', '') } }

function triggerUpload() { fileInputRef.value?.click() }

async function uploadFile(file) { uploading.value = true; try { const res = await uploadApi.uploadImage(file); const url = res.data; const el = editorRef.value; if (el) { const start = el.selectionStart; form.value.content = form.value.content.substring(0, start) + '![' + (file.name || 'image') + '](' + url + ')\n' + form.value.content.substring(start); setTimeout(() => { el.focus(); el.setSelectionRange(start, start) }, 0) } else { form.value.content += '\n![' + (file.name || 'image') + '](' + url + ')\n' }   } catch (e) { notify.error(e.message) } finally { uploading.value = false } }

function handleFileSelect(e) { const file = e.target.files?.[0]; if (file) uploadFile(file) }
function handleDrop(e) { isDragOver.value = false; const file = e.dataTransfer?.files?.[0]; if (file) uploadFile(file) }

function previewVersion(v) { previewContent.value = v.content || ''; previewVersionNum.value = v.versionNumber }

async function handleRollback(v) { if (!confirm(`Rollback to version ${v.versionNumber}?`)) return; try { await articleApi.rollback(route.params.id, v.id); await fetchVersions(); const res = await articleApi.getById(route.params.id); const a = res.data; form.value = { title: a.title || '', content: a.content || '', summary: a.summary || '', categoryId: a.categoryId || null, status: a.status || 'DRAFT', tagIds: a.tags ? a.tags.map(t => t.id) : [] }; showVersions.value = false; previewContent.value = null } catch (e) { alert(e.message) } }

function formatDateTime(dateStr) { return dateStr ? dateStr.substring(0, 16).replace('T', ' ') : '' }

async function handleSave() {
  if (!form.value.title.trim()) {
    notify.warn(t('article.titleRequired'))
    return
  }
  saving.value = true
  try {
    if (isEdit.value) {
      await articleApi.update(route.params.id, form.value)
      notify.success('Article updated')
    } else {
      await articleApi.create(form.value)
      notify.success('Article created')
      clearDraft()
    }
    router.push('/admin/articles')
  } catch (e) {
    notify.error(e.message)
  } finally {
    saving.value = false
  }
}

onMounted(() => { fetchCategories(); fetchArticle(); fetchVersions() })
</script>
