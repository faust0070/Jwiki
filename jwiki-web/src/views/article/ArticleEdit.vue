<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-2xl font-semibold tracking-tight dark:text-white">{{ isEdit ? 'Edit Article' : 'New Article' }}</h2>
    </div>

    <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-6 mb-6">
      <div class="mb-4">
        <label class="label">Title</label>
        <input v-model="form.title" class="input-field" placeholder="Article title" />
      </div>
      <div class="grid grid-cols-3 gap-4 mb-4">
        <div>
          <label class="label">Category</label>
          <select v-model="form.categoryId" class="input-field">
            <option :value="null">No category</option>
            <option v-for="cat in flatCategories" :key="cat.id" :value="cat.id">
              {{ '--'.repeat(cat.depth) }} {{ cat.name }}
            </option>
          </select>
        </div>
        <div>
          <label class="label">Status</label>
          <select v-model="form.status" class="input-field">
            <option value="DRAFT">Draft</option>
            <option value="PUBLISHED">Published</option>
          </select>
        </div>
      </div>
      <div class="mb-4">
        <label class="label">Summary</label>
        <textarea v-model="form.summary" class="input-field" rows="2" placeholder="Brief summary" />
      </div>
    </div>

    <div class="grid grid-cols-2 gap-4" style="height: calc(100vh - 420px); min-height: 400px;">
      <div
        class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg flex flex-col"
        :class="{ 'border-text-primary/30 dark:border-white/30': isDragOver }"
        @dragover.prevent="isDragOver = true"
        @dragleave="isDragOver = false"
        @drop.prevent="handleDrop"
      >
        <div class="px-3 py-1.5 border-b border-border dark:border-white/10 flex items-center gap-1 overflow-x-auto">
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Bold" @click="insertMark('**', '**', 'bold')"><strong>B</strong></button>
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Italic" @click="insertMark('_', '_', 'italic')"><em>I</em></button>
          <span class="w-px h-4 bg-border dark:bg-white/10 mx-1" />
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Heading 2" @click="insertLine('## ', 'h2')">H2</button>
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Heading 3" @click="insertLine('### ', 'h3')">H3</button>
          <span class="w-px h-4 bg-border dark:bg-white/10 mx-1" />
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Link" @click="insertLink">Link</button>
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Image" @click="triggerUpload">Img</button>
          <span class="w-px h-4 bg-border dark:bg-white/10 mx-1" />
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Code" @click="insertMark('`', '`', 'code')">&lt;/&gt;</button>
          <button class="p-1.5 rounded text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-100 dark:hover:bg-white/10 text-xs" title="Blockquote" @click="insertLine('> ', 'quote')">"</button>
          <span v-if="uploading" class="text-xs text-muted dark:text-white/50 ml-2">Uploading...</span>
        </div>
        <textarea
          ref="editorRef"
          v-model="form.content"
          class="flex-1 p-4 resize-none outline-none text-sm font-mono leading-relaxed bg-white dark:bg-[#1a1a1a] text-text-primary dark:text-white placeholder:text-muted/40"
          placeholder="Write markdown...&#10;Drop images here to upload"
        />
        <input ref="fileInputRef" type="file" accept="image/*" class="hidden" @change="handleFileSelect" />
      </div>
      <div class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg flex flex-col overflow-hidden">
        <div class="px-4 py-2 border-b border-border dark:border-white/10 text-xs font-medium text-muted dark:text-white/50 uppercase tracking-wider">
          Preview
        </div>
        <div class="flex-1 p-6 overflow-auto">
          <MarkdownRenderer v-if="form.content" :content="form.content" />
          <EmptyState v-else title="Preview" description="Start writing to see preview." />
        </div>
      </div>
    </div>

    <div class="flex items-center gap-3 mt-6">
      <button class="btn-primary" :disabled="saving" @click="handleSave">
        {{ saving ? 'Saving...' : isEdit ? 'Update' : 'Create' }}
      </button>
      <router-link to="/admin/articles" class="btn-secondary">Cancel</router-link>
      <button v-if="isEdit" class="btn-secondary" @click="showVersions = !showVersions">
        <PhClockCounterClockwise :size="16" class="mr-1" />
        {{ showVersions ? 'Hide' : 'History' }} ({{ versions.length }})
      </button>
    </div>

    <div v-if="showVersions && versions.length" class="mt-6 bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-5">
      <h3 class="text-sm font-semibold dark:text-white mb-3 flex items-center gap-2">
        <PhClockCounterClockwise :size="16" />
        Version History
      </h3>
      <div class="space-y-2 max-h-64 overflow-auto">
        <div
          v-for="v in versions"
          :key="v.id"
          class="flex items-center justify-between py-2 px-3 rounded-md bg-gray-50 dark:bg-white/5 text-sm"
        >
          <div class="flex items-center gap-3 min-w-0">
            <span class="text-xs font-mono text-muted dark:text-white/50">v{{ v.versionNumber }}</span>
            <span class="text-muted dark:text-white/50 truncate max-w-xs">{{ v.title || 'Untitled' }}</span>
            <span class="text-xs text-muted dark:text-white/40">{{ formatDateTime(v.createTime) }}</span>
          </div>
          <div class="flex items-center gap-2 ml-4 shrink-0">
            <button
              class="text-xs text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white"
              @click="previewVersion(v)"
            >View</button>
            <button
              class="text-xs text-muted dark:text-white/50 hover:text-[#956400] dark:hover:text-[#F5D33B]"
              @click="handleRollback(v)"
            >Rollback</button>
          </div>
        </div>
      </div>
      <div v-if="previewContent !== null" class="mt-4 p-4 border border-border dark:border-white/10 rounded-md bg-gray-50 dark:bg-white/5">
        <div class="flex items-center justify-between mb-2">
          <span class="text-xs text-muted dark:text-white/50 font-mono">Preview v{{ previewVersionNum }}</span>
          <button class="text-xs text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white" @click="previewContent = null">Close</button>
        </div>
        <MarkdownRenderer v-if="previewContent" :content="previewContent" />
        <p v-else class="text-sm text-muted dark:text-white/50">Empty version</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { articleApi } from '@/api/article'
