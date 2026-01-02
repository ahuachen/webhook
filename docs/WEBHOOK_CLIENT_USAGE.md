# Webhook Client 使用文档

## 📋 概述

本系统提供完整的Webhook客户端配置和管理功能，支持变量替换、响应解析、调用记录追踪等功能。

## 1. 系统设计原则

### 1.1 Context设计
**核心原则**：所有调用变量必须放在 `context` 结构中，变量引用路径从 `context` 内开始查找，无需 `context` 前缀。

**正确示例**：
```json
{
  "timestamp": 1767330000000,
  "nested": {
    "userId": "test123",
    "userInfo": {
      "name": "张三"
    }
  }
}
```

**错误示例**（已废弃）：
```json
{
  "context": {
    "timestamp": 1767330000000,
    "nested": {...}
  }
}
```

### 1.2 变量引用语法
在URL、Headers、Params、Body中使用 `${variableName}` 格式引用变量：
- 支持点号分隔的路径查找：`${user.profile.name}`
- 支持任意深度嵌套结构
- 变量未找到时保持原占位符不替换
- **URL变量特殊处理**：URL中的变量会自动进行URL编码（包括路径参数和查询参数）
- **JSON Body变量**：JSON字符串中的变量会被正确替换，保持JSON格式有效性

## 2. Webhook Client 配置

### 2.1 创建Webhook Client
**端点**: `POST /api/webhook-clients`

```bash
curl -X POST http://localhost:8080/api/webhook-clients \
  -H "Content-Type: application/json" \
  -d '{
    "name": "订单通知",
    "method": "POST",
    "url": "https://api.example.com/orders",
    "enabled": true,
    "timeout": 30000,
    "contentType": "application/json",
    "headers": [{"key": "Authorization", "value": "Bearer ${apiToken}"}],
    "body": "{\"orderId\": \"${order.id}\", \"userId\": \"${user.id}\", \"timestamp\": \"${timestamp}\"}",
    "params": [{"key": "debug", "value": "${debugMode}"}],
    "enableParsing": true,
    "parsingRules": [{"name": "orderStatus", "path": "$.status", "type": "string", "defaultValue": ""}, {"name": "message", "path": "$.message", "type": "string", "defaultValue": ""}]
  }'
```

### 2.2 配置字段说明
| 字段 | 类型 | 说明 |
|------|------|------|
| `name` | String | 客户端名称，唯一标识 |
| `method` | String | HTTP方法：GET、POST、PUT、DELETE |
| `url` | String | 目标URL，支持变量替换 `${variable}` |
| `enabled` | Boolean | 是否启用 |
| `timeout` | Integer | 超时时间（毫秒） |
| `headers` | Array<HeaderItem> | 请求头数组，格式 `[{"key": "name", "value": "value"}, ...]` |
| `body` | String | 请求体（JSON字符串），支持变量替换 |
| `params` | Array<ParamItem> | 查询参数数组，格式 `[{"key": "name", "value": "value"}, ...]` |
| `enableParsing` | Boolean | 是否启用响应解析 |
| `parsingRules` | Array<ParsingRule> | 解析规则数组，格式 `[{"name": "field", "path": "$.path", "type": "string", "defaultValue": ""}, ...]` |
| `enableAsync` | Boolean | 是否启用异步调用 |
| `callbackUrl` | String | 异步回调URL |
| `enableRetry` | Boolean | 是否启用重试 |
| `maxRetryCount` | Integer | 最大重试次数 |
| `retryInterval` | Integer | 重试间隔（毫秒） |

## 2.2 Webhook Client 管理 API

### 2.2.1 创建Webhook Client
**端点**: `POST /api/webhook-clients`

**请求体**: `WebhookClientCreateRequest` 对象
```json
{
  "name": "订单通知",
  "description": "订单状态变更通知",
  "method": "POST",
  "url": "https://api.example.com/orders/notify",
  "enabled": true,
  "timeout": 30000,
  "enableRetry": true,
  "maxRetryCount": 3,
  "retryInterval": 5000,
  "contentType": "application/json",
  "headers": [
    {"key": "Authorization", "value": "Bearer ${apiToken}"},
    {"key": "X-API-Version", "value": "1.0"}
  ],
  "body": "{\"order\": {\"id\": \"${order.id}\", \"amount\": ${order.amount}}}",
  "params": [
    {"key": "debug", "value": "${debugMode}"}
  ],
  "enableParsing": true,
  "parsingRules": [
    {"path": "$.success", "name": "success", "type": "boolean", "defaultValue": "false"},
    {"path": "$.message", "name": "message", "type": "string", "defaultValue": ""}
  ],
  "enableAsync": false,
  "callbackUrl": null,
  "callbackTimeout": null
}
```

