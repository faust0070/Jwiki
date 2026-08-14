<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ t('application.reviewTitle') }}</h1>
    </div>

    <el-table :data="applications" v-loading="loading" stripe>
      <el-table-column prop="userNickname" :label="t('user.nickname')" width="120" />
      <el-table-column prop="userName" :label="t('user.username')" width="120" />
      <el-table-column prop="reason" :label="t('application.reason')" min-width="200" show-overflow-tooltip />
      <el-table-column prop="status" :label="t('application.status')" width="110">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reviewComment" :label="t('application.reviewComment')" width="180" show-overflow-tooltip />
      <el-table-column prop="createTime" :label="t('application.applyTime')" width="170" />
      <el-table-column :label="t('common.edit')" width="200" v-if="true">
        <template #default="{ row }">
          <template v-if="row.status === 'PENDING'">
            <el-button text type="success" size="small" @click="openReview(row, 'approve')">{{ t('application.approve') }}</el-button>
            <el-button text type="danger" size="small" @click="openReview(row, 'reject')">{{ t('application.reject') }}</el-button>
          </template>
          <span v-else class="text-muted">{{ row.reviewerName || '-' }}</span>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="reviewAction === 'approve' ? t('application.approve') : t('application.reject')" width="480px">
      <el-form label-position="top">
        <el-form-item :label="t('application.reviewComment')">
          <el-input v-model="reviewComment" type="textarea" :rows="3" :placeholder="t('application.reviewCommentPlaceholder')" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button :type="reviewAction === 'approve' ? 'success' : 'danger'" :loading="reviewing" @click="handleReview">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { listAllApplications, approveApplication, rejectApplication } from '@/api/editorApplication'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const applications = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const reviewing = ref(false)
const reviewAction = ref('approve')
const reviewComment = ref('')
const currentApp = ref(null)

function statusType(s) {
  if (s === 'APPROVED') return 'success'
  if (s === 'REJECTED') return 'danger'
  return 'warning'
}

function statusLabel(s) {
  if (s === 'APPROVED') return t('application.approved')
  if (s === 'REJECTED') return t('application.rejected')
  return t('application.pending')
}

function openReview(row, action) {
  currentApp.value = row
  reviewAction.value = action
  reviewComment.value = ''
  dialogVisible.value = true
}

async function handleReview() {
  reviewing.value = true
  try {
    const data = { reviewComment: reviewComment.value }
    if (reviewAction.value === 'approve') {
      await approveApplication(currentApp.value.id, data)
    } else {
      await rejectApplication(currentApp.value.id, data)
    }
    ElMessage.success(t('common.success'))
    dialogVisible.value = false
    loadData()
  } finally {
    reviewing.value = false
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await listAllApplications()
    applications.value = res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.text-muted {
  color: var(--jwiki-text-tertiary);
  font-size: 13px;
}
</style>
