export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: string
  path?: string
}

export interface PaginatedResponse<T> extends ApiResponse<PaginatedData<T>> {}

export interface PaginatedData<T> {
  items: T[]
  total: number
  page: number
  size: number
  pages: number
}

export interface ListParams {
  page?: number
  size?: number
  sort?: string
  order?: 'asc' | 'desc'
  search?: string
  [key: string]: any
}

export interface ErrorResponse {
  code: number
  message: string
  details?: Record<string, string[]>
  timestamp: string
  path: string
}