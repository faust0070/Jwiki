# JWIKI
这是一个AI拉的屎，全程使用傻逼deepseekv4pro1m +opencode谁爱用谁用吧，尼玛异常处理都不会
上下文到1/4的时候感觉还不如kimi2.1
#
基于 Spring Boot + Vue 3 的全栈 Wiki 知识库系统。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 2.7, JDK 8, MyBatis Plus 3.5, JWT |
| 前端 | Vue 3, Vite 5, Tailwind CSS 3, Pinia |
| 数据库 | MySQL 8.0 |
| 构建 | Maven, npm |

## 项目结构

```
JWIKI/
├── jwiki-server/          # Spring Boot 后端
│   ├── src/main/java/com/jwiki/
│   │   ├── config/        # MP, CORS, MetaObjectHandler
│   │   ├── common/        # Result, GlobalExceptionHandler
│   │   ├── security/      # JWT, AuthFilter, RoleAspect
│   │   ├── entity/        # User, Category, Article, ArticleVersion
│   │   ├── mapper/        # MyBatis Plus BaseMapper
│   │   ├── service/       # 业务逻辑层
│   │   ├── controller/    # REST API 控制器
│   │   └── dto/           # 数据传输对象
│   └── src/main/resources/
│       ├── application.yml
│       └── db/init.sql    # 建表 + 初始管理员
├── jwiki-web/             # Vue 3 前端
│   └── src/
│       ├── api/            # Axios 请求封装
│       ├── components/     # 可复用组件
│       ├── router/         # Vue Router + 路由守卫
│       ├── stores/         # Pinia 状态管理
│       ├── styles/         # Tailwind CSS + minimalist-ui 风格
│       └── views/          # 页面组件
└── .gitignore
```

## API 总览

### 认证

| Method | Endpoint | 说明 | 权限 |
|--------|----------|------|------|
| POST | `/api/auth/login` | 登录 | 公开 |
| POST | `/api/auth/register` | 注册 | 公开 |
| GET | `/api/auth/info` | 获取当前用户信息 | 登录 |
| PUT | `/api/auth/profile` | 修改个人资料 | 登录 |
| PUT | `/api/auth/password` | 修改密码 | 登录 |

### 文章

| Method | Endpoint | 说明 | 权限 |
|--------|----------|------|------|
| GET | `/api/articles` | 文章分页列表 | 公开 |
| GET | `/api/articles/search` | 全文搜索 | 公开 |
| GET | `/api/articles/hot` | 热门文章 | 公开 |
| GET | `/api/articles/latest` | 最新文章 | 公开 |
| GET | `/api/articles/{id}` | 文章详情 | 公开 |
| POST | `/api/articles` | 新建文章 | EDITOR, ADMIN |
| PUT | `/api/articles/{id}` | 编辑文章 | EDITOR, ADMIN |
| DELETE | `/api/articles/{id}` | 删除文章 | ADMIN |
| GET | `/api/articles/{id}/versions` | 版本历史列表 | 登录 |
| GET | `/api/articles/versions/{vId}` | 版本详情 | 登录 |
| POST | `/api/articles/{id}/rollback/{vId}` | 回滚到某版本 | EDITOR, ADMIN |

### 分类

| Method | Endpoint | 说明 | 权限 |
|--------|----------|------|------|
| GET | `/api/categories` | 分类树 | 公开 |
| POST | `/api/categories` | 新建分类 | EDITOR, ADMIN |
| PUT | `/api/categories/{id}` | 编辑分类 | EDITOR, ADMIN |
| DELETE | `/api/categories/{id}` | 删除分类 | ADMIN |

### 用户管理

| Method | Endpoint | 说明 | 权限 |
|--------|----------|------|------|
| GET | `/api/users` | 用户列表 | ADMIN |
| PUT | `/api/users/{id}` | 编辑用户 | ADMIN |
| PUT | `/api/users/{id}/status` | 启用/禁用用户 | ADMIN |

### 文件上传

| Method | Endpoint | 说明 | 权限 |
|--------|----------|------|------|
| POST | `/api/upload/image` | 上传图片 | 登录 |

## 角色与权限

| 角色 | 权限 |
|------|------|
| READER | 浏览文章、分类 |
| EDITOR | 管理文章和分类、上传图片、查看版本历史 |
| ADMIN | 全部权限 + 用户管理、删除文章/分类、回滚文章 |

## 功能特性

- JWT 无状态认证
- 角色权限控制（ADMIN / EDITOR / READER）
- 逻辑删除（is_delete）
- 树形分类管理
- Markdown 编辑器（工具栏 + 实时预览 + 拖拽上传图片）
- 文章版本历史（自动快照 + 回滚）
- 全文搜索
- 暗色模式（系统主题跟随 + 手动切换）
- 用户个人中心（修改资料 + 密码）
- 热门/最新文章
- 极简设计风格（暖单色系 + 排版对比 + 1px 边框体系）

## 快速开始

### 前置环境

- JDK 8
- Maven 3.6+
- Node.js 18+
- MySQL 8.0

### 数据库

```bash
mysql -u root -p < jwiki-server/src/main/resources/db/init.sql
```

### 后端

```bash
cd jwiki-server
# 修改 src/main/resources/application.yml 中的数据库配置
mvn spring-boot:run
# 运行在 http://localhost:8080
```

### 前端

```bash
cd jwiki-web
npm install
npm run dev
# 运行在 http://localhost:3000，自动代理 /api → 8080
```

### 默认管理员

```
用户名: admin
密码: admin123
```

## License

MIT
