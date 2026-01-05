<template>
  <div class="webhook-client-edit-view">
    <!-- 面包屑导航 -->
    <nav class="breadcrumb">
      <span class="breadcrumb-item" @click="goToList">Home</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item" @click="goToList">Project Settings</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item" @click="goToList">Webhook List</span>
      <span class="breadcrumb-separator">/</span>
      <span class="breadcrumb-item active">{{ pageTitle }}</span>
    </nav>

    <div class="edit-container">
      <!-- 基础配置部分 -->
      <section class="config-section" id="basic-config">
        <div class="section-header" @click="toggleSection('basic')">
          <span class="material-symbols-outlined section-icon">
            {{ expandedSections.basic ? 'expand_more' : 'chevron_right' }}
          </span>
          <h2 class="section-title">基础配置</h2>
        </div>

        <div v-if="expandedSections.basic" class="section-content">
          <div class="form-grid">
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>Webhook名称
              </label>
              <div class="form-field">
                <el-input
                  v-model="form.name"
                  placeholder="请输入Webhook名称"
                  clearable
                  class="custom-input"
                />
              </div>
            </div>

            <div class="form-row">
              <label class="form-label">描述</label>
              <div class="form-field">
                <el-input
                  v-model="form.description"
                  placeholder="请输入Webhook描述"
                  type="textarea"
                  :rows="3"
                  clearable
                  class="custom-input"
                />
              </div>
            </div>

            <div class="form-row">
              <label class="form-label">Webhook类型</label>
              <div class="form-field">
                <el-select
                  v-model="form.type"
                  placeholder="请选择Webhook类型"
                  class="custom-select"
                >
                  <el-option label="通用 Webhook" value="general" />
                  <el-option label="自定义 Webhook" value="custom" />
                </el-select>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Webhook请求响应配置 -->
      <section class="config-section" id="webhook-req-res">
        <div class="section-header" @click="toggleSection('request')">
          <span class="material-symbols-outlined section-icon">
            {{ expandedSections.request ? 'expand_more' : 'chevron_right' }}
          </span>
          <h2 class="section-title">Webhook 请求响应配置</h2>
        </div>

        <div v-if="expandedSections.request" class="section-content">
          <div class="form-grid">
            <!-- 接入方式 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>接入方式
              </label>
              <div class="form-field">
                <el-radio-group v-model="form.accessMethod" class="radio-group">
                  <el-radio label="http">http接口</el-radio>
                </el-radio-group>
              </div>
            </div>

            <!-- 请求地址 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>请求地址
              </label>
              <div class="form-field">
                <el-input
                  v-model="form.url"
                  placeholder="请输入请求地址"
                  clearable
                  class="custom-input"
                />
              </div>
            </div>

            <!-- 鉴权方式 -->
            <div class="form-row">
              <label class="form-label">鉴权方式</label>
              <div class="form-field">
                <el-select
                  v-model="form.authMethod"
                  placeholder="请选择鉴权方式"
                  class="custom-select"
                >
                  <el-option label="无" value="none" />
                  <el-option label="秘钥鉴权" value="key" />
                  <el-option label="Basic-auth鉴权" value="basic" />
                  <el-option label="Oauth2.0鉴权" value="oauth" />
                </el-select>
              </div>
            </div>

            <!-- 秘钥鉴权配置（当选择秘钥鉴权时显示） -->
            <template v-if="form.authMethod === 'key'">
              <div class="form-row">
                <label class="form-label">签名算法</label>
                <div class="form-field">
                  <el-select
                    v-model="form.authenticationConfig.algorithm"
                    placeholder="请选择签名算法"
                    class="custom-select"
                  >
                    <el-option label="MD5_32" value="md5_32" />
                    <el-option label="SHA-1" value="sha-1" />
                    <el-option label="SHA-256" value="sha-256" />
                    <el-option label="HMAC-SHA256" value="hmac-sha256" />
                    <el-option label="自定义JavaScript脚本" value="javascript" />
                  </el-select>
                </div>
              </div>

              <div class="form-row">
                <label class="form-label">签名位置</label>
                <div class="form-field">
                  <el-radio-group v-model="form.authenticationConfig.signaturePosition" class="radio-group">
                    <el-radio label="header">请求头</el-radio>
                    <el-radio label="query">查询参数</el-radio>
                  </el-radio-group>
                </div>
              </div>

              <div class="form-row">
                <label class="form-label">签名参数名</label>
                <div class="form-field">
                  <el-input
                    v-model="form.authenticationConfig.signatureKey"
                    placeholder="例如: signature"
                    clearable
                    class="custom-input"
                  />
                </div>
              </div>

              <!-- 签名密钥（当选择非javascript算法时显示） -->
              <template v-if="form.authenticationConfig.algorithm !== 'javascript'">
                <div class="form-row">
                  <label class="form-label">签名密钥</label>
                  <div class="form-field">
                    <el-input
                      v-model="form.authenticationConfig.secret"
                      placeholder="请输入签名密钥"
                      type="password"
                      show-password
                      clearable
                      class="custom-input"
                    />
                  </div>
                </div>
              </template>

              <!-- 自定义脚本编辑器（当选择javascript算法时显示） -->
              <template v-if="form.authenticationConfig.algorithm === 'javascript'">
                <div class="form-row">
                  <label class="form-label">自定义签名脚本</label>
                  <div class="form-field">
                    <el-input
                      v-model="form.authenticationConfig.customScript"
                      type="textarea"
                      :rows="6"
                      placeholder="请输入JavaScript签名计算函数，例如：function sign(data) { return md5(data + 'your-secret'); }"
                      class="custom-input"
                    />
                    <div class="form-hint">
                      脚本需要实现签名计算逻辑，可以使用全局变量：data（要签名的数据）
                    </div>
                  </div>
                </div>
              </template>
            </template>

            <!-- Basic Auth鉴权配置（当选择Basic-auth鉴权时显示） -->
            <template v-if="form.authMethod === 'basic'">
              <div class="form-row">
                <label class="form-label">用户名</label>
                <div class="form-field">
                  <el-input
                    v-model="form.basicAuth.username"
                    placeholder="请输入Basic Auth用户名"
                    clearable
                    class="custom-input"
                  />
                </div>
              </div>

              <div class="form-row">
                <label class="form-label">密码</label>
                <div class="form-field">
                  <el-input
                    v-model="form.basicAuth.password"
                    type="password"
                    placeholder="请输入Basic Auth密码"
                    show-password
                    clearable
                    class="custom-input"
                  />
                </div>
              </div>
            </template>

            <!-- OAuth2.0鉴权配置（当选择Oauth2.0鉴权时显示） -->
            <template v-if="form.authMethod === 'oauth'">
              <div class="form-row">
                <label class="form-label">授权类型</label>
                <div class="form-field">
                  <el-select
                    v-model="form.oauth2.grantType"
                    placeholder="请选择OAuth2授权类型"
                    class="custom-select"
                  >
                    <el-option label="Client Credentials" value="client_credentials" />
                    <el-option label="Authorization Code" value="authorization_code" />
                    <el-option label="Resource Owner Password" value="password" />
                  </el-select>
                </div>
              </div>

              <div class="form-row">
                <label class="form-label">Client ID</label>
                <div class="form-field">
                  <el-input
                    v-model="form.oauth2.clientId"
                    placeholder="请输入OAuth2 Client ID"
                    clearable
                    class="custom-input"
                  />
                </div>
              </div>

              <div class="form-row">
                <label class="form-label">Client Secret</label>
                <div class="form-field">
                  <el-input
                    v-model="form.oauth2.clientSecret"
                    type="password"
                    placeholder="请输入OAuth2 Client Secret"
                    show-password
                    clearable
                    class="custom-input"
                  />
                </div>
              </div>

              <div class="form-row">
                <label class="form-label">Token URL</label>
                <div class="form-field">
                  <el-input
                    v-model="form.oauth2.tokenUrl"
                    placeholder="请输入OAuth2 Token端点URL"
                    clearable
                    class="custom-input"
                  />
                </div>
              </div>

              <div class="form-row">
                <label class="form-label">Scope</label>
                <div class="form-field">
                  <el-input
                    v-model="form.oauth2.scope"
                    placeholder="请输入OAuth2 Scope（可选）"
                    clearable
                    class="custom-input"
                  />
                </div>
              </div>
            </template>

            <!-- QPS上限 -->
            <div class="form-row">
              <label class="form-label">
                QPS上限
                <el-tooltip content="每秒请求数上限">
                  <span class="material-symbols-outlined help-icon">help</span>
                </el-tooltip>
              </label>
              <div class="form-field">
                <el-input-number
                  v-model="form.qpsLimit"
                  :min="1"
                  :max="1000"
                  placeholder="不填则默认上限为800"
                  class="custom-number-input"
                />
              </div>
            </div>

            <!-- 发送目标ID -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>发送目标ID
              </label>
              <div class="form-field">
                <el-select
                  v-model="form.targetId"
                  placeholder="请选择发送目标"
                  class="custom-select"
                >
                  <el-option label="请选择发送目标" value="" />
                </el-select>
              </div>
            </div>

            <!-- 接口发送方式 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>接口发送方式
              </label>
              <div class="form-field">
                <el-radio-group v-model="form.sendingMethod" class="radio-group">
                  <el-radio label="single">单次发送</el-radio>
                  <el-radio label="batch">批量发送</el-radio>
                </el-radio-group>
              </div>
            </div>

            <!-- 请求方法 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>请求方法
              </label>
              <div class="form-field">
                <el-select
                  v-model="form.method"
                  placeholder="请选择请求方法"
                  class="custom-select"
                >
                  <el-option label="POST" value="POST" />
                  <el-option label="GET" value="GET" />
                  <el-option label="PUT" value="PUT" />
                  <el-option label="PATCH" value="PATCH" />
                  <el-option label="DELETE" value="DELETE" />
                </el-select>
              </div>
            </div>

            <!-- Content-type -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>Content-type
              </label>
              <div class="form-field">
                <el-select
                  v-model="form.contentType"
                  placeholder="请选择Content-type"
                  class="custom-select"
                >
                  <el-option label="multipart/form-data" value="multipart/form-data" />
                  <el-option label="application/json" value="application/json" />
                  <el-option label="application/x-www-form-urlencoded" value="application/x-www-form-urlencoded" />
                  <el-option label="text/plain" value="text/plain" />
                  <el-option label="application/xml" value="application/xml" />
                </el-select>
              </div>
            </div>

            <!-- body配置 -->
            <div class="form-row">
              <label class="form-label">body配置</label>
              <div class="form-field">
                <!-- 当body为空且编辑器未激活时，显示添加按钮 -->
                <div v-if="!form.body?.trim() && !showBodyEditor" class="add-config-button">
                  <el-button
                    type="primary"
                    link
                    @click="startBodyEditing"
                    class="add-btn"
                  >
                    <span class="material-symbols-outlined">add</span>
                    body配置
                  </el-button>
                </div>

                <!-- 当body有内容或编辑器激活时，显示编辑器 -->
                <div v-if="form.body?.trim() || showBodyEditor" class="config-editor-section">
                  <div class="editor-header">
                    <span class="editor-title">Body配置编辑器</span>
                    <div class="editor-actions">
                      <el-button
                        size="small"
                        type="primary"
                        @click="parseBodyJson"
                        class="parse-btn"
                      >
                        解析JSON
                      </el-button>
                      <el-button
                        v-if="!form.body?.trim()"
                        size="small"
                        type="danger"
                        link
                        @click="cancelBodyEditing"
                        class="cancel-btn"
                      >
                        取消
                      </el-button>
                    </div>
                  </div>
                  <div class="body-editor-container">
                    <div class="editor-line-numbers">
                      <div v-for="line in bodyLineCount" :key="line" class="line-number">
                        {{ line }}
                      </div>
                    </div>
                    <el-input
                      v-model="form.body"
                      type="textarea"
                      :rows="8"
                      placeholder="请输入JSON格式的body内容"
                      class="body-editor"
                      resize="none"
                      @input="updateBodyLineCount"
                    />
                  </div>
                  <div class="editor-hint">
                    <span class="material-symbols-outlined hint-icon">info</span>
                    <span class="hint-text">支持变量替换，如：${user.name}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- header配置 -->
            <div class="form-row">
              <label class="form-label">header配置</label>
              <div class="form-field">
                <!-- 当headers数组为空时，显示添加按钮 -->
                <div v-if="form.headers.length === 0" class="add-config-button">
                  <el-button
                    type="primary"
                    link
                    @click="addHeader"
                    class="add-btn"
                  >
                    <span class="material-symbols-outlined">add</span>
                    header参数
                  </el-button>
                </div>

                <!-- 当headers数组不为空时，直接显示列表 -->
                <div v-if="form.headers.length > 0" class="config-editor-section">
                  <div class="editor-header">
                    <span class="editor-title">Header配置列表</span>
                    <span class="editor-count">共 {{ form.headers.length }} 个header</span>
                  </div>
                  <div class="headers-editor-container">
                    <div
                      v-for="(header, index) in form.headers"
                      :key="index"
                      class="header-item"
                    >
                      <div class="item-row">
                        <div class="item-field">
                          <label class="item-label">Key</label>
                          <el-input
                            v-model="header.key"
                            placeholder="例如: Content-Type"
                            class="item-input"
                          />
                        </div>
                        <div class="item-field">
                          <label class="item-label">Value</label>
                          <el-input
                            v-model="header.value"
                            placeholder="例如: application/json"
                            class="item-input"
                          />
                        </div>
                        <div class="item-actions">
                          <el-button
                            type="danger"
                            link
                            @click="removeHeader(index)"
                            class="remove-btn"
                          >
                            <span class="material-symbols-outlined">delete</span>
                          </el-button>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="editor-actions">
                    <el-button
                      type="primary"
                      link
                      @click="addHeader"
                      class="add-item-btn"
                    >
                      <span class="material-symbols-outlined">add</span>
                      添加header参数
                    </el-button>
                  </div>
                  <div class="editor-hint">
                    <span class="material-symbols-outlined hint-icon">info</span>
                    <span class="hint-text">添加HTTP请求头，支持变量替换</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- query配置 -->
            <div class="form-row">
              <label class="form-label">query配置</label>
              <div class="form-field">
                <!-- 当params数组为空时，显示添加按钮 -->
                <div v-if="form.params.length === 0" class="add-config-button">
                  <el-button
                    type="primary"
                    link
                    @click="addParam"
                    class="add-btn"
                  >
                    <span class="material-symbols-outlined">add</span>
                    query参数
                  </el-button>
                </div>

                <!-- 当params数组不为空时，直接显示列表 -->
                <div v-if="form.params.length > 0" class="config-editor-section">
                  <div class="editor-header">
                    <span class="editor-title">Query参数配置列表</span>
                    <span class="editor-count">共 {{ form.params.length }} 个参数</span>
                  </div>
                  <div class="params-editor-container">
                    <div
                      v-for="(param, index) in form.params"
                      :key="index"
                      class="param-item"
                    >
                      <div class="item-row">
                        <div class="item-field">
                          <label class="item-label">Key</label>
                          <el-input
                            v-model="param.key"
                            placeholder="例如: page"
                            class="item-input"
                          />
                        </div>
                        <div class="item-field">
                          <label class="item-label">Value</label>
                          <el-input
                            v-model="param.value"
                            placeholder="例如: 1"
                            class="item-input"
                          />
                        </div>
                        <div class="item-actions">
                          <el-button
                            type="danger"
                            link
                            @click="removeParam(index)"
                            class="remove-btn"
                          >
                            <span class="material-symbols-outlined">delete</span>
                          </el-button>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="editor-actions">
                    <el-button
                      type="primary"
                      link
                      @click="addParam"
                      class="add-item-btn"
                    >
                      <span class="material-symbols-outlined">add</span>
                      添加query参数
                    </el-button>
                  </div>
                  <div class="editor-hint">
                    <span class="material-symbols-outlined hint-icon">info</span>
                    <span class="hint-text">添加URL查询参数，支持变量替换</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 自定义请求处理脚本 -->
            <div class="form-row">
              <label class="form-label">自定义请求处理脚本</label>
              <div class="form-field">
                <el-switch
                  v-model="form.enableRequestScript"
                  active-text="启用"
                  inactive-text="禁用"
                />
              </div>
            </div>

            <!-- 成功响应配置 -->
            <div class="form-row">
              <label class="form-label">成功响应配置</label>
              <div class="form-field">
                <!-- 当successResponseConfig数组为空时，显示添加按钮 -->
                <div v-if="form.successResponseConfig.length === 0" class="add-config-button">
                  <el-button
                    type="primary"
                    link
                    @click="addSuccessResponseConfig"
                    class="add-btn"
                  >
                    <span class="material-symbols-outlined">add</span>
                    成功规则
                  </el-button>
                </div>

                <!-- 当successResponseConfig数组不为空时，直接显示列表 -->
                <div v-if="form.successResponseConfig.length > 0" class="config-editor-section">
                  <div class="editor-header">
                    <span class="editor-title">成功响应配置规则</span>
                    <span class="editor-count">共 {{ form.successResponseConfig.length }} 条规则</span>
                  </div>
                  <div class="response-config-editor-container">
                    <div
                      v-for="(rule, index) in form.successResponseConfig"
                      :key="index"
                      class="response-rule-item"
                    >
                      <div class="rule-header">
                        <span class="rule-title">规则 {{ index + 1 }}</span>
                        <el-button
                          type="danger"
                          link
                          @click="removeSuccessResponseConfig(index)"
                          class="remove-rule-btn"
                        >
                          <span class="material-symbols-outlined">delete</span>
                          删除规则
                        </el-button>
                      </div>
                      <div class="rule-fields">
                        <div class="rule-field">
                          <label class="rule-label">JSON Path</label>
                          <el-input
                            v-model="rule.jsonPath"
                            placeholder="例如: $.code"
                            class="rule-input"
                          />
                        </div>
                        <div class="rule-field">
                          <label class="rule-label">操作符</label>
                          <el-select
                            v-model="rule.operator"
                            placeholder="选择操作符"
                            class="rule-select"
                          >
                            <el-option label="=" value="=" />
                            <el-option label="!=" value="!=" />
                          </el-select>
                        </div>
                        <div class="rule-field">
                          <label class="rule-label">比较值</label>
                          <el-input
                            v-model="rule.value"
                            placeholder="例如: 0"
                            class="rule-input"
                          />
                        </div>
                        <div class="rule-field full-width">
                          <label class="rule-label">消息描述</label>
                          <el-input
                            v-model="rule.message"
                            placeholder="例如: 外呼量、已读量"
                            class="rule-input"
                          />
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="editor-actions">
                    <el-button
                      type="primary"
                      link
                      @click="addSuccessResponseConfig"
                      class="add-item-btn"
                    >
                      <span class="material-symbols-outlined">add</span>
                      添加成功规则
                    </el-button>
                  </div>
                  <div class="editor-hint">
                    <span class="material-symbols-outlined hint-icon">info</span>
                    <span class="hint-text">配置成功响应的判断规则，基于JSON Path提取响应字段</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 失败响应配置 -->
            <div class="form-row">
              <label class="form-label">失败响应配置</label>
              <div class="form-field">
                <!-- 当failureResponseConfig数组为空时，显示添加按钮 -->
                <div v-if="form.failureResponseConfig.length === 0" class="add-config-button">
                  <el-button
                    type="primary"
                    link
                    @click="addFailureResponseConfig"
                    class="add-btn"
                  >
                    <span class="material-symbols-outlined">add</span>
                    失败规则
                  </el-button>
                </div>

                <!-- 当failureResponseConfig数组不为空时，直接显示列表 -->
                <div v-if="form.failureResponseConfig.length > 0" class="config-editor-section">
                  <div class="editor-header">
                    <span class="editor-title">失败响应配置规则</span>
                    <span class="editor-count">共 {{ form.failureResponseConfig.length }} 条规则</span>
                  </div>
                  <div class="response-config-editor-container">
                    <div
                      v-for="(rule, index) in form.failureResponseConfig"
                      :key="index"
                      class="response-rule-item"
                    >
                      <div class="rule-header">
                        <span class="rule-title">规则 {{ index + 1 }}</span>
                        <el-button
                          type="danger"
                          link
                          @click="removeFailureResponseConfig(index)"
                          class="remove-rule-btn"
                        >
                          <span class="material-symbols-outlined">delete</span>
                          删除规则
                        </el-button>
                      </div>
                      <div class="rule-fields">
                        <div class="rule-field">
                          <label class="rule-label">JSON Path</label>
                          <el-input
                            v-model="rule.jsonPath"
                            placeholder="例如: $.code"
                            class="rule-input"
                          />
                        </div>
                        <div class="rule-field">
                          <label class="rule-label">操作符</label>
                          <el-select
                            v-model="rule.operator"
                            placeholder="选择操作符"
                            class="rule-select"
                          >
                            <el-option label="=" value="=" />
                            <el-option label="!=" value="!=" />
                          </el-select>
                        </div>
                        <div class="rule-field">
                          <label class="rule-label">比较值</label>
                          <el-input
                            v-model="rule.value"
                            placeholder="例如: 1"
                            class="rule-input"
                          />
                        </div>
                        <div class="rule-field full-width">
                          <label class="rule-label">消息描述</label>
                          <el-input
                            v-model="rule.message"
                            placeholder="例如: 送达失败"
                            class="rule-input"
                          />
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="editor-actions">
                    <el-button
                      type="primary"
                      link
                      @click="addFailureResponseConfig"
                      class="add-item-btn"
                    >
                      <span class="material-symbols-outlined">add</span>
                      添加失败规则
                    </el-button>
                  </div>
                  <div class="editor-hint">
                    <span class="material-symbols-outlined hint-icon">info</span>
                    <span class="hint-text">配置失败响应的判断规则，基于JSON Path提取响应字段</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 自定义响应处理脚本 -->
            <div class="form-row">
              <label class="form-label">自定义响应处理脚本</label>
              <div class="form-field">
                <el-switch
                  v-model="form.enableResponseScript"
                  active-text="启用"
                  inactive-text="禁用"
                />
              </div>
            </div>

            <!-- 分隔线 -->
            <div class="form-row-divider">
              <div class="divider"></div>
            </div>

            <!-- 未响应重发 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>未响应重发
                <el-tooltip content="未收到响应时是否重发">
                  <span class="material-symbols-outlined help-icon">help</span>
                </el-tooltip>
              </label>
              <div class="form-field">
                <el-radio-group v-model="form.enableResend" class="radio-group">
                  <el-radio :label="true">是</el-radio>
                  <el-radio :label="false">否</el-radio>
                </el-radio-group>
              </div>
            </div>

            <!-- 最大重试次数 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>最大重试次数
              </label>
              <div class="form-field">
                <el-input-number
                  v-model="form.maxRetryCount"
                  :min="0"
                  :max="10"
                  class="custom-number-input"
                />
              </div>
            </div>

            <!-- 超时重试时间(ms) -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>超时重试时间(ms)
                <el-tooltip content="超时后重试的等待时间">
                  <span class="material-symbols-outlined help-icon">help</span>
                </el-tooltip>
              </label>
              <div class="form-field">
                <el-input-number
                  v-model="form.retryInterval"
                  :min="1000"
                  :max="30000"
                  :step="1000"
                  class="custom-number-input"
                >
                  <template #append>毫秒</template>
                </el-input-number>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 回执配置 -->
      <section class="config-section" id="receipt-config">
        <div class="section-header" @click="toggleSection('receipt')">
          <div class="section-header-left">
            <span class="material-symbols-outlined section-icon">
              {{ expandedSections.receipt ? 'expand_more' : 'chevron_right' }}
            </span>
            <h2 class="section-title">回执配置</h2>
          </div>
          <div class="section-header-right">
            <span class="enable-label">启用</span>
            <el-switch
              v-model="form.enableReceipt"
              @change="onReceiptToggle"
            />
          </div>
        </div>

        <div v-if="expandedSections.receipt && form.enableReceipt" class="section-content">
          <div class="form-grid">
            <!-- 是否使用标准webhook回执上报 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>是否使用标准webhook回执上报
              </label>
              <div class="form-field">
                <el-radio-group v-model="form.useStandardReceipt" class="radio-group">
                  <el-radio :label="true">是</el-radio>
                  <el-radio :label="false">否</el-radio>
                </el-radio-group>
              </div>
            </div>

            <!-- 回执类型 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>回执类型
              </label>
              <div class="form-field">
                <el-radio-group v-model="form.receiptType" class="radio-group">
                  <el-radio label="detail">明细类型</el-radio>
                  <el-radio label="summary">统计类型</el-radio>
                </el-radio-group>
              </div>
            </div>

            <!-- 是否批量 -->
            <div class="form-row">
              <label class="form-label">是否批量</label>
              <div class="form-field">
                <el-radio-group v-model="form.isBatchReceipt" class="radio-group">
                  <el-radio :label="true">是</el-radio>
                  <el-radio :label="false">否</el-radio>
                </el-radio-group>
              </div>
            </div>

            <!-- 明细数组的jsonPath -->
            <div class="form-row">
              <label class="form-label">明细数组的jsonPath</label>
              <div class="form-field">
                <el-input
                  v-model="form.detailJsonPath"
                  placeholder="例如: $.data.msg_id"
                  clearable
                  class="custom-input"
                />
              </div>
            </div>

            <!-- 消息ID在回执中的jsonPath -->
            <div class="form-row">
              <label class="form-label">消息ID在回执中的jsonPath</label>
              <div class="form-field">
                <el-input
                  v-model="form.messageIdJsonPath"
                  placeholder="例如: $.data.msg_id"
                  clearable
                  class="custom-input"
                />
              </div>
            </div>

            <!-- 消息上行方式 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>消息上行方式
              </label>
              <div class="form-field">
                <el-radio-group v-model="form.receiptForwardMethod" class="radio-group">
                  <el-radio label="custom">自定义回执</el-radio>
                  <el-radio label="polling">主动轮询</el-radio>
                </el-radio-group>
              </div>
            </div>

            <!-- 回执方式 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>回执方式
              </label>
              <div class="form-field">
                <el-radio-group v-model="form.receiptMethod" class="radio-group">
                  <el-radio label="http">Http接口</el-radio>
                  <el-radio label="mq">消息队列</el-radio>
                </el-radio-group>
              </div>
            </div>

            <!-- 批量回执方式 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>批量回执方式
              </label>
              <div class="form-field">
                <el-radio-group v-model="form.batchReceiptMethod" class="radio-group">
                  <el-radio label="messageId">基于消息ID</el-radio>
                  <el-radio label="timedPolling">定时触发轮询</el-radio>
                  <el-radio label="batchId">基于批次ID轮询</el-radio>
                  <el-radio label="taskId">基于任务ID</el-radio>
                  <el-radio label="webhookRequest">基于webhook请求</el-radio>
                </el-radio-group>
              </div>
            </div>

            <!-- 消息处理和通道判定脚本 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>消息处理和通道判定脚本
              </label>
              <div class="form-field">
                <el-switch
                  v-model="form.enableMessageProcessingScript"
                  active-text="启用"
                  inactive-text="禁用"
                />
              </div>
            </div>

            <!-- 通道响应生成脚本 -->
            <div class="form-row">
              <label class="form-label">
                <span class="required">*</span>通道响应生成脚本
              </label>
              <div class="form-field">
                <el-switch
                  v-model="form.enableChannelResponseScript"
                  active-text="启用"
                  inactive-text="禁用"
                />
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 表单操作按钮 -->
      <div class="form-actions">
        <el-button
          class="test-btn"
          @click="handleTest"
        >
          配合测试
        </el-button>
        <el-button
          type="primary"
          :loading="submitting"
          @click="submitForm"
          class="submit-btn"
        >
          保存并提交
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { webhookClientService } from '@services/webhookClient.service'

