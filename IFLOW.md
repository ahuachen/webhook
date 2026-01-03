# Webhook 服务项目 - iFlow 上下文文档

## 项目概述

这是一个功能完整的 Webhook 服务系统，用于接收、处理、转发和管理 webhook 事件。项目采用前后端分离架构，提供 Web 界面用于配置管理、调用执行、响应解析和记录管理。

### 核心功能
- **Webhook Client 配置管理**: 通过 Web 界面配置和管理 webhook client
- **调用执行引擎**: 支持同步和异步调用执行
- **响应解析系统**: 基于 JSON Path 的返回数据解析
- **异步回调系统**: 配置异步回调 URL 和回调数据格式
- **调用记录管理**: 所有调用的完整记录保存和查询

### 技术栈

**后端技术栈:**
- Java 8
- Spring Boot 2.7.18
- Maven 依赖管理
- Spring Data JPA (Hibernate)
- Spring Security
- MySQL 8.0 (生产环境) / H2 (测试环境)
- RabbitMQ (消息队列)
- Apache HttpClient 5 (HTTP 客户端)
- Jayway JsonPath (JSON 解析)
- Lombok (减少样板代码)
- JUnit 5 (单元测试)
- SpringDoc OpenAPI (API 文档)

**前端技术栈:**
- Vue 3.4.0 (Composition API)
- TypeScript 5.3.0
- Vite 5.0.0 (构建工具)
- Pinia 2.1.7 (状态管理)
- Vue Router 4.3.0 (路由管理)
- Element Plus 2.5.0 (UI 组件库)
- Axios 1.6.0 (HTTP 客户端)
- Vitest 1.0.0 (测试框架)
- pnpm 9.0.0 (包管理器)

**开发与部署:**
- Docker & Docker Compose
- Git 版本控制
- OpenJDK 8
- Node.js 18+

## 项目结构

