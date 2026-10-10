# 07: 我的页雷达维度点击语义与首页统一

Status: ready-for-human
档位: P1
严重度: 中（两入口同一张图点击行为不同；演示视频若先后点到会看出不一致）

## 断点

- `parent-type/src/pages/mine/mine.vue:327`：`onRadarDimensionClick(_dimKey)` 忽略维度 key，7 维一律 switchTab 到实验室。
- 首页 `index.vue:872-880` DIM_ROUTES 语义：风格觉察→结果页 / 策略沉淀、行动转化→实验室 / 伴侣共鸣→我的页 / 训练三类→null。
- 例："风格觉察"在首页跳结果页、在我的页跳实验室。

## 修复方向

把 DIM_ROUTES 抽为公共模块（如 `src/constants/dim-routes.js`），两页共用；训练 3 维 null 的行为见 ticket 09。

## 验收

- 同一维度在首页与我的页点击跳转目标一致
