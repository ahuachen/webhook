# Project Context

## Purpose
这是一个 webhook 服务项目，用于接收、处理、转发和管理 webhook 事件。主要目标包括：
1. 提供可靠的 webhook 接收端点，支持多种事件类型
2. 实现事件验证、转换和路由功能
3. 提供管理界面用于配置 webhook 规则和监控事件
4. 支持可扩展的处理器架构，便于添加新的 webhook 提供者和消费者

## Tech Stack
### 后端 (Java)
- **Java 8**: 主要编程语言
- **Spring Boot 3.x**: Web 应用框架
- **Maven**: 依赖管理和构建工具
- **Spring Web**: RESTful API 开发
- **Spring Data JPA**: 数据库访问
- **Spring Security**: 认证和授权
- **H2/PostgreSQL**: 嵌入式/生产数据库
- **Lombok**: 减少样板代码
- **JUnit 5**: 单元测试框架

### 前端 (Vue.js)
- **Vue 3**: 前端框架
- **Vite**: 构建工具和开发服务器
- **TypeScript**: 类型安全的 JavaScript
- **Pinia**: 状态管理
- **Vue Router**: 路由管理
- **Axios**: HTTP 客户端
- **Element Plus**: UI 组件库
- **Vitest**: 测试框架

### 开发工具
- **Git**: 版本控制
- **Docker**: 容器化部署
- **OpenJDK 8**: Java 运行环境
- **Node.js 22**: JavaScript 运行环境
- **pnpm**: Node.js 包管理

## Project Conventions

### Code Style
#### Java 代码风格
- 使用 **Google Java Style Guide** 作为基础
- 类名使用 `PascalCase`，方法名和变量名使用 `camelCase`
- 常量使用 `UPPER_SNAKE_CASE`
- 包名使用小写字母，使用反转域名约定（如 `com.example.webhook`）
- 使用 4 个空格缩进，不使用制表符
- 每行最多 120 个字符
- 使用 Lombok 注解减少样板代码（`@Data`, `@Builder`, `@AllArgsConstructor` 等）

#### Vue/TypeScript 代码风格
- 使用 **Vue 风格指南** 推荐实践
- 组件名使用 `PascalCase`，文件名使用 `kebab-case`
- 使用 Composition API 和 `<script setup>` 语法
- 优先使用 TypeScript 而不是 JavaScript
- 使用 ESLint 和 Prettier 进行代码格式化
- 组件按功能组织，遵循单一职责原则

### Architecture Patterns
#### 后端架构
- **分层架构**: Controller → Service → Repository → Model
- **RESTful API 设计**: 遵循 REST 原则，使用 HTTP 语义
- **依赖注入**: 使用 Spring 的 IoC 容器管理依赖
- **领域驱动设计**: 按业务领域组织包结构
- **事件驱动**: 使用 Spring Application Events 处理异步任务

#### 前端架构
- **组件化架构**: 可重用的 Vue 组件
- **状态集中管理**: 使用 Pinia store 管理应用状态
- **服务层**: 封装 API 调用和业务逻辑
- **路由分层**: 按功能模块组织路由
- **响应式设计**: 支持移动端和桌面端

#### 项目结构
```
webhook/
├── backend/          # Spring Boot 后端
│   ├── src/main/java/com/example/webhook/
│   │   ├── config/          # 配置类
│   │   ├── controller/      # REST 控制器
│   │   ├── service/         # 业务服务
│   │   ├── repository/      # 数据访问层
│   │   ├── model/           # 数据模型
│   │   ├── dto/             # 数据传输对象
│   │   ├── exception/       # 自定义异常
│   │   └── WebhookApplication.java
│   └── pom.xml
├── frontend/         # Vue 前端
│   ├── src/
│   │   ├── components/      # 可复用组件
│   │   ├── views/           # 页面组件
│   │   ├── stores/          # Pinia 状态存储
│   │   ├── router/          # 路由配置
│   │   ├── services/        # API 服务
│   │   ├── types/           # TypeScript 类型定义
│   │   └── main.ts
│   └── package.json
└── openspec/         # OpenSpec 规范管理
```

