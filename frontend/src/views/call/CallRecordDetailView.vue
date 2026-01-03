<template>
  <div class="call-record-detail-view">
    <!-- 面包屑导航 -->
    <nav class="breadcrumb">
      <span class="breadcrumb-item" @click="goToList">Home</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item" @click="goToList">Project Settings</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item" @click="goToList">调用记录</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item active">{{ formatId(record.id) }}</span>
    </nav>

    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="record-title">
          <h1 class="title">调用记录详情</h1>
          <div class="title-meta">
            <el-tag :type="getStatusType(record.status)" size="large">
              {{ getStatusText(record.status) }}
            </el-tag>
            <span class="record-id">{{ formatId(record.id) }}</span>
          </div>
        </div>

        <div class="header-info">
          <div class="info-row">
            <div class="info-item">
              <span class="item-label">客户端</span>
              <span class="item-value">
                <el-link
                  :href="`/webhook-clients/${record.clientId}`"
                  target="_blank"
                  type="primary"
                >
                  {{ record.clientName }}
                </el-link>
              </span>
            </div>
            <div class="info-item">
              <span class="item-label">调用方式</span>
              <span class="item-value">{{ record.callType === 'async' ? '异步' : '同步' }}</span>
            </div>
            <div class="info-item">
              <span class="item-label">状态码</span>
              <span
                class="item-value"
                :class="getStatusCodeClass(record.statusCode)"
              >
                {{ record.statusCode || '--' }}
              </span>
            </div>
            <div class="info-item">
              <span class="item-label">耗时</span>
              <span class="item-value">{{ record.duration ? `${record.duration}ms` : '--' }}</span>
            </div>
          </div>

          <div class="info-row">
            <div class="info-item">
              <span class="item-label">请求方法</span>
              <span class="item-value">
                <el-tag :type="getMethodType(record.method)">
                  {{ record.method }}
                </el-tag>
              </span>
            </div>
            <div class="info-item">
              <span class="item-label">目标 URL</span>
              <span class="item-value url-value">{{ record.url }}</span>
              <el-button type="text" size="small" @click="copyToClipboard(record.url)">
                复制
              </el-button>
            </div>
          </div>

          <div class="info-row">
            <div class="info-item">
              <span class="item-label">调用时间</span>
              <span class="item-value">{{ formatDateTime(record.createdAt) }}</span>
            </div>
            <div class="info-item">
              <span class="item-label">完成时间</span>
              <span class="item-value">{{ formatDateTime(record.updatedAt) }}</span>
            </div>
            <div class="info-item">
              <span class="item-label">重试次数</span>
              <span class="item-value">{{ record.retryCount || 0 }}</span>
            </div>
          </div>

          <div v-if="record.errorMessage" class="error-message">
            <el-alert
              :title="record.errorMessage"
              type="error"
              :closable="false"
            />
          </div>
        </div>
      </div>

      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="retryCall" :loading="retrying">
            <template #icon>
              <el-icon><Refresh /></el-icon>
            </template>
            重新调用
          </el-button>
          <el-button type="primary" @click="copyRecord">
            <template #icon>
              <el-icon><CopyDocument /></el-icon>
            </template>
            复制配置
          </el-button>
          <el-button type="danger" @click="deleteRecord">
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
        <!-- 请求详情 -->
        <el-tab-pane label="请求详情" name="request">
          <div class="tab-content">
            <div class="section-container">
              <h3 class="section-title">请求头</h3>
              <div class="section-content">
                <el-scrollbar max-height="200px">
                  <pre>{{ formatJson(record.requestHeaders) }}</pre>
                </el-scrollbar>
                <div class="section-actions">
                  <el-button type="text" @click="copyToClipboard(JSON.stringify(record.requestHeaders))">
                    复制
                  </el-button>
                </div>
              </div>
            </div>

            <div class="section-container">
              <h3 class="section-title">请求参数</h3>
              <div class="section-content">
                <div v-if="record.requestParams && Object.keys(record.requestParams).length > 0">
                  <el-table
                    :data="formatParams(record.requestParams)"
                    border
                    size="small"
                    style="width: 100%"
                  >
                    <el-table-column prop="key" label="参数名" />
                    <el-table-column prop="value" label="参数值" />
                  </el-table>
                </div>
                <div v-else class="empty-state">
                  <el-icon><Warning /></el-icon>
                  <span>无请求参数</span>
                </div>
              </div>
            </div>

            <div class="section-container">
              <h3 class="section-title">请求体</h3>
              <div class="section-content">
                <div v-if="record.requestBody">
                  <el-scrollbar max-height="300px">
                    <pre>{{ formatJson(record.requestBody) }}</pre>
                  </el-scrollbar>
                  <div class="section-actions">
                    <el-button type="text" @click="copyToClipboard(JSON.stringify(record.requestBody))">
                      复制
                    </el-button>
                    <el-button type="text" @click="formatRequestData">
                      格式化
                    </el-button>
                  </div>
                </div>
                <div v-else class="empty-state">
                  <el-icon><Warning /></el-icon>
                  <span>无请求体</span>
                </div>
              </div>
            </div>

            <div v-if="record.contextVariables" class="section-container">
              <h3 class="section-title">上下文变量</h3>
              <div class="section-content">
                <el-table
                  :data="formatContextVariables(record.contextVariables)"
                  border
                  size="small"
                  style="width: 100%"
                >
                  <el-table-column prop="key" label="变量名" />
                  <el-table-column prop="value" label="变量值" />
                  <el-table-column prop="type" label="类型" width="100" />
                </el-table>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 响应详情 -->
        <el-tab-pane label="响应详情" name="response">
          <div class="tab-content">
            <div class="section-container">
              <h3 class="section-title">响应头</h3>
              <div class="section-content">
                <el-scrollbar max-height="200px">
                  <pre>{{ formatJson(record.responseHeaders) }}</pre>
                </el-scrollbar>
                <div class="section-actions">
                  <el-button type="text" @click="copyToClipboard(JSON.stringify(record.responseHeaders))">
                    复制
                  </el-button>
                </div>
              </div>
            </div>

            <div class="section-container">
              <h3 class="section-title">响应体</h3>
              <div class="section-content">
                <div v-if="record.responseBody">
                  <el-scrollbar max-height="400px">
                    <pre>{{ formatJson(record.responseBody) }}</pre>
                  </el-scrollbar>
                  <div class="section-actions">
                    <el-button type="text" @click="copyToClipboard(JSON.stringify(record.responseBody))">
                      复制
                    </el-button>
                    <el-button type="text" @click="formatResponseData">
                      格式化
                    </el-button>
                  </div>
                </div>
                <div v-else class="empty-state">
                  <el-icon><Warning /></el-icon>
                  <span>无响应体</span>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 解析结果 -->
        <el-tab-pane label="解析结果" name="parsed">
          <div class="tab-content">
            <div v-if="record.parsedData && Object.keys(record.parsedData).length > 0" class="parsed-data">
              <div class="section-container">
                <h3 class="section-title">解析字段</h3>
                <div class="section-content">
                  <el-table
                    :data="formatParsedData(record.parsedData)"
                    border
                    size="small"
                    style="width: 100%"
                  >
                    <el-table-column prop="name" label="字段名" />
                    <el-table-column prop="value" label="值" />
                    <el-table-column prop="type" label="类型" width="100" />
                    <el-table-column prop="source" label="JSON Path" />
                  </el-table>
                </div>
              </div>

              <div class="section-container">
                <h3 class="section-title">解析后的数据</h3>
                <div class="section-content">
                  <el-scrollbar max-height="300px">
                    <pre>{{ formatJson(record.parsedData) }}</pre>
                  </el-scrollbar>
                  <div class="section-actions">
                    <el-button type="text" @click="copyToClipboard(JSON.stringify(record.parsedData))">
                      复制
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="empty-parsed">
              <el-icon><InfoFilled /></el-icon>
              <p>未配置解析规则或解析失败</p>
              <p class="subtext">
                可以在 Webhook 客户端配置中启用响应解析功能
              </p>
            </div>
          </div>
        </el-tab-pane>

        <!-- 调用日志 -->
        <el-tab-pane label="调用日志" name="logs">
          <div class="tab-content">
            <div class="section-container">
              <h3 class="section-title">执行日志</h3>
              <div class="section-content">
                <el-timeline>
                  <el-timeline-item
                    v-for="(log, index) in record.executionLogs"
                    :key="index"
                    :timestamp="formatLogTime(log.timestamp)"
                    :type="getLogType(log.level)"
                    placement="top"
                  >
                    <div class="log-item">
                      <div class="log-level">
                        <el-tag
                          :type="getLogType(log.level)"
                          size="small"
                        >
                          {{ log.level }}
                        </el-tag>
                      </div>
                      <div class="log-message">{{ log.message }}</div>
                      <div v-if="log.details" class="log-details">
                        <pre>{{ formatJson(log.details) }}</pre>
                      </div>
                    </div>
                  </el-timeline-item>
                </el-timeline>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { callRecordService } from '@services/call-record.service'
