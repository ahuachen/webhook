#!/bin/bash

# Webhook 项目初始化脚本
echo "开始初始化 Webhook 项目..."

# 检查是否已安装 Java
if ! command -v java &> /dev/null; then
    echo "错误: 未找到 Java，请先安装 Java 8+"
    exit 1
fi

# 检查是否已安装 Maven
if ! command -v mvn &> /dev/null; then
    echo "错误: 未找到 Maven，请先安装 Maven"
    exit 1
fi

# 检查是否已安装 Node.js
if ! command -v node &> /dev/null; then
    echo "错误: 未找到 Node.js，请先安装 Node.js 22+"
    exit 1
fi

# 检查是否已安装 pnpm
if ! command -v pnpm &> /dev/null; then
    echo "未找到 pnpm，正在安装..."
    npm install -g pnpm
fi

echo "Java 版本: $(java -version 2>&1 | head -n 1)"
echo "Maven 版本: $(mvn -version | head -n 1)"
echo "Node.js 版本: $(node -v)"
echo "pnpm 版本: $(pnpm -v)"

# 初始化后端项目
echo "初始化后端项目..."
cd backend

# 编译后端项目
echo "编译后端项目..."
mvn clean compile

# 运行测试
echo "运行后端测试..."
mvn test

# 构建后端项目
echo "构建后端项目..."
mvn package -DskipTests

echo "后端项目初始化完成"

# 初始化前端项目
echo "初始化前端项目..."
cd ../frontend

# 安装前端依赖
echo "安装前端依赖..."
pnpm install

# 运行前端测试
echo "运行前端测试..."
pnpm test

# 构建前端项目
echo "构建前端项目..."
pnpm build

echo "前端项目初始化完成"

# 返回根目录
cd ..

echo "项目初始化完成！"
echo ""
echo "启动开发环境:"
echo "  后端: cd backend && mvn spring-boot:run"
echo "  前端: cd frontend && pnpm dev"
echo ""
echo "使用 Docker 启动:"
echo "  docker-compose up --build"