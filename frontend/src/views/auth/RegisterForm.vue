<template>
  <div class="register-form">
    <el-form
      ref="registerFormRef"
      :model="registerForm"
      :rules="registerRules"
      label-width="100px"
      label-position="top"
      @submit.prevent="handleRegister"
    >
      <div class="form-section">
        <h3 class="section-title">账户信息</h3>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input
                v-model="registerForm.username"
                placeholder="请输入用户名"
                clearable
              />
              <div class="form-help">3-20个字符，支持字母、数字、下划线</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input
                v-model="registerForm.email"
                placeholder="请输入邮箱"
                clearable
              />
              <div class="form-help">用于接收验证邮件和找回密码</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码"
                show-password
              />
              <div class="form-help">至少6个字符，包含字母和数字</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请再次输入密码"
                show-password
              />
            </el-form-item>
          </el-col>
        </el-row>
      </div>

      <div class="form-section">
        <h3 class="section-title">个人信息</h3>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input
                v-model="registerForm.name"
                placeholder="请输入真实姓名"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input
                v-model="registerForm.phone"
                placeholder="请输入手机号"
                clearable
              />
              <div class="form-help">用于接收验证码</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="公司/组织" prop="company">
          <el-input
            v-model="registerForm.company"
            placeholder="请输入公司或组织名称（可选）"
            clearable
          />
        </el-form-item>

        <el-form-item label="职位" prop="position">
          <el-select
            v-model="registerForm.position"
            placeholder="请选择职位"
            clearable
            style="width: 100%"
          >
            <el-option label="开发工程师" value="developer" />
            <el-option label="测试工程师" value="tester" />
            <el-option label="运维工程师" value="operations" />
            <el-option label="产品经理" value="product_manager" />
            <el-option label="项目经理" value="project_manager" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
      </div>

      <div class="form-section">
        <h3 class="section-title">偏好设置</h3>

        <el-form-item label="时区" prop="timezone">
          <el-select
            v-model="registerForm.timezone"
            placeholder="请选择时区"
            style="width: 100%"
          >
            <el-option label="中国标准时间 (UTC+8)" value="Asia/Shanghai" />
            <el-option label="美国东部时间 (UTC-5)" value="America/New_York" />
            <el-option label="格林尼治标准时间 (UTC)" value="UTC" />
            <el-option label="日本标准时间 (UTC+9)" value="Asia/Tokyo" />
            <el-option label="欧洲中部时间 (UTC+1)" value="Europe/Berlin" />
          </el-select>
        </el-form-item>

        <el-form-item label="界面语言" prop="language">
          <el-select
            v-model="registerForm.language"
            placeholder="请选择界面语言"
            style="width: 100%"
          >
            <el-option label="简体中文" value="zh-CN" />
            <el-option label="English" value="en-US" />
            <el-option label="日本語" value="ja-JP" />
          </el-select>
        </el-form-item>

        <el-form-item label="通知偏好" prop="notifications">
          <el-checkbox-group v-model="registerForm.notifications">
            <el-checkbox label="email">邮件通知</el-checkbox>
            <el-checkbox label="sms">短信通知</el-checkbox>
            <el-checkbox label="push">推送通知</el-checkbox>
          </el-checkbox-group>
          <div class="form-help">重要通知和系统公告将通过您选择的方式发送</div>
        </el-form-item>
      </div>

      <div class="form-section">
        <h3 class="section-title">服务条款</h3>

        <el-form-item prop="agreeTerms">
          <el-checkbox v-model="registerForm.agreeTerms">
            我已阅读并同意
            <el-link type="primary" @click="showTermsDialog">《服务条款》</el-link>
            和
            <el-link type="primary" @click="showPrivacyDialog">《隐私政策》</el-link>
          </el-checkbox>
        </el-form-item>

        <el-form-item prop="subscribeNewsletter">
          <el-checkbox v-model="registerForm.subscribeNewsletter">
            订阅产品更新和优惠信息
          </el-checkbox>
        </el-form-item>
      </div>

      <!-- 表单操作 -->
      <div class="form-actions">
        <el-button
          type="primary"
          :loading="submitting"
          @click="handleRegister"
          class="submit-button"
        >
          注册账户
        </el-button>
        <el-button @click="handleCancel">
          取消
        </el-button>
      </div>
    </el-form>

    <!-- 服务条款对话框 -->
    <el-dialog
      v-model="termsDialogVisible"
      title="服务条款"
      width="70%"
      top="5vh"
    >
      <div class="terms-content">
        <h3>Webhook 服务管理平台服务条款</h3>
        <p>欢迎使用 Webhook 服务管理平台！请仔细阅读以下条款...</p>
        <!-- 详细的条款内容 -->
      </div>
      <template #footer>
        <el-button type="primary" @click="termsDialogVisible = false">
          我已阅读
        </el-button>
      </template>
    </el-dialog>

    <!-- 隐私政策对话框 -->
    <el-dialog
      v-model="privacyDialogVisible"
      title="隐私政策"
      width="70%"
      top="5vh"
    >
      <div class="privacy-content">
        <h3>隐私政策</h3>
        <p>我们非常重视您的隐私保护...</p>
        <!-- 详细的隐私政策内容 -->
      </div>
      <template #footer>
        <el-button type="primary" @click="privacyDialogVisible = false">
          我已阅读
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'