import {
  ArrowLeft,
  Refresh,
  CopyDocument,
  Delete,
  Warning,
  InfoFilled
} from '@element-plus/icons-vue'

interface ExecutionLog {
  timestamp: string
  level: 'INFO' | 'WARN' | 'ERROR' | 'DEBUG'
  message: string
  details?: any
}

interface CallRecord {
  id: string
  clientId: string
  clientName: string
  method: string
  url: string
  callType: 'sync' | 'async'
  status: 'success' | 'failure' | 'pending' | 'timeout'
  statusCode: number | null
  duration: number | null
  retryCount: number
  requestHeaders: Record<string, string>
  requestParams: Record<string, any>
  requestBody: any
  responseHeaders: Record<string, string>
  responseBody: any
  parsedData: Record<string, any>
  contextVariables: Record<string, any>
  errorMessage: string | null
  executionLogs: ExecutionLog[]
  createdAt: string
  updatedAt: string
}

const props = defineProps<{
  recordId: string
}>()

const emit = defineEmits<{
  close: []
}>()

const route = useRoute()
const router = useRouter()

// 状态
const record = ref<CallRecord>({
  id: '',
  clientId: '',
  clientName: '',
  method: '',
  url: '',
  callType: 'sync',
  status: 'pending',
  statusCode: null,
  duration: null,
  retryCount: 0,
  requestHeaders: {},
  requestParams: {},
  requestBody: null,
  responseHeaders: {},
  responseBody: null,
  parsedData: {},
  contextVariables: {},
  errorMessage: null,
  executionLogs: [],
  createdAt: '',
  updatedAt: ''
})

