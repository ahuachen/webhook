<template>
  <div class="webhook-client-detail-view">
    <!-- 面包屑导航 -->
    <nav class="breadcrumb">
      <span class="breadcrumb-item" @click="goBack">Home</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item" @click="goBack">Project Settings</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item" @click="goBack">Webhook List</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item active">{{ client.name }}</span>
    </nav>

    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-info">
        <div class="client-title">
          <h1 class="title">{{ client.name }}</h1>
          <div class="title-actions">
            <el-tag :type="client.enabled ? 'success' : 'danger'">
              {{ client.enabled ? '启用' : '禁用' }}
            </el-tag>
            <el-button
              type="text"
              @click="toggleClientStatus"
              :loading="statusLoading"
            >
              {{ client.enabled ? '禁用' : '启用' }}
            </el-button>
          </div>
        </div>
        <p class="description">{{ client.description }}</p>
        <div class="meta-info">
          <span class="meta-item">
            <el-icon><Link /></el-icon>
            <strong>方法：</strong>{{ client.method }}
          </span>
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            <strong>超时：</strong>{{ client.timeout }}ms
          </span>
          <span class="meta-item">
            <el-icon><Calendar /></el-icon>
            <strong>创建：</strong>{{ formatDate(client.createdAt) }}
          </span>
          <span class="meta-item">
            <el-icon><Refresh /></el-icon>
            <strong>更新：</strong>{{ formatDate(client.updatedAt) }}
          </span>
        </div>
      </div>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="editClient">
            <template #icon>
              <el-icon><Edit /></el-icon>
            </template>
            编辑
          </el-button>
          <el-button type="primary" @click="executeTest" :loading="testing">
            <template #icon>
              <el-icon><Cpu /></el-icon>
            </template>
            测试调用
          </el-button>
          <el-button type="primary" @click="copyClient">
            <template #icon>
              <el-icon><CopyDocument /></el-icon>
            </template>
            复制
          </el-button>
          <el-button type="danger" @click="deleteClient">
            <template #icon>
              <el-icon><Delete /></el-icon>
            </template>
            删除
          </el-button>
        </el-button-group>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="main-content">
      <el-tabs v-model="activeTab" class="detail-tabs">
        <!-- 配置概览 -->
        <el-tab-pane label="配置概览" name="overview">
          <div class="tab-content">
            <div class="config-grid">
              <div class="config-section">
                <h3 class="section-title">基础配置</h3>
                <div class="config-list">
                  <div class="config-item">
                    <span class="item-label">目标 URL</span>
                    <span class="item-value url-value">{{ client.url }}</span>
                    <el-button type="text" size="small" @click="copyToClipboard(client.url)">
                      复制
                    </el-button>
                  </div>
                  <div class="config-item">
                    <span class="item-label">请求方法</span>
                    <span class="item-value">
                      <el-tag :type="getMethodType(client.method)">
                        {{ client.method }}
                      </el-tag>
                    </span>
                  </div>
                  <div class="config-item">
                    <span class="item-label">内容类型</span>
                    <span class="item-value">{{ client.contentType }}</span>
                  </div>
                  <div class="config-item">
                    <span class="item-label">启用重试</span>
                    <span class="item-value">
                      <el-tag :type="client.enableRetry ? 'success' : 'info'">
                        {{ client.enableRetry ? '是' : '否' }}
                      </el-tag>
                    </span>
                  </div>
                  <div v-if="client.enableRetry" class="config-item">
                    <span class="item-label">重试配置</span>
                    <span class="item-value">
                      最多 {{ client.maxRetryCount }} 次，间隔 {{ client.retryInterval }}ms
                    </span>
                  </div>
                  <div class="config-item">
                    <span class="item-label">鉴权配置</span>
                    <span class="item-value">
                      <el-tag :type="getAuthTagType(client.authenticationConfig)">
                        {{ getAuthType(client.authenticationConfig) }}
                      </el-tag>
                    </span>
                  </div>
                  <div v-if="client.authenticationConfig" class="config-item">
                    <span class="item-label">鉴权详情</span>
                    <span class="item-value">
                      <pre class="auth-config-display">{{ formatAuthConfig(client.authenticationConfig) }}</pre>
                    </span>
                  </div>
                </div>
              </div>

              <div class="config-section">
                <h3 class="section-title">请求头配置</h3>
                <div v-if="client.headers && client.headers.length > 0" class="config-list">
                  <div
                    v-for="(header, index) in client.headers"
                    :key="index"
                    class="config-item"
                  >
                    <span class="item-label">{{ header.key }}</span>
                    <span class="item-value">{{ header.value }}</span>
                  </div>
                </div>
                <div v-else class="empty-state">
                  <el-icon><Warning /></el-icon>
                  <span>未配置请求头</span>
                </div>
              </div>

              <div class="config-section">
                <h3 class="section-title">请求体配置</h3>
                <div class="body-preview">
                  <el-scrollbar max-height="200px">
                    <pre>{{ formatBody(client.body) }}</pre>
                  </el-scrollbar>
                  <div class="body-actions">
                    <el-button type="text" size="small" @click="copyToClipboard(client.body)">
                      复制
                    </el-button>
                    <el-button type="text" size="small" @click="formatRequestBody">
                      格式化
                    </el-button>
                  </div>
                </div>
              </div>

              <div v-if="client.enableParsing" class="config-section">
                <h3 class="section-title">响应解析规则</h3>
                <div class="parsing-rules">
                  <el-table
                    :data="client.parsingRules"
                    border
                    size="small"
                    style="width: 100%"
                  >
                    <el-table-column prop="path" label="JSON Path" />
                    <el-table-column prop="name" label="字段名" width="120" />
                    <el-table-column prop="type" label="类型" width="100">
                      <template #default="{ row }">
                        <el-tag size="small" effect="plain">
                          {{ row.type }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="defaultValue" label="默认值" />
                  </el-table>
                </div>
              </div>

              <div v-if="client.enableAsync" class="config-section">
                <h3 class="section-title">异步回调配置</h3>
                <div class="config-list">
                  <div class="config-item">
                    <span class="item-label">回调 URL</span>
                    <span class="item-value">{{ client.callbackUrl }}</span>
                  </div>
                  <div class="config-item">
                    <span class="item-label">回调超时</span>
                    <span class="item-value">{{ client.callbackTimeout }}ms</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 调用测试 -->
        <el-tab-pane label="调用测试" name="test">
          <div class="tab-content">
            <div class="test-container">
              <div class="test-config">
                <h3 class="section-title">测试配置</h3>
                <el-form :model="testForm" label-width="120px">
                  <el-form-item label="测试模式">
                    <el-radio-group v-model="testForm.mode">
                      <el-radio label="sync">同步调用</el-radio>
                      <el-radio label="async">异步调用</el-radio>
                    </el-radio-group>
                  </el-form-item>

                  <el-form-item label="上下文变量">
                    <div class="variables-editor">
                      <div class="variables-list">
                        <div
                          v-for="(variable, index) in testForm.variables"
                          :key="index"
                          class="variable-item"
                        >
                          <el-input
                            v-model="variable.key"
                            placeholder="变量名"
                            style="width: 150px"
                          />
                          <el-input
                            v-model="variable.value"
                            placeholder="变量值"
                            style="flex: 1"
                          />
                          <el-button
                            type="danger"
                            link
                            @click="removeVariable(index)"
                          >
                            删除
                          </el-button>
                        </div>
                      </div>
                      <el-button type="primary" link @click="addVariable">
                        + 添加变量
                      </el-button>
                    </div>
                    <div class="form-help">
                      这些变量将用于替换配置中的 <span v-pre>{{variable}}</span> 占位符
                    </div>
                  </el-form-item>

                  <el-form-item label="自定义请求体">
                    <el-switch v-model="testForm.useCustomBody" />
                    <div class="form-help">
                      启用后可以覆盖配置中的请求体
                    </div>
                  </el-form-item>

                  <div v-if="testForm.useCustomBody" class="custom-body-section">
                    <el-input
                      v-model="testForm.customBody"
                      type="textarea"
                      :rows="6"
                      placeholder="请输入自定义请求体"
                      resize="vertical"
                    />
                    <div class="body-actions">
                      <el-button-group size="small">
                        <el-button @click="formatCustomBody">
                          <template #icon>
                            <el-icon><DataLine /></el-icon>
                          </template>
                          格式化
                        </el-button>
                        <el-button @click="clearCustomBody">
                          <template #icon>
                            <el-icon><Delete /></el-icon>
                          </template>
                          清空
                        </el-button>
                      </el-button-group>
                    </div>
                  </div>
                </el-form>

                <div class="test-actions">
                  <el-button
                    type="primary"
                    size="large"
                    @click="executeTest"
                    :loading="testing"
                    :disabled="!canTest"
                  >
                    <template #icon>
                      <el-icon><VideoPlay /></el-icon>
                    </template>
                    执行测试
                  </el-button>
                  <el-button @click="resetTestForm">
                    重置
                  </el-button>
                </div>
              </div>

              <div v-if="testResult" class="test-result">
                <h3 class="section-title">测试结果</h3>
                <div class="result-container">
                  <div class="result-status">
                    <el-tag :type="testResult.success ? 'success' : 'danger'">
                      {{ testResult.success ? '调用成功' : '调用失败' }}
                    </el-tag>
                    <span class="status-text">{{ testResult.statusCode }} - {{ testResult.statusText }}</span>
                    <span class="duration">耗时：{{ testResult.duration }}ms</span>
                  </div>

                  <div class="result-tabs">
                    <el-tabs v-model="resultActiveTab">
                      <el-tab-pane label="响应数据" name="response">
                        <div class="response-preview">
                          <el-scrollbar max-height="300px">
                            <pre>{{ testResult.response }}</pre>
                          </el-scrollbar>
                          <div class="preview-actions">
                            <el-button type="text" @click="copyToClipboard(testResult.response)">
                              复制
                            </el-button>
                          </div>
                        </div>
                      </el-tab-pane>

                      <el-tab-pane label="解析结果" name="parsed">
                        <div v-if="testResult.parsedData" class="parsed-data">
                          <el-table
                            :data="testResult.parsedData"
                            border
                            size="small"
                            style="width: 100%"
                          >
                            <el-table-column prop="name" label="字段名" />
                            <el-table-column prop="value" label="值" />
                            <el-table-column prop="type" label="类型" width="100" />
                            <el-table-column prop="source" label="来源" width="120" />
                          </el-table>
                        </div>
                        <div v-else class="empty-parsed">
                          <el-icon><InfoFilled /></el-icon>
                          <span>未配置解析规则或解析失败</span>
                        </div>
                      </el-tab-pane>

                      <el-tab-pane label="请求详情" name="request">
                        <div class="request-details">
                          <div class="detail-section">
                            <h4>请求头</h4>
                            <pre>{{ JSON.stringify(testResult.requestHeaders, null, 2) }}</pre>
                          </div>
                          <div class="detail-section">
                            <h4>请求体</h4>
                            <pre>{{ formatRequestBody(testResult.requestBody) }}</pre>
                          </div>
                        </div>
                      </el-tab-pane>
                    </el-tabs>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- API 调用 -->
        <el-tab-pane label="API 调用" name="api">
          <div class="tab-content">
            <div class="api-container">
              <div class="language-selector">
                <div class="selector-group">
                  <span class="selector-label">API 类型：</span>
                  <el-radio-group v-model="selectedApiType" size="large">
                    <el-radio-button label="remote">调用远程服务</el-radio-button>
                    <el-radio-button label="client">调用 Client 本身</el-radio-button>
                  </el-radio-group>
                </div>
                <div class="selector-group">
                  <span class="selector-label">编程语言：</span>
                  <el-radio-group v-model="selectedLanguage" size="large">
                    <el-radio-button label="curl">cURL</el-radio-button>
                    <el-radio-button label="python">Python</el-radio-button>
                    <el-radio-button label="react">React</el-radio-button>
                    <el-radio-button label="java">Java HTTP</el-radio-button>
                    <el-radio-button label="java-sdk">Java SDK</el-radio-button>
                  </el-radio-group>
                </div>
                <el-button type="primary" @click="copyCode" :icon="CopyDocument">
                  复制代码
                </el-button>
              </div>

              <div class="code-preview">
                <pre><code>{{ getApiCode() }}</code></pre>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 调用记录 -->
        <el-tab-pane label="调用记录" name="records">
          <div class="tab-content">
            <CallRecordList :client-id="clientId" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onActivated } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import CallRecordList from '../call/CallRecordListView.vue'
