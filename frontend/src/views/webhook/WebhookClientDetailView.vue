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
                            <pre>{{ formatResponse(testResult.response) }}</pre>
                          </el-scrollbar>
                          <div class="preview-actions">
                            <el-button type="text" @click="copyToClipboard(JSON.stringify(testResult.response))">
                              复制
                            </el-button>
                            <el-button type="text" @click="formatResponseData">
                              格式化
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
  createdAt: string
  updatedAt: string
}

interface TestResult {
  success: boolean
  statusCode: number
  statusText: string
  duration: number
  response: any
  parsedData?: Array<{
    name: string
    value: any
    type: string
    source: string
  }>
  requestHeaders: Record<string, string>
  requestBody: any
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

const formatResponse = (response: any) => {
  if (typeof response === 'string') {
    try {
      const parsed = JSON.parse(response)
      return JSON.stringify(parsed, null, 2)
    } catch {
      return response
    }
  }
  return JSON.stringify(response, null, 2)
}

const formatResponseData = () => {
  if (testResult.value) {
    testResult.value.response = formatResponse(testResult.value.response)
  }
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
        response: result.data || {},
        // parsedData字段暂时留空，后续可以从调用记录获取
        parsedData: undefined,
        requestHeaders: {},
        requestBody: {}
      }

      ElMessage.success('测试调用成功')
    } else {
      ElMessage.error(response.message || '测试调用失败')
      testResult.value = {
        success: false,
        statusCode: 500,
        statusText: 'Internal Server Error',
        duration: 0,
        response: {
          error: '测试调用失败',
          message: response.message || '未知错误'
        },
        requestHeaders: {},
        requestBody: {}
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
      response: {
        error: '测试调用失败',
        message: error.message || '网络错误'
      },
      requestHeaders: {},
      requestBody: {}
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
</style>