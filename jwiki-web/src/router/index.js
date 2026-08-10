import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/home/HomeView.vue'),
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/user/Login.vue'),
    meta: { guest: true },
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/user/Register.vue'),
    meta: { guest: true },
  },
  {
    path: '/article/:id',
    name: 'articleDetail',
    component: () => import('@/views/article/ArticleDetail.vue'),
  },
  {
    path: '/category/:id',
    name: 'categoryArticles',
    component: () => import('@/views/category/CategoryArticles.vue'),
  },
  {
    path: '/admin',
    component: () => import('@/views/layout/MainLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/admin/articles',
    children: [
      {
        path: 'articles',
        name: 'articleList',
        component: () => import('@/views/article/ArticleList.vue'),
        meta: { roles: ['EDITOR', 'ADMIN'] },
      },
      {
        path: 'articles/new',
        name: 'articleCreate',
        component: () => import('@/views/article/ArticleEdit.vue'),
        meta: { roles: ['EDITOR', 'ADMIN'] },
      },
      {
        path: 'articles/:id/edit',
        name: 'articleEdit',
        component: () => import('@/views/article/ArticleEdit.vue'),
        meta: { roles: ['EDITOR', 'ADMIN'] },
      },
      {
        path: 'categories',
        name: 'categoryManage',
        component: () => import('@/views/category/CategoryManage.vue'),
        meta: { roles: ['EDITOR', 'ADMIN'] },
      },
      {
        path: 'tags',
        name: 'tagManage',
        component: () => import('@/views/tag/TagManage.vue'),
        meta: { roles: ['EDITOR', 'ADMIN'] },
      },
      {
        path: 'users',
        name: 'userManage',
        component: () => import('@/views/user/UserManage.vue'),
        meta: { roles: ['ADMIN'] },
      },
      {
        path: 'profile',
        name: 'profile',
        component: () => import('@/views/user/ProfileView.vue'),
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'notFound',
    component: () => import('@/views/error/NotFound.vue'),
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  if (userStore.token && !userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch {
      userStore.logout()
    }
  }

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }

  if (to.meta.guest && userStore.isLoggedIn) {
    return next('/')
  }

  if (to.meta.roles && to.meta.roles.length > 0) {
    if (!userStore.role || !to.meta.roles.includes(userStore.role)) {
      return next('/')
    }
  }

  next()
})

export default router
