#!/bin/bash

# Webhook 服务停止脚本
# 用法: ./scripts/stop.sh [local|docker|all]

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

# 停止本地后端
stop_backend_local() {
    log_step "停止本地后端服务..."

    if [ -f "logs/backend.pid" ]; then
        backend_pid=$(cat logs/backend.pid)
        if ps -p $backend_pid > /dev/null 2>&1; then
            log_info "停止后端服务 (PID: $backend_pid)"
            kill $backend_pid 2>/dev/null || true

            # 等待进程结束
            for i in {1..10}; do
                if ! ps -p $backend_pid > /dev/null 2>&1; then
                    break
                fi
                sleep 1
            done

            # 强制杀死（如果还在运行）
            if ps -p $backend_pid > /dev/null 2>&1; then
                log_warn "强制停止后端服务"
                kill -9 $backend_pid 2>/dev/null || true
            fi
        fi

        rm -f logs/backend.pid
        log_info "后端服务已停止"
    else
        log_info "后端服务未运行"
    fi
}

# 停止本地前端
stop_frontend_local() {
    log_step "停止本地前端服务..."

    if [ -f "logs/frontend.pid" ]; then
        frontend_pid=$(cat logs/frontend.pid)
        if ps -p $frontend_pid > /dev/null 2>&1; then
            log_info "停止前端服务 (PID: $frontend_pid)"

            # 获取进程组ID
            pgid=$(ps -o pgid= -p $frontend_pid | tr -d ' ')
            if [ -n "$pgid" ]; then
                kill -TERM -$pgid 2>/dev/null || true
            else
                kill $frontend_pid 2>/dev/null || true
            fi

            # 等待进程结束
            for i in {1..10}; do
                if ! ps -p $frontend_pid > /dev/null 2>&1; then
                    break
                fi
                sleep 1
            done

            # 强制杀死（如果还在运行）
            if ps -p $frontend_pid > /dev/null 2>&1; then
                log_warn "强制停止前端服务"
                kill -9 $frontend_pid 2>/dev/null || true
            fi
        fi

        rm -f logs/frontend.pid
        log_info "前端服务已停止"
    else
        log_info "前端服务未运行"
    fi
}

# 停止 Docker 服务
stop_docker() {
    log_step "停止 Docker 服务..."

    if [ ! -f "docker-compose.yml" ]; then
        log_error "未找到 docker-compose.yml 文件"
        return 1
    fi

    if command -v docker-compose &> /dev/null; then
        log_info "停止 Docker 容器..."
        docker-compose down

        # 可选：清理未使用的资源
        log_info "清理 Docker 资源..."
        docker system prune -f --volumes
    else
        log_error "未找到 docker-compose 命令"
        return 1
    fi
}

# 清理工作
cleanup() {
    log_step "执行清理工作..."

    # 清理日志文件
    if [ -d "logs" ]; then
        log_info "清理日志文件..."
        rm -f logs/*.log logs/*.pid
    fi

    # 清理临时文件
    log_info "清理临时文件..."
    find . -name "*.log" -type f -delete 2>/dev/null || true
    find . -name "*.pid" -type f -delete 2>/dev/null || true
    find . -name "*.tmp" -type f -delete 2>/dev/null || true

    # 清理前端 node_modules（可选）
    if [ "$1" = "full" ]; then
        log_warn "清理前端依赖（node_modules）..."
        rm -rf frontend/node_modules frontend/.pnpm-store
    fi

    log_info "清理完成"
}

# 显示停止状态
show_stop_status() {
    log_step "停止状态检查..."
    echo ""

    # 检查本地后端
    if [ -f "logs/backend.pid" ]; then
        backend_pid=$(cat logs/backend.pid)
        if ps -p $backend_pid > /dev/null 2>&1; then
            echo -e "后端服务: ${RED}停止失败${NC} (PID: $backend_pid)"
        else
            echo -e "后端服务: ${GREEN}已停止${NC}"
        fi
    else
        echo -e "后端服务: ${GREEN}未运行${NC}"
    fi

    # 检查本地前端
    if [ -f "logs/frontend.pid" ]; then
        frontend_pid=$(cat logs/frontend.pid)
        if ps -p $frontend_pid > /dev/null 2>&1; then
            echo -e "前端服务: ${RED}停止失败${NC} (PID: $frontend_pid)"
        else
            echo -e "前端服务: ${GREEN}已停止${NC}"
        fi
    else
        echo -e "前端服务: ${GREEN}未运行${NC}"
    fi

    # 检查 Docker 服务
    if command -v docker-compose &> /dev/null && [ -f "docker-compose.yml" ]; then
        echo ""
        echo "Docker 服务状态:"
        docker-compose ps --services | while read service; do
            container_count=$(docker-compose ps -q $service 2>/dev/null | wc -l)
            if [ "$container_count" -eq 0 ]; then
                echo -e "  $service: ${GREEN}已停止${NC}"
            else
                echo -e "  $service: ${RED}运行中${NC}"
            fi
        done
    fi
}

# 主函数
main() {
    mode="${1:-all}"
    clean="${2:-none}"

    log_step "停止 Webhook 服务..."
    log_info "停止模式: $mode"
    log_info "清理模式: $clean"

    # 根据模式停止服务
    case $mode in
        local)
            stop_frontend_local
            stop_backend_local
            ;;
        docker)
            stop_docker
            ;;
        all)
            stop_frontend_local
            stop_backend_local
            stop_docker
            ;;
        *)
            log_error "无效的模式: $mode"
            log_error "用法: $0 [local|docker|all] [clean|full]"
            exit 1
            ;;
    esac

    # 执行清理
    if [ "$clean" = "clean" ] || [ "$clean" = "full" ]; then
        cleanup "$clean"
    fi

    # 显示停止状态
    show_stop_status

    log_step "停止完成"
}

# 执行主函数
main "$@"