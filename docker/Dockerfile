# ============================================================
# 家晤 (Family Meeting) — 后端服务 Docker 镜像
# 镜像名称: family-meeting
# 基于 Spring Boot 3.x + Java 17
# ============================================================

# ── 阶段一：Maven 构建 ──
FROM maven:3.9-eclipse-temurin-17-alpine AS builder

WORKDIR /build

# 先复制 pom.xml 和源码，利用 Docker 缓存层
COPY server/pom.xml .
RUN mvn dependency:go-offline -B -q

COPY server/src ./src
RUN mvn clean package -DskipTests -B -q

# ── 阶段二：JRE 运行时 ──
FROM eclipse-temurin:17-jre-alpine

# 创建非 root 用户运行服务
RUN addgroup -S familymeeting && adduser -S familymeeting -G familymeeting

WORKDIR /app

# 从构建阶段复制 JAR
COPY --from=builder /build/target/*.jar app.jar

# 复制启动脚本
COPY docker/entrypoint.sh /entrypoint.sh
RUN chmod +x /entrypoint.sh

# 创建日志目录
RUN mkdir -p /app/logs && chown -R familymeeting:familymeeting /app

USER familymeeting

EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["/entrypoint.sh"]
