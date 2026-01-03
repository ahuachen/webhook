#!/bin/bash

# 简化的Webhook服务重启脚本
# 用法: ./dev-restart.sh

set -e

echo "🔄 重启 Webhook 开发服务..."

# 先停止服务
if [ -f "./dev-stop.sh" ]; then
    ./dev-stop.sh
else
    echo "❌ 找不到 dev-stop.sh 脚本"
    exit 1
fi

# 等待2秒
sleep 2

# 再启动服务
if [ -f "./dev-start.sh" ]; then
    ./dev-start.sh
else
    echo "❌ 找不到 dev-start.sh 脚本"
    exit 1
fi