import { categoryApi } from '@/api/category'
import { uploadApi } from '@/api/upload'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'
import { PhClockCounterClockwise } from '@phosphor-icons/vue'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)

const form = ref({
  title: '',
  content: '',
  summary: '',
  categoryId: null,
  status: 'DRAFT',
})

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

async function fetchVersions() {
  if (!isEdit.value) return
  try {
    const res = await articleApi.getVersions(route.params.id)
    versions.value = res.data || []
  } catch { versions.value = [] }
}

function flattenCategories(tree, depth = 0) {
  const result = []
  for (const node of tree) {
    result.push({ ...node, depth })
    if (node.children) result.push(...flattenCategories(node.children, depth + 1))
  }
  return result
}

async function fetchCategories() {
  const res = await categoryApi.getTree()
  flatCategories.value = flattenCategories(res.data || [])
}

async function fetchArticle() {
  if (!isEdit.value) return
  const res = await articleApi.getById(route.params.id)
  const a = res.data
  form.value = {
    title: a.title || '',
    content: a.content || '',
    summary: a.summary || '',
    categoryId: a.categoryId || null,
    status: a.status || 'DRAFT',
  }
}

function insertAtCursor(text, startTag, endTag) {
  const el = editorRef.value
  if (!el) return
  const start = el.selectionStart
  const end = el.selectionEnd
  const before = form.value.content.substring(0, start)
  const sel = form.value.content.substring(start, end)
  const after = form.value.content.substring(end)
  form.value.content = before + startTag + sel + endTag + after
  setTimeout(() => {
    el.focus()
    el.setSelectionRange(start + startTag.length, start + startTag.length + sel.length)
  }, 0)
}

function insertLine(prefix) {
  const el = editorRef.value
  if (!el) return
  const start = el.selectionStart
  const before = form.value.content.substring(0, start)
  const lineStart = before.lastIndexOf('\n') + 1
  const after = form.value.content.substring(start)
  form.value.content = before.substring(0, lineStart) + prefix + form.value.content.substring(lineStart)
  setTimeout(() => { el.focus(); el.setSelectionRange(lineStart + prefix.length, lineStart + prefix.length) }, 0)
}

function insertMark(startTag, endTag) {
  insertAtCursor(startTag, endTag)
}

function insertLink() {
  const url = prompt('URL:')
  if (url) {
    const el = editorRef.value
    const sel = el ? form.value.content.substring(el.selectionStart, el.selectionEnd) : 'link'
    const text = sel || 'link'
    insertAtCursor('[' + text + '](' + url + ')', '')
  }
}

function triggerUpload() { fileInputRef.value?.click() }

async function uploadFile(file) {
  uploading.value = true
  try {
    const res = await uploadApi.uploadImage(file)
    const url = res.data
    const el = editorRef.value
    if (el) {
      const start = el.selectionStart
      const before = form.value.content.substring(0, start)
      const after = form.value.content.substring(start)
      form.value.content = before + '![' + (file.name || 'image') + '](' + url + ')\n' + after
      setTimeout(() => { el.focus(); el.setSelectionRange(start, start) }, 0)
    } else {
      form.value.content += '\n![' + (file.name || 'image') + '](' + url + ')\n'
    }
  } catch (e) {
    alert('Upload failed: ' + e.message)
  } finally {
    uploading.value = false
  }
}

function handleFileSelect(e) {
  const file = e.target.files?.[0]
  if (file) uploadFile(file)
}

function handleDrop(e) {
  isDragOver.value = false
  const file = e.dataTransfer?.files?.[0]
  if (file) uploadFile(file)
}

function previewVersion(v) {
  previewContent.value = v.content || ''
  previewVersionNum.value = v.versionNumber
}

async function handleRollback(v) {
  if (!confirm(`Rollback to version ${v.versionNumber}? Current changes will be saved as a new version.`)) return
  try {
    await articleApi.rollback(route.params.id, v.id)
    await fetchVersions()
    const res = await articleApi.getById(route.params.id)
    const a = res.data
    form.value = {
      title: a.title || '',
      content: a.content || '',
      summary: a.summary || '',
      categoryId: a.categoryId || null,
      status: a.status || 'DRAFT',
    }
    showVersions.value = false
    previewContent.value = null
  } catch (e) { alert(e.message) }
}

function formatDateTime(dateStr) {
  if (!dateStr) return ''
  return dateStr.substring(0, 16).replace('T', ' ')
}

async function handleSave() {
  if (!form.value.title.trim()) { alert('Title is required'); return }
  saving.value = true
  try {
    if (isEdit.value) { await articleApi.update(route.params.id, form.value) }
    else { await articleApi.create(form.value) }
    router.push('/admin/articles')
  } catch (e) { alert(e.message) } finally { saving.value = false }
}

onMounted(() => { fetchCategories(); fetchArticle(); fetchVersions() })
</script>
