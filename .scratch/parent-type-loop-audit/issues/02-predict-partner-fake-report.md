# 02: 侧写伴侣 API 失败展示硬编码假报告

Status: resolved
档位: P0
严重度: 中（属 PRD §15 专项修复类别"假数据"的漏网点）

## 断点

- `parent-type/src/pages/predict-partner/predict-partner.vue:221-228`：`generateLocalReport()` 在 API 失败时展示硬编码假报告（固定"规则掌舵型"+固定三段文案）。
- PRD v1.3（§15）修了 toolbox/markTried、match-report、invite-landing、index 四处假数据，此处漏网；文档也未把它列为设计内兜底。

## 修复方向

删除 `generateLocalReport()` 假数据路径，改为失败态 UI（重试按钮 + 提示文案），与 match-report.vue 的修复模式一致。

## 验收

- 断网/后端报错时侧写伴侣页展示失败态而非假报告

## Answer

2026-10-10 修复：删除 `generateLocalReport()` 及两处赋值调用（template 的 empty-card 失败态 UI 本就存在）；顺带把 `retry()` 改为保留 5 题答案直接重试（原清空答案导致失败重试形同虚设）。验证：build:mp-weixin 通过。
