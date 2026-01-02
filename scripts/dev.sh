#!/bin/bash

# Webhook 服务开发环境脚本
# 用法: ./scripts/dev.sh [command]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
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

log_debug() {
    echo -e "${CYAN}[DEBUG]${NC} $1"
}

# 显示使用说明
show_usage() {
    echo "Webhook 服务开发环境脚本"
    echo ""
    echo "用法: $0 [命令]"
    echo ""
    echo "命令:"
    echo "  setup        初始化开发环境"
    echo "  start        启动开发服务"
    echo "  stop         停止开发服务"
    echo "  restart      重启开发服务"
    echo "  status       查看服务状态"
    echo "  logs         查看服务日志"
    echo "  backend      启动后端开发"
    echo "  frontend     启动前端开发"
    echo "  test         运行测试"
    echo "  lint         运行代码检查"
    echo "  build        构建项目"
    echo "  clean        清理开发环境"
    echo "  help         显示此帮助信息"
    echo ""
}

# 初始化开发环境
setup_environment() {
    log_step "初始化开发环境..."

    # 检查必要的工具
    log_info "检查开发工具..."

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

    # 检查 pnpm（推荐）或 npm
    if command -v pnpm &> /dev/null; then
        log_info "pnpm 版本: $(pnpm --version)"
        PACKAGE_MANAGER="pnpm"
    elif command -v npm &> /dev/null; then
        log_info "npm 版本: $(npm --version)"
        PACKAGE_MANAGER="npm"
    else
        log_error "未找到包管理器，请安装 pnpm 或 npm"
        exit 1
    fi

    # 检查 Docker（可选）
    if command -v docker &> /dev/null; then
        log_info "Docker 版本: $(docker --version)"
        if command -v docker-compose &> /dev/null; then
            log_info "Docker Compose 版本: $(docker-compose --version)"
        fi
    else
        log_warn "未找到 Docker，某些功能可能受限"
    fi

    # 创建必要的目录
    log_info "创建项目目录..."
    mkdir -p logs
    mkdir -p dist
    mkdir -p backend/src/main/resources
    mkdir -p frontend/public

    # 初始化后端依赖
    log_info "初始化后端依赖..."
    cd backend
    mvn dependency:resolve
    cd ..

    # 初始化前端依赖
    log_info "初始化前端依赖..."
    cd frontend
    if [ "$PACKAGE_MANAGER" = "pnpm" ]; then
        pnpm install
    else
        npm install
    fi
    cd ..

    # 创建开发配置文件（如果不存在）
    if [ ! -f "backend/src/main/resources/application-dev.yml" ]; then
        log_info "创建开发配置文件..."
        cp backend/src/main/resources/application.yml backend/src/main/resources/application-dev.yml
    fi

    log_info "开发环境初始化完成"
}

# 启动开发服务
start_services() {
    log_step "启动开发服务..."

    # 启动后端
    log_info "启动后端开发服务器..."
    cd backend
    mvn spring-boot:run -Dspring-boot.run.profiles=dev &
    BACKEND_PID=$!
    echo $BACKEND_PID > ../logs/backend.pid
    cd ..

    # 等待后端启动
    log_info "等待后端启动..."
    sleep 10

    # 启动前端
    log_info "启动前端开发服务器..."
    cd frontend
    if [ "$PACKAGE_MANAGER" = "pnpm" ]; then
        pnpm dev &
    else
        npm run dev &
    fi
    FRONTEND_PID=$!
    echo $FRONTEND_PID > ../logs/frontend.pid
    cd ..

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
    echo -e "${CYAN}服务状态:${NC}"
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
    echo -e "${CYAN}访问地址:${NC}"
    echo "  前端开发服务器: http://localhost:5173"
    echo "  后端API: http://localhost:8080/api"
    echo "  后端健康检查: http://localhost:8080/api/health/ping"
    echo "  后端API文档: http://localhost:8080/api/swagger-ui.html"
    echo "  后端监控: http://localhost:8080/api/actuator"
    echo ""
    echo -e "${CYAN}日志文件:${NC}"
    echo "  后端日志: logs/backend.log"
    echo "  前端日志: logs/frontend.log"
    echo ""
}

# 查看服务日志
show_logs() {
    log_step "查看服务日志"

    if [ ! -d "logs" ] || [ -z "$(ls -A logs/*.log 2>/dev/null)" ]; then
        log_info "暂无日志文件"
        return
    fi

    echo ""
    echo "选择要查看的日志:"
    echo "  1) 后端日志"
    echo "  2) 前端日志"
    echo "  3) 所有日志"
    echo "  4) 实时查看后端日志"
    echo "  5) 实时查看前端日志"
    echo "  6) 返回"
    echo ""

    read -p "请选择 [1-6]: " choice

    case $choice in
        1)
            if [ -f "logs/backend.log" ]; then
                tail -100 logs/backend.log
            else
                log_info "后端日志文件不存在"
            fi
            ;;
        2)
            if [ -f "logs/frontend.log" ]; then
                tail -100 logs/frontend.log
            else
                log_info "前端日志文件不存在"
            fi
            ;;
        3)
            echo "=== 后端日志 ==="
            if [ -f "logs/backend.log" ]; then
                tail -50 logs/backend.log
            fi
            echo ""
            echo "=== 前端日志 ==="
            if [ -f "logs/frontend.log" ]; then
                tail -50 logs/frontend.log
            fi
            ;;
        4)
            if [ -f "logs/backend.log" ]; then
                tail -f logs/backend.log
            else
                log_info "后端日志文件不存在"
            fi
            ;;
        5)
            if [ -f "logs/frontend.log" ]; then
                tail -f logs/frontend.log
            else
                log_info "前端日志文件不存在"
            fi
            ;;
        6)
            return
            ;;
        *)
            log_error "无效的选择"
            ;;
    esac
}