```
webhook/
├── backend/                          # Spring Boot 后端
│   ├── src/main/java/com/example/webhook/
│   │   ├── config/                  # 配置类 (CorsConfig, SecurityConfig)
│   │   ├── controller/              # REST 控制器
│   │   │   ├── CallRecordController.java
│   │   │   ├── WebhookCallController.java
│   │   │   ├── WebhookClientController.java
│   │   │   ├── ExampleController.java
│   │   │   └── HealthCheckController.java
│   │   ├── service/                 # 业务服务层
│   │   │   ├── CallRecordService.java
│   │   │   ├── WebhookClientService.java
│   │   │   └── ExampleService.java
│   │   ├── repository/              # 数据访问层
│   │   │   ├── CallRecordRepository.java
│   │   │   ├── WebhookClientRepository.java
│   │   │   └── ExampleRepository.java
│   │   ├── model/                   # 数据模型 (JPA 实体)
│   │   │   ├── CallRecord.java
│   │   │   ├── WebhookClient.java
│   │   │   └── ExampleEntity.java
│   │   ├── dto/                     # 数据传输对象
│   │   │   ├── ApiResponse.java
│   │   │   ├── CallRequest.java
│   │   │   ├── CallResponse.java
│   │   │   ├── CallRecordResponse.java
│   │   │   ├── WebhookClientCreateRequest.java
│   │   │   ├── WebhookClientUpdateRequest.java
│   │   │   └── WebhookClientResponse.java
│   │   ├── engine/                  # 调用执行引擎
│   │   │   ├── CallExecutor.java
│   │   │   ├── JsonPathParser.java
│   │   │   ├── VariableReplacer.java
│   │   │   ├── DefaultJsonPathParser.java
│   │   │   ├── DefaultVariableReplacer.java
│   │   │   └── impl/DefaultCallExecutor.java
│   │   ├── exception/               # 自定义异常
│   │   └── WebhookApplication.java  # 主应用类
│   ├── src/main/resources/
│   │   ├── application.yml          # 主配置文件
│   │   ├── application-dev.yml      # 开发环境配置
│   │   ├── application-test.yml     # 测试环境配置
│   │   ├── application-prod.yml     # 生产环境配置
│   │   └── application-docker.yml   # Docker 环境配置
│   ├── pom.xml                      # Maven 配置
│   └── Dockerfile                   # 后端 Docker 镜像
│
├── frontend/                        # Vue 前端
│   ├── src/
│   │   ├── components/              # 可复用组件
│   │   ├── views/                   # 页面组件
│   │   │   ├── webhook/             # Webhook 客户端管理页面
│   │   │   │   ├── WebhookClientListView.vue
│   │   │   │   ├── WebhookClientDetailView.vue
│   │   │   │   ├── WebhookClientEditView.vue
│   │   │   │   └── WebhookClientForm.vue
│   │   │   ├── call/                # 调用记录页面
│   │   │   │   ├── CallRecordListView.vue
│   │   │   │   └── CallRecordDetailView.vue
│   │   │   ├── auth/                # 认证页面
│   │   │   │   ├── LoginView.vue
│   │   │   │   └── RegisterForm.vue
│   │   │   ├── HomeView.vue
│   │   │   ├── AboutView.vue
│   │   │   ├── SettingsView.vue
│   │   │   └── NotFoundView.vue
│   │   ├── stores/                  # Pinia 状态存储
│   │   │   ├── app.ts
│   │   │   ├── webhookClient.ts
│   │   │   └── index.ts
│   │   ├── router/                  # 路由配置
│   │   │   └── index.ts
│   │   ├── services/                # API 服务层
│   │   │   ├── api.ts
│   │   │   ├── webhook-client.service.ts
│   │   │   ├── webhook-call.service.ts
│   │   │   ├── call-record.service.ts
│   │   │   └── webhookClient.service.ts
│   │   ├── types/                   # TypeScript 类型定义
│   │   │   ├── api.ts
│   │   │   ├── app.ts
│   │   │   └── index.ts
│   │   ├── styles/                  # 全局样式
│   │   │   ├── index.scss
│   │   │   └── variables.scss
│   │   ├── App.vue                  # 根组件
│   │   └── main.ts                  # 应用入口
│   ├── vite.config.ts               # Vite 配置
│   ├── tsconfig.json                # TypeScript 配置
│   ├── package.json                 # 前端依赖配置
│   └── Dockerfile                   # 前端 Docker 镜像
│
├── scripts/                         # 构建和部署脚本
│   ├── dev.sh                       # 开发环境脚本
│   ├── build.sh                     # 构建脚本
│   ├── deploy.sh                    # 部署脚本
│   ├── start.sh                     # 启动脚本
│   ├── stop.sh                      # 停止脚本
│   └── mysql/init.sql               # MySQL 初始化脚本
│
├── openspec/                        # OpenSpec 规范管理
│   ├── AGENTS.md                    # AI 助手指令
│   ├── project.md                   # 项目上下文
│   ├── changes/                     # 变更提案
│   │   ├── add-call-execution-records/
│   │   ├── add-webhook-client-configuration/
│   │   └── initialize-project-structure/
│   └── specs/                       # 规范文档
│
├── docs/                            # 项目文档
│   └── WEBHOOK_CLIENT_USAGE.md
│
├── design/                          # 设计文件
│   ├── webhook编辑.html
│   └── webhook列表.html
│
├── docker-compose.yml               # Docker Compose 编排
├── README.md                        # 项目说明文档
├── AGENTS.md                        # AI 助手指令
└── CLAUDE.md                        # Claude AI 配置
```

## 构建和运行

### 环境要求
- Java 8 SDK
- Maven 3.6+
- Node.js 18+
- pnpm 9.0.0+
- Docker & Docker Compose (可选)
- MySQL 8.0 (生产环境)

### 本地开发

**使用开发脚本 (推荐):**

