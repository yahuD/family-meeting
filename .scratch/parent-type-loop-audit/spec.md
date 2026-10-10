# Spec: 父母型格闭环盘点（2026-10-10）

## 背景与口径

- **目标**：盘点父母型格小程序的缺失/未闭环功能，产出 P0（10-17 截止前修）/ P1（赛后）两档 backlog。
- **范围**：parent-type 前端 + server 对应后端 + admin 管理端；不含家晤联动（仅查跳转链接有效性）。
- **闭环口径**（双口径，定义见根目录 `GLOSSARY.md`）：
  - 用户价值闭环：触发→行动→反馈→沉淀→回访，任一环无入口/无落地即断
  - 数据闭环：行为有埋点/落库且可被管理端或雷达观测
- **方法**：全量扫描（8 页面 + 3 组件 + api/store/utils，排除 .bak；后端 fm 相关 Controller/Service/Mapper；admin 父母型格 5 页；product-overview / action-loop-prd 文档对账）。

## 结论

P0 共 3 条实质修复 + 1 条一行埋点补齐（≤1 天开发量）；P1 共 6 条（含文档债、死代码清理）。裁决记录：好友卡归因降 P1（归因到号主而非分享者本人，收益有限）；雷达训练 3 维不跳转确认为设计决策。

## 已确认闭环（无需处理）

- 微行动闭环全链（V24 前后端 + 埋点服务端化，无前端双计残留）
- 匹配主链（邀请码→绑定→报告→双人剧场，predict-partner→confirmPrediction 也通）
- 海报小程序码 + 归因补写链（scene 捕获→登录携带→attribution→target_apps 校验）
- 管理端父母型格 5 页全部 API 均存在，路由均注册
- 前端引用的后端端点**无一缺失**；src 与 server fm 模块零 TODO/占位文案
- 死按钮：所有 @tap/@click handler 均有真实实现

## Tickets

见 `issues/`：

| # | 主题 | 档 | Status |
|---|---|---|---|
| 01 | markTried 取消已尝试假成功（SQL 恒置 1） | P0 | resolved（2026-10-10） |
| 02 | predict-partner 失败展示硬编码假报告 | P0 | resolved（2026-10-10） |
| 03 | invite-landing 验证失败仍放行 | P0 | resolved（2026-10-10） |
| 04 | app_open 埋点缺 source_channel prop | P0 | resolved（2026-10-10） |
| 05 | 好友卡分享无归因参数（6 处） | P1 | ready-for-human |
| 06 | 文档债三处按代码事实修正 | P1 | resolved（2026-10-10，随 P0 批完成） |
| 07 | 我的页雷达点击语义与首页统一 | P1 | ready-for-human |
| 08 | 死代码清理（6 处） | P1 | ready-for-human |
| 09 | 雷达训练 3 维点击轻提示 | P1 | ready-for-human |

## Comments

- 2026-10-10 盘问会话裁决：P0 预算 ≤3 条实质修复（用户设定，04 为一行改动不占预算）；全部死代码赛前不动；`.scratch/` 进版本控制。