const router = useRouter()
const route = useRoute()

// 响应配置接口
interface ResponseConfigRule {
  jsonPath: string
  operator: '=' | '!='
  value: string
  message: string
}

// 页面标题
const pageTitle = computed(() => {
  return route.params.id ? '编辑 Webhook' : '新建 Webhook'
})

// 编辑器展开状态（仅body需要，其他基于数据是否存在自动显示）
const showBodyEditor = ref(false)

// body行数统计
const bodyLineCount = ref(1)

// 展开状态管理
const expandedSections = reactive({
  basic: true,
  request: true,
  receipt: true
})

const toggleSection = (section: keyof typeof expandedSections) => {
  expandedSections[section] = !expandedSections[section]
}

// 表单状态
const submitting = ref(false)

// 表单数据 - 扩展现有表单字段
const form = reactive({
  // 基础配置
  name: '',
  type: 'general',
  description: '',
  enabled: true,

  // Webhook请求响应配置
  accessMethod: 'http',
  url: '',
  authMethod: 'none',
  qpsLimit: 800,
  targetId: '',
  sendingMethod: 'single',
  method: 'POST',
  contentType: 'application/json',
  enableRequestScript: false,
  enableResponseScript: false,
  enableResend: false,
  maxRetryCount: 3,
  retryInterval: 3000,

  // 重试相关（现有字段）
  enableRetry: false,
  timeout: 30000,

  // 请求配置（现有字段）
  headers: [] as Array<{ key: string; value: string }>,
  body: '',
  params: [] as Array<{ key: string; value: string }>,

  // 响应解析（现有字段）
  enableParsing: false,
  parsingRules: [] as Array<{
    path: string
    name: string
    type: string
    defaultValue: string
  }>,
  enableAsync: false,
  callbackUrl: '',
  callbackTimeout: 30000,

  // 回执配置
  enableReceipt: false,
  useStandardReceipt: false,
  receiptType: 'detail',
  isBatchReceipt: false,
  detailJsonPath: '',
  messageIdJsonPath: '',
  receiptForwardMethod: 'custom',
  receiptMethod: 'http',
  batchReceiptMethod: 'messageId',
  enableMessageProcessingScript: false,
  enableChannelResponseScript: false,

  // 成功/失败响应配置
  successResponseConfig: [] as ResponseConfigRule[],
  failureResponseConfig: [] as ResponseConfigRule[],

  // 鉴权配置
  authenticationConfig: {
    enabled: false,
    algorithm: 'md5_32',
    secret: '',
    signaturePosition: 'header', // header 或 query
    signatureKey: 'signature',
    customScript: ''
  },

  // Basic Auth配置
  basicAuth: {
    username: '',
    password: ''
  },

  // OAuth2配置
  oauth2: {
    grantType: 'client_credentials',
    clientId: '',
    clientSecret: '',
    tokenUrl: '',
    scope: ''
  }
})

