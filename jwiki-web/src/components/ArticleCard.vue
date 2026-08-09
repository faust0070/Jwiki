<template>
  <router-link
    :to="`/article/${article.id}`"
    class="group block bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg p-6 hover:border-text-primary/20 dark:hover:border-white/20 transition-all duration-200"
  >
    <h3 class="text-base font-semibold text-text-primary dark:text-white group-hover:text-black dark:group-hover:text-white truncate mb-2">
      {{ article.title }}
    </h3>
    <p class="text-sm text-muted dark:text-white/50 leading-relaxed line-clamp-2 mb-4">
      {{ article.summary || 'No summary' }}
    </p>
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-3 text-xs text-muted dark:text-white/50">
        <span>{{ article.authorName }}</span>
        <span>{{ formatDate(article.createTime) }}</span>
      </div>
      <div class="flex items-center gap-2">
        <span v-if="article.categoryName" class="text-xs px-2 py-0.5 bg-gray-100 dark:bg-white/10 rounded-full text-muted dark:text-white/50">
          {{ article.categoryName }}
        </span>
        <span class="flex items-center gap-1 text-xs text-muted dark:text-white/50">
          <PhEye :size="14" />
          {{ article.viewCount }}
        </span>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import { PhEye } from '@phosphor-icons/vue'

defineProps({
  article: { type: Object, required: true }
})

function formatDate(dateStr) {
  if (!dateStr) return ''
  return dateStr.substring(0, 10)
}
</script>
