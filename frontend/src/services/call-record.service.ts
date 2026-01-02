import type { ApiResponse } from '@types/api'
import type { CallRecord, ExecutionLog } from '@types/app'
import { apiService } from './api'

class CallRecordService {
  // 根据ID获取调用记录
  async getCallRecordById(id: string): Promise<ApiResponse<CallRecord>> {
    return apiService.get<CallRecord>(`/api/call-records/${id}`)
  }

  // 分页获取调用记录
  async getCallRecordsByPage(params: {
    page: number
    size: number
    sort?: string
    order?: 'asc' | 'desc'
    clientId?: string
    status?: string
    callType?: string
    startTime?: string
    endTime?: string
  }): Promise<ApiResponse<{
    content: CallRecord[]
    totalElements: number
    totalPages: number
    size: number
    number: number
  }>> {
    const { page, size, sort, order, clientId, status, callType, startTime, endTime } = params

    // 如果有clientId，使用专用端点
    if (clientId) {
      let url = `/api/call-records/client/${encodeURIComponent(clientId)}/page?page=${page}&size=${size}`
      if (sort) {
        url += `&sort=${sort}${order ? ',' + order : ''}`
      }
      // 注意：专用端点可能不支持其他筛选参数，但我们可以先传递
      if (status) {
        url += `&status=${encodeURIComponent(status)}`
      }
      if (callType) {
        url += `&callType=${encodeURIComponent(callType)}`
      }
      if (startTime) {
        url += `&startTime=${encodeURIComponent(startTime)}`
      }
      if (endTime) {
        url += `&endTime=${encodeURIComponent(endTime)}`
      }
      return apiService.get(url)
    }

    // 没有clientId时使用通用端点
    let url = `/api/call-records/page?page=${page}&size=${size}`
    if (sort) {
      url += `&sort=${sort}${order ? ',' + order : ''}`
    }
    // 通用端点可能不支持这些筛选参数，但我们可以先传递
    if (status) {
      url += `&status=${encodeURIComponent(status)}`
    }
    if (callType) {
      url += `&callType=${encodeURIComponent(callType)}`
    }
    if (startTime) {
      url += `&startTime=${encodeURIComponent(startTime)}`
    }
    if (endTime) {
      url += `&endTime=${encodeURIComponent(endTime)}`
    }

    return apiService.get(url)
  }

  // 根据Webhook客户端ID获取调用记录
  async getCallRecordsByClientId(clientId: string): Promise<ApiResponse<CallRecord[]>> {
    return apiService.get<CallRecord[]>(`/api/call-records/client/${clientId}`)
  }

  // 根据状态获取调用记录
  async getCallRecordsByStatus(status: string): Promise<ApiResponse<CallRecord[]>> {
    return apiService.get<CallRecord[]>(`/api/call-records/status/${status}`)
  }

  // 根据调用类型获取调用记录
  async getCallRecordsByCallType(callType: string): Promise<ApiResponse<CallRecord[]>> {
    return apiService.get<CallRecord[]>(`/api/call-records/call-type/${callType}`)
  }

  // 删除调用记录
  async deleteCallRecord(id: string): Promise<ApiResponse<void>> {
    return apiService.delete(`/api/call-records/${id}`)
  }

  // 批量删除调用记录
  async deleteCallRecords(ids: string[]): Promise<ApiResponse<void>> {
    return apiService.post('/api/call-records/batch-delete', ids)
  }

  // 清除过期调用记录
  async clearExpiredCallRecords(days: number): Promise<ApiResponse<number>> {
    return apiService.post<number>(`/api/call-records/clear-expired?days=${days}`)
  }

  // 重试失败的调用记录
  async retryFailedCallRecord(id: string): Promise<ApiResponse<CallRecord>> {
    return apiService.post<CallRecord>(`/api/call-records/${id}/retry`)
  }

  // 获取调用统计
  async getCallStatistics(params: {
    startTime?: string
    endTime?: string
    clientId?: string
  }): Promise<ApiResponse<{
    totalCalls: number
    successfulCalls: number
    failedCalls: number
    pendingCalls: number
    averageDuration: number
    callsByStatus: Record<string, number>
    callsByClient: Array<{ clientId: string; clientName: string; count: number }>
    callsByHour: Array<{ hour: number; count: number }>
  }>> {
    const { startTime, endTime, clientId } = params
    let url = '/api/call-records/statistics'

    const queryParams = new URLSearchParams()
    if (startTime) queryParams.append('startTime', startTime)
    if (endTime) queryParams.append('endTime', endTime)
    if (clientId) queryParams.append('clientId', clientId)

    const queryString = queryParams.toString()
    if (queryString) {
      url += `?${queryString}`
    }

    return apiService.get(url)
  }

  // 导出调用记录
  async exportCallRecords(params: {
    format: 'json' | 'csv' | 'excel'
    clientId?: string
    status?: string
    startTime?: string
    endTime?: string
  }): Promise<ApiResponse<string>> {
    return apiService.post<string>('/api/call-records/export', params)
  }

  // 获取执行日志
  async getExecutionLogs(recordId: string): Promise<ApiResponse<ExecutionLog[]>> {
    return apiService.get<ExecutionLog[]>(`/api/call-records/${recordId}/logs`)
  }

  // 手动创建调用记录（用于测试）
  async createTestCallRecord(data: {
    clientId: string
    status: string
    statusCode?: number
    duration?: number
    requestHeaders?: Record<string, string>
    requestBody?: any
    responseHeaders?: Record<string, string>
    responseBody?: any
    errorMessage?: string
  }): Promise<ApiResponse<CallRecord>> {
    return apiService.post<CallRecord>('/api/call-records/test', data)
  }

  // 获取最近调用记录
  async getRecentCallRecords(limit: number = 10): Promise<ApiResponse<CallRecord[]>> {
    return apiService.get<CallRecord[]>(`/api/call-records/recent?limit=${limit}`)
  }

  // 获取失败调用记录摘要
  async getFailedCallRecordsSummary(): Promise<ApiResponse<{
    totalFailed: number
    recentFailures: CallRecord[]
    commonErrors: Array<{ error: string; count: number }>
  }>> {
    return apiService.get('/api/call-records/failed-summary')
  }
}

export const callRecordService = new CallRecordService()