import { webhookClientService } from '@services/webhookClient.service'
import {
  ArrowLeft,
  Link,
  Clock,
  Calendar,
  Refresh,
  Edit,
  Cpu,
  CopyDocument,
  Delete,
  Warning,
  DataLine,
  VideoPlay,
  InfoFilled
} from '@element-plus/icons-vue'

interface WebhookClient {
  id: string
  name: string
  description: string
  method: string
  url: string
  enabled: boolean
  timeout: number
  enableRetry: boolean
  maxRetryCount: number
  retryInterval: number
  contentType: string
  headers: Array<{ key: string; value: string }>
  body: string
  params: Array<{ key: string; value: string }>
  enableParsing: boolean
  parsingRules: Array<{
    path: string
    name: string
    type: string
    defaultValue: string
  }>
  enableAsync: boolean
  callbackUrl: string
  callbackTimeout: number
  authenticationConfig: string | null
  createdAt: string
  updatedAt: string
}

interface TestResult {
  success: boolean
  statusCode: number
  statusText: string
  duration: number
  response: string
  parsedData?: Array<{
    name: string
    value: any
    type: string
    source: string
  }>
  requestHeaders: Record<string, string>
  requestBody: string
}

const route = useRoute()
const router = useRouter()

const clientId = computed(() => route.params.id as string)