interface RegisterForm {
  username: string
  email: string
  password: string
  confirmPassword: string
  name: string
  phone: string
  company: string
  position: string
  timezone: string
  language: string
  notifications: string[]
  agreeTerms: boolean
  subscribeNewsletter: boolean
}

const emit = defineEmits<{
  success: []
  cancel: []
}>()

// 表单引用
const registerFormRef = ref<FormInstance>()

// 状态
const registerForm = reactive<RegisterForm>({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  name: '',
  phone: '',
  company: '',
  position: '',
  timezone: 'Asia/Shanghai',
  language: 'zh-CN',
  notifications: ['email'],
  agreeTerms: false,
  subscribeNewsletter: true
})

const submitting = ref(false)
const termsDialogVisible = ref(false)
const privacyDialogVisible = ref(false)

// 表单验证规则
const validateUsername = (rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('请输入用户名'))
  } else if (!/^[a-zA-Z0-9_]{3,20}$/.test(value)) {
    callback(new Error('用户名必须是3-20个字符的字母、数字或下划线'))
  } else {
    callback()
  }
}

const validatePassword = (rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('请输入密码'))
  } else if (value.length < 6) {
    callback(new Error('密码长度不能少于6个字符'))
  } else if (!/(?=.*[a-zA-Z])(?=.*\d)/.test(value)) {
    callback(new Error('密码必须包含字母和数字'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validateEmail = (rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('请输入邮箱'))
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
    callback(new Error('请输入有效的邮箱地址'))
  } else {
    callback()
  }
}

const validatePhone = (rule: any, value: string, callback: any) => {
  if (!value) {
    callback()
  } else if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入有效的手机号'))
  } else {
    callback()
  }
}

const validateAgreeTerms = (rule: any, value: boolean, callback: any) => {
  if (!value) {
    callback(new Error('请同意服务条款'))
  } else {
    callback()
  }
}

const registerRules: FormRules = {
  username: [
    { validator: validateUsername, trigger: 'blur' }
  ],
  email: [
    { validator: validateEmail, trigger: 'blur' }
  ],
  password: [
    { validator: validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  phone: [
    { validator: validatePhone, trigger: 'blur' }
  ],
  agreeTerms: [
    { validator: validateAgreeTerms, trigger: 'change' }
  ]
}

// 操作函数
const handleRegister = async () => {
  if (!registerFormRef.value) return

  try {
    await registerFormRef.value.validate()
    submitting.value = true

    // TODO: 调用 API 注册
    await new Promise(resolve => setTimeout(resolve, 1500))

    ElMessage.success('注册成功！请登录您的账户')
    emit('success')
  } catch (error) {
    console.error('注册失败:', error)
    ElMessage.error('注册失败，请检查表单信息')
  } finally {
    submitting.value = false
  }
}

const handleCancel = () => {
  emit('cancel')
}

const showTermsDialog = () => {
  termsDialogVisible.value = true
}

const showPrivacyDialog = () => {
  privacyDialogVisible.value = true
}
</script>

<style lang="scss" scoped>
.register-form {
  .form-section {
    margin-bottom: 32px;

    &:last-child {
      margin-bottom: 0;
    }

    .section-title {
      font-size: 16px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin-bottom: 20px;
      padding-bottom: 12px;
      border-bottom: 1px solid var(--el-border-color-light);
    }
  }

  .form-help {
    font-size: 12px;
    color: var(--el-text-color-placeholder);
    margin-top: 4px;
    line-height: 1.4;
  }

  .form-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid var(--el-border-color-light);

    .submit-button {
      min-width: 120px;
      font-size: 16px;
      padding: 12px 24px;
    }
  }

  .terms-content,
  .privacy-content {
    max-height: 400px;
    overflow-y: auto;
    padding-right: 8px;

    h3 {
      font-size: 18px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      margin-bottom: 16px;
    }

    p {
      font-size: 14px;
      color: var(--el-text-color-regular);
      line-height: 1.6;
      margin-bottom: 12px;
    }
  }
}

@media (max-width: 768px) {
  .register-form {
    .el-row {
      flex-direction: column;

      .el-col {
        width: 100%;
        margin-bottom: 16px;

        &:last-child {
          margin-bottom: 0;
        }
      }
    }
  }
}
</style>