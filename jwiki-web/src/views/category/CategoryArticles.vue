<template>
  <div>
    <div class="mb-8">
      <Breadcrumb :items="breadcrumbItems" />
      <h1 class="text-3xl font-semibold tracking-tight text-text-primary dark:text-white mb-2">{{ categoryName }}</h1>
      <p class="text-muted dark:text-white/50">{{ articles.length }} {{ articles.length === 1 ? 'article' : 'articles' }}</p>
    </div>

    <div v-if="articles.length === 0 && !loading" class="text-center py-12">
      <p class="text-muted dark:text-white/50">{{ $t('home.noArticles') }}</p>
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
      <ArticleCard v-for="article in articles" :key="article.id" :article="article" />
    </div>

    <div v-if="total > pageSize" class="flex justify-center mt-12">
      <div class="flex items-center gap-2">
        <button :disabled="pageNum <= 1" class="btn-secondary text-xs px-3 py-1.5" @click="changePage(pageNum - 1)">{{ $t('common.prev') }}</button>
        <span class="text-sm text-muted dark:text-white/50 px-2">{{ pageNum }} / {{ Math.ceil(total / pageSize) }}</span>
        <button :disabled="pageNum >= Math.ceil(total / pageSize)" class="btn-secondary text-xs px-3 py-1.5" @click="changePage(pageNum + 1)">{{ $t('common.next') }}</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { articleApi } from '@/api/article'
import { categoryApi } from '@/api/category'
import ArticleCard from '@/components/ArticleCard.vue'
import Breadcrumb from '@/components/Breadcrumb.vue'

const route = useRoute()
const articles = ref([])
const categoryName = ref('')
const breadcrumbPath = ref([])
const pageNum = ref(1)
const pageSize = ref(9)
const total = ref(0)
const loading = ref(false)

const breadcrumbItems = computed(() => {
  const items = [{ label: '首页', to: '/' }]
  for (const cat of breadcrumbPath.value) {
    items.push({ label: cat.name, to: `/category/${cat.id}` })
  }
  return items
})

async function fetchArticles() {
  loading.value = true
  try {
    const categoryId = route.params.id
    const res = await articleApi.getList({
      categoryId,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: 'PUBLISHED'
    })
    articles.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function fetchCategoryName() {
  try {
    const res = await categoryApi.getTree()
    const categoryId = Number(route.params.id)
    const findCategoryPath = (tree, id, path = []) => {
      for (const node of tree) {
        const currentPath = [...path, { id: node.id, name: node.name }]
        if (node.id === id) return currentPath
        if (node.children) {
          const found = findCategoryPath(node.children, id, currentPath)
          if (found) return found
        }
      }
      return null
    }
    const path = findCategoryPath(res.data || [], categoryId) || []
    breadcrumbPath.value = path
    categoryName.value = path.length > 0 ? path[path.length - 1].name : 'Category'
  } catch {
    categoryName.value = 'Category'
  }
}

function changePage(n) {
  pageNum.value = n
  fetchArticles()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

watch(() => route.params.id, () => {
  pageNum.value = 1
  fetchArticles()
  fetchCategoryName()
})

onMounted(() => {
  fetchArticles()
  fetchCategoryName()
})
</script>
