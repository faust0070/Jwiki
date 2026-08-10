-- 测试数据：用于验证标签、目录、面包屑、Wiki Links 等功能
-- 使用方法：mysql -u root -p jwiki < test-data.sql

USE jwiki;

-- 添加测试用户（可选，密码都是 test123）
INSERT INTO user (username, password, nickname, email, role, status) VALUES
('editor1', '$2a$10$205yyKJErDYcyburxXQkxORMgLmSSuiQd/eN4If4vOgZVNmwXSdQ.', '编辑张三', 'editor1@jwiki.com', 'EDITOR', 1),
('editor2', '$2a$10$205yyKJErDYcyburxXQkxORMgLmSSuiQd/eN4If4vOgZVNmwXSdQ.', '编辑李四', 'editor2@jwiki.com', 'EDITOR', 1),
('reader1', '$2a$10$205yyKJErDYcyburxXQkxORMgLmSSuiQd/eN4If4vOgZVNmwXSdQ.', '读者王五', 'reader1@jwiki.com', 'READER', 1);

-- 添加分类数据（树形结构）
INSERT INTO category (name, parent_id, sort_order) VALUES
('技术文档', 0, 1),
('前端开发', 1, 1),
('后端开发', 1, 2),
('Vue.js', 2, 1),
('React', 2, 2),
('Spring Boot', 3, 1),
('数据库', 3, 2),
('产品文档', 0, 2),
('用户手册', 8, 1),
('API文档', 8, 2),
('团队 Wiki', 0, 3),
('会议纪要', 11, 1),
('项目规范', 11, 2);

-- 添加标签数据
INSERT INTO tag (name) VALUES
('Vue'),
('React'),
('Spring Boot'),
('MySQL'),
('Redis'),
('Docker'),
('Kubernetes'),
('JavaScript'),
('TypeScript'),
('Node.js'),
('Python'),
('DevOps'),
('微服务'),
('性能优化'),
('最佳实践'),
('教程'),
('入门指南'),
('高级技巧');

