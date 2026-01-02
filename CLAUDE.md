# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

这是一个完整的Webhook服务管理系统，包含：
- **后端**: Spring Boot 2.7.18 (Java 8) 应用程序，提供REST API
- **前端**: Vue 3 + TypeScript + Vite 单页应用
- **数据库**: MySQL 8.0 (生产环境), H2 (测试环境)
- **缓存**: Redis (可选)

## 开发环境设置

### 环境要求
- Java 8 SDK
- Maven 3.6+
- Node.js 22
- pnpm 9.0.0
- Docker (可选，用于容器化部署)

### 快速启动

#### 本地开发（推荐）
```bash
# 启动后端
cd backend
mvn spring-boot:run

# 启动前端（另一个终端）
cd frontend
pnpm install
pnpm dev
```

#### Docker启动
```bash
# 启动所有服务
docker-compose up

# 或后台启动
docker-compose up -d
```

### 服务访问
- 后端API: http://localhost:8080
- 前端应用: http://localhost:5173 (开发) 或 http://localhost:3000 (Docker)
- API文档: http://localhost:8080/swagger-ui.html
- 健康检查: http://localhost:8080/api/health/ping

## 常用开发命令

### 后端 (Spring Boot)
```bash
# 编译和运行
mvn clean compile
mvn spring-boot:run

# 运行测试
mvn test
mvn test -Dtest=ClassNameTest  # 运行单个测试类
mvn test -Dtest=ClassNameTest#methodName  # 运行单个测试方法

# 打包
mvn clean package

# 代码质量检查
mvn checkstyle:check  # 代码规范检查
mvn spotless:apply    # 代码格式化
mvn pmd:check         # 静态代码分析

# 使用不同配置文件
mvn spring-boot:run -Pdev    # 开发环境（默认）
mvn spring-boot:run -Ptest   # 测试环境
mvn spring-boot:run -Pprod   # 生产环境
```

### 前端 (Vue 3 + TypeScript)
```bash
# 安装依赖
pnpm install

# 开发模式
pnpm dev

# 构建生产版本
pnpm build

# 代码质量
pnpm lint            # ESLint检查
pnpm format          # Prettier格式化
pnpm type-check      # TypeScript类型检查

# 测试
pnpm test            # 运行测试
pnpm test:ui         # 打开测试UI界面

# 预览构建结果
pnpm preview
```

### 数据库操作
```bash
# 初始化数据库（Docker环境）
docker exec -it webhook-mysql mysql -uwebhook_user -pmysql123456 webhook_db

# 查看数据库日志
docker logs webhook-mysql
```

## 项目架构

### 后端架构 (Spring Boot)
```
backend/src/main/java/com/example/webhook/
├── config/          # 配置类（Spring配置、安全配置等）
├── controller/      # REST控制器（API端点）
├── service/         # 业务逻辑层
├── repository/      # 数据访问层（JPA Repository）
├── model/           # 实体类（数据库映射）
├── dto/             # 数据传输对象（API请求/响应）
├── exception/       # 自定义异常和全局异常处理
└── WebhookApplication.java  # 应用启动类
```

**关键依赖**:
- Spring Boot Starters: Web, Data JPA, Security, Validation
- MySQL Connector + H2 (测试)
- Lombok (减少样板代码)
- Springdoc OpenAPI (API文档)
- JSON Path (响应解析)
- HTTP Client 5 (Webhook调用)

### 前端架构 (Vue 3)
```
frontend/src/
├── components/      # 可复用组件
├── views/           # 页面组件（路由页面）
├── stores/          # Pinia状态管理
├── router/          # Vue Router配置
├── services/        # API服务层（Axios封装）
├── types/           # TypeScript类型定义
└── main.ts          # 应用入口
```

**关键依赖**:
- Vue 3 + Composition API
- Element Plus UI组件库
- Pinia状态管理
- Vue Router路由
- Axios HTTP客户端
- Vitest测试框架

## OpenSpec 工作流

本项目使用OpenSpec进行规范驱动的开发。当遇到以下情况时，请参考 `openspec/AGENTS.md`:

