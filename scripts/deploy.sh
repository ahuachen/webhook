#!/bin/bash

# Webhook 服务部署脚本
# 用法: ./scripts/deploy.sh [dev|test|prod] [options]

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

# 显示使用说明
show_usage() {
    echo "Webhook 服务部署脚本"
    echo ""
    echo "用法: $0 [环境] [选项]"
    echo ""
    echo "环境:"
    echo "  dev     开发环境部署"
    echo "  test    测试环境部署"
    echo "  prod    生产环境部署"
    echo ""
    echo "选项:"
    echo "  -b, --build         重新构建应用"
    echo "  -d, --docker        使用 Docker 部署"
    echo "  -c, --clean         清理旧部署"
    echo "  -m, --migrate       运行数据库迁移"
    echo "  -s, --skip-tests    跳过测试"
    echo "  -h, --help          显示此帮助信息"
    echo ""
}

# 检查依赖
check_dependencies() {
    log_step "检查部署依赖..."

    # 检查 Git
    if ! command -v git &> /dev/null; then
        log_error "未找到 Git，请先安装 Git"
        exit 1
    fi

    # 检查 Docker（如果使用docker部署）
    if [ "$USE_DOCKER" = true ]; then
        if ! command -v docker &> /dev/null; then
            log_error "未找到 Docker，请先安装 Docker"
            exit 1
        fi

        if ! command -v docker-compose &> /dev/null; then
            log_error "未找到 docker-compose，请先安装 Docker Compose"
            exit 1
        fi
    fi

    log_info "依赖检查通过"
}

# 设置环境变量
setup_environment() {
    local env="$1"

    log_step "设置 $env 环境..."

    case $env in
        dev)
            export SPRING_PROFILES_ACTIVE=dev
            export NODE_ENV=development
            export DEPLOY_ENV=dev
            ;;
        test)
            export SPRING_PROFILES_ACTIVE=test
            export NODE_ENV=test
            export DEPLOY_ENV=test
            ;;
        prod)
            export SPRING_PROFILES_ACTIVE=prod
            export NODE_ENV=production
            export DEPLOY_ENV=prod
            ;;
        *)
            log_error "未知环境: $env"
            exit 1
            ;;
    esac

    log_info "环境变量设置完成"
    log_info "SPRING_PROFILES_ACTIVE=$SPRING_PROFILES_ACTIVE"
    log_info "NODE_ENV=$NODE_ENV"
}

