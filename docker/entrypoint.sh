#!/bin/sh
# ============================================================
# 家晤 — 后端服务启动脚本
# 等待依赖服务就绪后启动 Spring Boot
# ============================================================

set -e

echo "================================================"
echo "  家晤 Family Meeting — Server Starting..."
echo "================================================"

# ── 等待 MySQL 就绪 ──
if [ -n "$DB_HOST" ]; then
  echo "[entrypoint] 等待 MySQL $DB_HOST:$DB_PORT 就绪..."
  # 使用 wget 连接 MySQL 端口（不实际登录，仅检测 TCP）
  for i in $(seq 1 30); do
    if wget -q --spider "http://$DB_HOST:$DB_PORT" 2>/dev/null || nc -z "$DB_HOST" "${DB_PORT:-3306}" 2>/dev/null; then
      echo "[entrypoint] MySQL 已就绪"
      break
    fi
    echo "[entrypoint] 等待 MySQL... ($i/30)"
    sleep 2
  done
fi

# ── 等待 Redis 就绪 ──
if [ -n "$REDIS_HOST" ]; then
  echo "[entrypoint] 等待 Redis $REDIS_HOST:$REDIS_PORT 就绪..."
  for i in $(seq 1 15); do
    if nc -z "$REDIS_HOST" "${REDIS_PORT:-6379}" 2>/dev/null; then
      echo "[entrypoint] Redis 已就绪"
      break
    fi
    echo "[entrypoint] 等待 Redis... ($i/15)"
    sleep 1
  done
fi

# ── 启动 Spring Boot ──
JAVA_OPTS="${JAVA_OPTS:-} -Xms256m -Xmx512m"
JAVA_OPTS="$JAVA_OPTS -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
JAVA_OPTS="$JAVA_OPTS -Djava.security.egd=file:/dev/./urandom"
JAVA_OPTS="$JAVA_OPTS -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod}"

echo "[entrypoint] JVM 参数: $JAVA_OPTS"
echo "[entrypoint] 启动应用..."

exec java $JAVA_OPTS -jar app.jar