```bash
# 初始化开发环境
./scripts/dev.sh setup

# 启动开发服务 (后端 + 前端)
./scripts/dev.sh start

# 查看服务状态
./scripts/dev.sh status

# 查看日志
./scripts/dev.sh logs

# 停止服务
./scripts/dev.sh stop

# 重启服务
./scripts/dev.sh restart

# 仅启动后端
./scripts/dev.sh backend

# 仅启动前端
./scripts/dev.sh frontend

# 运行测试
./scripts/dev.sh test

# 运行代码检查
./scripts/dev.sh lint
```

**手动启动:**

```bash
# 启动后端
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
# 后端将在 http://localhost:8080 启动

# 启动前端 (新终端)
cd frontend
pnpm install  # 首次运行需要安装依赖
pnpm dev
# 前端将在 http://localhost:5173 启动
```

### Docker 部署

```bash
# 启动完整服务栈 (MySQL + Backend + Frontend + Redis)
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down

# 停止并删除数据卷
docker-compose down -v
```

Docker 服务访问地址:
- 前端: http://localhost:3000
- 后端 API: http://localhost:8080/api
- API 文档: http://localhost:8080/swagger-ui.html
- MySQL: localhost:3308
- Redis: localhost:6379

### 构建生产版本

```bash
# 构建所有
./scripts/build.sh all

# 仅构建后端
./scripts/build.sh backend

# 仅构建前端
./scripts/build.sh frontend
```

构建产物将输出到 `dist/` 目录。

### 运行测试

**后端测试:**
```bash
cd backend
mvn test                    # 运行所有测试
mvn test -Dtest=*UnitTest    # 仅运行单元测试
mvn test -Dtest=*IntegrationTest  # 仅运行集成测试
```

**前端测试:**
```bash
cd frontend
pnpm test                   # 运行测试
pnpm test:ui                # 运行测试 UI
```

### 代码质量检查

**后端检查:**
```bash
cd backend
mvn checkstyle:check        # 代码风格检查
mvn spotless:check          # 代码格式检查
mvn pmd:check               # 代码质量检查
```

**前端检查:**
```bash
cd frontend
pnpm lint                   # ESLint 检查
pnpm format                 # Prettier 格式化
pnpm type-check             # TypeScript 类型检查
```

## 开发约定

### 代码风格

**Java 代码规范:**
- 遵循 Google Java Style Guide
- 类名使用 `PascalCase`
- 方法名和变量名使用 `camelCase`
- 常量使用 `UPPER_SNAKE_CASE`
- 包名使用小写字母，反转域名约定 (如 `com.example.webhook`)
- 使用 4 个空格缩进
- 每行最多 120 个字符
- 使用 Lombok 注解减少样板代码 (`@Data`, `@Builder`, `@AllArgsConstructor` 等)

**Vue/TypeScript 代码规范:**
- 使用 Vue 风格指南推荐的实践
- 组件名使用 `PascalCase`，文件名使用 `kebab-case`
- 使用 Composition API 和 `<script setup>` 语法
- 优先使用 TypeScript
- 使用 ESLint 和 Prettier 进行代码格式化
- 组件按功能组织，遵循单一职责原则

### 架构模式

**后端架构 (分层架构):**
```
Controller (控制器层)
    ↓
Service (业务逻辑层)
    ↓
Repository (数据访问层)
    ↓
Model (数据模型层)
```

**前端架构:**
```
Views (页面组件)
    ↓
Components (可复用组件)
    ↓
Services (API 服务层)
    ↓
Stores (状态管理层)
```

### Git 工作流

**分支策略:**
- `main`: 生产代码，受保护分支
- `develop`: 开发集成分支
- `feature/*`: 功能开发分支
- `hotfix/*`: 紧急修复分支
- `release/*`: 版本发布分支

**提交规范 (Conventional Commits):**
- `feat:` 新功能
- `fix:` bug 修复
- `docs:` 文档更新
- `style:` 代码格式调整
- `refactor:` 代码重构
- `test:` 测试相关
- `chore:` 构建过程或辅助工具变动

