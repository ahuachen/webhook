import type { ApiResponse } from '@types/api'
import type { CallRecord } from '@types/app'
import { apiService } from './api'

export interface CallRequest {
  clientId: string
  context?: Record<string, any>
  customBody?: any
  customHeaders?: Record<string, string>
  customParams?: Record<string, string>
}

export interface CallResponse {
  success: boolean
  statusCode: number
  statusText: string
  duration: number
  response: any
  parsedData?: Record<string, any>
  callRecordId?: string
  errorMessage?: string
}

class WebhookCallService {
  // 同步调用Webhook
  async callSync(request: CallRequest): Promise<ApiResponse<CallResponse>> {
    return apiService.post<CallResponse>('/webhook-calls/sync', request)
  }

  // 异步调用Webhook
  async callAsync(request: CallRequest): Promise<ApiResponse<{ callRecordId: string; message: string }>> {
    return apiService.post<{ callRecordId: string; message: string }>('/webhook-calls/async', request)
  }

  // 批量调用Webhook
  async callBatch(requests: CallRequest[]): Promise<ApiResponse<{
    total: number
    success: number
    failed: number
    results: Array<{
      request: CallRequest
      response?: CallResponse
      error?: string
    }>
  }>> {
    return apiService.post('/webhook-calls/batch', requests)
  }

  // 获取异步调用状态
  async getAsyncCallStatus(callRecordId: string): Promise<ApiResponse<{
    status: 'pending' | 'success' | 'failure' | 'timeout'
    callRecord?: CallRecord
    message?: string
    estimatedCompletionTime?: string
  }>> {
    return apiService.get(`/webhook-calls/async/${callRecordId}/status`)
  }

  // 取消异步调用
  async cancelAsyncCall(callRecordId: string): Promise<ApiResponse<void>> {
    return apiService.post(`/webhook-calls/async/${callRecordId}/cancel`)
  }

  // 验证调用请求
  validateCallRequest(request: CallRequest): { isValid: boolean; errors: string[] } {
    const errors: string[] = []

    if (!request.clientId?.trim()) {
      errors.push('clientId不能为空')
    }

    // 验证context对象（如果提供）
    if (request.context && typeof request.context !== 'object') {
      errors.push('context必须是有效的JSON对象')
    }

    // 验证customHeaders（如果提供）
    if (request.customHeaders && typeof request.customHeaders !== 'object') {
      errors.push('customHeaders必须是有效的JSON对象')
    }

    // 验证customParams（如果提供）
    if (request.customParams && typeof request.customParams !== 'object') {
      errors.push('customParams必须是有效的JSON对象')
    }

    return {
      isValid: errors.length === 0,
      errors
    }
  }

  // 生成默认的context对象
  generateDefaultContext(): Record<string, any> {
    const timestamp = new Date().toISOString()
    const randomId = Math.random().toString(36).substring(2, 10)

    return {
      timestamp,
      randomId,
      date: new Date().toLocaleDateString('zh-CN'),
      time: new Date().toLocaleTimeString('zh-CN'),
      userAgent: typeof window !== 'undefined' ? window.navigator.userAgent : '',
      environment: import.meta.env.MODE || 'development'
    }
  }

  // 从URL参数解析context
  parseContextFromUrlParams(url: string): Record<string, string> {
    try {
      const urlObj = new URL(url, window.location.origin)
      const params: Record<string, string> = {}
      urlObj.searchParams.forEach((value, key) => {
        params[key] = value
      })
      return params
    } catch (error) {
      console.error('解析URL参数失败:', error)
      return {}
    }
  }

  // 从表单数据解析context
  parseContextFromFormData(formData: FormData): Record<string, any> {
    const context: Record<string, any> = {}
    formData.forEach((value, key) => {
      context[key] = value
    })
    return context
  }

  // 模拟调用（用于测试）
  async simulateCall(request: CallRequest): Promise<CallResponse> {
    // 这是一个模拟实现，用于前端测试
    return new Promise(resolve => {
      setTimeout(() => {
        resolve({
          success: true,
          statusCode: 200,
          statusText: 'OK',
          duration: 150,
          response: {
            status: 'success',
            message: '模拟调用成功',
            data: {
              id: 'mock-id',
              timestamp: new Date().toISOString(),
              ...request.context
            }
          },
          parsedData: {
            status: 'success',
            message: '模拟调用成功',
            data: {
              id: 'mock-id',
              timestamp: new Date().toISOString()
            }
          }
        })
      }, 300)
    })
  }
}

export const webhookCallService = new WebhookCallService()