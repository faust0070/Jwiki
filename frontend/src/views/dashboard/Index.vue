<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">{{ t('dashboard.welcome') }}, {{ userStore.nickname }}</h1>
    </div>

    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-value">{{ stats.articles }}</div>
        <div class="stat-label">{{ t('dashboard.totalArticles') }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.users }}</div>
        <div class="stat-label">{{ t('dashboard.totalUsers') }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.categories }}</div>
        <div class="stat-label">{{ t('dashboard.totalCategories') }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.tags }}</div>
        <div class="stat-label">{{ t('dashboard.totalTags') }}</div>
      </div>
    </div>

    <div class="section">
      <h2 class="section-title">{{ t('dashboard.recentArticles') }}</h2>
      <el-table :data="recentArticles" stripe>
        <el-table-column prop="title" :label="t('article.title')" />
        <el-table-column prop="authorName" :label="t('article.author')" width="150" />
        <el-table-column prop="status" :label="t('article.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'PUBLISHED' ? 'success' : 'info'" size="small">
              {{ row.status === 'PUBLISHED' ? t('article.published') : t('article.draft') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" :label="t('article.views')" width="80" />
        <el-table-column prop="createTime" :label="t('article.createTime')" width="180" />
        <el-table-column width="80">
          <template #default="{ row }">
            <router-link :to="`/articles/${row.id}`">
              <el-button text type="primary" size="small">{{ t('common.edit') }}</el-button>
            </router-link>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/store/user'
import { listArticles } from '@/api/article'
import { listUsers } from '@/api/user'
import { listCategories } from '@/api/category'
import { listTags } from '@/api/tag'

const { t } = useI18n()
const userStore = useUserStore()
const stats = ref({ articles: 0, users: 0, categories: 0, tags: 0 })
const recentArticles = ref([])

onMounted(async () => {
  try {
    const [artRes, catRes, tagRes] = await Promise.all([
      listArticles({ page: 1, size: 10 }),
      listCategories(),
      listTags()
    ])
    stats.value.articles = artRes.data?.total || 0
    stats.value.categories = catRes.data?.length || 0
    stats.value.tags = tagRes.data?.length || 0
    recentArticles.value = artRes.data?.records || []

    if (userStore.isAdmin) {
      const userRes = await listUsers({ page: 1, size: 1 })
      stats.value.users = userRes.data?.total || 0
    }
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped lang="scss">
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--jwiki-spacing-md);
  margin-bottom: var(--jwiki-spacing-xl);
}

.stat-card {
  background: var(--jwiki-bg);
  border: 1px solid var(--jwiki-border);
  border-radius: var(--jwiki-radius);
  padding: var(--jwiki-spacing-lg);
}

.stat-value {
  font-size: 36px;
  font-weight: 800;
  letter-spacing: -2px;
  line-height: 1;
  color: var(--jwiki-text);
}

.stat-label {
  font-size: 13px;
  color: var(--jwiki-text-secondary);
  margin-top: var(--jwiki-spacing-sm);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.section {
  margin-top: var(--jwiki-spacing-xl);
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: var(--jwiki-spacing-md);
  letter-spacing: -0.3px;
}
</style>
