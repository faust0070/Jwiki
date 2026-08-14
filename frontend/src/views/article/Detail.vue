<template>
  <div class="page-container" v-loading="loading">
    <template v-if="article">
      <div class="article-header">
        <h1 class="article-title">{{ article.title }}</h1>
        <div class="article-meta">
          <span>{{ article.authorName }}</span>
          <span>{{ article.createTime }}</span>
          <span>{{ article.viewCount }} {{ t('article.views') }}</span>
          <el-tag v-if="article.status === 'PUBLISHED'" type="success" size="small">{{ t('article.published') }}</el-tag>
          <el-tag v-else type="info" size="small">{{ t('article.draft') }}</el-tag>
          <el-tag v-for="tag in article.tags" :key="tag.id" size="small" class="tag-item">{{ tag.name }}</el-tag>
        </div>
        <div class="article-actions" v-if="userStore.isEditor">
          <el-button type="primary" class="btn-primary" @click="$router.push(`/articles/${article.id}/edit`)">
            {{ t('common.edit') }}
          </el-button>
        </div>
      </div>

      <div class="article-content card">
        <MdPreview :modelValue="article.content || ''" />
      </div>

      <div class="section">
        <div class="section-header">
          <h2 class="section-title">{{ t('article.versions') }}</h2>
        </div>
        <el-timeline>
          <el-timeline-item v-for="v in versions" :key="v.id" :timestamp="v.createTime" placement="top">
            <div class="version-item">
              <strong>{{ t('article.version') }} {{ v.versionNo }}</strong>
              <span class="version-editor">{{ v.editorName }}</span>
              <span v-if="v.changeLog" class="version-log">{{ v.changeLog }}</span>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>

      <div class="section">
        <h2 class="section-title">{{ t('article.comments') }}</h2>
        <div v-if="userStore.token" class="comment-form">
          <el-input v-model="commentText" type="textarea" :rows="3" :placeholder="t('article.addComment')" />
          <el-button type="primary" class="btn-primary" style="margin-top: 8px" @click="handleComment">{{ t('common.confirm') }}</el-button>
        </div>
        <div class="comment-list">
          <div v-for="c in comments" :key="c.id" class="comment-item">
            <div class="comment-header">
              <el-avatar :size="24">{{ c.userName?.charAt(0) }}</el-avatar>
              <span class="comment-author">{{ c.userName }}</span>
              <span class="comment-time">{{ c.createTime }}</span>
              <el-popconfirm v-if="userStore.isEditor || c.userId === userStore.userId" :title="t('common.confirmDelete')" @confirm="handleDeleteComment(c.id)">
                <template #reference>
                  <el-button text type="danger" size="small">{{ t('common.delete') }}</el-button>
                </template>
              </el-popconfirm>
            </div>
            <div class="comment-content">{{ c.content }}</div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/store/user'
import { getArticle, getArticleVersions, listComments, createComment, deleteComment } from '@/api/article'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const route = useRoute()
const userStore = useUserStore()
const article = ref(null)
const versions = ref([])
const comments = ref([])
const commentText = ref('')
const loading = ref(false)

async function loadData() {
  const id = route.params.id
  loading.value = true
  try {
    const [artRes, verRes, comRes] = await Promise.all([
      getArticle(id),
      getArticleVersions(id),
      listComments(id)
    ])
    article.value = artRes.data
    versions.value = verRes.data || []
    comments.value = comRes.data || []
  } finally {
    loading.value = false
  }
}

async function handleComment() {
  if (!commentText.value.trim()) return
  await createComment(route.params.id, { content: commentText.value })
  commentText.value = ''
  ElMessage.success(t('common.success'))
  loadData()
}

async function handleDeleteComment(id) {
  await deleteComment(id)
  ElMessage.success(t('common.success'))
  loadData()
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.article-header {
  margin-bottom: var(--jwiki-spacing-lg);
}

.article-title {
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -1px;
  line-height: 1.2;
  margin-bottom: var(--jwiki-spacing-sm);
}

.article-meta {
  display: flex;
  align-items: center;
  gap: var(--jwiki-spacing-md);
  font-size: 13px;
  color: var(--jwiki-text-secondary);
  margin-bottom: var(--jwiki-spacing-sm);
}

.tag-item {
  margin-left: var(--jwiki-spacing-xs);
}

.article-actions {
  margin-top: var(--jwiki-spacing-md);
}

.article-content {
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

.version-item {
  display: flex;
  align-items: center;
  gap: var(--jwiki-spacing-sm);
}

.version-editor {
  color: var(--jwiki-text-secondary);
  font-size: 13px;
}

.version-log {
  color: var(--jwiki-text-tertiary);
  font-size: 13px;
}

.comment-form {
  margin-bottom: var(--jwiki-spacing-lg);
  max-width: 600px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: var(--jwiki-spacing-md);
}

.comment-item {
  padding: var(--jwiki-spacing-md);
  border: 1px solid var(--jwiki-border);
  border-radius: var(--jwiki-radius);
}

.comment-header {
  display: flex;
  align-items: center;
  gap: var(--jwiki-spacing-sm);
  margin-bottom: var(--jwiki-spacing-sm);
}

.comment-author {
  font-weight: 600;
  font-size: 14px;
}

.comment-time {
  font-size: 12px;
  color: var(--jwiki-text-tertiary);
}

.comment-content {
  font-size: 14px;
  line-height: 1.6;
}
</style>
