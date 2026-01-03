<template>
  <div class="webhook-simulation-form">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
      label-position="top"
      @submit.prevent="onSubmit"
      class="form-container"
    >
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="名称" prop="name">
            <el-input
              v-model="formData.name"
              placeholder="请输入Webhook模拟名称"
              size="large"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="路径" prop="path">
            <el-input
              v-model="formData.path"
              placeholder="例如: /my-webhook"
              size="large"
              prefix-icon="Connection"
            >
              <template #prepend>{{ getBaseUrl() }}/webhook-sim</template>
            </el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="请求方法" prop="method">
            <el-select
              v-model="formData.method"
              placeholder="选择请求方法"
              size="large"
              style="width: 100%"
            >
              <el-option label="GET" value="GET" />
              <el-option label="POST" value="POST" />
              <el-option label="PUT" value="PUT" />
              <el-option label="PATCH" value="PATCH" />
              <el-option label="DELETE" value="DELETE" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">

              <el-col :span="12">

                <el-form-item label="响应状态码" prop="responseStatus">

                  <el-input-number

                    v-model="formData.responseStatus"

                    :min="100"

                    :max="599"

                    placeholder="例如: 200"

                    size="large"

                    style="width: 100%"

                  />

                </el-form-item>

              </el-col>

              <el-col :span="12">

                <el-form-item label="超时时间（秒）" prop="timeout">

                  <el-input-number

                    v-model="formData.timeout"

                    :min="0"

                    :max="300"

                    placeholder="例如: 30"

                    size="large"

                    style="width: 100%"

                  />

                  <div class="form-tip">0 表示不限制超时时间</div>

                </el-form-item>

              </el-col>

            </el-row>

      

            <el-row :gutter="20">

              <el-col :span="24">

                <el-form-item label="Content-Type">

                  <el-select

                    v-model="contentType"

                    placeholder="选择内容类型"

                    size="large"

                    style="width: 100%"

                    filterable

                    allow-create

                  >

                    <el-option label="application/json" value="application/json" />

                    <el-option label="text/plain" value="text/plain" />

                    <el-option label="text/html" value="text/html" />

                    <el-option label="application/xml" value="application/xml" />

                    <el-option label="application/x-www-form-urlencoded" value="application/x-www-form-urlencoded" />

                  </el-select>

                </el-form-item>

              </el-col>

            </el-row>

      

            <el-row :gutter="20">

              <el-col :span="24">

                <el-form-item label="额外响应头">

                  <div class="headers-container">

                    <div

                      v-for="(header, index) in extraHeaders"

                      :key="index"

                      class="header-row"

                    >

                      <el-input

                        v-model="header.key"

                        placeholder="响应头名称"

                        size="default"

                        class="header-key"

                      />

                      <el-input

                        v-model="header.value"

                        placeholder="响应头值"

                        size="default"

                        class="header-value"

                      />

                      <el-button

                        type="danger"

                        plain

                        size="default"

                        @click="removeExtraHeader(index)"

                        class="remove-btn"

                      >

                        <el-icon><Delete /></el-icon>

                      </el-button>

                    </div>

      

                    <el-button

                      type="primary"

                      plain

                      size="default"

                      @click="addExtraHeader"

                      class="add-header-btn"

                    >

                      <el-icon><Plus /></el-icon>

                      添加额外响应头

                    </el-button>

                  </div>

                </el-form-item>

              </el-col>

            </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="响应体">
            <el-input
              v-model="formData.responseBody"
              type="textarea"
              :rows="6"
              placeholder="请输入响应体内容，支持JSON、文本等格式"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-button
            type="primary"
            size="large"
            @click="onSubmit"
            :loading="submitting"
            class="submit-btn"
          >
            {{ isEditing ? '更新配置' : '创建配置' }}
          </el-button>
          <el-button
            size="large"
            @click="$emit('cancel')"
            class="cancel-btn"
          >
            取消
          </el-button>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useWebhookSimulationStore } from '@/stores/webhookSimulation'
import type { WebhookSimulationCreateRequest, WebhookSimulationUpdateRequest } from '@/types/webhookSimulation'
import { Plus, Delete } from '@element-plus/icons-vue'

interface HeaderItem {
  key: string
  value: string
}

// Define props
interface Props {
  simulationId?: string | null
}

const props = withDefaults(defineProps<Props>(), {
  simulationId: null
})

// Define emits
interface Emits {
  (e: 'success'): void
  (e: 'cancel'): void
}

const emit = defineEmits<Emits>()

// Check if we're editing or creating
const isEditing = computed(() => !!props.simulationId)

// Form data
const formData = ref<WebhookSimulationCreateRequest | WebhookSimulationUpdateRequest>({
  name: '',
  path: '',
  method: 'POST',
  responseStatus: 200,
  responseBody: '',
  responseHeaders: {},
  timeout: 30
})

// Content-Type (单独管理)
const contentType = ref('application/json')

