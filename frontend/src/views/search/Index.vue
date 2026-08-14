<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ t('nav.search') }}: {{ query }}</h1>
    </div>

    <el-table :data="results" v-loading="loading" stripe>
      <el-table-column prop="title" :label="t('article.title')" min-width="300">
        <template #default="{ row }">
          <router-link :to="`/articles/${row.id}`" class="search-link">{{ row.title }}</router-link>
        </template>
      </el-table-column>
      <el-table-column prop="summary" :label="t('article.summary')" min-width="300">
        <template #default="{ row }">
          <span class="summary-text">{{ row.summary || (row.content || '').substring(0, 100) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="authorName" :label="t('article.author')" width="120" />
      <el-table-column prop="createTime" :label="t('article.createTime')" width="170" />
    </el-table>

    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>

    <el-empty v-if="!loading && results.length === 0" :description="t('common.noData')" />
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { listArticles } from '@/api/article'

const { t } = useI18n()
const route = useRoute()
const results = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const query = ref('')

async function loadData() {
  query.value = route.query.q || ''
  if (!query.value) return
  loading.value = true
  try {
    const res = await listArticles({ page: page.value, size: size.value, keyword: query.value, status: 'PUBLISHED' })
    results.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

watch(() => route.query.q, () => {
  page.value = 1
  loadData()
})

onMounted(loadData)
</script>

<style scoped lang="scss">
.search-link {
  font-weight: 600;
  color: var(--jwiki-text);
  &:hover { color: var(--jwiki-accent); }
}

.summary-text {
  font-size: 13px;
  color: var(--jwiki-text-secondary);
}

.pagination {
  margin-top: var(--jwiki-spacing-lg);
  display: flex;
  justify-content: flex-end;
}
</style>
