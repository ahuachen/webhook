# Webhook Client 调用执行和记录管理系统设计

## 架构概述

### 系统组件
```
调用执行和记录管理系统
├── 调用执行引擎
│   ├── 同步调用执行器
│   ├── 异步调用执行器
│   └── 回调处理器
├── 响应解析系统
│   ├── JSON Path 解析器
│   ├── 解析规则引擎
│   └── 数据提取器
├── 调用记录管理
│   ├── 记录存储服务
│   ├── 记录查询服务
│   └── 记录分析服务
├── 异步回调系统
│   ├── 回调队列
│   ├── 回调执行器
│   └── 回调状态跟踪
└── 用户界面
    ├── 调用执行界面
    ├── 调用记录查询界面
    └── 调用结果详情界面
```

### 数据模型设计

#### 调用记录实体
```java
class CallExecutionRecord {
    Long id;
    String executionId;          // 执行ID（UUID）
    WebhookClientConfig config;  // 使用的配置
    ExecutionMode mode;          // 执行模式：SYNC, ASYNC
    CallStatus status;           // 状态：PENDING, RUNNING, SUCCESS, FAILED
    RequestData request;         // 请求数据
    ResponseData response;       // 响应数据
    ParsedData parsedData;       // 解析后的数据
    CallbackData callback;       // 回调数据
    ExecutionMetrics metrics;    // 执行指标
    Timestamps timestamps;       // 时间戳
    ErrorInfo error;            // 错误信息
}

class RequestData {
    String url;
    String method;
    Map<String, String> headers;
    String body;
    Map<String, String> parameters;
}

class ResponseData {
    Integer statusCode;
    Map<String, String> headers;
    String body;
    String contentType;
    Long responseTime;          // 响应时间（毫秒）
}

class ParsedData {
    Map<String, Object> extractedFields; // 提取的字段
    Boolean parsingSuccess;              // 解析是否成功
    String parsingError;                 // 解析错误信息
    String rawParsedResult;              // 原始解析结果
}
```

#### 解析配置实体
```java
class ResponseParsingConfig {
    Long id;
    String name;
    String description;
    List<FieldExtractionRule> extractionRules; // 字段提取规则
    ValidationRule validationRule;             // 验证规则
    TransformationRule transformationRule;     // 转换规则
}

class FieldExtractionRule {
    String fieldName;          // 字段名称
    String jsonPath;           // JSON Path 表达式
    String dataType;           // 数据类型：STRING, NUMBER, BOOLEAN, OBJECT, ARRAY
    Boolean required;          // 是否必需
    String defaultValue;       // 默认值
    String description;        // 字段描述
}
```

#### 回调配置实体
```java
class CallbackConfig {
    Long id;
    String callbackUrl;        // 回调URL
    String httpMethod;         // 回调HTTP方法
    Map<String, String> headers; // 回调请求头
    CallbackDataTemplate dataTemplate; // 回调数据模板
    RetryConfig retryConfig;   // 重试配置
    TimeoutConfig timeoutConfig; // 超时配置
    CallbackTriggerCondition triggerCondition; // 触发条件
}

class CallbackDataTemplate {
    String templateType;       // 模板类型：JSON, XML, FORM
    String templateContent;    // 模板内容
    List<TemplateVariable> variables; // 模板变量
}

#### 调用上下文和变量系统
```java
class CallContext {
    String executionId;                    // 执行ID
    Map<String, Object> variables;         // 上下文变量
    Map<String, Object> systemVariables;   // 系统变量
    Map<String, Object> userVariables;     // 用户变量
    CallMetadata metadata;                 // 调用元数据
}

class CallMetadata {
    String callerId;          // 调用者ID
    String callerType;        // 调用者类型（API、界面、定时任务等）
    String traceId;           // 跟踪ID
    Long timestamp;           // 调用时间戳
    Map<String, String> tags; // 调用标签
}

class WebhookClientResponse {
    String executionId;                   // 执行ID
    CallStatus status;                    // 执行状态
    Integer httpStatusCode;               // HTTP状态码
    Map<String, Object> extractedData;    // 提取的数据（根据解析配置）
    Map<String, String> responseHeaders;  // 响应头
    Long responseTime;                    // 响应时间（毫秒）
    ErrorInfo error;                      // 错误信息
    CallContext context;                  // 调用上下文
    Timestamps timestamps;                // 时间戳
}

