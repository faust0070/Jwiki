<template>
  <div class="flex h-screen bg-canvas dark:bg-[#0f0f0f]">
    <AppSidebar />
    <div class="flex-1 flex flex-col min-w-0">
      <AppNavbar />
      <main class="flex-1 overflow-auto">
        <div class="max-w-6xl mx-auto px-6 py-16">
          <div class="flex items-center gap-4 mb-8" v-if="categories.length">
            <router-link
              v-for="cat in categories"
              :key="cat.id"
              :to="`/category/${cat.id}`"
              class="text-sm px-3 py-1 rounded-md transition-colors text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:bg-gray-50 dark:hover:bg-white/5"
            >{{ cat.name }}</router-link>
          </div>

          <div class="text-center mb-16">
            <h2 class="text-4xl font-semibold tracking-tight text-text-primary dark:text-white mb-4">{{ $t('home.title') }}</h2>
            <p class="text-lg text-muted dark:text-white/50 max-w-md mx-auto">{{ $t('home.subtitle') }}</p>
            <div class="mt-8 max-w-md mx-auto">
              <div class="relative">
                <PhMagnifyingGlass :size="18" class="absolute left-4 top-1/2 -translate-y-1/2 text-muted dark:text-white/40" />
                <input v-model="keyword" class="input-field pl-11 py-3 text-base" :placeholder="$t('home.searchPlaceholder')" @keyup.enter="search" />
              </div>
            </div>
          </div>

          <div v-if="hotArticles.length" class="mb-16">
            <h3 class="text-lg font-semibold text-text-primary dark:text-white mb-6 flex items-center gap-2">
              <PhFlame :size="20" class="text-muted dark:text-white/50" />
              {{ $t('home.popular') }}
            </h3>
            <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
              <ArticleCard v-for="article in hotArticles" :key="'h'+article.id" :article="article" />
            </div>
          </div>

          <div class="mb-10">
            <h3 class="text-lg font-semibold text-text-primary dark:text-white mb-6 flex items-center gap-2">
              <PhClock :size="20" class="text-muted dark:text-white/50" />
              {{ $t('home.latest') }}
            </h3>
            <div v-if="articles.length === 0 && !loading" class="text-center py-12">
              <p class="text-muted dark:text-white/50">{{ $t('home.noArticles') }}</p>
            </div>
            <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
              <ArticleCard v-for="article in articles" :key="article.id" :article="article" />
            </div>
          </div>

          <div v-if="total > pageSize" class="flex justify-center pb-12">
            <div class="flex items-center gap-2">
              <button :disabled="pageNum <= 1" class="btn-secondary text-xs px-3 py-1.5" @click="changePage(pageNum - 1)">{{ $t('common.prev') }}</button>
              <span class="text-sm text-muted dark:text-white/50 px-2">{{ pageNum }} / {{ Math.ceil(total / pageSize) }}</span>
              <button :disabled="pageNum >= Math.ceil(total / pageSize)" class="btn-secondary text-xs px-3 py-1.5" @click="changePage(pageNum + 1)">{{ $t('common.next') }}</button>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { articleApi } from '@/api/article'
import { categoryApi } from '@/api/category'
import { useUserStore } from '@/stores/user'
import AppSidebar from '@/components/AppSidebar.vue'
import AppNavbar from '@/components/AppNavbar.vue'
import ArticleCard from '@/components/ArticleCard.vue'
import { PhMagnifyingGlass, PhFlame, PhClock } from '@phosphor-icons/vue'

const route = useRoute()
const userStore = useUserStore()

const articles = ref([])
const hotArticles = ref([])
const categories = ref([])
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(9)
const total = ref(0)
const loading = ref(false)

async function fetchArticles() {
  loading.value = true
  try {
    const tagId = route.query.tagId ? parseInt(route.query.tagId) : undefined
    const res = await articleApi.getList({ keyword: keyword.value || undefined, tagId, pageNum: pageNum.value, pageSize: pageSize.value, status: 'PUBLISHED' })
    console.log('fetchArticles response:', res)
    articles.value = res.data?.records || []
    total.value = res.data?.total || 0
    console.log('articles:', articles.value, 'total:', total.value)
  } catch (error) {
    console.error('fetchArticles error:', error)
  } finally { loading.value = false }
}

async function fetchHot() {
  try {
    const res = await articleApi.getList({ status: 'PUBLISHED', pageNum: 1, pageSize: 6 })
    console.log('fetchHot response:', res)
    const all = res.data?.records || []
    hotArticles.value = all.sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0)).slice(0, 3)
    console.log('hotArticles:', hotArticles.value)
  } catch (error) {
    console.error('fetchHot error:', error)
    hotArticles.value = []
  }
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

function search() { 
  pageNum.value = 1
  fetchArticles()
}
function changePage(n) { 
  pageNum.value = n
  fetchArticles()
}

onMounted(async () => {
  if (userStore.token && !userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
  fetchCategories()
  fetchArticles()
  fetchHot()
})
</script>
