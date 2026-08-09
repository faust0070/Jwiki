<template>
  <div class="flex flex-col items-center justify-center py-20 text-center">
    <div class="w-12 h-12 rounded-full bg-gray-100 flex items-center justify-center mb-4">
      <PhNotebook :size="24" class="text-muted" />
    </div>
    <h3 class="text-lg font-medium text-text-primary mb-1">{{ title }}</h3>
    <p class="text-sm text-muted max-w-sm">{{ description }}</p>
  </div>
</template>

<script setup>
import { PhNotebook } from '@phosphor-icons/vue'

defineProps({
  title: { type: String, default: 'No data' },
  description: { type: String, default: '' },
})
</script>
