# 08: 死代码清理（6 处，赛前不动）

Status: ready-for-human
档位: P1（赛后统一清理——全是"无害死代码"，删除有回归风险，尤其 AuthController 端点）

## 清单

1. **aiChatEnabled 链路**：`parent-type/src/App.vue:38-42` 拉取并写入 store，但父母型格无任何页面消费（文档称其为家晤侧开关）。
2. **孩子管理 API/Store 无 UI 入口**：`parent-type/src/api/profile.js:23-37`（addChild/updateChild/deleteChild）+ `store/user.js:171-218` 三个同名 action——父母型格无孩子管理 UI（product-overview.md:183 已如实记录）。
3. **radar-chart 死 props/emits**：`components/radar-chart/radar-chart.vue:62-104,138-145,153` 的 clickable/showGuide/guideAction/avatarClick/avatarChange（含 open-type="chooseAvatar"、引导态"去训练"）全量定义但无页面传入/监听。
4. **死 getter**：`store/user.js:16-20,294` `currentChildContext` 导出后无使用。
5. **死方法**：`store/app.ts:11-22` `init()/isReady/systemInfo` 从未被调用。
6. **孤儿端点**：`server/.../web/controller/AuthController.java:80`(/logout)、`:88-89`(/refresh-token)——parent-type 与 miniapp 双前端零调用（request.js 401 走强制重登）。

## 决策点（赛后）

每项删或留需逐项过：如孩子管理 API 若规划父母型格多孩入口则保留（product-overview.md:183 已列为已知缺口）；logout/refresh-token 删除需确认无外部调用方。

## 验收

- 清理后 `npm run dev:mp-weixin` 构建通过、全页面冒烟无回归
