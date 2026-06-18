# ============================================================
# 家晤 (Family Meeting) Spring Boot 后端 Dockerfile
# ============================================================
FROM eclipse-temurin:17-jre-alpine

# 安装常用工具（用于健康检查和调试）
RUN apk add --no-cache curl bash tzdata coreutils \
    && cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
    && echo "Asia/Shanghai" > /etc/timezone

WORKDIR /app

# 复制 JAR 包
COPY server/admin/target/family-meeting-admin.jar app.jar

# 复制启动脚本
COPY docker/entrypoint.sh /entrypoint.sh
RUN chmod +x /entrypoint.sh

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["/entrypoint.sh"]