**响应示例** (200 OK):
```json
{
  "code": 200,
  "message": "Webhook客户端创建成功",
  "data": {
    "id": "dafd7784-ea98-4a32-938a-e83e9bd3dd72",
    "name": "订单通知",
    "description": "订单状态变更通知",
    "method": "POST",
    "url": "https://api.example.com/orders/notify",
    "enabled": true,
    "timeout": 30000,
    "enableRetry": true,
    "maxRetryCount": 3,
    "retryInterval": 5000,
    "contentType": "application/json",
    "headers": [
      {"key": "Authorization", "value": "Bearer ${apiToken}"},
      {"key": "X-API-Version", "value": "1.0"}
    ],
    "body": "{\"order\": {\"id\": \"${order.id}\", \"amount\": ${order.amount}}}",
    "params": [
      {"key": "debug", "value": "${debugMode}"}
    ],
    "enableParsing": true,
    "parsingRules": [
      {"path": "$.success", "name": "success", "type": "boolean", "defaultValue": "false"},
      {"path": "$.message", "name": "message", "type": "string", "defaultValue": ""}
    ],
    "enableAsync": false,
    "callbackUrl": null,
    "callbackTimeout": null,
    "createdBy": "admin",
    "updatedBy": "admin",
    "createdAt": "2026-01-02T14:30:25.123Z",
    "updatedAt": "2026-01-02T14:30:25.123Z"
  }
}
```

### 2.2.2 获取Webhook Client列表
**端点**: `GET /api/webhook-clients`

**查询参数**: 无

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "id": "dafd7784-ea98-4a32-938a-e83e9bd3dd72",
      "name": "订单通知",
      "description": "订单状态变更通知",
      "method": "POST",
      "url": "https://api.example.com/orders/notify",
      "enabled": true,
      "timeout": 30000,
      "contentType": "application/json",
      "enableRetry": true,
      "maxRetryCount": 3,
      "retryInterval": 5000,
      "enableParsing": true,
      "enableAsync": false,
      "createdBy": "admin",
      "updatedBy": "admin",
      "createdAt": "2026-01-02T14:30:25.123Z",
      "updatedAt": "2026-01-02T14:30:25.123Z"
    }
  ]
}
```

### 2.2.3 分页获取Webhook Clients
**端点**: `GET /api/webhook-clients/page`

**查询参数**:
| 参数 | 类型 | 说明 | 默认值 |
|------|------|------|--------|
| `page` | Integer | 页码（从0开始） | 0 |
| `size` | Integer | 每页大小 | 20 |
| `sort` | String | 排序字段（可选） | - |
| `order` | String | 排序方向：asc/desc（可选） | asc |

**示例**: `GET /api/webhook-clients/page?page=0&size=20&sort=createdAt&order=desc`

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "content": [
      {
        "id": "dafd7784-ea98-4a32-938a-e83e9bd3dd72",
        "name": "订单通知",
        "description": "订单状态变更通知",
        "method": "POST",
        "url": "https://api.example.com/orders/notify",
        "enabled": true,
        "timeout": 30000,
        "contentType": "application/json",
        "enableRetry": true,
        "maxRetryCount": 3,
        "retryInterval": 5000,
        "enableParsing": true,
        "enableAsync": false,
        "createdBy": "admin",
        "updatedBy": "admin",
        "createdAt": "2026-01-02T14:30:25.123Z",
        "updatedAt": "2026-01-02T14:30:25.123Z"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 20,
      "sort": {"sorted": true, "unsorted": false, "empty": false}
    },
    "totalElements": 1,
    "totalPages": 1,
    "last": true,
    "first": true,
    "size": 20,
    "number": 0,
    "sort": {"sorted": true, "unsorted": false, "empty": false},
    "numberOfElements": 1,
    "empty": false
  }
}
```

### 2.2.4 根据ID获取Webhook Client
**端点**: `GET /api/webhook-clients/{id}`

**路径参数**:
| 参数 | 类型 | 说明 |
|------|------|------|
| `id` | String | Webhook Client的UUID |

**示例**: `GET /api/webhook-clients/dafd7784-ea98-4a32-938a-e83e9bd3dd72`

**响应**: 返回完整的Webhook Client配置（同创建响应）

