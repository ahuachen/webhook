import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

interface AuthState {
  apiKey: string | null
  isAuthenticated: boolean
  tokenExpiry: number | null
  loading: boolean
  error: string | null
}

export interface ApiKeyConfig {
  key: string
  enabled: boolean
  name?: string
  description?: string
  createdAt?: string
  expiresAt?: string
}

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const state = ref<AuthState>({
    apiKey: null,
    isAuthenticated: false,
    tokenExpiry: null,
    loading: false,
    error: null
  })

  // 自动初始化（首次访问 store 时）
  const initialized = ref(false)
  const initializeOnce = () => {
    if (!initialized.value) {
      const savedApiKey = localStorage.getItem('api_key')
      if (savedApiKey) {
        state.value.apiKey = savedApiKey
        state.value.isAuthenticated = true
      }

      // Also try to load from the extended config
      const config = getApiKeyConfig()
      if (config.key && config.enabled && !state.value.apiKey) {
        state.value.apiKey = config.key
        state.value.isAuthenticated = true
      }

      initialized.value = true
    }
  }

  // Getters
  const apiKey = computed(() => {
    initializeOnce()
    return state.value.apiKey
  })

  const isAuthenticated = computed(() => {
    initializeOnce()
    return state.value.isAuthenticated
  })

  const loading = computed(() => state.value.loading)
  const error = computed(() => state.value.error)

  // 初始化 - 从本地存储加载 API key
  const initialize = () => {
    const savedApiKey = localStorage.getItem('api_key')
    if (savedApiKey) {
      state.value.apiKey = savedApiKey
      state.value.isAuthenticated = true
    }

    // Also try to load from the extended config
    const config = getApiKeyConfig()
    if (config.key && config.enabled && !state.value.apiKey) {
      state.value.apiKey = config.key
      state.value.isAuthenticated = true
    }
    initialized.value = true
  }

  // 设置 API key
  const setApiKey = (apiKey: string) => {
    state.value.apiKey = apiKey
    state.value.isAuthenticated = true
    state.value.error = null
    localStorage.setItem('api_key', apiKey)
  }

  // 清除 API key
  const clearApiKey = () => {
    state.value.apiKey = null
    state.value.isAuthenticated = false
    state.value.tokenExpiry = null
    localStorage.removeItem('api_key')
  }

  // 验证 API key
  const validateApiKey = async (apiKey: string): Promise<boolean> => {
    try {
      // 这里可以添加实际的 API key 验证逻辑
      // 暂时返回 true，实际实现会根据后端 API 响应
      return true
    } catch (error) {
      console.error('API Key validation failed:', error)
      return false
    }
  }

  // 保存 API key 配置
  const saveApiKeyConfig = (config: ApiKeyConfig) => {
    localStorage.setItem('api_key_config', JSON.stringify({
      key: config.key,
      enabled: config.enabled,
      name: config.name,
      description: config.description,
      createdAt: config.createdAt,
      expiresAt: config.expiresAt
    }))
    
    if (config.enabled) {
      setApiKey(config.key)
    } else {
      clearApiKey()
    }
  }

  // 获取 API key 配置
  const getApiKeyConfig = (): ApiKeyConfig => {
    try {
      const config = localStorage.getItem('api_key_config')
      if (config) {
        return JSON.parse(config)
      }
      return {
        key: '',
        enabled: false
      }
    } catch (error) {
      console.error('Failed to parse API key config:', error)
      return {
        key: '',
        enabled: false
      }
    }
  }

  // 获取 API key 头信息
  const getAuthHeaders = () => {
    if (state.value.apiKey) {
      return {
        'Authorization': `Bearer ${state.value.apiKey}`,
        // 或者使用自定义头，取决于后端实现
        // 'X-API-Key': state.value.apiKey
      }
    }
    return {}
  }

  // 清除错误
  const clearError = () => {
    state.value.error = null
  }

  return {
    state,
    apiKey,
    isAuthenticated,
    loading,
    error,
    initialize,
    setApiKey,
    clearApiKey,
    validateApiKey,
    saveApiKeyConfig,
    getApiKeyConfig,
    getAuthHeaders,
    clearError
  }
})