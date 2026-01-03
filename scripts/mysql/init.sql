-- Webhook 数据库初始化脚本
-- 创建时间: $(date)

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `webhook_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 切换到 webhook_db 数据库
USE `webhook_db`;

-- 创建 webhook_client 表
CREATE TABLE IF NOT EXISTS `webhook_client` (
    `id` VARCHAR(36) NOT NULL COMMENT '客户端ID',
    `name` VARCHAR(100) NOT NULL COMMENT '客户端名称',
    `description` TEXT COMMENT '客户端描述',
    `method` VARCHAR(10) NOT NULL COMMENT 'HTTP方法',
    `url` VARCHAR(500) NOT NULL COMMENT '请求URL',
    `enabled` BOOLEAN NOT NULL DEFAULT true COMMENT '是否启用',
    `timeout` INT NOT NULL DEFAULT 30000 COMMENT '超时时间(毫秒)',
    `enable_retry` BOOLEAN NOT NULL DEFAULT false COMMENT '是否启用重试',
    `max_retry_count` INT NOT NULL DEFAULT 3 COMMENT '最大重试次数',
    `retry_interval` INT NOT NULL DEFAULT 5000 COMMENT '重试间隔(毫秒)',
    `content_type` VARCHAR(100) NOT NULL DEFAULT 'application/json' COMMENT '内容类型',
    `headers` TEXT COMMENT '请求头(JSON格式)',
    `body` TEXT COMMENT '请求体',
    `params` TEXT COMMENT '请求参数(JSON格式)',
    `enable_parsing` BOOLEAN NOT NULL DEFAULT false COMMENT '是否启用响应解析',
    `parsing_rules` TEXT COMMENT '解析规则(JSON格式)',
    `enable_async` BOOLEAN NOT NULL DEFAULT false COMMENT '是否启用异步调用',
    `callback_url` VARCHAR(500) COMMENT '回调URL',
    `callback_timeout` INT DEFAULT 30000 COMMENT '回调超时时间(毫秒)',
    `created_by` VARCHAR(100) COMMENT '创建人',
    `updated_by` VARCHAR(100) COMMENT '更新人',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_name` (`name`),
    INDEX `idx_enabled` (`enabled`),
    INDEX `idx_created_at` (`created_at`),
    INDEX `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Webhook 客户端配置表';

-- 创建 call_record 表
CREATE TABLE IF NOT EXISTS `call_record` (
    `id` VARCHAR(36) NOT NULL COMMENT '记录ID',
    `client_id` VARCHAR(36) NOT NULL COMMENT '客户端ID',
    `client_name` VARCHAR(100) NOT NULL COMMENT '客户端名称',
    `client_enabled` BOOLEAN NOT NULL COMMENT '调用时客户端是否启用',
    `method` VARCHAR(10) NOT NULL COMMENT 'HTTP方法',
    `url` VARCHAR(500) NOT NULL COMMENT '请求URL',
    `call_type` VARCHAR(10) NOT NULL COMMENT '调用类型: sync/async',
    `status` VARCHAR(20) NOT NULL COMMENT '状态: success/failure/pending/timeout',
    `status_code` INT COMMENT 'HTTP状态码',
    `duration` INT COMMENT '调用耗时(毫秒)',
    `retry_count` INT NOT NULL DEFAULT 0 COMMENT '重试次数',
    `request_headers` TEXT COMMENT '请求头(JSON格式)',
    `request_params` TEXT COMMENT '请求参数(JSON格式)',
    `request_body` TEXT COMMENT '请求体',
    `response_headers` TEXT COMMENT '响应头(JSON格式)',
    `response_body` TEXT COMMENT '响应体',
    `parsed_data` TEXT COMMENT '解析后的数据(JSON格式)',
    `context_variables` TEXT COMMENT '上下文变量(JSON格式)',
    `error_message` TEXT COMMENT '错误信息',
    `execution_logs` TEXT COMMENT '执行日志(JSON格式)',
    `created_by` VARCHAR(100) COMMENT '创建人',
    `updated_by` VARCHAR(100) COMMENT '更新人',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_client_id` (`client_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_call_type` (`call_type`),
    INDEX `idx_created_at` (`created_at`),
    INDEX `idx_client_id_status` (`client_id`, `status`),
    INDEX `idx_client_id_created_at` (`client_id`, `created_at`),
    FOREIGN KEY (`client_id`) REFERENCES `webhook_client`(`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Webhook 调用记录表';

-- 创建 webhook_simulation 表
CREATE TABLE IF NOT EXISTS `webhook_simulation` (
    `id` VARCHAR(36) NOT NULL COMMENT '模拟配置ID',
    `name` VARCHAR(100) NOT NULL UNIQUE COMMENT '模拟配置名称',
    `path` VARCHAR(500) NOT NULL UNIQUE COMMENT '模拟路径',
    `method` VARCHAR(10) NOT NULL COMMENT 'HTTP方法: GET/POST/PUT/PATCH/DELETE',
    `response_status` INT NOT NULL DEFAULT 200 COMMENT '响应状态码',
    `response_body` TEXT COMMENT '响应体内容',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_name` (`name`),
    INDEX `idx_path` (`path`),
    INDEX `idx_method` (`method`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Webhook 模拟配置表';

-- 创建 webhook_simulation_headers 表（用于存储响应头）
CREATE TABLE IF NOT EXISTS `webhook_simulation_headers` (
    `simulation_id` VARCHAR(36) NOT NULL COMMENT '模拟配置ID',
    `header_name` VARCHAR(100) NOT NULL COMMENT '响应头名称',
    `header_value` TEXT NOT NULL COMMENT '响应头值',
    PRIMARY KEY (`simulation_id`, `header_name`),
    INDEX `idx_simulation_id` (`simulation_id`),
    CONSTRAINT `fk_simulation_headers_id` FOREIGN KEY (`simulation_id`) REFERENCES `webhook_simulation`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Webhook 模拟配置响应头表';

-- 创建 webhook_simulation_request 表（用于存储接收到的请求）
CREATE TABLE IF NOT EXISTS `webhook_simulation_request` (
    `id` VARCHAR(36) NOT NULL COMMENT '请求记录ID',
    `simulation_id` VARCHAR(36) NOT NULL COMMENT '模拟配置ID',
    `request_method` VARCHAR(10) NOT NULL COMMENT '请求方法',
    `request_url` VARCHAR(500) NOT NULL COMMENT '请求URL',
    `request_query_params` TEXT COMMENT '查询参数(JSON格式)',
    `request_headers` TEXT COMMENT '请求头(JSON格式)',
    `request_body` TEXT COMMENT '请求体内容',
    `received_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '接收时间',
    PRIMARY KEY (`id`),
    INDEX `idx_simulation_id` (`simulation_id`),
    INDEX `idx_received_at` (`received_at`),
    INDEX `idx_request_method` (`request_method`),
    CONSTRAINT `fk_simulation_request_id` FOREIGN KEY (`simulation_id`) REFERENCES `webhook_simulation`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Webhook 模拟接收请求记录表';

-- 创建 user 表（简单用户管理）
CREATE TABLE IF NOT EXISTS `user` (
    `id` VARCHAR(36) NOT NULL COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `email` VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    `password` VARCHAR(100) NOT NULL COMMENT '密码哈希',
    `name` VARCHAR(100) NOT NULL COMMENT '姓名',
    `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色: admin/user/viewer',
    `avatar` VARCHAR(500) COMMENT '头像URL',
    `phone` VARCHAR(20) COMMENT '手机号',
    `company` VARCHAR(200) COMMENT '公司/组织',
    `position` VARCHAR(100) COMMENT '职位',
    `timezone` VARCHAR(50) NOT NULL DEFAULT 'Asia/Shanghai' COMMENT '时区',
    `language` VARCHAR(20) NOT NULL DEFAULT 'zh-CN' COMMENT '语言',
    `notifications` TEXT COMMENT '通知偏好(JSON格式)',
    `subscribe_newsletter` BOOLEAN NOT NULL DEFAULT false COMMENT '是否订阅产品更新',
    `last_login_at` TIMESTAMP NULL COMMENT '最后登录时间',
    `created_by` VARCHAR(100) COMMENT '创建人',
    `updated_by` VARCHAR(100) COMMENT '更新人',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_username` (`username`),
    INDEX `idx_email` (`email`),
    INDEX `idx_role` (`role`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 创建系统配置表
CREATE TABLE IF NOT EXISTS `system_config` (
    `id` VARCHAR(36) NOT NULL COMMENT '配置ID',
    `config_key` VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    `config_value` TEXT NOT NULL COMMENT '配置值',
    `description` VARCHAR(500) COMMENT '配置描述',
    `is_encrypted` BOOLEAN NOT NULL DEFAULT false COMMENT '是否加密存储',
    `created_by` VARCHAR(100) COMMENT '创建人',
    `updated_by` VARCHAR(100) COMMENT '更新人',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_config_key` (`config_key`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 创建审计日志表
CREATE TABLE IF NOT EXISTS `audit_log` (
    `id` VARCHAR(36) NOT NULL COMMENT '日志ID',
    `user_id` VARCHAR(36) COMMENT '用户ID',
    `username` VARCHAR(100) COMMENT '用户名',
    `action` VARCHAR(100) NOT NULL COMMENT '操作类型',
    `resource_type` VARCHAR(100) NOT NULL COMMENT '资源类型',
    `resource_id` VARCHAR(100) COMMENT '资源ID',
    `request_path` VARCHAR(500) NOT NULL COMMENT '请求路径',
    `request_method` VARCHAR(10) NOT NULL COMMENT '请求方法',
    `request_params` TEXT COMMENT '请求参数(JSON格式)',
    `request_body` TEXT COMMENT '请求体',
    `ip_address` VARCHAR(50) COMMENT 'IP地址',
    `user_agent` TEXT COMMENT '用户代理',
    `response_status` INT NOT NULL COMMENT '响应状态码',
    `response_body` TEXT COMMENT '响应体',
    `duration` INT NOT NULL COMMENT '处理耗时(毫秒)',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_action` (`action`),
    INDEX `idx_resource_type` (`resource_type`, `resource_id`),
    INDEX `idx_created_at` (`created_at`),
    INDEX `idx_response_status` (`response_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审计日志表';

-- 插入初始数据

-- 插入默认管理员用户（密码为：admin123，需要在实际部署时修改）
INSERT INTO `user` (`id`, `username`, `email`, `password`, `name`, `role`, `timezone`, `language`, `created_at`, `updated_at`)
VALUES (
    UUID(),
    'admin',
    'admin@example.com',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVzVCe', -- bcrypt for 'admin123'
    '系统管理员',
    'admin',
    'Asia/Shanghai',
    'zh-CN',
    NOW(),
    NOW()
) ON DUPLICATE KEY UPDATE `updated_at` = NOW();

-- 插入默认系统配置
INSERT INTO `system_config` (`id`, `config_key`, `config_value`, `description`, `is_encrypted`, `created_at`, `updated_at`)
VALUES
    (UUID(), 'system.name', 'Webhook 服务管理平台', '系统名称', false, NOW(), NOW()),
    (UUID(), 'system.version', '1.0.0', '系统版本', false, NOW(), NOW()),
    (UUID(), 'system.maintenance', 'false', '是否处于维护模式', false, NOW(), NOW()),
    (UUID(), 'system.session_timeout', '1800', '会话超时时间(秒)', false, NOW(), NOW()),
    (UUID(), 'system.default_timeout', '30000', '默认调用超时时间(毫秒)', false, NOW(), NOW()),
    (UUID(), 'system.max_retry_count', '3', '默认最大重试次数', false, NOW(), NOW()),
    (UUID(), 'system.retry_interval', '5000', '默认重试间隔(毫秒)', false, NOW(), NOW())
ON DUPLICATE KEY UPDATE `updated_at` = NOW();

-- 启用外键约束
SET FOREIGN_KEY_CHECKS = 1;

-- 输出完成信息
SELECT '数据库初始化完成！' AS message;