const activeTab = ref('request')
const retrying = ref(false)
const loading = ref(false)

// 格式化函数
const formatId = (id: string) => {
  if (!id) return '--'
  return id.substring(0, 8)
}

const formatDateTime = (dateString: string) => {
  if (!dateString) return '--'
  const date = new Date(dateString)
  // 格式化为 YYYY-MM-DD HH:mm:ss.SSS，包含毫秒
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  const milliseconds = String(date.getMilliseconds()).padStart(3, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}.${milliseconds}`
}

const formatLogTime = (timestamp: string) => {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  // 格式化为 HH:mm:ss.SSS，包含毫秒
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  const milliseconds = String(date.getMilliseconds()).padStart(3, '0')
  return `${hours}:${minutes}:${seconds}.${milliseconds}`
}

const formatJson = (data: any) => {
  if (!data) return ''
  try {
    if (typeof data === 'string') {
      const parsed = JSON.parse(data)
      return JSON.stringify(parsed, null, 2)
    }
    return JSON.stringify(data, null, 2)
  } catch {
    return data
  }
}

const formatParams = (params: Record<string, any>) => {
  if (!params) return []
  return Object.entries(params).map(([key, value]) => ({
    key,
    value: typeof value === 'object' ? JSON.stringify(value) : value
  }))
}

const formatContextVariables = (variables: Record<string, any>) => {
  if (!variables) return []
  return Object.entries(variables).map(([key, value]) => ({
    key,
    value: typeof value === 'object' ? JSON.stringify(value) : String(value),
    type: typeof value
  }))
}

const formatParsedData = (parsedData: Record<string, any>) => {
  if (!parsedData) return []
  return Object.entries(parsedData).map(([key, value]) => ({
    name: key,
    value: typeof value === 'object' ? JSON.stringify(value) : String(value),
    type: typeof value,
    source: `$.${key}`
  }))
}

// 获取类型样式
const getStatusType = (status: string) => {
  const statusTypes: Record<string, string> = {
    'success': 'success',
    'failure': 'danger',
    'pending': 'warning',
    'timeout': 'danger'
  }
  return statusTypes[status] || 'info'
}

const getStatusText = (status: string) => {
  const statusTexts: Record<string, string> = {
    'success': '成功',
    'failure': '失败',
    'pending': '进行中',
    'timeout': '超时'
  }
  return statusTexts[status] || status
}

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

const getStatusCodeClass = (statusCode: number | null) => {
  if (!statusCode) return ''
  if (statusCode >= 200 && statusCode < 300) return 'status-code-success'
  if (statusCode >= 400 && statusCode < 500) return 'status-code-client-error'
  if (statusCode >= 500) return 'status-code-server-error'
  return ''
}

const getLogType = (level: string) => {
  const logTypes: Record<string, string> = {
    'INFO': 'primary',
    'WARN': 'warning',
    'ERROR': 'danger',
    'DEBUG': 'info'
  }
  return logTypes[level] || 'info'
}

// 操作函数
const goBack = () => {
  emit('close')
}

const goToList = () => {
  router.push({ name: 'CallRecords' })
}

const copyToClipboard = (text: string) => {
  navigator.clipboard.writeText(text)
    .then(() => ElMessage.success('已复制到剪贴板'))
    .catch(() => ElMessage.error('复制失败'))
}

const formatRequestData = () => {
  if (record.value.requestBody) {
    try {
      const parsed = JSON.parse(record.value.requestBody)
      record.value.requestBody = JSON.stringify(parsed, null, 2)
    } catch (error) {
      ElMessage.error('JSON 格式错误，无法格式化')
    }
  }
}

const formatResponseData = () => {
  if (record.value.responseBody) {
    try {
      const parsed = JSON.parse(record.value.responseBody)
      record.value.responseBody = JSON.stringify(parsed, null, 2)
    } catch (error) {
      ElMessage.error('JSON 格式错误，无法格式化')
    }
  }
}

const retryCall = async () => {
  retrying.value = true
  try {
    // TODO: 调用 API 重新执行调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('重新调用已提交')
    fetchRecordData()
  } catch (error) {
    ElMessage.error('重新调用失败')
  } finally {
    retrying.value = false
  }
}

const copyRecord = () => {
  // TODO: 实现复制配置功能
  ElMessage.info('复制配置功能开发中')
}

const deleteRecord = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该调用记录吗？此操作不可撤销。',
      '确认删除',
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }
    )

    // TODO: 调用 API 删除记录
    ElMessage.success('调用记录已删除')
    emit('close')
  } catch (error) {
    // 用户取消删除
  }
}

// 数据加载
const fetchRecordData = async () => {
  loading.value = true
  try {
    const response = await callRecordService.getCallRecordById(props.recordId)

    if (response.code === 200) {
      const recordData = response.data
      console.log('调用记录详情响应数据:', recordData)

      // 将后端返回的数据映射到前端界面所需格式
      record.value = {
        id: recordData.id,
        clientId: recordData.clientId,
        clientName: recordData.clientName || '未知客户端',
        method: recordData.method,
        url: recordData.url,
        callType: recordData.callType || 'sync',
        status: recordData.status as 'success' | 'failure' | 'pending' | 'timeout',
        statusCode: recordData.statusCode,
        duration: recordData.duration,
        retryCount: recordData.retryCount || 0,
        requestHeaders: recordData.requestHeaders || {},
        requestParams: recordData.requestParams || {},
        requestBody: recordData.requestBody,
        responseHeaders: recordData.responseHeaders || {},
        responseBody: recordData.responseBody,
        parsedData: recordData.parsedData || {},
        contextVariables: recordData.contextVariables || {},
        errorMessage: recordData.errorMessage,
        executionLogs: recordData.executionLogs || [],
        createdAt: recordData.createdAt,
        updatedAt: recordData.updatedAt
      }
      console.log('处理后调用记录数据:', record.value)
    } else {
      ElMessage.error(response.message || '获取调用记录详情失败')
      // 如果API调用失败，保持默认值或显示空数据
      record.value = {
        id: props.recordId,
        clientId: '',
        clientName: '',
        method: '',
        url: '',
        callType: 'sync',
        status: 'pending',
        statusCode: null,
        duration: null,
        retryCount: 0,
        requestHeaders: {},
        requestParams: {},
        requestBody: null,
        responseHeaders: {},
        responseBody: null,
        parsedData: {},
        contextVariables: {},
        errorMessage: null,
        executionLogs: [],
        createdAt: '',
        updatedAt: ''
      }
    }
  } catch (error) {
    ElMessage.error('获取调用记录详情失败')
    console.error('获取调用记录详情失败:', error)
    // 发生异常时保持默认值或显示空数据
    record.value = {
      id: props.recordId,
      clientId: '',
      clientName: '',
      method: '',
      url: '',
      callType: 'sync',
      status: 'pending',
      statusCode: null,
      duration: null,
      retryCount: 0,
      requestHeaders: {},
      requestParams: {},
      requestBody: null,
      responseHeaders: {},
      responseBody: null,
      parsedData: {},
      contextVariables: {},
      errorMessage: null,
      executionLogs: [],
      createdAt: '',
      updatedAt: ''
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchRecordData()
})
</script>

<style lang="scss" scoped>
.call-record-detail-view {
  padding: 16px;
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

  .header-content {
    flex: 1;
  }

  .record-title {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 20px;

    .title {
      font-size: 24px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin: 0;
    }

    .title-meta {
      display: flex;
      align-items: center;
      gap: 12px;

      .record-id {
        font-family: 'Monaco', 'Consolas', monospace;
        font-size: 14px;
        color: var(--el-text-color-secondary);
        background: var(--el-fill-color);
        padding: 4px 12px;
        border-radius: 4px;
      }
    }
  }

  .header-info {
    .info-row {
      display: flex;
      flex-wrap: wrap;
      gap: 32px;
      margin-bottom: 16px;

      &:last-child {
        margin-bottom: 0;
      }
    }

    .info-item {
      display: flex;
      align-items: center;
      gap: 8px;
      min-width: 200px;

      .item-label {
        font-size: 14px;
        color: var(--el-text-color-secondary);
        min-width: 80px;
      }

      .item-value {
        font-size: 14px;
        color: var(--el-text-color-primary);
        font-weight: 500;

        &.url-value {
          word-break: break-all;
          font-family: 'Monaco', 'Consolas', monospace;
          font-size: 12px;
        }
      }
    }

    .error-message {
      margin-top: 16px;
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

  .tab-content {
    padding: 16px 0;
  }
}

.section-container {
  margin-bottom: 24px;

  &:last-child {
    margin-bottom: 0;
  }

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid var(--el-border-color-light);
  }

  .section-content {
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color);
    border-radius: 8px;
    overflow: hidden;

    pre {
      margin: 0;
      padding: 12px;
      font-family: 'Monaco', 'Consolas', monospace;
      font-size: 12px;
      line-height: 1.4;
    }

    .section-actions {
      padding: 8px 12px;
      background: var(--el-fill-color);
      border-top: 1px solid var(--el-border-color);
      display: flex;
      justify-content: flex-end;
      gap: 8px;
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

.empty-parsed {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 24px;
  text-align: center;
  color: var(--el-text-color-placeholder);

  .el-icon {
    font-size: 48px;
    margin-bottom: 16px;
  }

  p {
    margin: 0 0 8px 0;
    font-size: 16px;
  }

  .subtext {
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }
}

.status-code-success {
  color: var(--el-color-success);
  font-weight: 600;
}

.status-code-client-error {
  color: var(--el-color-warning);
  font-weight: 600;
}

.status-code-server-error {
  color: var(--el-color-danger);
  font-weight: 600;
}

.log-item {
  .log-level {
    margin-bottom: 4px;
  }

  .log-message {
    font-size: 14px;
    color: var(--el-text-color-primary);
    margin-bottom: 8px;
  }

  .log-details {
    margin-top: 8px;

    pre {
      margin: 0;
      padding: 8px;
      background: var(--el-fill-color-light);
      border-radius: 4px;
      font-family: 'Monaco', 'Consolas', monospace;
      font-size: 12px;
      line-height: 1.4;
    }
  }
}

@media (max-width: 768px) {
  .call-record-detail-view {
    padding: 12px;
  }

  .page-header {
    flex-direction: column;
    gap: 16px;

    .header-actions {
      margin-left: 0;
      align-self: stretch;
    }
  }

  .info-row {
    flex-direction: column;
    gap: 12px !important;
  }

  .info-item {
    min-width: 100% !important;
  }
}
</style>