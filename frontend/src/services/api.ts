import axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type AxiosResponse,
  type InternalAxiosRequestConfig
} from 'axios'
import { useAuthStore } from '@/stores/auth'
import type { ApiResponse, ErrorResponse } from '@/types/api'

class ApiService {
  private instance: AxiosInstance
  private baseURL: string

  constructor() {
    this.baseURL = import.meta.env.VITE_API_BASE_URL || ''
    console.log('VITE_API_BASE_URL:', import.meta.env.VITE_API_BASE_URL)
    console.log('Using baseURL:', this.baseURL)
    this.instance = axios.create({
      baseURL: this.baseURL,
      timeout: 30000,
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json'
      }
    })

    this.setupInterceptors()
  }

  private setupInterceptors(): void {
    // 请求拦截器
    this.instance.interceptors.request.use(
      (config: InternalAxiosRequestConfig) => {
        // 添加 API 密钥认证
        const authStore = useAuthStore()
        const apiKey = authStore.apiKey

        if (apiKey && config.headers) {
          // 使用 Bearer 格式或者 X-API-Key 格式取决于后端实现
          config.headers.Authorization = `Bearer ${apiKey}`
          // 或者使用自定义头: config.headers['X-API-Key'] = apiKey
        }

        // 添加请求时间戳
        if (config.headers) {
          config.headers['X-Request-Timestamp'] = Date.now().toString()
        }

        return config
      },
      (error) => {
        return Promise.reject(error)
      }
    )

    // 响应拦截器
    this.instance.interceptors.response.use(
      (response: AxiosResponse<ApiResponse>) => {
        // 处理成功响应
        return response.data
      },
      (error) => {
        // 处理错误响应
        if (error.response) {
          const { status, data } = error.response

          // 处理特定状态码
          switch (status) {
            case 401:
              this.handleUnauthorized()
              break
            case 403:
              this.handleForbidden()
              break
            case 404:
              this.handleNotFound()
              break
            case 500:
              this.handleServerError()
              break
          }

          // 构造标准化错误响应
          const errorResponse: ErrorResponse = {
            code: status,
            message: data?.message || '请求失败',
            details: data?.details,
            timestamp: new Date().toISOString(),
            path: error.config?.url || ''
          }

          return Promise.reject(errorResponse)
        } else if (error.request) {
          // 请求已发出但没有收到响应
          return Promise.reject({
            code: 0,
            message: '网络连接失败，请检查网络设置',
            timestamp: new Date().toISOString(),
            path: error.config?.url || ''
          })
        } else {
          // 请求配置出错
          return Promise.reject({
            code: -1,
            message: error.message || '请求配置错误',
            timestamp: new Date().toISOString(),
            path: error.config?.url || ''
          })
        }
      }
    )
  }

  private getApiKey(): string | null {
    const authStore = useAuthStore()
    return authStore.apiKey
  }

  private handleUnauthorized(): void {
    // 清除认证信息并可能触发重新配置 API key 的提示
    const authStore = useAuthStore()
    authStore.clearApiKey()
    console.warn('认证失败，请配置有效的 API 密钥')
    // 可以考虑跳转到设置页面
    // window.location.href = '/settings'
  }

  private handleForbidden(): void {
    // 显示权限不足提示
    console.warn('权限不足')
  }

  private handleNotFound(): void {
    // 显示资源未找到提示
    console.warn('资源未找到')
  }

  private handleServerError(): void {
    // 显示服务器错误提示
    console.error('服务器内部错误')
  }

  // HTTP 方法封装
  async get<T = any>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return this.instance.get(url, config)
  }

  async post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return this.instance.post(url, data, config)
  }

  async put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return this.instance.put(url, data, config)
  }

  async patch<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return this.instance.patch(url, data, config)
  }

  async delete<T = any>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return this.instance.delete(url, config)
  }

  // 文件上传
  async upload<T = any>(url: string, file: File, fieldName = 'file'): Promise<ApiResponse<T>> {
    const formData = new FormData()
    formData.append(fieldName, file)

    return this.instance.post(url, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }

  // 下载文件
  async download(url: string, filename?: string): Promise<void> {
    const response = await this.instance.get(url, {
      responseType: 'blob'
    })

    const blob = new Blob([response as any])
    const downloadUrl = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = downloadUrl
    link.download = filename || 'download'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(downloadUrl)
  }
}

export const apiService = new ApiService()