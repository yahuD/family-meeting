#!/bin/bash
set -e

# ============================================================
# 家晤 (Family Meeting) Spring Boot 启动脚本
# ============================================================

echo "=== Family Meeting Server Starting ==="

# 等待 MySQL 就绪
echo "=== Waiting for MySQL (${DB_HOST}:${DB_PORT}) ==="
until timeout 3 bash -c "cat < /dev/null > /dev/tcp/${DB_HOST}/${DB_PORT}" 2>/dev/null; do
    echo "  MySQL not ready, retrying..."
    sleep 3
done
echo "=== MySQL is ready ==="

# 等待 Redis 就绪
echo "=== Waiting for Redis (${REDIS_HOST}:${REDIS_PORT}) ==="
until timeout 3 bash -c "cat < /dev/null > /dev/tcp/${REDIS_HOST}/${REDIS_PORT}" 2>/dev/null; do
    echo "  Redis not ready, retrying..."
    sleep 3
done
echo "=== Redis is ready ==="

# 设置 JVM 参数
JAVA_OPTS="${JAVA_OPTS:--Xms256m -Xmx512m -XX:+UseG1GC}"

echo "=== Starting Spring Boot ==="
exec java ${JAVA_OPTS} -jar /app/app.jar
