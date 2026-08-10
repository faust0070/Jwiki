<template>
  <nav v-if="headings.length" class="toc">
    <h3 class="text-sm font-semibold text-text-primary dark:text-white mb-3">{{ $t('toc.title') }}</h3>
    <ul class="space-y-1">
      <li v-for="heading in headings" :key="heading.id" :style="{ paddingLeft: (heading.level - 1) * 12 + 'px' }">
        <a 
          :href="'#' + heading.id" 
          class="text-sm text-muted dark:text-white/50 hover:text-text-primary dark:hover:text-white transition-colors"
          @click.prevent="scrollTo(heading.id)"
        >
          {{ heading.text }}
        </a>
      </li>
    </ul>
  </nav>
  <div v-else class="text-sm text-muted dark:text-white/50">{{ $t('toc.empty') }}</div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  content: { type: String, default: '' }
})

const headings = computed(() => {
  if (!props.content) return []
  const lines = props.content.split('\n')
  const result = []
  let id = 0
  for (const line of lines) {
    const match = line.match(/^(#{1,6})\s+(.+)$/)
    if (match) {
      const level = match[1].length
      const text = match[2].trim()
      result.push({
        id: `heading-${id++}`,
        level,
        text
      })
    }
  }
  return result
})

function scrollTo(id) {
  const el = document.getElementById(id)
  if (el) {
    el.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}
</script>

<style scoped>
.toc {
  position: sticky;
  top: 20px;
}
</style>
