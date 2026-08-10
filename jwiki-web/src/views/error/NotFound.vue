<template>
  <div class="min-h-screen flex items-center justify-center bg-canvas dark:bg-[#0f0f0f] px-4 transition-colors">
    <div class="text-center">
      <h1 class="text-6xl font-semibold tracking-tight text-text-primary dark:text-white mb-4">404</h1>
      <p class="text-muted dark:text-white/50 mb-8">{{ $t('error.notFound') }}</p>
      <router-link to="/" class="btn-primary">{{ $t('error.backHome') }}</router-link>
    </div>
  </div>
</template>
