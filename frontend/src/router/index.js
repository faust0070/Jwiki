import { createRouter, createWebHistory, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { guest: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'Dashboard', component: () => import('@/views/dashboard/Index.vue') },
      { path: 'articles', name: 'ArticleList', component: () => import('@/views/article/List.vue') },
      { path: 'articles/create', name: 'ArticleCreate', component: () => import('@/views/article/Edit.vue'), meta: { roles: ['ADMIN', 'EDITOR'] } },
      { path: 'articles/:id', name: 'ArticleDetail', component: () => import('@/views/article/Detail.vue') },
      { path: 'articles/:id/edit', name: 'ArticleEdit', component: () => import('@/views/article/Edit.vue'), meta: { roles: ['ADMIN', 'EDITOR'] } },
      { path: 'categories', name: 'Categories', component: () => import('@/views/category/Index.vue'), meta: { roles: ['ADMIN', 'EDITOR'] } },
      { path: 'tags', name: 'Tags', component: () => import('@/views/tag/Index.vue'), meta: { roles: ['ADMIN', 'EDITOR'] } },
      { path: 'users', name: 'Users', component: () => import('@/views/user/Index.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/profile/Index.vue') },
      { path: 'attachments', name: 'Attachments', component: () => import('@/views/attachment/Index.vue'), meta: { roles: ['ADMIN', 'EDITOR'] } },
      { path: 'search', name: 'Search', component: () => import('@/views/search/Index.vue') },
      { path: 'apply-editor', name: 'ApplyEditor', component: () => import('@/views/application/Apply.vue') },
      { path: 'editor-applications', name: 'EditorApplications', component: () => import('@/views/application/Review.vue'), meta: { roles: ['ADMIN'] } }
    ]
  }
]

const isElectron = window.location.protocol === 'file:'

const router = createRouter({
  history: isElectron ? createWebHashHistory() : createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.token) {
    return next({ name: 'Login' })
  }

  if (to.meta.guest && userStore.token) {
    return next({ name: 'Dashboard' })
  }

  if (to.meta.roles && !to.meta.roles.includes(userStore.role)) {
    return next({ name: 'Dashboard' })
  }

  next()
})

export default router