### 2.2.5 更新Webhook Client
**端点**: `PUT /api/webhook-clients/{id}`

**路径参数**:
| 参数 | 类型 | 说明 |
|------|------|------|
| `id` | String | Webhook Client的UUID |

**请求体**: `WebhookClientUpdateRequest` 对象（字段全部可选）
```json
{
  "name": "订单通知-更新",
  "enabled": false,
  "timeout": 60000
}
```

**响应**: 返回更新后的Webhook Client配置

### 2.2.6 删除Webhook Client
**端点**: `DELETE /api/webhook-clients/{id}`

**路径参数**:
| 参数 | 类型 | 说明 |
|------|------|------|
| `id` | String | Webhook Client的UUID |

**响应示例** (200 OK):
```json
{
  "code": 200,
  "message": "Webhook客户端删除成功",
  "data": null
}
```

### 2.2.7 启用/禁用Webhook Client
**启用端点**: `PUT /api/webhook-clients/{id}/enable`
**禁用端点**: `PUT /api/webhook-clients/{id}/disable`

**路径参数**:
| 参数 | 类型 | 说明 |
|------|------|------|
| `id` | String | Webhook Client的UUID |

**响应**: 返回更新后的Webhook Client配置（`enabled`字段已更新）

### 2.2.8 搜索Webhook Client
**端点**: `GET /api/webhook-clients/search`

**查询参数**:
| 参数 | 类型 | 说明 |
|------|------|------|
| `name` | String | 客户端名称（支持模糊搜索） |

**示例**: `GET /api/webhook-clients/search?name=订单`

**响应**: 返回匹配的Webhook Client列表

### 2.2.9 根据启用状态筛选
**端点**: `GET /api/webhook-clients/enabled/{enabled}`

**路径参数**:
| 参数 | 类型 | 说明 |
|------|------|------|
| `enabled` | Boolean | 启用状态（true/false） |

**示例**: `GET /api/webhook-clients/enabled/true`

**响应**: 返回对应启用状态的Webhook Client列表

### 2.2.10 复制Webhook Client
**端点**: `POST /api/webhook-clients/{id}/duplicate`

**路径参数**:
| 参数 | 类型 | 说明 |
|------|------|------|
| `id` | String | 要复制的Webhook Client UUID |

**响应**: 返回新创建的Webhook Client配置（名称会自动添加"-副本"后缀）

### 2.2.11 导出Webhook Client配置
**端点**: `POST /api/webhook-clients/export`

**请求体**: ID数组
```json
["id1", "id2", "id3"]
```

**响应示例**:
```json
{
  "code": 200,
  "message": "导出成功",
  "data": "{\"clients\":[...]}"
}
```

### 2.2.12 导入Webhook Client配置
**端点**: `POST /api/webhook-clients/import`

**请求体**: 导出数据的JSON字符串

**响应**: 返回导入创建的Webhook Client列表

### 2.2.13 统计Webhook Client数量
**端点**: `GET /api/webhook-clients/count`

**响应示例**:
```json
{
  "code": 200,
  "message": "统计成功",
  "data": {
    "total": 15,
    "enabled": 10,
    "disabled": 5
  }
}
```

### 2.2.14 检查名称是否已存在
**端点**: `GET /api/webhook-clients/exists`

**查询参数**:
| 参数 | 类型 | 说明 |
|------|------|------|
| `name` | String | 要检查的客户端名称 |

**示例**: `GET /api/webhook-clients/exists?name=订单通知`

**响应示例**:
```json
{
  "code": 200,
  "message": "检查成功",
  "data": true
}
```

### 2.2.15 测试Webhook Client（已废弃，请使用标准测试接口）
**注意**: 此接口已废弃，请使用标准测试接口：`POST /api/webhook-calls/test/{clientId}`

## 3. 标准调用接口

### 3.1 执行Webhook调用
**端点**: `POST /api/webhook-calls/{clientId}`

**请求体**: `CallRequest` 对象
```json
{
  "context": {
    "timestamp": 1767330000000,
    "apiToken": "abc123",
    "order": {
      "id": "ORD-001",
      "amount": 299.99
    },
    "user": {
      "id": "USR-1001",
      "name": "张三"
    },
    "debugMode": true
  },
  "headers": {
    "X-Custom-Header": "custom-value"
  },
  "params": {
    "debug": "true"
  },
  "body": "{\"custom\": \"override body\"}",
  "forceSync": false,
  "timeout": 10000,
  "traceId": "trace-001"
}
```

