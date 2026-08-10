<template>
  <article class="max-w-3xl mx-auto" v-html="renderedHtml" />
</template>

<script setup>
import { computed } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'

const props = defineProps({
  content: { type: String, default: '' }
})

const renderedHtml = computed(() => {
  if (!props.content) return ''
  
  // Process Wiki Links [[ArticleName]] or [[ArticleName|DisplayText]]
  let processed = props.content.replace(/\[\[([^\]]+)\]\]/g, (match, content) => {
    const parts = content.split('|')
    const articleTitle = parts[0].trim()
    const displayText = parts[1]?.trim() || articleTitle
    // Convert to slug for URL (simple approach)
    const slug = articleTitle.toLowerCase().replace(/\s+/g, '-')
    return `[${displayText}](/article/search?q=${encodeURIComponent(articleTitle)})`
  })
  
  // Configure marked to add IDs to headings
  const renderer = new marked.Renderer()
  let headingId = 0
  renderer.heading = function(text, level) {
    const id = `heading-${headingId++}`
    return `<h${level} id="${id}">${text}</h${level}>`
  }
  
  const rawHtml = marked(processed, { renderer })
  return DOMPurify.sanitize(rawHtml)
})
</script>
