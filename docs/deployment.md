# 部署指南

## 环境要求

### 生产环境要求

- Java 8+ (推荐 OpenJDK 11+)
- Maven 3.6+
- Node.js 22+
- Docker 20.10+ (如果使用容器化部署)
- MySQL 8.0+ 或 PostgreSQL 12+
- Redis 6.0+ (可选，用于缓存和消息队列)

## 部署方式

### 1. 传统部署方式

#### 后端部署

1. 构建后端应用:
   ```bash
   cd backend
   mvn clean package -Pprod -DskipTests
   ```

2. 配置生产环境参数:
   ```bash
   # 在启动时指定配置文件
   java -jar target/webhook-backend-1.0.0.jar --spring.profiles.active=prod
   ```

3. 或通过环境变量配置:
   ```bash
   export SPRING_PROFILES_ACTIVE=prod
   export SPRING_DATASOURCE_URL=jdbc:mysql://your-db-host:3306/webhook_db
   export SPRING_DATASOURCE_USERNAME=your_username
   export SPRING_DATASOURCE_PASSWORD=your_password
   java -jar target/webhook-backend-1.0.0.jar
   ```

#### 前端部署

1. 构建前端应用:
   ```bash
   cd frontend
   pnpm build
   ```

2. 部署到 Web 服务器:
   - 将 `dist/` 目录下的文件部署到 Nginx、Apache 或其他 Web 服务器
   - 配置反向代理以处理 API 请求

### 2. Docker 部署

#### 单机部署

1. 构建并启动所有服务:
   ```bash
   docker-compose up --build -d
   ```

2. 查看服务状态:
   ```bash
   docker-compose ps
   ```

3. 查看日志:
   ```bash
   docker-compose logs -f
   ```

#### 生产环境 Docker 配置

创建生产环境的 docker-compose 文件 `docker-compose.prod.yml`:

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: webhook-mysql-prod
    restart: unless-stopped
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: ${MYSQL_DATABASE}
      MYSQL_USER: ${MYSQL_USER}
      MYSQL_PASSWORD: ${MYSQL_PASSWORD}
    ports:
      - "3306:3306"
    volumes:
      - mysql_data_prod:/var/lib/mysql
      - ./scripts/mysql/init.sql:/docker-entrypoint-initdb.d/init.sql
    networks:
      - webhook-network
    command: [
      '--default-authentication-plugin=mysql_native_password',
      '--character-set-server=utf8mb4',
      '--collation-server=utf8mb4_unicode_ci',
      '--max_connections=1000'
    ]

  redis:
    image: redis:7-alpine
    container_name: webhook-redis-prod
    restart: unless-stopped
    command: redis-server --appendonly yes
    volumes:
      - redis_data_prod:/data
    networks:
      - webhook-network

  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: webhook-backend-prod
    restart: unless-stopped
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/${MYSQL_DATABASE}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
      SPRING_DATASOURCE_USERNAME: ${MYSQL_USER}
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PORT: 6379
      SERVER_PORT: 8080
    ports:
      - "8080:8080"
    volumes:
      - ./backend/logs:/app/logs
    depends_on:
      - mysql
      - redis
    networks:
      - webhook-network

  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile
    container_name: webhook-frontend-prod
    restart: unless-stopped
    ports:
      - "80:80"
    depends_on:
      - backend
    networks:
      - webhook-network

networks:
  webhook-network:
    driver: bridge

volumes:
  mysql_data_prod:
    driver: local
  redis_data_prod:
    driver: local
```

使用生产环境配置启动:
```bash
docker-compose -f docker-compose.prod.yml up --build -d
```

### 3. Kubernetes 部署

创建 Kubernetes 部署配置文件 `k8s-deployment.yml`:

```yaml
apiVersion: v1
kind: Namespace
metadata:
  name: webhook-namespace
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: webhook-mysql
  namespace: webhook-namespace
spec:
  replicas: 1
  selector:
    matchLabels:
      app: webhook-mysql
  template:
    metadata:
      labels:
        app: webhook-mysql
    spec:
      containers:
      - name: mysql
        image: mysql:8.0
        env:
        - name: MYSQL_ROOT_PASSWORD
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: root-password
        - name: MYSQL_DATABASE
          value: webhook_db
        - name: MYSQL_USER
          value: webhook_user
        - name: MYSQL_PASSWORD
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: user-password
        ports:
        - containerPort: 3306
        volumeMounts:
        - name: mysql-storage
          mountPath: /var/lib/mysql
      volumes:
      - name: mysql-storage
        persistentVolumeClaim:
          claimName: mysql-pvc
---
apiVersion: v1
kind: Service
metadata:
  name: webhook-mysql-service
  namespace: webhook-namespace
spec:
  selector:
    app: webhook-mysql
  ports:
    - protocol: TCP
      port: 3306
      targetPort: 3306
  type: ClusterIP
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: webhook-backend
  namespace: webhook-namespace
