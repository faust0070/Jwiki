<template>
  <div class="max-w-6xl mx-auto flex gap-8">
    <div class="flex-1 max-w-3xl">
      <article>
        <div class="mb-8">
          <Breadcrumb :items="breadcrumbItems" />
          <h1 class="font-serif text-4xl leading-tight text-text-primary dark:text-white mb-4">{{ article.title }}</h1>
          <div class="flex items-center gap-4 text-sm text-muted dark:text-white/50 flex-wrap">
            <span>{{ article.authorName }}</span>
            <span>{{ formatDate(article.createTime) }}</span>
            <span class="flex items-center gap-1"><PhEye :size="14" />{{ article.viewCount }}</span>
            <span v-if="article.categoryName" class="text-xs px-2 py-0.5 bg-gray-100 dark:bg-white/10 rounded-full">{{ article.categoryName }}</span>
          </div>
          <div v-if="article.tags && article.tags.length" class="flex flex-wrap gap-2 mt-3">
            <router-link 
              v-for="tag in article.tags" 
              :key="tag.id"
              :to="{ path: '/', query: { tagId: tag.id } }"
              class="text-xs px-2 py-0.5 border border-border dark:border-white/10 rounded-full text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:border-text-primary/30 dark:hover:border-white/30 transition-colors"
            >
              {{ tag.name }}
            </router-link>
          </div>
        </div>
        <div class="border-t border-border dark:border-white/10 pt-8">
          <MarkdownRenderer v-if="article.content" :content="article.content" />
          <EmptyState v-else :title="$t('article.noContent')" :description="$t('article.noContentHint')" />
        </div>
      </article>
    </div>
    <aside class="hidden lg:block w-64 shrink-0">
      <div class="sticky top-20">
        <TableOfContents :content="article.content" />
      </div>
    </aside>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { articleApi } from '@/api/article'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'
import Breadcrumb from '@/components/Breadcrumb.vue'
import TableOfContents from '@/components/TableOfContents.vue'
import { PhEye } from '@phosphor-icons/vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const route = useRoute()
const article = ref({})

const breadcrumbItems = computed(() => {
  const items = []
  if (article.value.categoryName) {
    items.push({ label: article.value.categoryName, to: `/?categoryId=${article.value.categoryId}` })
  }
  items.push({ label: article.value.title || '' })
  return items
})

function formatDate(dateStr) { return dateStr ? dateStr.substring(0, 10) : '' }

onMounted(async () => { try { const res = await articleApi.getById(route.params.id); article.value = res.data } catch { article.value = {} } })
</script>
