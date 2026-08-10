# 前端绑定逻辑问题修复计划

## 一、审查发现

通过审查前端组件的绑定逻辑，发现以下 6 个问题：

---

### Issue 1: TagSelector 下拉框无法通过点击外部关闭 🔴
**文件**: `jwiki-web/src/components/TagSelector.vue`
**问题**: 下拉框通过 `@click="toggleDropdown"` 打开，但没有注册点击外部关闭的逻辑。用户打开下拉后，只能通过再次点击输入框或选择一个标签来关闭，体验很差。
**修复**: 添加 `click-outside` 指令或在 `onMounted` 中注册 `document.addEventListener('click', ...)` 监听，点击外部时关闭下拉。

---

### Issue 2: 首页不处理 tagId 查询参数 🔴
**文件**: `jwiki-web/src/views/home/HomeView.vue`
**问题**: `ArticleDetail.vue` 和 `TagCloud.vue` 中，标签链接指向 `/?tagId=xxx`，但 `HomeView.vue` 完全没有读取 `tagId` 查询参数，也没有按标签筛选文章的逻辑。标签点击后跳转到首页，但文章列表没有任何变化，标签筛选完全失效。
**修复**: 
- 在 `HomeView.vue` 中读取 `route.query.tagId`
- 将 `tagId` 传递给 API 请求参数
- 后端 `ArticleQueryDTO` 已支持 `categoryId` 筛选，需要新增 `tagId` 筛选支持
- 后端 `ArticleServiceImpl.pageQuery()` 中根据 `tagId` 查询关联的 `article_id` 列表并加入查询条件

---

### Issue 3: ArticleDetail 面包屑分类链接指向错误 🔴
**文件**: `jwiki-web/src/views/article/ArticleDetail.vue`
**问题**: 面包屑中分类链接为 `/?categoryId=xxx`，但首页 `HomeView.vue` 不支持 `categoryId` 查询参数。正确链接应为 `/category/{id}`（已有对应路由和页面）。
**修复**: 将 `to` 改为 `` `/category/${article.value.categoryId}` ``

---

### Issue 4: useAutoSave 在编辑模式下存储键不匹配 🟡
**文件**: `jwiki-web/src/composables/useAutoSave.js`
**问题**: `ArticleEdit.vue` 传入 `() => route.params.id` 作为 articleIdGetter。新建文章时 `route.params.id` 为 `undefined`，存储键为 `jwiki-draft-new`。但 `watch(form)` 每次表单变化都会调用 `saveDraft()`，与定时器重复保存。另外，编辑已有文章时，如果用户从 `/admin/articles/new` 导航到 `/admin/articles/123/edit`（理论上不会发生，但 storageKey 是 computed 会响应变化），旧 key 的草稿不会被清理。
**修复**: 
- 在 `saveDraft` 中增加节流（throttle），避免每次按键都写入 localStorage
- 当 `storageKey` 变化时清理旧 key

---

### Issue 5: CategoryArticles 面包屑缺少层级路径 🟡
**文件**: `jwiki-web/src/views/category/CategoryArticles.vue`
**问题**: 面包屑只显示 `首页 / 分类名`，没有展示完整的分类层级路径。例如进入"Vue.js"分类时，应显示 `首页 / 技术文档 / 前端开发 / Vue.js`。
**修复**: 修改 `fetchCategoryName` 函数，在查找分类时同时收集从根到当前分类的完整路径，用于面包屑展示。

---

### Issue 6: ArticleEdit.vue 导入了未使用的 tagApi 🟢
**文件**: `jwiki-web/src/views/article/ArticleEdit.vue` (第 111 行)
**问题**: `import { tagApi } from '@/api/tag'` 被导入但未在组件中直接使用（标签操作通过 TagSelector 组件内部处理）。
**修复**: 删除未使用的导入。

---

### Issue 7: 退出登录后未跳转到登录页 🔴
**文件**: `jwiki-web/src/components/AppNavbar.vue` (第 48-51 行)
**问题**: `handleLogout()` 调用 `userStore.logout()` 后执行 `router.push('/')`，跳转到首页。首页是公开页面，不需要登录，所以用户看不到登录页。用户说"点击头像能回到登录页"是因为头像链接到 `/admin/profile`（需要认证），路由守卫检测到未登录后重定向到 `/login`。
**修复**: 将 `router.push('/')` 改为 `router.push('/login')`。

---

## 二、修改清单

| # | 文件 | 修改内容 |
|---|------|---------|
| 1 | `jwiki-web/src/components/TagSelector.vue` | 添加点击外部关闭逻辑 |
| 2 | `jwiki-web/src/views/home/HomeView.vue` | 读取 `tagId` 查询参数，按标签筛选文章 |
| 3 | `jwiki-server/src/main/java/com/jwiki/dto/ArticleQueryDTO.java` | 新增 `tagId` 字段 |
| 4 | `jwiki-server/src/main/java/com/jwiki/service/impl/ArticleServiceImpl.java` | 在 `pageQuery` 中支持 `tagId` 筛选 |
| 5 | `jwiki-web/src/views/article/ArticleDetail.vue` | 修复面包屑分类链接为 `/category/{id}` |
| 6 | `jwiki-web/src/composables/useAutoSave.js` | 增加保存节流 + storageKey 变化时清理旧 key |
| 7 | `jwiki-web/src/views/category/CategoryArticles.vue` | 面包屑展示完整分类层级路径 |
| 8 | `jwiki-web/src/views/article/ArticleEdit.vue` | 删除未使用的 `tagApi` 导入 |
| 9 | `jwiki-web/src/components/AppNavbar.vue` | 退出登录后跳转到 `/login` 而非 `/` |

## 三、验证步骤

1. 打开标签选择器下拉，点击页面其他区域，验证下拉自动关闭
2. 在文章详情页点击标签，验证跳转到首页后文章列表按标签筛选
3. 在文章详情页查看面包屑，点击分类名验证跳转到 `/category/{id}` 页面
4. 新建文章编辑内容，验证 localStorage 不会过于频繁写入
5. 进入子分类页面，验证面包屑显示完整层级路径
6. 检查 ArticleEdit.vue 无未使用导入警告
