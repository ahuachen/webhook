import { api } from '@/services'
import type { 
  WebhookSimulation, 
  WebhookSimulationCreateRequest, 
  WebhookSimulationUpdateRequest,
  WebhookSimulationRequest as ReceivedWebhookRequest
} from '@/types/webhookSimulation'

export const webhookSimulationService = {
  async getAllSimulations(): Promise<ApiResponse<WebhookSimulation[]>> {
    return await api.get('/api/webhook-simulations')
  },

  async getSimulationById(id: string): Promise<ApiResponse<WebhookSimulation>> {
    return await api.get(`/api/webhook-simulations/${id}`)
  },

  async createSimulation(data: WebhookSimulationCreateRequest): Promise<ApiResponse<WebhookSimulation>> {
    return await api.post('/api/webhook-simulations', data)
  },

  async updateSimulation(id: string, data: WebhookSimulationUpdateRequest): Promise<ApiResponse<WebhookSimulation>> {
    return await api.put(`/api/webhook-simulations/${id}`, data)
  },

  async deleteSimulation(id: string): Promise<ApiResponse<void>> {
    return await api.delete(`/api/webhook-simulations/${id}`)
  },

  async getReceivedRequests(simulationId: string): Promise<ApiResponse<ReceivedWebhookRequest[]>> {
    return await api.get(`/api/webhook-simulations/${simulationId}/requests`)
  }
}