<template>
  <div class="home-view">
    <!-- 顶部横幅 -->
    <div class="hero-banner">
      <div class="hero-content">
        <h1 class="hero-title">Webhook 服务管理平台</h1>
        <p class="hero-description">
          一个功能完整的 Webhook 服务，支持配置管理、调用执行、响应解析和记录管理。
        </p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="goToWebhookClients">
            <template #icon>
              <el-icon><Link /></el-icon>
            </template>
            开始使用
          </el-button>
          <el-button size="large" @click="goToAbout">
            <template #icon>
              <el-icon><InfoFilled /></el-icon>
            </template>
            了解更多
          </el-button>
        </div>
      </div>
      <div class="hero-illustration">
        <div class="webhook-animation">
          <div class="request-line"></div>
          <div class="response-line"></div>
          <div class="client-node">
            <el-icon size="24"><Connection /></el-icon>
          </div>
          <div class="server-node">
            <el-icon size="24"><Server /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 功能特性 -->
    <div class="features-section">
      <h2 class="section-title">核心功能特性</h2>
      <div class="features-grid">
        <div class="feature-card">
          <div class="feature-icon">
            <el-icon size="32"><Setting /></el-icon>
          </div>
          <h3 class="feature-title">配置管理</h3>
          <p class="feature-description">
            通过 Web 界面配置和管理 webhook client，支持多种参数设置和变量替换。
          </p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">
            <el-icon size="32"><Cpu /></el-icon>
          </div>
          <h3 class="feature-title">调用执行</h3>
          <p class="feature-description">
            支持同步和异步调用执行，提供完整的调用上下文和变量支持。
          </p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">
            <el-icon size="32"><DataAnalysis /></el-icon>
          </div>
          <h3 class="feature-title">响应解析</h3>
          <p class="feature-description">
            基于 JSON Path 的返回数据解析，支持复杂数据结构提取和转换。
          </p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">
            <el-icon size="32"><Clock /></el-icon>
          </div>
          <h3 class="feature-title">记录管理</h3>
          <p class="feature-description">
            所有调用的完整记录保存和查询，支持数据分析和问题排查。
          </p>
        </div>
      </div>
    </div>

    <!-- 快速开始 -->
    <div class="quick-start-section">
      <h2 class="section-title">快速开始</h2>
      <div class="steps">
        <div class="step">
          <div class="step-number">1</div>
          <div class="step-content">
            <h3>创建 Webhook Client</h3>
            <p>配置目标 URL、请求方法、请求头和请求体参数。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">2</div>
          <div class="step-content">
            <h3>配置解析规则</h3>
            <p>使用 JSON Path 定义响应数据的提取规则和变量映射。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">3</div>
          <div class="step-content">
            <h3>执行调用测试</h3>
            <p>实时测试调用配置，查看执行结果和解析数据。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">4</div>
          <div class="step-content">
            <h3>查看调用记录</h3>
            <p>分析历史调用数据，监控服务状态和性能指标。</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 系统状态 -->
    <div class="status-section">
      <h2 class="section-title">系统状态</h2>
      <div class="status-cards">
        <div class="status-card">
          <div class="status-label">后端服务</div>
          <div class="status-value">
            <el-tag :type="backendStatus === 'UP' ? 'success' : 'danger'">
              {{ backendStatus === 'UP' ? '运行正常' : '服务异常' }}
            </el-tag>
          </div>
          <el-button type="text" @click="checkBackendHealth">
            检查状态
          </el-button>
        </div>
        <div class="status-card">
          <div class="status-label">数据库</div>
          <div class="status-value">
            <el-tag type="success">已连接</el-tag>
          </div>
        </div>
        <div class="status-card">
          <div class="status-label">API 文档</div>
          <div class="status-value">
            <el-tag type="info">可用</el-tag>
          </div>
          <el-button type="text" @click="openApiDocs">
            查看文档
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
// import { ElMessage } from 'element-plus' // 暂时注释，让自动导入处理
import { apiService } from '@services/api'
import {
  Link,
  InfoFilled,
  Connection,
  Server,
  Setting,
  Cpu,
  DataAnalysis,
  Clock
} from '@element-plus/icons-vue'