示例: `feat(webhook): 添加 GitHub webhook 验证支持`

### API 设计规范

**RESTful API 设计:**
- 使用 HTTP 语义 (GET, POST, PUT, DELETE)
- 使用资源导向的 URL 设计
- 统一响应格式 (`ApiResponse<T>`)
- 使用适当的 HTTP 状态码
- API 路径前缀: `/api`

**示例 API 端点:**
```
GET    /api/webhook-clients           # 获取客户端列表
POST   /api/webhook-clients           # 创建客户端
GET    /api/webhook-clients/{id}      # 获取客户端详情
PUT    /api/webhook-clients/{id}      # 更新客户端
DELETE /api/webhook-clients/{id}      # 删除客户端

POST   /api/webhook-calls             # 执行 webhook 调用
GET    /api/call-records              # 获取调用记录
GET    /api/call-records/{id}         # 获取调用记录详情
```

### 数据库约定

**表命名:**
- 使用小写字母和下划线
- 使用复数形式 (如 `webhook_clients`, `call_records`)

**字段命名:**
- 使用小写字母和下划线
- 主键统一使用 `id`
- 时间戳字段使用 `created_at`, `updated_at`
- 布尔字段使用 `is_` 前缀 (如 `is_active`)

**JPA 实体约定:**
- 使用 `@Entity` 注解
- 使用 `@Table` 指定表名
- 使用 `@Id` 和 `@GeneratedValue` 标识主键
- 使用 `@CreatedDate`, `@LastModifiedDate` 审计字段
- 使用 `@Version` 实现乐观锁

### 前端路由约定

**路由结构:**
```
/                                 # 首页
/webhook-clients                  # Webhook 客户端列表
/webhook-clients/:id              # Webhook 客户端详情
/webhook-clients/:id/edit         # 编辑 Webhook 客户端
/webhook-clients/new              # 新建 Webhook 客户端
/call-records                     # 调用记录列表
/call-records/:id                 # 调用记录详情
/settings                         # 设置页面
/login                            # 登录页面
```

**路由元信息:**
- `title`: 页面标题
- `requiresAuth`: 是否需要认证

### 配置管理

**环境配置:**
- `application.yml`: 主配置文件
- `application-dev.yml`: 开发环境
- `application-test.yml`: 测试环境
- `application-prod.yml`: 生产环境
- `application-docker.yml`: Docker 环境

**配置切换:**
```bash
# Maven
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Java
java -jar app.jar --spring.profiles.active=prod
```

### 测试约定

**后端测试:**
- 单元测试使用 JUnit 5 + Mockito
- 集成测试使用 `@SpringBootTest`
- API 测试使用 MockMvc
- 测试覆盖率目标 >80%
- 测试命名: `MethodName_StateUnderTest_ExpectedBehavior`

**前端测试:**
- 单元测试使用 Vitest
- 组件测试使用 Vue Test Utils
- 测试文件与源代码放在同一目录
- 使用 `.spec.ts` 或 `.test.ts` 后缀

## 重要文件位置

### 后端关键文件
- 主应用类: `backend/src/main/java/com/example/webhook/WebhookApplication.java`
- Maven 配置: `backend/pom.xml`
- 主配置文件: `backend/src/main/resources/application.yml`
- 安全配置: `backend/src/main/java/com/example/webhook/config/SecurityConfig.java`
- CORS 配置: `backend/src/main/java/com/example/webhook/config/CorsConfig.java`

### 前端关键文件
- 应用入口: `frontend/src/main.ts`
- 根组件: `frontend/src/App.vue`
- 路由配置: `frontend/src/router/index.ts`
- Vite 配置: `frontend/vite.config.ts`
- TypeScript 配置: `frontend/tsconfig.json`
- 包管理配置: `frontend/package.json`

### 脚本文件
- 开发脚本: `scripts/dev.sh`
- 构建脚本: `scripts/build.sh`
- 部署脚本: `scripts/deploy.sh`
- 启动脚本: `scripts/start.sh`
- 停止脚本: `scripts/stop.sh`