// 变量替换配置
class VariablePlaceholderConfig {
    String placeholderPattern;            // 占位符模式，如 "${varName}"
    String variablePrefix;                // 变量前缀，如 "context."
    String variableSuffix;                // 变量后缀，如 ""
    List<VariableSource> sources;         // 变量来源
}

class VariableSource {
    String sourceType;                    // 来源类型：CONTEXT, SYSTEM, ENV, CONFIG
    String sourcePath;                    // 来源路径
    Integer priority;                     // 优先级
}
```
```

## 标准调用接口设计

### 调用方式 API
系统提供标准化的调用接口，支持多种调用方式：

#### 1. 同步调用接口
```java
// Java SDK 调用方式
WebhookClientResponse response = webhookClient.executeSync(
    "config-id",          // 配置ID
    callContext,          // 调用上下文
    overrideParams        // 覆盖参数（可选）
);

// REST API 调用方式
POST /api/webhook-clients/{configId}/execute/sync
{
  "context": {
    "variables": {
      "userId": "12345",
      "orderId": "ORD-67890"
    },
    "metadata": {
      "callerId": "order-service",
      "traceId": "trace-123"
    }
  },
  "overrideParams": {
    "url": "https://api.example.com/orders/${context.variables.orderId}",
    "headers": {
      "X-User-Id": "${context.variables.userId}"
    }
  }
}
```

#### 2. 异步调用接口
```java
// Java SDK 调用方式
String taskId = webhookClient.executeAsync(
    "config-id",          // 配置ID
    callContext,          // 调用上下文
    overrideParams,       // 覆盖参数（可选）
    callbackConfig        // 回调配置（可选）
);

// REST API 调用方式
POST /api/webhook-clients/{configId}/execute/async
{
  "context": { ... },
  "overrideParams": { ... },
  "callback": {
    "url": "https://callback.example.com/notify",
    "dataTemplate": { ... }
  }
}
```

### 上下文变量系统
调用时传入的 `CallContext` 对象提供变量来源，支持多级变量访问：

#### 变量访问语法
- `${context.variables.userId}` - 访问上下文变量
- `${system.env.API_KEY}` - 访问系统环境变量
- `${config.params.timeout}` - 访问配置参数
- `${user.metadata.email}` - 访问用户元数据

#### 变量优先级
1. **调用时覆盖参数**（最高优先级）
2. **上下文变量**（`context.variables.*`）
3. **用户变量**（`user.*`）
4. **系统变量**（`system.*`）
5. **配置默认值**（最低优先级）

### 配置参数变量替换
Webhook client 配置中的参数支持变量替换：

#### 支持变量替换的配置项
1. **URL**: `https://api.example.com/users/${context.variables.userId}`
2. **请求头**: `{"Authorization": "Bearer ${system.env.API_TOKEN}"}`
3. **请求体**: `{"orderId": "${context.variables.orderId}"}`
4. **查询参数**: `?userId=${context.variables.userId}`
5. **路径参数**: `/users/${context.variables.userId}/orders`

#### 变量替换示例
```yaml
# Webhook client 配置
url: "https://api.example.com/orders/${context.variables.orderId}"
method: "GET"
headers:
  Authorization: "Bearer ${system.env.API_TOKEN}"
  X-User-Id: "${context.variables.userId}"
body: |
  {
    "order": {
      "id": "${context.variables.orderId}",
      "userId": "${context.variables.userId}",
      "timestamp": "${system.timestamp}"
    }
  }
```

### 结构化响应对象
调用返回的 `WebhookClientResponse` 对象包含：

#### 响应结构
```json
{
  "executionId": "exec-123456",
  "status": "SUCCESS",
  "httpStatusCode": 200,
  "extractedData": {
    "orderId": "ORD-67890",
    "totalAmount": 99.99,
    "status": "completed"
  },
  "responseHeaders": {
    "Content-Type": "application/json",
    "X-RateLimit-Limit": "1000"
  },
  "responseTime": 150,
  "error": null,
  "context": {
    "variables": {
      "userId": "12345",
      "orderId": "ORD-67890"
    },
    "metadata": {
      "callerId": "order-service",
      "traceId": "trace-123"
    }
  },
  "timestamps": {
    "startedAt": "2024-01-01T10:00:00Z",
    "completedAt": "2024-01-01T10:00:00.150Z"
  }
}
```

