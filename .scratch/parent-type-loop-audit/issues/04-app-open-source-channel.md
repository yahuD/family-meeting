# 04: app_open 埋点缺 source_channel prop

Status: resolved
档位: P0（一行改动，不占 P0 三条预算）
严重度: 低（但对齐 PRD §8 事件表 + 归因叙事的埋点基础）

## 断点

- `parent-type/src/pages/index/index.vue:554`：`trackEvent('app_open', {})` props 为空对象。
- `docs/parent-type/action-loop-prd.md` §8 规定 app_open 携带 `source_channel` prop。

## 修复方向

改为 `trackEvent('app_open', { source_channel: getSourceChannel() || '' })`（复用 `utils/source-channel.js` 已有 getter）。

## 验收

- `fm_user_events` 中 app_open 事件 props 含 source_channel（有来源时）

## Answer

2026-10-10 修复：`index.vue` `trackAppOpen` 传 `{ source_channel: getSourceChannel() }`（import 补 getSourceChannel）。字段名与 PRD §8 事件表核对一致。
