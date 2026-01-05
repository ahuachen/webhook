
#!/bin/bash

# Webhook开发服务停止脚本
# 用法: ./dev-stop.sh

set -e

echo "🛑 停止 Webhook 开发服务..."

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_NAME="webhook"

# 定义端口
BACKEND_PORT=8080
FRONTEND_PORT=5173

# 函数：检查进程是否包含 webhook
is_webhook_process() {
    local pid=$1

    # 获取进程的完整命令
    local cmd=$(ps -p $pid -o command= 2>/dev/null || echo "")

    # 检查命令中是否包含 webhook
    if [[ "$cmd" == *"webhook"* ]]; then
        return 0
    fi

    # 检查进程的工作目录是否包含 webhook
    local cwd=$(lsof -p $pid -a -d cwd 2>/dev/null | awk '{print $9}' | head -1)
    if [[ "$cwd" == *"webhook"* ]]; then
        return 0
    fi

    return 1
}

# 函数：通过端口查找并杀死进程（端口 + webhook = 直接停止）
kill_by_port() {
    local port=$1
    local service_name=$2

    # 查找占用端口的进程
    local pid=$(lsof -ti:$port 2>/dev/null || true)

    if [ -n "$pid" ]; then
        echo ""
        echo "   ⚠️  发现端口 $port 被占用"
        echo "   进程信息："
        ps -p $pid -o pid,ppid,command 2>/dev/null || echo "   PID: $pid"
        echo ""

        # 检查是否包含 webhook
        if is_webhook_process $pid; then
            echo "   ✅ 确认为 $service_name 进程，自动停止"
            kill -9 $pid 2>/dev/null || true
            echo "   ✅ $service_name 已停止"
            return 0
        else
            echo "   ❌ 此进程不属于 webhook 项目"
            echo "   跳过停止"
            return 1
        fi
    else
        echo "   端口 $port 未被占用"
        return 1
    fi
}

# 函数：通过PID文件停止进程
kill_by_pid_file() {
    local pid_file=$1
    local service_name=$2

    if [ -f "$pid_file" ]; then
        local pid=$(cat $pid_file)
        if ps -p $pid > /dev/null 2>&1; then
            echo ""
            echo "   ⚠️  发现 $service_name 进程（来自 PID 文件）"
            echo "   进程信息："
            ps -p $pid -o pid,ppid,command 2>/dev/null || echo "   PID: $pid"
            echo ""

            # 检查是否包含 webhook
            if is_webhook_process $pid; then
                echo "   ✅ 确认为 $service_name 进程，自动停止"
                kill $pid 2>/dev/null || true
                rm -f $pid_file
                echo "   ✅ $service_name 已停止"
                return 0
            else
                echo "   ❌ 此进程不属于 webhook 项目"
                echo "   跳过停止"
                rm -f $pid_file
                return 1
            fi
        else
            rm -f $pid_file
            return 1
        fi
    fi
    return 1
}

# 停止后端服务
echo ""
echo "📡 停止后端服务..."

# 优先检查端口占用
if ! kill_by_port $BACKEND_PORT "后端服务"; then
    # 如果端口未被占用，尝试通过 PID 文件停止
    if kill_by_pid_file "logs/backend.pid" "后端服务"; then
        echo "   后端已停止"
    else
        echo "   后端未运行"
    fi
fi

# 停止前端服务
echo ""
echo "🎨 停止前端服务..."

# 优先检查端口占用
if ! kill_by_port $FRONTEND_PORT "前端服务"; then
    # 如果端口未被占用，尝试通过 PID 文件停止
    if kill_by_pid_file "logs/frontend.pid" "前端服务"; then
        echo "   前端已停止"
    else
        echo "   前端未运行"
    fi
fi

# 检查所有包含 webhook 的进程
echo ""
echo "🔍 检查所有 webhook 相关进程..."

# 查找所有包含 webhook 的进程
all_webhook_pids=$(pgrep -f "webhook" 2>/dev/null || true)

if [ -n "$all_webhook_pids" ]; then
    # 筛选出占用端口的进程
    webhook_pids_with_ports=""

    for pid in $all_webhook_pids; do
        if ps -p $pid > /dev/null 2>&1; then
            # 检查端口占用
            ports=$(lsof -p $pid -a -i -P 2>/dev/null | grep LISTEN | awk '{print $9}' | cut -d: -f2 | sort -u | tr '\n' ',' | sed 's/,$//')

            # 只处理占用端口的进程
            if [ -n "$ports" ]; then
                webhook_pids_with_ports="$webhook_pids_with_ports $pid"
            fi
        fi
    done

    if [ -n "$webhook_pids_with_ports" ]; then
        echo ""
        echo "   发现以下 webhook 相关进程（占用端口），正在停止..."
        echo ""

        # 显示进程信息并停止
        for pid in $webhook_pids_with_ports; do
            if ps -p $pid > /dev/null 2>&1; then
                # 获取进程信息
                cmd=$(ps -p $pid -o command= 2>/dev/null)
                cwd=$(lsof -p $pid -a -d cwd 2>/dev/null | awk '{print $9}' | head -1)

                # 检查端口占用
                ports=$(lsof -p $pid -a -i -P 2>/dev/null | grep LISTEN | awk '{print $9}' | cut -d: -f2 | sort -u | tr '\n' ',' | sed 's/,$//')

                echo "   PID: $pid"
                echo "   命令: $cmd"
                echo "   工作目录: $cwd"
                echo "   占用端口: $ports"

                # 停止进程
                kill -9 $pid 2>/dev/null || true
                echo "   ✅ 进程已停止"
                echo ""
            fi
        done
    else
        echo "   无占用端口的 webhook 进程"
    fi
else
    echo "   无 webhook 相关进程"
fi

echo ""
echo "✅ 停止操作完成"
echo ""