### 3.2 CallRequest 参数说明
| 字段 | 类型 | 说明 |
|------|------|------|
| `context` | Map<String, Object> | **必须**，上下文变量，支持任意嵌套结构 |
| `headers` | Map<String, String> | 自定义请求头（覆盖客户端配置） |
| `params` | Map<String, String> | 自定义查询参数（覆盖客户端配置） |
| `body` | String | 自定义请求体（替换客户端配置） |
| `callbackUrl` | String | 异步回调URL（覆盖客户端配置） |
| `callbackTimeout` | Integer | 异步回调超时时间（覆盖客户端配置） |
| `skipRetry` | Boolean | 跳过重试 |
| `forceSync` | Boolean | 强制同步执行 |
| `timeout` | Integer | 自定义超时时间（毫秒） |
| `traceId` | String | 跟踪ID，用于调用链追踪 |

### 3.3 Java API调用示例

除了通过HTTP API调用Webhook客户端，系统还提供了完整的Java Service API，方便在Spring Boot应用内部直接调用。

#### 3.3.1 服务依赖注入

```java
import com.example.webhook.service.WebhookClientService;
import com.example.webhook.engine.CallExecutor;
import com.example.webhook.dto.CallRequest;
import com.example.webhook.dto.CallResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MyBusinessService {

    @Autowired
    private WebhookClientService webhookClientService;

    @Autowired
    private CallExecutor callExecutor;

    // 业务方法...
}
```

#### 3.3.2 核心调用流程

```java
public CallResponse callWebhookClient(String clientId, Map<String, Object> contextVariables) {
    // 1. 创建调用请求
    CallRequest callRequest = CallRequest.builder()
        .context(contextVariables)           // 上下文变量（必须）
        .headers(customHeaders)              // 可选：自定义请求头（Map<String, String>）
        .params(customParams)                // 可选：自定义查询参数（Map<String, String>）
        .body(customBody)                    // 可选：自定义请求体（String）
        .forceSync(true)                     // 可选：强制同步执行（默认false）
        .timeout(30000)                      // 可选：自定义超时时间（毫秒）
        .traceId(UUID.randomUUID().toString()) // 可选：跟踪ID
        .build();

    // 2. 获取Webhook客户端配置
    // 方式一：通过Repository直接获取
    // WebhookClient webhookClient = webhookClientRepository.findById(clientId).orElseThrow(...);

    // 方式二：通过Service获取（推荐）
    WebhookClientResponse clientConfig = webhookClientService.getWebhookClientById(clientId);

    // 3. 执行调用
    CallResponse response = callExecutor.execute(clientConfig, callRequest);

    // 4. 处理响应
    if (response.isSuccess()) {
        // 获取解析后的数据
        Map<String, Object> parsedData = response.getData();
        // 获取原始响应
        String rawResponse = response.getRawResponse();
        // 获取HTTP状态码
        Integer statusCode = response.getStatusCode();
        // 获取调用耗时
        Integer duration = response.getDuration();

        return response;
    } else {
        // 处理调用失败
        String errorMessage = response.getErrorMessage();
        Map<String, Object> errorDetails = response.getErrorDetails();
        throw new RuntimeException("Webhook调用失败: " + errorMessage);
    }
}
```

#### 3.3.3 完整业务示例

```java
@Service
public class OrderNotificationService {

    @Autowired
    private CallExecutor callExecutor;

    @Autowired
    private WebhookClientService webhookClientService;

    /**
     * 发送订单通知
     */
    public void sendOrderNotification(String orderId, String userId, BigDecimal amount) {
        // 构建上下文变量
        Map<String, Object> context = new HashMap<>();
        context.put("timestamp", System.currentTimeMillis());
        context.put("orderId", orderId);
        context.put("userId", userId);
        context.put("amount", amount);

        // 嵌套结构示例
        Map<String, Object> order = new HashMap<>();
        order.put("id", orderId);
        order.put("amount", amount);
        order.put("currency", "CNY");

        Map<String, Object> user = new HashMap<>();
        user.put("id", userId);
        user.put("name", "张三");
        user.put("email", "zhangsan@example.com");

        context.put("order", order);
        context.put("user", user);

        // 创建调用请求
        CallRequest callRequest = CallRequest.builder()
            .context(context)
            .forceSync(true)  // 测试时强制同步，生产环境根据配置决定
            .traceId("order-notify-" + orderId)
            .build();

        try {
            // 获取订单通知Webhook客户端（假设名称为"order-notification"）
            WebhookClientResponse client = webhookClientService.searchWebhookClientsByName("order-notification")
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未找到订单通知Webhook客户端"));

            // 执行调用
            CallResponse response = callExecutor.execute(client, callRequest);

            if (response.isSuccess()) {
                log.info("订单通知发送成功: orderId={}, duration={}ms", orderId, response.getDuration());

                // 获取解析后的数据（如果客户端配置了响应解析）
                if (response.getData() != null) {
                    Map<String, Object> data = response.getData();
                    Boolean success = (Boolean) data.get("success");
                    String message = (String) data.get("message");
                    log.info("响应数据: success={}, message={}", success, message);
                }
            } else {
                log.error("订单通知发送失败: orderId={}, error={}", orderId, response.getErrorMessage());
                // 可以根据错误类型进行重试或通知
            }
        } catch (Exception e) {
            log.error("订单通知异常: orderId={}", orderId, e);
            throw new RuntimeException("订单通知失败", e);
        }
    }
}
```