#### 响应状态定义
- `SUCCESS`: 调用成功且解析成功
- `PARTIAL_SUCCESS`: 调用成功但解析部分失败
- `HTTP_ERROR`: HTTP 调用失败（非2xx状态码）
- `NETWORK_ERROR`: 网络错误（超时、连接失败等）
- `PARSING_ERROR`: 响应解析错误
- `VALIDATION_ERROR`: 参数验证错误

### 变量替换引擎
系统实现强大的变量替换引擎：

#### 替换流程
```
1. 解析配置中的变量占位符
2. 根据变量来源查找变量值
3. 应用变量优先级规则
4. 执行变量替换
5. 验证替换结果
```

#### 高级特性
1. **嵌套变量**: `${context.variables.${dynamicKey}}`
2. **默认值**: `${context.variables.userId:default-user}`
3. **表达式**: `${context.variables.price * context.variables.quantity}`
4. **函数调用**: `${system.utils.uuid()}`

## 调用执行流程

### 同步调用流程
```
1. 接收调用请求
2. 验证配置和参数
3. 创建调用记录（状态：RUNNING）
4. 执行HTTP调用
5. 解析响应数据
6. 更新调用记录（状态：SUCCESS/FAILED）
7. 返回调用结果
```

### 异步调用流程
```
1. 接收调用请求
2. 验证配置和参数
3. 创建调用记录（状态：PENDING）
4. 提交到异步任务队列
5. 异步执行HTTP调用
6. 解析响应数据
7. 触发回调（如果配置）
8. 更新调用记录（状态：SUCCESS/FAILED）
9. 返回异步任务ID
```

### 回调执行流程
```
1. 调用执行完成
2. 检查回调配置
3. 准备回调数据
4. 执行回调调用
5. 记录回调结果
6. 重试（如果失败）
```

## 响应解析系统

### JSON Path 支持
系统将集成 JSON Path 库（如 Jayway JsonPath）支持以下功能：

#### 支持的 JSON Path 表达式
- `$.store.book[0].title` - 获取特定路径
- `$.store.book[*].author` - 获取所有作者
- `$.store.book[?(@.price < 10)]` - 过滤条件
- `$.store.book.length()` - 函数支持
- `$..book[?(@.isbn)]` - 递归搜索

#### 解析配置示例
```json
{
  "extractionRules": [
    {
      "fieldName": "userId",
      "jsonPath": "$.data.user.id",
      "dataType": "STRING",
      "required": true
    },
    {
      "fieldName": "userName",
      "jsonPath": "$.data.user.name",
      "dataType": "STRING",
      "required": false,
      "defaultValue": "Unknown"
    },
    {
      "fieldName": "itemsCount",
      "jsonPath": "$.data.items.length()",
      "dataType": "NUMBER",
      "required": true
    }
  ]
}
```

### 解析结果处理
1. **数据提取**: 根据 JSON Path 提取指定字段
2. **类型转换**: 自动进行数据类型转换
3. **验证检查**: 检查必需字段和数据类型
4. **默认值处理**: 应用默认值（如果字段不存在）
5. **错误处理**: 记录解析错误和警告

## 调用记录管理

### 记录存储策略
1. **完整存储**: 存储完整的请求和响应数据
2. **敏感信息脱敏**: 密码、Token 等敏感信息脱敏存储
3. **数据压缩**: 大型响应体压缩存储
4. **归档策略**: 旧记录自动归档到冷存储

### 查询功能
1. **基本查询**: 按配置、状态、时间范围查询
2. **高级搜索**: 全文搜索、响应内容搜索
3. **统计分析**: 成功率、平均响应时间、错误分布
4. **导出功能**: 支持 CSV、JSON 格式导出

### 性能优化
1. **分页查询**: 大数据集的分页查询
2. **索引优化**: 常用查询字段建立索引
3. **缓存策略**: 热点查询结果缓存
4. **异步处理**: 统计计算异步执行

## 异步回调系统

