#!/bin/bash

# Webhook 服务启动脚本
# 用法: ./scripts/start.sh [local|docker|all]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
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

log_step() {
    echo -e "${BLUE}[STEP]${NC} $1"
}

# 检查依赖
check_dependencies() {
    log_step "检查系统依赖..."

    # 检查 Docker（如果使用docker模式）
    if [ "$1" = "docker" ] || [ "$1" = "all" ]; then
        if ! command -v docker &> /dev/null; then
            log_error "未找到 Docker，请先安装 Docker"
            exit 1
        fi

        if ! command -v docker-compose &> /dev/null; then
            log_error "未找到 docker-compose，请先安装 Docker Compose"
            exit 1
        fi

        log_info "Docker 版本: $(docker --version)"
        log_info "Docker Compose 版本: $(docker-compose --version)"
    fi

    # 检查 Java（如果使用local模式）
    if [ "$1" = "local" ] || [ "$1" = "all" ]; then
        if ! command -v java &> /dev/null; then
            log_error "未找到 Java，请先安装 Java 8 或更高版本"
            exit 1
        fi

        log_info "Java 版本: $(java -version 2>&1 | head -n 1)"
    fi

    # 检查 Node.js（如果使用local模式）
    if [ "$1" = "local" ] || [ "$1" = "all" ]; then
        if ! command -v node &> /dev/null; then
            log_error "未找到 Node.js，请先安装 Node.js"
            exit 1
        fi

        if ! command -v pnpm &> /dev/null; then
            log_warn "未找到 pnpm，将使用 npm"
        fi

        log_info "Node.js 版本: $(node --version)"
    fi
}

# 启动本地后端
start_backend_local() {
    log_step "启动本地后端服务..."

    cd backend

    # 检查是否已构建
    if [ ! -f "target/webhook-backend-*.jar" ]; then
        log_warn "后端未构建，开始构建..."
        mvn clean package -DskipTests
    fi

    # 获取最新jar文件
    latest_jar=$(ls -t target/webhook-backend-*.jar | head -1)

    # 启动服务
    log_info "启动后端服务: $latest_jar"
    nohup java -jar "$latest_jar" --spring.profiles.active=dev > ../logs/backend.log 2>&1 &

    backend_pid=$!
    echo $backend_pid > ../logs/backend.pid

    log_info "后端服务启动完成 (PID: $backend_pid)"
    log_info "日志文件: logs/backend.log"

    cd ..
}

# 启动本地前端
start_frontend_local() {
    log_step "启动本地前端服务..."

    cd frontend

    # 安装依赖（如果不存在）
    if [ ! -d "node_modules" ]; then
        log_info "安装前端依赖..."
        if command -v pnpm &> /dev/null; then
            pnpm install
        else
            npm install
        fi
    fi

    # 启动开发服务器
    log_info "启动前端开发服务器..."
    if command -v pnpm &> /dev/null; then
        nohup pnpm dev > ../logs/frontend.log 2>&1 &
    else
        nohup npm run dev > ../logs/frontend.log 2>&1 &
    fi

    frontend_pid=$!
    echo $frontend_pid > ../logs/frontend.pid

    log_info "前端服务启动完成 (PID: $frontend_pid)"
    log_info "日志文件: logs/frontend.log"

    cd ..
}

# 启动 Docker 服务
start_docker() {
    log_step "启动 Docker 服务..."

    # 检查 Docker Compose 文件
    if [ ! -f "docker-compose.yml" ]; then
        log_error "未找到 docker-compose.yml 文件"
        exit 1
    fi

    # 启动服务
    docker-compose up -d

    log_info "Docker 服务启动完成"
    log_info "使用 'docker-compose ps' 查看服务状态"
    log_info "使用 'docker-compose logs -f' 查看日志"
}

# 显示服务状态
show_status() {
    log_step "服务状态检查..."
    echo ""

    # 检查本地后端
    if [ -f "logs/backend.pid" ]; then
        backend_pid=$(cat logs/backend.pid)
        if ps -p $backend_pid > /dev/null 2>&1; then
            echo -e "后端服务: ${GREEN}运行中${NC} (PID: $backend_pid)"
        else
            echo -e "后端服务: ${RED}已停止${NC}"
        fi
    else
        echo -e "后端服务: ${YELLOW}未启动${NC}"
    fi

    # 检查本地前端
    if [ -f "logs/frontend.pid" ]; then
        frontend_pid=$(cat logs/frontend.pid)
        if ps -p $frontend_pid > /dev/null 2>&1; then
            echo -e "前端服务: ${GREEN}运行中${NC} (PID: $frontend_pid)"
        else
            echo -e "前端服务: ${RED}已停止${NC}"
        fi
    else
        echo -e "前端服务: ${YELLOW}未启动${NC}"
    fi

    # 检查 Docker 服务
    if command -v docker-compose &> /dev/null && [ -f "docker-compose.yml" ]; then
        echo ""
        echo "Docker 服务状态:"
        docker-compose ps --services | while read service; do
            status=$(docker-compose ps -q $service | xargs docker inspect --format='{{.State.Status}}' 2>/dev/null || echo "not running")
            if [ "$status" = "running" ]; then
                echo -e "  $service: ${GREEN}$status${NC}"
            else
                echo -e "  $service: ${RED}$status${NC}"
            fi
        done
    fi

    echo ""
    log_info "服务访问地址:"
    echo "  - 前端: http://localhost:5173 (本地开发)"
    echo "  - 前端: http://localhost:3000 (Docker)"
    echo "  - 后端API: http://localhost:8080/api"
    echo "  - 后端健康检查: http://localhost:8080/api/health/ping"
}

# 主函数
main() {
    mode="${1:-all}"

    log_step "启动 Webhook 服务..."
    log_info "启动模式: $mode"

    # 创建日志目录
    mkdir -p logs

    # 检查依赖
    check_dependencies "$mode"

    # 根据模式启动服务
    case $mode in
        local)
            start_backend_local
            start_frontend_local
            ;;
        docker)
            start_docker
            ;;
        all)
            start_docker
            sleep 5
            start_backend_local
            start_frontend_local
            ;;
        *)
            log_error "无效的模式: $mode"
            log_error "用法: $0 [local|docker|all]"
            exit 1
            ;;
    esac

    # 等待服务启动
    log_step "等待服务启动..."
    sleep 3

    # 显示状态
    show_status

    log_step "启动完成"
}

# 执行主函数
main "$@"