#!/bin/bash

# Webhook 服务构建脚本
# 用法: ./scripts/build.sh [backend|frontend|all]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 构建后端
build_backend() {
    log_info "开始构建后端..."
    cd backend

    # 清理并打包
    mvn clean package -DskipTests

    # 检查构建结果
    if [ -f "target/webhook-backend-*.jar" ]; then
        log_info "后端构建成功"
        # 复制最新构建的jar文件
        latest_jar=$(ls -t target/webhook-backend-*.jar | head -1)
        cp "$latest_jar" ../dist/webhook-backend.jar
    else
        log_error "后端构建失败"
        exit 1
    fi

    cd ..
}

# 构建前端
build_frontend() {
    log_info "开始构建前端..."
    cd frontend

    # 安装依赖（如果不存在）
    if [ ! -d "node_modules" ]; then
        log_info "安装前端依赖..."
        pnpm install
    fi

    # 构建
    pnpm build

    # 检查构建结果
    if [ -d "dist" ]; then
        log_info "前端构建成功"
        # 复制到dist目录
        rm -rf ../dist/frontend
        cp -r dist ../dist/frontend
    else
        log_error "前端构建失败"
        exit 1
    fi

    cd ..
}

# 创建dist目录
create_dist_dir() {
    if [ ! -d "dist" ]; then
        mkdir -p dist
        log_info "创建dist目录"
    fi
}

# 主函数
main() {
    target="${1:-all}"

    log_info "开始构建 Webhook 服务..."
    log_info "构建目标: $target"

    # 创建dist目录
    create_dist_dir

    case $target in
        backend)
            build_backend
            ;;
        frontend)
            build_frontend
            ;;
        all)
            build_backend
            build_frontend
            ;;
        *)
            log_error "无效的目标: $target"
            log_error "用法: $0 [backend|frontend|all]"
            exit 1
            ;;
    esac

    log_info "构建完成"
    log_info "输出目录: dist/"

    # 显示构建结果
    echo ""
    echo "构建结果:"
    if [ -f "dist/webhook-backend.jar" ]; then
        echo "  - 后端: dist/webhook-backend.jar"
    fi
    if [ -d "dist/frontend" ]; then
        echo "  - 前端: dist/frontend/"
    fi
}

# 执行主函数
main "$@"