#### 3.3.4 主要API方法说明

**WebhookClientService 服务方法：**

| 方法 | 说明 | 使用场景 |
|------|------|----------|
| `getWebhookClientById(String id)` | 根据ID获取Webhook客户端配置 | 精确查找已配置的客户端 |
| `searchWebhookClientsByName(String name)` | 根据名称搜索客户端 | 按名称查找客户端（支持模糊搜索） |
| `getWebhookClientsByEnabled(Boolean enabled)` | 根据启用状态筛选 | 获取所有启用的客户端 |
| `getAllWebhookClients()` | 获取所有客户端配置 | 系统管理功能 |
| `createWebhookClient(WebhookClientCreateRequest)` | 创建客户端配置 | 动态配置管理 |
| `updateWebhookClient(String id, WebhookClientUpdateRequest)` | 更新客户端配置 | 配置维护 |
| `enableWebhookClient(String id)` | 启用客户端 | 状态管理 |
| `disableWebhookClient(String id)` | 禁用客户端 | 状态管理 |
| `testWebhookClient(String id, Object testData)` | 测试客户端 | 配置验证 |

**CallExecutor 执行器方法：**

| 方法 | 说明 | 使用场景 |
|------|------|----------|
| `execute(WebhookClientResponse client, CallRequest request)` | 执行Webhook调用 | 通用调用，自动判断同步/异步 |
| `executeSync(WebhookClientResponse client, CallRequest request)` | 执行同步调用 | 需要立即获取结果的场景 |
| `executeAsync(WebhookClientResponse client, CallRequest request)` | 执行异步调用 | 后台处理，不阻塞当前线程 |
| `getAsyncResult(String callRecordId)` | 获取异步调用结果 | 查询异步执行结果 |
| `retryCall(String callRecordId)` | 重试失败的调用 | 错误恢复 |
| `validateClient(WebhookClientResponse client)` | 验证客户端配置 | 配置检查 |

#### 3.3.5 错误处理和最佳实践

1. **异常处理**：
   ```java
   try {
       CallResponse response = callExecutor.execute(client, callRequest);
       if (!response.isSuccess()) {
           // 业务级别的错误处理
           log.warn("Webhook调用业务失败: {}", response.getErrorMessage());
           // 根据错误类型决定是否重试
       }
   } catch (IllegalArgumentException e) {
       // 参数错误，如客户端不存在
       log.error("参数错误: {}", e.getMessage());
   } catch (IllegalStateException e) {
       // 状态错误，如客户端已禁用
       log.error("状态错误: {}", e.getMessage());
   } catch (Exception e) {
       // 系统异常
       log.error("系统异常: {}", e.getMessage(), e);
   }
   ```

2. **最佳实践**：
   - **变量管理**：敏感信息（如API Token）通过context传递，不要硬编码
   - **超时设置**：根据业务需求合理设置超时时间
   - **同步/异步选择**：
     - 同步：需要立即获取结果的场景（如支付回调验证）
     - 异步：后台处理，不关心立即结果的场景（如通知发送）
   - **重试机制**：利用客户端配置的重试功能，或通过`retryCall()`手动重试
   - **日志记录**：记录traceId以便追踪调用链

3. **性能考虑**：
   - 批量调用时考虑使用异步方式
   - 合理设置连接池大小（通过HTTP客户端配置）
   - 监控调用耗时和成功率

#### 3.3.6 配置类位置参考