### Testing Strategy
#### 后端测试
- **单元测试**: 使用 JUnit 5 + Mockito，测试 Service 和 Repository 层
- **集成测试**: 使用 `@SpringBootTest` 测试完整的应用流程
- **API 测试**: 使用 MockMvc 测试控制器层
- **测试覆盖率**: 目标 >80% 行覆盖率
- **测试命名**: 使用 `MethodName_StateUnderTest_ExpectedBehavior` 模式

#### 前端测试
- **单元测试**: 使用 Vitest 测试组件逻辑和工具函数
- **组件测试**: 使用 Vue Test Utils 测试组件渲染和交互
- **E2E 测试**: 使用 Cypress 测试完整用户流程
- **测试文件位置**: 测试文件与源代码放在同一目录，使用 `.spec.ts` 或 `.test.ts` 后缀

### Git Workflow
- **分支策略**: 使用 Git Flow 变体
  - `main`: 生产代码，受保护分支
  - `develop`: 开发集成分支
  - `feature/*`: 功能开发分支
  - `hotfix/*`: 紧急修复分支
  - `release/*`: 版本发布分支
- **提交规范**: 使用 Conventional Commits
  - `feat:` 新功能
  - `fix:` bug 修复
  - `docs:` 文档更新
  - `style:` 代码格式调整
  - `refactor:` 代码重构
  - `test:` 测试相关
  - `chore:` 构建过程或辅助工具变动
- **Pull Request**: 所有代码变更通过 PR 合并，需要至少一个 reviewer 批准
- **提交信息格式**: `<type>(<scope>): <description>`
  示例: `feat(webhook): 添加 GitHub webhook 验证支持`

## Domain Context
### Webhook 核心概念
1. **Webhook 事件**: 外部系统发送的 HTTP POST 请求，包含事件数据和签名
2. **事件提供者**: 发送 webhook 的系统（如 GitHub, Stripe, Slack）
3. **事件消费者**: 接收和处理 webhook 的系统
4. **验证机制**: 验证 webhook 请求的合法性（签名验证、IP 白名单等）
5. **重试机制**: 处理失败的 webhook 投递
6. **事件转换**: 将不同提供者的事件转换为统一格式

### 业务规则
- Webhook 配置需要包含端点 URL、验证密钥、事件类型过滤
- 支持 webhook 历史记录查询和重放功能
- 提供 webhook 测试工具，支持手动触发
- 监控 webhook 投递状态和失败率

## Important Constraints
### 技术约束
- 必须支持 Java 8 兼容性
- API 响应时间 < 500ms（P95）
- 支持至少 1000 RPS 的 webhook 接收
- 数据持久化要求 30 天事件历史
- 前端需要支持现代浏览器（Chrome 90+, Firefox 88+, Safari 14+）

### 业务约束
- 所有 webhook 必须经过签名验证
- 敏感数据需要加密存储
- 支持 GDPR 数据删除要求
- 提供操作审计日志

## External Dependencies
### 后端依赖服务
- **数据库**: PostgreSQL（生产环境），H2（开发环境）
- **缓存**: Redis（可选，用于速率限制）
- **消息队列**: RabbitMQ/Kafka（异步处理）
- **对象存储**: AWS S3/MinIO（附件存储）

### 前端依赖服务
- **后端 API**: RESTful API 端点
- **身份认证**: OAuth 2.0 / JWT
- **监控**: Sentry（错误跟踪）

### 第三方 API
- **GitHub Webhooks**: GitHub 事件接收
- **Stripe Webhooks**: 支付事件处理
- **Slack Webhooks**: 消息通知
- 可根据需要扩展其他 webhook 提供者
