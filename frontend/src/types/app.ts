// 应用状态类型定义

export type ThemeType = 'light' | 'dark' | 'auto'
export type LayoutType = 'default' | 'compact' | 'fullscreen'

export interface AppState {
  theme: ThemeType
  layout: LayoutType
  language: string
  sidebarCollapsed: boolean
  isLoading: boolean
  version: string
  title: string
}

// API 响应类型（从@/types/api重新导出）
export type { ApiResponse, PaginatedResponse, ErrorResponse } from '@/types/api'

// 错误类型
export interface ApiError {
  code: number
  message: string
  details?: any
  timestamp: string
}

// Webhook 客户端相关类型
export interface WebhookClient {
  id: string
  name: string
  description: string | null
  method: string
  url: string
  enabled: boolean
  timeout: number
  enableRetry: boolean
  maxRetryCount: number
  retryInterval: number
  contentType: string
  headers: Array<{ key: string; value: string }> | null
  body: string | null
  params: Array<{ key: string; value: string }> | null
  enableParsing: boolean
  parsingRules: ParsingRule[] | null
  enableAsync: boolean
  callbackUrl: string | null
  callbackTimeout: number | null
  authenticationConfig: string | null
  createdBy: string
  updatedBy: string
  createdAt: string
  updatedAt: string
}

export interface ParsingRule {
  path: string
  name: string
  type: string
  defaultValue: string
}

export interface CreateWebhookClientDto {
  name: string
  description?: string | null
  method: string
  url: string
  enabled?: boolean
  timeout?: number
  enableRetry?: boolean
  maxRetryCount?: number
  retryInterval?: number
  contentType?: string
  headers?: Array<{ key: string; value: string }> | null
  body?: string | null
  params?: Array<{ key: string; value: string }> | null
  enableParsing?: boolean
  parsingRules?: ParsingRule[] | null
  enableAsync?: boolean
  callbackUrl?: string | null
  callbackTimeout?: number | null
}

// 调用记录相关类型
export interface CallRecord {
  id: string
  clientId: string
  clientName: string
  clientEnabled: boolean
  method: string
  url: string
  callType: 'sync' | 'async'
  status: 'success' | 'failure' | 'pending' | 'timeout'
  statusCode: number | null
  duration: number | null
  retryCount: number
  requestHeaders: Record<string, string>
  requestParams: Record<string, any>
  requestBody: any
  responseHeaders: Record<string, string>
  responseBody: any
  parsedData: Record<string, any>
  contextVariables: Record<string, any>
  errorMessage: string | null
  executionLogs: ExecutionLog[]
  createdAt: string
  updatedAt: string
}

export interface ExecutionLog {
  timestamp: string
  level: 'INFO' | 'WARN' | 'ERROR' | 'DEBUG'
  message: string
  details?: any
}

export interface TestCallRequest {
  clientId: string
  mode: 'sync' | 'async'
  variables: Record<string, any>
  customBody?: any
}

export interface TestCallResponse {
  success: boolean
  statusCode: number
  statusText: string
  duration: number
  response: any
  parsedData?: Array<{
    name: string
    value: any
    type: string
    source: string
  }>
  requestHeaders: Record<string, string>
  requestBody: any
}

// 用户相关类型
export interface User {
  id: string
  username: string
  email: string
  name: string
  role: 'admin' | 'user' | 'viewer'
  avatar?: string
  createdAt: string
  updatedAt: string
}

export interface LoginRequest {
  username: string
  password: string
  rememberMe?: boolean
}

export interface RegisterRequest {
  username: string
  email: string
  password: string
  name: string
  phone?: string
  company?: string
  position?: string
  timezone: string
  language: string
  notifications: string[]
  subscribeNewsletter: boolean
}

// 系统状态类型
export interface HealthStatus {
  status: 'UP' | 'DOWN'
  version: string
  timestamp: string
  details?: {
    database?: {
      status: 'UP' | 'DOWN'
      message?: string
    }
    diskSpace?: {
      status: 'UP' | 'DOWN'
      free: number
      total: number
      threshold: number
    }
  }
}