// 状态
const client = ref<WebhookClient>({
  id: '',
  name: '',
  description: '',
  method: 'POST',
  url: '',
  enabled: true,
  timeout: 30000,
  enableRetry: false,
  maxRetryCount: 3,
  retryInterval: 5000,
  contentType: 'application/json',
  headers: [],
  body: '{}',
  params: [],
  enableParsing: false,
  parsingRules: [],
  enableAsync: false,
  callbackUrl: '',
  callbackTimeout: 30000,
  createdAt: '',
  updatedAt: ''
})

const activeTab = ref('overview')
const statusLoading = ref(false)
const testing = ref(false)

// 测试相关状态
const testForm = ref({
  mode: 'sync',
  variables: [{ key: 'timestamp', value: Date.now().toString() }],
  useCustomBody: false,
  customBody: ''
})

const testResult = ref<TestResult | null>(null)
const resultActiveTab = ref('response')
const canTest = computed(() => client.value.enabled)

// API 相关状态
const selectedLanguage = ref('curl')
const selectedApiType = ref('remote') // 'remote' = 调用远程服务, 'client' = 调用 Client 本身

// 方法
const getMethodType = (method: string) => {
  const methodTypes: Record<string, string> = {
    'GET': 'primary',
    'POST': 'success',
    'PUT': 'warning',
    'PATCH': 'info',
    'DELETE': 'danger'
  }
  return methodTypes[method] || 'info'
}

const formatDate = (dateString: string) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

// 获取鉴权类型
const getAuthType = (authConfig: string | null) => {
  if (!authConfig) return '无'
  try {
    const config = JSON.parse(authConfig)
    if (config.type === 'basic') return 'Basic Auth'
    if (config.type === 'oauth2') return 'OAuth2'
    if (config.type === 'signature' || config.algorithm) return '签名鉴权'
    return '其他'
  } catch {
    return '配置错误'
  }
}

// 获取鉴权标签类型
const getAuthTagType = (authConfig: string | null) => {
  if (!authConfig) return 'info'
  try {
    const config = JSON.parse(authConfig)
    if (!config.enabled) return 'info'
    if (config.type === 'basic') return 'warning'
    if (config.type === 'oauth2') return 'success'
    if (config.type === 'signature' || config.algorithm) return 'primary'
    return 'info'
  } catch {
    return 'danger'
  }
}

// 格式化鉴权配置
const formatAuthConfig = (authConfig: string) => {
  try {
    const config = JSON.parse(authConfig)
    // 创建一个副本并隐藏敏感信息
    const formatted = { ...config }
    if (formatted.secret) {
      formatted.secret = '******'
    }
    if (formatted.password) {
      formatted.password = '******'
    }
    if (formatted.clientSecret) {
      formatted.clientSecret = '******'
    }
    if (formatted.accessToken) {
      formatted.accessToken = '******'
    }
    return JSON.stringify(formatted, null, 2)
  } catch {
    return '配置格式错误'
  }
}

const formatBody = (body: string) => {
  try {
    const parsed = JSON.parse(body)
    return JSON.stringify(parsed, null, 2)
  } catch {
    return body
  }
}

// 操作函数
const goBack = () => {
  router.push({ name: 'WebhookClients' })
}

const editClient = () => {
  router.push({ name: 'WebhookClientEdit', params: { id: clientId.value } })
}

const toggleClientStatus = async () => {
  statusLoading.value = true
  try {
    // TODO: 调用 API 切换状态
    client.value.enabled = !client.value.enabled
    ElMessage.success(`已${client.value.enabled ? '启用' : '禁用'}客户端`)
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    statusLoading.value = false
  }
}

const copyClient = () => {
  // TODO: 实现复制功能
  ElMessage.info('复制功能开发中')
}

