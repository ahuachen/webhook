import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { AppState, ThemeType, LayoutType } from '@/types/app'

export const useAppStore = defineStore('app', () => {
  // 状态
  const state = ref<AppState>({
    theme: 'light',
    layout: 'default',
    language: 'zh-CN',
    sidebarCollapsed: false,
    isLoading: false,
    version: import.meta.env.VITE_APP_VERSION || '1.0.0',
    title: import.meta.env.VITE_APP_TITLE || 'Webhook Service'
  })

  // Getters
  const theme = computed(() => state.value.theme)
  const layout = computed(() => state.value.layout)
  const language = computed(() => state.value.language)
  const sidebarCollapsed = computed(() => state.value.sidebarCollapsed)
  const isLoading = computed(() => state.value.isLoading)
  const version = computed(() => state.value.version)
  const title = computed(() => state.value.title)

  // Actions
  const setTheme = (theme: ThemeType) => {
    state.value.theme = theme
    localStorage.setItem('theme', theme)
    applyTheme(theme)
  }

  const toggleTheme = () => {
    const newTheme = state.value.theme === 'light' ? 'dark' : 'light'
    setTheme(newTheme)
  }

  const setLayout = (layout: LayoutType) => {
    state.value.layout = layout
    localStorage.setItem('layout', layout)
  }

  const toggleSidebar = () => {
    state.value.sidebarCollapsed = !state.value.sidebarCollapsed
    localStorage.setItem('sidebarCollapsed', String(state.value.sidebarCollapsed))
  }

  const setLanguage = (language: string) => {
    state.value.language = language
    localStorage.setItem('language', language)
  }

  const setLoading = (loading: boolean) => {
    state.value.isLoading = loading
  }

  const initializeApp = () => {
    // 从本地存储恢复设置
    const savedTheme = localStorage.getItem('theme') as ThemeType
    const savedLayout = localStorage.getItem('layout') as LayoutType
    const savedLanguage = localStorage.getItem('language')
    const savedSidebarCollapsed = localStorage.getItem('sidebarCollapsed')

    if (savedTheme && ['light', 'dark', 'auto'].includes(savedTheme)) {
      state.value.theme = savedTheme
    }
    if (savedLayout && ['default', 'compact', 'fullscreen'].includes(savedLayout)) {
      state.value.layout = savedLayout
    }
    if (savedLanguage) {
      state.value.language = savedLanguage
    }
    if (savedSidebarCollapsed !== null) {
      state.value.sidebarCollapsed = savedSidebarCollapsed === 'true'
    }

    // 应用主题
    applyTheme(state.value.theme)

    // 设置 HTML 属性
    document.documentElement.setAttribute('lang', state.value.language)
    document.documentElement.setAttribute('data-theme', state.value.theme)

    console.log('应用初始化完成', {
      theme: state.value.theme,
      layout: state.value.layout,
      language: state.value.language,
      version: state.value.version
    })
  }

  // 辅助函数
  const applyTheme = (theme: ThemeType) => {
    if (theme === 'auto') {
      const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
      document.documentElement.setAttribute('data-theme', prefersDark ? 'dark' : 'light')
    } else {
      document.documentElement.setAttribute('data-theme', theme)
    }
  }

  return {
    state,
    theme,
    layout,
    language,
    sidebarCollapsed,
    isLoading,
    version,
    title,
    setTheme,
    toggleTheme,
    setLayout,
    toggleSidebar,
    setLanguage,
    setLoading,
    initializeApp
  }
})