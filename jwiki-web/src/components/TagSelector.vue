<template>
  <div ref="containerRef" class="relative">
    <label class="label">{{ $t('tag.selectTags') }}</label>
    <div class="input-field flex flex-wrap gap-1.5 min-h-[38px] cursor-pointer" @click="toggleDropdown">
      <span v-for="tag in selectedTags" :key="tag.id" class="inline-flex items-center gap-1 px-2 py-0.5 bg-gray-100 dark:bg-white/10 rounded text-xs text-text-primary dark:text-white">
        {{ tag.name }}
        <button class="hover:text-red-500" @click.stop="removeTag(tag.id)">×</button>
      </span>
      <span v-if="selectedTags.length === 0" class="text-muted/40 text-sm">{{ $t('tag.selectTags') }}</span>
    </div>
    <div v-if="showDropdown" class="absolute z-20 mt-1 w-full bg-white dark:bg-[#1a1a1a] border border-border dark:border-white/10 rounded-lg shadow-lg max-h-48 overflow-auto">
      <div v-if="allTags.length === 0" class="px-3 py-2 text-sm text-muted dark:text-white/50">{{ $t('tag.noTags') }}</div>
      <div v-for="tag in allTags" :key="tag.id" class="px-3 py-2 text-sm hover:bg-gray-50 dark:hover:bg-white/5 cursor-pointer flex items-center justify-between" @click="toggleTag(tag)">
        <span class="text-text-primary dark:text-white">{{ tag.name }}</span>
        <span v-if="isSelected(tag.id)" class="text-text-primary">✓</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { tagApi } from '@/api/tag'

const props = defineProps({
  modelValue: { type: Array, default: () => [] }
})
const emit = defineEmits(['update:modelValue'])

const allTags = ref([])
const showDropdown = ref(false)
const containerRef = ref(null)

const selectedTags = computed(() => {
  return allTags.value.filter(t => props.modelValue.includes(t.id))
})

function isSelected(id) {
  return props.modelValue.includes(id)
}

function toggleDropdown() {
  showDropdown.value = !showDropdown.value
}

function handleClickOutside(event) {
  if (containerRef.value && !containerRef.value.contains(event.target)) {
    showDropdown.value = false
  }
}

function toggleTag(tag) {
  const ids = [...props.modelValue]
  const idx = ids.indexOf(tag.id)
  if (idx >= 0) {
    ids.splice(idx, 1)
  } else {
    ids.push(tag.id)
  }
  emit('update:modelValue', ids)
}

function removeTag(id) {
  const ids = props.modelValue.filter(i => i !== id)
  emit('update:modelValue', ids)
}

async function fetchTags() {
  try {
    const res = await tagApi.getList()
    allTags.value = res.data || []
  } catch { allTags.value = [] }
}

onMounted(() => {
  fetchTags()
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>
