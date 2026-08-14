<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ t('nav.users') }}</h1>
      <el-input v-model="keyword" :placeholder="t('common.search')" clearable style="width: 240px" @clear="loadData" @keyup.enter="loadData" />
    </div>

    <el-table :data="users" v-loading="loading" stripe>
      <el-table-column prop="username" :label="t('user.username')" />
      <el-table-column prop="nickname" :label="t('user.nickname')" />
      <el-table-column prop="email" :label="t('user.email')" />
      <el-table-column prop="role" :label="t('user.role')" width="140">
        <template #default="{ row }">
          <el-select v-model="row.role" size="small" style="width: 110px" @change="handleRoleChange(row)">
            <el-option label="Admin" value="ADMIN" />
            <el-option label="Editor" value="EDITOR" />
            <el-option :label="t('user.normalUser')" value="USER" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" :label="t('user.createTime')" width="170" />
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

    <div class="pagination">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { listUsers, updateUserRole, deleteUser } from '@/api/user'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const users = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const keyword = ref('')

async function loadData() {
  loading.value = true
  try {
    const res = await listUsers({ page: page.value, size: size.value, keyword: keyword.value || undefined })
    users.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

async function handleRoleChange(row) {
  await updateUserRole(row.id, row.role)
  ElMessage.success(t('common.success'))
}

async function handleDelete(id) {
  await deleteUser(id)
  ElMessage.success(t('common.success'))
  loadData()
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.pagination {
  margin-top: var(--jwiki-spacing-lg);
  display: flex;
  justify-content: flex-end;
}
</style>
