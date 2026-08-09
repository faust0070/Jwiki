<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-2xl font-semibold tracking-tight dark:text-white">Articles</h2>
      <router-link to="/admin/articles/new" class="btn-primary">New Article</router-link>
    </div>

    <div class="flex items-center gap-4 mb-6">
      <div class="relative w-64">
        <PhMagnifyingGlass :size="16" class="absolute left-3 top-1/2 -translate-y-1/2 text-muted dark:text-white/40" />
        <input v-model="keyword" class="input-field pl-9" placeholder="Search..." @keyup.enter="search" />
      </div>
      <select v-model="statusFilter" class="input-field w-36" @change="search">
        <option value="">All status</option>
        <option value="PUBLISHED">Published</option>
        <option value="DRAFT">Draft</option>
      </select>
    </div>

    <EmptyState
      v-if="articles.length === 0 && !loading"
      title="No articles"
      description="Create your first article."
    />

    <div v-else class="bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg overflow-hidden">
      <table class="w-full">
        <thead>
          <tr class="border-b border-border dark:border-white/10">
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">Title</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">Category</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">Status</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">Views</th>
            <th class="text-left text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">Created</th>
            <th class="text-right text-xs font-medium text-muted dark:text-white/40 uppercase tracking-wider px-5 py-3">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="article in articles"
            :key="article.id"
            class="border-b border-border dark:border-white/5 last:border-0 hover:bg-gray-50 dark:hover:bg-white/5 transition-colors"
          >
            <td class="px-5 py-3">
              <router-link :to="`/article/${article.id}`" class="text-sm font-medium text-text-primary dark:text-white hover:underline">
                {{ article.title }}
              </router-link>
            </td>
            <td class="px-5 py-3 text-sm text-muted dark:text-white/50">{{ article.categoryName || '-' }}</td>
            <td class="px-5 py-3">
              <span class="tag" :class="article.status === 'PUBLISHED' ? 'tag-published' : 'tag-draft'">
                {{ article.status }}
              </span>
            </td>
            <td class="px-5 py-3 text-sm text-muted dark:text-white/50">{{ article.viewCount }}</td>
            <td class="px-5 py-3 text-sm text-muted dark:text-white/50">{{ formatDate(article.createTime) }}</td>
            <td class="px-5 py-3 text-right">
              <div class="flex items-center justify-end gap-2">
                <router-link :to="`/admin/articles/${article.id}/edit`" class="text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white">Edit</router-link>
                <button class="text-sm text-muted dark:text-white/50 hover:text-red-600 dark:hover:text-red-400" @click="handleDelete(article)">Delete</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="total > pageSize" class="flex justify-center mt-8">
      <div class="flex items-center gap-2">
        <button :disabled="pageNum <= 1" class="btn-secondary text-xs px-3 py-1.5" @click="changePage(pageNum - 1)">Prev</button>
        <span class="text-sm text-muted dark:text-white/50 px-2">{{ pageNum }} / {{ Math.ceil(total / pageSize) }}</span>
        <button :disabled="pageNum >= Math.ceil(total / pageSize)" class="btn-secondary text-xs px-3 py-1.5" @click="changePage(pageNum + 1)">Next</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { articleApi } from '@/api/article'
import EmptyState from '@/components/EmptyState.vue'
import { PhMagnifyingGlass } from '@phosphor-icons/vue'

const articles = ref([])
const keyword = ref('')
const statusFilter = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

async function fetchArticles() {
  loading.value = true
  try {
    const res = await articleApi.getList({
      keyword: keyword.value || undefined,
      status: statusFilter.value || undefined,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    })
    articles.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  pageNum.value = 1
  fetchArticles()
}

function changePage(n) {
  pageNum.value = n
  fetchArticles()
}

async function handleDelete(article) {
  if (!confirm(`Delete "${article.title}"?`)) return
  try {
    await articleApi.delete(article.id)
    fetchArticles()
  } catch (e) {
    alert(e.message)
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return dateStr.substring(0, 10)
}

onMounted(fetchArticles)
</script>
