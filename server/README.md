# 家晤后端服务 (Server)

基于若依 (RuoYi) Spring Boot 3.x 框架构建的 RESTful API 服务。

## 技术栈

- **框架**: Spring Boot 4.x + 若依 (RuoYi) 多模块架构
- **ORM**: MyBatis + PageHelper 分页
- **数据库**: MySQL 8.0 + Druid 连接池
- **缓存**: Redis 7.x
- **安全**: Spring Security + JWT 认证
- **API 文档**: SpringDoc (OpenAPI 3)
- **定时任务**: Quartz

## 多模块结构

```
server/
├── admin/       family-meeting-admin    — 启动入口、Controller、配置
├── common/      family-meeting-common   — 通用工具、注解、异常、基础类
├── framework/   family-meeting-framework — 框架核心 (Security/Filter/AOP/数据源)
├── system/      family-meeting-system   — 系统业务 (用户/角色/菜单/部门)
├── quartz/      family-meeting-quartz   — 定时任务管理
├── sql/                                 — 数据库初始化脚本
└── pom.xml                              — 父 POM (依赖管理)
```

## 开发

```bash
# 启动（开发环境，使用 application-druid.yml 数据源配置）
./mvnw spring-boot:run -Dspring-boot.run.profiles=druid

# 指定 profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 运行测试
./mvnw test

# 构建 JAR
./mvnw clean package -DskipTests
```

## API 接口

| 路径前缀 | 说明 |
|----------|------|
| `/api/v1/users` | 用户认证、资料 |
| `/api/v1/families` | 家庭管理 |
| `/api/v1/meetings` | 计划/会议 |
| `/api/v1/activities` | 亲子活动 |
| `/api/v1/points` | 积分记录 |
| `/api/v1/ai` | AI 教育引擎 |
| `/system/*` | 若依系统管理 (用户/角色/菜单) |
| `/monitor/*` | 若依监控 (在线用户/日志/缓存) |

## 内置功能

| 功能 | 说明 |
|------|------|
| 用户管理 | 系统用户 CRUD、密码重置 |
| 角色管理 | 角色权限分配、数据权限 |
| 菜单管理 | 菜单树、按钮权限 |
| 部门管理 | 组织架构 |
| 定时任务 | 在线 Cron 管理 |
| 日志监控 | 登录日志、操作日志 |
| 数据监控 | Druid 连接池监控 `/druid/` |
| 接口文档 | SpringDoc `/swagger-ui.html` |

## 默认账户

- 管理员: `admin` / `admin123`
- Druid 控制台: `admin` / `admin123`
