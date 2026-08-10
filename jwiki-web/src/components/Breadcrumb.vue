<template>
  <nav class="flex items-center gap-2 text-sm text-muted dark:text-white/50 mb-3">
    <router-link to="/" class="hover:text-text-primary dark:hover:text-white">{{ $t('breadcrumb.home') }}</router-link>
    <template v-for="(item, index) in items" :key="index">
      <span>/</span>
      <router-link v-if="item.to" :to="item.to" class="hover:text-text-primary dark:hover:text-white">{{ item.label }}</router-link>
      <span v-else>{{ item.label }}</span>
    </template>
  </nav>
</template>

<script setup>
defineProps({
  items: { type: Array, default: () => [] }
})
</script>
