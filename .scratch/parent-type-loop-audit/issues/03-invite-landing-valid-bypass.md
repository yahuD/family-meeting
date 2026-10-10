# 03: 邀请码验证失败仍放行进入测评

Status: resolved
档位: P0
严重度: 中（破坏匹配漏斗——match_invite 是三大必补数据之一）

## 断点

- `parent-type/src/pages/predict-partner/../subpackages/assessment/invite-landing.vue:81`（实际路径 `parent-type/src/subpackages/assessment/invite-landing.vue:81`）：验证邀请码 API 失败时 catch 分支 `valid.value = true`，把未验证的码当有效码放行。
- 下游后果：B 用户带着无效 inviteCode 做完 12 题测评，`AssessmentController.acceptMatch` 绑定失败 → 无匹配记录 → B 用户以为会匹配但永远匹配不上，且无声失败。

## 修复方向

catch 分支改 `valid.value = false` + 失败提示（网络错误与码无效区分文案），与 02 一样属于删"假成功"路径。

## 验收

- 邀请码验证接口失败时页面不放行，展示重试
- 无效码流程走完测评后不产生"以为会匹配"的静默失败

## Answer

2026-10-10 修复：catch 分支改 `valid=false` + 新增 `netError` 态（独立卡片：网络失败文案 + 重新验证/返回首页）；同时移除未验证码写入 `match_invite_code` storage 的副作用。与「码无效」文案区分。验证：build:mp-weixin 通过。
