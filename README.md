# Webhook 服务

一个功能完整的 Webhook 服务，支持配置管理、调用执行、响应解析和记录管理。

## 功能特性

### 核心功能
- **Webhook Client 配置管理**: 通过 Web 界面配置和管理 webhook client
- **调用执行引擎**: 支持同步和异步调用执行
- **响应解析系统**: 基于 JSON Path 的返回数据解析
- **异步回调系统**: 配置异步回调 URL 和回调数据格式
- **调用记录管理**: 所有调用的完整记录保存和查询

### 高级功能
- **配置模板系统**: 支持配置模板的创建和复用
- **变量替换引擎**: 配置参数支持从上下文获取变量
- **团队协作功能**: 团队管理、权限控制、变更历史
- **测试执行功能**: 实时调用测试、批量测试、测试报告

## 技术栈

### 后端
- **Java 8**: 主要编程语言
- **Spring Boot 3.x**: Web 应用框架
- **Maven**: 依赖管理和构建工具
- **Spring Data JPA**: 数据库访问
- **Spring Security**: 认证和授权
- **H2/PostgreSQL**: 嵌入式/生产数据库
- **Lombok**: 减少样板代码
- **JUnit 5**: 单元测试框架

### 前端
- **Vue 3**: 前端框架
- **TypeScript**: 类型安全的 JavaScript
- **Vite**: 构建工具和开发服务器
- **Pinia**: 状态管理
- **Vue Router**: 路由管理
- **Element Plus**: UI 组件库
- **Axios**: HTTP 客户端
- **Vitest**: 测试框架

### 开发工具
- **Git**: 版本控制
- **Docker**: 容器化部署
- **OpenJDK 8**: Java 运行环境
- **Node.js 22**: JavaScript 运行环境
- **pnpm**: Node.js 包管理

## 快速开始

### 环境要求
- Java 8 SDK
- Node.js 22
- Maven 3.6+
- Docker (可选)
- PostgreSQL (生产环境)

### 本地开发

#### 后端启动
```bash
cd backend
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动。

#### 前端启动
```bash
cd frontend
pnpm install
pnpm dev
```

前端开发服务器将在 http://localhost:5173 启动。

#### Docker 启动
```bash
docker-compose up
```

完整的服务栈将在 Docker 中启动。

### 生产部署

#### 后端部署
```bash
cd backend
mvn clean package
java -jar target/webhook-backend-*.jar
```

#### 前端部署
```bash
cd frontend
pnpm build
# 将 dist/ 目录部署到 Web 服务器
```

## 项目结构

```
webhook/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/example/webhook/
│   │   ├── config/            # 配置类
│   │   ├── controller/        # REST 控制器
│   │   ├── service/           # 业务服务
│   │   ├── repository/        # 数据访问层
│   │   ├── model/             # 数据模型
│   │   ├── dto/               # 数据传输对象
│   │   ├── exception/         # 自定义异常
│   │   └── WebhookApplication.java
│   └── pom.xml
├── frontend/                  # Vue 前端
│   ├── src/
│   │   ├── components/        # 可复用组件
│   │   ├── views/             # 页面组件
│   │   ├── stores/            # Pinia 状态存储
│   │   ├── router/            # 路由配置
│   │   ├── services/          # API 服务
│   │   ├── types/             # TypeScript 类型定义
│   │   └── main.ts
│   └── package.json
├── docs/                      # 文档
├── scripts/                   # 构建和部署脚本
└── docker-compose.yml         # Docker 编排
```

## API 文档

启动后端服务后，访问以下地址查看 API 文档：
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## 开发指南

### 代码规范
- **Java**: 遵循 Google Java Style Guide
- **TypeScript**: 使用 ESLint 和 Prettier
- **Git**: 使用 Conventional Commits
- **测试**: 单元测试覆盖率 >80%

### 提交规范
使用 Conventional Commits 格式：
- `feat:` 新功能
- `fix:` bug 修复
- `docs:` 文档更新
- `style:` 代码格式调整
- `refactor:` 代码重构
- `test:` 测试相关
- `chore:` 构建过程或辅助工具变动

示例: `feat(webhook): 添加 GitHub webhook 验证支持`

### 分支策略
- `main`: 生产代码
- `develop`: 开发集成分支
- `feature/*`: 功能开发分支
- `hotfix/*`: 紧急修复分支
- `release/*`: 版本发布分支

## 许可证

MIT License

## 联系方式

如有问题或建议，请提交 Issue 或 Pull Request。
