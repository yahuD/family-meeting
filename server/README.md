# 家晤后端服务 (Server)

基于 Spring Boot 3.x 的 RESTful API 服务，提供业务逻辑、AI 教育引擎和数据持久化。

## 技术栈
- **框架**: Spring Boot 3.x
- **数据库**: MySQL 8.0 + Spring Data JPA
- **缓存**: Redis 7.x + Spring Cache
- **安全**: Spring Security + JWT + 微信 OAuth
- **数据库迁移**: Flyway
- **API 文档**: SpringDoc (OpenAPI 3)

## 目录结构
```
server/
├── src/main/java/com/familymeeting/
│   ├── controller/     # REST 控制器
│   ├── service/        # 业务逻辑层
│   │   └── ai/         # AI 教育引擎（核心）
│   ├── repository/     # JPA Repository
│   ├── model/
│   │   ├── entity/     # 数据库实体
│   │   ├── dto/        # 数据传输对象
│   │   └── vo/         # 视图对象
│   ├── config/         # Spring 配置
│   ├── security/       # 认证授权
│   └── common/         # 公共工具/异常
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/   # Flyway SQL 脚本
├── src/test/
└── pom.xml
```

## API 模块

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 用户 | `/api/v1/users` | 登录、认证、资料 |
| 家庭 | `/api/v1/families` | 创建/加入/管理 |
| 计划 | `/api/v1/meetings` | 计划 CRUD、议程 |
| 活动 | `/api/v1/activities` | 活动库、参与 |
| 积分 | `/api/v1/points` | 积分记录 |
| AI | `/api/v1/ai` | 教育咨询、推荐 |

## 开发
```bash
# 启动（开发环境）
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 测试
./mvnw test

# 构建
./mvnw clean package -DskipTests
```
