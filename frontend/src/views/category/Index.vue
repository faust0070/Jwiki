<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ t('nav.categories') }}</h1>
      <el-button type="primary" class="btn-primary" @click="openDialog()">{{ t('category.createCategory') }}</el-button>
    </div>

    <el-table :data="categories" row-key="id" :tree-props="{ children: 'children' }" v-loading="loading" stripe>
      <el-table-column prop="name" :label="t('category.name')" />
      <el-table-column prop="description" :label="t('category.description')" />
      <el-table-column prop="sortOrder" :label="t('category.sortOrder')" width="100" />
      <el-table-column :label="t('common.edit')" width="160">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openDialog(row)">{{ t('common.edit') }}</el-button>
          <el-popconfirm :title="t('common.confirmDelete')" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button text type="danger" size="small">{{ t('common.delete') }}</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? t('common.edit') : t('category.createCategory')" width="480px">
      <el-form :model="form" label-position="top">
        <el-form-item :label="t('category.name')">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item :label="t('category.description')">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item :label="t('category.parent')">
          <el-select v-model="form.parentId" :placeholder="t('category.rootCategory')" clearable style="width: 100%">
            <el-option :label="t('category.rootCategory')" :value="0" />
            <el-option v-for="c in flatCategories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('category.sortOrder')">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" class="btn-primary" @click="handleSave">{{ t('common.save') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { listCategories, createCategory, updateCategory, deleteCategory } from '@/api/category'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const categories = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editingId = ref(null)

const form = reactive({ name: '', description: '', parentId: 0, sortOrder: 0 })

const flatCategories = computed(() => {
  const result = []
  function flatten(list) {
    for (const c of list) {
      result.push(c)
      if (c.children?.length) flatten(c.children)
    }
  }
  flatten(categories.value)
  return result
})

async function loadData() {
  loading.value = true
  try {
    const res = await listCategories()
    categories.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    editingId.value = row.id
    form.name = row.name
    form.description = row.description || ''
    form.parentId = row.parentId || 0
    form.sortOrder = row.sortOrder || 0
  } else {
    editingId.value = null
    form.name = ''
    form.description = ''
    form.parentId = 0
    form.sortOrder = 0
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (editingId.value) {
    await updateCategory(editingId.value, form)
  } else {
    await createCategory(form)
  }
  ElMessage.success(t('common.success'))
  dialogVisible.value = false
  loadData()
}

async function handleDelete(id) {
  await deleteCategory(id)
  ElMessage.success(t('common.success'))
  loadData()
}

onMounted(loadData)
</script>
