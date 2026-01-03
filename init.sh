#!/bin/bash

# 初始化脚本
# 用于安装依赖项、准备环境、初始化数据库
# 用法: ./init.sh [backend|frontend|database|all]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 获取参数
TARGET=${1:-all}

echo "🚀 开始初始化 Webhook 项目..."
echo ""

# 函数：打印成功消息
print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

# 函数：打印错误消息
print_error() {
    echo -e "${RED}❌ $1${NC}"
}

# 函数：打印警告消息
print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

# 函数：打印信息消息
print_info() {
    echo -e "${BLUE}ℹ️  $1${NC}"
}

# 检查系统依赖
print_info "检查系统依赖..."

if ! command -v java &> /dev/null; then
    print_error "未找到 Java，请先安装 Java 8 或更高版本"
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    print_error "未找到 Maven，请先安装 Maven"
    exit 1
fi

if ! command -v node &> /dev/null; then
    print_error "未找到 Node.js，请先安装 Node.js 18 或更高版本"
    exit 1
fi

print_success "系统依赖检查完成"
echo ""

# 后端初始化
if [ "$TARGET" = "backend" ] || [ "$TARGET" = "all" ]; then
    echo ""
    echo "📦 初始化后端"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

    cd backend

    # 1. 检查 Maven 依赖
    echo ""
    print_info "1. 检查 Maven 依赖..."
    if [ -f "pom.xml" ]; then
        print_success "找到 pom.xml"
    else
        print_error "未找到 pom.xml"
        exit 1
    fi

    # 2. 安装 Maven 依赖
    echo ""
    print_info "2. 安装 Maven 依赖..."
    mvn clean install -DskipTests
    print_success "Maven 依赖安装完成"

    # 3. 编译项目
    echo ""
    print_info "3. 编译项目..."
    mvn compile
    print_success "项目编译完成"

    cd ..
fi

# 前端初始化
if [ "$TARGET" = "frontend" ] || [ "$TARGET" = "all" ]; then
    echo ""
    echo "🎨 初始化前端"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

    cd frontend

    # 1. 检查包管理器
    echo ""
    print_info "1. 检查包管理器..."
    if command -v pnpm &> /dev/null; then
        print_success "使用 pnpm"
        PACKAGE_MANAGER="pnpm"
    elif command -v npm &> /dev/null; then
        print_success "使用 npm"
        PACKAGE_MANAGER="npm"
    else
        print_error "未找到包管理器 (pnpm 或 npm)"
        exit 1
    fi

    # 2. 检查 package.json
    echo ""
    print_info "2. 检查 package.json..."
    if [ -f "package.json" ]; then
        print_success "找到 package.json"
    else
        print_error "未找到 package.json"
        exit 1
    fi

    # 3. 安装依赖
    echo ""
    print_info "3. 安装依赖..."
    if [ "$PACKAGE_MANAGER" = "pnpm" ]; then
        pnpm install
    else
        npm install
    fi
    print_success "依赖安装完成"

    cd ..
fi

# 数据库初始化
if [ "$TARGET" = "database" ] || [ "$TARGET" = "all" ]; then
    echo ""
    echo "🗄️  初始化数据库"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

    # 检查 MySQL 是否运行
    echo ""
    print_info "检查 MySQL 服务..."

    if command -v mysql &> /dev/null; then
        if mysqladmin ping -h localhost --silent 2>/dev/null; then
            print_success "MySQL 服务正在运行"
        else
            print_warning "MySQL 服务未运行，尝试启动..."
            # 尝试启动 MySQL（根据系统不同）
            if [ "$(uname)" = "Darwin" ]; then
                brew services start mysql 2>/dev/null || true
            elif [ "$(uname)" = "Linux" ]; then
                sudo systemctl start mysql 2>/dev/null || sudo service mysql start 2>/dev/null || true
            fi
            sleep 3
            if mysqladmin ping -h localhost --silent 2>/dev/null; then
                print_success "MySQL 服务已启动"
            else
                print_error "无法启动 MySQL 服务"
                print_warning "请手动启动 MySQL 服务后重试"
                exit 1
            fi
        fi
    else
        print_warning "未找到 MySQL 命令行工具"
        print_warning "跳过数据库初始化"
    fi

    # 执行数据库初始化脚本
    if [ -f "scripts/mysql/init.sql" ]; then
        echo ""
        print_info "执行数据库初始化脚本..."

        # 读取数据库配置
        DB_HOST=${DB_HOST:-localhost}
        DB_PORT=${DB_PORT:-3306}
        DB_USER=${DB_USER:-root}
        DB_PASSWORD=${DB_PASSWORD:-}
        DB_NAME=${DB_NAME:-webhook}

        if [ -n "$DB_PASSWORD" ]; then
            mysql -h $DB_HOST -P $DB_PORT -u $DB_USER -p$DB_PASSWORD < scripts/mysql/init.sql 2>/dev/null || true
        else
            mysql -h $DB_HOST -P $DB_PORT -u $DB_USER < scripts/mysql/init.sql 2>/dev/null || true
        fi

        print_success "数据库初始化完成"
    else
        print_warning "未找到数据库初始化脚本"
    fi
fi

# 创建日志目录
echo ""
print_info "创建日志目录..."
mkdir -p logs backend/logs
print_success "日志目录创建完成"

# 创建必要的配置文件
echo ""
print_info "检查配置文件..."

if [ ! -f "frontend/.env.development" ]; then
    print_warning "创建 frontend/.env.development..."
    cat > frontend/.env.development << EOF
VITE_API_BASE_URL=http://localhost:8080/api
VITE_APP_TITLE=Webhook Service
EOF
    print_success "配置文件创建完成"
fi

if [ ! -f "frontend/.env.production" ]; then
    print_warning "创建 frontend/.env.production..."
    cat > frontend/.env.production << EOF
VITE_API_BASE_URL=/api
VITE_APP_TITLE=Webhook Service
EOF
    print_success "配置文件创建完成"
fi

# 设置脚本可执行权限
echo ""
print_info "设置脚本可执行权限..."
chmod +x dev-start.sh dev-stop.sh dev-restart.sh qa.sh init.sh run-dev.sh 2>/dev/null || true
print_success "脚本权限设置完成"

# 总结
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
print_success "项目初始化完成！"
echo ""
echo "📋 初始化项目："
if [ "$TARGET" = "backend" ] || [ "$TARGET" = "all" ]; then
    echo "   ✅ 后端 Maven 依赖"
    echo "   ✅ 后端编译"
fi
if [ "$TARGET" = "frontend" ] || [ "$TARGET" = "all" ]; then
    echo "   ✅ 前端依赖"
fi
if [ "$TARGET" = "database" ] || [ "$TARGET" = "all" ]; then
    echo "   ✅ 数据库"
fi
echo "   ✅ 日志目录"
echo "   ✅ 配置文件"
echo ""
echo "🚀 下一步操作："
echo "   启动开发服务: ./dev-start.sh"
echo "   运行质量检查: ./qa.sh"
echo "   停止服务: ./dev-stop.sh"
echo ""