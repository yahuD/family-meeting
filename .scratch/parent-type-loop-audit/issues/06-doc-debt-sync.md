# 06: 文档债三处按代码事实修正

Status: resolved
档位: P1（随 P0 修复批次顺手改，纯文档不占开发预算）

## 断点

1. **`pending_style_chat` 文档声称有、代码零实现**：`docs/parent-type/assessment-parenting-style.md:147,151` 声称结果页 CTA 用 storage intent + switchTab 到 chat.vue；实际 `parent-type/src/subpackages/assessment/result.vue:68-71,151` 的 CTA 是 `navigateToMiniProgram` 跳家晤（`wx55340aa5e9d3729c/pages/chat/chat`）。**CLAUDE.md「育儿风格探索」节同样的过期描述也需同步**。
2. **markTried 坑描述过期**：`docs/parent-type/product-overview.md:112` 已知坑①描述的是 catch 分支假成功——代码已修（`toolbox.vue:924-927`），PRD v1.3 未回写总纲。修 ticket 01 时同步本条。
3. **empty-state 组件虚列**：`product-overview.md:28` 组件清单列有 `empty-state`；实际 `components/` 只有 app-icon/drawer-sheet/radar-chart，空态均为页面内联。

## 修复方向

三处按代码事实改写；顺带核对 product-overview.md:296 文档债清单（本次盘点结论已在 §296 后新增一行指针）。

## 验收

- 文档与代码零偏差（grep `pending_style_chat` 在 parent-type src 无实现，文档不再声称有）

## Answer

2026-10-10 修复（随 P0 批顺手完成）：
1. `pending_style_chat` 勘误修正：对账发现该机制在**家晤 miniapp 侧真实存在**（miniapp result.vue:112 写、chat.vue:389 消费），文档 §9 描述无误——真正缺的是双端差异说明。已补「双端差异」段落，CLAUDE.md:220 经核实描述的是家晤侧行为，**不改**。
2. product-overview.md:111-112：tried 端点补 toggle 语义 + 坑①改写（v1.3 catch 修复 + 2026-10-10 SQL 修复均记录）。
3. product-overview.md:28：组件清单修正为 app-icon/radar-chart/drawer-sheet，注明 empty-state 不存在。
