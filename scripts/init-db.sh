#!/bin/bash

# 数据库初始化脚本
# 用于初始化 MySQL 数据库

set -e

echo "开始初始化 Webhook 数据库..."

# 检查环境变量
if [ -z "$MYSQL_HOST" ]; then
    MYSQL_HOST="localhost"
fi

if [ -z "$MYSQL_PORT" ]; then
    MYSQL_PORT="3306"
fi

if [ -z "$MYSQL_USER" ]; then
    MYSQL_USER="root"
fi

if [ -z "$MYSQL_ROOT_PASSWORD" ]; then
    echo "错误: 请设置 MYSQL_ROOT_PASSWORD 环境变量"
    exit 1
fi

if [ -z "$MYSQL_DATABASE" ]; then
    MYSQL_DATABASE="webhook_db"
fi

echo "连接到 MySQL 服务器: $MYSQL_HOST:$MYSQL_PORT"

# 创建数据库
echo "创建数据库 $MYSQL_DATABASE..."
mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -p"$MYSQL_ROOT_PASSWORD" -e "CREATE DATABASE IF NOT EXISTS $MYSQL_DATABASE CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 创建用户并授权
echo "创建数据库用户..."
mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -p"$MYSQL_ROOT_PASSWORD" -e "CREATE USER IF NOT EXISTS 'webhook_user'@'%' IDENTIFIED BY 'mysql123456';"
mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -p"$MYSQL_ROOT_PASSWORD" -e "GRANT ALL PRIVILEGES ON $MYSQL_DATABASE.* TO 'webhook_user'@'%';"
mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -p"$MYSQL_ROOT_PASSWORD" -e "FLUSH PRIVILEGES;"

# 创建表结构
echo "创建表结构..."
mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -p"$MYSQL_ROOT_PASSWORD" "$MYSQL_DATABASE" << 'EOF'
-- 创建 webhook_clients 表
CREATE TABLE IF NOT EXISTS webhook_clients (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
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

-- 创建 webhook_records 表
CREATE TABLE IF NOT EXISTS webhook_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  webhook_client_id BIGINT NOT NULL,
  request_data LONGTEXT,
  response_data LONGTEXT,
  status_code INT,
  execution_time BIGINT,
  success BOOLEAN,
  error_message TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (webhook_client_id) REFERENCES webhook_clients(id) ON DELETE CASCADE
);

-- 创建索引以提高查询性能
CREATE INDEX idx_webhook_records_client_id ON webhook_records(webhook_client_id);
CREATE INDEX idx_webhook_records_created_at ON webhook_records(created_at);
CREATE INDEX idx_webhook_clients_status ON webhook_clients(status);

-- 插入默认的 webhook client 示例
INSERT INTO webhook_clients (name, description, url, method, headers, status, created_by) 
VALUES 
  ('GitHub Webhook', '接收 GitHub 事件的 Webhook', 'https://example.com/github-webhook', 'POST', '{"Content-Type": "application/json"}', 'ACTIVE', 'system'),
  ('Slack Notification', '发送通知到 Slack', 'https://hooks.slack.com/services/YOUR/SLACK/WEBHOOK', 'POST', '{"Content-Type": "application/json"}', 'ACTIVE', 'system'),
  ('Custom API', '自定义 API 调用', 'https://api.example.com/webhook', 'POST', '{"Authorization": "Bearer {token}"}', 'ACTIVE', 'system')
ON DUPLICATE KEY UPDATE updated_at = CURRENT_TIMESTAMP;

-- 创建用于异步任务的表（如果使用数据库作为消息队列）
CREATE TABLE IF NOT EXISTS async_tasks (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  task_type VARCHAR(100) NOT NULL,
  task_data JSON,
  status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED') DEFAULT 'PENDING',
  priority INT DEFAULT 0,
  scheduled_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_async_tasks_status_scheduled ON async_tasks(status, scheduled_time);
CREATE INDEX idx_async_tasks_type ON async_tasks(task_type);

-- 创建用户表（如果需要用户认证）
CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) UNIQUE NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(50) DEFAULT 'USER',
  enabled BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建团队表（如果需要团队协作功能）
CREATE TABLE IF NOT EXISTS teams (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  created_by BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (created_by) REFERENCES users(id)
);

-- 创建团队成员关系表
CREATE TABLE IF NOT EXISTS team_members (
  team_id BIGINT,
  user_id BIGINT,
  role VARCHAR(50) DEFAULT 'MEMBER',
  joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (team_id, user_id),
  FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 创建 webhook_client 的权限表（如果需要细粒度权限控制）
CREATE TABLE IF NOT EXISTS webhook_permissions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  webhook_client_id BIGINT,
  user_id BIGINT,
  team_id BIGINT,
  permission_type VARCHAR(50) NOT NULL, -- READ, WRITE, EXECUTE, DELETE
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (webhook_client_id) REFERENCES webhook_clients(id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE
);

-- 创建配置模板表
CREATE TABLE IF NOT EXISTS webhook_templates (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  url_template VARCHAR(2048),
  method VARCHAR(10) DEFAULT 'POST',
  headers_template JSON,
  params_template JSON,
  body_template TEXT,
  auth_type VARCHAR(50),
  auth_config_template JSON,
  tags JSON,
  created_by VARCHAR(100),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
EOF

echo "数据库初始化完成！"
echo "数据库: $MYSQL_DATABASE"
echo "用户: webhook_user"
echo "密码: mysql123456"