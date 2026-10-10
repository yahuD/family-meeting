# 05: 好友卡分享无归因参数（6 处）

Status: ready-for-human
档位: P1
严重度: 低（裁决记录：修复后仅能归因到号主而非分享者本人，收益有限，故降 P1）

## 断点

6 处 `onShareAppMessage` 好友转发卡的 path 均不带 scene/ref 归因参数，经好友卡进来的新用户全部无源可归（`result_share` 埋点只统计 UV，不携带来源）：

- `parent-type/src/pages/index/index.vue:895`
- `parent-type/src/pages/toolbox/toolbox.vue:955-965`
- `parent-type/src/pages/mine/mine.vue:338`
- `parent-type/src/subpackages/assessment/result.vue:171-179`
- `parent-type/src/subpackages/assessment/match-report.vue:166-170`
- `parent-type/src/pages/predict-partner/predict-partner.vue:253-259`

## 修复方向

path 追加 `?scene=<当前用户的 source_channel>`（复用 `getSourceChannel()`），落地捕获链路已存在（App onLaunch/onShow captureSourceChannel），后端归因校验按 target_apps 核对已就绪。注意：这只能维持号主归因链；归因到**分享者本人**需要 per-user 码，后端不支持，属于更大改动。

## 验收

- 经好友卡进入的新用户 `fm_users.source_channel` 落上分享者的号主码（有来源时）
