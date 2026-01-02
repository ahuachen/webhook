import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { webhookClientService } from '@/services/webhookClient.service'
import type { WebhookClient, CreateWebhookClientDto } from '@/types/app'
import type { WebhookClientResponse, CreateWebhookClientRequest } from '@/services/webhookClient.service'

interface WebhookClientState {
  clients: WebhookClient[]
  currentClient: WebhookClient | null
  isLoading: boolean
  error: string | null
  totalCount: number
  enabledCount: number
  disabledCount: number
}

export const useWebhookClientStore = defineStore('webhookClient', () => {
  // 状态
  const state = ref<WebhookClientState>({
    clients: [],
    currentClient: null,
    isLoading: false,
    error: null,
    totalCount: 0,
    enabledCount: 0,
    disabledCount: 0
  })

  // Getters
  const clients = computed(() => state.value.clients)
  const currentClient = computed(() => state.value.currentClient)
  const isLoading = computed(() => state.value.isLoading)
  const error = computed(() => state.value.error)
  const totalCount = computed(() => state.value.totalCount)
  const enabledCount = computed(() => state.value.enabledCount)
  const disabledCount = computed(() => state.value.disabledCount)

  // 获取所有客户端
  const getAllClients = async (forceRefresh = false) => {
    if (!forceRefresh && state.value.clients.length > 0) {
      return state.value.clients
    }

    state.value.isLoading = true
    state.value.error = null

    try {
      const response = await webhookClientService.getAllClients()
      if (response.code === 200 && response.data) {
        const mappedClients = response.data.map(client =>
          webhookClientService.mapToWebhookClient(client)
        )
        state.value.clients = mappedClients
        return mappedClients
      } else {
        throw new Error(response.message || '获取客户端列表失败')
      }
    } catch (err: any) {
      state.value.error = err.message || '获取客户端列表时发生错误'
      throw err
    } finally {
      state.value.isLoading = false
    }
  }

  // 根据ID获取客户端
  const getClientById = async (id: string, forceRefresh = false) => {
    // 先从缓存查找
    if (!forceRefresh) {
      const cachedClient = state.value.clients.find(client => client.id === id)
      if (cachedClient) {
        state.value.currentClient = cachedClient
        return cachedClient
      }
    }

    state.value.isLoading = true
    state.value.error = null

    try {
      const response = await webhookClientService.getClientById(id)
      if (response.code === 200 && response.data) {
        const client = webhookClientService.mapToWebhookClient(response.data)
        state.value.currentClient = client

        // 更新缓存
        const index = state.value.clients.findIndex(c => c.id === id)
        if (index >= 0) {
          state.value.clients[index] = client
        } else {
          state.value.clients.push(client)
        }

        return client
      } else {
        throw new Error(response.message || '获取客户端失败')
      }
    } catch (err: any) {
      state.value.error = err.message || '获取客户端时发生错误'
      throw err
    } finally {
      state.value.isLoading = false
    }
  }

  // 创建客户端
  const createClient = async (data: CreateWebhookClientDto) => {
    state.value.isLoading = true
    state.value.error = null

    try {
      const request = webhookClientService.mapToCreateRequest(data)
      const response = await webhookClientService.createClient(request)

      if (response.code === 200 && response.data) {
        const client = webhookClientService.mapToWebhookClient(response.data)
        state.value.clients.push(client)
        state.value.totalCount += 1
        if (client.enabled) {
          state.value.enabledCount += 1
        } else {
          state.value.disabledCount += 1
        }
        return client
      } else {
        throw new Error(response.message || '创建客户端失败')
      }
    } catch (err: any) {
      state.value.error = err.message || '创建客户端时发生错误'
      throw err
    } finally {
      state.value.isLoading = false
    }
  }

  // 更新客户端
  const updateClient = async (id: string, data: Partial<CreateWebhookClientDto>) => {
    state.value.isLoading = true
    state.value.error = null

    try {
      const response = await webhookClientService.updateClient(id, data)

      if (response.code === 200 && response.data) {
        const client = webhookClientService.mapToWebhookClient(response.data)

        // 更新缓存
        const index = state.value.clients.findIndex(c => c.id === id)
        if (index >= 0) {
          const oldClient = state.value.clients[index]
          state.value.clients[index] = client

          // 更新计数
          if (oldClient.enabled !== client.enabled) {
            if (client.enabled) {
              state.value.enabledCount += 1
              state.value.disabledCount -= 1
            } else {
              state.value.enabledCount -= 1
              state.value.disabledCount += 1
            }
          }
        } else {
          state.value.clients.push(client)
          state.value.totalCount += 1
          if (client.enabled) {
            state.value.enabledCount += 1
          } else {
            state.value.disabledCount += 1
          }
        }

        // 更新当前客户端
        if (state.value.currentClient?.id === id) {
          state.value.currentClient = client
        }

        return client
      } else {
        throw new Error(response.message || '更新客户端失败')
      }
    } catch (err: any) {
      state.value.error = err.message || '更新客户端时发生错误'
      throw err
    } finally {
      state.value.isLoading = false
    }
  }

  // 删除客户端
  const deleteClient = async (id: string) => {
    state.value.isLoading = true
    state.value.error = null

    try {
      const response = await webhookClientService.deleteClient(id)

      if (response.code === 200) {
        // 从缓存中移除
        const index = state.value.clients.findIndex(client => client.id === id)
        if (index >= 0) {
          const client = state.value.clients[index]
          state.value.clients.splice(index, 1)
          state.value.totalCount -= 1

          if (client.enabled) {
            state.value.enabledCount -= 1
          } else {
            state.value.disabledCount -= 1
          }
        }

        // 清除当前客户端
        if (state.value.currentClient?.id === id) {
          state.value.currentClient = null
        }

        return true
      } else {
        throw new Error(response.message || '删除客户端失败')
      }
    } catch (err: any) {
      state.value.error = err.message || '删除客户端时发生错误'
      throw err
    } finally {
      state.value.isLoading = false
    }
  }

  // 启用客户端
  const enableClient = async (id: string) => {
    try {
      const response = await webhookClientService.enableClient(id)
      if (response.code === 200 && response.data) {
        const client = webhookClientService.mapToWebhookClient(response.data)

        // 更新缓存
        const index = state.value.clients.findIndex(c => c.id === id)
        if (index >= 0) {
          state.value.clients[index] = client
        }

        // 更新当前客户端
        if (state.value.currentClient?.id === id) {
          state.value.currentClient = client
        }

        // 更新计数
        state.value.enabledCount += 1
        state.value.disabledCount -= 1

        return client
      } else {
        throw new Error(response.message || '启用客户端失败')
      }
    } catch (err: any) {
      state.value.error = err.message || '启用客户端时发生错误'
      throw err
    }
  }

  // 禁用客户端
  const disableClient = async (id: string) => {
    try {
      const response = await webhookClientService.disableClient(id)
      if (response.code === 200 && response.data) {
        const client = webhookClientService.mapToWebhookClient(response.data)

        // 更新缓存
        const index = state.value.clients.findIndex(c => c.id === id)
        if (index >= 0) {
          state.value.clients[index] = client
        }

        // 更新当前客户端
        if (state.value.currentClient?.id === id) {
          state.value.currentClient = client
        }

        // 更新计数
        state.value.enabledCount -= 1
        state.value.disabledCount += 1

        return client
      } else {
        throw new Error(response.message || '禁用客户端失败')
      }
    } catch (err: any) {
      state.value.error = err.message || '禁用客户端时发生错误'
      throw err
    }
  }

  // 测试客户端
  const testClient = async (id: string, testData?: any) => {
    state.value.isLoading = true
    state.value.error = null

    try {
      const response = await webhookClientService.testClient(id, testData)
      return response
    } catch (err: any) {
      state.value.error = err.message || '测试客户端时发生错误'
      throw err
    } finally {
      state.value.isLoading = false
    }
  }

  // 统计客户端
  const countClients = async () => {
    try {
      const response = await webhookClientService.countClients()
      if (response.code === 200 && response.data) {
        state.value.totalCount = response.data.total
        state.value.enabledCount = response.data.enabled
        state.value.disabledCount = response.data.disabled
        return response.data
      } else {
        throw new Error(response.message || '统计客户端失败')
      }
    } catch (err: any) {
      state.value.error = err.message || '统计客户端时发生错误'
      throw err
    }
  }

  // 清空错误
  const clearError = () => {
    state.value.error = null
  }

  // 设置当前客户端
  const setCurrentClient = (client: WebhookClient | null) => {
    state.value.currentClient = client
  }

  // 清除所有数据
  const clearAll = () => {
    state.value.clients = []
    state.value.currentClient = null
    state.value.totalCount = 0
    state.value.enabledCount = 0
    state.value.disabledCount = 0
    state.value.error = null
  }

  return {
    state,
    clients,
    currentClient,
    isLoading,
    error,
    totalCount,
    enabledCount,
    disabledCount,
    getAllClients,
    getClientById,
    createClient,
    updateClient,
    deleteClient,
    enableClient,
    disableClient,
    testClient,
    countClients,
    clearError,
    setCurrentClient,
    clearAll
  }
})