<template>
  <div class="login-view">
    <!-- 背景装饰 -->
    <div class="background-decorations">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
      <div class="decoration-line line-1"></div>
      <div class="decoration-line line-2"></div>
    </div>

    <!-- 主要内容 -->
    <div class="login-container">
      <!-- 左侧品牌信息 -->
      <div class="brand-section">
        <div class="brand-content">
          <div class="brand-logo">
            <el-icon size="64"><Platform /></el-icon>
          </div>
          <h1 class="brand-title">Webhook 服务管理平台</h1>
          <p class="brand-subtitle">
            一个功能完整的 Webhook 服务，支持配置管理、调用执行、响应解析和记录管理。
          </p>
          <div class="brand-features">
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>Webhook Client 管理</span>
            </div>
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>调用执行引擎</span>
            </div>
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>响应解析系统</span>
            </div>
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>记录管理系统</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧登录表单 -->
      <div class="form-section">
        <div class="form-container">
          <div class="form-header">
            <h2 class="form-title">欢迎回来</h2>
            <p class="form-subtitle">请登录您的账户以继续</p>
          </div>

          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            class="login-form"
            @submit.prevent="handleLogin"
          >
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="用户名"
                size="large"
                :prefix-icon="User"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="密码"
                size="large"
                show-password
                @keyup.enter="handleLogin"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <div class="form-options">
              <el-checkbox v-model="rememberMe">记住我</el-checkbox>
              <el-button type="text" @click="showForgotPassword">
                忘记密码？
              </el-button>
            </div>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="loading"
                @click="handleLogin"
                class="login-button"
              >
                {{ loading ? '登录中...' : '登录' }}
              </el-button>
            </el-form-item>

            <div class="form-divider">
              <span>或</span>
            </div>

            <div class="social-login">
              <el-button
                type="default"
                size="large"
                class="social-button"
                @click="handleSocialLogin('github')"
              >
                <template #icon>
                  <el-icon><Github /></el-icon>
                </template>
                GitHub 登录
              </el-button>
              <el-button
                type="default"
                size="large"
                class="social-button"
                @click="handleSocialLogin('google')"
              >
                <template #icon>
                  <el-icon><ChromeFilled /></el-icon>
                </template>
                Google 登录
              </el-button>
            </div>

            <div class="form-footer">
              <span>还没有账户？</span>
              <el-button type="text" @click="showRegister">
                立即注册
              </el-button>
            </div>
          </el-form>

          <div class="demo-hint">
            <el-alert
              title="演示账号：admin / admin123"
              type="info"
              :closable="false"
              show-icon
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 底部信息 -->
    <div class="footer-section">
      <div class="footer-content">
        <div class="footer-links">
          <el-link :underline="false">帮助中心</el-link>
          <el-divider direction="vertical" />
          <el-link :underline="false">隐私政策</el-link>
          <el-divider direction="vertical" />
          <el-link :underline="false">服务条款</el-link>
          <el-divider direction="vertical" />
          <el-link :underline="false">联系我们</el-link>
        </div>
        <div class="copyright">
          © 2024 Webhook Service Platform. All rights reserved.
        </div>
      </div>
    </div>

    <!-- 忘记密码对话框 -->
    <el-dialog
      v-model="forgotPasswordVisible"
      title="忘记密码"
      width="400px"
      center
    >
      <el-form :model="forgotForm" label-width="80px">
        <el-form-item label="邮箱" prop="email">
          <el-input
            v-model="forgotForm.email"
            placeholder="请输入注册邮箱"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="forgotPasswordVisible = false">取消</el-button>
        <el-button type="primary" @click="handleForgotPassword">发送重置邮件</el-button>
      </template>
    </el-dialog>

    <!-- 注册对话框 -->
    <el-dialog
      v-model="registerVisible"
      title="注册新账户"
      width="500px"
      top="5vh"
    >
      <RegisterForm
        v-if="registerVisible"
        @success="handleRegisterSuccess"
        @cancel="registerVisible = false"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import RegisterForm from './RegisterForm.vue'
import {
  Platform,
  Check,
  User,
  Lock,
  Github,
  ChromeFilled
} from '@element-plus/icons-vue'

interface LoginForm {
  username: string
  password: string
}

interface ForgotForm {
  email: string
}

const router = useRouter()

// 表单引用
const loginFormRef = ref<FormInstance>()

// 状态
const loginForm = reactive<LoginForm>({
  username: '',
  password: ''
})

const forgotForm = reactive<ForgotForm>({
  email: ''
})

const loading = ref(false)
const rememberMe = ref(false)
const forgotPasswordVisible = ref(false)
const registerVisible = ref(false)

// 表单验证规则
const loginRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度在 6 到 30 个字符', trigger: 'blur' }
  ]
}

// 登录处理
const handleLogin = async () => {
  if (!loginFormRef.value) return

  try {
    await loginFormRef.value.validate()
    loading.value = true

    // TODO: 调用 API 登录
    await new Promise(resolve => setTimeout(resolve, 1000))

    // 模拟登录成功
    localStorage.setItem('token', 'simulated-token')
    localStorage.setItem('user', JSON.stringify({
      id: 1,
      username: loginForm.username,
      name: '管理员',
      role: 'admin'
    }))

    ElMessage.success('登录成功')
    router.push({ name: 'Home' })
  } catch (error) {
    console.error('登录失败:', error)
    if (error instanceof Error) {
      ElMessage.error(error.message)
    } else {
      ElMessage.error('登录失败，请检查用户名和密码')
    }
  } finally {
    loading.value = false
  }
}

