# 标准调用接口

## ADDED Requirements

### Requirement: 标准化调用 API
系统 SHALL 提供标准化的 webhook client 调用 API。

#### Scenario: 同步调用 API
当用户调用同步执行 API 时，系统应该立即执行 webhook 调用并返回结构化的响应对象。

#### Scenario: 异步调用 API
当用户调用异步执行 API 时，系统应该返回任务 ID 并在后台执行调用。

### Requirement: 调用上下文支持
系统 SHALL 支持调用时传入上下文对象。

#### Scenario: 上下文变量传递
当用户调用 webhook client 时，系统应该允许传递包含变量的上下文对象。

#### Scenario: 上下文元数据记录
系统应该记录调用上下文中的元数据信息，用于跟踪和审计。

### Requirement: 配置参数变量替换
系统 SHALL 支持 webhook client 配置中的参数从上下文获取变量。

#### Scenario: URL 变量替换
当配置的 URL 中包含变量占位符时，系统应该从上下文中获取变量值进行替换。

#### Scenario: 请求头变量替换
当配置的请求头中包含变量占位符时，系统应该从上下文中获取变量值进行替换。

#### Scenario: 请求体变量替换
当配置的请求体中包含变量占位符时，系统应该从上下文中获取变量值进行替换。

### Requirement: 结构化响应返回
系统 SHALL 返回结构化的响应对象，包含配置的返回数据项。

#### Scenario: 解析数据返回
当调用成功时，系统应该返回根据解析配置提取的结构化数据。

#### Scenario: 完整响应信息返回
系统应该返回完整的响应信息，包括 HTTP 状态码、响应头、响应时间等。

### Requirement: 变量替换引擎
系统 SHALL 实现强大的变量替换引擎。

#### Scenario: 多级变量访问
系统应该支持多级变量访问语法，如 `${context.variables.user.profile.email}`。

#### Scenario: 变量优先级处理
当同一变量有多个来源时，系统应该按照定义的优先级规则选择值。

#### Scenario: 默认值支持
当变量不存在时，系统应该支持配置默认值，如 `${context.variables.userId:guest}`。

### Requirement: 错误处理和验证
系统 SHALL 提供完善的错误处理和验证机制。

#### Scenario: 变量替换错误处理
当变量替换失败时，系统应该提供详细的错误信息并支持继续执行或失败处理。

#### Scenario: 参数验证
当调用参数无效时，系统应该返回详细的验证错误信息。

## MODIFIED Requirements

### N/A
没有需要修改的现有需求。

## REMOVED Requirements

### N/A
没有需要移除的现有需求。