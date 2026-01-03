<template>
  <div class="settings-view">
    <div class="settings-header">
      <h1 class="settings-title">系统设置</h1>
      <p class="settings-subtitle">管理应用程序的配置和偏好设置</p>
    </div>

    <div class="settings-content">
      <el-tabs v-model="activeTab" class="settings-tabs">
        <!-- 常规设置 -->
        <el-tab-pane label="常规设置" name="general">
          <div class="tab-content">
            <div class="settings-section">
              <h3 class="section-title">主题设置</h3>
              <div class="settings-options">
                <el-radio-group v-model="theme" @change="handleThemeChange">
                  <el-radio label="light">浅色主题</el-radio>
                  <el-radio label="dark">深色主题</el-radio>
                  <el-radio label="auto">跟随系统</el-radio>
                </el-radio-group>
              </div>
            </div>

            <div class="settings-section">
              <h3 class="section-title">界面设置</h3>
              <div class="settings-options">
                <el-checkbox v-model="sidebarCollapsed" @change="handleSidebarChange">
                  默认折叠侧边栏
                </el-checkbox>
                <el-checkbox v-model="showBreadcrumb">
                  显示面包屑导航
                </el-checkbox>
                <el-checkbox v-model="showAnimation">
                  启用动画效果
                </el-checkbox>
              </div>
            </div>

            <div class="settings-section">
              <h3 class="section-title">语言设置</h3>
              <div class="settings-options">
                <el-select v-model="language" @change="handleLanguageChange">
                  <el-option label="简体中文" value="zh-CN" />
                  <el-option label="English" value="en-US" />
                </el-select>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 通知设置 -->
        <el-tab-pane label="通知设置" name="notifications">
          <div class="tab-content">
            <div class="settings-section">
              <h3 class="section-title">通知偏好</h3>
              <div class="settings-options">
                <el-checkbox v-model="notifications.email">
                  邮件通知
                </el-checkbox>
                <el-checkbox v-model="notifications.browser">
                  浏览器通知
                </el-checkbox>
                <el-checkbox v-model="notifications.sound">
                  声音提示
                </el-checkbox>
              </div>
            </div>

            <div class="settings-section">
              <h3 class="section-title">通知类型</h3>
              <div class="settings-options">
                <el-checkbox v-model="notificationTypes.success">
                  成功调用通知
                </el-checkbox>
                <el-checkbox v-model="notificationTypes.failure">
                  失败调用通知
                </el-checkbox>
                <el-checkbox v-model="notificationTypes.warning">
                  警告通知
                </el-checkbox>
                <el-checkbox v-model="notificationTypes.system">
                  系统通知
                </el-checkbox>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- API 设置 -->
        <el-tab-pane label="API 设置" name="api">
          <div class="tab-content">
            <div class="settings-section">
              <h3 class="section-title">API 配置</h3>
              <div class="settings-form">
                <el-form :model="apiConfig" label-width="120px">
                  <el-form-item label="API 超时时间">
                    <el-input-number v-model="apiConfig.timeout" :min="1000" :max="60000" :step="1000">
                      <template #append>毫秒</template>
                    </el-input-number>
                    <div class="form-help">API 请求的最大等待时间</div>
                  </el-form-item>

                  <el-form-item label="重试次数">
                    <el-input-number v-model="apiConfig.retryCount" :min="0" :max="5" />
                    <div class="form-help">API 请求失败时的重试次数</div>
                  </el-form-item>

                  <el-form-item label="启用缓存">
                    <el-switch v-model="apiConfig.enableCache" />
                    <div class="form-help">启用 API 响应缓存以提高性能</div>
                  </el-form-item>
                </el-form>
              </div>
            </div>

            <div class="settings-section">
              <h3 class="section-title">连接测试</h3>
              <div class="connection-test">
                <el-button type="primary" :loading="testingConnection" @click="testConnection">
                  <template #icon>
                    <el-icon><Connection /></el-icon>
                  </template>
                  测试后端连接
                </el-button>
                <div v-if="connectionStatus" class="test-result">
                  <el-tag :type="connectionStatus.type">
                    {{ connectionStatus.message }}
                  </el-tag>
                  <div class="test-detail" v-if="connectionStatus.detail">
                    {{ connectionStatus.detail }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- API 密钥设置 -->
        <el-tab-pane label="API 密钥设置" name="api-key">
          <div class="tab-content">
            <div class="settings-section">
              <h3 class="section-title">API 密钥配置</h3>
              <div class="settings-form">
                <el-form :model="apiKeyConfig" label-width="120px">
                  <el-form-item label="密钥名称">
                    <el-input
                      v-model="apiKeyConfig.name"
                      placeholder="为 API 密钥起一个名称"
                      clearable
                    />
                    <div class="form-help">为您的 API 密钥指定一个便于识别的名称</div>
                  </el-form-item>

                  <el-form-item label="密钥描述">
                    <el-input
                      v-model="apiKeyConfig.description"
                      type="textarea"
                      :rows="3"
                      placeholder="描述此 API 密钥的用途"
                      clearable
                    />
                    <div class="form-help">简要描述此 API 密钥的用途和权限范围</div>
                  </el-form-item>

                  <el-form-item label="API 密钥">
                    <el-input
                      v-model="apiKeyConfig.key"
                      :type="showApiKey ? 'text' : 'password'"
                      placeholder="输入您的 API 密钥"
                      clearable
                    >
                      <template #suffix>
                        <el-button
                          :icon="showApiKey ? EyeOff : Eye"
                          @click="showApiKey = !showApiKey"
                          text
                          size="small"
                        />
                      </template>
                    </el-input>
                    <div class="form-help">输入有效的 API 密钥以访问后端服务</div>
                  </el-form-item>

                  <el-form-item label="启用状态">
                    <el-switch
                      v-model="apiKeyConfig.enabled"
                      inline-prompt
                      :active-text="apiKeyConfig.enabled ? '已启用' : '启用'"
                      :inactive-text="!apiKeyConfig.enabled ? '已禁用' : '禁用'"
                    />
                    <div class="form-help">启用后，API 请求将使用此密钥进行身份验证</div>
                  </el-form-item>
                </el-form>
              </div>
            </div>

            <div class="settings-section">
              <h3 class="section-title">密钥测试</h3>
              <div class="connection-test">
                <el-button
                  type="primary"
                  :loading="testingConnection"
                  @click="testApiKey"
                >
                  <template #icon>
                    <el-icon><Key /></el-icon>
                  </template>
                  测试 API 密钥
                </el-button>
                <div v-if="connectionStatus" class="test-result">
                  <el-tag :type="connectionStatus.type">
                    {{ connectionStatus.message }}
                  </el-tag>
                  <div class="test-detail" v-if="connectionStatus.detail">
                    {{ connectionStatus.detail }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 关于 -->
        <el-tab-pane label="关于" name="about">
          <div class="tab-content">
            <div class="about-section">
              <div class="app-info">
                <div class="app-logo">
                  <el-icon size="48"><Platform /></el-icon>
                </div>
                <div class="app-details">
                  <h3 class="app-name">Webhook 服务管理平台</h3>
                  <div class="app-version">版本 {{ version }}</div>
                  <div class="app-description">
                    一个功能完整的 Webhook 服务，支持配置管理、调用执行、响应解析和记录管理。
                  </div>
                </div>
              </div>

              <div class="tech-stack">
                <h4 class="stack-title">技术栈</h4>
                <div class="stack-items">
                  <el-tag>Vue 3</el-tag>
                  <el-tag>TypeScript</el-tag>
                  <el-tag>Element Plus</el-tag>
                  <el-tag>Spring Boot</el-tag>
                  <el-tag>MySQL</el-tag>
                  <el-tag>JSON Path</el-tag>
                </div>
              </div>

              <div class="system-info">
                <h4 class="info-title">系统信息</h4>
                <div class="info-grid">
                  <div class="info-item">
                    <span class="info-label">前端构建时间</span>
                    <span class="info-value">{{ buildTime }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">API 地址</span>
                    <span class="info-value">{{ apiBaseUrl }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">当前环境</span>
                    <span class="info-value">{{ environment }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">调试模式</span>
                    <span class="info-value">
                      <el-tag :type="debugMode ? 'warning' : 'success'" size="small">
                        {{ debugMode ? '开启' : '关闭' }}
                      </el-tag>
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>

      <!-- 保存按钮 -->
      <div class="settings-footer">
        <el-button type="primary" :loading="saving" @click="saveSettings">
          保存设置
        </el-button>
        <el-button @click="resetSettings">
          恢复默认
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAppStore } from '@stores/app'
import { useAuthStore } from '@stores/auth'
import { apiService } from '@services/api'
import {
  HomeFilled,
  ArrowLeft,
  Connection,
  Platform,
  Key,
  Eye,
  EyeOff
} from '@element-plus/icons-vue'

const appStore = useAppStore()

// 状态
const activeTab = ref('general')
const theme = ref(appStore.theme)
const language = ref(appStore.language)
const sidebarCollapsed = ref(appStore.sidebarCollapsed)
const showBreadcrumb = ref(true)
const showAnimation = ref(true)
const saving = ref(false)
const testingConnection = ref(false)

// API Key 配置
const authStore = useAuthStore()
const apiKeyConfig = ref({
  key: authStore.getApiKeyConfig().key || '',
  enabled: authStore.getApiKeyConfig().enabled || false,
  name: authStore.getApiKeyConfig().name || '',
  description: authStore.getApiKeyConfig().description || ''
})
const showApiKey = ref(false)

// 通知设置
const notifications = ref({
  email: true,
  browser: true,
  sound: false
})

const notificationTypes = ref({
  success: true,
  failure: true,
  warning: true,
  system: true
})

// API 配置
const apiConfig = ref({
  timeout: 30000,
  retryCount: 3,
  enableCache: true
})

// 连接测试
const connectionStatus = ref<{
  type: 'success' | 'error' | 'warning'
  message: string
  detail?: string
} | null>(null)

// 系统信息
const version = appStore.version
const buildTime = import.meta.env.BUILD_TIME || '开发环境'
const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '/api'
const environment = import.meta.env.MODE || 'development'
const debugMode = import.meta.env.VITE_DEBUG_MODE === 'true'

// 事件处理
const handleThemeChange = (value: string) => {
  appStore.setTheme(value as any)
}

const handleLanguageChange = (value: string) => {
  appStore.setLanguage(value)
}

const handleSidebarChange = (value: boolean) => {
  appStore.toggleSidebar()
}

const testConnection = async () => {
  testingConnection.value = true
  connectionStatus.value = null

  try {
    const response = await apiService.get('/api/health')
    connectionStatus.value = {
      type: 'success',
      message: '后端连接正常',
      detail: `服务状态: ${response.data.status}, 版本: ${response.data.version}`
    }
    ElMessage.success('后端连接测试成功')
  } catch (error: any) {
    connectionStatus.value = {
      type: 'error',
      message: '后端连接失败',
      detail: error.message || '无法连接到后端服务'
    }
    ElMessage.error('后端连接测试失败')
  } finally {
    testingConnection.value = false
  }
}

const testApiKey = async () => {
  if (!apiKeyConfig.value.key) {
    ElMessage.warning('请输入 API 密钥')
    return
  }

  testingConnection.value = true
  connectionStatus.value = null

  try {
    // 创建一个临时的 API 服务实例来测试密钥
    // 这里使用一个测试端点来验证密钥是否有效
    const response = await apiService.get('/api/test-auth')

    connectionStatus.value = {
      type: 'success',
      message: 'API 密钥验证成功',
      detail: `密钥可用，服务响应正常`
    }
    ElMessage.success('API 密钥验证成功')
  } catch (error: any) {
    connectionStatus.value = {
      type: 'error',
      message: 'API 密钥验证失败',
      detail: error.message || 'API 密钥无效或无权限访问服务'
    }
    ElMessage.error('API 密钥验证失败')
  } finally {
    testingConnection.value = false
  }
}

const saveSettings = async () => {
  saving.value = true

  try {
    // 保存到本地存储
    localStorage.setItem('settings', JSON.stringify({
      theme: theme.value,
      language: language.value,
      sidebarCollapsed: sidebarCollapsed.value,
      showBreadcrumb: showBreadcrumb.value,
      showAnimation: showAnimation.value,
      notifications: notifications.value,
      notificationTypes: notificationTypes.value,
      apiConfig: apiConfig.value
    }))

    // 保存 API 密钥配置
    authStore.saveApiKeyConfig({
      key: apiKeyConfig.value.key,
      enabled: apiKeyConfig.value.enabled,
      name: apiKeyConfig.value.name,
      description: apiKeyConfig.value.description
    })

    // 应用设置
    appStore.setTheme(theme.value as any)
    appStore.setLanguage(language.value)
    if (sidebarCollapsed.value !== appStore.sidebarCollapsed) {
      appStore.toggleSidebar()
    }

    ElMessage.success('设置保存成功')
  } catch (error) {
    ElMessage.error('设置保存失败')
  } finally {
    saving.value = false
  }
}

const resetSettings = () => {
  theme.value = 'light'
  language.value = 'zh-CN'
  sidebarCollapsed.value = false
  showBreadcrumb.value = true
  showAnimation.value = true
  notifications.value = { email: true, browser: true, sound: false }
  notificationTypes.value = { success: true, failure: true, warning: true, system: true }
  apiConfig.value = { timeout: 30000, retryCount: 3, enableCache: true }

  // 重置 API 密钥配置
  apiKeyConfig.value = {
    key: '',
    enabled: false,
    name: '',
    description: ''
  }
  authStore.clearApiKey()

  ElMessage.info('设置已重置为默认值')
}

onMounted(() => {
  // 从本地存储加载设置
  const savedSettings = localStorage.getItem('settings')
  if (savedSettings) {
    try {
      const settings = JSON.parse(savedSettings)
      theme.value = settings.theme || theme.value
      language.value = settings.language || language.value
      sidebarCollapsed.value = settings.sidebarCollapsed || sidebarCollapsed.value
      showBreadcrumb.value = settings.showBreadcrumb ?? showBreadcrumb.value
      showAnimation.value = settings.showAnimation ?? showAnimation.value
      notifications.value = { ...notifications.value, ...settings.notifications }
      notificationTypes.value = { ...notificationTypes.value, ...settings.notificationTypes }
      apiConfig.value = { ...apiConfig.value, ...settings.apiConfig }
    } catch (error) {
      console.warn('加载设置失败:', error)
    }
  }

  // 从本地存储加载 API 密钥配置
  const savedApiKeyConfig = authStore.getApiKeyConfig()
  apiKeyConfig.value = {
    key: savedApiKeyConfig.key || '',
    enabled: savedApiKeyConfig.enabled || false,
    name: savedApiKeyConfig.name || '',
    description: savedApiKeyConfig.description || ''
  }
})
</script>

<style lang="scss" scoped>
.settings-view {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.settings-header {
  margin-bottom: 32px;
}

.settings-title {
  font-size: 32px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 8px;
}

.settings-subtitle {
  font-size: 16px;
  color: var(--el-text-color-regular);
}

.settings-content {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 12px;
  padding: 24px;
}

.settings-tabs {
  margin-bottom: 32px;
}

.tab-content {
  padding: 24px 0;
}

.settings-section {
  margin-bottom: 32px;

  &:last-child {
    margin-bottom: 0;
  }
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--el-border-color-light);
}

.settings-options {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.settings-form {
  max-width: 600px;
}

.form-help {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
  margin-top: 4px;
}

.connection-test {
  display: flex;
  align-items: center;
  gap: 16px;
}

.test-result {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.test-detail {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.about-section {
  max-width: 800px;
}

.app-info {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--el-border-color-light);
}

.app-logo {
  color: var(--el-color-primary);
}

.app-details {
  flex: 1;
}

.app-name {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 8px;
}

.app-version {
  font-size: 16px;
  color: var(--el-text-color-regular);
  margin-bottom: 12px;
}

.app-description {
  font-size: 14px;
  color: var(--el-text-color-regular);
  line-height: 1.6;
}

.tech-stack {
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--el-border-color-light);
}

.stack-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 16px;
}

.stack-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.system-info {
  margin-bottom: 32px;
}

.info-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 16px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.info-value {
  font-size: 14px;
  color: var(--el-text-color-primary);
  font-weight: 500;
}

.settings-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 24px;
  border-top: 1px solid var(--el-border-color-light);
}

@media (max-width: 768px) {
  .settings-view {
    padding: 16px;
  }

  .settings-title {
    font-size: 24px;
  }

  .settings-content {
    padding: 16px;
  }

  .app-info {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .settings-footer {
    flex-direction: column;
  }
}
</style>