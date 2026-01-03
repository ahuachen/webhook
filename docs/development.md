# 开发指南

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
│   │   ├── engine/            # 执行引擎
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
├── openspec/                  # OpenAPI 规范
└── docker-compose.yml         # Docker 编排
```

## 开发环境设置

### 后端开发

1. 导航到后端目录:
   ```bash
   cd backend
   ```

2. 编译项目:
   ```bash
   mvn clean compile
   ```

3. 运行测试:
   ```bash
   mvn test
   ```

4. 启动开发服务器:
   ```bash
   mvn spring-boot:run
   ```

5. 构建项目:
   ```bash
   mvn package
   ```

### 前端开发

1. 导航到前端目录:
   ```bash
   cd frontend
   ```

2. 安装依赖:
   ```bash
   pnpm install
   ```

3. 启动开发服务器:
   ```bash
   pnpm dev
   ```

4. 构建项目:
   ```bash
   pnpm build
   ```

5. 运行测试:
   ```bash
   pnpm test
   ```

## 代码规范

### Java 代码规范

- 使用 Google Java Style Guide
- 类名使用大驼峰命名法 (PascalCase)
- 方法名和变量名使用小驼峰命名法 (camelCase)
- 常量使用大写加下划线 (UPPER_SNAKE_CASE)
- 每行代码长度不超过 120 字符
- 使用 Lombok 减少样板代码
- 添加适当的 JavaDoc 注释

### TypeScript 代码规范

- 使用 ESLint 和 Prettier
- 使用 TypeScript 接口定义类型
- 组件名使用大驼峰命名法 (PascalCase)
- 变量和函数使用小驼峰命名法 (camelCase)
- 添加适当的 JSDoc 注释

## 项目配置

### 后端配置

主要配置文件位于 `backend/src/main/resources/`:

- `application.yml` - 主配置文件
- `application-dev.yml` - 开发环境配置
- `application-test.yml` - 测试环境配置
- `application-prod.yml` - 生产环境配置
- `application-docker.yml` - Docker 环境配置

### 前端配置

主要配置文件:

- `vite.config.ts` - Vite 构建配置
- `tsconfig.json` - TypeScript 配置
- `package.json` - 依赖和脚本配置
- `.eslintrc.js` - ESLint 配置
- `.prettierrc.js` - Prettier 格式化配置

## 数据库设计

### Webhook Client 表

```sql
CREATE TABLE webhook_clients (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  url VARCHAR(2048) NOT NULL,
  method VARCHAR(10) DEFAULT 'POST',
  headers JSON,
  params JSON,
  body_template TEXT,
  auth_type VARCHAR(50),
  auth_config JSON,
  retry_count INT DEFAULT 0,
  timeout_ms INT DEFAULT 30000,
  enable_async BOOLEAN DEFAULT FALSE,
  callback_url VARCHAR(2048),
  callback_headers JSON,
  json_path_expressions JSON,
  status VARCHAR(20) DEFAULT 'ACTIVE',
  created_by VARCHAR(100),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_by VARCHAR(100),
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  version INT DEFAULT 1
);
```

### 调用记录表

```sql
CREATE TABLE webhook_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  webhook_client_id BIGINT NOT NULL,
  request_data TEXT,
  response_data TEXT,
  status_code INT,
  execution_time BIGINT,
  success BOOLEAN,
  error_message TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (webhook_client_id) REFERENCES webhook_clients(id)
);
```

## 测试指南

### 后端测试

使用 JUnit 5 和 Spring Boot Test:

- 业务逻辑测试: `src/test/java/com/example/webhook/service/`
- 控制器测试: `src/test/java/com/example/webhook/controller/`
- 集成测试: `src/test/java/com/example/webhook/integration/`

运行测试:
```bash
mvn test
```

### 前端测试

使用 Vitest 和 Vue Test Utils:

- 单元测试: `src/__tests__/`
- 组件测试: `src/components/__tests__/`
- 集成测试: `src/integration/__tests__/`

运行测试:
```bash
pnpm test
```

## 构建和部署

### 本地部署

1. 构建后端:
   ```bash
   cd backend && mvn package
   ```

2. 构建前端:
   ```bash
   cd frontend && pnpm build
   ```

3. 启动后端:
   ```bash
   java -jar backend/target/*.jar
   ```

### Docker 部署

构建和启动:
```bash
docker-compose up --build
```

### 生产环境部署

1. 创建生产环境配置文件 `backend/src/main/resources/application-prod.yml`
2. 设置数据库连接、安全配置等
3. 构建 Docker 镜像
4. 部署到生产环境

## 调试

### 后端调试

启动时添加调试参数:
```bash
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 -jar app.jar
```

### 前端调试

使用浏览器开发者工具，或 VS Code 的 Vite 插件进行调试。

## 性能优化

- 数据库查询优化: 使用索引、分页查询
- 缓存策略: Redis 缓存、HTTP 缓存
- 异步处理: 使用 RabbitMQ 处理大量 webhook 调用
- 连接池: 数据库连接池、HTTP 连接池
- 静态资源: CDN、压缩、缓存