# 清理工作区
clean_workspace() {
    log_step "清理工作区..."

    # 清理构建产物
    rm -rf dist/
    rm -rf backend/target/
    rm -rf frontend/dist/
    rm -rf frontend/node_modules/.cache/

    # 清理日志
    if [ -d "logs" ]; then
        rm -f logs/*.log
    fi

    log_info "工作区清理完成"
}

# 构建应用
build_application() {
    log_step "构建应用..."

    # 构建后端
    log_info "构建后端..."
    cd backend
    if [ "$SKIP_TESTS" = true ]; then
        mvn clean package -DskipTests
    else
        mvn clean package
    fi

    if [ ! -f "target/webhook-backend-*.jar" ]; then
        log_error "后端构建失败"
        exit 1
    fi

    # 复制jar文件
    latest_jar=$(ls -t target/webhook-backend-*.jar | head -1)
    mkdir -p ../dist
    cp "$latest_jar" ../dist/webhook-backend.jar
    cd ..

    # 构建前端
    log_info "构建前端..."
    cd frontend

    # 安装依赖
    if command -v pnpm &> /dev/null; then
        pnpm install
    else
        npm install
    fi

    # 构建
    if command -v pnpm &> /dev/null; then
        pnpm build
    else
        npm run build
    fi

    if [ ! -d "dist" ]; then
        log_error "前端构建失败"
        exit 1
    fi

    # 复制前端文件
    mkdir -p ../dist/frontend
    cp -r dist/* ../dist/frontend/
    cd ..

    log_info "应用构建完成"
}

# Docker 部署
deploy_with_docker() {
    local env="$1"

    log_step "使用 Docker 部署到 $env 环境..."

    # 检查 Docker Compose 文件
    if [ ! -f "docker-compose.yml" ]; then
        log_error "未找到 docker-compose.yml 文件"
        exit 1
    fi

    # 构建 Docker 镜像
    log_info "构建 Docker 镜像..."
    docker-compose build

    # 停止旧服务
    log_info "停止旧服务..."
    docker-compose down || true

    # 启动新服务
    log_info "启动新服务..."
    docker-compose up -d

    # 等待服务启动
    log_info "等待服务启动..."
    sleep 10

    # 检查服务状态
    log_info "检查服务状态..."
    docker-compose ps

    log_info "Docker 部署完成"
}

# 传统部署（非Docker）
deploy_traditional() {
    local env="$1"

    log_step "使用传统方式部署到 $env 环境..."

    # 创建部署目录
    DEPLOY_DIR="deploy/$env"
    mkdir -p "$DEPLOY_DIR"

    log_info "部署目录: $DEPLOY_DIR"

    # 复制后端文件
    log_info "部署后端..."
    mkdir -p "$DEPLOY_DIR/backend"
    cp dist/webhook-backend.jar "$DEPLOY_DIR/backend/"
    cp -r backend/src/main/resources/* "$DEPLOY_DIR/backend/config/" 2>/dev/null || true

    # 创建后端启动脚本
    cat > "$DEPLOY_DIR/backend/start.sh" << 'EOF'
#!/bin/bash
cd "$(dirname "$0")"
java -jar webhook-backend.jar --spring.profiles.active=$DEPLOY_ENV
EOF
    chmod +x "$DEPLOY_DIR/backend/start.sh"

    # 复制前端文件
    log_info "部署前端..."
    mkdir -p "$DEPLOY_DIR/frontend"
    cp -r dist/frontend/* "$DEPLOY_DIR/frontend/"

    # 创建 Nginx 配置（示例）
    if [ "$env" = "prod" ]; then
        log_info "生成 Nginx 配置..."
        mkdir -p "$DEPLOY_DIR/nginx"
        cat > "$DEPLOY_DIR/nginx/webhook.conf" << EOF
server {
    listen 80;
    server_name webhook.example.com;

    # 前端文件
    location / {
        root $DEPLOY_DIR/frontend;
        try_files \$uri \$uri/ /index.html;
    }

    # 后端 API 代理
    location /api/ {
        proxy_pass http://localhost:8080;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto \$scheme;
    }
}
EOF
    fi

    log_info "传统部署完成"
    log_info "后端启动命令: cd $DEPLOY_DIR/backend && ./start.sh"
}

# 运行数据库迁移
run_migrations() {
    log_step "运行数据库迁移..."

    # 这里可以添加数据库迁移脚本
    # 例如：使用 Flyway 或 Liquibase

    log_info "数据库迁移完成（当前为占位实现）"
}

# 验证部署
validate_deployment() {
    local env="$1"

    log_step "验证部署..."

    # 检查后端健康状态
    log_info "检查后端健康状态..."
    if curl -f http://localhost:8080/api/health/ping > /dev/null 2>&1; then
        log_info "后端服务健康状态: OK"
    else
        log_warn "后端服务健康检查失败"
    fi

    # 检查前端访问
    log_info "检查前端访问..."
    if [ "$env" = "prod" ]; then
        log_info "生产环境前端访问地址: http://webhook.example.com"
    else
        log_info "开发环境前端访问地址: http://localhost:5173"
    fi

    log_info "部署验证完成"
}

# 主函数
main() {
    # 参数解析
    if [ $# -lt 1 ]; then
        show_usage
        exit 1
    fi

    ENV=""
    USE_DOCKER=false
    SKIP_BUILD=false
    SKIP_TESTS=false
    CLEAN_WORKSPACE=false
    RUN_MIGRATIONS=false

    # 解析参数
    while [[ $# -gt 0 ]]; do
        case $1 in
            dev|test|prod)
                ENV="$1"
                shift
                ;;
            -b|--build)
                SKIP_BUILD=false
                shift
                ;;
            -d|--docker)
                USE_DOCKER=true
                shift
                ;;
            -c|--clean)
                CLEAN_WORKSPACE=true
                shift
                ;;
            -m|--migrate)
                RUN_MIGRATIONS=true
                shift
                ;;
            -s|--skip-tests)
                SKIP_TESTS=true
                shift
                ;;
            -h|--help)
                show_usage
                exit 0
                ;;
            *)
                log_error "未知参数: $1"
                show_usage
                exit 1
                ;;
        esac
    done

    if [ -z "$ENV" ]; then
        log_error "请指定部署环境"
        show_usage
        exit 1
    fi

    log_step "开始部署 Webhook 服务到 $ENV 环境"
    log_info "参数配置:"
    log_info "  环境: $ENV"
    log_info "  Docker部署: $USE_DOCKER"
    log_info "  清理工作区: $CLEAN_WORKSPACE"
    log_info "  跳过测试: $SKIP_TESTS"
    log_info "  运行迁移: $RUN_MIGRATIONS"

    # 检查依赖
    check_dependencies

    # 设置环境
    setup_environment "$ENV"

    # 清理工作区
    if [ "$CLEAN_WORKSPACE" = true ]; then
        clean_workspace
    fi

    # 构建应用
    if [ "$SKIP_BUILD" = false ]; then
        build_application
    fi

    # 运行数据库迁移
    if [ "$RUN_MIGRATIONS" = true ]; then
        run_migrations
    fi

    # 部署
    if [ "$USE_DOCKER" = true ]; then
        deploy_with_docker "$ENV"
    else
        deploy_traditional "$ENV"
    fi

    # 验证部署
    validate_deployment "$ENV"

    log_step "部署完成"
    log_info "Webhook 服务已成功部署到 $ENV 环境"
}

# 执行主函数
main "$@"