# 使用 Node 镜像进行构建
FROM node:22-alpine AS build

# 设置工作目录
WORKDIR /app

# 安装 pnpm
RUN npm install -g pnpm

# 复制 package 文件
COPY package.json pnpm-lock.yaml ./

# 安装依赖
RUN pnpm install --frozen-lockfile

# 复制源代码
COPY . .

# 构建应用
RUN pnpm build

# 运行时使用 Nginx
FROM nginx:alpine

# 复制 Nginx 配置
COPY nginx.conf /etc/nginx/nginx.conf

# 复制构建结果
COPY --from=build /app/dist /usr/share/nginx/html

# 创建健康检查端点
RUN echo '{"status":"ok","timestamp":'$(date +%s)'}' > /usr/share/nginx/html/health

# 暴露端口
EXPOSE 80

# 启动命令
CMD ["nginx", "-g", "daemon off;"]