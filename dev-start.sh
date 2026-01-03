#!/bin/bash

# 简化的Webhook服务启动脚本（开发模式）
# 用法: ./dev-start.sh

set -e

echo "🚀 启动 Webhook 开发服务..."

# 检查并创建日志目录
mkdir -p logs

# 编译后端
echo "🔨 编译后端服务..."
cd backend
mvn clean compile -DskipTests
echo "   后端编译完成"

# 启动后端
echo "📡 启动后端服务..."
mvn spring-boot:run -Dspring-boot.run.profiles=dev > ../logs/backend.log 2>&1 &
BACKEND_PID=$!
echo $BACKEND_PID > ../logs/backend.pid
cd ..
echo "   后端启动中 (PID: $BACKEND_PID)"
echo "   日志: logs/backend.log"

# 等待后端启动
echo "⏳ 等待后端启动..."
sleep 8

# 启动前端
echo "🎨 启动前端服务..."
cd frontend
if command -v pnpm &> /dev/null; then
    pnpm dev > ../logs/frontend.log 2>&1 &
else
    npm run dev > ../logs/frontend.log 2>&1 &
fi
FRONTEND_PID=$!
echo $FRONTEND_PID > ../logs/frontend.pid
cd ..
echo "   前端启动中 (PID: $FRONTEND_PID)"
echo "   日志: logs/frontend.log"

echo ""
echo "✅ 开发服务启动完成！"
echo ""
echo "🌐 访问地址:"
echo "   前端: http://localhost:5173"
#echo "   后端API: http://localhost:8080"
#echo "   API文档: http://localhost:8080/swagger-ui.html"
echo ""
echo "📋 查看服务状态: ./run-dev.sh status"
echo "🛑 停止服务: ./dev-stop.sh"
echo ""
