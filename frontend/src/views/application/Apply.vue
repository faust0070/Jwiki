<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ t('application.applyTitle') }}</h1>
    </div>

    <div class="card apply-form" v-if="userStore.role === 'USER'">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item :label="t('application.reason')" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="4" :placeholder="t('application.reasonPlaceholder')" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="btn-primary" :loading="submitting" @click="handleSubmit">
            {{ t('application.submit') }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="card" v-else>
      <el-result icon="success" :title="t('application.alreadyEditor')" />
    </div>

    <div class="section" v-if="myApplications.length > 0">
      <h2 class="section-title">{{ t('application.myHistory') }}</h2>
      <el-table :data="myApplications" stripe>
        <el-table-column prop="reason" :label="t('application.reason')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" :label="t('application.status')" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewComment" :label="t('application.reviewComment')" width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" :label="t('application.applyTime')" width="170" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/store/user'
import { applyEditor, listMyApplications } from '@/api/editorApplication'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const userStore = useUserStore()
const formRef = ref()
const submitting = ref(false)
const myApplications = ref([])

const form = reactive({ reason: '' })
const rules = {
  reason: [{ required: true, message: 'Required', trigger: 'blur' }]
}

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

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await applyEditor(form)
    ElMessage.success(t('common.success'))
    form.reason = ''
    loadMyApplications()
  } finally {
    submitting.value = false
  }
}

async function loadMyApplications() {
  try {
    const res = await listMyApplications()
    myApplications.value = res.data || []
  } catch (e) {
    myApplications.value = []
  }
}

onMounted(loadMyApplications)
</script>

<style scoped lang="scss">
.apply-form {
  max-width: 600px;
  margin-bottom: var(--jwiki-spacing-xl);
}

.section {
  margin-top: var(--jwiki-spacing-xl);
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: var(--jwiki-spacing-md);
}
</style>
