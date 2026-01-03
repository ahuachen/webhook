import { api } from '@/services'
import type { 
  WebhookSimulation, 
  WebhookSimulationCreateRequest, 
  WebhookSimulationUpdateRequest,
  WebhookSimulationRequest as ReceivedWebhookRequest
} from '@/types/webhookSimulation'

export const webhookSimulationService = {
  async getAllSimulations(): Promise<ApiResponse<WebhookSimulation[]>> {
    const response = await api.get('/webhook-simulations')
    return response.data
  },

  async getSimulationById(id: string): Promise<ApiResponse<WebhookSimulation>> {
    const response = await api.get(`/webhook-simulations/${id}`)
    return response.data
  },

  async createSimulation(data: WebhookSimulationCreateRequest): Promise<ApiResponse<WebhookSimulation>> {
    const response = await api.post('/webhook-simulations', data)
    return response.data
  },

  async updateSimulation(id: string, data: WebhookSimulationUpdateRequest): Promise<ApiResponse<WebhookSimulation>> {
    const response = await api.put(`/webhook-simulations/${id}`, data)
    return response.data
  },

  async deleteSimulation(id: string): Promise<ApiResponse<void>> {
    const response = await api.delete(`/webhook-simulations/${id}`)
    return response.data
  },

  async getReceivedRequests(simulationId: string): Promise<ApiResponse<ReceivedWebhookRequest[]>> {
    const response = await api.get(`/webhook-simulations/${simulationId}/requests`)
    return response.data
  }
}