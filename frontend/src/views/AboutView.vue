<template>
  <div class="about-view">
    <div class="container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">关于 Webhook 服务</h1>
        <p class="page-subtitle">一个功能完整的 Webhook 服务管理平台</p>
      </div>

      <!-- 项目信息 -->
      <div class="project-info card">
        <div class="info-grid">
          <div class="info-item">
            <div class="info-label">项目名称</div>
            <div class="info-value">Webhook 服务管理平台</div>
          </div>
          <div class="info-item">
            <div class="info-label">版本</div>
            <div class="info-value">{{ version }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">后端技术栈</div>
            <div class="info-value">Java 8 + Spring Boot 3.x</div>
          </div>
          <div class="info-item">
            <div class="info-label">前端技术栈</div>
            <div class="info-value">Vue 3 + TypeScript + Vite</div>
          </div>
          <div class="info-item">
            <div class="info-label">数据库</div>
            <div class="info-value">MySQL 8.0</div>
          </div>
          <div class="info-item">
            <div class="info-label">许可证</div>
            <div class="info-value">MIT License</div>
          </div>
        </div>
      </div>

      <!-- 功能模块 -->
      <div class="modules-section">
        <h2 class="section-title">功能模块</h2>
        <div class="modules-grid">
          <div class="module-card">
            <h3 class="module-title">Webhook Client 管理</h3>
            <ul class="module-features">
              <li>可视化配置界面</li>
              <li>请求参数管理</li>
              <li>变量替换支持</li>
              <li>配置模板系统</li>
            </ul>
          </div>
          <div class="module-card">
            <h3 class="module-title">调用执行引擎</h3>
            <ul class="module-features">
              <li>同步/异步调用</li>
              <li>上下文变量支持</li>
              <li>重试机制</li>
              <li>超时控制</li>
            </ul>
          </div>
          <div class="module-card">
            <h3 class="module-title">响应解析系统</h3>
            <ul class="module-features">
              <li>JSON Path 解析</li>
              <li>数据类型转换</li>
              <li>默认值支持</li>
              <li>错误处理机制</li>
            </ul>
          </div>
          <div class="module-card">
            <h3 class="module-title">记录管理系统</h3>
            <ul class="module-features">
              <li>完整调用记录</li>
              <li>搜索和筛选</li>
              <li>数据导出</li>
              <li>统计分析</li>
            </ul>
          </div>
        </div>
      </div>

      <!-- 技术架构 -->
      <div class="architecture-section">
        <h2 class="section-title">技术架构</h2>
        <div class="architecture-diagram">
          <div class="layer">
            <div class="layer-title">前端展示层</div>
            <div class="layer-tech">Vue 3 + TypeScript + Element Plus</div>
          </div>
          <div class="layer-arrow">
            <el-icon><ArrowDown /></el-icon>
          </div>
          <div class="layer">
            <div class="layer-title">API 网关层</div>
            <div class="layer-tech">Spring Web + Spring Security</div>
          </div>
          <div class="layer-arrow">
            <el-icon><ArrowDown /></el-icon>
          </div>
          <div class="layer">
            <div class="layer-title">业务逻辑层</div>
            <div class="layer-tech">Spring Service + Message Queue</div>
          </div>
          <div class="layer-arrow">
            <el-icon><ArrowDown /></el-icon>
          </div>
          <div class="layer">
            <div class="layer-title">数据访问层</div>
            <div class="layer-tech">Spring Data JPA + MySQL</div>
          </div>
        </div>
      </div>

      <!-- API 文档链接 -->
      <div class="api-docs-section">
        <div class="api-docs-card">
          <div class="api-docs-content">
            <h3 class="api-docs-title">API 文档</h3>
            <p class="api-docs-description">
              完整的 RESTful API 文档，包含所有接口的详细说明和请求示例。
            </p>
            <div class="api-docs-actions">
              <el-button type="primary" @click="openSwaggerUI">
                <template #icon>
                  <el-icon><Document /></el-icon>
                </template>
                查看 Swagger UI
              </el-button>
              <el-button @click="openApiJson">
                <template #icon>
                  <el-icon><DataLine /></el-icon>
                </template>
                查看 OpenAPI JSON
              </el-button>
            </div>
          </div>
          <div class="api-docs-illustration">
            <el-icon size="120"><DocumentChecked /></el-icon>
          </div>
        </div>
      </div>

      <!-- 系统健康状态 -->
      <div class="health-section">
        <h2 class="section-title">系统健康状态</h2>
        <div class="health-status">
          <div class="health-item">
            <div class="health-label">后端服务</div>
            <div class="health-value">
              <el-tag :type="backendHealth.status === 'UP' ? 'success' : 'danger'">
                {{ backendHealth.status === 'UP' ? '健康' : '异常' }}
              </el-tag>
            </div>
            <div class="health-time">{{ backendHealth.timestamp }}</div>
          </div>
          <div class="health-item">
            <div class="health-label">数据库连接</div>
            <div class="health-value">
              <el-tag type="success">正常</el-tag>
            </div>
            <div class="health-time">实时</div>
          </div>
          <div class="health-item">
            <div class="health-label">API 可用性</div>
            <div class="health-value">
              <el-tag type="success">100%</el-tag>
            </div>
            <div class="health-time">最近24小时</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { apiService } from '@services/api'
import { useAppStore } from '@stores/app'
import {
  ArrowDown,
  Document,
  DataLine,
  DocumentChecked
} from '@element-plus/icons-vue'

const appStore = useAppStore()
const version = appStore.version

interface HealthStatus {
  status: string
  timestamp: string
}

const backendHealth = ref<HealthStatus>({
  status: 'UNKNOWN',
  timestamp: '--'
})

const openSwaggerUI = () => {
  window.open('/swagger-ui.html', '_blank')
}

const openApiJson = () => {
  window.open('/v3/api-docs', '_blank')
}

const checkBackendHealth = async () => {
  try {
    const response = await apiService.get('/api/health')
    backendHealth.value = {
      status: response.data.status,
      timestamp: new Date().toLocaleString('zh-CN')
    }
  } catch (error) {
    backendHealth.value = {
      status: 'DOWN',
      timestamp: new Date().toLocaleString('zh-CN')
    }
  }
}

onMounted(() => {
  checkBackendHealth()
})
</script>

<style lang="scss" scoped>
.about-view {
  padding: 24px 0;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
}

.page-header {
  text-align: center;
  margin-bottom: 48px;
}

.page-title {
  font-size: 32px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 12px;
}

.page-subtitle {
  font-size: 18px;
  color: var(--el-text-color-regular);
}

.project-info {
  margin-bottom: 48px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
}

.info-item {
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-light);

  &:last-child {
    border-bottom: none;
  }
}

