#!/bin/bash

# 简化的Webhook服务开发环境启停脚本
# 用法: ./run-dev.sh [start|stop|restart|status]

set -e

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

log_step() {
    echo -e "${BLUE}[STEP]${NC} $1"
}

# 显示使用说明
show_usage() {
    echo "简化的Webhook服务开发环境启停脚本"
    echo ""
    echo "用法: $0 [命令]"
    echo ""
    echo "命令:"
    echo "  start    启动开发服务（前后端）"
    echo "  stop     停止开发服务"
    echo "  restart  重启开发服务"
    echo "  status   查看服务状态"
    echo "  help     显示此帮助信息"
    echo ""
}

# 检查必要的工具
check_tools() {
    log_step "检查开发工具..."

    # 检查 Java
    if ! command -v java &> /dev/null; then
        log_error "未找到 Java，请安装 Java 8 或更高版本"
        exit 1
    fi
    log_info "Java 版本: $(java -version 2>&1 | head -n 1)"

    # 检查 Maven
    if ! command -v mvn &> /dev/null; then
        log_error "未找到 Maven，请安装 Maven"
        exit 1
    fi
    log_info "Maven 版本: $(mvn --version | head -n 1)"

    # 检查 Node.js
    if ! command -v node &> /dev/null; then
        log_error "未找到 Node.js，请安装 Node.js 18+"
        exit 1
    fi
    log_info "Node.js 版本: $(node --version)"

    # 检查 pnpm（推荐）
    if command -v pnpm &> /dev/null; then
        log_info "pnpm 版本: $(pnpm --version)"
        PACKAGE_MANAGER="pnpm"
    elif command -v npm &> /dev/null; then
        log_info "npm 版本: $(npm --version)"
        PACKAGE_MANAGER="npm"
        log_info "注意：推荐使用 pnpm，但 npm 也可用"
    else
        log_error "未找到包管理器，请安装 pnpm 或 npm"
        exit 1
    fi

    # 创建必要的目录
    mkdir -p logs
}

# 启动开发服务
start_services() {
    log_step "启动开发服务..."

    # 检查是否已经在运行
    if [ -f "logs/backend.pid" ] && ps -p $(cat logs/backend.pid) > /dev/null 2>&1; then
        log_info "后端服务已经在运行 (PID: $(cat logs/backend.pid))"
    else
        # 启动后端
        log_info "启动后端开发服务器..."
        cd backend
        mvn spring-boot:run -Dspring-boot.run.profiles=dev > ../logs/backend.log 2>&1 &
        BACKEND_PID=$!
        echo $BACKEND_PID > ../logs/backend.pid
        cd ..
        log_info "后端启动中 (PID: $BACKEND_PID)，日志: logs/backend.log"
    fi

    # 等待后端启动
    log_info "等待后端启动..."
    sleep 8

    # 检查前端是否已经在运行
    if [ -f "logs/frontend.pid" ] && ps -p $(cat logs/frontend.pid) > /dev/null 2>&1; then
        log_info "前端服务已经在运行 (PID: $(cat logs/frontend.pid))"
    else
        # 启动前端
        log_info "启动前端开发服务器..."
        cd frontend
        if [ "$PACKAGE_MANAGER" = "pnpm" ]; then
            pnpm dev > ../logs/frontend.log 2>&1 &
        else
            npm run dev > ../logs/frontend.log 2>&1 &
        fi
        FRONTEND_PID=$!
        echo $FRONTEND_PID > ../logs/frontend.pid
        cd ..
        log_info "前端启动中 (PID: $FRONTEND_PID)，日志: logs/frontend.log"
    fi

    log_info "开发服务启动完成"
    show_status
}

# 停止开发服务
stop_services() {
    log_step "停止开发服务..."

    # 停止前端
    if [ -f "logs/frontend.pid" ]; then
        FRONTEND_PID=$(cat logs/frontend.pid)
        if ps -p $FRONTEND_PID > /dev/null 2>&1; then
            log_info "停止前端服务 (PID: $FRONTEND_PID)"
            kill $FRONTEND_PID 2>/dev/null || true
        fi
        rm -f logs/frontend.pid
    fi

    # 停止后端
    if [ -f "logs/backend.pid" ]; then
        BACKEND_PID=$(cat logs/backend.pid)
        if ps -p $BACKEND_PID > /dev/null 2>&1; then
            log_info "停止后端服务 (PID: $BACKEND_PID)"
            kill $BACKEND_PID 2>/dev/null || true
        fi
        rm -f logs/backend.pid
    fi

    log_info "开发服务已停止"
}

# 重启开发服务
restart_services() {
    log_step "重启开发服务..."
    stop_services
    sleep 2
    start_services
}

# 显示服务状态
show_status() {
    log_step "开发服务状态"

    echo ""
    echo -e "${BLUE}服务状态:${NC}"
    echo ""

    # 检查后端
    if [ -f "logs/backend.pid" ]; then
        BACKEND_PID=$(cat logs/backend.pid)
        if ps -p $BACKEND_PID > /dev/null 2>&1; then
            echo -e "  后端: ${GREEN}运行中${NC} (PID: $BACKEND_PID)"
        else
            echo -e "  后端: ${RED}已停止${NC}"
        fi
    else
        echo -e "  后端: ${YELLOW}未启动${NC}"
    fi

    # 检查前端
    if [ -f "logs/frontend.pid" ]; then
        FRONTEND_PID=$(cat logs/frontend.pid)
        if ps -p $FRONTEND_PID > /dev/null 2>&1; then
            echo -e "  前端: ${GREEN}运行中${NC} (PID: $FRONTEND_PID)"
        else
            echo -e "  前端: ${RED}已停止${NC}"
        fi
    else
        echo -e "  前端: ${YELLOW}未启动${NC}"
    fi

    echo ""
    echo -e "${BLUE}访问地址:${NC}"
    echo "  前端开发服务器: http://localhost:5173"
    echo "  后端API: http://localhost:8080"
    echo "  后端API文档: http://localhost:8080/swagger-ui.html"
    echo ""
    echo -e "${BLUE}日志文件:${NC}"
    echo "  后端日志: logs/backend.log"
    echo "  前端日志: logs/frontend.log"
    echo ""
}

# 主函数
main() {
    COMMAND="${1:-start}"  # 默认启动

    # 检查工具（除了status命令）
    if [ "$COMMAND" != "status" ] && [ "$COMMAND" != "help" ]; then
        check_tools
    fi

    case $COMMAND in
        start)
            start_services
            ;;
        stop)
            stop_services
            ;;
        restart)
            restart_services
            ;;
        status)
            show_status
            ;;
        help|--help|-h)
            show_usage
            ;;
        *)
            log_error "未知命令: $COMMAND"
            show_usage
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"