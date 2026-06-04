# Docker 部署

## 文件说明

| 文件 | 说明 |
|------|------|
| `Dockerfile` | Spring Boot 后端服务镜像 (Java 17) |
| `Dockerfile.nginx` | Nginx 镜像（管理后台静态文件 + API 反向代理） |
| `docker-compose.yml` | 本地开发编排（MySQL + Redis + Server + Nginx） |
| `docker-compose.prod.yml` | 生产环境编排 |
| `nginx/default.conf.template` | Nginx 配置模板（envsubst 变量替换） |
| `entrypoint.sh` | 后端服务启动脚本（等待 DB/Redis 就绪） |
| `nginx-entrypoint.sh` | Nginx 启动脚本（环境变量替换配置模板） |

## 环境变量

在 `docker/` 目录下创建 `.env` 文件（可参考下方示例），docker-compose 会自动加载：

```bash
DB_PASSWORD=your_db_password
DB_NAME=family_meeting
REDIS_PASSWORD=your_redis_password
AI_API_KEY=sk-your-deepseek-key
AI_MODEL=deepseek-chat
JWT_SECRET=your_jwt_secret
WX_APPID=wx55340aa5e9d3729c
WX_SECRET=your_wx_secret
```

## 本地开发

```bash
# 构建后端 JAR（多模块，输出在 server/admin/target/）
cd server && ./mvnw clean package -DskipTests && cd ..

# 构建管理后台静态文件
cd admin && npm install && npm run build && cd ..

# 启动全部服务
cd docker && docker-compose up -d

# 查看日志
docker-compose logs -f server

# 停止
docker-compose down
```

启动后访问：
- 管理后台: http://localhost/admin
- API 接口: http://localhost/api/v1/
- Actuator: http://localhost/actuator/health

## 构建生产镜像

```bash
# 后端镜像
cd server && ./mvnw clean package -DskipTests && cd ..
docker build -t family-meeting:latest -f docker/Dockerfile .

# Nginx 镜像（管理后台 + API 网关）
cd admin && npm run build && cd ..
docker build -t family-meeting-nginx:latest -f docker/Dockerfile.nginx .
```

## 生产部署

```bash
# 使用生产编排文件
cd docker
docker-compose -f docker-compose.prod.yml up -d
```
