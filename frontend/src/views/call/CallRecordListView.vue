<template>
  <div class="call-record-list-view">
    <!-- 面包屑导航 -->
    <nav class="breadcrumb">
      <span class="breadcrumb-item" @click="goToList">Home</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item" @click="goToList">Project Settings</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item active">调用记录</span>
    </nav>

    <!-- 页面标题和操作 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">调用记录</h1>
        <p class="page-subtitle" v-if="props.clientId">查看当前客户端的调用记录、响应数据和状态</p>
        <p class="page-subtitle" v-else>查看所有 Webhook 调用的执行记录、响应数据和状态</p>
      </div>
      <div class="header-actions">
        <el-button @click="refreshData" :loading="loading">
          <template #icon>
            <el-icon><Refresh /></el-icon>
          </template>
          刷新
        </el-button>
        <el-button @click="exportData">
          <template #icon>
            <el-icon><Download /></el-icon>
          </template>
          导出
        </el-button>
      </div>
    </div>

    <!-- 筛选和搜索 -->
    <div class="filter-section">
      <el-form :model="filterForm" class="filter-form">
        <el-row :gutter="24">
          <el-col :span="6" v-if="!props.clientId">
            <el-form-item label="客户端" label-width="80px">
              <el-select
                v-model="filterForm.clientId"
                placeholder="全部客户端"
                clearable
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="client in clientOptions"
                  :key="client.id"
                  :label="client.name"
                  :value="client.id"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="props.clientId ? 8 : 6">
            <el-form-item label="状态" label-width="80px">
              <el-select
                v-model="filterForm.status"
                placeholder="全部状态"
                clearable
                style="width: 100%"
              >
                <el-option label="成功" value="success" />
                <el-option label="失败" value="failure" />
                <el-option label="进行中" value="pending" />
                <el-option label="超时" value="timeout" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="props.clientId ? 12 : 8">
            <el-form-item label="时间范围" label-width="80px">
              <el-date-picker
                v-model="filterForm.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>

          <el-col :span="4">
            <el-form-item label-width="0">
              <el-button type="primary" @click="handleFilter" style="width: 100%">
                筛选
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="搜索" label-width="80px">
              <el-input
                v-model="filterForm.search"
                placeholder="搜索请求ID、URL或响应数据"
                clearable
                @change="handleSearch"
                style="width: 100%"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label-width="0">
              <el-button @click="resetFilters" style="width: 100%">
                重置筛选
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <!-- 调用记录表格 -->
    <div class="table-section">
      <el-table
        :data="recordList"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column prop="id" label="ID" width="80" fixed="left">
          <template #default="{ row }">
            <div class="record-id">{{ formatId(row.id) }}</div>
          </template>
        </el-table-column>

        <el-table-column prop="clientName" label="客户端" width="180">
          <template #default="{ row }">
            <div class="client-cell">
              <el-icon :color="row.clientEnabled ? 'success' : 'danger'">
                <Connection />
              </el-icon>
              <span class="client-name">{{ row.clientName }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="method" label="方法" width="90">
          <template #default="{ row }">
            <el-tag :type="getMethodType(row.method)">
              {{ row.method }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="url" label="URL" min-width="250" show-overflow-tooltip />

        <el-table-column prop="status" label="状态" width="100" fixed="right">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="statusCode" label="状态码" width="100">
          <template #default="{ row }">
            <span :class="getStatusCodeClass(row.statusCode)">
              {{ row.statusCode || '--' }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="duration" label="耗时" width="100">
          <template #default="{ row }">
            {{ row.duration ? `${row.duration}ms` : '--' }}
          </template>
        </el-table-column>

        <el-table-column prop="createdAt" label="调用时间" width="180">
          <template #default="{ row }">
            <div class="timestamp">
              <div class="date">{{ formatDate(row.createdAt) }}</div>
              <div class="time">{{ formatTime(row.createdAt) }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="updatedAt" label="完成时间" width="180">
          <template #default="{ row }">
            <div class="timestamp">
              <div class="date">{{ formatDate(row.updatedAt) }}</div>
              <div class="time">{{ formatTime(row.updatedAt) }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click.stop="viewDetails(row)"
            >
              详情
            </el-button>
            <el-button
              type="primary"
              link
              size="small"
              @click.stop="retryCall(row)"
              v-if="row.status === 'failure' || row.status === 'timeout'"
            >
              重试
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-section">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="调用记录详情"
      width="90%"
      top="5vh"
      destroy-on-close
    >
      <CallRecordDetail
        v-if="detailDialogVisible"
        :record-id="selectedRecordId"
        @close="detailDialogVisible = false"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import CallRecordDetail from './CallRecordDetailView.vue'
import { callRecordService } from '@services/call-record.service'
import { webhookClientService } from '@services/webhookClient.service'
import {
  Refresh,
  Download,
  Search,
  Connection
} from '@element-plus/icons-vue'

interface ClientOption {
  id: string
  name: string
}

interface CallRecord {
  id: string
  clientId: string
  clientName: string
  clientEnabled: boolean
  method: string
  url: string
  status: 'success' | 'failure' | 'pending' | 'timeout'
  statusCode: number | null
  duration: number | null
  requestBody: any
  responseBody: any
  parsedData: any
  errorMessage: string | null
  createdAt: string
  updatedAt: string
}

const router = useRouter()

// Props
const props = defineProps<{
  clientId?: string
}>()

// 状态
const recordList = ref<CallRecord[]>([])
const clientOptions = ref<ClientOption[]>([])
const loading = ref(false)

// 筛选表单
const filterForm = ref({
  clientId: '',
  status: '',
  dateRange: [] as string[],
  search: ''
})

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框
const detailDialogVisible = ref(false)
const selectedRecordId = ref<string | null>(null)

// 格式化函数
const formatId = (id: string) => {
  if (!id) return '--'
  return id.substring(0, 8)
}

const formatDate = (dateString: string) => {
  if (!dateString) return '--'
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

const formatTime = (dateString: string) => {
  if (!dateString) return '--'
  const date = new Date(dateString)
  // 格式化为 HH:mm:ss.SSS，包含毫秒
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  const milliseconds = String(date.getMilliseconds()).padStart(3, '0')
  return `${hours}:${minutes}:${seconds}.${milliseconds}`
}

// 获取类型样式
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

const getStatusCodeClass = (statusCode: number | null) => {
  if (!statusCode) return ''
  if (statusCode >= 200 && statusCode < 300) return 'status-code-success'
  if (statusCode >= 400 && statusCode < 500) return 'status-code-client-error'
  if (statusCode >= 500) return 'status-code-server-error'
  return ''
}

// 事件处理
const handleFilter = () => {
  currentPage.value = 1
  fetchRecords()
}

const handleSearch = () => {
  currentPage.value = 1
  fetchRecords()
}

const resetFilters = () => {
  filterForm.value = {
    clientId: props.clientId || '', // 如果从客户端详情页面进入，保留客户端ID
    status: '',
    dateRange: [],
    search: ''
  }
  currentPage.value = 1
  fetchRecords()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  fetchRecords()
}

const handleCurrentChange = (page: number) => {
  currentPage.value = page
  fetchRecords()
}

const handleRowClick = (row: CallRecord) => {
  viewDetails(row)
}

const viewDetails = (record: CallRecord) => {
  selectedRecordId.value = record.id
  detailDialogVisible.value = true
}

const retryCall = async (record: CallRecord) => {
  try {
    // TODO: 调用 API 重试
    ElMessage.info('重试功能开发中')
  } catch (error) {
    ElMessage.error('重试失败')
  }
}

const refreshData = () => {
  fetchRecords()
}

const exportData = () => {
  // TODO: 实现导出功能
  ElMessage.info('导出功能开发中')
}

// 面包屑导航
const goToList = () => {
  router.push({ name: 'WebhookClients' })
}

// 数据获取
const fetchClients = async () => {
  try {
    const response = await webhookClientService.getAllClients()
    if (response.code === 200) {
      clientOptions.value = response.data.map(client => ({
        id: client.id,
        name: client.name
      }))
    } else {
      console.error('获取客户端列表失败:', response.message)
    }
  } catch (error) {
    console.error('获取客户端列表失败:', error)
  }
}

const fetchRecords = async () => {
  console.log('fetchRecords called with props.clientId:', props.clientId, 'filterForm.clientId:', filterForm.value.clientId)
  loading.value = true
  try {
    // 准备筛选参数
    const params: any = {
      page: currentPage.value - 1, // 后端页码从0开始
      size: pageSize.value,
      sort: 'createdAt',
      order: 'desc'
    }

    // 应用筛选条件
    // 优先使用props.clientId（如果从客户端详情页面进入）
    if (props.clientId) {
      params.clientId = props.clientId
      // 同时更新筛选表单中的客户端ID，使筛选器显示正确
      filterForm.value.clientId = props.clientId
    } else if (filterForm.value.clientId) {
      params.clientId = filterForm.value.clientId
    }

    if (filterForm.value.status) {
      params.status = filterForm.value.status
    }

    // 处理时间范围筛选
    if (filterForm.value.dateRange && filterForm.value.dateRange.length === 2) {
      params.startTime = `${filterForm.value.dateRange[0]}T00:00:00Z`
      params.endTime = `${filterForm.value.dateRange[1]}T23:59:59Z`
    }

    // 处理搜索条件
    if (filterForm.value.search.trim()) {
      // 搜索功能需要通过其他API实现，这里先忽略搜索或使用其他方式
      // 目前仅记录搜索条件，实际搜索需要后端支持
      console.log('搜索条件:', filterForm.value.search)
    }

    console.log('获取调用记录参数:', params)
    const response = await callRecordService.getCallRecordsByPage(params)

    if (response.code === 200) {
      const pageData = response.data
      console.log('调用记录响应数据:', pageData)

      // 将后端返回的数据映射到前端界面所需格式
      recordList.value = pageData.content.map(record => ({
        id: record.id,
        clientId: record.clientId,
        clientName: record.clientName || '未知客户端',
        clientEnabled: record.clientEnabled || true,
        method: record.method,
        url: record.url,
        status: record.status as 'success' | 'failure' | 'pending' | 'timeout',
        statusCode: record.statusCode,
        duration: record.duration,
        requestBody: record.requestBody,
        responseBody: record.responseBody,
        parsedData: record.parsedData,
        errorMessage: record.errorMessage,
        createdAt: record.createdAt,
        updatedAt: record.updatedAt
      }))
      total.value = pageData.totalElements
      console.log('处理后记录列表:', recordList.value)
    } else {
      ElMessage.error(response.message || '获取调用记录失败')
      // 如果API调用失败，显示空列表
      recordList.value = []
      total.value = 0
    }
  } catch (error) {
    ElMessage.error('获取调用记录失败')
    console.error('获取调用记录失败:', error)
    // 发生异常时显示空列表
    recordList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchClients()
  fetchRecords()

  // 检查查询参数
  const query = router.currentRoute.value.query
  if (query.clientId) {
    filterForm.value.clientId = query.clientId as string
    handleFilter()
  }
})
</script>

<style lang="scss" scoped>
.call-record-list-view {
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
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding: 24px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
}

.header-content {
  flex: 1;
}

.page-title {
  font-size: 28px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 8px;
}

.page-subtitle {
  font-size: 14px;
  color: var(--el-text-color-regular);
  margin: 0;
}

.filter-section {
  background: var(--el-fill-color-light);
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.filter-form {
  .el-row {
    margin-bottom: 16px;

    &:last-child {
      margin-bottom: 0;
    }
  }
}

.table-section {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  overflow: hidden;
}

.record-id {
  font-family: 'Monaco', 'Consolas', monospace;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.client-cell {
  display: flex;
  align-items: center;
  gap: 8px;

  .client-name {
    font-weight: 500;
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

.timestamp {
  .date {
    font-size: 14px;
    color: var(--el-text-color-primary);
  }

  .time {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }
}

.pagination-section {
  padding: 20px;
  display: flex;
  justify-content: center;
  border-top: 1px solid var(--el-border-color-light);
}

@media (max-width: 768px) {
  .call-record-list-view {
    padding: 16px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .filter-form {
    .el-row {
      flex-direction: column;

      .el-col {
        width: 100%;
        margin-bottom: 12px;

        &:last-child {
          margin-bottom: 0;
        }
      }
    }
  }
}
</style>