1. **创建新功能或能力**
2. **进行破坏性变更**（API变更、架构调整）
3. **性能优化**（影响行为）
4. **安全模式更新**

**工作流程**:
1. 搜索现有工作: `openspec spec list --long`
2. 选择唯一的 `change-id`（kebab-case，动词开头）
3. 创建提案文件: `proposal.md`, `tasks.md`, `design.md`
4. 编写规范增量（使用 `## ADDED|MODIFIED|REMOVED Requirements`）
5. 验证: `openspec validate [change-id] --strict`
6. 等待批准后再实施

**不需要提案的情况**:
- Bug修复（恢复预期行为）
- 拼写错误、格式化、注释
- 非破坏性的依赖更新
- 配置变更
- 现有行为的测试

## 构建和部署

### 后端部署
```bash
cd backend
mvn clean package
java -jar target/webhook-backend-*.jar
```

### 前端部署
```bash
cd frontend
pnpm build
# 将 dist/ 目录部署到Web服务器
```

### Docker构建
```bash
# 构建所有镜像
docker-compose build

# 构建特定服务
docker-compose build backend
docker-compose build frontend
```

## 开发脚本

项目包含多个实用脚本（位于 `scripts/` 目录）:
- `dev.sh` - 开发环境启动脚本
- `build.sh` - 构建脚本
- `deploy.sh` - 部署脚本
- `start.sh` - 服务启动脚本
- `stop.sh` - 服务停止脚本

## 代码规范

### Java代码
- 遵循Google Java Style Guide
- 使用Lombok减少样板代码
- 单元测试覆盖率 >80%
- 使用Checkstyle、Spotless、PMD进行代码质量检查

### TypeScript/Vue代码
- 使用ESLint + Prettier
- 遵循Vue 3 Composition API最佳实践
- 使用TypeScript严格模式
- 组件使用PascalCase命名

### Git提交
使用Conventional Commits格式:
- `feat:` 新功能
- `fix:` bug修复
- `docs:` 文档更新
- `style:` 代码格式调整
- `refactor:` 代码重构
- `test:` 测试相关
- `chore:` 构建过程或辅助工具变动

示例: `feat(webhook): 添加GitHub webhook验证支持`

## 测试策略

### 后端测试
- 单元测试: JUnit 5 + Mockito
- 集成测试: Spring Boot Test
- API测试: Spring MVC Test
- 数据库测试: H2内存数据库

### 前端测试
- 单元测试: Vitest + Vue Test Utils
- 组件测试: 测试单个Vue组件
- API服务测试: Mock Axios请求

## 故障排除

### 常见问题
1. **端口冲突**: 检查8080、5173、3000端口是否被占用
2. **数据库连接失败**: 确保MySQL服务正常运行，检查连接配置
3. **依赖安装失败**: 清理缓存后重试 `pnpm store prune` 或 `mvn clean`
4. **Docker构建失败**: 检查Dockerfile语法和上下文路径

### 日志查看
```bash
# 后端日志
tail -f backend/logs/application.log

# Docker容器日志
docker logs webhook-backend
docker logs webhook-frontend
docker logs webhook-mysql
```

## 配置说明

### 后端配置文件
- `application.yml` - 主配置文件
- `application-dev.yml` - 开发环境配置
- `application-test.yml` - 测试环境配置
- `application-prod.yml` - 生产环境配置
- `application-docker.yml` - Docker环境配置

### 前端环境变量
- `.env` - 开发环境变量
- `.env.production` - 生产环境变量
- `.env.docker` - Docker环境变量

## 扩展开发

### 添加新的Webhook类型
1. 在后端创建新的实体类（`model/`）
2. 实现对应的Repository（`repository/`）
3. 实现Service层逻辑（`service/`）
4. 创建Controller端点（`controller/`）
5. 在前端添加对应的管理界面

### 添加新的响应解析器
1. 在Service层实现解析逻辑
2. 使用JSON Path或自定义解析器
3. 添加对应的测试用例

### 集成第三方服务
1. 在Service层实现集成逻辑
2. 使用HTTP Client进行API调用
3. 添加错误处理和重试机制
4. 实现认证和授权（如需要）