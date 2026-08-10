<template>
  <div class="fixed top-4 right-4 z-[100] flex flex-col gap-2 pointer-events-none">
    <div
      v-for="toast in notify.toasts"
      :key="toast.id"
      class="pointer-events-auto px-4 py-2.5 rounded-lg text-sm shadow-lg border backdrop-blur-sm transition-all duration-300 max-w-sm"
      :class="toastClass(toast.type)"
      @click="notify.remove(toast.id)"
    >
      <div class="flex items-center gap-2">
        <PhCheckCircle v-if="toast.type === 'success'" :size="16" />
        <PhXCircle v-else-if="toast.type === 'error'" :size="16" />
        <PhWarning v-else-if="toast.type === 'warn'" :size="16" />
        <PhInfo v-else :size="16" />
        <span>{{ toast.message }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useNotifyStore } from '@/stores/notification'
import { PhCheckCircle, PhXCircle, PhWarning, PhInfo } from '@phosphor-icons/vue'

const notify = useNotifyStore()

function toastClass(type) {
  switch (type) {
    case 'success': return 'bg-white dark:bg-[#1a3a1a] border-[#5FD96A]/30 text-[#346538] dark:text-[#5FD96A]'
    case 'error': return 'bg-white dark:bg-[#3a1a1a] border-red-300/30 text-red-700 dark:text-red-400'
    case 'warn': return 'bg-white dark:bg-[#3a301a] border-[#F5D33B]/30 text-[#956400] dark:text-[#F5D33B]'
    default: return 'bg-white dark:bg-[#1a1a3a] border-blue-300/30 text-blue-700 dark:text-blue-400'
  }
}
</script>
