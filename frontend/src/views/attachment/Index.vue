<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ t('nav.attachments') }}</h1>
      <el-upload :show-file-list="false" :before-upload="handleUpload">
        <el-button type="primary" class="btn-primary">{{ t('attachment.upload') }}</el-button>
      </el-upload>
    </div>

    <el-table :data="attachments" v-loading="loading" stripe>
      <el-table-column prop="fileName" :label="t('attachment.fileName')" />
      <el-table-column prop="fileSize" :label="t('attachment.fileSize')" width="120">
        <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
      </el-table-column>
      <el-table-column prop="fileType" :label="t('attachment.fileType')" width="150" />
      <el-table-column prop="uploaderName" :label="t('attachment.uploader')" width="120" />
      <el-table-column prop="createTime" :label="t('attachment.uploadTime')" width="170" />
      <el-table-column :label="t('common.edit')" width="80">
        <template #default="{ row }">
          <el-popconfirm :title="t('common.confirmDelete')" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button text type="danger" size="small">{{ t('common.delete') }}</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { uploadAttachment, deleteAttachment } from '@/api/attachment'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const { t } = useI18n()
const attachments = ref([])
const loading = ref(false)

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/attachments')
    attachments.value = res.data || []
  } catch (e) {
    attachments.value = []
  } finally {
    loading.value = false
  }
}

async function handleUpload(file) {
  await uploadAttachment(file)
  ElMessage.success(t('common.success'))
  loadData()
  return false
}

async function handleDelete(id) {
  await deleteAttachment(id)
  ElMessage.success(t('common.success'))
  loadData()
}

function formatSize(bytes) {
  if (!bytes) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let i = 0
  let size = bytes
  while (size >= 1024 && i < units.length - 1) {
    size /= 1024
    i++
  }
  return `${size.toFixed(1)} ${units[i]}`
}

onMounted(loadData)
</script>
