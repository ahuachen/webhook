<template>
  <div class="webhook-client-list-view">
    <!-- 面包屑导航 -->
    <nav class="breadcrumb">
      <span class="breadcrumb-item">Home</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item">Project Settings</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item active">Webhook List</span>
    </nav>

    <!-- Server 模拟入口 -->
    <div class="simulation-entry-bar">
      <div class="entry-content">
        <el-icon class="entry-icon" color="#409EFF"><Cpu /></el-icon>
        <span class="entry-text">需要模拟 Webhook Server 接收请求？</span>
        <el-button type="primary" @click="goToSimulation" class="entry-btn">
          <template #icon>
            <el-icon><Connection /></el-icon>
          </template>
          前往 Webhook 模拟服务
        </el-button>
      </div>
    </div>

    <!-- 搜索和操作栏 -->
    <div class="search-actions-bar">
      <div class="search-container">
        <div class="search-input-wrapper">
          <label class="search-label">通道名称:</label>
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
        <el-button class="records-btn" @click="viewAllCallRecords">
          <template #icon>
            <el-icon><Clock /></el-icon>
          </template>
          查看全部记录
        </el-button>
        <el-button class="import-btn" @click="importConfig">
          <template #icon>
            <el-icon><Upload /></el-icon>
          </template>
          配置导入
        </el-button>
        <el-button type="primary" class="add-btn" @click="createNewClient">
          <template #icon>
            <el-icon><Plus /></el-icon>
          </template>
          新增webhook
        </el-button>
      </div>
    </div>

    <!-- 状态筛选 -->
    <div class="filter-tabs">
      <el-radio-group v-model="filterStatus" @change="handleFilter" class="status-tabs">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button value="enabled">启用</el-radio-button>
        <el-radio-button value="disabled">禁用</el-radio-button>
      </el-radio-group>
      <el-button type="info" class="reset-btn" @click="resetFilters">
        <template #icon>
          <el-icon><Refresh /></el-icon>
        </template>
        重置
      </el-button>
    </div>

    <!-- 客户端卡片网格 -->
    <div class="client-grid" v-loading="loading">
      <div class="grid-container">
        <div
          v-for="client in clientList"
          :key="client.id"
          class="client-card"
          :class="client.enabled ? 'enabled' : 'disabled'"
          @click="handleCardClick(client)"
        >
          <!-- 卡片头部 -->
          <div class="card-header">
            <div class="client-header-left">
              <el-icon :color="client.enabled ? 'success' : 'danger'" class="status-icon">
                <Connection />
              </el-icon>
              <h3 class="client-name">{{ client.name }}</h3>
            </div>
            <div class="card-actions">
              <!-- 启用/禁用开关 -->
              <el-switch
                v-model="client.enabled"
                :active-value="true"
                :inactive-value="false"
                active-text="启用"
                inactive-text="禁用"
                active-color="#409EFF"
                inactive-color="#909399"
                @click.stop
                @change="(value) => toggleClientStatus(client, value)"
                size="small"
                class="status-switch"
              />
              <el-button
                type="danger"
                link
                size="small"
                @click.stop="deleteClient(client)"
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
              <span class="info-value mono">{{ client.id?.substring(0, 8) || '-' }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">消息接收地址</span>
              <span class="info-value url" :title="client.url">
                {{ truncateText(client.url, 30) }}
              </span>
            </div>
            <div class="info-row">
              <span class="info-label">鉴权方式</span>
              <span class="info-value">{{ getAuthType(client.authenticationConfig) }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">接入方式</span>
              <span class="info-value">自定义接口接入</span>
            </div>
            <div class="info-row">
              <span class="info-label">请求方法</span>
              <span class="info-value">
                <el-tag :type="getMethodType(client.method)" size="small">
                  {{ client.method }}
                </el-tag>
              </span>
            </div>
            <div class="info-row">
              <span class="info-label">创建人</span>
              <span class="info-value">{{ client.createdBy || '-' }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">最近更新人</span>
              <span class="info-value">{{ client.updatedBy || '-' }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">最近更新时间</span>
              <span class="info-value">{{ formatDate(client.updatedAt) }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">描述</span>
              <span class="info-value description">{{ client.description || '-' }}</span>
            </div>
          </div>

          <!-- 卡片底部操作 -->
          <div class="card-footer">
            <el-link type="primary" @click.stop="testClient(client)" class="footer-link">
              测试发送
            </el-link>
            <el-link type="primary" @click.stop="viewClientDetail(client)" class="footer-link">
              查看
            </el-link>
            <el-link type="primary" @click.stop="editClient(client)" class="footer-link">
              更新配置
            </el-link>
            <el-link type="primary" @click.stop="viewCallRecords(client)" class="footer-link">
              查看记录
            </el-link>
            <el-link type="primary" @click.stop="copyClientConfig(client)" class="footer-link">
              复制配置
            </el-link>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="clientList.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无Webhook客户端" :image-size="200">
          <el-button type="primary" @click="createNewClient">创建第一个Webhook客户端</el-button>
        </el-empty>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-section" v-if="total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[12, 24, 48, 96]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { WebhookClient } from '@types/app'
import { webhookClientService } from '@services/webhookClient.service'
import { useWebhookClientStore } from '@stores/webhookClient'
import {
  Plus,
  Search,
  Refresh,
  Connection,
  Edit,
  Cpu,
  MoreFilled,
  Clock,
  Upload,
  Delete
} from '@element-plus/icons-vue'

const router = useRouter()
const webhookClientStore = useWebhookClientStore()

// 状态
const clientList = ref<WebhookClient[]>([])
const loading = ref(false)
const searchQuery = ref('')
const filterStatus = ref('')
const currentPage = ref(1)
const pageSize = ref(12) // 卡片布局每页显示12个
const total = ref(0)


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
const formatDate = (dateString: string) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

// 文本截断
const truncateText = (text: string, maxLength: number) => {
  if (!text) return '-'
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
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

// 卡片点击处理
const handleCardClick = (client: WebhookClient) => {
  router.push({ name: 'WebhookClientDetail', params: { id: client.id } })
}

// 查看客户端详情
const viewClientDetail = (client: WebhookClient) => {
  router.push({ name: 'WebhookClientDetail', params: { id: client.id } })
}

// 导入配置（占位函数）
const importConfig = () => {
  ElMessage.info('配置导入功能开发中')
}

// 事件处理
const handleSearch = () => {
  currentPage.value = 1
  fetchClients()
}

const handleFilter = () => {
  currentPage.value = 1
  fetchClients()
}

const resetFilters = () => {
  searchQuery.value = ''
  filterStatus.value = ''
  currentPage.value = 1
  fetchClients()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  fetchClients()
}

const handleCurrentChange = (page: number) => {
  currentPage.value = page
  fetchClients()
}

const handleRowClick = (row: WebhookClient) => {
  router.push({ name: 'WebhookClientDetail', params: { id: row.id } })
}

const editClient = (client: WebhookClient) => {
  router.push({ name: 'WebhookClientEdit', params: { id: client.id } })
}

const testClient = (client: WebhookClient) => {
  router.push({
    name: 'WebhookClientDetail',
    params: { id: client.id },
    query: { test: 'true' }
  })
}

const handleCommand = async (command: string, client: WebhookClient) => {
  switch (command) {
    case 'toggleStatus':
      await toggleClientStatus(client)
      break
    case 'viewRecords':
      viewCallRecords(client)
      break
    case 'copyConfig':
      copyClientConfig(client)
      break
    case 'delete':
      deleteClient(client)
      break
  }
}

// 操作函数
const toggleClientStatus = async (client: WebhookClient, value: boolean) => {
  try {
    // 如果当前状态已经是目标状态，不需要操作
    if (client.enabled === value) return

    console.log(`切换客户端状态: ${client.name} (ID: ${client.id}) 从 ${client.enabled ? '启用' : '禁用'} 到 ${value ? '启用' : '禁用'}`)

    if (value) {
      console.log('调用 enableClient API...')
      const result = await webhookClientStore.enableClient(client.id)
      console.log('enableClient API 响应:', result)
      ElMessage.success(`已启用客户端 ${client.name}`)
    } else {
      console.log('调用 disableClient API...')
      const result = await webhookClientStore.disableClient(client.id)
      console.log('disableClient API 响应:', result)
      ElMessage.success(`已禁用客户端 ${client.name}`)
    }

    console.log('刷新客户端列表...')
    await fetchClients()
    console.log('状态切换完成')
  } catch (error: any) {
    console.error('切换客户端状态失败:', error)
    console.error('错误详情:', error.response || error.message || error)
    ElMessage.error(error.message || '操作失败，请检查控制台日志')
    // 恢复原始状态
    client.enabled = !value
  }
}

const viewCallRecords = (client: WebhookClient) => {
  router.push({
    name: 'WebhookClientDetail',
    params: { id: client.id },
    query: { tab: 'records' }
  })
}

const viewAllCallRecords = () => {
  router.push({ name: 'CallRecords' })
}

const copyClientConfig = async (client: WebhookClient) => {
  try {
    const response = await webhookClientService.duplicateClient(client.id)
    if (response.code === 200) {
      ElMessage.success(`已复制客户端 ${client.name}`)
      await fetchClients()
    } else {
      ElMessage.error(response.message || '复制失败')
    }
  } catch (error) {
    console.error('复制客户端失败:', error)
    ElMessage.error('复制失败')
  }
}

const deleteClient = async (client: WebhookClient) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除客户端 "${client.name}" 吗？此操作不可撤销。`,
      '确认删除',
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }
    )

    await webhookClientStore.deleteClient(client.id)
    ElMessage.success(`客户端 ${client.name} 已删除`)
    await fetchClients()
  } catch (error: any) {
    if (error && error !== 'cancel' && error !== 'close') {
      console.error('删除客户端失败:', error)
      ElMessage.error(error.message || '删除失败')
    }
    // 用户取消删除或其他错误
  }
}

// 创建新客户端
const createNewClient = () => {
  router.push({ name: 'WebhookClientNew' })
}

// 跳转到 Webhook 模拟服务
const goToSimulation = () => {
  router.push({ name: 'WebhookSimulations' })
}


// 获取客户端列表
const fetchClients = async () => {
  loading.value = true
  try {
    // 使用store获取所有客户端（强制刷新）
    const clients = await webhookClientStore.getAllClients(true)

    // 在客户端进行筛选
    let filteredClients = [...clients]

    // 搜索筛选
    if (searchQuery.value.trim()) {
      const query = searchQuery.value.trim().toLowerCase()
      filteredClients = filteredClients.filter(client =>
        client.name.toLowerCase().includes(query) ||
        (client.description && client.description.toLowerCase().includes(query))
      )
    }

    // 状态筛选
    if (filterStatus.value === 'enabled') {
      filteredClients = filteredClients.filter(client => client.enabled)
    } else if (filterStatus.value === 'disabled') {
      filteredClients = filteredClients.filter(client => !client.enabled)
    }

    // 分页处理
    total.value = filteredClients.length
    const startIndex = (currentPage.value - 1) * pageSize.value
    const endIndex = startIndex + pageSize.value
    clientList.value = filteredClients.slice(startIndex, endIndex)

  } catch (error) {
    console.error('获取客户端列表失败:', error)
    ElMessage.error('获取客户端列表失败')
    clientList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchClients()
})
</script>

<style lang="scss" scoped>
.webhook-client-list-view {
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

// Server 模拟入口栏
.simulation-entry-bar {
  margin-bottom: 24px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);

  .entry-content {
    display: flex;
    align-items: center;
    gap: 16px;
    justify-content: space-between;

    @media (max-width: 768px) {
      flex-direction: column;
      align-items: flex-start;
    }
  }

  .entry-icon {
    font-size: 32px;
    flex-shrink: 0;
  }

  .entry-text {
    flex: 1;
    font-size: 16px;
    font-weight: 500;
    color: white;

    @media (max-width: 768px) {
      font-size: 14px;
      margin-bottom: 12px;
    }
  }

  .entry-btn {
    background: white;
    border-color: white;
    color: #667eea;
    font-weight: 600;

    &:hover {
      background: #f3f4f6;
      border-color: #f3f4f6;
      color: #5568d3;
    }

    @media (max-width: 768px) {
      width: 100%;
    }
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
  flex-wrap: wrap;

  .records-btn {
    background: var(--el-bg-color);
    border-color: var(--el-border-color);
    color: var(--el-text-color-primary);

    &:hover {
      background: var(--el-fill-color-light);
      border-color: var(--el-color-primary-light-3);
    }
  }

  .import-btn {
    background: var(--el-bg-color);
    border-color: var(--el-border-color);
    color: var(--el-text-color-primary);

    &:hover {
      background: var(--el-fill-color-light);
      border-color: var(--el-color-primary-light-3);
    }
  }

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

// 客户端卡片网格
.client-grid {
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

// 客户端卡片
.client-card {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-left: 4px solid var(--el-border-color);
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  position: relative;

  // 启用状态卡片
  &.enabled {
    border: 1px solid var(--el-color-primary);
    border-left: 5px solid var(--el-color-primary);
    .card-header {
      background: linear-gradient(90deg, var(--el-color-primary-light-9), var(--el-fill-color-light));
    }
  }

  // 禁用状态卡片
  &.disabled {
    border: 1px solid var(--el-border-color);
    border-left: 5px solid var(--el-border-color);
    opacity: 0.85;
    .card-header {
      background: linear-gradient(90deg, var(--el-fill-color-light), var(--el-fill-color-light));
    }
  }

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 20px;
    border-bottom: 1px solid var(--el-border-color-light);

    .client-header-left {
      display: flex;
      align-items: center;
      gap: 8px;
      flex: 1;
      min-width: 0; // 允许文本截断

      .status-icon {
        font-size: 16px;
        flex-shrink: 0;
      }

      .client-name {
        font-size: 14px;
        font-weight: 600;
        color: var(--el-text-color-primary);
        margin: 0;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        flex: 1;
      }
    }

    .card-actions {
      display: flex;
      align-items: center;
      gap: 12px;

      .status-switch {
        // 开关文本样式调整
        :deep(.el-switch__label) {
          font-size: 10px;
          margin: 0 2px;

          &.is-active {
            color: var(--el-color-primary);
          }
        }
      }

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

      &.description {
        max-height: 40px;
        overflow: hidden;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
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

// 分页
.pagination-section {
  margin-top: 32px;
  padding: 20px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  display: flex;
  justify-content: center;

  :deep(.el-pagination) {
    .btn-prev,
    .btn-next,
    .number {
      background: var(--el-bg-color);
      border: 1px solid var(--el-border-color);
      color: var(--el-text-color-primary);
    }

    .active {
      background: var(--el-color-primary);
      border-color: var(--el-color-primary);
      color: white;
    }

    .el-select .el-input .el-input__wrapper {
      background: var(--el-bg-color);
      border: 1px solid var(--el-border-color);
    }
  }
}

// 响应式调整
@media (max-width: 768px) {
  .webhook-client-list-view {
    padding: 16px;
  }

  .search-actions-bar {
    padding: 16px;
  }

  .search-input-wrapper {
    max-width: 100%;
  }

  .actions-container {
    width: 100%;
    justify-content: stretch;

    .import-btn,
    .add-btn {
      flex: 1;
      min-width: 120px;
    }
  }

  .filter-tabs {
    flex-direction: column;
    align-items: stretch;

    .reset-btn {
      margin-left: 0;
      align-self: flex-end;
    }
  }

  .card-footer {
    justify-content: center;
  }
}
</style>