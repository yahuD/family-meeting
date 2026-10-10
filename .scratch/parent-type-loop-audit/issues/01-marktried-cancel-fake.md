# 01: "取消已尝试"假成功——本地翻转 vs SQL 恒置 1

Status: resolved
档位: P0
严重度: 高（数据闭环断点，污染雷达"行动转化"口径）

## 断点

- `parent-type/src/pages/toolbox/toolbox.vue:918-928`：`markTried` 成功后本地 `item.tried = !item.tried` 翻转并 toast"已取消标记"。
- `server/.../web/mapper/FmStrategyCollectionMapper.java:46`：UPDATE 恒为 `SET tried = 1`，无置 0 路径。
- 结果：用户"取消已尝试"→刷新后复原；雷达"行动转化"维度默认口径 `tried/totalCollections` 无法回退。
- 注意：PRD v1.3（10-08）修的是 catch 分支假成功（`toolbox.vue:924-927` 已修），本条是**另一处**漏网——toggle 语义与 SQL 不匹配。product-overview.md:297 赛后候选里的"markTried 假成功修复"指 v1.3 那次，本条不等同。

## 修复方向

后端 SQL 改为传入目标值（`SET tried = #{tried}`），Controller/Service 增加参数或改语义为"设置"而非"标记"；前端 toast 文案区分"已标记/已取消"。改动集中在 1 个 Mapper + Service + Controller + 前端调用处。

## 验收

- 收藏策略标记已尝试 → 取消 → 刷新页面 → 仍为未尝试
- 雷达"行动转化"（默认 tried 口径）随取消下降

## Answer

2026-10-10 修复：
- `FmStrategyCollectionMapper.java:46` — `SET tried = #{tried}`（原恒置 1）
- `ScenarioService.markTried()` 增 `boolean tried` 参数；`ScenarioController` 端点增 `@RequestParam(defaultValue="true") boolean tried`（缺省兼容旧调用）
- `scenario.js` `markStrategyTried(collectionId, tried)` query 传参；`toolbox.vue` 先算目标态、成功后赋值
- 无 DDL 变更（列语义不变），无需 V26 迁移；唯一调用方 toolbox.vue，契约无外溢
- 验证：JDK 17 `mvnw clean compile -pl admin -am` 通过；parent-type `build:mp-weixin` 通过
