# 旧版小程序代码 (Legacy)

> ⚠️ 此目录包含旧版微信原生小程序代码，仅作为功能迁移参考。  
> 各模块迁移完成后，对应代码将逐步删除。

## 原有架构
- **框架**: 微信小程序原生框架
- **UI**: TDesign Miniprogram
- **后端**: 微信云开发 CloudBase（云函数 + 文档数据库）
- **AI**: DeepSeek API

## 迁移状态

| 模块 | 状态 | 新位置 |
|------|------|--------|
| 用户登录 | 待迁移 | `server/` + `miniapp/` |
| 家庭管理 | 待迁移 | `server/` + `miniapp/src/subpackages/family/` |
| 计划管理 | 待迁移 | `server/` + `miniapp/src/subpackages/meeting/` |
| 亲子活动 | 待迁移 | `server/` + `miniapp/src/pages/activity/` |
| 积分系统 | 待迁移 | `server/` |
| 儿童专区 | 待迁移 | `miniapp/src/subpackages/kid/` |
| AI 沟通助手 | 待迁移 | `server/src/main/java/.../service/ai/` |
| 云函数 | 待迁移 | `server/` |
