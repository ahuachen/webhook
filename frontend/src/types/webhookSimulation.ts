// Webhook Simulation Types
export interface WebhookSimulation {
  id?: string
  name: string
  path: string
  method: HttpMethod
  responseBody?: string
  responseStatus: number
  responseHeaders?: Record<string, string>
  timeout?: number
  createdAt?: Date
  updatedAt?: Date
}

export interface WebhookSimulationCreateRequest {
  name: string
  path: string
  method: HttpMethod
  responseBody?: string
  responseStatus: number
  responseHeaders?: Record<string, string>
  timeout?: number
}

export interface WebhookSimulationUpdateRequest {
  name: string
  path: string
  method: HttpMethod
  responseBody?: string
  responseStatus: number
  responseHeaders?: Record<string, string>
  timeout?: number
}

export interface WebhookSimulationRequest {
  id?: string
  simulationId: string
  requestMethod: string
  requestUrl: string
  requestHeaders?: Record<string, string>
  requestQueryParams?: string
  requestBody?: string
  receivedAt?: Date
}

export type HttpMethod = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'

// API Response Type
export interface ApiResponse<T = any> {
  code: number
  message: string
  data?: T
  timestamp?: string
  path?: string
}