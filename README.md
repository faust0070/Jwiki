# JWIKI

A fullstack wiki system built with Spring Boot + Vue 3.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 2.7, JDK 8, MyBatis Plus 3.5, JWT |
| Frontend | Vue 3, Vite 5, Tailwind CSS 3, Pinia |
| Database | MySQL 8.0 |
| Build | Maven, npm |

## Project Structure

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

## API Overview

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

## Roles

| Role | Permissions |
|------|------------|
| READER | View articles, categories |
| EDITOR | CRUD articles, manage categories |
| ADMIN | Full access + user management |

## Quick Start

### Prerequisites

- JDK 8
- Maven 3.6+
- Node.js 18+
- MySQL 8.0

### Database

```bash
mysql -u root -p < jwiki-server/src/main/resources/db/init.sql
```

### Backend

```bash
cd jwiki-server
# Edit src/main/resources/application.yml with your MySQL credentials
mvn spring-boot:run
# Runs on http://localhost:8080
```

### Frontend

```bash
cd jwiki-web
npm install
npm run dev
# Runs on http://localhost:3000
```

### Default Admin

```
Username: admin
Password: admin123
```

## Features

- JWT stateless authentication
- Role-based access control (ADMIN / EDITOR / READER)
- Logical delete (is_delete)
- Tree category management
- Markdown editor with live preview
- Full-text article search
- Minimalist UI design (warm monochrome + typographic contrast)

## License

MIT