| 类名 | 包路径 | 说明 |
|------|--------|------|
| `WebhookClientService` | `com.example.webhook.service` | Webhook客户端管理服务接口 |
| `WebhookClientServiceImpl` | `com.example.webhook.service.impl` | 服务实现类 |
| `CallExecutor` | `com.example.webhook.engine` | 调用执行器接口 |
| `DefaultCallExecutor` | `com.example.webhook.engine.impl` | 执行器实现类 |
| `CallRequest` | `com.example.webhook.dto` | 调用请求DTO |
| `CallResponse` | `com.example.webhook.dto` | 调用响应DTO |
| `WebhookClientCreateRequest` | `com.example.webhook.dto` | 创建客户端请求DTO |
| `WebhookClientResponse` | `com.example.webhook.dto` | 客户端响应DTO |

## 4. 高级调用接口

### 4.1 快速调用（无需预先配置）
**端点**: `POST /api/webhook-calls/quick-call`
**说明**: 无需预先配置Webhook Client，直接执行一次性调用。

```bash
curl -X POST http://localhost:8080/api/webhook-calls/quick-call \
  -H "Content-Type: application/json" \
  -d '{
    "method": "POST",
    "url": "https://api.example.com/notify",
    "headers": {
      "Authorization": "Bearer ${apiToken}",
      "Content-Type": "application/json"
    },
    "body": "{\"message\": \"${message}\", \"timestamp\": ${timestamp}}",
    "params": {
      "debug": "${debugMode}"
    },
    "timeout": 30000,
    "context": {
      "apiToken": "eyJhbGciOiJIUzI1NiIs...",
      "message": "Hello from quick call",
      "timestamp": 1767330000000,
      "debugMode": true
    }
  }'
```

### 4.2 健康检查接口
**端点**: `GET /api/webhook-calls/health/{clientId}`
**说明**: 检查Webhook Client的可用性和配置有效性。

```bash
curl -X GET http://localhost:8080/api/webhook-calls/health/dafd7784-ea98-4a32-938a-e83e9bd3dd72
```

**响应示例**:
```json
{
  "success": true,
  "clientId": "dafd7784-ea98-4a32-938a-e83e9bd3dd72",
  "clientName": "订单通知",
  "enabled": true,
  "healthStatus": "HEALTHY",
  "lastCallTime": "2026-01-02T14:30:25.123Z",
  "lastCallStatus": "success",
  "averageResponseTime": 245
}
```

### 4.3 按名称调用接口
**端点**: `POST /api/webhook-calls/by-name/{clientName}`
**说明**: 根据Webhook Client的名称执行调用，避免需要记住clientId。

```bash
curl -X POST http://localhost:8080/api/webhook-calls/by-name/order-notification \
  -H "Content-Type: application/json" \
  -d '{
    "context": {
      "timestamp": 1767330000000,
      "order": {
        "id": "ORD-001",
        "amount": 299.99
      }
    },
    "traceId": "call-by-name-001"
  }'
```

### 4.4 验证配置接口
**端点**: `POST /api/webhook-calls/validate/{clientId}`
**说明**: 验证Webhook Client配置的有效性，包括URL可达性、变量引用正确性等。

```bash
curl -X POST http://localhost:8080/api/webhook-calls/validate/dafd7784-ea98-4a32-938a-e83e9bd3dd72 \
  -H "Content-Type: application/json" \
  -d '{
    "context": {
      "apiToken": "test-token",
      "userId": "test-123"
    }
  }'
```

**响应示例**:
```json
{
  "success": true,
  "clientId": "dafd7784-ea98-4a32-938a-e83e9bd3dd72",
  "validationResults": [
    {
      "field": "url",
      "valid": true,
      "message": "URL格式正确"
    },
    {
      "field": "headers",
      "valid": true,
      "message": "Headers配置正确"
    },
    {
      "field": "variables",
      "valid": true,
      "message": "所有变量引用都可解析"
    }
  ]
}
```

## 5. 测试调用接口

**注意**：系统已取消简化测试接口，统一使用标准测试接口：
- `POST /api/webhook-calls/test/{clientId}` - 返回标准CallResponse格式，用于完整的调用测试

### 5.1 前端测试（推荐）
通过Web界面测试，直接传递context内的结构：

**前端构造**：
```javascript
// 构建完整的CallRequest对象
const testRequest = {
  context: {
    timestamp: 1767330000000,
    apiToken: "test-token",
    userId: "test-123"
    // 支持任意嵌套结构
  },
  headers: {
    "X-Custom-Header": "custom-value"
  },
  params: {
    debug: "true"
  },
  body: "{\"custom\": \"override body\"}", // 可选，覆盖客户端配置的请求体
  forceSync: false, // false表示使用客户端配置决定同步/异步
  timeout: 10000, // 可选，自定义超时时间
  traceId: "test-001" // 跟踪ID，用于调用链追踪
};

// 调用测试接口（使用标准测试接口）
await webhookClientService.testClient(clientId, testRequest);
```

