# 家晤 (Family Meeting)

> 时常家晤，让爱清晰 — 聚焦家庭亲子关系成长的智能平台

## 项目架构

```
family-meeting/
├── miniapp/     # Uni-app 跨端小程序（微信/支付宝/抖音）
├── admin/       # Vue3 管理后台
├── server/      # Spring Boot 后端服务
├── docker/      # Docker 部署配置
├── docs/        # 项目文档
├── scripts/     # 工具脚本
└── legacy/      # 旧版微信原生小程序（迁移参考）
```

## 技术栈

| 模块 | 技术 |
|------|------|
| 小程序 | Uni-app (Vue3) + Pinia |
| 管理后台 | Vue3 + Vite + TDesign Vue + Pinia |
| 后端 | Java Spring Boot 3.x + MySQL 8.0 + Redis 7.x |
| AI | 教育专家 Prompt 引擎 + DeepSeek / Claude API |
| 部署 | Docker + 腾讯云 CloudBase |

## 快速开始

### 环境要求
- Node.js >= 18
- Java 17+
- MySQL 8.0
- Redis 7.x
- Docker (可选)

### 启动后端
```bash
cd server
./mvnw spring-boot:run
```

### 启动管理后台
```bash
cd admin
npm install && npm run dev
```

### 启动小程序
```bash
cd miniapp
npm install && npm run dev:mp-weixin
```

## 文档
- [项目总览](docs/project.md)
- [需求备忘录](docs/memo.md)

## 开发状态
🚧 项目处于架构升级阶段，从微信原生小程序迁移至混合架构。
旧版代码在 `legacy/` 目录中作为参考。
