<template>
  <div class="max-w-3xl mx-auto">
    <article>
      <div class="mb-8">
        <div class="flex items-center gap-2 text-sm text-muted dark:text-white/50 mb-3">
          <router-link to="/" class="hover:text-text-primary dark:hover:text-white">Home</router-link>
          <span>/</span>
          <span v-if="article.categoryName">{{ article.categoryName }}</span>
        </div>
        <h1 class="font-serif text-4xl leading-tight text-text-primary dark:text-white mb-4">{{ article.title }}</h1>
        <div class="flex items-center gap-4 text-sm text-muted dark:text-white/50">
          <span>{{ article.authorName }}</span>
          <span>{{ formatDate(article.createTime) }}</span>
          <span class="flex items-center gap-1">
            <PhEye :size="14" />
            {{ article.viewCount }}
          </span>
          <span v-if="article.categoryName" class="text-xs px-2 py-0.5 bg-gray-100 dark:bg-white/10 rounded-full">
            {{ article.categoryName }}
          </span>
        </div>
      </div>
      <div class="border-t border-border dark:border-white/10 pt-8">
        <MarkdownRenderer v-if="article.content" :content="article.content" />
        <EmptyState v-else title="No content" description="This article has no content." />
      </div>
    </article>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { articleApi } from '@/api/article'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import EmptyState from '@/components/EmptyState.vue'
import { PhEye } from '@phosphor-icons/vue'

const route = useRoute()
const article = ref({})

function formatDate(dateStr) {
  if (!dateStr) return ''
  return dateStr.substring(0, 10)
}

onMounted(async () => {
  try {
    const res = await articleApi.getById(route.params.id)
    article.value = res.data
  } catch {
    article.value = {}
  }
})
</script>
