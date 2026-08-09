<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-2xl font-semibold tracking-tight">{{ isEdit ? 'Edit Article' : 'New Article' }}</h2>
    </div>

    <div class="bg-white border border-border rounded-lg p-6 mb-6">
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
      <div class="bg-white border border-border rounded-lg flex flex-col">
        <div class="px-4 py-2 border-b border-border text-xs font-medium text-muted uppercase tracking-wider">
          Editor
        </div>
        <textarea
          v-model="form.content"
          class="flex-1 p-4 resize-none outline-none text-sm font-mono leading-relaxed"
          placeholder="Write markdown..."
        />
      </div>
      <div class="bg-white border border-border rounded-lg flex flex-col overflow-hidden">
        <div class="px-4 py-2 border-b border-border text-xs font-medium text-muted uppercase tracking-wider">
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
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { articleApi } from '@/api/article'
import { categoryApi } from '@/api/category'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'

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

function flattenCategories(tree, depth = 0) {
  const result = []
  for (const node of tree) {
    result.push({ ...node, depth })
    if (node.children) {
      result.push(...flattenCategories(node.children, depth + 1))
    }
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

async function handleSave() {
  if (!form.value.title.trim()) {
    alert('Title is required')
    return
  }
  saving.value = true
  try {
    if (isEdit.value) {
      await articleApi.update(route.params.id, form.value)
    } else {
      await articleApi.create(form.value)
    }
    router.push('/admin/articles')
  } catch (e) {
    alert(e.message)
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchCategories()
  fetchArticle()
})
</script>