const deleteClient = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除客户端 "${client.value.name}" 吗？此操作不可撤销。`,
      '确认删除',
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }
    )

    // TODO: 调用 API 删除
    ElMessage.success('客户端已删除')
    router.push({ name: 'WebhookClients' })
  } catch (error) {
    // 用户取消删除
  }
}


// 测试相关函数
const addVariable = () => {
  testForm.value.variables.push({ key: '', value: '' })
}

const removeVariable = (index: number) => {
  testForm.value.variables.splice(index, 1)
}

const formatCustomBody = () => {
  try {
    const parsed = JSON.parse(testForm.value.customBody)
    testForm.value.customBody = JSON.stringify(parsed, null, 2)
  } catch (error) {
    ElMessage.error('JSON 格式错误，无法格式化')
  }
}

const clearCustomBody = () => {
  testForm.value.customBody = ''
}

const resetTestForm = () => {
  testForm.value = {
    mode: 'sync',
    variables: [{ key: 'timestamp', value: Date.now().toString() }],
    useCustomBody: false,
    customBody: ''
  }
  testResult.value = null
}

const copyToClipboard = (text: string) => {
  navigator.clipboard.writeText(text)
    .then(() => ElMessage.success('已复制到剪贴板'))
    .catch(() => ElMessage.error('复制失败'))
}

const formatRequestBody = (body: any) => {
  if (!body) return ''
  if (typeof body === 'string') {
    try {
      const parsed = JSON.parse(body)
      return JSON.stringify(parsed, null, 2)
    } catch {
      return body
    }
  }
  return JSON.stringify(body, null, 2)
}

const executeTest = async () => {
  if (!canTest.value) {
    ElMessage.warning('客户端已禁用，无法测试')
    return
  }

  testing.value = true
  testResult.value = null

  try {
    // 准备测试数据 - 使用完整的CallRequest结构
    const testRequest: any = {}

    // 将变量数组转换为context对象
    if (testForm.value.variables.length > 0) {
      const variablesObj: Record<string, any> = {}
      testForm.value.variables.forEach(v => {
        if (v.key.trim()) {
          // 尝试解析数字和布尔值
          const value = v.value.trim()
          if (value === 'true') variablesObj[v.key] = true
          else if (value === 'false') variablesObj[v.key] = false
          else if (!isNaN(Number(value)) && value !== '') variablesObj[v.key] = Number(value)
          else variablesObj[v.key] = value
        }
      })
      testRequest.context = variablesObj
    } else {
      // 如果没有变量，提供默认context
      testRequest.context = { test: "test data" }
    }

    // 如果使用自定义请求体，添加到测试数据中
    if (testForm.value.useCustomBody && testForm.value.customBody.trim()) {
      try {
        testRequest.body = JSON.parse(testForm.value.customBody)
      } catch {
        testRequest.body = testForm.value.customBody
      }
    }

    // 设置同步/异步模式
    // 前端async模式对应forceSync=false，sync模式对应forceSync=true
    testRequest.forceSync = testForm.value.mode !== 'async'

    // 生成跟踪ID
    testRequest.traceId = `test-${Date.now()}-${Math.random().toString(36).substring(2, 9)}`

    console.log('Executing test with CallRequest:', testRequest)
    const response = await webhookClientService.testClient(clientId.value, testRequest)

    if (response.code === 200) {
      const result = response.data
      console.log('Test response:', result)

      // 将后端CallResponse映射到前端TestResult类型
      testResult.value = {
        success: result.success || false,
        statusCode: result.statusCode || 200,
        statusText: result.success ? 'OK' : 'Error',
        duration: result.duration || 0,
        response: result.rawResponse || JSON.stringify(result.data || {}, null, 2),
        // parsedData字段暂时留空，后续可以从调用记录获取
        parsedData: undefined,
        requestHeaders: result.requestHeaders || {},
        requestBody: result.requestBody || ''
      }

      ElMessage.success('测试调用成功')
    } else {
      ElMessage.error(response.message || '测试调用失败')
      testResult.value = {
        success: false,
        statusCode: 500,
        statusText: 'Internal Server Error',
        duration: 0,
        response: JSON.stringify({
          error: '测试调用失败',
          message: response.message || '未知错误'
        }, null, 2),
        requestHeaders: {},
        requestBody: ''
      }
    }

    resultActiveTab.value = 'response'
  } catch (error: any) {
    console.error('Test execution failed:', error)
    ElMessage.error('测试调用失败: ' + (error.message || '网络错误'))
    testResult.value = {
      success: false,
      statusCode: 500,
      statusText: 'Internal Server Error',
      duration: 0,
      response: JSON.stringify({
        error: '测试调用失败',
        message: error.message || '网络错误'
      }, null, 2),
      requestHeaders: {},
      requestBody: ''
    }
  } finally {
    testing.value = false
  }
}

// 数据加载
const fetchClientData = async () => {
  try {
    const response = await webhookClientService.getClientById(clientId.value)
    if (response.code === 200) {
      const clientData = response.data
      // 使用service的映射方法将后端响应映射到前端类型
      client.value = {
        id: clientData.id,
        name: clientData.name,
        description: clientData.description || '',
        method: clientData.method,
        url: clientData.url,
        enabled: clientData.enabled,
        timeout: clientData.timeout,
        enableRetry: clientData.enableRetry,
        maxRetryCount: clientData.maxRetryCount,
        retryInterval: clientData.retryInterval,
        contentType: clientData.contentType,
        headers: clientData.headers || [],
        body: clientData.body || '',
        params: clientData.params || [],
        enableParsing: clientData.enableParsing,
        parsingRules: clientData.parsingRules || [],
        enableAsync: clientData.enableAsync,
        callbackUrl: clientData.callbackUrl || '',
        callbackTimeout: clientData.callbackTimeout || 0,
        createdAt: clientData.createdAt,
        updatedAt: clientData.updatedAt
      }
    } else {
      ElMessage.error(response.message || '获取客户端数据失败')
    }
  } catch (error) {
    ElMessage.error('获取客户端数据失败')
    console.error('获取客户端数据失败:', error)
  }
}

// API 代码生成
const getApiCode = () => {
  if (!client.value) return ''

  // 调用 Client 本身的 API
  if (selectedApiType.value === 'client') {
    const { id, name } = client.value
    const backendHost = window.location.hostname === 'localhost' ? 'localhost:8080' : window.location.host
    const protocol = window.location.protocol
    const apiUrl = `${protocol}//${backendHost}/api/webhook-calls/${id}`

    switch (selectedLanguage.value) {
      case 'curl':
        return generateClientCurlCode(apiUrl, name)
      case 'python':
        return generateClientPythonCode(apiUrl, name)
      case 'react':
        return generateClientReactCode(apiUrl, name)
      case 'java':
        return generateClientJavaCode(apiUrl, name)
      case 'java-sdk':
        return generateClientJavaSDKCode(id, name)
      default:
        return ''
    }
  }

  // 调用远程服务的 API
  const { method, url, headers, body, contentType, authenticationConfig } = client.value
  const headersObj = parseHeaders(headers)
  const hasBody = body && body.trim()

  // 解析鉴权配置
  let authConfig = null
  if (authenticationConfig) {
    try {
      authConfig = JSON.parse(authenticationConfig)
    } catch (e) {
      console.error('解析鉴权配置失败:', e)
    }
  }

  switch (selectedLanguage.value) {
    case 'curl':
      return generateCurlCode(method, url, headersObj, contentType, hasBody ? body : null, authConfig)
    case 'python':
      return generatePythonCode(method, url, headersObj, contentType, hasBody ? body : null, authConfig)
    case 'react':
      return generateReactCode(method, url, headersObj, contentType, hasBody ? body : null, authConfig)
    case 'java':
      return generateJavaCode(method, url, headersObj, contentType, hasBody ? body : null, authConfig)
    case 'java-sdk':
      return generateRemoteJavaSDKCode(client.value)
    default:
      return ''
  }
}

const parseHeaders = (headers: string[]) => {
  const headersObj: Record<string, string> = {}
  headers.forEach(header => {
    const colonIndex = header.indexOf(':')
    if (colonIndex > 0) {
      const key = header.substring(0, colonIndex).trim()
      const value = header.substring(colonIndex + 1).trim()
      headersObj[key] = value
    }
  })
  return headersObj
}

