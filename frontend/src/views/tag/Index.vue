<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ t('nav.tags') }}</h1>
      <el-button type="primary" class="btn-primary" @click="dialogVisible = true">{{ t('tag.createTag') }}</el-button>
    </div>

    <div class="tag-grid">
      <div v-for="tag in tags" :key="tag.id" class="tag-card">
        <span class="tag-name">{{ tag.name }}</span>
        <el-popconfirm :title="t('common.confirmDelete')" @confirm="handleDelete(tag.id)">
          <template #reference>
            <el-button text type="danger" size="small" :icon="'Delete'" />
          </template>
        </el-popconfirm>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="t('tag.createTag')" width="400px">
      <el-form :model="form">
        <el-form-item :label="t('tag.name')">
          <el-input v-model="form.name" @keyup.enter="handleCreate" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" class="btn-primary" @click="handleCreate">{{ t('common.save') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { listTags, createTag, deleteTag } from '@/api/tag'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const tags = ref([])
const dialogVisible = ref(false)
const form = reactive({ name: '' })

async function loadData() {
  const res = await listTags()
  tags.value = res.data || []
}

async function handleCreate() {
  if (!form.name.trim()) return
  await createTag(form)
  ElMessage.success(t('common.success'))
  form.name = ''
  dialogVisible.value = false
  loadData()
}

async function handleDelete(id) {
  await deleteTag(id)
  ElMessage.success(t('common.success'))
  loadData()
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.tag-grid {
  display: flex;
  flex-wrap: wrap;
  gap: var(--jwiki-spacing-sm);
}

.tag-card {
  display: flex;
  align-items: center;
  gap: var(--jwiki-spacing-sm);
  padding: var(--jwiki-spacing-sm) var(--jwiki-spacing-md);
  border: 1px solid var(--jwiki-border);
  border-radius: var(--jwiki-radius);
  background: var(--jwiki-bg);
}

.tag-name {
  font-size: 14px;
  font-weight: 500;
}
</style>
