<template>
  <div class="min-h-screen bg-canvas dark:bg-[#0f0f0f] transition-colors">
    <header class="bg-white dark:bg-[#1a1a1a] border-b border-border dark:border-white/10">
      <div class="max-w-6xl mx-auto px-6 h-14 flex items-center justify-between">
        <div class="flex items-center gap-8">
          <h1 class="text-lg font-semibold tracking-tight dark:text-white">JWIKI</h1>
          <div v-if="categories.length" class="flex items-center gap-1">
            <button
              v-for="cat in categories"
              :key="cat.id"
              @click="selectedCategory = selectedCategory === cat.id ? null : cat.id"
              class="text-sm px-3 py-1 rounded-md transition-colors"
              :class="selectedCategory === cat.id
                ? 'bg-[#111] dark:bg-white text-white dark:text-[#111]'
                : 'text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-50 dark:hover:bg-white/5'"
            >{{ cat.name }}</button>
          </div>
        </div>
        <div class="flex items-center gap-3">
          <button class="text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white mr-1" @click="appStore.toggleTheme">
            <PhSun v-if="appStore.theme === 'dark'" :size="16" />
            <PhMoon v-else :size="16" />
          </button>
          <template v-if="userStore.isLoggedIn">
            <router-link v-if="canWrite" to="/admin/articles/new" class="btn-primary text-xs px-3 py-1.5">
              <PhPlus :size="14" class="mr-1" />New Article
            </router-link>
            <router-link to="/admin/articles" class="btn-secondary text-xs px-3 py-1.5">Dashboard</router-link>
            <router-link to="/admin/profile" class="flex items-center gap-2 text-sm hover:opacity-80 transition-opacity group">
              <div class="w-7 h-7 rounded-full bg-[#111] dark:bg-white flex items-center justify-center text-white dark:text-[#111] text-xs font-medium">
                {{ userStore.userInfo?.nickname?.charAt(0)?.toUpperCase() || 'U' }}
              </div>
              <span class="text-sm text-muted dark:text-white/50 group-hover:text-text-primary dark:group-hover:text-white hidden sm:inline">{{ userStore.userInfo?.nickname }}</span>
            </router-link>
          </template>
          <template v-else>
            <router-link to="/login" class="text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white">Sign in</router-link>
            <router-link to="/register" class="btn-primary text-xs px-3 py-1.5">Sign up</router-link>
          </template>
        </div>
      </div>
    </header>

    <div class="max-w-6xl mx-auto px-6 py-16">
      <div class="text-center mb-16">
        <h2 class="text-4xl font-semibold tracking-tight text-text-primary dark:text-white mb-4">JWIKI</h2>
        <p class="text-lg text-muted dark:text-white/50 max-w-md mx-auto">A knowledge base built for clarity.</p>
        <div class="mt-8 max-w-md mx-auto">
          <div class="relative">
            <PhMagnifyingGlass :size="18" class="absolute left-4 top-1/2 -translate-y-1/2 text-muted dark:text-white/40" />
            <input v-model="keyword" class="input-field pl-11 py-3 text-base" placeholder="Search articles..." @keyup.enter="search" />
          </div>
        </div>
      </div>

      <div v-if="hotArticles.length" class="mb-16">
        <h3 class="text-lg font-semibold text-text-primary dark:text-white mb-6 flex items-center gap-2">
          <PhFlame :size="20" class="text-muted dark:text-white/50" />
          Popular
        </h3>
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          <ArticleCard v-for="article in hotArticles" :key="'h'+article.id" :article="article" />
        </div>
      </div>

      <div class="mb-10">
        <h3 class="text-lg font-semibold text-text-primary dark:text-white mb-6 flex items-center gap-2">
          <PhClock :size="20" class="text-muted dark:text-white/50" />
          Latest
        </h3>
        <div v-if="articles.length === 0 && !loading" class="text-center py-12">
          <p class="text-muted dark:text-white/50">No articles yet.</p>
        </div>
        <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          <ArticleCard v-for="article in articles" :key="article.id" :article="article" />
        </div>
      </div>

      <div v-if="total > pageSize" class="flex justify-center pb-12">
        <div class="flex items-center gap-2">
          <button :disabled="pageNum <= 1" class="btn-secondary text-xs px-3 py-1.5" @click="changePage(pageNum - 1)">Prev</button>
          <span class="text-sm text-muted dark:text-white/50 px-2">{{ pageNum }} / {{ Math.ceil(total / pageSize) }}</span>
          <button :disabled="pageNum >= Math.ceil(total / pageSize)" class="btn-secondary text-xs px-3 py-1.5" @click="changePage(pageNum + 1)">Next</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { articleApi } from '@/api/article'
import { categoryApi } from '@/api/category'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import ArticleCard from '@/components/ArticleCard.vue'
import { PhMagnifyingGlass, PhSun, PhMoon, PhFlame, PhClock, PhPlus } from '@phosphor-icons/vue'

const userStore = useUserStore()
const appStore = useAppStore()

const canWrite = computed(() => ['EDITOR', 'ADMIN'].includes(userStore.role))

const articles = ref([])
const hotArticles = ref([])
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
  } finally { loading.value = false }
}

async function fetchHot() {
  try {
    const res = await articleApi.getList({ status: 'PUBLISHED', pageNum: 1, pageSize: 6 })
    const all = res.data?.records || []
    hotArticles.value = all.sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0)).slice(0, 3)
  } catch { hotArticles.value = [] }
}

async function fetchCategories() {
  const res = await categoryApi.getTree()
  categories.value = flatten(res.data || [])
}

function flatten(tree) {
  const result = []
  for (const node of tree) { result.push(node); if (node.children) result.push(...flatten(node.children)) }
  return result
}

function search() { pageNum.value = 1; fetchArticles() }
function changePage(n) { pageNum.value = n; fetchArticles() }

onMounted(() => { fetchCategories(); fetchArticles(); fetchHot() })
</script>