-- 添加文章数据（包含丰富的 Markdown 内容）
-- 文章1：Vue 入门指南（多级标题 + Wiki Links）
INSERT INTO article (title, content, summary, category_id, author_id, status, view_count) VALUES
('Vue 3 入门指南', '# Vue 3 入门指南

## 简介

Vue 3 是一个渐进式 JavaScript 框架，用于构建用户界面。它提供了更好的性能、更小的包体积和更强大的功能。

## 快速开始

### 安装

使用 npm 安装 Vue 3：

```bash
npm create vue@latest
```

### 项目结构

一个典型的 Vue 3 项目包含以下目录：

- `src/` - 源代码目录
- `src/components/` - 组件目录
- `src/views/` - 页面视图目录
- `src/router/` - 路由配置
- `src/stores/` - 状态管理

## 核心概念

### 响应式系统

Vue 3 使用 Proxy 实现了响应式系统，相比 Vue 2 的 Object.defineProperty 有更好的性能和功能。

### 组合式 API

组合式 API 是 Vue 3 的重要特性，它允许我们使用函数来组织组件逻辑。

### 生命周期

Vue 3 的生命周期钩子包括：

- `onMounted` - 组件挂载后
- `onUpdated` - 组件更新后
- `onUnmounted` - 组件卸载后

## 相关资源

- [[React 入门指南]] - 另一个流行的前端框架
- [[Spring Boot 微服务架构]] - 后端技术栈

## 总结

Vue 3 是一个强大的前端框架，值得学习和使用。', 'Vue 3 入门教程，包含安装、项目结构、核心概念等内容', 4, 1, 'PUBLISHED', 156),

-- 文章2：Spring Boot 微服务（多级标题 + 代码块）
('Spring Boot 微服务架构', '# Spring Boot 微服务架构

## 什么是微服务

微服务是一种架构风格，它将应用程序构建为一组小型、自治的服务。

## Spring Boot 优势

### 快速开发

Spring Boot 提供了大量的自动配置，可以快速启动项目。

### 生态丰富

Spring 生态系统包含了各种 starter，简化了依赖管理。

### 生产就绪

Spring Boot Actuator 提供了生产环境的监控和管理功能。

## 服务拆分

### 拆分原则

- 单一职责原则
- 高内聚低耦合
- 业务边界清晰

### 常见拆分方式

1. 按业务模块拆分
2. 按功能拆分
3. 按数据拆分

## 服务通信

### REST API

最常用的服务间通信方式。

### 消息队列

适用于异步场景：

- RabbitMQ
- Kafka
- RocketMQ

## 服务治理

### 服务注册与发现

- Nacos
- Eureka
- Consul

### 配置中心

- Nacos Config
- Apollo
- Spring Cloud Config

## 相关技术

- [[Docker 容器化部署]] - 容器化技术
- [[Kubernetes 集群管理]] - 容器编排

## 总结

微服务架构适合大型复杂系统，但也会带来额外的复杂度。', 'Spring Boot 微服务架构详解，包含服务拆分、通信、治理等内容', 6, 1, 'PUBLISHED', 234),

-- 文章3：MySQL 性能优化（多级标题 + 列表）
('MySQL 性能优化实战', '# MySQL 性能优化实战

## 索引优化

### 索引类型

- B+Tree 索引
- 哈希索引
- 全文索引

### 索引设计原则

1. 选择性高的列建索引
2. 避免过多索引
3. 使用联合索引

### 索引失效场景

- 对索引列使用函数
- 隐式类型转换
- LIKE 以 % 开头
- OR 条件

## SQL 优化

### 慢查询分析

使用 slow_query_log 找出慢查询。

### EXPLAIN 分析

使用 EXPLAIN 分析 SQL 执行计划：

```sql
EXPLAIN SELECT * FROM users WHERE age > 20;
```

### 常见优化技巧

- 避免 SELECT *
- 使用 LIMIT 限制结果集
- 避免子查询，使用 JOIN
- 合理使用 UNION

## 表结构优化

### 数据类型选择

- 整数类型：INT、BIGINT
- 字符串类型：VARCHAR、CHAR
- 时间类型：DATETIME、TIMESTAMP

### 分区表

对于大表，可以使用分区表提高查询性能。

## 配置优化

### InnoDB 缓冲池

```ini
innodb_buffer_pool_size = 1G
```

### 连接数配置

```ini
max_connections = 500
```

## 监控与诊断

### 常用命令

- SHOW PROCESSLIST
- SHOW STATUS
- SHOW VARIABLES

### 监控工具

- MySQL Workbench
- Percona Monitoring
- Prometheus + Grafana

## 相关资源

- [[Redis 缓存策略]] - 缓存优化
- [[Docker 容器化部署]] - 部署优化

## 总结

MySQL 性能优化是一个系统工程，需要从多个方面入手。', 'MySQL 性能优化实战指南，包含索引、SQL、表结构、配置优化', 7, 2, 'PUBLISHED', 189),

-- 文章4：Docker 容器化（多级标题 + 代码块）
('Docker 容器化部署', '# Docker 容器化部署

## Docker 基础

### 什么是 Docker

Docker 是一个开源的容器化平台，可以将应用程序及其依赖打包成一个可移植的容器。

### 核心概念

- 镜像（Image）
- 容器（Container）
- 仓库（Repository）

## Dockerfile

### 基本语法

```dockerfile
FROM node:16-alpine
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
EXPOSE 3000
CMD ["npm", "start"]
```

### 最佳实践

1. 使用多阶段构建
2. 合并 RUN 命令
3. 使用 .dockerignore
4. 不以 root 用户运行

## Docker Compose

### 配置文件

```yaml
version: "3"
services:
  web:
    build: .
    ports:
      - "3000:3000"
  db:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: secret
```

### 常用命令

- docker-compose up -d
- docker-compose down
- docker-compose logs

## 镜像优化

### 减小镜像体积

- 使用 Alpine 基础镜像
- 清理缓存
- 删除不必要的文件

### 安全加固

- 使用非 root 用户
- 扫描镜像漏洞
- 定期更新基础镜像

## 相关技术

- [[Kubernetes 集群管理]] - 容器编排
- [[Spring Boot 微服务架构]] - 微服务部署

## 总结

Docker 简化了应用程序的部署和管理，是现代 DevOps 的基础工具。', 'Docker 容器化部署指南，包含 Dockerfile、Compose、镜像优化', 1, 1, 'PUBLISHED', 312),

-- 文章5：React 入门（多级标题 + Wiki Links）
('React 入门指南', '# React 入门指南

## React 简介

React 是一个用于构建用户界面的 JavaScript 库，由 Facebook 开发和维护。

## 核心概念

### JSX

JSX 是 JavaScript 的语法扩展，用于描述 UI 结构。

```jsx
const element = <h1>Hello, world!</h1>;
```

### 组件

React 应用由组件构成，组件可以是函数组件或类组件。

### Props 和 State

- Props：父组件传递给子组件的数据
- State：组件内部的状态

## Hooks

### useState

```jsx
const [count, setCount] = useState(0);
```

### useEffect

```jsx
useEffect(() => {
  document.title = `Count: ${count}`;
}, [count]);
```

### 自定义 Hook

可以创建自定义 Hook 来复用状态逻辑。

## 路由

使用 React Router 管理应用路由：

```jsx
import { BrowserRouter, Routes, Route } from "react-router-dom";
```

## 状态管理

### Context API

适合小型应用的状态管理。

### Redux

适合大型应用的状态管理。

## 相关资源

- [[Vue 3 入门指南]] - 另一个流行的前端框架
- [[TypeScript 最佳实践]] - 类型安全

## 总结

React 生态丰富，适合构建复杂的单页应用。', 'React 入门教程，包含核心概念、Hooks、路由、状态管理', 5, 2, 'PUBLISHED', 267),

-- 文章6：Redis 缓存策略（多级标题）
('Redis 缓存策略详解', '# Redis 缓存策略详解

## Redis 基础

### 数据类型

- String（字符串）
- Hash（哈希）
- List（列表）
- Set（集合）
- ZSet（有序集合）

### 持久化

- RDB 快照
- AOF 日志

## 缓存策略

### Cache Aside

最常用的缓存模式：

1. 先查询缓存
2. 缓存未命中，查询数据库
3. 将结果写入缓存

### Read/Write Through

应用只与缓存交互，缓存负责与数据库同步。

### Write Behind

异步写入数据库，提高写入性能。

## 缓存问题

### 缓存穿透

查询不存在的数据，导致请求打到数据库。

解决方案：

- 布隆过滤器
- 缓存空值

### 缓存击穿

热点 key 过期，大量请求打到数据库。

解决方案：

- 互斥锁
- 永不过期

### 缓存雪崩

大量 key 同时过期。

解决方案：

- 过期时间加随机值
- 多级缓存

## 最佳实践

### Key 设计

- 使用有意义的命名
- 控制 key 的长度
- 设置合理的过期时间

### 内存管理

- 设置 maxmemory
- 选择合适的淘汰策略

## 相关资源

- [[MySQL 性能优化实战]] - 数据库优化
- [[Spring Boot 微服务架构]] - 后端架构

## 总结

合理使用 Redis 可以显著提升系统性能。', 'Redis 缓存策略详解，包含缓存模式、常见问题、最佳实践', 7, 1, 'PUBLISHED', 198),

-- 文章7：Kubernetes 集群管理（多级标题 + 代码块）
('Kubernetes 集群管理', '# Kubernetes 集群管理

## Kubernetes 架构

### 控制平面

- API Server
- etcd
- Controller Manager
- Scheduler

### 工作节点

- Kubelet
- Kube Proxy
- Container Runtime

## 核心概念

### Pod

Kubernetes 的最小部署单元。

```yaml
apiVersion: v1
kind: Pod
metadata:
  name: nginx-pod
spec:
  containers:
  - name: nginx
    image: nginx:1.19
    ports:
    - containerPort: 80
```

### Deployment

管理 Pod 的副本数和更新策略。

### Service

为 Pod 提供稳定的网络访问。

### ConfigMap 和 Secret

管理配置和敏感信息。

## 部署应用

### kubectl 命令

```bash
kubectl apply -f deployment.yaml
kubectl get pods
kubectl logs <pod-name>
```

### Helm

Kubernetes 的包管理工具。

## 监控与日志

### Prometheus + Grafana

监控集群和应用指标。

### EFK Stack

- Elasticsearch
- Fluentd
- Kibana

## 相关技术

- [[Docker 容器化部署]] - 容器技术
- [[DevOps 实践指南]] - 运维实践

## 总结

Kubernetes 是容器编排的事实标准。', 'Kubernetes 集群管理指南，包含架构、核心概念、部署、监控', 1, 2, 'PUBLISHED', 145),

-- 文章8：TypeScript 最佳实践（多级标题 + 代码块）
('TypeScript 最佳实践', '# TypeScript 最佳实践

## 类型系统

### 基础类型

```typescript
let name: string = "Alice";
let age: number = 25;
let isActive: boolean = true;
```

### 接口

```typescript
interface User {
  id: number;
  name: string;
  email?: string;
}
```

### 泛型

```typescript
function identity<T>(arg: T): T {
  return arg;
}
```

## 类型推断

TypeScript 会自动推断变量类型。

## 类型守卫

### typeof

```typescript
if (typeof value === "string") {
  // value 是 string
}
```

### in

```typescript
if ("name" in obj) {
  // obj 有 name 属性
}
```

## 高级类型

### 联合类型

```typescript
type StringOrNumber = string | number;
```

### 交叉类型

```typescript
type Named = { name: string };
type Aged = { age: number };
type Person = Named & Aged;
```

### 工具类型

- Partial<T>
- Required<T>
- Readonly<T>
- Pick<T, K>
- Omit<T, K>

## 配置 tsconfig.json

```json
{
  "compilerOptions": {
    "strict": true,
    "target": "ES2020",
    "module": "ESNext"
  }
}
```

## 相关资源

- [[Vue 3 入门指南]] - Vue 3 支持 TypeScript
- [[React 入门指南]] - React 支持 TypeScript

## 总结

TypeScript 提供了类型安全，适合大型项目开发。', 'TypeScript 最佳实践，包含类型系统、类型推断、高级类型', 2, 1, 'PUBLISHED', 176),

-- 文章9：DevOps 实践（多级标题）
('DevOps 实践指南', '# DevOps 实践指南

## DevOps 文化

### 核心理念

- 协作
- 自动化
- 持续改进

### CALMS 模型

- Culture（文化）
- Automation（自动化）
- Lean（精益）
- Measurement（度量）
- Sharing（分享）

## 持续集成

### 实践要点

- 频繁提交代码
- 自动化构建
- 自动化测试
- 快速反馈

### 工具

- Jenkins
- GitLab CI
- GitHub Actions
- CircleCI

## 持续交付

### 部署策略

- 蓝绿部署
- 金丝雀发布
- 滚动更新

## 基础设施即代码

### 工具

- Terraform
- Ansible
- CloudFormation

## 监控与告警

### 监控指标

- 系统指标
- 应用指标
- 业务指标

### 告警策略

- 阈值告警
- 趋势告警
- 异常检测

## 相关技术

- [[Docker 容器化部署]] - 容器化
- [[Kubernetes 集群管理]] - 容器编排

## 总结

DevOps 是一种文化，需要团队共同努力。', 'DevOps 实践指南，包含 CI/CD、基础设施即代码、监控告警', 12, 1, 'PUBLISHED', 223),

-- 文章10：产品用户手册（简单结构）
('产品用户手册', '# 产品用户手册

## 快速开始

欢迎使用我们的产品！本手册将帮助您快速上手。

## 功能介绍

### 基础功能

1. 创建文档
2. 编辑内容
3. 管理分类
4. 设置权限

### 高级功能

- 版本管理
- 全文搜索
- 标签系统
- 协作编辑

## 常见问题

### 如何重置密码？

点击登录页面的"忘记密码"链接。

### 如何导出数据？

在设置页面选择"导出数据"选项。

## 联系我们

如有问题，请联系技术支持。', '产品用户手册，包含功能介绍和常见问题', 9, 1, 'PUBLISHED', 89);

-- 添加文章标签关联
-- 文章1: Vue 入门指南
INSERT INTO article_tag (article_id, tag_id) VALUES
(1, 1),  -- Vue
(1, 8),  -- JavaScript
(1, 16), -- 教程
(1, 17); -- 入门指南

-- 文章2: Spring Boot 微服务
INSERT INTO article_tag (article_id, tag_id) VALUES
(2, 3),  -- Spring Boot
(2, 13), -- 微服务
(2, 15), -- 最佳实践
(2, 16); -- 教程

-- 文章3: MySQL 性能优化
INSERT INTO article_tag (article_id, tag_id) VALUES
(3, 4),  -- MySQL
(3, 14), -- 性能优化
(3, 15), -- 最佳实践
(3, 18); -- 高级技巧

-- 文章4: Docker 容器化
INSERT INTO article_tag (article_id, tag_id) VALUES
(4, 6),  -- Docker
(4, 12), -- DevOps
(4, 16), -- 教程
(4, 15); -- 最佳实践

-- 文章5: React 入门
INSERT INTO article_tag (article_id, tag_id) VALUES
(5, 2),  -- React
(5, 8),  -- JavaScript
(5, 16), -- 教程
(5, 17); -- 入门指南

-- 文章6: Redis 缓存策略
INSERT INTO article_tag (article_id, tag_id) VALUES
(6, 5),  -- Redis
(6, 14), -- 性能优化
(6, 15), -- 最佳实践
(6, 18); -- 高级技巧

-- 文章7: Kubernetes 集群管理
INSERT INTO article_tag (article_id, tag_id) VALUES
(7, 7),  -- Kubernetes
(7, 6),  -- Docker
(7, 12), -- DevOps
(7, 18); -- 高级技巧

-- 文章8: TypeScript 最佳实践
INSERT INTO article_tag (article_id, tag_id) VALUES
(8, 9),  -- TypeScript
(8, 8),  -- JavaScript
(8, 15), -- 最佳实践
(8, 18); -- 高级技巧

-- 文章9: DevOps 实践
INSERT INTO article_tag (article_id, tag_id) VALUES
(9, 12), -- DevOps
(9, 6),  -- Docker
(9, 7),  -- Kubernetes
(9, 15); -- 最佳实践

-- 文章10: 产品用户手册
INSERT INTO article_tag (article_id, tag_id) VALUES
(10, 16), -- 教程
(10, 17); -- 入门指南

-- 添加文章版本历史（可选）
INSERT INTO article_version (article_id, title, content, summary, category_id, editor_id, version_number) VALUES
(1, 'Vue 3 入门指南', '# Vue 3 入门指南\n\n初始版本...', 'Vue 3 入门教程', 4, 1, 1),
(2, 'Spring Boot 微服务架构', '# Spring Boot 微服务架构\n\n初始版本...', 'Spring Boot 微服务架构详解', 6, 1, 1),
(3, 'MySQL 性能优化实战', '# MySQL 性能优化实战\n\n初始版本...', 'MySQL 性能优化实战指南', 7, 2, 1);

-- 验证数据
SELECT '测试数据插入完成！' AS message;
SELECT COUNT(*) AS total_users FROM user;
SELECT COUNT(*) AS total_categories FROM category;
SELECT COUNT(*) AS total_tags FROM tag;
SELECT COUNT(*) AS total_articles FROM article;
SELECT COUNT(*) AS total_article_tags FROM article_tag;