const router = useRouter()
const backendStatus = ref<'UP' | 'DOWN' | 'UNKNOWN'>('UNKNOWN')

const goToWebhookClients = () => {
  router.push({ name: 'WebhookClients' })
}

const goToAbout = () => {
  router.push({ name: 'About' })
}

const checkBackendHealth = async () => {
  try {
    const response = await apiService.get('/api/health')
    backendStatus.value = response.data.status === 'UP' ? 'UP' : 'DOWN'
    console.log('后端服务运行正常')
    // ElMessage.success('后端服务运行正常')
  } catch (error) {
    backendStatus.value = 'DOWN'
    console.error('后端服务连接失败:', error)
    // ElMessage.error('后端服务连接失败')
  }
}

const openApiDocs = () => {
  window.open('/swagger-ui.html', '_blank')
}

onMounted(() => {
  checkBackendHealth()
})
</script>

<style lang="scss" scoped>
.home-view {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.hero-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, var(--el-color-primary-light-9) 0%, var(--el-color-primary-light-7) 100%);
  border-radius: 16px;
  padding: 48px;
  margin-bottom: 48px;
}

.hero-content {
  flex: 1;
}

.hero-title {
  font-size: 36px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 16px;
  line-height: 1.2;
}

.hero-description {
  font-size: 18px;
  color: var(--el-text-color-regular);
  margin-bottom: 32px;
  line-height: 1.6;
}

.hero-actions {
  display: flex;
  gap: 16px;
}

.hero-illustration {
  flex: 0 0 300px;
  margin-left: 48px;
}

.webhook-animation {
  position: relative;
  width: 300px;
  height: 200px;
  background: var(--el-bg-color);
  border-radius: 12px;
  padding: 24px;
}

.client-node,
.server-node {
  position: absolute;
  width: 60px;
  height: 60px;
  background: var(--el-color-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.client-node {
  top: 70px;
  left: 30px;
}

.server-node {
  top: 70px;
  right: 30px;
}

.request-line,
.response-line {
  position: absolute;
  height: 4px;
  background: var(--el-color-primary);
  border-radius: 2px;
  top: 98px;
}

.request-line {
  left: 90px;
  right: 150px;
  animation: requestAnimation 3s ease-in-out infinite;
}

.response-line {
  left: 150px;
  right: 90px;
  animation: responseAnimation 3s ease-in-out infinite 1.5s;
}

@keyframes requestAnimation {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 1; }
}

@keyframes responseAnimation {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 1; }
}

.features-section {
  margin-bottom: 48px;
}

.section-title {
  font-size: 28px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 32px;
  text-align: center;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
}

.feature-card {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 12px;
  padding: 24px;
  text-align: center;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
    border-color: var(--el-color-primary);
  }
}

.feature-icon {
  color: var(--el-color-primary);
  margin-bottom: 16px;
}

.feature-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 12px;
}

.feature-description {
  font-size: 14px;
  color: var(--el-text-color-regular);
  line-height: 1.5;
}

.quick-start-section {
  margin-bottom: 48px;
}

.steps {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  justify-content: center;
}

.step {
  flex: 1;
  min-width: 200px;
  max-width: 280px;
  display: flex;
  align-items: center;
  gap: 16px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 12px;
  padding: 20px;
}

.step-number {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  background: var(--el-color-primary);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 600;
}

.step-content h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 8px;
}

.step-content p {
  font-size: 14px;
  color: var(--el-text-color-regular);
  line-height: 1.5;
}

.status-section {
  margin-bottom: 48px;
}

.status-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
}

.status-card {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 12px;
  padding: 20px;
  text-align: center;
}

.status-label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin-bottom: 8px;
}

.status-value {
  margin-bottom: 12px;
  min-height: 28px;
}

@media (max-width: 768px) {
  .hero-banner {
    flex-direction: column;
    text-align: center;
    padding: 32px 24px;
  }

  .hero-illustration {
    margin-left: 0;
    margin-top: 32px;
  }

  .hero-title {
    font-size: 28px;
  }

  .hero-description {
    font-size: 16px;
  }

  .section-title {
    font-size: 24px;
  }

  .steps {
    flex-direction: column;
    align-items: center;
  }

  .step {
    max-width: 100%;
  }
}
</style>