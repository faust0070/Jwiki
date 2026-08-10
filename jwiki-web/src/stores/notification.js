import { defineStore } from 'pinia'
import { ref } from 'vue'

let id = 0

export const useNotifyStore = defineStore('notify', () => {
  const toasts = ref([])

  function add(message, type = 'info', duration = 3000) {
    const item = { id: ++id, message, type, duration }
    toasts.value.push(item)
    if (duration > 0) {
      setTimeout(() => remove(item.id), duration)
    }
  }

  function remove(toastId) {
    toasts.value = toasts.value.filter(t => t.id !== toastId)
  }

  function success(message) { add(message, 'success') }
  function error(message) { add(message, 'error', 5000) }
  function warn(message) { add(message, 'warn', 4000) }

  return { toasts, add, remove, success, error, warn }
})
