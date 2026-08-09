<template>
  <div class="min-h-screen bg-canvas">
    <header class="bg-white border-b border-border">
      <div class="max-w-6xl mx-auto px-6 h-14 flex items-center justify-between">
        <div class="flex items-center gap-8">
          <h1 class="text-lg font-semibold tracking-tight">JWIKI</h1>
          <div v-if="categories.length" class="flex items-center gap-1">
            <button
              v-for="cat in categories"
              :key="cat.id"
              @click="selectedCategory = selectedCategory === cat.id ? null : cat.id"
              class="text-sm px-3 py-1 rounded-md transition-colors"
              :class="selectedCategory === cat.id
                ? 'bg-[#111] text-white'
                : 'text-muted hover:text-text-primary hover:bg-gray-50'"
            >
              {{ cat.name }}
            </button>
          </div>
        </div>
        <div class="flex items-center gap-3">
          <template v-if="userStore.isLoggedIn">
            <router-link to="/admin/articles" class="btn-secondary text-xs px-3 py-1.5">Dashboard</router-link>
            <span class="text-sm text-muted">{{ userStore.userInfo?.nickname }}</span>
          </template>
          <template v-else>
            <router-link to="/login" class="text-sm text-muted hover:text-text-primary">Sign in</router-link>
            <router-link to="/register" class="btn-primary text-xs px-3 py-1.5">Sign up</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="max-w-6xl mx-auto px-6 py-12">
      <div class="mb-10">
        <h2 class="text-3xl font-semibold tracking-tight text-text-primary mb-2">Wiki</h2>
        <p class="text-muted">Explore knowledge articles</p>
      </div>

      <div class="mb-8">
        <div class="relative max-w-md">
          <PhMagnifyingGlass :size="16" class="absolute left-3 top-1/2 -translate-y-1/2 text-muted" />
          <input
            v-model="keyword"
            class="input-field pl-9"
            placeholder="Search..."
            @keyup.enter="search"
          />
        </div>
      </div>

      <EmptyState
        v-if="articles.length === 0 && !loading"
        title="No articles"
        description="No published articles yet."
      />

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
        <ArticleCard v-for="article in articles" :key="article.id" :article="article" />
      </div>

      <div v-if="total > pageSize" class="flex justify-center mt-12">
        <div class="flex items-center gap-2">
          <button
            :disabled="pageNum <= 1"
            class="btn-secondary text-xs px-3 py-1.5"
            @click="changePage(pageNum - 1)"
          >Prev</button>
          <span class="text-sm text-muted px-2">{{ pageNum }} / {{ Math.ceil(total / pageSize) }}</span>
          <button
            :disabled="pageNum >= Math.ceil(total / pageSize)"
            class="btn-secondary text-xs px-3 py-1.5"
            @click="changePage(pageNum + 1)"
          >Next</button>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { articleApi } from '@/api/article'
import { categoryApi } from '@/api/category'
import { useUserStore } from '@/stores/user'
import ArticleCard from '@/components/ArticleCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import { PhMagnifyingGlass } from '@phosphor-icons/vue'

const userStore = useUserStore()

const articles = ref([])
const categories = ref([])
const keyword = ref('')
const selectedCategory = ref(null)
const pageNum = ref(1)
const pageSize = ref(9)
const total = ref(0)
const loading = ref(false)

async function fetchArticles() {
  loading.value = true
  try {
    const res = await articleApi.getList({
      keyword: keyword.value || undefined,
      categoryId: selectedCategory.value || undefined,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    })
    articles.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  const res = await categoryApi.getTree()
  categories.value = flatten(res.data || [])
}

function flatten(tree) {
  const result = []
  for (const node of tree) {
    result.push(node)
    if (node.children) {
      result.push(...flatten(node.children))
    }
  }
  return result
}

function search() {
  pageNum.value = 1
  fetchArticles()
}

function changePage(n) {
  pageNum.value = n
  fetchArticles()
}

onMounted(() => {
  fetchCategories()
  fetchArticles()
})
</script>
