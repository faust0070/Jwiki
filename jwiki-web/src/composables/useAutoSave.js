import { ref, onMounted, onUnmounted, watch, computed } from 'vue'

export function useAutoSave(form, articleIdGetter = null) {
  const AUTO_SAVE_INTERVAL = 30000 // 30 seconds

  const storageKey = computed(() => {
    const id = typeof articleIdGetter === 'function' ? articleIdGetter() : articleIdGetter
    return id ? `jwiki-draft-${id}` : 'jwiki-draft-new'
  })

  const hasDraft = ref(false)
  const lastSaved = ref(null)
  let saveTimer = null
  let throttleTimer = null
  let prevKey = storageKey.value

  // Save to localStorage (throttled when called from watch)
  function saveDraft() {
    if (!form.value.title && !form.value.content) {
      clearDraft()
      return
    }

    const draft = {
      ...form.value,
      savedAt: new Date().toISOString()
    }

    try {
      localStorage.setItem(storageKey.value, JSON.stringify(draft))
      hasDraft.value = true
      lastSaved.value = new Date()
    } catch (e) {
      console.error('Failed to save draft:', e)
    }
  }

  // Throttled save for watch handler (max once per 5 seconds)
  function throttledSave() {
    if (throttleTimer) return
    saveDraft()
    throttleTimer = setTimeout(() => { throttleTimer = null }, 5000)
  }

  // Load from localStorage
  function loadDraft() {
    try {
      const stored = localStorage.getItem(storageKey.value)
      if (!stored) return null

      const draft = JSON.parse(stored)
      // Check if draft is older than 7 days
      const draftAge = Date.now() - new Date(draft.savedAt).getTime()
      const sevenDays = 7 * 24 * 60 * 60 * 1000

      if (draftAge > sevenDays) {
        clearDraft()
        return null
      }

      return draft
    } catch (e) {
      console.error('Failed to load draft:', e)
      return null
    }
  }

  // Clear draft from localStorage
  function clearDraft() {
    try {
      localStorage.removeItem(storageKey.value)
      hasDraft.value = false
      lastSaved.value = null
    } catch (e) {
      console.error('Failed to clear draft:', e)
    }
  }

  // Restore draft to form
  function restoreDraft() {
    const draft = loadDraft()
    if (draft) {
      form.value = {
        title: draft.title || '',
        content: draft.content || '',
        summary: draft.summary || '',
        categoryId: draft.categoryId || null,
        status: draft.status || 'DRAFT',
        tagIds: draft.tagIds || []
      }
      hasDraft.value = true
      return true
    }
    return false
  }

  // Check if draft exists on mount
  function checkDraft() {
    const draft = loadDraft()
    hasDraft.value = !!draft
  }

  // Start auto-save timer
  function startAutoSave() {
    stopAutoSave()
    saveTimer = setInterval(saveDraft, AUTO_SAVE_INTERVAL)
  }

  // Stop auto-save timer
  function stopAutoSave() {
    if (saveTimer) {
      clearInterval(saveTimer)
      saveTimer = null
    }
  }

  // Watch for form changes and save (throttled)
  watch(form, () => {
    throttledSave()
  }, { deep: true })

  // Watch for storageKey changes and clean up old key
  watch(storageKey, (newKey, oldKey) => {
    if (newKey !== oldKey) {
      try { localStorage.removeItem(oldKey) } catch {}
      prevKey = newKey
    }
  })

  onMounted(() => {
    checkDraft()
    startAutoSave()
  })

  onUnmounted(() => {
    stopAutoSave()
    if (throttleTimer) { clearTimeout(throttleTimer); throttleTimer = null }
  })

  return {
    hasDraft,
    lastSaved,
    saveDraft,
    loadDraft,
    clearDraft,
    restoreDraft,
    startAutoSave,
    stopAutoSave
  }
}
