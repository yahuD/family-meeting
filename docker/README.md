# Docker 部署

## 文件说明

| 文件 | 说明 |
|------|------|
| `Dockerfile` | 后端服务镜像 |
| `Dockerfile.nginx` | Nginx 镜像（管理后台静态文件 + API 反代） |
| `docker-compose.yml` | 本地开发编排 |
| `docker-compose.prod.yml` | 生产环境编排 |
| `nginx/default.conf` | Nginx 反代配置 |

## 本地开发

```bash
# 启动全部服务
docker-compose up -d

# 查看日志
docker-compose logs -f server

# 停止
docker-compose down
```

## 构建生产镜像

```bash
# 构建后端镜像
cd server && ./mvnw clean package -DskipTests
cd ..
docker build -t family-meeting:latest -f docker/Dockerfile .

# 构建管理后台镜像
cd admin && npm run build
cd ..
docker build -t family-meeting-nginx:latest -f docker/Dockerfile.nginx .
```

## CloudBase 部署

镜像名称：`family-meeting`
部署到腾讯云 CloudBase 容器服务，详见 `docs/project.md`。
