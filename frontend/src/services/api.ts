import axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type AxiosResponse,
  type InternalAxiosRequestConfig
} from 'axios'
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
        // 添加认证令牌
        const token = this.getToken()
        if (token && config.headers) {
          config.headers.Authorization = `Bearer ${token}`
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

  private getToken(): string | null {
    // TODO: 从 store 或 localStorage 获取 token
    return localStorage.getItem('access_token')
  }

  private handleUnauthorized(): void {
    // TODO: 清除认证信息并重定向到登录页
    localStorage.removeItem('access_token')
    localStorage.removeItem('refresh_token')
    window.location.href = '/login'
  }

  private handleForbidden(): void {
    // TODO: 显示权限不足提示
    console.warn('权限不足')
  }

  private handleNotFound(): void {
    // TODO: 显示资源未找到提示
    console.warn('资源未找到')
  }

  private handleServerError(): void {
    // TODO: 显示服务器错误提示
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