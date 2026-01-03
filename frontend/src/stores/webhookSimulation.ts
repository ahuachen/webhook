import { defineStore } from 'pinia'
import type { WebhookSimulation, WebhookSimulationCreateRequest, WebhookSimulationUpdateRequest } from '@/types/webhookSimulation'
import { webhookSimulationService } from '@/services/webhookSimulation.service'

export const useWebhookSimulationStore = defineStore('webhookSimulation', {
  state: () => ({
    simulations: [] as WebhookSimulation[],
    currentSimulation: null as WebhookSimulation | null,
    loading: false,
    error: null as string | null
  }),

  getters: {
    getSimulationById: (state) => (id: string) => {
      return state.simulations.find(sim => sim.id === id)
    },
    
    getAllSimulations: (state) => state.simulations
  },

  actions: {
    async fetchAllSimulations() {
      this.loading = true
      try {
        console.log('Fetching all simulations from API...')
        const response = await webhookSimulationService.getAllSimulations()
        console.log('API response:', response)
        if (response.code === 200 && response.data) {
          this.simulations = response.data.map(sim => ({
            ...sim,
            createdAt: sim.createdAt ? new Date(sim.createdAt) : undefined,
            updatedAt: sim.updatedAt ? new Date(sim.updatedAt) : undefined
          }))
          console.log('Simulations loaded:', this.simulations.length)
        } else {
          this.error = response.message || '获取Webhook模拟列表失败'
          console.error('API returned error:', response)
        }
      } catch (error: any) {
        this.error = error.message || '获取Webhook模拟列表时发生错误'
        console.error('获取Webhook模拟列表失败:', error)
      } finally {
        this.loading = false
      }
    },

    async fetchSimulationById(id: string) {
      this.loading = true
      try {
        const response = await webhookSimulationService.getSimulationById(id)
        if (response.code === 200 && response.data) {
          this.currentSimulation = {
            ...response.data,
            createdAt: response.data.createdAt ? new Date(response.data.createdAt) : undefined,
            updatedAt: response.data.updatedAt ? new Date(response.data.updatedAt) : undefined
          }
          return this.currentSimulation
        } else {
          this.error = response.message || '获取Webhook模拟配置失败'
          return null
        }
      } catch (error: any) {
        this.error = error.message || '获取Webhook模拟配置时发生错误'
        console.error('获取Webhook模拟配置失败:', error)
        return null
      } finally {
        this.loading = false
      }
    },

    async createSimulation(simulation: WebhookSimulationCreateRequest) {
      this.loading = true
      try {
        const response = await webhookSimulationService.createSimulation(simulation)
        if (response.code === 200 && response.data) {
          const newSimulation = {
            ...response.data,
            createdAt: response.data.createdAt ? new Date(response.data.createdAt) : undefined,
            updatedAt: response.data.updatedAt ? new Date(response.data.updatedAt) : undefined
          }
          this.simulations.push(newSimulation)
          return newSimulation
        } else {
          this.error = response.message || '创建Webhook模拟配置失败'
          return null
        }
      } catch (error: any) {
        this.error = error.message || '创建Webhook模拟配置时发生错误'
        console.error('创建Webhook模拟配置失败:', error)
        return null
      } finally {
        this.loading = false
      }
    },

    async updateSimulation(id: string, simulation: WebhookSimulationUpdateRequest) {
      this.loading = true
      try {
        const response = await webhookSimulationService.updateSimulation(id, simulation)
        if (response.code === 200 && response.data) {
          const updatedSimulation = {
            ...response.data,
            createdAt: response.data.createdAt ? new Date(response.data.createdAt) : undefined,
            updatedAt: response.data.updatedAt ? new Date(response.data.updatedAt) : undefined
          }
          const index = this.simulations.findIndex(sim => sim.id === id)
          if (index !== -1) {
            this.simulations[index] = updatedSimulation
          }
          this.currentSimulation = updatedSimulation
          return updatedSimulation
        } else {
          this.error = response.message || '更新Webhook模拟配置失败'
          return null
        }
      } catch (error: any) {
        this.error = error.message || '更新Webhook模拟配置时发生错误'
        console.error('更新Webhook模拟配置失败:', error)
        return null
      } finally {
        this.loading = false
      }
    },

    async deleteSimulation(id: string) {
      this.loading = true
      try {
        const response = await webhookSimulationService.deleteSimulation(id)
        if (response.code === 200) {
          this.simulations = this.simulations.filter(sim => sim.id !== id)
          if (this.currentSimulation?.id === id) {
            this.currentSimulation = null
          }
          return true
        } else {
          this.error = response.message || '删除Webhook模拟配置失败'
          return false
        }
      } catch (error: any) {
        this.error = error.message || '删除Webhook模拟配置时发生错误'
        console.error('删除Webhook模拟配置失败:', error)
        return false
      } finally {
        this.loading = false
      }
    }
  }
})