// Extra response headers (除了 Content-Type 之外的其他响应头)
const extraHeaders = ref<HeaderItem[]>([])

// Form reference
const formRef = ref()

// Validation rules
const formRules = reactive({
  name: [
    { required: true, message: '请输入名称', trigger: 'blur' },
    { min: 1, max: 100, message: '名称长度在1-100个字符之间', trigger: 'blur' }
  ],
  path: [
    { required: true, message: '请输入路径', trigger: 'blur' },
    { pattern: /^\/[\w\-/]+$/, message: '路径格式不正确', trigger: 'blur' }
  ],
  method: [
    { required: true, message: '请选择请求方法', trigger: 'change' }
  ],
  responseStatus: [
    { required: true, message: '请输入响应状态码', trigger: 'blur' },
    { type: 'number', min: 100, max: 599, message: '状态码应在100-599之间', trigger: 'blur' }
  ]
})

// Loading state
const submitting = ref(false)

// Add an extra header
const addExtraHeader = () => {
  extraHeaders.value.push({ key: '', value: '' })
}

// Remove an extra header
const removeExtraHeader = (index: number) => {
  extraHeaders.value.splice(index, 1)
}

// Get base URL
const getBaseUrl = () => {
  // 模拟服务运行在后端，直接使用后端地址
  const backendHost = window.location.hostname === 'localhost' ? 'localhost:8080' : window.location.host
  const protocol = window.location.protocol
  return `${protocol}//${backendHost}`
}

// Initialize form data if editing
const initFormData = async () => {
  if (isEditing.value && props.simulationId) {
    try {
      const store = useWebhookSimulationStore()
      const simulation = await store.fetchSimulationById(props.simulationId)

      if (simulation) {
        // Set form data
        formData.value = {
          name: simulation.name,
          path: simulation.path,
          method: simulation.method,
          responseStatus: simulation.responseStatus,
          responseBody: simulation.responseBody || '',
          timeout: simulation.timeout || 30
        }

        // Convert response headers to form format (separate Content-Type and extra headers)
        convertObjectToHeaders(simulation.responseHeaders)
      } else {
        ElMessage.error('未找到对应的Webhook模拟配置')
      }
    } catch (error) {
      console.error('Failed to load simulation data:', error)
      ElMessage.error('加载配置数据失败')
    }
  }
}

// Convert contentType and extraHeaders to object for submission
const convertHeadersToObject = (): Record<string, string> => {
  const headers: Record<string, string> = {}

  // Add Content-Type if specified
  if (contentType.value && contentType.value.trim()) {
    headers['Content-Type'] = contentType.value.trim()
  }

  // Add extra headers
  extraHeaders.value.forEach(header => {
    if (header.key.trim() && header.value.trim()) {
      headers[header.key.trim()] = header.value.trim()
    }
  })

  return headers
}

// Convert object to contentType and extraHeaders for editing
const convertObjectToHeaders = (headers: Record<string, string> = {}) => {
  // Extract Content-Type
  contentType.value = headers['Content-Type'] || 'application/json'

  // Extract extra headers (excluding Content-Type)
  extraHeaders.value = Object.entries(headers)
    .filter(([key]) => key.toLowerCase() !== 'content-type')
    .map(([key, value]) => ({
      key,
      value
    }))
}

// Submit form
const onSubmit = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // Convert headers to object
    const formWithHeaders = {
      ...formData.value,
      responseHeaders: convertHeadersToObject()
    }

    if (isEditing.value && props.simulationId) {
      // Update existing simulation
      const store = useWebhookSimulationStore()
      const result = await store.updateSimulation(props.simulationId, formWithHeaders as WebhookSimulationUpdateRequest)
      if (result) {
        ElMessage.success('Webhook模拟配置更新成功')
      } else {
        throw new Error('更新失败')
      }
    } else {
      // Create new simulation
      const store = useWebhookSimulationStore()
      const result = await store.createSimulation(formWithHeaders as WebhookSimulationCreateRequest)
      if (result) {
        ElMessage.success('Webhook模拟配置创建成功')
      } else {
        throw new Error('创建失败')
      }
    }

    emit('success')
  } catch (error: any) {
    console.error('Submit error:', error)
    ElMessage.error(error.message || (isEditing.value ? '更新失败' : '创建失败'))
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  initFormData()
})
</script>

<style lang="scss" scoped>
.webhook-simulation-form {
  padding: 20px;

  .form-container {
    max-width: 800px;
    margin: 0 auto;
  }

  .form-tip {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-top: 4px;
  }

  .header-row {
    display: flex;
    gap: 10px;
    margin-bottom: 10px;
    align-items: flex-start;

    .header-key {
      flex: 1;
    }

    .header-value {
      flex: 2;
    }

    .remove-btn {
      flex: 0 0 auto;
    }
  }

  .add-header-btn {
    margin-top: 5px;
  }

  .submit-btn {
    margin-right: 10px;
  }
}
</style>