spec:
  replicas: 2
  selector:
    matchLabels:
      app: webhook-backend
  template:
    metadata:
      labels:
        app: webhook-backend
    spec:
      containers:
      - name: backend
        image: webhook-backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: k8s
        - name: SPRING_DATASOURCE_URL
          value: jdbc:mysql://webhook-mysql-service:3306/webhook_db
        - name: SPRING_DATASOURCE_USERNAME
          value: webhook_user
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: user-password
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 60
          periodSeconds: 30
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
---
apiVersion: v1
kind: Service
metadata:
  name: webhook-backend-service
  namespace: webhook-namespace
spec:
  selector:
    app: webhook-backend
  ports:
    - protocol: TCP
      port: 8080
      targetPort: 8080
  type: LoadBalancer
```

部署到 Kubernetes:
```bash
kubectl apply -f k8s-deployment.yml
```

## 环境配置

### 生产环境配置文件示例

`backend/src/main/resources/application-prod.yml`:

```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL}
    username: ${SPRING_DATASOURCE_USERNAME}
    password: ${SPRING_DATASOURCE_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 20
      minimum-idle: 10
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
      connection-test-query: SELECT 1

  jpa:
    hibernate:
      ddl-auto: validate  # 在生产环境中不自动创建表
    show-sql: false
    properties:
      hibernate:
        format_sql: false

  redis:
    host: ${SPRING_REDIS_HOST:localhost}
    port: ${SPRING_REDIS_PORT:6379}
    timeout: 2000ms
    lettuce:
      pool:
        max-active: 20
        max-idle: 10
        min-idle: 5

server:
  port: 8080
  compression:
    enabled: true
    mime-types: text/html,text/xml,text/plain,text/css,text/javascript,application/javascript,application/json
    min-response-size: 1024

logging:
  level:
    com.example.webhook: INFO
    org.springframework.web: WARN
  file:
    name: /var/log/webhook/backend.log
  logback:
    rollingpolicy:
      max-file-size: 100MB
      max-history: 30

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: never

app:
  webhook:
    max-retry-attempts: 5
    retry-delay-ms: 3000
    timeout-ms: 60000
    max-concurrent-calls: 20
```

### 环境变量配置

创建 `.env` 文件:

```bash
# 数据库配置
MYSQL_ROOT_PASSWORD=your_secure_root_password
MYSQL_DATABASE=webhook_db
MYSQL_USER=webhook_user
MYSQL_PASSWORD=your_secure_user_password

# 后端配置
SPRING_PROFILES_ACTIVE=prod
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/webhook_db
SPRING_DATASOURCE_USERNAME=webhook_user
SPRING_DATASOURCE_PASSWORD=your_secure_user_password

# Redis 配置
SPRING_REDIS_HOST=redis
SPRING_REDIS_PORT=6379

# 前端配置
VITE_API_BASE_URL=http://localhost:8080
```

## 监控和日志

### 应用监控

1. 健康检查端点: `http://your-server:8080/actuator/health`
2. 指标端点: `http://your-server:8080/actuator/metrics`
3. 信息端点: `http://your-server:8080/actuator/info`

### 日志管理

1. 后端日志位置: `logs/webhook-backend.log`
2. 前端构建日志: 控制台输出
3. 可集成 ELK (Elasticsearch, Logstash, Kibana) 或其他日志管理系统

## 备份和恢复

### 数据库备份

```bash
# MySQL 备份
mysqldump -u webhook_user -p webhook_db > webhook_db_backup_$(date +%Y%m%d).sql

# MySQL 恢复
mysql -u webhook_user -p webhook_db < webhook_db_backup.sql
```

### Docker 卷备份

```bash
# 备份 MySQL 数据
docker run --rm -v webhook_mysql_data:/data -v $(pwd):/backup alpine tar czf /backup/mysql_data_$(date +%Y%m%d).tar.gz -C /data .

# 恢复 MySQL 数据
docker run --rm -v webhook_mysql_data:/data -v $(pwd):/backup alpine sh -c "cd /data && tar xzf /backup/mysql_data_backup.tar.gz --strip 1"
```

## 故障排除

### 常见问题

1. **端口冲突**: 检查 8080、3306、6379 等端口是否被占用
2. **数据库连接失败**: 检查数据库服务是否运行，连接参数是否正确
3. **内存不足**: 调整 JVM 堆内存参数
4. **文件权限问题**: 确保日志目录正确设置权限

### 启用调试日志

在启动参数中添加:
```bash
java -jar app.jar --logging.level.com.example.webhook=DEBUG
```

### 性能监控

1. 启用 GC 日志: `-XX:+PrintGC -XX:+PrintGCDetails -XX:+PrintGCTimeStamps`
2. 启用堆转储: `-XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/tmp`
3. 使用 APM 工具进行性能监控