### 文档文件
- 项目说明: `README.md`
- AI 助手指令: `AGENTS.md`
- 项目上下文: `openspec/project.md`
- 使用文档: `docs/WEBHOOK_CLIENT_USAGE.md`

## 常用命令速查

### 后端
```bash
cd backend

# 编译
mvn clean compile

# 打包 (跳过测试)
mvn clean package -DskipTests

# 运行
mvn spring-boot:run

# 测试
mvn test

# 代码检查
mvn checkstyle:check spotless:check pmd:check

# 依赖树
mvn dependency:tree
```

### 前端
```bash
cd frontend

# 安装依赖
pnpm install

# 开发服务器
pnpm dev

# 构建
pnpm build

# 预览构建
pnpm preview

# 测试
pnpm test

# 代码检查
pnpm lint

# 代码格式化
pnpm format

# 类型检查
pnpm type-check
```

### Docker
```bash
# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f [service]

# 停止服务
docker-compose down

# 重启服务
docker-compose restart [service]

# 查看服务状态
docker-compose ps

# 进入容器
docker-compose exec [service] sh
```

## 开发提示

### 后端开发提示
1. 使用 `@Slf4j` 注解进行日志记录
2. 使用 Lombok 减少样板代码
3. Service 层使用 `@Transactional` 管理事务
4. 使用 `@Validated` 进行参数校验
5. 异常处理使用 `@ControllerAdvice` 和 `@ExceptionHandler`
6. 使用 Spring Profiles 管理不同环境配置

### 前端开发提示
1. 使用 Composition API 和 `<script setup>` 语法
2. 使用 Pinia 进行状态管理
3. 使用 Element Plus 组件库构建 UI
4. 使用 Axios 拦截器统一处理 HTTP 请求
5. 使用 TypeScript 类型定义增强代码安全性
6. 使用路由守卫进行权限控制

### 调试提示
1. 后端日志位置: `backend/logs/webhook-backend.log`
2. 前端日志在浏览器控制台查看
3. 使用 Swagger UI 测试 API: http://localhost:8080/swagger-ui.html
4. 使用 H2 控制台查看数据库: http://localhost:8080/h2-console
5. 使用 Spring Actuator 监控应用: http://localhost:8080/actuator

## 性能优化

### 后端优化
1. 使用连接池 (HikariCP)
2. 启用 JPA 批处理
3. 使用缓存 (Redis)
4. 异步处理耗时任务
5. 数据库索引优化

### 前端优化
1. 使用路由懒加载
2. 组件按需加载
3. 图片懒加载
4. 使用 Vite 的构建优化
5. 启用 Gzip 压缩

## 安全最佳实践

1. 所有 API 请求使用 HTTPS
2. 敏感数据加密存储
3. 使用 JWT 进行身份认证
4. 实施 CORS 策略
5. 输入验证和输出编码
6. 定期更新依赖包
7. 使用环境变量管理敏感配置
8. 实施 API 速率限制

## 故障排查

### 常见问题

**后端启动失败:**
1. 检查 Java 版本 (需要 Java 8)
2. 检查 MySQL 连接配置
3. 检查端口占用 (8080)
4. 查看日志文件: `backend/logs/webhook-backend.log`

**前端启动失败:**
1. 检查 Node.js 版本 (需要 18+)
2. 检查依赖是否安装: `pnpm install`
3. 检查端口占用 (5173)
4. 清除缓存: `rm -rf node_modules/.cache`

**数据库连接失败:**
1. 检查 MySQL 服务是否启动
2. 检查连接配置 (host, port, username, password)
3. 检查数据库是否创建
4. 检查防火墙设置

**API 调用失败:**
1. 检查后端服务是否启动
2. 检查 API 路径是否正确
3. 检查 CORS 配置
4. 查看浏览器控制台和网络请求

## 联系方式

如有问题或建议，请提交 Issue 或 Pull Request。