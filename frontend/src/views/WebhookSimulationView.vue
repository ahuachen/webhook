<template>
  <div class="webhook-simulation-view">
    <!-- 面包屑导航 -->
    <nav class="breadcrumb">
      <span class="breadcrumb-item">Home</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item">Webhook 模拟</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item active">模拟服务</span>
    </nav>

    <!-- 搜索和操作栏 -->
    <div class="search-actions-bar">
      <div class="search-container">
        <div class="search-input-wrapper">
          <label class="search-label">模拟名称:</label>
          <el-input
            v-model="searchQuery"
            placeholder="请输入"
            clearable
            @change="handleSearch"
            class="custom-search-input"
          >
            <template #suffix>
              <el-icon class="search-icon"><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </div>
      <div class="actions-container">
        <el-button type="primary" class="add-btn" @click="createNewSimulation">
          <template #icon>
            <el-icon><Plus /></el-icon>
          </template>
          新增模拟配置
        </el-button>
      </div>
    </div>

    <!-- 状态筛选 -->
    <div class="filter-tabs">
      <el-radio-group v-model="filterMethod" @change="handleFilter" class="status-tabs">
        <el-radio-button label="">全部方法</el-radio-button>
        <el-radio-button value="GET">GET</el-radio-button>
        <el-radio-button value="POST">POST</el-radio-button>
        <el-radio-button value="PUT">PUT</el-radio-button>
        <el-radio-button value="PATCH">PATCH</el-radio-button>
        <el-radio-button value="DELETE">DELETE</el-radio-button>
      </el-radio-group>
      <el-button type="info" class="reset-btn" @click="resetFilters">
        <template #icon>
          <el-icon><Refresh /></el-icon>
        </template>
        重置
      </el-button>
    </div>

    <!-- 模拟配置卡片网格 -->
    <div class="simulation-grid" v-loading="loading">
      <div class="grid-container">
        <div
          v-for="simulation in filteredSimulations"
          :key="simulation.id"
          class="simulation-card"
        >
          <!-- 卡片头部 -->
          <div class="card-header">
            <h3 class="simulation-name">{{ simulation.name }}</h3>
            <div class="card-actions">
              <el-button
                type="danger"
                link
                size="small"
                @click="deleteSimulation(simulation)"
                class="delete-btn"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>

          <!-- 卡片内容 -->
          <div class="card-content">
            <div class="info-row">
              <span class="info-label">ID</span>
              <span class="info-value mono">{{ simulation.id?.substring(0, 8) || '-' }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">模拟URL</span>
              <el-link 
                :href="getSimulationUrl(simulation)" 
                target="_blank"
                class="info-value url"
                :title="getSimulationUrl(simulation)"
              >
                {{ truncateText(getSimulationUrl(simulation), 30) }}
              </el-link>
            </div>
            <div class="info-row">
              <span class="info-label">请求方法</span>
              <span class="info-value">
                <el-tag :type="getMethodType(simulation.method)" size="small">
                  {{ simulation.method }}
                </el-tag>
              </span>
            </div>
            <div class="info-row">
              <span class="info-label">响应状态码</span>
              <span class="info-value">{{ simulation.responseStatus }}</span>
            </span>
            </div>
            <div class="info-row">
              <span class="info-label">响应头数量</span>
              <span class="info-value">{{ simulation.responseHeaders ? Object.keys(simulation.responseHeaders).length : 0 }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">响应体长度</span>
              <span class="info-value">{{ simulation.responseBody ? simulation.responseBody.length : 0 }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">创建时间</span>
              <span class="info-value">{{ formatDate(simulation.createdAt) }}</span>
            </div>
          </div>

          <!-- 卡片底部操作 -->
          <div class="card-footer">
            <el-link type="primary" @click.stop="viewSimulation(simulation)" class="footer-link">
              查看详情
            </el-link>
            <el-link type="primary" @click.stop="editSimulation(simulation)" class="footer-link">
              编辑配置
            </el-link>
            <el-link type="primary" @click.stop="viewReceivedRequests(simulation)" class="footer-link">
              查看接收记录
            </el-link>
            <el-link type="primary" @click.stop="copySimulationUrl(simulation)" class="footer-link">
              复制URL
            </el-link>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="filteredSimulations.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无Webhook模拟配置" :image-size="200">
          <el-button type="primary" @click="createNewSimulation">创建第一个Webhook模拟配置</el-button>
        </el-empty>
      </div>
    </div>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="80%"
      top="5vh"
      destroy-on-close
    >
      <WebhookSimulationForm
        v-if="dialogVisible"
        :simulation-id="editingSimulationId"
        @success="handleFormSuccess"
        @cancel="dialogVisible = false"
      />
    </el-dialog>

    <!-- 接收请求详情对话框 -->
    <el-dialog
      v-model="requestsDialogVisible"
      title="接收请求详情"
      width="80%"
      top="5vh"
      destroy-on-close
    >
      <div v-if="selectedSimulation" class="requests-details">
        <h3>模拟配置: {{ selectedSimulation.name }}</h3>
        <p>URL: {{ getSimulationUrl(selectedSimulation) }}</p>
        
        <div class="requests-list" v-if="receivedRequests.length > 0">
          <div 
            v-for="request in receivedRequests" 
            :key="request.id" 
            class="request-item"
          >
            <div class="request-header">
              <el-tag :type="getMethodType(request.requestMethod)" size="small">
                {{ request.requestMethod }}
              </el-tag>
              <span class="request-time">{{ formatDate(request.receivedAt) }}</span>
            </div>
            <div class="request-body">
              <el-descriptions :column="1" border>
                <el-descriptions-item label="请求URL">
                  {{ request.requestUrl }}
                </el-descriptions-item>
                <el-descriptions-item label="查询参数" v-if="request.requestQueryParams">
                  {{ request.requestQueryParams }}
                </el-descriptions-item>
                <el-descriptions-item label="请求头">
                  <div v-for="(value, key) in request.requestHeaders" :key="key" class="header-item">
                    <strong>{{ key }}:</strong> {{ value }}
                  </div>
                </el-descriptions-item>
                <el-descriptions-item label="请求体" v-if="request.requestBody">
                  <pre class="request-content">{{ request.requestBody }}</pre>
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </div>
        </div>
        <div v-else class="no-requests">
          <p>暂无接收的请求</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { WebhookSimulation, WebhookSimulationRequest } from '@/types/webhookSimulation'
import { useWebhookSimulationStore } from '@/stores/webhookSimulation'
import { webhookSimulationService } from '@/services/webhookSimulation.service'
import WebhookSimulationForm from '@/components/WebhookSimulationForm.vue'
import {
  Plus,
  Search,
  Refresh,
  Connection,
  Edit,
  Cpu,
  MoreFilled,
  Clock,
  Delete
} from '@element-plus/icons-vue'

const router = useRouter()
const webhookSimulationStore = useWebhookSimulationStore()

// 状态
const loading = ref(false)
const searchQuery = ref('')
const filterMethod = ref('')
const dialogVisible = ref(false)
const dialogTitle = ref('')
const editingSimulationId = ref<string | null>(null)
const requestsDialogVisible = ref(false)
const selectedSimulation = ref<WebhookSimulation | null>(null)
const receivedRequests = ref<WebhookSimulationRequest[]>([])

// 计算属性：过滤后的模拟配置列表
const filteredSimulations = computed(() => {
  let filtered = [...webhookSimulationStore.getAllSimulations]

  // 搜索筛选
  if (searchQuery.value.trim()) {
    const query = searchQuery.value.trim().toLowerCase()
    filtered = filtered.filter(simulation =>
      simulation.name.toLowerCase().includes(query)
    )
  }

  // 方法筛选
  if (filterMethod.value) {
    filtered = filtered.filter(simulation => simulation.method === filterMethod.value)
  }

  return filtered
})

// 获取方法类型标签样式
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

// 日期格式化
const formatDate = (date: Date | undefined) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

// 文本截断
const truncateText = (text: string, maxLength: number) => {
  if (!text) return '-'
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

// 获取模拟URL
const getSimulationUrl = (simulation: WebhookSimulation) => {
  const protocol = window.location.protocol
  const host = window.location.host
  return `${protocol}//${host}/webhook-sim${simulation.path}`
}

// 事件处理
const handleSearch = () => {
  // 搜索处理已经通过计算属性实现
}

const handleFilter = () => {
  // 过滤处理已经通过计算属性实现
}

const resetFilters = () => {
  searchQuery.value = ''
  filterMethod.value = ''
}

const editSimulation = (simulation: WebhookSimulation) => {
  editingSimulationId.value = simulation.id || null
  dialogTitle.value = '编辑 Webhook 模拟配置'
  dialogVisible.value = true
}

const viewSimulation = (simulation: WebhookSimulation) => {
  // 在实际应用中，这里可能会跳转到详情页面
  console.log('View simulation:', simulation)
}

const viewReceivedRequests = async (simulation: WebhookSimulation) => {
  selectedSimulation.value = simulation
  try {
    const response = await webhookSimulationService.getReceivedRequests(simulation.id!)
    if (response.success && response.data) {
      receivedRequests.value = response.data.map(req => ({
        ...req,
        receivedAt: req.receivedAt ? new Date(req.receivedAt) : undefined
      }))
    } else {
      receivedRequests.value = []
      ElMessage.warning(response.message || '该模拟配置暂无接收的请求')
    }
    requestsDialogVisible.value = true
  } catch (error) {
    console.error('获取接收的请求失败:', error)
    ElMessage.error('获取接收请求失败')
    receivedRequests.value = []
    requestsDialogVisible.value = true
  }
}

// 操作函数
const deleteSimulation = async (simulation: WebhookSimulation) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除模拟配置 "${simulation.name}" 吗？此操作不可撤销。`,
      '确认删除',
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }
    )

    const success = await webhookSimulationStore.deleteSimulation(simulation.id!)
    if (success) {
      ElMessage.success(`模拟配置 ${simulation.name} 已删除`)
    }
  } catch (error: any) {
    if (error && error !== 'cancel' && error !== 'close') {
      console.error('删除模拟配置失败:', error)
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const copySimulationUrl = (simulation: WebhookSimulation) => {
  const url = getSimulationUrl(simulation)
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('URL已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制URL失败')
  })
}

// 创建新模拟配置
const createNewSimulation = () => {
  editingSimulationId.value = null
  dialogTitle.value = '新建 Webhook 模拟配置'
  dialogVisible.value = true
}

// 表单成功处理
const handleFormSuccess = () => {
  dialogVisible.value = false
  // 刷新列表
  webhookSimulationStore.fetchAllSimulations()
}

onMounted(() => {
  webhookSimulationStore.fetchAllSimulations()
})
</script>

<style lang="scss" scoped>
.webhook-simulation-view {
  padding: 24px;
  max-width: 1600px;
  margin: 0 auto;
  min-height: calc(100vh - 64px);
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

// 搜索和操作栏
.search-actions-bar {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 24px;
  padding: 20px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;

  @media (min-width: 768px) {
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }
}

.search-container {
  flex: 1;
}

.search-input-wrapper {
  display: flex;
  align-items: center;
  background: var(--el-fill-color-light);
  border: 1px solid var(--el-border-color);
  border-radius: 6px;
  padding: 4px 12px;
  transition: border-color 0.2s;
  max-width: 400px;

  &:hover {
    border-color: var(--el-color-primary-light-3);
  }

  &:focus-within {
    border-color: var(--el-color-primary);
    box-shadow: 0 0 0 2px var(--el-color-primary-light-7);
  }

  .search-label {
    font-size: 14px;
    color: var(--el-text-color-secondary);
    white-space: nowrap;
    margin-right: 8px;
  }

  .custom-search-input {
    flex: 1;

    :deep(.el-input__wrapper) {
      background: transparent;
      border: none;
      box-shadow: none;
      padding: 0;
    }

    :deep(.el-input__inner) {
      background: transparent;
      border: none;
      font-size: 14px;
      color: var(--el-text-color-primary);
    }
  }

  .search-icon {
    color: var(--el-text-color-placeholder);
    font-size: 18px;
  }
}

.actions-container {
  display: flex;
  gap: 12px;

  .add-btn {
    background: var(--el-color-primary);
    border-color: var(--el-color-primary);

    &:hover {
      background: var(--el-color-primary-light-3);
      border-color: var(--el-color-primary-light-3);
    }
  }
}

// 状态筛选标签
.filter-tabs {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;

  .status-tabs {
    :deep(.el-radio-button) {
      .el-radio-button__inner {
        background: var(--el-bg-color);
        border-color: var(--el-border-color);
        color: var(--el-text-color-secondary);
        font-size: 14px;

        &:hover {
          color: var(--el-color-primary);
        }
      }

      &.is-active {
        .el-radio-button__inner {
          background: var(--el-color-primary);
          border-color: var(--el-color-primary);
          color: white;
        }
      }
    }
  }

  .reset-btn {
    margin-left: auto;
  }
}

// 模拟配置卡片网格
.simulation-grid {
  .grid-container {
    display: grid;
    grid-template-columns: repeat(1, 1fr);
    gap: 20px;
    margin-bottom: 32px;

    @media (min-width: 768px) {
      grid-template-columns: repeat(2, 1fr);
    }

    @media (min-width: 1200px) {
      grid-template-columns: repeat(3, 1fr);
    }

    @media (min-width: 1600px) {
      grid-template-columns: repeat(4, 1fr);
    }
  }

  .empty-state {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 400px;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color);
    border-radius: 8px;
  }
}

// 模拟配置卡片
.simulation-card {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
    border-color: var(--el-color-primary-light-5);
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 20px;
    border-bottom: 1px solid var(--el-border-color-light);
    background: var(--el-fill-color-light);

    .simulation-name {
      font-size: 14px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin: 0;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .card-actions {
      display: flex;
      align-items: center;
      gap: 12px;

      .delete-btn {
        padding: 4px;
        min-height: auto;

        &:hover {
          color: var(--el-color-danger);
          background: var(--el-color-danger-light-9);
        }
      }
    }
  }

  .card-content {
    padding: 16px 20px;
    flex: 1;
  }

  .info-row {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 8px;
    font-size: 11px;

    &:last-child {
      margin-bottom: 0;
    }

    .info-label {
      color: var(--el-text-color-secondary);
      white-space: nowrap;
      min-width: 80px;
    }

    .info-value {
      color: var(--el-text-color-primary);
      text-align: right;
      max-width: 160px;
      word-break: break-word;

      &.mono {
        font-family: 'Monaco', 'Consolas', monospace;
      }

      &.url {
        color: var(--el-color-primary);
        text-decoration: underline;
        cursor: pointer;

        &:hover {
          color: var(--el-color-primary-light-3);
        }
      }
    }
  }

  .card-footer {
    padding: 12px 20px;
    border-top: 1px solid var(--el-border-color-light);
    background: var(--el-fill-color-lighter);
    display: flex;
    flex-wrap: wrap;
    gap: 12px;

    .footer-link {
      font-size: 11px;

      &:hover {
        text-decoration: underline;
      }
    }
  }
}

// 接收请求详情
.requests-details {
  .request-item {
    margin-bottom: 20px;
    padding: 15px;
    border: 1px solid var(--el-border-color);
    border-radius: 4px;
    background: var(--el-bg-color);

    .request-header {
      display: flex;
      justify-content: space-between;
      margin-bottom: 10px;

      .request-time {
        color: var(--el-text-color-secondary);
        font-size: 12px;
      }
    }

    .request-body {
      .header-item {
        margin: 2px 0;
        font-family: monospace;
      }

      .request-content {
        background: var(--el-fill-color-light);
        padding: 8px;
        border-radius: 4px;
        font-family: monospace;
        font-size: 12px;
        white-space: pre-wrap;
        word-break: break-all;
        max-height: 200px;
        overflow-y: auto;
      }
    }
  }

  .no-requests {
    text-align: center;
    color: var(--el-text-color-secondary);
    padding: 20px;
  }
}

// 响应式调整
@media (max-width: 768px) {
  .webhook-simulation-view {
    padding: 16px;
  }

  .search-actions-bar {
    padding: 16px;
  }

  .search-input-wrapper {
    max-width: 100%;
  }

  .filter-tabs {
    flex-direction: column;
    align-items: stretch;

    .reset-btn {
      margin-left: 0;
      align-self: flex-end;
    }
  }
}
</style>