const generateCurlCode = (method: string, url: string, headers: Record<string, string>, contentType: string, body: string | null, authConfig: any) => {
  let code = `curl -X ${method} "${url}" \\\n`;

  // 添加鉴权信息
  if (authConfig && authConfig.enabled) {
    if (authConfig.type === 'basic' && authConfig.username && authConfig.password) {
      // Basic Auth
      const credentials = Buffer.from(`${authConfig.username}:${authConfig.password}`).toString('base64');
      code += `  -H "Authorization: Basic ${credentials}" \\\n`;
    } else if (authConfig.type === 'oauth2' && authConfig.accessToken) {
      // OAuth2
      code += `  -H "Authorization: ${authConfig.tokenType || 'Bearer'} ${authConfig.accessToken}" \\\n`;
    } else if (authConfig.algorithm) {
      // 签名鉴权 - 在实际调用中签名会由后端自动计算并添加
      code += `  # 签名鉴权已配置，签名将由后端自动计算 \\\n`;
      if (authConfig.signaturePosition === 'header' && authConfig.signatureKey) {
        code += `  # 签名将添加到请求头: ${authConfig.signatureKey} \\\n`;
      } else if (authConfig.signaturePosition === 'query' && authConfig.signatureKey) {
        code += `  # 签名将添加到查询参数: ${authConfig.signatureKey} \\\n`;
      }
    }
  }

  // 添加 Content-Type
  if (contentType) {
    code += `  -H "Content-Type: ${contentType}" \\\n`;
  }

  // 添加其他请求头
  Object.entries(headers).forEach(([key, value]) => {
    if (key.toLowerCase() !== 'content-type' && key.toLowerCase() !== 'authorization') {
      code += `  -H "${key}: ${value}" \\\n`;
    }
  });

  // 添加请求体
  if (body) {
    code += `  -d '${body}'`;
  }

  return code;
}
const generatePythonCode = (method: string, url: string, headers: Record<string, string>, contentType: string, body: string | null, authConfig: any) => {
  let code = `import requests\n`;
  code += `import base64\n\n`;
  code += `url = "${url}"\n`;
  code += `headers = {\n`;

  // 添加鉴权信息
  if (authConfig && authConfig.enabled) {
    if (authConfig.type === 'basic' && authConfig.username && authConfig.password) {
      // Basic Auth
      code += `    # Basic Auth 认证\n`;
      code += `    credentials = f"${authConfig.username}:${authConfig.password}"\n`;
      code += `    encoded_credentials = base64.b64encode(credentials.encode()).decode()\n`;
      code += `    "Authorization": f"Basic {encoded_credentials}",\n`;
    } else if (authConfig.type === 'oauth2' && authConfig.accessToken) {
      // OAuth2
      code += `    # OAuth2 认证\n`;
      code += `    "Authorization": "${authConfig.tokenType || 'Bearer'} ${authConfig.accessToken}",\n`;
    } else if (authConfig.algorithm) {
      // 签名鉴权
      code += `    # 签名鉴权已配置，签名将由后端自动计算\n`;
    }
  }

  if (contentType) {
    code += `    "Content-Type": "${contentType}",\n`;
  }

  Object.entries(headers).forEach(([key, value], index) => {
    if (key.toLowerCase() !== 'content-type' && key.toLowerCase() !== 'authorization') {
      code += `    "${key}": "${value}"${index < Object.keys(headers).length - 1 ? '' : ','}\n`;
    }
  });

  code += `}\n\n`;

  if (body) {
    code += `data = ${body}\n\n`;
    code += `response = requests.${method.toLowerCase()}(url, headers=headers, json=data)\n`;
  } else {
    code += `response = requests.${method.toLowerCase()}(url, headers=headers)\n`;
  }

  code += `\nprint(response.status_code)\nprint(response.json())`;

  return code;
}

const generateReactCode = (method: string, url: string, headers: Record<string, string>, contentType: string, body: string | null, authConfig: any) => {
  let code = `import axios from 'axios'\n\n`;
  code += `const ${method.toLowerCase()}Webhook = async () => {\n`;
  code += `  try {\n`;
  code += `    const response = await axios.${method.toLowerCase()}('${url}', {\n`;
  code += `      headers: {\n`;

  // 添加鉴权信息
  if (authConfig && authConfig.enabled) {
    if (authConfig.type === 'basic' && authConfig.username && authConfig.password) {
      // Basic Auth
      code += `        // Basic Auth 认证\n`;
      code += `        'Authorization': 'Basic ' + btoa('${authConfig.username}:${authConfig.password}'),\n`;
    } else if (authConfig.type === 'oauth2' && authConfig.accessToken) {
      // OAuth2
      code += `        // OAuth2 认证\n`;
      code += `        'Authorization': '${authConfig.tokenType || 'Bearer'} ${authConfig.accessToken}',\n`;
    } else if (authConfig.algorithm) {
      // 签名鉴权
      code += `        // 签名鉴权已配置，签名将由后端自动计算\n`;
    }
  }

  if (contentType) {
    code += `        'Content-Type': '${contentType}',\n`;
  }

  Object.entries(headers).forEach(([key, value], index) => {
    if (key.toLowerCase() !== 'content-type' && key.toLowerCase() !== 'authorization') {
      code += `        '${key}': '${value}',\n`;
    }
  });

  code += `      },\n`;

  if (body) {
    code += `      data: ${body},\n`;
  }

  code += `    })\n`;
  code += `    \n`;
  code += `    console.log('Status:', response.status)\n`;
  code += `    console.log('Data:', response.data)\n`;
  code += `  } catch (error) {\n`;
  code += `    console.error('Error:', error)\n`;
  code += `  }\n`;
  code += `}\n\n`;
  code += `${method.toLowerCase()}Webhook()`;

  return code;
}

const generateJavaCode = (method: string, url: string, headers: Record<string, string>, contentType: string, body: string | null, authConfig: any) => {
  let code = `import java.io.IOException;\n`
  code += `import java.net.URI;\n`
  code += `import java.net.http.HttpClient;\n`
  code += `import java.net.http.HttpRequest;\n`
  code += `import java.net.http.HttpResponse;\n`
  code += `import java.time.Duration;\n\n`
  code += `public class WebhookClient {\n`
  code += `    public static void main(String[] args) throws IOException, InterruptedException {\n`
  code += `        HttpClient client = HttpClient.newHttpClient();\n\n`
  code += `        HttpRequest request = HttpRequest.newBuilder()\n`;
  code += `                .uri(URI.create("${url}"))\n`;
  code += `                .timeout(Duration.ofSeconds(30))\n`;
  code += `                .${method.toLowerCase()}(HttpRequest.BodyPublishers.ofString("${body || ''}"))\n`;

  code += `                .header("Content-Type", "${contentType || 'application/json'}")\n`;

  // 添加鉴权信息
  if (authConfig && authConfig.enabled) {
    if (authConfig.type === 'basic' && authConfig.username && authConfig.password) {
      // Basic Auth
      code += `                // Basic Auth 认证\n`;
      code += `                .header("Authorization", "Basic " + java.util.Base64.getEncoder().encodeToString("${authConfig.username}:${authConfig.password}".getBytes()))\n`;
    } else if (authConfig.type === 'oauth2' && authConfig.accessToken) {
      // OAuth2
      code += `                // OAuth2 认证\n`;
      code += `                .header("Authorization", "${authConfig.tokenType || 'Bearer'} ${authConfig.accessToken}")\n`;
    } else if (authConfig.algorithm) {
      // 签名鉴权
      code += `                // 签名鉴权已配置，签名将由后端自动计算\n`;
    }
  }

  Object.entries(headers).forEach(([key, value]) => {
    if (key.toLowerCase() !== 'content-type' && key.toLowerCase() !== 'authorization') {
      code += `                .header("${key}", "${value}")\n`;
    }
  });

  code += `                .build();\n\n`;
  code += `        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());\n\n`;
  code += `        System.out.println("Status: " + response.statusCode());\n`
  code += `        System.out.println("Response: " + response.body());\n`
  code += `    }\n`
  code += `}\n`
  
  return code;
}