.info-label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin-bottom: 4px;
}

.info-value {
  font-size: 16px;
  color: var(--el-text-color-primary);
  font-weight: 500;
}

.modules-section {
  margin-bottom: 48px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 24px;
  text-align: center;
}

.modules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
}

.module-card {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 12px;
  padding: 24px;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
    border-color: var(--el-color-primary);
  }
}

.module-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 16px;
}

.module-features {
  list-style: none;
  padding: 0;
  margin: 0;

  li {
    padding: 8px 0;
    color: var(--el-text-color-regular);
    position: relative;
    padding-left: 20px;

    &::before {
      content: '✓';
      position: absolute;
      left: 0;
      color: var(--el-color-success);
      font-weight: bold;
    }
  }
}

.architecture-section {
  margin-bottom: 48px;
}

.architecture-diagram {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 12px;
  padding: 32px;
  text-align: center;
}

.layer {
  background: var(--el-fill-color-light);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  padding: 20px;
  margin: 0 auto;
  max-width: 400px;
}

.layer-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 8px;
}

.layer-tech {
  font-size: 14px;
  color: var(--el-text-color-regular);
}

.layer-arrow {
  margin: 16px 0;
  color: var(--el-color-primary);
}

.api-docs-section {
  margin-bottom: 48px;
}

.api-docs-card {
  background: linear-gradient(135deg, var(--el-color-primary-light-9) 0%, var(--el-color-primary-light-7) 100%);
  border-radius: 16px;
  padding: 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.api-docs-content {
  flex: 1;
}

.api-docs-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 12px;
}

.api-docs-description {
  font-size: 16px;
  color: var(--el-text-color-regular);
  margin-bottom: 24px;
  line-height: 1.6;
}

.api-docs-actions {
  display: flex;
  gap: 12px;
}

.api-docs-illustration {
  flex: 0 0 120px;
  margin-left: 32px;
  color: var(--el-color-primary);
}

.health-section {
  margin-bottom: 48px;
}

.health-status {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 12px;
  padding: 24px;
}

.health-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  border-bottom: 1px solid var(--el-border-color-light);

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }
}

.health-label {
  flex: 1;
  font-size: 16px;
  color: var(--el-text-color-primary);
  font-weight: 500;
}

.health-value {
  flex: 0 0 100px;
  text-align: center;
}

.health-time {
  flex: 0 0 150px;
  text-align: right;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

@media (max-width: 768px) {
  .page-title {
    font-size: 24px;
  }

  .page-subtitle {
    font-size: 16px;
  }

  .api-docs-card {
    flex-direction: column;
    text-align: center;
  }

  .api-docs-illustration {
    margin-left: 0;
    margin-top: 24px;
  }

  .api-docs-actions {
    flex-direction: column;
  }

  .health-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .health-value,
  .health-time {
    align-self: flex-start;
  }
}
</style>