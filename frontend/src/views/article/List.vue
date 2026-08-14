<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ t('nav.articles') }}</h1>
      <el-button v-if="userStore.isEditor" type="primary" class="btn-primary" @click="$router.push('/articles/create')">
        {{ t('article.createArticle') }}
      </el-button>
    </div>

    <div class="filter-bar">
      <el-input v-model="keyword" :placeholder="t('common.search')" clearable style="width: 240px" @clear="loadData" @keyup.enter="loadData" />
      <el-select v-model="statusFilter" :placeholder="t('article.status')" clearable style="width: 140px" @change="loadData">
        <el-option :label="t('article.published')" value="PUBLISHED" />
        <el-option :label="t('article.draft')" value="DRAFT" />
      </el-select>
      <el-select v-model="categoryFilter" :placeholder="t('article.category')" clearable style="width: 160px" @change="loadData">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
    </div>

    <el-table :data="articles" v-loading="loading" stripe>
      <el-table-column prop="title" :label="t('article.title')" min-width="250">
        <template #default="{ row }">
          <router-link :to="`/articles/${row.id}`" class="article-link">{{ row.title }}</router-link>
        </template>
      </el-table-column>
      <el-table-column prop="authorName" :label="t('article.author')" width="120" />
      <el-table-column prop="categoryName" :label="t('article.category')" width="120" />
      <el-table-column prop="status" :label="t('article.status')" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PUBLISHED' ? 'success' : 'info'" size="small">
            {{ row.status === 'PUBLISHED' ? t('article.published') : t('article.draft') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" :label="t('article.views')" width="80" />
      <el-table-column prop="createTime" :label="t('article.createTime')" width="170" />
      <el-table-column v-if="userStore.isEditor" :label="t('common.edit')" width="140">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="$router.push(`/articles/${row.id}/edit`)">{{ t('common.edit') }}</el-button>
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
import { useUserStore } from '@/store/user'
import { listArticles, deleteArticle } from '@/api/article'
import { listCategories } from '@/api/category'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const userStore = useUserStore()
const articles = ref([])
const categories = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const keyword = ref('')
const statusFilter = ref('')
const categoryFilter = ref('')

async function loadData() {
  loading.value = true
  try {
    const res = await listArticles({
      page: page.value,
      size: size.value,
      keyword: keyword.value || undefined,
      status: statusFilter.value || undefined,
      categoryId: categoryFilter.value || undefined
    })
    articles.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

async function handleDelete(id) {
  await deleteArticle(id)
  ElMessage.success(t('common.success'))
  loadData()
}

onMounted(async () => {
  loadData()
  try {
    const catRes = await listCategories()
    categories.value = flattenCategories(catRes.data || [])
  } catch (e) {}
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
.filter-bar {
  display: flex;
  gap: var(--jwiki-spacing-sm);
  margin-bottom: var(--jwiki-spacing-md);
}

.article-link {
  font-weight: 500;
  color: var(--jwiki-text);
  &:hover { color: var(--jwiki-accent); }
}

.pagination {
  margin-top: var(--jwiki-spacing-lg);
  display: flex;
  justify-content: flex-end;
}
</style>
