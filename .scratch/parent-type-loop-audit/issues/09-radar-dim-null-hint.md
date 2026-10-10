# 09: 雷达训练 3 维点击轻提示

Status: ready-for-human
档位: P1（backlog——现状是文档化设计决策，非断点）

## 背景

- `parent-type/src/pages/index/index.vue:872-880` DIM_ROUTES 中 `scenarioPractice/emotionalWisdom/boundarySetting` 三维 route=null，点击无跳转。
- `product-overview.md:157` 声称此为设计（训练类维度无独立落地页）。
- 2026-10-10 盘问裁决：确认维持现状，不跳转；仅记 backlog。

## 修复方向（若做）

点击时给轻提示或引导"再来一题"（复用 drawer-sheet footer 的入口语义），避免用户点击无反馈。

## 验收

- 训练 3 维点击有可感知反馈（提示或跳转训练入口）
