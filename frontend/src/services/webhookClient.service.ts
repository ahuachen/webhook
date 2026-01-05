import { apiService } from './api'
import type {
  WebhookClient,
  CreateWebhookClientDto,
  TestCallResponse
} from '@/types/app'
import type {
  ApiResponse,
  PaginatedResponse
} from '@/types/api'

// 前端与后端DTO映射接口
export interface WebhookClientResponse {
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
  parsingRules: Array<{
    path: string
    name: string
    type: string
    defaultValue: string
  }> | null
  enableAsync: boolean
  callbackUrl: string | null
  callbackTimeout: number | null
  authenticationConfig: string | null
  createdBy: string
  updatedBy: string
  createdAt: string
  updatedAt: string
}

export interface CreateWebhookClientRequest {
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
  parsingRules?: Array<{
    path: string
    name: string
    type: string
    defaultValue: string
  }> | null
  enableAsync?: boolean
  callbackUrl?: string | null
  callbackTimeout?: number | null
}

export interface PageRequest {
  page?: number
  size?: number
  sort?: string
  order?: 'asc' | 'desc'
}

export interface UpdateWebhookClientRequest extends Partial<CreateWebhookClientRequest> {
  id: string
}

class WebhookClientService {
  // 获取所有Webhook客户端
  async getAllClients(): Promise<ApiResponse<WebhookClientResponse[]>> {
    return apiService.get<WebhookClientResponse[]>('/api/webhook-clients')
  }

  // 分页获取Webhook客户端
  async getClients(page: number = 0, size: number = 20): Promise<ApiResponse<PaginatedResponse<WebhookClientResponse>>> {
    return apiService.get<PaginatedResponse<WebhookClientResponse>>('/api/webhook-clients/page', {
      params: { page, size }
    })
  }

  // 分页获取Webhook客户端（兼容旧版本组件）
  async getWebhookClientsByPage(params: PageRequest): Promise<ApiResponse<PaginatedResponse<WebhookClientResponse>>> {
    return this.getClients(params.page || 0, params.size || 20)
  }

  // 根据ID获取Webhook客户端
  async getClientById(id: string): Promise<ApiResponse<WebhookClientResponse>> {
    return apiService.get<WebhookClientResponse>(`/api/webhook-clients/${id}`)
  }

  // 根据名称搜索Webhook客户端
  async searchClientsByName(name: string): Promise<ApiResponse<WebhookClientResponse[]>> {
    return apiService.get<WebhookClientResponse[]>('/api/webhook-clients/search', {
      params: { name }
    })
  }

  // 根据启用状态获取Webhook客户端
  async getClientsByEnabled(enabled: boolean): Promise<ApiResponse<WebhookClientResponse[]>> {
    return apiService.get<WebhookClientResponse[]>(`/api/webhook-clients/enabled/${enabled}`)
  }

  // 创建Webhook客户端
  async createClient(data: CreateWebhookClientRequest): Promise<ApiResponse<WebhookClientResponse>> {
    return apiService.post<WebhookClientResponse>('/api/webhook-clients', data)
  }

  // 更新Webhook客户端
  async updateClient(id: string, data: Partial<CreateWebhookClientRequest>): Promise<ApiResponse<WebhookClientResponse>> {
    return apiService.put<WebhookClientResponse>(`/api/webhook-clients/${id}`, data)
  }

  // 删除Webhook客户端
  async deleteClient(id: string): Promise<ApiResponse<void>> {
    return apiService.delete<void>(`/api/webhook-clients/${id}`)
  }

  // 启用Webhook客户端
  async enableClient(id: string): Promise<ApiResponse<WebhookClientResponse>> {
    return apiService.put<WebhookClientResponse>(`/api/webhook-clients/${id}/enable`)
  }

  // 禁用Webhook客户端
  async disableClient(id: string): Promise<ApiResponse<WebhookClientResponse>> {
    return apiService.put<WebhookClientResponse>(`/api/webhook-clients/${id}/disable`)
  }

  // 测试Webhook客户端（使用标准测试接口）
  async testClient(id: string, testData?: Record<string, any>): Promise<ApiResponse<any>> {
    // 使用标准测试接口，testData应包含完整的CallRequest结构
    // 注意：URL中已包含clientId，所以requestData中不需要clientId字段
    const requestData = testData || {}

    return apiService.post<any>(`/api/webhook-calls/test/${id}`, requestData)
  }

  // 复制Webhook客户端
  async duplicateClient(id: string): Promise<ApiResponse<WebhookClientResponse>> {
    return apiService.post<WebhookClientResponse>(`/api/webhook-clients/${id}/duplicate`)
  }

  // 导出Webhook客户端配置
  async exportClients(ids: string[]): Promise<ApiResponse<string>> {
    return apiService.post<string>('/api/webhook-clients/export', ids)
  }

  // 导入Webhook客户端配置
  async importClients(importData: string): Promise<ApiResponse<WebhookClientResponse[]>> {
    return apiService.post<WebhookClientResponse[]>('/api/webhook-clients/import', importData)
  }

  // 统计Webhook客户端数量
  async countClients(): Promise<ApiResponse<{
    total: number
    enabled: number
    disabled: number
  }>> {
    return apiService.get<{
      total: number
      enabled: number
      disabled: number
    }>('/api/webhook-clients/count')
  }

  // 检查名称是否已存在
  async existsByName(name: string): Promise<ApiResponse<boolean>> {
    return apiService.get<boolean>('/api/webhook-clients/exists', {
      params: { name }
    })
  }

  // 映射后端响应到前端类型
  mapToWebhookClient(response: WebhookClientResponse): WebhookClient {
    return {
      id: response.id,
      name: response.name,
      description: response.description || '',
      method: response.method,
      url: response.url,
      enabled: response.enabled,
      timeout: response.timeout,
      enableRetry: response.enableRetry,
      maxRetryCount: response.maxRetryCount,
      retryInterval: response.retryInterval,
      contentType: response.contentType,
      headers: response.headers || [],
      body: response.body || '',
      params: response.params || [],
      enableParsing: response.enableParsing,
      parsingRules: response.parsingRules || [],
      enableAsync: response.enableAsync,
      callbackUrl: response.callbackUrl || '',
      callbackTimeout: response.callbackTimeout || 0,
      authenticationConfig: response.authenticationConfig || null,
      createdBy: response.createdBy,
      updatedBy: response.updatedBy,
      createdAt: response.createdAt,
      updatedAt: response.updatedAt
    }
  }

  // 映射前端DTO到后端请求
  mapToCreateRequest(dto: CreateWebhookClientDto): CreateWebhookClientRequest {
    return {
      name: dto.name,
      description: dto.description,
      method: dto.method,
      url: dto.url,
      enabled: dto.enabled,
      timeout: dto.timeout,
      enableRetry: dto.enableRetry,
      maxRetryCount: dto.maxRetryCount,
      retryInterval: dto.retryInterval,
      contentType: dto.contentType,
      headers: dto.headers,
      body: dto.body,
      params: dto.params,
      enableParsing: dto.enableParsing,
      parsingRules: dto.parsingRules,
      enableAsync: dto.enableAsync,
      callbackUrl: dto.callbackUrl,
      callbackTimeout: dto.callbackTimeout
    }
  }
}

export const webhookClientService = new WebhookClientService()