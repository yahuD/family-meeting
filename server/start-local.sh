#!/bin/bash
# ============================================================
# 本地开发启动脚本
# 加载 .env 环境变量后启动 Spring Boot（local profile）
# 用法: bash start-local.sh
# ============================================================
export JAVA_HOME="/d/Program Files/Java/jdk-17.0.15"
set -a
source .env
# ⚠️ 本地联调护栏：.env 的 DB/REDIS 指向生产，仅取其中 WX_*/JWT 凭据；
# 数据源强制打回本机（family = 生产同步副本，V24 已应用），防止本地误写生产库
DB_HOST=localhost
DB_PORT=3306
DB_NAME=family
DB_USER=root
DB_PASSWORD=123456
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=
FAMILY_MEETING_PROFILE=
set +a
./mvnw spring-boot:run -pl admin -Dspring-boot.run.profiles=local
