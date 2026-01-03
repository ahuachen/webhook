# API 文档

## Webhook 服务 API 接口说明

### 核心接口

1. **Webhook Client 配置管理**
   - `GET /api/webhooks` - 获取所有 webhook 配置
   - `GET /api/webhooks/{id}` - 获取指定 webhook 配置
   - `POST /api/webhooks` - 创建 webhook 配置
   - `PUT /api/webhooks/{id}` - 更新 webhook 配置
   - `DELETE /api/webhooks/{id}` - 删除 webhook 配置

2. **Webhook 执行接口**
   - `POST /api/webhooks/{id}/execute` - 执行指定 webhook
   - `POST /api/webhooks/execute` - 执行多个 webhooks

3. **调用记录管理**
   - `GET /api/records` - 获取调用记录
   - `GET /api/records/{id}` - 获取指定调用记录
   - `DELETE /api/records/{id}` - 删除调用记录

4. **配置模板管理**
   - `GET /api/templates` - 获取所有模板
   - `POST /api/templates` - 创建模板
   - `PUT /api/templates/{id}` - 更新模板
   - `DELETE /api/templates/{id}` - 删除模板

### 响应格式

所有接口返回 JSON 格式响应：

```json
{
  "success": true,
  "code": "200",
  "message": "操作成功",
  "data": {},
  "timestamp": "2024-01-01 12:00:00"
}
```

### 错误码定义

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 10001 | Webhook 配置不存在 |
| 10002 | Webhook 执行失败 |
| 10003 | 参数验证失败 |
| 10004 | 配置模板不存在 |

### 认证

大部分接口需要 JWT 认证，在请求头中添加：

```
Authorization: Bearer <token>
```