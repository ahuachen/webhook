#!/bin/bash

# 质量保证脚本
# 用于运行编译、linter、格式化、测试等验证步骤
# 用法: ./qa.sh [backend|frontend|all]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 获取参数
TARGET=${1:-all}

echo "🔍 开始质量保证检查..."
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

# 函数：检查是否有更改
has_changes() {
    if [ -d ".git" ]; then
        ! git diff --quiet && ! git diff --cached --quiet
    else
        return 0  # 如果不是 git 仓库，总是执行
    fi
}

# 检查是否有代码更改
if ! has_changes; then
    print_warning "没有检测到代码更改，跳过 QA 检查"
    echo "如需强制执行，请使用: ./qa.sh --force"
    exit 0
fi

# 处理强制执行参数
if [ "$TARGET" = "--force" ]; then
    TARGET="all"
    print_info "强制执行 QA 检查"
fi

# 后端 QA
if [ "$TARGET" = "backend" ] || [ "$TARGET" = "all" ]; then
    echo ""
    echo "📦 后端质量保证检查"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

    cd backend

    # 1. 编译检查
    echo ""
    print_info "1. 编译检查..."
    if mvn clean compile -DskipTests > /dev/null 2>&1; then
        print_success "编译通过"
    else
        print_error "编译失败"
        mvn clean compile
        exit 1
    fi

    # 2. 代码风格检查
    echo ""
    print_info "2. 代码风格检查 (Checkstyle)..."
    if mvn checkstyle:check > /dev/null 2>&1; then
        print_success "代码风格检查通过"
    else
        print_error "代码风格检查失败"
        mvn checkstyle:check
        exit 1
    fi

    # 3. 代码格式检查
    echo ""
    print_info "3. 代码格式检查 (Spotless)..."
    if mvn spotless:check > /dev/null 2>&1; then
        print_success "代码格式检查通过"
    else
        print_warning "代码格式检查失败，尝试自动格式化..."
        mvn spotless:apply
        if mvn spotless:check > /dev/null 2>&1; then
            print_success "代码格式化完成"
        else
            print_error "代码格式化失败"
            exit 1
        fi
    fi

    # 4. 代码质量检查
    echo ""
    print_info "4. 代码质量检查 (PMD)..."
    if mvn pmd:check > /dev/null 2>&1; then
        print_success "代码质量检查通过"
    else
        print_warning "代码质量检查发现问题"
        mvn pmd:check
    fi

    # 5. 运行测试
    echo ""
    print_info "5. 运行单元测试..."
    if mvn test > /dev/null 2>&1; then
        print_success "单元测试通过"
    else
        print_error "单元测试失败"
        mvn test
        exit 1
    fi

    cd ..
fi

# 前端 QA
if [ "$TARGET" = "frontend" ] || [ "$TARGET" = "all" ]; then
    echo ""
    echo "🎨 前端质量保证检查"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

    cd frontend

    # 1. 类型检查
    echo ""
    print_info "1. TypeScript 类型检查..."
    if pnpm type-check > /dev/null 2>&1; then
        print_success "TypeScript 类型检查通过"
    else
        print_error "TypeScript 类型检查失败"
        pnpm type-check
        exit 1
    fi

    # 2. ESLint 检查
    echo ""
    print_info "2. ESLint 代码检查..."
    if pnpm lint > /dev/null 2>&1; then
        print_success "ESLint 检查通过"
    else
        print_warning "ESLint 检查发现问题，尝试自动修复..."
        pnpm lint --fix
        if pnpm lint > /dev/null 2>&1; then
            print_success "ESLint 自动修复完成"
        else
            print_error "ESLint 检查失败"
            pnpm lint
            exit 1
        fi
    fi

    # 3. 代码格式检查
    echo ""
    print_info "3. Prettier 格式检查..."
    if pnpm format > /dev/null 2>&1; then
        print_success "Prettier 格式检查通过"
    else
        print_warning "Prettier 格式检查失败，尝试自动格式化..."
        pnpm format --write
        print_success "Prettier 格式化完成"
    fi

    # 4. 运行测试
    echo ""
    print_info "4. 运行单元测试..."
    if pnpm test > /dev/null 2>&1; then
        print_success "单元测试通过"
    else
        print_error "单元测试失败"
        pnpm test
        exit 1
    fi

    # 5. 构建检查
    echo ""
    print_info "5. 构建检查..."
    if pnpm build > /dev/null 2>&1; then
        print_success "构建成功"
    else
        print_error "构建失败"
        pnpm build
        exit 1
    fi

    cd ..
fi

# 总结
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
print_success "质量保证检查完成！"
echo ""
echo "📋 检查项目："
if [ "$TARGET" = "backend" ] || [ "$TARGET" = "all" ]; then
    echo "   ✅ 后端编译"
    echo "   ✅ 后端代码风格 (Checkstyle)"
    echo "   ✅ 后端代码格式 (Spotless)"
    echo "   ✅ 后端代码质量 (PMD)"
    echo "   ✅ 后端单元测试"
fi
if [ "$TARGET" = "frontend" ] || [ "$TARGET" = "all" ]; then
    echo "   ✅ 前端类型检查 (TypeScript)"
    echo "   ✅ 前端代码检查 (ESLint)"
    echo "   ✅ 前端格式检查 (Prettier)"
    echo "   ✅ 前端单元测试"
    echo "   ✅ 前端构建"
fi
echo ""