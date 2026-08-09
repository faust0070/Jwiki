<template>
  <div class="flex h-screen bg-canvas dark:bg-[#0f0f0f]">
    <AppSidebar />
    <div class="flex-1 flex flex-col min-w-0">
      <AppNavbar />
      <main class="flex-1 overflow-auto p-8">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import AppSidebar from '@/components/AppSidebar.vue'
import AppNavbar from '@/components/AppNavbar.vue'
</script>