### 5.2 API测试
**端点**: `POST /api/webhook-calls/test/{clientId}`

```bash
curl -X POST http://localhost:8080/api/webhook-calls/test/dafd7784-ea98-4a32-938a-e83e9bd3dd72 \
  -H "Content-Type: application/json" \
  -d '{
    "timestamp": 1767330000000,
    "nested": {
      "userId": "test123",
      "userInfo": {
        "name": "张三"
      }
    }
  }'
```

**注意**：标准测试接口支持完整的CallRequest结构，也可以只传递context变量（请求体会被自动包装为context）。

## 6. 调用记录管理

### 6.1 查询调用记录
```bash
# 分页查询所有调用记录
GET /api/call-records/page?page=0&size=20

# 查询指定客户端的调用记录
GET /api/call-records/client/{clientId}/page?page=0&size=20

# 查询调用记录详情
GET /api/call-records/{callRecordId}
```

### 6.2 调用记录字段说明
| 字段 | 说明 |
|------|------|
| `contextVariables` | **只保存context内的变量**，不包含外层`"context"`键 |
| `requestHeaders` | 实际发送的请求头 |
| `requestParams` | 实际发送的查询参数 |
| `requestBody` | 实际发送的请求体（变量已替换） |
| `responseBody` | 目标服务返回的响应 |
| `responseHeaders` | 目标服务返回的响应头 |
| `executionLogs` | 执行日志，包含毫秒级时间戳 |
| `parsedData` | 解析后的数据（如果启用解析） |
| `status` | 调用状态：success/failed/pending |
| `duration` | 调用耗时（毫秒） |
| `errorMessage` | 错误信息 |

### 6.3 时间格式
- 列表显示：`HH:mm:ss.SSS`
- 详情显示：`YYYY-MM-DD HH:mm:ss.SSS`
- 执行日志：`HH:mm:ss.SSS`

## 7. 异步调用

### 7.1 配置异步调用
```json
{
  "enableAsync": true,
  "callbackUrl": "https://your-app.com/webhook/callback",
  "callbackTimeout": 30000
}
```

### 7.2 执行异步调用
```bash
# 标准调用接口会自动根据客户端配置决定同步/异步
POST /api/webhook-calls/{clientId}

# 或通过forceSync参数强制同步
{
  "context": {...},
  "forceSync": false  # false表示使用客户端配置
}
```

### 7.3 获取异步结果
```bash
GET /api/webhook-calls/async-result/{callRecordId}
```

## 8. 重试机制

### 8.1 配置重试
```json
{
  "enableRetry": true,
  "maxRetryCount": 3,
  "retryInterval": 5000
}
```

### 8.2 手动重试
```bash
POST /api/webhook-calls/retry/{callRecordId}
```

## 9. 完整示例

### 9.1 创建订单通知Webhook Client
```json
{
  "name": "order-notification",
  "description": "订单状态变更通知",
  "method": "POST",
  "url": "https://api.example.com/orders/notify",
  "enabled": true,
  "timeout": 30000,
  "contentType": "application/json",
  "headers": [
    "Authorization: Bearer ${apiToken}",
    "X-API-Version: 1.0",
    "Content-Type: application/json"
  ],
  "body": "{\"order\": {\"id\": \"${order.id}\", \"amount\": ${order.amount}}, \"user\": {\"id\": \"${user.id}\", \"name\": \"${user.name}\"}, \"timestamp\": ${timestamp}}",
  "enableParsing": true,
  "parsingRules": "[{\"name\": \"success\", \"path\": \"$.success\"}, {\"name\": \"message\", \"path\": \"$.message\"}]",
  "enableRetry": true,
  "maxRetryCount": 3,
  "retryInterval": 5000
}
```

### 9.2 执行订单通知调用
```bash
curl -X POST http://localhost:8080/api/webhook-calls/{clientId} \
  -H "Content-Type: application/json" \
  -d '{
    "context": {
      "timestamp": 1767330000000,
      "apiToken": "eyJhbGciOiJIUzI1NiIs...",
      "order": {
        "id": "ORD-20250102-001",
        "amount": 299.99,
        "currency": "CNY"
      },
      "user": {
        "id": "USR-1001",
        "name": "张三",
        "email": "zhangsan@example.com"
      }
    },
    "traceId": "order-notify-001"
  }'
```

