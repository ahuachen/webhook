#!/bin/bash

# 简化的Webhook服务停止脚本
# 用法: ./dev-stop.sh

set -e

echo "🛑 停止 Webhook 开发服务..."

# 停止前端
if [ -f "logs/frontend.pid" ]; then
    FRONTEND_PID=$(cat logs/frontend.pid)
    if ps -p $FRONTEND_PID > /dev/null 2>&1; then
        echo "   停止前端服务 (PID: $FRONTEND_PID)"
        kill $FRONTEND_PID 2>/dev/null || true
    fi
    rm -f logs/frontend.pid
    echo "   前端已停止"
else
    echo "   前端未运行"
fi

# 停止后端
if [ -f "logs/backend.pid" ]; then
    BACKEND_PID=$(cat logs/backend.pid)
    if ps -p $BACKEND_PID > /dev/null 2>&1; then
        echo "   停止后端服务 (PID: $BACKEND_PID)"
        kill $BACKEND_PID 2>/dev/null || true
    fi
    rm -f logs/backend.pid
    echo "   后端已停止"
else
    echo "   后端未运行"
fi

echo ""
echo "✅ 所有开发服务已停止"
echo ""