# 启动后端开发
start_backend() {
    log_step "启动后端开发服务器..."

    cd backend
    mvn spring-boot:run -Dspring-boot.run.profiles=dev
    cd ..
}

# 启动前端开发
start_frontend() {
    log_step "启动前端开发服务器..."

    cd frontend
    if [ "$PACKAGE_MANAGER" = "pnpm" ]; then
        pnpm dev
    else
        npm run dev
    fi
    cd ..
}

# 运行测试
run_tests() {
    log_step "运行测试..."

    echo ""
    echo "选择要运行的测试:"
    echo "  1) 后端单元测试"
    echo "  2) 后端集成测试"
    echo "  3) 前端单元测试"
    echo "  4) 所有测试"
    echo "  5) 返回"
    echo ""

    read -p "请选择 [1-5]: " choice

    case $choice in
        1)
            log_info "运行后端单元测试..."
            cd backend
            mvn test -Dtest=*UnitTest
            cd ..
            ;;
        2)
            log_info "运行后端集成测试..."
            cd backend
            mvn test -Dtest=*IntegrationTest
            cd ..
            ;;
        3)
            log_info "运行前端单元测试..."
            cd frontend
            if [ "$PACKAGE_MANAGER" = "pnpm" ]; then
                pnpm test
            else
                npm test
            fi
            cd ..
            ;;
        4)
            log_info "运行所有测试..."

            # 后端测试
            log_info "运行后端测试..."
            cd backend
            mvn test
            cd ..

            # 前端测试
            log_info "运行前端测试..."
            cd frontend
            if [ "$PACKAGE_MANAGER" = "pnpm" ]; then
                pnpm test
            else
                npm test
            fi
            cd ..
            ;;
        5)
            return
            ;;
        *)
            log_error "无效的选择"
            ;;
    esac

    log_info "测试完成"
}

# 运行代码检查
run_lint() {
    log_step "运行代码检查..."

    echo ""
    echo "选择要运行的代码检查:"
    echo "  1) 后端代码检查"
    echo "  2) 前端代码检查"
    echo "  3) 所有代码检查"
    echo "  4) 返回"
    echo ""

    read -p "请选择 [1-4]: " choice

    case $choice in
        1)
            log_info "运行后端代码检查..."
            cd backend
            mvn checkstyle:check spotless:check pmd:check
            cd ..
            ;;
        2)
            log_info "运行前端代码检查..."
            cd frontend
            if [ "$PACKAGE_MANAGER" = "pnpm" ]; then
                pnpm lint
            else
                npm run lint
            fi
            cd ..
            ;;
        3)
            log_info "运行所有代码检查..."

            # 后端检查
            log_info "运行后端代码检查..."
            cd backend
            mvn checkstyle:check spotless:check pmd:check
            cd ..

            # 前端检查
            log_info "运行前端代码检查..."
            cd frontend
            if [ "$PACKAGE_MANAGER" = "pnpm" ]; then
                pnpm lint
            else
                npm run lint
            fi
            cd ..
            ;;
        4)
            return
            ;;
        *)
            log_error "无效的选择"
            ;;
    esac

    log_info "代码检查完成"
}

# 构建项目
build_project() {
    log_step "构建项目..."

    ./scripts/build.sh all

    log_info "项目构建完成"
}

# 清理开发环境
clean_environment() {
    log_step "清理开发环境..."

    # 停止服务
    stop_services

    # 清理构建产物
    rm -rf dist/
    rm -rf backend/target/
    rm -rf frontend/dist/
    rm -rf frontend/node_modules/.cache/

    # 清理日志
    if [ -d "logs" ]; then
        rm -f logs/*.log logs/*.pid
    fi

    # 清理临时文件
    find . -name "*.log" -type f -delete 2>/dev/null || true
    find . -name "*.pid" -type f -delete 2>/dev/null || true
    find . -name "*.tmp" -type f -delete 2>/dev/null || true

    log_info "开发环境清理完成"
}

# 主函数
main() {
    COMMAND="${1:-help}"

    case $COMMAND in
        setup)
            setup_environment
            ;;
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
        logs)
            show_logs
            ;;
        backend)
            start_backend
            ;;
        frontend)
            start_frontend
            ;;
        test)
            run_tests
            ;;
        lint)
            run_lint
            ;;
        build)
            build_project
            ;;
        clean)
            clean_environment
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