// 生成调用 Client 本身的代码
const generateClientCurlCode = (apiUrl: string, clientName: string) => {
  let code = `curl -X POST "${apiUrl}" \\\n`;
  code += `  -H "Content-Type: application/json" \\\n`;
  code += `  -d '{\n`;
  code += `    "context": {\n`;
  code += `      "key": "value"\n`;
  code += `    },\n`;
  code += `    "forceSync": true\n`;
  code += `  }'\n\n`;
  code += `# 调用 Webhook Client: ${clientName}\n`;
  code += `# API 端点: ${apiUrl}`;

  return code;
}

const generateClientPythonCode = (apiUrl: string, clientName: string) => {
  let code = `import requests\n\n`;
  code += `# 调用 Webhook Client: ${clientName}\n`;
  code += `url = "${apiUrl}"\n`;
  code += `headers = {"Content-Type": "application/json"}\n`;
  code += `data = {\n`;
  code += `    "context": {\n`;
  code += `        "key": "value"\n`;
  code += `    },\n`;
  code += `    "forceSync": True\n`;
  code += `}\n\n`;
  code += `response = requests.post(url, json=data, headers=headers)\n\n`;
  code += `print(f"Status: {response.status_code}")\n`;
  code += `print(f"Response: {response.json()}")`;

  return code;
}

const generateClientReactCode = (apiUrl: string, clientName: string) => {
  let code = `import axios from 'axios'\n\n`;
  code += `// 调用 Webhook Client: ${clientName}\n`;
  code += `const callWebhookClient = async () => {\n`;
  code += `  try {\n`;
  code += `    const response = await axios.post('${apiUrl}', {\n`;
  code += `      context: {\n`;
  code += `        key: 'value'\n`;
  code += `      },\n`;
  code += `      forceSync: true\n`;
  code += `    }, {\n`;
  code += `      headers: {\n`;
  code += `        'Content-Type': 'application/json'\n`;
  code += `      }\n`;
  code += `    })\n`;
  code += `    \n`;
  code += `    console.log('Status:', response.data.code)\n`;
  code += `    console.log('Data:', response.data.data)\n`;
  code += `  } catch (error) {\n`;
  code += `    console.error('Error:', error)\n`;
  code += `  }\n`;
  code += `}\n\n`;
  code += `callWebhookClient()`;

  return code;
}

const generateClientJavaCode = (apiUrl: string, clientName: string) => {
  let code = `import java.io.IOException;\n`;
  code += `import java.net.URI;\n`;
  code += `import java.net.http.HttpClient;\n`;
  code += `import java.net.http.HttpRequest;\n`;
  code += `import java.net.http.HttpResponse;\n`;
  code += `import java.time.Duration;\n\n`;
  code += `// 调用 Webhook Client: ${clientName}\n`;
  code += `public class CallWebhookClient {\n`;
  code += `    public static void main(String[] args) throws IOException, InterruptedException {\n`;
  code += `        HttpClient client = HttpClient.newHttpClient();\n\n`;
  code += `        String requestBody = "{\\"context\\":{\\"key\\":\\"value\\"},\\"forceSync\\":true}";\n\n`;
  code += `        HttpRequest request = HttpRequest.newBuilder()\n`;
  code += `                .uri(URI.create("${apiUrl}"))\n`;
  code += `                .timeout(Duration.ofSeconds(30))\n`;
  code += `                .header("Content-Type", "application/json")\n`;
  code += `                .POST(HttpRequest.BodyPublishers.ofString(requestBody))\n`;
  code += `                .build();\n\n`;
  code += `        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());\n\n`;
  code += `        System.out.println("Status: " + response.statusCode());\n`;
  code += `        System.out.println("Response: " + response.body());\n`;
  code += `    }\n`;
  code += `}\n`;

  return code;
}

// 生成调用 Client 本身的 Java SDK 代码
const generateClientJavaSDKCode = (clientId: string, clientName: string) => {
  let code = `import com.example.webhook.dto.CallRequest;\n`;
  code += `import com.example.webhook.dto.CallResponse;\n`;
  code += `import com.example.webhook.engine.CallExecutor;\n`;
  code += `import com.example.webhook.model.WebhookClient;\n`;
  code += `import com.example.webhook.repository.WebhookClientRepository;\n`;
  code += `import org.springframework.beans.factory.annotation.Autowired;\n`;
  code += `import org.springframework.stereotype.Service;\n\n`;
  code += `import java.util.Collections;\n\n`;
  code += `/**\n`;
  code += ` * 直接调用 Webhook Client 的 Java SDK 示例\n`;
  code += ` * Webhook Client 名称: ${clientName}\n`;
  code += ` * Client ID: ${clientId}\n`;
  code += ` */\n`;
  code += `@Service\n`;
  code += `public class WebhookClientSDKExample {\n\n`;
  code += `    @Autowired\n`;
  code += `    private CallExecutor callExecutor;\n\n`;
  code += `    @Autowired\n`;
  code += `    private WebhookClientRepository webhookClientRepository;\n\n`;
  code += `    /**\n`;
  code += `     * 同步调用 Webhook Client\n`;
  code += `     */\n`;
  code += `    public void callWebhookClientSync() {\n`;
  code += `        // 获取 Webhook Client 配置\n`;
  code += `        WebhookClient webhookClient = webhookClientRepository.findById("${clientId}")\n`;
  code += `                .orElseThrow(() -> new RuntimeException("Webhook Client 不存在"));\n\n`;
  code += `        // 创建调用请求\n`;
  code += `        CallRequest callRequest = CallRequest.builder()\n`;
  code += `                .context(Collections.singletonMap("key", "value"))\n`;
  code += `                .forceSync(true)  // 强制同步执行\n`;
  code += `                .build();\n\n`;
  code += `        // 执行调用\n`;
  code += `        CallResponse response = callExecutor.executeSync(webhookClient, callRequest);\n\n`;
  code += `        // 处理响应\n`;
  code += `        if (response.isSuccess()) {\n`;
  code += `            System.out.println("调用成功");\n`;
  code += `            System.out.println("状态码: " + response.getStatusCode());\n`;
  code += `            System.out.println("响应数据: " + response.getData());\n`;
  code += `        } else {\n`;
  code += `            System.out.println("调用失败: " + response.getErrorMessage());\n`;
  code += `        }\n`;
  code += `    }\n\n`;
  code += `    /**\n`;
  code += `     * 异步调用 Webhook Client\n`;
  code += `     */\n`;
  code += `    public void callWebhookClientAsync() {\n`;
  code += `        // 获取 Webhook Client 配置\n`;
  code += `        WebhookClient webhookClient = webhookClientRepository.findById("${clientId}")\n`;
  code += `                .orElseThrow(() -> new RuntimeException("Webhook Client 不存在"));\n\n`;
  code += `        // 创建调用请求\n`;
  code += `        CallRequest callRequest = CallRequest.builder()\n`;
  code += `                .context(Collections.singletonMap("key", "value"))\n`;
  code += `                .build();\n\n`;
  code += `        // 异步执行调用\n`;
  code += `        CallResponse response = callExecutor.executeAsync(webhookClient, callRequest);\n\n`;
  code += `        // 获取调用记录 ID\n`;
  code += `        String callRecordId = response.getCallRecordId();\n`;
  code += `        System.out.println("异步调用已提交，记录 ID: " + callRecordId);\n\n`;
  code += `        // 后续可以通过 callRecordId 获取结果\n`;
  code += `        // CallResponse asyncResult = callExecutor.getAsyncResult(callRecordId);\n`;
  code += `    }\n\n`;
  code += `    /**\n`;
  code += `     * 带自定义请求体的调用\n`;
  code += `     */\n`;
  code += `    public void callWebhookClientWithBody() {\n`;
  code += `        // 获取 Webhook Client 配置\n`;
  code += `        WebhookClient webhookClient = webhookClientRepository.findById("${clientId}")\n`;
  code += `                .orElseThrow(() -> new RuntimeException("Webhook Client 不存在"));\n\n`;
  code += `        // 创建调用请求，包含自定义请求体\n`;
  code += `        CallRequest callRequest = CallRequest.builder()\n`;
  code += `                .context(Collections.singletonMap("key", "value"))\n`;
  code += `                .body("{\\"customKey\\": \\"customValue\\"}")\n`;
  code += `                .forceSync(true)\n`;
  code += `                .build();\n\n`;
  code += `        // 执行调用\n`;
  code += `        CallResponse response = callExecutor.executeSync(webhookClient, callRequest);\n\n`;
  code += `        // 处理响应...\n`;
  code += `    }\n`;
  code += `}\n`;

  return code;
}

