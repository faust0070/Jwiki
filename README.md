# JWIKI
是一个用JDK8+Spring Boot + Vue3的wiki系统 


## 技术栈

| 项目    | 技术                                            |
|-------|-----------------------------------------------|
| 后端    | Spring Boot 2.7, JDK 8, MyBatis Plus 3.5, JWT |
| 前端    | Vue 3, Vite 5, Tailwind CSS 3, Pinia          |
| 数据库   | MySQL 8.0                                     |
| Build | Maven, npm                                    |

## 项目目录

```
JWIKI/
├── jwiki-server/          # Spring Boot backend
│   ├── src/main/java/com/jwiki/
│   │   ├── config/        # MP, CORS, MetaObjectHandler
│   │   ├── common/        # Result, GlobalExceptionHandler
│   │   ├── security/      # JWT, AuthFilter, RoleAspect
│   │   ├── entity/        # User, Category, Article
│   │   ├── mapper/        # MyBatis Plus BaseMapper
│   │   ├── service/       # Business logic
│   │   ├── controller/    # REST API
│   │   └── dto/           # Data transfer objects
│   └── src/main/resources/
│       ├── application.yml
│       └── db/init.sql    # Schema + initial admin
├── jwiki-web/             # Vue 3 frontend
│   └── src/
│       ├── api/            # Axios request layer
│       ├── components/     # Reusable components
│       ├── router/         # Vue Router + guards
│       ├── stores/         # Pinia state
│       ├── styles/         # Tailwind CSS + minimalist-ui
│       └── views/          # Page components
└── .gitignore
```

## API 总览

| Method | Endpoint | Role |
|--------|----------|------|
| POST | `/api/auth/login` | public |
| POST | `/api/auth/register` | public |
| GET | `/api/auth/info` | auth |
| GET | `/api/articles` | public |
| GET | `/api/articles/search` | public |
| GET | `/api/articles/{id}` | public |
| POST | `/api/articles` | EDITOR, ADMIN |
| PUT | `/api/articles/{id}` | EDITOR, ADMIN |
| DELETE | `/api/articles/{id}` | ADMIN |
| GET | `/api/categories` | public |
| POST | `/api/categories` | EDITOR, ADMIN |
| PUT | `/api/categories/{id}` | EDITOR, ADMIN |
| DELETE | `/api/categories/{id}` | ADMIN |
| GET | `/api/users` | ADMIN |
| PUT | `/api/users/{id}` | ADMIN |

## 角色与权限

| 角色     | 权限                               |
|--------|----------------------------------|
| READER | View articles, categories        |
| EDITOR | CRUD articles, manage categories |
| ADMIN  | Full access + user management    |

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
mvn spring-boot:run
# 默认跑在http://localhost:8080
```

### 前端

```bash
cd jwiki-web
npm install
npm run dev
# 默认跑在http://localhost:3000
```

### 默认管理员账户

```
Username: admin
Password: admin123
```

## 特性

- JWT stateless authentication
- Role-based access control (ADMIN / EDITOR / READER)
- 逻辑删除 (is_delete)
- Tree category management
- Markdown editor with live preview
- Full-text article search
- Minimalist UI design (warm monochrome + typographic contrast)

## License

MIT
