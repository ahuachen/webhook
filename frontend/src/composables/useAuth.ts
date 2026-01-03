import { useAuthStore } from '@/stores/auth'

// API key authentication composable
export const useApiKeyAuth = () => {
  const authStore = useAuthStore()

  // Check if API key is configured and valid
  const isApiKeyConfigured = (): boolean => {
    return authStore.isAuthenticated && !!authStore.apiKey
  }

  // Get authentication headers for API requests
  const getAuthHeaders = (): Record<string, string> => {
    if (authStore.isAuthenticated && authStore.apiKey) {
      return {
        'Authorization': `Bearer ${authStore.apiKey}`,
        // Alternative: 'X-API-Key': authStore.apiKey
      }
    }
    return {}
  }

  // Validate current API key with backend
  const validateApiKey = async (apiKey?: string): Promise<boolean> => {
    const keyToValidate = apiKey || authStore.apiKey
    if (!keyToValidate) {
      return false
    }
    
    try {
      // This would call a backend endpoint to validate the API key
      // For now returning true - real implementation would call backend
      return await authStore.validateApiKey(keyToValidate)
    } catch (error) {
      console.error('Error validating API key:', error)
      return false
    }
  }

  // Set new API key
  const setApiKey = (apiKey: string) => {
    authStore.setApiKey(apiKey)
  }

  // Clear current API key
  const clearApiKey = () => {
    authStore.clearApiKey()
  }

  // Get current API key (if needed for display - though should be masked)
  const getCurrentApiKey = (): string | null => {
    return authStore.apiKey
  }

  return {
    isApiKeyConfigured,
    getAuthHeaders,
    validateApiKey,
    setApiKey,
    clearApiKey,
    getCurrentApiKey
  }
}

// Hook for checking authentication status
export const useAuthStatus = () => {
  const authStore = useAuthStore()

  return {
    isAuthenticated: authStore.isAuthenticated,
    apiKey: authStore.apiKey,
    loading: authStore.loading,
    error: authStore.error,
    initialize: authStore.initialize,
    clearError: authStore.clearError
  }
}