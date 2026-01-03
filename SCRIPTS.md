# 开发脚本使用说明

本项目提供了多个开发脚本，用于简化开发流程。

## 脚本列表

### 1. `init.sh` - 初始化脚本

用于安装依赖项、准备环境、初始化数据库。

**用法：**
```bash
./init.sh [backend|frontend|database|all]
```

**参数：**
- `backend` - 仅初始化后端
- `frontend` - 仅初始化前端
- `database` - 仅初始化数据库
- `all` - 初始化所有（默认）

**功能：**
- 检查系统依赖（Java、Maven、Node.js）
- 安装后端 Maven 依赖
- 安装前端依赖（pnpm 或 npm）
- 初始化数据库
- 创建日志目录
- 创建配置文件
- 设置脚本可执行权限

**示例：**
```bash
# 初始化所有
./init.sh

# 仅初始化后端
./init.sh backend

# 仅初始化前端
./init.sh frontend

# 仅初始化数据库
./init.sh database
```

---

### 2. `qa.sh` - 质量保证脚本

用于运行编译、linter、格式化、测试等验证步骤。

**用法：**
```bash
./qa.sh [backend|frontend|all|--force]
```

**参数：**
- `backend` - 仅检查后端
- `frontend` - 仅检查前端
- `all` - 检查所有（默认）
- `--force` - 强制执行（即使没有代码更改）

**功能：**

**后端检查：**
- ✅ 编译检查
- ✅ 代码风格检查 (Checkstyle)
- ✅ 代码格式检查 (Spotless)
- ✅ 代码质量检查 (PMD)
- ✅ 单元测试

**前端检查：**
- ✅ TypeScript 类型检查
- ✅ ESLint 代码检查
- ✅ Prettier 格式检查
- ✅ 单元测试
- ✅ 构建检查

**智能检测：**
- 如果没有代码更改，自动跳过检查
- 如果检查失败，尝试自动修复（格式化、lint fix）

**示例：**
```bash
# 检查所有
./qa.sh

# 仅检查后端
./qa.sh backend

# 仅检查前端
./qa.sh frontend

# 强制执行（即使没有代码更改）
./qa.sh --force
```

---

### 3. `dev-start.sh` - 启动开发服务器

启动后端和前端开发服务器。

**用法：**
```bash
./dev-start.sh
```

**功能：**
- 编译后端
- 启动后端服务（端口 8080）
- 启动前端服务（端口 5173）
- 创建日志目录
- 保存进程 PID

**访问地址：**
- 前端: http://localhost:5173
- 后端API: http://localhost:8080
- API文档: http://localhost:8080/swagger-ui.html

**日志：**
- 后端日志: `logs/backend.log`
- 前端日志: `logs/frontend.log`

---

### 4. `dev-stop.sh` - 停止开发服务器

停止后端和前端开发服务器。

**用法：**
```bash
./dev-stop.sh
```

**功能：**
- 检查端口占用（8080、5173）
- 自动停止包含 "webhook" 的进程
- 列出所有 webhook 相关进程
- 清理残留进程

**安全特性：**
- 只停止包含 "webhook" 的进程
- 显示进程详细信息
- 自动过滤无关进程

---

### 5. `dev-restart.sh` - 重启开发服务器

重启后端和前端开发服务器。

**用法：**
```bash
./dev-restart.sh
```

**功能：**
- 调用 `dev-stop.sh` 停止服务
- 调用 `dev-start.sh` 启动服务

---

## 典型工作流程

### 首次设置

```bash
# 1. 初始化项目
./init.sh

# 2. 启动开发服务器
./dev-start.sh
```

### 日常开发

```bash
# 1. 启动开发服务器
./dev-start.sh

# 2. 进行代码修改...

# 3. 运行质量检查
./qa.sh

# 4. 如果检查通过，提交代码
git add .
git commit -m "your commit message"

# 5. 停止服务
./dev-stop.sh
```

### 仅修改后端

```bash
# 1. 仅检查后端
./qa.sh backend

# 2. 重启后端服务
./dev-stop.sh
./dev-start.sh
```

### 仅修改前端

```bash
# 1. 仅检查前端
./qa.sh frontend

# 2. 前端支持热重载，无需重启
```

## 注意事项

1. **首次使用**：必须先运行 `./init.sh` 初始化项目
2. **质量检查**：提交代码前必须运行 `./qa.sh` 确保代码质量
3. **端口占用**：确保端口 8080 和 5173 未被占用
4. **数据库**：确保 MySQL 服务正在运行
5. **依赖更新**：如果修改了依赖，重新运行 `./init.sh`

## 环境变量

可以通过环境变量配置数据库连接：

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_USER=root
export DB_PASSWORD=your_password
export DB_NAME=webhook
```

## 故障排查

### 后端启动失败

```bash
# 查看后端日志
tail -f logs/backend.log

# 检查端口占用
lsof -i:8080

# 重新初始化后端
./init.sh backend
```

### 前端启动失败

```bash
# 查看前端日志
tail -f logs/frontend.log

# 检查端口占用
lsof -i:5173

# 重新安装依赖
./init.sh frontend
```

### 数据库连接失败

```bash
# 检查 MySQL 是否运行
mysqladmin ping

# 重新初始化数据库
./init.sh database
```

## 脚本权限

所有脚本都已设置可执行权限。如果遇到权限问题：

```bash
chmod +x *.sh
```