### 9.3 解析响应数据
如果Webhook Client配置了`enableParsing: true`，响应会包含解析后的数据：
```json
{
  "success": true,
  "callRecordId": "62e9aab1-3b7c-4dc8-99e8-2655e86e87e7",
  "statusCode": 200,
  "duration": 452,
  "data": {
    "success": true,
    "message": "Order notification sent successfully"
  },
  "rawResponse": "{\"success\": true, \"message\": \"Order notification sent successfully\", \"timestamp\": 1767330000000}",
  "callType": "sync",
  "async": false
}
```

## 10. 变量引用示例

### 10.1 基础变量
```json
{
  "context": {
    "userId": "USR-1001",
    "timestamp": 1767330000000,
    "apiKey": "abc123def456"
  }
}
```

**引用方式**：
- `${userId}` → `"USR-1001"`
- `${timestamp}` → `1767330000000`
- `${apiKey}` → `"abc123def456"`

### 10.2 嵌套变量
```json
{
  "context": {
    "user": {
      "id": "USR-1001",
      "profile": {
        "name": "张三",
        "email": "zhangsan@example.com",
        "address": {
          "city": "北京",
          "district": "朝阳区"
        }
      }
    }
  }
}
```

**引用方式**：
- `${user.id}` → `"USR-1001"`
- `${user.profile.name}` → `"张三"`
- `${user.profile.email}` → `"zhangsan@example.com"`
- `${user.profile.address.city}` → `"北京"`

### 10.3 实际使用示例
```json
{
  "url": "https://api.example.com/users/${user.id}/orders",
  "headers": [{"key": "Authorization", "value": "Bearer ${apiKey}"}],
  "body": "{\"user\": {\"name\": \"${user.profile.name}\", \"email\": \"${user.profile.email}\"}, \"timestamp\": ${timestamp}}",
  "params": [{"key": "city", "value": "${user.profile.address.city}"}]
}
```

## 11. 错误处理

### 11.1 常见错误
| 错误码 | 说明 | 解决方案 |
|--------|------|----------|
| 400 | 参数验证失败 | 检查请求参数格式 |
| 404 | Webhook客户端不存在 | 检查clientId是否正确 |
| 500 | 内部服务器错误 | 查看服务日志 |
| 503 | 目标服务不可用 | 检查目标URL是否可访问 |

### 11.2 变量替换失败
- 变量未找到时，保持原占位符不替换
- 记录警告日志，不影响调用执行
- 可在调用记录中查看具体替换情况

## 12. 监控与调试

### 12.1 调用记录页面
- 查看所有调用历史
- 按客户端筛选
- 查看调用详情（请求/响应数据）

### 12.2 执行日志
- 毫秒级时间戳记录
- 包含HTTP调用详情
- 错误堆栈信息

### 12.3 健康检查
```bash
GET /api/webhook-calls/health/{clientId}
```

## 13. 安全建议

1. **API Token管理**：使用context变量传递敏感信息，避免硬编码
2. **HTTPS协议**：生产环境使用HTTPS协议
3. **超时设置**：合理设置超时时间，避免长时间阻塞
4. **重试策略**：根据业务需求配置重试机制
5. **访问控制**：建议在生产环境添加API认证

## 14. 限制与约束

1. **变量嵌套深度**：支持任意深度，但建议不超过10层
2. **请求体大小**：默认最大10MB
3. **超时时间**：最大300秒（300000毫秒）
4. **重试次数**：最大10次
5. **解析规则**：支持标准JSON Path语法

## 15. 更新记录

| 日期 | 版本 | 更新内容 |
|------|------|----------|
| 2026-01-02 | 1.0 | 初始版本，支持嵌套context变量、变量替换、调用记录管理 |
| 2026-01-02 | 1.1 | 新增高级调用接口文档（快速调用、健康检查、按名称调用、验证接口），完善URL变量替换说明 |
| 2026-01-02 | 1.2 | 新增Webhook Client管理API参考文档，统一请求格式为对象数组（headers、params、parsingRules），取消简化测试接口说明 |
| 2026-01-02 | 1.3 | 新增Java Service API调用说明，提供完整的Java编程接口文档 |

## 16. 技术支持

如有问题或建议，请联系：
- 项目仓库：https://github.com/example/webhook-manager
- 文档更新：请提交Pull Request

---

**最后更新：2026年01月02日**