#!/bin/bash
set -e

# ============================================================
# 家晤 (Family Meeting) Spring Boot 启动脚本
# ============================================================

echo "=== Family Meeting Server Starting ==="

# 等待 MySQL 就绪（30 次 * 3 秒 = 最多 90 秒）
echo "=== Waiting for MySQL (${DB_HOST}:${DB_PORT}) ==="
RETRIES=0
until bash -c "echo >/dev/tcp/${DB_HOST}/${DB_PORT}" 2>/dev/null; do
    RETRIES=$((RETRIES + 1))
    if [ $RETRIES -ge 30 ]; then
        echo "  MySQL still not ready after 90s, starting anyway..."
        break
    fi
    echo "  MySQL not ready, retrying... ($RETRIES/30)"
    sleep 3
done
[ $RETRIES -lt 30 ] && echo "=== MySQL is ready ==="

# 等待 Redis 就绪（10 次 * 3 秒 = 最多 30 秒）
echo "=== Waiting for Redis (${REDIS_HOST}:${REDIS_PORT}) ==="
RETRIES=0
until bash -c "echo >/dev/tcp/${REDIS_HOST}/${REDIS_PORT}" 2>/dev/null; do
    RETRIES=$((RETRIES + 1))
    if [ $RETRIES -ge 10 ]; then
        echo "  Redis still not ready after 30s, starting anyway..."
        break
    fi
    echo "  Redis not ready, retrying... ($RETRIES/10)"
    sleep 3
done
[ $RETRIES -lt 10 ] && echo "=== Redis is ready ==="

# 设置 JVM 参数
JAVA_OPTS="${JAVA_OPTS:--Xms256m -Xmx512m -XX:+UseG1GC}"

echo "=== Starting Spring Boot ==="
exec java ${JAVA_OPTS} -jar /app/app.jar
