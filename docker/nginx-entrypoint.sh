#!/bin/bash
set -e

# ============================================================
# 家晤 (Family Meeting) Nginx 启动脚本
# 使用 envsubst 替换配置模板中的环境变量
# ============================================================

SERVER_HOST="${SERVER_HOST:-server}"
SERVER_PORT="${SERVER_PORT:-8080}"

echo "=== Nginx: SERVER_HOST=${SERVER_HOST}, SERVER_PORT=${SERVER_PORT} ==="

# 用环境变量替换模板，生成最终配置
envsubst '${SERVER_HOST} ${SERVER_PORT}' \
    < /etc/nginx/templates/default.conf.template \
    > /etc/nginx/conf.d/default.conf

echo "=== Nginx config generated ==="

exec "$@"