### 回调触发条件
1. **成功回调**: 仅当调用成功时触发
2. **失败回调**: 仅当调用失败时触发
3. **始终回调**: 无论成功失败都触发
4. **条件回调**: 基于解析结果的特定条件触发

### 回调数据模板
支持多种数据模板格式：

#### JSON 模板示例
```json
{
  "executionId": "${executionId}",
  "status": "${status}",
  "responseTime": "${responseTime}",
  "extractedData": {
    "userId": "${parsedData.userId}",
    "userName": "${parsedData.userName}"
  },
  "timestamp": "${timestamp}"
}
```

#### 模板变量支持
- `${executionId}` - 执行ID
- `${status}` - 执行状态
- `${responseTime}` - 响应时间
- `${parsedData.fieldName}` - 解析后的字段
- `${request.url}` - 请求URL
- `${response.statusCode}` - 响应状态码

### 回调重试机制
1. **重试策略**: 指数退避重试
2. **最大重试次数**: 可配置的最大重试次数
3. **重试间隔**: 可配置的重试间隔时间
4. **死信队列**: 最终失败的回调进入死信队列

## 用户界面设计

### 调用执行界面
1. **配置选择**: 选择要执行的 webhook client 配置
2. **参数覆盖**: 临时覆盖配置参数
3. **执行模式选择**: 同步/异步模式选择
4. **实时结果展示**: 同步调用的实时结果展示

### 调用记录查询界面
1. **记录列表**: 显示所有调用记录
2. **筛选功能**: 按状态、时间、配置等筛选
3. **搜索功能**: 全文搜索调用记录
4. **批量操作**: 批量删除、导出等操作

### 调用结果详情界面
1. **请求详情**: 完整的请求信息展示
2. **响应详情**: 完整的响应信息展示
3. **解析结果**: 解析后的结构化数据展示
4. **回调信息**: 回调执行情况展示
5. **执行指标**: 响应时间、数据大小等指标

## 性能考虑

### 调用执行性能
1. **连接池管理**: HTTP 连接池优化
2. **超时控制**: 合理的连接和读取超时
3. **并发控制**: 控制最大并发调用数
4. **资源限制**: 防止资源耗尽

### 数据库性能
1. **分表策略**: 按时间分表存储调用记录
2. **索引策略**: 优化查询性能的索引设计
3. **归档策略**: 自动归档历史数据
4. **读写分离**: 读写操作分离到不同数据库

### 异步处理性能
1. **消息队列**: 使用消息队列处理异步任务
2. **工作线程池**: 合理配置工作线程数量
3. **批处理**: 批量处理回调任务
4. **流量控制**: 控制回调发送速率

## 安全考虑

### 数据安全
1. **敏感信息加密**: 密码、Token 等加密存储
2. **数据脱敏**: 日志和界面中的敏感信息脱敏
3. **访问控制**: 调用记录的访问权限控制
4. **审计日志**: 所有调用操作的审计日志

### 网络安全
1. **输入验证**: 所有用户输入的严格验证
2. **输出编码**: 防止 XSS 攻击的输出编码
3. **速率限制**: API 调用的速率限制
4. **回调验证**: 回调 URL 的白名单验证

## 监控和告警

### 系统监控
1. **健康检查**: 系统组件健康状态监控
2. **性能监控**: 响应时间、成功率、错误率监控
3. **资源监控**: CPU、内存、数据库连接监控
4. **业务监控**: 调用量、回调成功率监控

### 告警规则
1. **错误率告警**: 调用错误率超过阈值告警
2. **响应时间告警**: 平均响应时间超过阈值告警
3. **回调失败告警**: 回调失败率超过阈值告警
4. **系统异常告警**: 系统组件异常告警

## 扩展性设计

### 插件架构
1. **解析器插件**: 支持自定义解析器
2. **回调处理器插件**: 支持自定义回调处理器
3. **存储插件**: 支持自定义存储后端
4. **监控插件**: 支持自定义监控集成

### 集成点
1. **Webhook 接收集成**: 与 webhook 接收系统集成
2. **监控系统集成**: 与 Prometheus/Grafana 集成
3. **通知系统集成**: 与邮件、Slack 等通知系统集成
4. **数据分析集成**: 与数据分析平台集成