<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ isEdit ? t('article.editArticle') : t('article.createArticle') }}</h1>
    </div>

    <el-form :model="form" label-position="top">
      <el-form-item :label="t('article.title')">
        <el-input v-model="form.title" size="large" />
      </el-form-item>

      <el-form-item :label="t('article.summary')">
        <el-input v-model="form.summary" type="textarea" :rows="2" />
      </el-form-item>

      <div class="form-row">
        <el-form-item :label="t('article.category')" style="flex: 1">
          <el-select v-model="form.categoryId" :placeholder="t('article.category')" clearable style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('article.tags')" style="flex: 1">
          <el-select v-model="form.tagIds" multiple :placeholder="t('article.tags')" style="width: 100%">
            <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
          </el-select>
        </el-form-item>
      </div>

      <el-form-item :label="t('article.content')">
        <MdEditor v-model="form.content" style="height: 500px" :language="localeStore.locale === 'zh-CN' ? 'zh-CN' : 'en-US'" />
      </el-form-item>

      <el-form-item :label="t('article.changeLog')">
        <el-input v-model="form.changeLog" :placeholder="t('article.changeLog')" />
      </el-form-item>

      <div class="form-actions">
        <el-button @click="$router.back()">{{ t('common.cancel') }}</el-button>
        <el-button class="btn-primary" type="primary" :loading="saving" @click="handleSave('DRAFT')">{{ t('article.saveDraft') }}</el-button>
        <el-button class="btn-primary" type="primary" :loading="saving" @click="handleSave('PUBLISHED')">{{ t('article.publish') }}</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useLocaleStore } from '@/store/locale'
import { getArticle, createArticle, updateArticle } from '@/api/article'
import { listCategories } from '@/api/category'
import { listTags } from '@/api/tag'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const localeStore = useLocaleStore()
const isEdit = computed(() => !!route.params.id)
const saving = ref(false)
const categories = ref([])
const tags = ref([])

const form = reactive({
  title: '',
  content: '',
  summary: '',
  categoryId: null,
  tagIds: [],
  changeLog: ''
})

async function handleSave(status) {
  if (!form.title.trim()) {
    ElMessage.warning('Title is required')
    return
  }
  saving.value = true
  try {
    const data = { ...form, status }
    if (isEdit.value) {
      await updateArticle(route.params.id, data)
    } else {
      const res = await createArticle(data)
      router.replace(`/articles/${res.data.id}/edit`)
    }
    ElMessage.success(t('common.success'))
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  const [catRes, tagRes] = await Promise.all([listCategories(), listTags()])
  categories.value = flattenCategories(catRes.data || [])
  tags.value = tagRes.data || []

  if (isEdit.value) {
    const res = await getArticle(route.params.id)
    const a = res.data
    form.title = a.title
    form.content = a.content || ''
    form.summary = a.summary || ''
    form.categoryId = a.categoryId
    form.tagIds = (a.tags || []).map(t => t.id)
  }
})

function flattenCategories(cats, result = []) {
  for (const c of cats) {
    result.push(c)
    if (c.children?.length) flattenCategories(c.children, result)
  }
  return result
}
</script>

<style scoped lang="scss">
.form-row {
  display: flex;
  gap: var(--jwiki-spacing-md);
}

.form-actions {
  display: flex;
  gap: var(--jwiki-spacing-sm);
  justify-content: flex-end;
  margin-top: var(--jwiki-spacing-lg);
}
</style>
