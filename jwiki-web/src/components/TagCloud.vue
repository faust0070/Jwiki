<template>
  <div v-if="tags.length" class="flex flex-wrap gap-2">
    <router-link
      v-for="tag in tags"
      :key="tag.id"
      :to="{ path: '/', query: { tagId: tag.id } }"
      class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-xs border border-border dark:border-white/10 text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white hover:border-text-primary/30 dark:hover:border-white/30 transition-colors"
      :style="{ fontSize: getFontSize(tag.articleCount) + 'px' }"
    >
      {{ tag.name }}
      <span class="text-muted/40 dark:text-white/30">({{ tag.articleCount || 0 }})</span>
    </router-link>
  </div>
  <div v-else class="text-sm text-muted dark:text-white/50">{{ $t('tag.noTags') }}</div>
</template>

<script setup>
const props = defineProps({
  tags: { type: Array, default: () => [] }
})

function getFontSize(count) {
  if (!count) return 12
  if (count <= 2) return 12
  if (count <= 5) return 13
  if (count <= 10) return 14
  return 15
}
</script>
