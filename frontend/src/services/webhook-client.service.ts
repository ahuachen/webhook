import type { ApiResponse } from '@types/api'
import type {
  WebhookClient,
  CreateWebhookClientDto,
  ParsingRule,
  TestCallRequest,
  TestCallResponse
} from '@types/app'
import { apiService } from './api'

class WebhookClientService {
  // 创建Webhook客户端
  async createWebhookClient(data: CreateWebhookClientDto): Promise<ApiResponse<WebhookClient>> {
    return apiService.post<WebhookClient>('/webhook-clients', data)
  }

  // 更新Webhook客户端
  async updateWebhookClient(id: string, data: Partial<CreateWebhookClientDto>): Promise<ApiResponse<WebhookClient>> {
    return apiService.put<WebhookClient>(`/webhook-clients/${id}`, data)
  }

  // 删除Webhook客户端
  async deleteWebhookClient(id: string): Promise<ApiResponse<void>> {
    return apiService.delete(`/webhook-clients/${id}`)
  }

  // 根据ID获取Webhook客户端
  async getWebhookClientById(id: string): Promise<ApiResponse<WebhookClient>> {
    return apiService.get<WebhookClient>(`/webhook-clients/${id}`)
  }

  // 获取所有Webhook客户端
  async getAllWebhookClients(): Promise<ApiResponse<WebhookClient[]>> {
    return apiService.get<WebhookClient[]>('/webhook-clients')
  }

  // 分页获取Webhook客户端
  async getWebhookClientsByPage(params: {
    page: number
    size: number
    sort?: string
    order?: 'asc' | 'desc'
  }): Promise<ApiResponse<{
    content: WebhookClient[]
    totalElements: number
    totalPages: number
    size: number
    number: number
  }>> {
    const { page, size, sort, order } = params
    let url = `/webhook-clients/page?page=${page}&size=${size}`
    if (sort) {
      url += `&sort=${sort}${order ? ',' + order : ''}`
    }
    return apiService.get(url)
  }

  // 根据名称搜索Webhook客户端
  async searchWebhookClientsByName(name: string): Promise<ApiResponse<WebhookClient[]>> {
    return apiService.get<WebhookClient[]>(`/webhook-clients/search?name=${encodeURIComponent(name)}`)
  }

  // 根据启用状态获取Webhook客户端
  async getWebhookClientsByEnabled(enabled: boolean): Promise<ApiResponse<WebhookClient[]>> {
    return apiService.get<WebhookClient[]>(`/webhook-clients/enabled/${enabled}`)
  }

  // 启用Webhook客户端
  async enableWebhookClient(id: string): Promise<ApiResponse<WebhookClient>> {
    return apiService.put<WebhookClient>(`/webhook-clients/${id}/enable`)
  }

  // 禁用Webhook客户端
  async disableWebhookClient(id: string): Promise<ApiResponse<WebhookClient>> {
    return apiService.put<WebhookClient>(`/webhook-clients/${id}/disable`)
  }

  // 测试Webhook客户端（使用标准测试接口）
  async testWebhookClient(id: string, testData: any): Promise<ApiResponse<TestCallResponse>> {
    return apiService.post<TestCallResponse>(`/webhook-calls/test/${id}`, testData)
  }

  // 复制Webhook客户端
  async duplicateWebhookClient(id: string): Promise<ApiResponse<WebhookClient>> {
    return apiService.post<WebhookClient>(`/webhook-clients/${id}/duplicate`)
  }

  // 导出Webhook客户端配置
  async exportWebhookClients(ids: string[]): Promise<ApiResponse<string>> {
    return apiService.post<string>('/webhook-clients/export', ids)
  }

  // 导入Webhook客户端配置
  async importWebhookClients(importData: string): Promise<ApiResponse<WebhookClient[]>> {
    return apiService.post<WebhookClient[]>('/webhook-clients/import', importData)
  }

  // 统计Webhook客户端数量
  async countWebhookClients(): Promise<ApiResponse<{
    total: number
    enabled: number
    disabled: number
  }>> {
    return apiService.get('/webhook-clients/count')
  }

  // 检查名称是否已存在
  async existsByName(name: string): Promise<ApiResponse<boolean>> {
    return apiService.get<boolean>(`/webhook-clients/exists?name=${encodeURIComponent(name)}`)
  }

  // 验证解析规则
  validateParsingRules(rules: ParsingRule[]): { isValid: boolean; errors: string[] } {
    const errors: string[] = []

    if (!rules || rules.length === 0) {
      return { isValid: true, errors }
    }

    // 检查重复的字段名称
    const nameCounts = new Map<string, number>()
    rules.forEach(rule => {
      if (rule.name) {
        nameCounts.set(rule.name, (nameCounts.get(rule.name) || 0) + 1)
      }
    })

    nameCounts.forEach((count, name) => {
      if (count > 1) {
        errors.push(`重复的字段名称: ${name}`)
      }
    })

    // 检查必填字段
    rules.forEach((rule, index) => {
      if (!rule.name?.trim()) {
        errors.push(`第${index + 1}个规则的字段名称不能为空`)
      }
      if (!rule.path?.trim()) {
        errors.push(`第${index + 1}个规则的JSON Path不能为空`)
      }
      if (!rule.type?.trim()) {
        errors.push(`第${index + 1}个规则的字段类型不能为空`)
      }
    })

    return {
      isValid: errors.length === 0,
      errors
    }
  }

  // 生成默认的解析规则
  generateDefaultParsingRules(): ParsingRule[] {
    return [
      {
        path: '$.status',
        name: 'status',
        type: 'string',
        defaultValue: 'unknown'
      },
      {
        path: '$.message',
        name: 'message',
        type: 'string',
        defaultValue: ''
      },
      {
        path: '$.data',
        name: 'data',
        type: 'object',
        defaultValue: '{}'
      }
    ]
  }
}

export const webhookClientService = new WebhookClientService()