// 忘记密码
const showForgotPassword = () => {
  forgotPasswordVisible.value = true
}

const handleForgotPassword = async () => {
  if (!forgotForm.email) {
    ElMessage.warning('请输入邮箱地址')
    return
  }

  try {
    // TODO: 调用 API 发送重置邮件
    await new Promise(resolve => setTimeout(resolve, 800))
    ElMessage.success('重置邮件已发送，请查收您的邮箱')
    forgotPasswordVisible.value = false
    forgotForm.email = ''
  } catch (error) {
    ElMessage.error('发送重置邮件失败')
  }
}

// 注册
const showRegister = () => {
  registerVisible.value = true
}

const handleRegisterSuccess = () => {
  registerVisible.value = false
  ElMessage.success('注册成功，请使用新账户登录')
}

// 社交登录
const handleSocialLogin = (provider: string) => {
  // TODO: 实现社交登录
  ElMessage.info(`${provider} 登录功能开发中`)
}

// 页面加载时检查是否已登录
const checkAuthStatus = () => {
  const token = localStorage.getItem('token')
  if (token) {
    // 如果已登录，跳转到首页
    router.push({ name: 'Home' })
  }
}

checkAuthStatus()
</script>

<style lang="scss" scoped>
.login-view {
  min-height: 100vh;
  background: linear-gradient(135deg, var(--el-color-primary-light-9) 0%, var(--el-fill-color-light) 100%);
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

.background-decorations {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;

  .decoration-circle {
    position: absolute;
    border-radius: 50%;
    background: linear-gradient(135deg, var(--el-color-primary-light-5), transparent);
    opacity: 0.1;
  }

  .circle-1 {
    width: 300px;
    height: 300px;
    top: -150px;
    right: -150px;
  }

  .circle-2 {
    width: 200px;
    height: 200px;
    bottom: 100px;
    left: -100px;
  }

  .circle-3 {
    width: 150px;
    height: 150px;
    top: 200px;
    left: 20%;
  }

  .decoration-line {
    position: absolute;
    background: linear-gradient(90deg, transparent, var(--el-color-primary-light-3), transparent);
    opacity: 0.1;
  }

  .line-1 {
    width: 80%;
    height: 1px;
    top: 30%;
    left: 10%;
    transform: rotate(15deg);
  }

  .line-2 {
    width: 60%;
    height: 1px;
    bottom: 20%;
    right: 10%;
    transform: rotate(-10deg);
  }
}

.login-container {
  flex: 1;
  display: flex;
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  position: relative;
  z-index: 1;
}

.brand-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding-right: 60px;
}

.brand-content {
  max-width: 500px;

  .brand-logo {
    color: var(--el-color-primary);
    margin-bottom: 24px;
  }

  .brand-title {
    font-size: 36px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin-bottom: 16px;
    line-height: 1.2;
  }

  .brand-subtitle {
    font-size: 18px;
    color: var(--el-text-color-regular);
    margin-bottom: 32px;
    line-height: 1.6;
  }

  .brand-features {
    .feature-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 0;
      color: var(--el-text-color-primary);
      font-size: 16px;

      .el-icon {
        color: var(--el-color-success);
      }
    }
  }
}

.form-section {
  flex: 0 0 450px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.form-container {
  width: 100%;
  background: var(--el-bg-color);
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  border: 1px solid var(--el-border-color-light);
}

.form-header {
  text-align: center;
  margin-bottom: 32px;

  .form-title {
    font-size: 28px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin-bottom: 8px;
  }

  .form-subtitle {
    font-size: 14px;
    color: var(--el-text-color-regular);
    margin: 0;
  }
}

.login-form {
  .el-form-item {
    margin-bottom: 24px;
  }

  .form-options {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 24px;
  }

  .login-button {
    width: 100%;
    font-size: 16px;
    font-weight: 500;
    height: 48px;
  }

  .form-divider {
    position: relative;
    text-align: center;
    margin: 24px 0;
    color: var(--el-text-color-placeholder);

    &::before {
      content: '';
      position: absolute;
      top: 50%;
      left: 0;
      right: 0;
      height: 1px;
      background: var(--el-border-color);
      z-index: 1;
    }

    span {
      position: relative;
      z-index: 2;
      background: var(--el-bg-color);
      padding: 0 16px;
    }
  }

  .social-login {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-bottom: 24px;

    .social-button {
      width: 100%;
      height: 48px;
      font-size: 14px;

      .el-icon {
        font-size: 20px;
      }
    }
  }

  .form-footer {
    text-align: center;
    font-size: 14px;
    color: var(--el-text-color-regular);

    .el-button {
      font-size: 14px;
    }
  }
}

.demo-hint {
  margin-top: 24px;
}

.footer-section {
  padding: 20px 0;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(10px);
  border-top: 1px solid var(--el-border-color-light);
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  text-align: center;
}

.footer-links {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 12px;

  .el-link {
    color: var(--el-text-color-secondary);
    font-size: 14px;

    &:hover {
      color: var(--el-color-primary);
    }
  }

  .el-divider {
    height: 12px;
    margin: 0;
  }
}

.copyright {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}

@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
    padding: 20px;
  }

  .brand-section {
    padding-right: 0;
    padding-bottom: 40px;
  }

  .brand-content {
    text-align: center;

    .brand-title {
      font-size: 28px;
    }

    .brand-subtitle {
      font-size: 16px;
    }
  }

  .form-section {
    flex: none;
    width: 100%;
  }

  .form-container {
    padding: 32px 24px;
  }

  .footer-links {
    flex-wrap: wrap;
    gap: 4px;

    .el-divider {
      display: none;
    }
  }
}
</style>