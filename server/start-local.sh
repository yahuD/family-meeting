#!/bin/bash
# ============================================================
# 本地开发启动脚本
# 加载 .env 环境变量后启动 Spring Boot（local profile）
# 用法: bash start-local.sh
# ============================================================
export JAVA_HOME="/d/Program Files/Java/jdk-17.0.15"
set -a
source .env
set +a
./mvnw spring-boot:run -pl admin -Dspring-boot.run.profiles=local
