<template>
  <div class="webhook-simulation-detail-view">
    <!-- 面包屑导航 -->
    <nav class="breadcrumb">
      <span class="breadcrumb-item" @click="router.push({ name: 'Home' })">Home</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item" @click="router.push({ name: 'WebhookClients' })">Project Settings</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item" @click="router.push({ name: 'WebhookClients' })">Webhook List</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item" @click="router.push({ name: 'WebhookSimulations' })">Webhook 模拟</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item active">详情</span>
    </nav>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>

    <!-- 模拟服务信息 -->
    <div v-else-if="simulation" class="simulation-info">
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <h2>{{ simulation.name }}</h2>
            <div class="header-actions">
              <el-button @click="editSimulation" type="primary">
                <el-icon><Edit /></el-icon>
                编辑配置
              </el-button>
              <el-button @click="router.push({ name: 'WebhookSimulations' })">返回列表</el-button>
            </div>
          </div>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="模拟URL">
            <el-link :href="getSimulationUrl()" target="_blank">
              {{ getSimulationUrl() }}
            </el-link>
          </el-descriptions-item>
          <el-descriptions-item label="请求方法">
            <el-tag :type="getMethodType(simulation.method)" size="small">
              {{ simulation.method }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="响应状态码">
            {{ simulation.responseStatus }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDate(simulation.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="响应头" :span="2" v-if="simulation.responseHeaders">
            <div v-for="(value, key) in simulation.responseHeaders" :key="key" class="header-item">
              <strong>{{ key }}:</strong> {{ value }}
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="响应体" :span="2" v-if="simulation.responseBody">
            <pre class="response-body">{{ simulation.responseBody }}</pre>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
    </div>

    <!-- API 调用 -->
    <div v-if="simulation" class="api-section">
      <el-card class="api-card">
        <template #header>
          <div class="card-header">
            <h3>API 调用</h3>
          </div>
        </template>

        <div class="language-selector">
          <el-radio-group v-model="selectedLanguage" size="large">
            <el-radio-button label="curl">cURL</el-radio-button>
            <el-radio-button label="python">Python</el-radio-button>
            <el-radio-button label="react">React</el-radio-button>
            <el-radio-button label="java">Java</el-radio-button>
          </el-radio-group>
          <el-button type="primary" @click="copyApiCode" :icon="DocumentCopy">
            复制代码
          </el-button>
        </div>

        <div class="code-preview">
          <pre><code>{{ getApiCode() }}</code></pre>
        </div>
      </el-card>
    </div>

    <!-- 接收请求记录 -->
    <div v-if="simulation" class="requests-section">
      <el-card class="requests-card">
        <template #header>
          <div class="card-header">
            <h3>接收请求记录 ({{ receivedRequests.length }})</h3>
            <el-button @click="loadRequests" :loading="loadingRequests">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </template>

        <!-- 空状态 -->
        <el-empty v-if="!loadingRequests && receivedRequests.length === 0" description="暂无接收的请求记录" />

        <!-- 请求列表 -->
        <div v-else-if="receivedRequests.length > 0" class="requests-list">
          <div
            v-for="request in receivedRequests"
            :key="request.id"
            class="request-item"
          >
            <div class="request-header">
              <div class="request-meta">
                <el-tag :type="getMethodType(request.requestMethod)" size="small">
                  {{ request.requestMethod }}
                </el-tag>
                <span class="request-time">{{ formatDate(request.receivedAt) }}</span>
              </div>
              <el-tag
                :type="request.responseStatus >= 200 && request.responseStatus < 300 ? 'success' : 'danger'"
                size="small"
              >
                {{ request.responseStatus }}
              </el-tag>
            </div>

            <el-descriptions :column="1" border class="request-details">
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
              <el-descriptions-item label="响应状态码" v-if="request.responseStatus">
                <el-tag :type="request.responseStatus >= 200 && request.responseStatus < 300 ? 'success' : 'danger'" size="small">
                  {{ request.responseStatus }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="响应头" v-if="request.responseHeaders && Object.keys(request.responseHeaders).length > 0">
                <div v-for="(value, key) in request.responseHeaders" :key="key" class="header-item">
                  <strong>{{ key }}:</strong> {{ value }}
                </div>
              </el-descriptions-item>
              <el-descriptions-item label="响应体" v-if="request.responseBody">
                <pre class="request-content">{{ request.responseBody }}</pre>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      :title="editDialogTitle"
      width="80%"
      top="5vh"
      destroy-on-close
    >
      <WebhookSimulationForm
        v-if="editDialogVisible"
        :simulation-id="editingSimulationId"
        @success="handleEditSuccess"
        @cancel="editDialogVisible = false"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh, Edit, DocumentCopy } from '@element-plus/icons-vue'
import type { WebhookSimulation, WebhookSimulationRequest } from '@/types/webhookSimulation'
import { webhookSimulationService } from '@/services/webhookSimulation.service'
import WebhookSimulationForm from '@/components/WebhookSimulationForm.vue'

const router = useRouter()
const route = useRoute()

// 状态
const loading = ref(false)
const loadingRequests = ref(false)
const simulation = ref<WebhookSimulation | null>(null)
const receivedRequests = ref<WebhookSimulationRequest[]>([])

// 编辑相关状态
const editDialogVisible = ref(false)
const editDialogTitle = ref('')
const editingSimulationId = ref<string | null>(null)

// API 相关状态
const selectedLanguage = ref('curl')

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
const formatDate = (date: Date | string | undefined) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN')
}

// 获取模拟URL
const getSimulationUrl = () => {
  if (!simulation.value) return ''
  const backendHost = window.location.hostname === 'localhost' ? 'localhost:8080' : window.location.host
  const protocol = window.location.protocol
  return `${protocol}//${backendHost}/webhook-sim${simulation.value.path}`
}

// 加载模拟服务详情
const loadSimulation = async () => {
  const simulationId = route.params.id as string
  if (!simulationId) {
    ElMessage.error('缺少模拟服务ID')
    router.push({ name: 'WebhookSimulations' })
    return
  }

  loading.value = true
  try {
    const response = await webhookSimulationService.getSimulationById(simulationId)
    if (response.code === 200 && response.data) {
      simulation.value = response.data
      // 加载完成后自动加载请求记录
      loadRequests()
    } else {
      ElMessage.error(response.message || '获取模拟服务详情失败')
      router.push({ name: 'WebhookSimulations' })
    }
  } catch (error: any) {
    console.error('获取模拟服务详情失败:', error)
    ElMessage.error(error.message || '获取模拟服务详情失败')
    router.push({ name: 'WebhookSimulations' })
  } finally {
    loading.value = false
  }
}

// 加载接收的请求记录
const loadRequests = async () => {
  if (!simulation.value) return

  loadingRequests.value = true
  try {
    const response = await webhookSimulationService.getReceivedRequests(simulation.value.id!)
    if (response.code === 200 && response.data) {
      // 按接收时间倒序排列
      receivedRequests.value = response.data
        .map(req => ({
          ...req,
          receivedAt: req.receivedAt ? new Date(req.receivedAt) : undefined
        }))
        .sort((a, b) => {
          const timeA = a.receivedAt ? a.receivedAt.getTime() : 0
          const timeB = b.receivedAt ? b.receivedAt.getTime() : 0
          return timeB - timeA // 倒序
        })
    } else {
      ElMessage.warning(response.message || '获取请求记录失败')
      receivedRequests.value = []
    }
  } catch (error: any) {
    console.error('获取请求记录失败:', error)
    ElMessage.error(error.message || '获取请求记录失败')
    receivedRequests.value = []
  } finally {
    loadingRequests.value = false
  }
}

// 编辑模拟服务
const editSimulation = () => {
  if (!simulation.value) return
  editingSimulationId.value = simulation.value.id || null
  editDialogTitle.value = '编辑 Webhook 模拟配置'
  editDialogVisible.value = true
}

// 编辑成功处理
const handleEditSuccess = () => {
  editDialogVisible.value = false
  ElMessage.success('模拟配置更新成功')
  // 重新加载模拟服务详情
  loadSimulation()
  // 重新加载请求记录
  loadRequests()
}

// API 代码生成
const getApiCode = () => {
  if (!simulation.value) return ''

  const { method, path, responseStatus, responseBody, responseHeaders } = simulation.value
  const url = getSimulationUrl()

  switch (selectedLanguage.value) {
    case 'curl':
      return generateCurlCode(url, method, responseHeaders)
    case 'python':
      return generatePythonCode(url, method)
    case 'react':
      return generateReactCode(url, method)
    case 'java':
      return generateJavaCode(url, method, responseStatus)
    default:
      return ''
  }
}

const generateCurlCode = (url: string, method: string, headers: Record<string, string> | undefined) => {
  let code = `curl -X ${method} "${url}" \\\n`;

  if (headers) {
    Object.entries(headers).forEach(([key, value]) => {
      code += `  -H "${key}: ${value}" \\\n`;
    });
  }

  code = code.slice(0, -2); // 移除最后的换行符
  return code;
}

const generatePythonCode = (url: string, method: string) => {
  let code = `import requests\n\n`;
  code += `url = "${url}"\n`;
  code += `response = requests.${method.toLowerCase()}(url)\n\n`;
  code += `print(f"Status: {response.status_code}")\n`;
  code += `print(f"Response: {response.text}")`;

  return code;
}

const generateReactCode = (url: string, method: string) => {
  let code = `import axios from 'axios'\n\n`;
  code += `const ${method.toLowerCase()}Webhook = async () => {\n`;
  code += `  try {\n`;
  code += `    const response = await axios.${method.toLowerCase()}('${url}')\n`;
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

const generateJavaCode = (url: string, method: string, responseStatus: number) => {
  let code = `import java.io.IOException;\n`;
  code += `import java.net.URI;\n`;
  code += `import java.net.http.HttpClient;\n`;
  code += `import java.net.http.HttpRequest;\n`;
  code += `import java.net.http.HttpResponse;\n`;
  code += `import java.time.Duration;\n\n`;
  code += `public class WebhookClient {\n`;
  code += `    public static void main(String[] args) throws IOException, InterruptedException {\n`;
  code += `        HttpClient client = HttpClient.newHttpClient();\n\n`;
  code += `        HttpRequest request = HttpRequest.newBuilder()\n`;
  code += `                .uri(URI.create("${url}"))\n`;
  code += `                .timeout(Duration.ofSeconds(30))\n`;
  code += `                .${method.toUpperCase()}(HttpRequest.BodyPublishers.ofString(""))\n`;
  code += `                .build();\n\n`;
  code += `        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());\n\n`;
  code += `        System.out.println("Status: " + response.statusCode());\n`;
  code += `        System.out.println("Response: " + response.body());\n`;
  code += `    }\n`;
  code += `}\n`;

  return code;
}

const copyApiCode = async () => {
  try {
    await navigator.clipboard.writeText(getApiCode())
    ElMessage.success('代码已复制到剪贴板')
  } catch (error) {
    ElMessage.error('复制失败')
  }
}

onMounted(() => {
  loadSimulation()
})
</script>

<style lang="scss" scoped>
.webhook-simulation-detail-view {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
  min-height: calc(100vh - 64px);
}

// 面包屑导航
.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 24px;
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

// 加载状态
.loading-container {
  padding: 40px;
}

// 卡片样式
.info-card,
.api-card,
.requests-card {
  margin-bottom: 24px;

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;

    h2, h3 {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
    }

    .header-actions {
      display: flex;
      gap: 12px;
    }
  }
}

// 响应体
.response-body {
  background: var(--el-fill-color-light);
  padding: 12px;
  border-radius: 4px;
  font-family: 'Monaco', 'Consolas', monospace;
  font-size: 12px;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 300px;
  overflow-y: auto;
  margin: 0;
}

// 请求列表
.requests-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.request-item {
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  overflow: hidden;
  background: var(--el-bg-color);

  .request-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    background: var(--el-fill-color-light);
    border-bottom: 1px solid var(--el-border-color);

    .request-meta {
      display: flex;
      align-items: center;
      gap: 12px;

      .request-time {
        color: var(--el-text-color-secondary);
        font-size: 13px;
      }
    }
  }

  .request-details {
    padding: 16px;

    .header-item {
      margin: 4px 0;
      font-family: 'Monaco', 'Consolas', monospace;
      font-size: 12px;
    }

    .request-content {
      background: var(--el-fill-color-light);
      padding: 12px;
      border-radius: 4px;
      font-family: 'Monaco', 'Consolas', monospace;
      font-size: 12px;
      white-space: pre-wrap;
      word-break: break-all;
      max-height: 300px;
      overflow-y: auto;
      margin: 0;
    }
  }
}

// 响应式调整
@media (max-width: 768px) {
  .webhook-simulation-detail-view {
    padding: 16px;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .request-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}

// API 调用
.api-section {
  .api-card {
    .language-selector {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 16px;
      padding: 16px;
      background: var(--el-fill-color-light);
      border-radius: 8px;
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
}
</style>