// 生成调用远程服务的 Java SDK 代码
const generateRemoteJavaSDKCode = (client: WebhookClient) => {
  const { name, id, method, url, contentType } = client;
  let code = `import com.example.webhook.dto.CallRequest;\n`;
  code += `import com.example.webhook.dto.CallResponse;\n`;
  code += `import com.example.webhook.engine.CallExecutor;\n`;
  code += `import com.example.webhook.model.WebhookClient;\n`;
  code += `import org.springframework.beans.factory.annotation.Autowired;\n`;
  code += `import org.springframework.stereotype.Service;\n\n`;
  code += `import java.util.Collections;\n\n`;
  code += `/**\n`;
  code += ` * 使用 Java SDK 直接调用远程服务的示例\n`;
  code += ` * Webhook Client 名称: ${name}\n`;
  code += ` * 目标 URL: ${url}\n`;
  code += ` */\n`;
  code += `@Service\n`;
  code += `public class RemoteServiceSDKExample {\n\n`;
  code += `    @Autowired\n`;
  code += `    private CallExecutor callExecutor;\n\n`;
  code += `    /**\n`;
  code += `     * 使用 Webhook Client 配置调用远程服务\n`;
  code += `     */\n`;
  code += `    public void callRemoteService() {\n`;
  code += `        // 创建 Webhook Client 配置\n`;
  code += `        WebhookClient webhookClient = WebhookClient.builder()\n`;
  code += `                .id("${id}")\n`;
  code += `                .name("${name}")\n`;
  code += `                .method("${method}")\n`;
  code += `                .url("${url}")\n`;
  code += `                .contentType("${contentType}")\n`;
  code += `                .enabled(true)\n`;
  code += `                .timeout(30000)\n`;
  code += `                .build();\n\n`;
  code += `        // 创建调用请求\n`;
  code += `        CallRequest callRequest = CallRequest.builder()\n`;
  code += `                .context(Collections.singletonMap("key", "value"))\n`;
  code += `                .forceSync(true)\n`;
  code += `                .build();\n\n`;
  code += `        // 执行调用\n`;
  code += `        CallResponse response = callExecutor.executeSync(webhookClient, callRequest);\n\n`;
  code += `        // 处理响应\n`;
  code += `        if (response.isSuccess()) {\n`;
  code += `            System.out.println("调用成功");\n`;
  code += `            System.out.println("状态码: " + response.getStatusCode());\n`;
  code += `            System.out.println("响应数据: " + response.getData());\n`;
  code += `            System.out.println("耗时: " + response.getDuration() + "ms");\n`;
  code += `        } else {\n`;
  code += `            System.out.println("调用失败: " + response.getErrorMessage());\n`;
  code += `        }\n`;
  code += `    }\n\n`;
  code += `    /**\n`;
  code += `     * 带自定义请求头和请求体的调用\n`;
  code += `     */\n`;
  code += `    public void callRemoteServiceWithCustomHeaders() {\n`;
  code += `        // 创建 Webhook Client 配置\n`;
  code += `        WebhookClient webhookClient = WebhookClient.builder()\n`;
  code += `                .id("${id}")\n`;
  code += `                .name("${name}")\n`;
  code += `                .method("${method}")\n`;
  code += `                .url("${url}")\n`;
  code += `                .contentType("${contentType}")\n`;
  code += `                .enabled(true)\n`;
  code += `                .timeout(30000)\n`;
  code += `                .build();\n\n`;
  code += `        // 创建调用请求\n`;
  code += `        CallRequest callRequest = CallRequest.builder()\n`;
  code += `                .context(Collections.singletonMap("key", "value"))\n`;
  code += `                .body("{\\"customKey\\": \\"customValue\\"}")\n`;
  code += `                .headers(Collections.singletonMap("Authorization", "Bearer your-token"))\n`;
  code += `                .forceSync(true)\n`;
  code += `                .build();\n\n`;
  code += `        // 执行调用\n`;
  code += `        CallResponse response = callExecutor.executeSync(webhookClient, callRequest);\n\n`;
  code += `        // 处理响应...\n`;
  code += `    }\n`;
  code += `}\n`;

  return code;
}

const copyCode = async () => {
  try {
    await navigator.clipboard.writeText(getApiCode())
    ElMessage.success('代码已复制到剪贴板')
  } catch (error) {
    ElMessage.error('复制失败')
  }
}

onMounted(() => {
  fetchClientData()

  // 检查是否是测试模式
  if (route.query.test === 'true') {
    activeTab.value = 'test'
  }

  // 检查是否要打开调用记录tab
  if (route.query.tab === 'records') {
    activeTab.value = 'records'
  }
})

onActivated(() => {
  // 当组件重新激活时（例如从编辑页面返回），刷新数据
  fetchClientData()
})
</script>

<style lang="scss" scoped>
.webhook-client-detail-view {
  padding: 24px;
  max-width: 1600px;
  margin: 0 auto;
}