// 导航
const goToList = () => {
  router.push({ name: 'WebhookClients' })
}

// 操作函数
const startBodyEditing = () => {
  showBodyEditor.value = true
}

const cancelBodyEditing = () => {
  showBodyEditor.value = false
  // 如果body为空，清空内容
  if (!form.body?.trim()) {
    form.body = ''
  }
}

const updateBodyLineCount = () => {
  if (!form.body) {
    bodyLineCount.value = 1
    return
  }
  bodyLineCount.value = form.body.split('\n').length
}

const parseBodyJson = () => {
  try {
    if (form.body) {
      const parsed = JSON.parse(form.body)
      form.body = JSON.stringify(parsed, null, 2)
      updateBodyLineCount()
      ElMessage.success('JSON格式正确，已美化')
    } else {
      ElMessage.warning('请输入JSON内容')
    }
  } catch (error) {
    ElMessage.error('JSON格式错误，请检查')
  }
}

const addHeader = () => {
  form.headers.push({ key: '', value: '' })
}

const addParam = () => {
  form.params.push({ key: '', value: '' })
}

const removeHeader = (index: number) => {
  form.headers.splice(index, 1)
}

const removeParam = (index: number) => {
  form.params.splice(index, 1)
}

const addSuccessResponseConfig = () => {
  form.successResponseConfig.push({
    jsonPath: '',
    operator: '=',
    value: '',
    message: ''
  })
}

