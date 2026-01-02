<template>
  <div class="webhook-client-form">
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      label-position="top"
      status-icon
      @submit.prevent="submitForm"
    >
      <el-tabs v-model="activeTab" class="form-tabs">
        <!-- 基础配置 -->
        <el-tab-pane label="基础配置" name="basic">
          <div class="tab-content">
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="客户端名称" prop="name">
                  <el-input
                    v-model="form.name"
                    placeholder="请输入客户端名称"
                    clearable
                  />
                  <div class="form-help">
                    用于标识 Webhook 客户端的名称，支持中文
                  </div>
                </el-form-item>
              </el-col>

              <el-col :span="12">
                <el-form-item label="启用状态" prop="enabled">
                  <el-switch
                    v-model="form.enabled"
                    active-text="启用"
                    inactive-text="禁用"
                  />
                  <div class="form-help">
                    启用后该客户端可以正常调用
                  </div>
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="3"
                placeholder="请输入客户端功能描述"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>

            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="请求方法" prop="method">
                  <el-select
                    v-model="form.method"
                    placeholder="请选择请求方法"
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

              <el-col :span="12">
                <el-form-item label="超时时间" prop="timeout">
                  <el-input-number
                    v-model="form.timeout"
                    :min="1000"
                    :max="60000"
                    :step="1000"
                    style="width: 100%"
                  >
                    <template #append>毫秒</template>
                  </el-input-number>
                  <div class="form-help">
                    请求超时时间，超过此时间将自动取消请求
                  </div>
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="目标 URL" prop="url">
              <el-input
                v-model="form.url"
                placeholder="请输入目标 URL，支持变量替换 &#123;&#123;variable&#125;&#125;"
                clearable
              >
                <template #prepend>
                  {{ form.method || 'HTTP' }}
                </template>
              </el-input>
              <div class="form-help">
                支持变量替换，如：<span v-pre>{{context.userId}}</span>、<span v-pre>{{timestamp}}</span> 等
              </div>
            </el-form-item>

            <el-form-item label="启用重试" prop="enableRetry">
              <el-switch v-model="form.enableRetry" />
              <div class="form-help">
                启用失败自动重试机制
              </div>
            </el-form-item>

            <div v-if="form.enableRetry" class="retry-config">
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item label="最大重试次数" prop="maxRetryCount">
                    <el-input-number
                      v-model="form.maxRetryCount"
                      :min="1"
                      :max="10"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="重试间隔" prop="retryInterval">
                    <el-input-number
                      v-model="form.retryInterval"
                      :min="1000"
                      :max="30000"
                      :step="1000"
                      style="width: 100%"
                    >
                      <template #append>毫秒</template>
                    </el-input-number>
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
          </div>
        </el-tab-pane>

        <!-- 请求配置 -->
        <el-tab-pane label="请求配置" name="request">
          <div class="tab-content">
            <div class="section-title">请求头配置</div>
            <el-form-item label="请求头">
              <div class="headers-editor">
                <div class="header-list">
                  <div
                    v-for="(header, index) in form.headers"
                    :key="index"
                    class="header-item"
                  >
                    <el-input
                      v-model="header.key"
                      placeholder="Header 名称"
                      style="width: 200px"
                    />
                    <el-input
                      v-model="header.value"
                      placeholder="Header 值"
                      style="flex: 1"
                    />
                    <el-button
                      type="danger"
                      link
                      @click="removeHeader(index)"
                    >
                      删除
                    </el-button>
                  </div>
                </div>
                <el-button
                  type="primary"
                  link
                  @click="addHeader"
                >
                  + 添加请求头
                </el-button>
              </div>
            </el-form-item>

            <div class="section-title">请求体配置</div>
            <el-form-item label="内容类型" prop="contentType">
              <el-select
                v-model="form.contentType"
                placeholder="请选择内容类型"
                style="width: 200px"
              >
                <el-option label="application/json" value="application/json" />
                <el-option label="application/x-www-form-urlencoded" value="application/x-www-form-urlencoded" />
                <el-option label="multipart/form-data" value="multipart/form-data" />
                <el-option label="text/plain" value="text/plain" />
                <el-option label="application/xml" value="application/xml" />
              </el-select>
            </el-form-item>

            <el-form-item label="请求体" prop="body">
              <div class="body-editor">
                <el-input
                  v-model="form.body"
                  type="textarea"
                  :rows="8"
                  placeholder="请输入请求体内容，支持 JSON、XML 等格式，支持变量替换"
                  resize="vertical"
                />
                <div class="editor-toolbar">
                  <el-button-group size="small">
                    <el-button @click="formatJson">
                      <template #icon>
                        <el-icon><DataLine /></el-icon>
                      </template>
                      格式化 JSON
                    </el-button>
                    <el-button @click="clearBody">
                      <template #icon>
                        <el-icon><Delete /></el-icon>
                      </template>
                      清空
                    </el-button>
                  </el-button-group>
                  <div class="variable-hint">
                    支持变量替换，如：<span v-pre>{{context.data}}</span>
                  </div>
                </div>
              </div>
            </el-form-item>

            <div class="section-title">查询参数</div>
            <el-form-item label="URL 参数">
              <div class="params-editor">
                <div class="params-list">
                  <div
                    v-for="(param, index) in form.params"
                    :key="index"
                    class="param-item"
                  >
                    <el-input
                      v-model="param.key"
                      placeholder="参数名"
                      style="width: 200px"
                    />
                    <el-input
                      v-model="param.value"
                      placeholder="参数值"
                      style="flex: 1"
                    />
                    <el-button
                      type="danger"
                      link
                      @click="removeParam(index)"
                    >
                      删除
                    </el-button>
                  </div>
                </div>
                <el-button
                  type="primary"
                  link
                  @click="addParam"
                >
                  + 添加查询参数
                </el-button>
              </div>
            </el-form-item>
          </div>
        </el-tab-pane>

        <!-- 响应解析 -->
        <el-tab-pane label="响应解析" name="response">
          <div class="tab-content">
            <div class="section-title">解析规则配置</div>
            <el-form-item label="启用解析" prop="enableParsing">
              <el-switch v-model="form.enableParsing" />
              <div class="form-help">
                启用后会自动解析响应数据，提取指定字段
              </div>
            </el-form-item>

            <div v-if="form.enableParsing" class="parsing-config">
              <div class="parsing-rules">
                <div class="rules-header">
                  <div class="rule-field">字段路径 (JSON Path)</div>
                  <div class="rule-name">字段名称</div>
                  <div class="rule-type">数据类型</div>
                  <div class="rule-default">默认值</div>
                  <div class="rule-actions">操作</div>
                </div>

                <div
                  v-for="(rule, index) in form.parsingRules"
                  :key="index"
                  class="rule-item"
                >
                  <el-input
                    v-model="rule.path"
                    placeholder="$.data.result"
                    class="rule-field"
                  />
                  <el-input
                    v-model="rule.name"
                    placeholder="result"
                    class="rule-name"
                  />
                  <el-select
                    v-model="rule.type"
                    placeholder="类型"
                    class="rule-type"
                  >
                    <el-option label="字符串" value="string" />
                    <el-option label="数字" value="number" />
                    <el-option label="布尔值" value="boolean" />
                    <el-option label="对象" value="object" />
                    <el-option label="数组" value="array" />
                  </el-select>
                  <el-input
                    v-model="rule.defaultValue"
                    placeholder="默认值"
                    class="rule-default"
                  />
                  <div class="rule-actions">
                    <el-button
                      type="danger"
                      link
                      @click="removeRule(index)"
                    >
                      删除
                    </el-button>
                  </div>
                </div>

                <el-button
                  type="primary"
                  link
                  @click="addRule"
                  class="add-rule-btn"
                >
                  + 添加解析规则
                </el-button>
              </div>

              <div class="parsing-help">
                <div class="help-title">JSON Path 语法示例：</div>
                <ul class="help-list">
                  <li><code>$.data</code> - 获取根节点的 data 字段</li>
                  <li><code>$['data']['items']</code> - 获取 data.items 数组</li>
                  <li><code>$.items[0].name</code> - 获取 items 数组第一个元素的 name 字段</li>
                  <li><code>$.items[*].id</code> - 获取 items 数组中所有元素的 id 字段</li>
                  <li><code>$.items[?(@.price > 100)]</code> - 过滤 price 大于 100 的 items</li>
                </ul>
              </div>
            </div>

            <div class="section-title">异步回调配置</div>
            <el-form-item label="启用异步回调" prop="enableAsync">
              <el-switch v-model="form.enableAsync" />
              <div class="form-help">
                启用后会在调用后接收异步回调结果
              </div>
            </el-form-item>

            <div v-if="form.enableAsync" class="async-config">
              <el-form-item label="回调 URL" prop="callbackUrl">
                <el-input
                  v-model="form.callbackUrl"
                  placeholder="请输入回调 URL"
                  clearable
                />
                <div class="form-help">
                  异步调用完成后回调的 URL 地址
                </div>
              </el-form-item>

              <el-form-item label="回调超时" prop="callbackTimeout">
                <el-input-number
                  v-model="form.callbackTimeout"
                  :min="1000"
                  :max="300000"
                  :step="1000"
                  style="width: 200px"
                >
                  <template #append>毫秒</template>
                </el-input-number>
              </el-form-item>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>

      <!-- 表单操作 -->
      <div class="form-actions">
        <el-button type="primary" :loading="submitting" @click="submitForm">
          保存配置
        </el-button>
        <el-button @click="cancelForm">
          取消
        </el-button>
        <el-button v-if="props.clientId" type="danger" @click="deleteForm">
          删除
        </el-button>
      </div>
    </el-form>

    <!-- 预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      title="配置预览"
      width="60%"
      top="5vh"
    >
      <div class="preview-content">
        <pre>{{ JSON.stringify(form, null, 2) }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { DataLine, Delete } from '@element-plus/icons-vue'
import { webhookClientService } from '@/services/webhookClient.service'

interface Props {
  clientId?: string
}

const props = defineProps<Props>()
const emit = defineEmits<{
  success: []
  cancel: []
}>()

// 表单引用
const formRef = ref<FormInstance>()

// 表单状态
const activeTab = ref('basic')
const submitting = ref(false)
const previewVisible = ref(false)

// 表单数据
const form = reactive({
  // 基础配置
  name: '',
  description: '',
  enabled: true,
  method: 'POST',
  url: '',
  timeout: 30000,
  enableRetry: false,
  maxRetryCount: 3,
  retryInterval: 5000,

  // 请求配置
  headers: [{ key: 'Content-Type', value: 'application/json' }],
  contentType: 'application/json',
  body: '{}',
  params: [] as Array<{ key: string; value: string }>,

  // 响应解析
  enableParsing: false,
  parsingRules: [] as Array<{
    path: string
    name: string
    type: string
    defaultValue: string
  }>,
  enableAsync: false,
  callbackUrl: '',
  callbackTimeout: 30000
})

// 表单验证规则
const rules: FormRules = {
  name: [
    { required: true, message: '请输入客户端名称', trigger: 'blur' },
    { min: 2, max: 50, message: '名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  method: [
    { required: true, message: '请选择请求方法', trigger: 'change' }
  ],
  url: [
    { required: true, message: '请输入目标 URL', trigger: 'blur' },
    { pattern: /^https?:\/\//, message: '请输入合法的 URL 地址', trigger: 'blur' }
  ],
  timeout: [
    { required: true, message: '请输入超时时间', trigger: 'blur' }
  ]
}

// 请求头操作
const addHeader = () => {
  form.headers.push({ key: '', value: '' })
}

const removeHeader = (index: number) => {
  form.headers.splice(index, 1)
}

// 查询参数操作
const addParam = () => {
  form.params.push({ key: '', value: '' })
}

const removeParam = (index: number) => {
  form.params.splice(index, 1)
}

// 解析规则操作
const addRule = () => {
  form.parsingRules.push({
    path: '',
    name: '',
    type: 'string',
    defaultValue: ''
  })
}

const removeRule = (index: number) => {
  form.parsingRules.splice(index, 1)
}

// 编辑器工具
const formatJson = () => {
  try {
    const parsed = JSON.parse(form.body)
    form.body = JSON.stringify(parsed, null, 2)
  } catch (error) {
    ElMessage.error('JSON 格式错误，无法格式化')
  }
}

const clearBody = () => {
  form.body = ''
}

// 表单提交
const submitForm = async () => {
  console.log('submitForm called, clientId:', props.clientId)
  console.log('Before validation, form.url:', form.url)
  console.log('Before validation, formRef.value?.model.url:', formRef.value?.model?.url)
  if (!formRef.value) return

  try {
    // 先单独验证 URL 字段，看看具体的验证错误
    console.log('Validating form...')
    try {
      await formRef.value.validateField('url')
      console.log('URL field validation passed')
    } catch (urlError: any) {
      console.error('URL field validation failed:', urlError)
    }

    await formRef.value.validate()
    console.log('Form validation passed')
    console.log('After validation, form.url:', form.url)
    console.log('After validation, formRef.value?.model.url:', formRef.value?.model?.url)
    submitting.value = true

    // 准备请求数据，将空数组转换为null以符合接口要求
    const requestData = {
      name: form.name,
      description: form.description || null,
      method: form.method,
      url: form.url,
      enabled: form.enabled,
      timeout: form.timeout,
      enableRetry: form.enableRetry,
      maxRetryCount: form.maxRetryCount,
      retryInterval: form.retryInterval,
      contentType: form.contentType,
      headers: form.headers.length > 0 ? form.headers : null,
      body: form.body || null,
      params: form.params.length > 0 ? form.params : null,
      enableParsing: form.enableParsing,
      parsingRules: form.enableParsing && form.parsingRules.length > 0 ? form.parsingRules : null,
      enableAsync: form.enableAsync,
      callbackUrl: form.enableAsync && form.callbackUrl ? form.callbackUrl : null,
      callbackTimeout: form.enableAsync && form.callbackTimeout ? form.callbackTimeout : null
    }

    console.log('Making API call, requestData:', JSON.stringify(requestData, null, 2))
    let response
    if (props.clientId) {
      // 更新现有客户端
      console.log('Updating existing client:', props.clientId)
      response = await webhookClientService.updateClient(props.clientId, requestData)
    } else {
      // 创建新客户端
      console.log('Creating new client')
      response = await webhookClientService.createClient(requestData)
    }
    console.log('API response:', response)

    if (response.code === 200) {
      ElMessage.success(props.clientId ? '配置更新成功' : '配置创建成功')
      emit('success')
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error: any) {
    console.error('表单提交失败:', error)
    console.error('Error details:', JSON.stringify(error, null, 2))
    console.error('Current form.url:', form.url)
    if (error.url) {
      console.error('URL validation errors:', error.url)
    }
    ElMessage.error(error.message || '网络错误，请稍后重试')
  } finally {
    submitting.value = false
  }
}

const cancelForm = () => {
  emit('cancel')
}

const deleteForm = async () => {
  if (!props.clientId) return

  try {
    await ElMessageBox.confirm(
      '确定要删除该 Webhook 客户端吗？此操作不可撤销。',
      '确认删除',
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }
    )

    const response = await webhookClientService.deleteClient(props.clientId)
    if (response.code === 200) {
      ElMessage.success('客户端已删除')
      emit('success')
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error: any) {
    // 用户取消删除或网络错误
    if (error !== 'cancel' && error !== 'close') {
      console.error('删除客户端失败:', error)
      ElMessage.error(error.message || '网络错误，请稍后重试')
    }
  }
}

// 初始化数据
const fetchClientData = async () => {
  if (!props.clientId) return

  try {
    const response = await webhookClientService.getClientById(props.clientId)
    if (response.code === 200 && response.data) {
      const clientData = response.data
      // 映射后端数据到表单结构
      Object.assign(form, {
        name: clientData.name,
        description: clientData.description || '',
        enabled: clientData.enabled,
        method: clientData.method,
        url: clientData.url,
        timeout: clientData.timeout,
        enableRetry: clientData.enableRetry,
        maxRetryCount: clientData.maxRetryCount,
        retryInterval: clientData.retryInterval,
        headers: clientData.headers || [{ key: 'Content-Type', value: 'application/json' }],
        contentType: clientData.contentType,
        body: clientData.body || '{}',
        params: clientData.params || [],
        enableParsing: clientData.enableParsing,
        parsingRules: clientData.parsingRules || [],
        enableAsync: clientData.enableAsync,
        callbackUrl: clientData.callbackUrl || '',
        callbackTimeout: clientData.callbackTimeout || 30000
      })

      // 清除表单验证状态
      if (formRef.value) {
        // 延迟清除，确保DOM已更新
        setTimeout(() => {
          formRef.value?.clearValidate()
          console.log('Form validation cleared after fetching data')
        }, 100)
      }
    } else {
      ElMessage.error(response.message || '获取客户端数据失败')
    }
  } catch (error: any) {
    console.error('获取客户端数据失败:', error)
    ElMessage.error(error.message || '网络错误，请稍后重试')
  }
}

onMounted(() => {
  fetchClientData()
})
</script>

<style lang="scss" scoped>
.webhook-client-form {
  .form-tabs {
    margin-bottom: 24px;
  }

  .tab-content {
    padding: 16px 0;
  }

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin-bottom: 16px;
    padding-bottom: 8px;
    border-bottom: 1px solid var(--el-border-color-light);
  }

  .form-help {
    font-size: 12px;
    color: var(--el-text-color-placeholder);
    margin-top: 4px;
  }

  // 请求头编辑器
  .headers-editor,
  .params-editor {
    .header-list,
    .params-list {
      margin-bottom: 12px;
    }

    .header-item,
    .param-item {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
    }
  }

  // 请求体编辑器
  .body-editor {
    .editor-toolbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-top: 8px;

      .variable-hint {
        font-size: 12px;
        color: var(--el-text-color-placeholder);
      }
    }
  }

  // 解析规则配置
  .parsing-rules {
    .rules-header {
      display: grid;
      grid-template-columns: 2fr 1fr 1fr 1fr 80px;
      gap: 8px;
      padding: 8px;
      background: var(--el-fill-color-light);
      border-radius: 4px;
      font-size: 12px;
      font-weight: 500;
      color: var(--el-text-color-secondary);
      margin-bottom: 8px;
    }

    .rule-item {
      display: grid;
      grid-template-columns: 2fr 1fr 1fr 1fr 80px;
      gap: 8px;
      padding: 8px;
      margin-bottom: 8px;
      align-items: center;
      background: var(--el-fill-color-lighter);
      border-radius: 4px;
    }

    .add-rule-btn {
      margin-top: 12px;
    }
  }

  .parsing-help {
    margin-top: 24px;
    padding: 16px;
    background: var(--el-fill-color-light);
    border-radius: 8px;

    .help-title {
      font-size: 14px;
      font-weight: 500;
      margin-bottom: 8px;
    }

    .help-list {
      margin: 0;
      padding-left: 20px;

      li {
        margin-bottom: 4px;
        font-size: 12px;

        code {
          background: var(--el-fill-color);
          padding: 2px 6px;
          border-radius: 4px;
          font-family: 'Monaco', 'Consolas', monospace;
        }
      }
    }
  }

  // 表单操作
  .form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding-top: 24px;
    border-top: 1px solid var(--el-border-color-light);
    margin-top: 24px;
  }

  // 预览内容
  .preview-content {
    pre {
      margin: 0;
      padding: 16px;
      background: var(--el-fill-color-light);
      border-radius: 8px;
      max-height: 400px;
      overflow: auto;
      font-family: 'Monaco', 'Consolas', monospace;
      font-size: 12px;
    }
  }
}

@media (max-width: 768px) {
  .webhook-client-form {
    .rules-header,
    .rule-item {
      grid-template-columns: 1fr;
      gap: 4px;
    }

    .header-item,
    .param-item {
      flex-direction: column;
      align-items: stretch;
    }
  }
}
</style>