// 面包屑导航
.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  font-size: 14px;
  color: var(--el-text-color-secondary);

  .breadcrumb-item {
    cursor: pointer;
    transition: color 0.2s;

    &:hover {
      color: var(--el-color-primary);
    }

    &.active {
      color: var(--el-text-color-primary);
      font-weight: 500;
      cursor: default;
    }
  }

  .breadcrumb-separator {
    color: var(--el-text-color-placeholder);
  }
}

.page-header {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 24px;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;

  .header-info {
    flex: 1;
  }

  .client-title {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 12px;

    .title {
      font-size: 28px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin: 0;
    }

    .title-actions {
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }

  .description {
    font-size: 16px;
    color: var(--el-text-color-regular);
    margin: 0 0 16px 0;
    line-height: 1.6;
  }

  .meta-info {
    display: flex;
    flex-wrap: wrap;
    gap: 24px;

    .meta-item {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 14px;
      color: var(--el-text-color-secondary);

      .el-icon {
        color: var(--el-color-primary);
      }

      strong {
        font-weight: 500;
      }
    }
  }

  .header-actions {
    flex-shrink: 0;
    margin-left: 32px;
  }
}

.main-content {
  .detail-tabs {
    margin-top: 16px;
  }
}

// 配置概览
.config-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
}

.config-section {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  padding: 20px;

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin-bottom: 16px;
    padding-bottom: 8px;
    border-bottom: 1px solid var(--el-border-color-light);
  }

  .config-list {
    .config-item {
      display: flex;
      align-items: center;
      padding: 8px 0;
      border-bottom: 1px solid var(--el-border-color-lighter);

      &:last-child {
        border-bottom: none;
      }

      .item-label {
        flex: 0 0 100px;
        font-size: 14px;
        color: var(--el-text-color-secondary);
      }

      .item-value {
        flex: 1;
        font-size: 14px;
        color: var(--el-text-color-primary);

        &.url-value {
          word-break: break-all;
          font-family: 'Monaco', 'Consolas', monospace;
          font-size: 12px;
        }

        .auth-config-display {
          background: var(--el-fill-color-lighter);
          border: 1px solid var(--el-border-color-lighter);
          border-radius: 4px;
          padding: 8px 12px;
          margin: 0;
          font-family: 'Monaco', 'Consolas', monospace;
          font-size: 12px;
          line-height: 1.5;
          color: var(--el-text-color-regular);
          overflow-x: auto;
          white-space: pre-wrap;
          word-break: break-all;
        }
      }
    }
  }

  .empty-state {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 24px;
    color: var(--el-text-color-placeholder);

    .el-icon {
      font-size: 20px;
    }
  }

  .body-preview {
    background: var(--el-fill-color-light);
    border-radius: 4px;
    overflow: hidden;

    pre {
      margin: 0;
      padding: 12px;
      font-family: 'Monaco', 'Consolas', monospace;
      font-size: 12px;
      line-height: 1.4;
    }

    .body-actions {
      padding: 8px 12px;
      background: var(--el-fill-color);
      border-top: 1px solid var(--el-border-color);
      display: flex;
      justify-content: flex-end;
      gap: 8px;
    }
  }

  .parsing-rules {
    margin-top: 12px;
  }
}

// 调用测试
.test-container {
  .test-config {
    background: var(--el-fill-color-light);
    border-radius: 8px;
    padding: 24px;
    margin-bottom: 24px;
  }

  .variables-editor {
    .variables-list {
      margin-bottom: 12px;

      .variable-item {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 8px;
      }
    }
  }

  .form-help {
    font-size: 12px;
    color: var(--el-text-color-placeholder);
    margin-top: 4px;
  }

  .custom-body-section {
    margin-top: 16px;

    .body-actions {
      margin-top: 8px;
    }
  }

  .test-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    margin-top: 24px;
  }

  .test-result {
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color);
    border-radius: 8px;
    padding: 24px;

    .result-container {
      .result-status {
        display: flex;
        align-items: center;
        gap: 16px;
        margin-bottom: 20px;
        padding-bottom: 16px;
        border-bottom: 1px solid var(--el-border-color-light);

        .status-text {
          font-size: 14px;
          font-weight: 500;
          color: var(--el-text-color-primary);
        }

        .duration {
          margin-left: auto;
          font-size: 12px;
          color: var(--el-text-color-secondary);
        }
      }

      .response-preview {
        background: var(--el-fill-color-light);
        border-radius: 4px;
        overflow: hidden;

        pre {
          margin: 0;
          padding: 12px;
          font-family: 'Monaco', 'Consolas', monospace;
          font-size: 12px;
          line-height: 1.4;
        }

        .preview-actions {
          padding: 8px 12px;
          background: var(--el-fill-color);
          border-top: 1px solid var(--el-border-color);
          display: flex;
          justify-content: flex-end;
          gap: 8px;
        }
      }

      .empty-parsed {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        padding: 48px;
        color: var(--el-text-color-placeholder);

        .el-icon {
          font-size: 20px;
        }
      }

      .request-details {
        .detail-section {
          margin-bottom: 16px;

          &:last-child {
            margin-bottom: 0;
          }

          h4 {
            font-size: 14px;
            font-weight: 600;
            color: var(--el-text-color-primary);
            margin: 0 0 8px 0;
          }

          pre {
            margin: 0;
            padding: 12px;
            background: var(--el-fill-color-light);
            border-radius: 4px;
            font-family: 'Monaco', 'Consolas', monospace;
            font-size: 12px;
            line-height: 1.4;
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .webhook-client-detail-view {
    padding: 16px;
  }

  .page-header {
    flex-direction: column;
    gap: 16px;

    .header-actions {
      margin-left: 0;
      align-self: stretch;
    }
  }

  .config-grid {
    grid-template-columns: 1fr;
  }

  .config-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }

  .variable-item {
    flex-direction: column;
    align-items: stretch;
  }
}

// API 调用
.api-container {
  .language-selector {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    margin-bottom: 16px;
    padding: 16px;
    background: var(--el-fill-color-light);
    border-radius: 8px;
    flex-wrap: wrap;

    .selector-group {
      display: flex;
      align-items: center;
      gap: 12px;

      .selector-label {
        font-weight: 500;
        color: var(--el-text-color-primary);
        white-space: nowrap;
      }
    }
  }

  .code-preview {
    background: var(--el-bg-color-page);
    border: 1px solid var(--el-border-color);
    border-radius: 8px;
    padding: 16px;
    max-height: 500px;
    overflow-y: auto;

    pre {
      margin: 0;
      padding: 0;
      background: transparent;
      font-family: 'Monaco', 'Consolas', monospace;
      font-size: 13px;
      line-height: 1.6;
      white-space: pre-wrap;
      word-break: break-all;

      code {
        color: var(--el-text-color-primary);
      }
    }
  }
}
</style>