const addFailureResponseConfig = () => {
  form.failureResponseConfig.push({
    jsonPath: '',
    operator: '=',
    value: '',
    message: ''
  })
}

const removeSuccessResponseConfig = (index: number) => {
  form.successResponseConfig.splice(index, 1)
}

const removeFailureResponseConfig = (index: number) => {
  form.failureResponseConfig.splice(index, 1)
}

const onReceiptToggle = (value: boolean) => {
  if (value) {
    expandedSections.receipt = true
  }
}

// 测试
const handleTest = () => {
  // TODO: 实现配合测试功能
  ElMessage.info('配合测试功能开发中')
}

// 表单提交
const submitForm = async () => {
  submitting.value = true
  try {
    // 准备请求数据，兼容现有接口
    const requestData = {
      // 现有字段
      name: form.name,
      description: form.description || null,
      enabled: form.enabled,
      method: form.method,
      url: form.url,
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
      callbackTimeout: form.enableAsync && form.callbackTimeout ? form.callbackTimeout : null,

      // 新字段（需要后端支持）
      type: form.type,
      accessMethod: form.accessMethod,
      authMethod: form.authMethod,
      qpsLimit: form.qpsLimit,
      targetId: form.targetId,
      sendingMethod: form.sendingMethod,
      enableRequestScript: form.enableRequestScript,
      enableResponseScript: form.enableResponseScript,
      enableResend: form.enableResend,
      enableReceipt: form.enableReceipt,
      useStandardReceipt: form.useStandardReceipt,
      receiptType: form.receiptType,
      isBatchReceipt: form.isBatchReceipt,
      detailJsonPath: form.detailJsonPath,
      messageIdJsonPath: form.messageIdJsonPath,
      receiptForwardMethod: form.receiptForwardMethod,
      receiptMethod: form.receiptMethod,
      batchReceiptMethod: form.batchReceiptMethod,
      enableMessageProcessingScript: form.enableMessageProcessingScript,
      enableChannelResponseScript: form.enableChannelResponseScript,

      // 鉴权配置
      authenticationConfig: (() => {
        switch (form.authMethod) {
          case 'key':
            return JSON.stringify({
              ...form.authenticationConfig,
              enabled: true  // 当选择秘钥鉴权时，自动启用
            });
          case 'basic':
            return JSON.stringify({
              enabled: true,
              type: 'basic',
              username: form.basicAuth.username,
              password: form.basicAuth.password
            });
          case 'oauth':
            return JSON.stringify({
              enabled: true,
              type: 'oauth2',
              grantType: form.oauth2.grantType,
              clientId: form.oauth2.clientId,
              clientSecret: form.oauth2.clientSecret,
              tokenUrl: form.oauth2.tokenUrl,
              scope: form.oauth2.scope
            });
          default:
            return null;
        }
      })(),

      // 响应配置字段
      successResponseConfig: form.successResponseConfig.length > 0 ? form.successResponseConfig : null,
      failureResponseConfig: form.failureResponseConfig.length > 0 ? form.failureResponseConfig : null
    }

    console.log('提交数据:', requestData)

    const clientId = route.params.id as string
    let response

    if (clientId) {
      // 更新现有客户端
      response = await webhookClientService.updateClient(clientId, requestData)
    } else {
      // 创建新客户端
      response = await webhookClientService.createClient(requestData)
    }

    if (response.code === 200) {
      ElMessage.success(clientId ? '配置更新成功' : '配置创建成功')
      goToList()
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error: any) {
    console.error('表单提交失败:', error)
    ElMessage.error(error.message || '网络错误，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// 初始化数据
const fetchClientData = async () => {
  const clientId = route.params.id as string
  if (!clientId) return

  try {
    const response = await webhookClientService.getClientById(clientId)
    if (response.code === 200 && response.data) {
      const clientData = response.data

      // 映射现有字段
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
        headers: clientData.headers || [],
        contentType: clientData.contentType,
        body: clientData.body || '',
        params: clientData.params || [],
        enableParsing: clientData.enableParsing,
        parsingRules: clientData.parsingRules || [],
        enableAsync: clientData.enableAsync,
        callbackUrl: clientData.callbackUrl || '',
        callbackTimeout: clientData.callbackTimeout || 30000,
        successResponseConfig: clientData.successResponseConfig || [],
        failureResponseConfig: clientData.failureResponseConfig || []
      })

      // 映射鉴权配置
      if (clientData.authenticationConfig) {
        try {
          const authConfig = JSON.parse(clientData.authenticationConfig)
          if (authConfig.enabled) {
            if (authConfig.type === 'basic') {
              form.authMethod = 'basic'
              form.basicAuth = {
                username: authConfig.username || '',
                password: authConfig.password || ''
              }
            } else if (authConfig.type === 'oauth2') {
              form.authMethod = 'oauth'
              form.oauth2 = {
                grantType: authConfig.grantType || 'client_credentials',
                clientId: authConfig.clientId || '',
                clientSecret: authConfig.clientSecret || '',
                tokenUrl: authConfig.tokenUrl || '',
                scope: authConfig.scope || ''
              }
            } else {
              // 默认为秘钥鉴权
              form.authMethod = 'key'
              form.authenticationConfig = {
                ...form.authenticationConfig,
                ...authConfig
              }
            }
          }
        } catch (error) {
          console.error('解析鉴权配置失败:', error)
        }
      }

      // TODO: 映射其他新字段（需要后端支持）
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
.webhook-client-edit-view {
  padding: 24px;
  max-width: 1200px;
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

.edit-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

// 配置部分
.config-section {
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  overflow: hidden;
}

.section-header {
  display: flex;
  align-items: center;
  padding: 16px 24px;
  background: var(--el-fill-color-light);
  border-bottom: 1px solid var(--el-border-color-light);
  cursor: pointer;
  user-select: none;

  .section-header-left {
    display: flex;
    align-items: center;
    flex: 1;
  }

  .section-header-right {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .section-icon {
    font-size: 20px;
    color: var(--el-text-color-secondary);
    margin-right: 8px;
    transition: transform 0.2s;
  }

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin: 0;
  }

  .enable-label {
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  &:hover {
    background: var(--el-fill-color-lighter);
  }
}

.section-content {
  padding: 24px;
}

// 表单网格布局
.form-grid {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.form-row {
  display: grid;
  grid-template-columns: 160px 1fr;
  gap: 16px;
  align-items: center;

  @media (max-width: 768px) {
    grid-template-columns: 1fr;
    gap: 8px;
  }
}

.form-row-divider {
  grid-column: 1 / -1;
  padding: 16px 0;

  .divider {
    height: 1px;
    background: var(--el-border-color);
  }
}

.form-label {
  font-size: 14px;
  color: var(--el-text-color-primary);
  text-align: right;
  font-weight: 500;

  @media (max-width: 768px) {
    text-align: left;
  }

  .required {
    color: var(--el-color-danger);
    margin-right: 4px;
  }

  .help-icon {
    font-size: 16px;
    color: var(--el-text-color-placeholder);
    margin-left: 4px;
    vertical-align: middle;
    cursor: help;
  }
}

.form-field {
  .custom-input,
  .custom-select,
  .custom-number-input {
    width: 100%;
    max-width: 400px;
  }

  .radio-group {
    display: flex;
    gap: 24px;
    flex-wrap: wrap;
  }
}

// 表单操作按钮
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 24px;
  border-top: 1px solid var(--el-border-color-light);
  margin-top: 24px;

  .test-btn {
    border-color: var(--el-color-primary);
    color: var(--el-color-primary);

    &:hover {
      background: var(--el-color-primary-light-9);
    }
  }

  .submit-btn {
    min-width: 120px;
  }
}

// 编辑器样式
.config-editor-toggle {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;

  .toggle-btn {
    font-weight: 500;
  }

  .add-item-btn {
    font-weight: 400;
  }
}

.config-editor-section {
  border: 1px solid var(--el-border-color-light);
  border-radius: 6px;
  padding: 16px;
  margin-top: 12px;
  background: var(--el-fill-color-lighter);
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;

  .editor-title {
    font-size: 14px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  .editor-count {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }
}

.body-editor-container {
  display: flex;
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  overflow: hidden;
  background: var(--el-bg-color);

  .editor-line-numbers {
    width: 40px;
    background: var(--el-fill-color-light);
    border-right: 1px solid var(--el-border-color);
    padding: 8px 4px;
    font-family: monospace;
    font-size: 12px;
    color: var(--el-text-color-placeholder);
    text-align: right;
    user-select: none;

    .line-number {
      line-height: 1.5;
    }
  }

  .body-editor {
    flex: 1;
    border: none;
    font-family: monospace;
    font-size: 13px;
    line-height: 1.5;

    :deep(.el-textarea__inner) {
      border: none;
      border-radius: 0;
      padding: 8px;
      font-family: monospace;
      resize: none;
    }
  }
}

.headers-editor-container,
.params-editor-container,
.response-config-editor-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.header-item,
.param-item,
.response-rule-item {
  border: 1px solid var(--el-border-color);
  border-radius: 6px;
  padding: 16px;
  background: var(--el-bg-color);

  .item-row,
  .rule-fields {
    display: grid;
    grid-template-columns: 1fr 1fr auto;
    gap: 12px;
    align-items: start;

    @media (max-width: 768px) {
      grid-template-columns: 1fr;
    }
  }

  .rule-fields {
    grid-template-columns: repeat(3, 1fr) 2fr;

    .rule-field.full-width {
      grid-column: 1 / -1;
    }

    @media (max-width: 768px) {
      grid-template-columns: 1fr;

      .rule-field.full-width {
        grid-column: 1;
      }
    }
  }

  .item-field,
  .rule-field {
    display: flex;
    flex-direction: column;
    gap: 6px;

    .item-label,
    .rule-label {
      font-size: 12px;
      font-weight: 500;
      color: var(--el-text-color-secondary);
    }

    .item-input,
    .rule-input,
    .rule-select {
      width: 100%;
    }
  }

  .item-actions {
    display: flex;
    align-items: center;
    padding-top: 24px;

    .remove-btn {
      color: var(--el-color-danger);
    }
  }

  .rule-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid var(--el-border-color-light);

    .rule-title {
      font-size: 14px;
      font-weight: 600;
      color: var(--el-text-color-primary);
    }

    .remove-rule-btn {
      color: var(--el-color-danger);
      font-size: 12px;
    }
  }
}

.editor-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 16px;
  padding: 12px;
  background: var(--el-color-primary-light-9);
  border-radius: 4px;
  border: 1px solid var(--el-color-primary-light-8);

  .hint-icon {
    font-size: 16px;
    color: var(--el-color-primary);
  }

  .hint-text {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }
}

.form-hint {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
  line-height: 1.4;
}

.empty-editor-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px 16px;
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  margin-top: 12px;
  background: var(--el-fill-color-lighter);

  .empty-icon {
    font-size: 32px;
    color: var(--el-text-color-placeholder);
    margin-bottom: 12px;
  }

  .empty-text {
    font-size: 13px;
    color: var(--el-text-color-secondary);
    text-align: center;
  }
}

// 添加配置按钮样式
.add-config-button {
  margin-bottom: 12px;

  .add-btn {
    font-weight: 500;

    .material-symbols-outlined {
      font-size: 18px;
      margin-right: 4px;
      vertical-align: middle;
    }
  }
}

// 编辑器操作按钮区域
.editor-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--el-border-color-light);

  .add-item-btn {
    font-weight: 400;

    .material-symbols-outlined {
      font-size: 16px;
      margin-right: 4px;
      vertical-align: middle;
    }
  }
}

// 编辑器头部操作按钮
.editor-header .editor-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  padding: 0;
  border: none;

  .parse-btn,
  .cancel-btn {
    font-size: 12px;
  }
}

// 响应式调整
@media (max-width: 768px) {
  .webhook-client-edit-view {
    padding: 16px;
  }

  .section-header,
  .section-content {
    padding: 16px;
  }

  .form-actions {
    flex-direction: column;

    .test-btn,
    .submit-btn {
      width: 100%;
    }
  }

  .config-editor-toggle {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .header-item .item-row,
  .param-item .item-row,
  .response-rule-item .rule-fields {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .item-actions {
    padding-top: 12px;
    justify-content: flex-end;
  }

  .add-config-button {
    margin-bottom: 16px;
  }

  .editor-actions {
    flex-direction: column;
    align-items: flex-end;
    gap: 8px;
    margin-top: 12px;
    padding-top: 12px;
  }

  .editor-header .editor-actions {
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: flex-end;
  }
}
</style>