// Webhook Simulation Types
export interface WebhookSimulation {
  id?: string
  name: string
  path: string
  method: HttpMethod
  responseBody?: string
  responseStatus: number
  responseHeaders?: Record<string, string>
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
}

export interface WebhookSimulationUpdateRequest {
  name: string
  path: string
  method: HttpMethod
  responseBody?: string
  responseStatus: number
  responseHeaders?: Record<string, string>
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
export interface ApiResponse<T> {
  success: boolean
  data?: T
  message: string
  code?: string
  timestamp?: string
}