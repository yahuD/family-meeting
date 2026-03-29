# 项目长期记忆

## 项目基本信息
- **项目名称**：家庭会议小程序（family-meeting）
- **类型**：微信小程序，使用微信云开发
- **AppID**：wx55340aa5e9d3729c
- **云环境**：family-meeting-1gqrg61m913ef94c
- **技术栈**：原生微信小程序 + 微信云开发（云数据库 + 云函数）

## 项目结构
- `pages/`：15个页面，分 index/records/activity/meeting/profile/family 六个模块
- `cloudfunctions/`：4个云函数（aiAgenda, dissolveFamily, init-db, login）
- `utils/db.js`：统一数据库操作工具，约1054行
- `app.js`：全局入口，含自动登录/登录过期管理

## 数据库集合
- families, members, meetings, agendas, interactions, activities, points
- activity_favorites, todos, activity_participations, join_requests, ai_logs

## UI 重构记录（2026-03-27 完成）
- **全局 app.wxss**：设计令牌系统重构，橙色从大面积渐变改为点缀用色（按钮/强调），背景改为 `#F7F8FA`
- **全局 app.json**：导航栏改为白底黑字，tabBar 选中色同步到新主色 `#FF8C42`
- **首页 index**：家庭卡片从全橙渐变 → 白底+左橙边，Emoji 全部替换为内联 SVG，视觉层级重构
- **个人页 profile**：头部从全橙渐变 → 白底+左橙边，积分卡片改为白底+数字展示，菜单图标 SVG 化
- **记录页 records**：loading 从纯文字 → CSS spinner 动效，待办 checkbox 改为圆形 SVG，Emoji 全替换
- **活动页 activity**：活动卡片圆角+白底，收藏按钮改为 SVG 心形，loading 改为 spinner
- **设计规范**：SVG 图标统一用 `icon-box + icon-box-{color}` 封装，尺寸分 sm/md/lg 三档

## TDesign 组件库集成（2026-03-29 完成）
- **安装**：`npm install tdesign-miniprogram --save --production`，已生成 `package.json`
- **配置**：`project.config.json` 已开启 `packNpmManually: true` + `packNpmRelationList`；`app.json` 已移除 `"style": "v2"`
- **主题色覆盖**：`app.wxss` 顶部新增 TDesign CSS 变量覆盖块，将默认蓝色主题改为橙色 `#FF8C42`
- **⚠️ 构建步骤**：在微信开发者工具中需执行「工具 → 构建 npm」才能使组件生效
- **已重构页面**：
  - `pages/index/index`：t-button / t-loading / t-tag / t-icon（chevron-right、calendar）
  - `pages/records/records`：t-tabs（bind:change=onTabChange）/ t-cell-group / t-cell / t-loading / t-empty / t-badge / t-tag
  - `pages/activity/activity`：t-button / t-tag / t-loading / t-empty / t-popup（替代自定义 modal）/ t-icon / t-divider；js 新增 `onPopupVisibleChange`
  - `pages/profile/profile`：t-cell-group / t-cell / t-button / t-loading / t-tag / t-badge / t-icon
  - `pages/meeting/create-meeting`：t-input（bind:change=onTitleChange）/ t-button / t-popup（AI议程弹窗）/ t-icon；js 新增 `onTitleChange` / `onAiPanelVisibleChange`
  - `pages/meeting/meeting-detail`：t-button / t-tag / t-loading / t-empty / t-popup（待办弹窗）/ t-icon；js 新增 `onAddTodoVisibleChange`
- **保留未改**：所有 JS 业务逻辑、数据绑定、bindtap 事件均未修改；内联 SVG 图标在 icon-box 内保留

## 已发现的主要问题（2026-03-26 首次检查）
1. **Bug（严重）**：`activity.js` 第342行 `familyId` 未定义（应为 `wx.getStorageSync('familyId')`）
2. **Bug（严重）**：`dissolveFamily` 云函数未删除 `todos` 和 `activity_participations` 集合数据
3. **Bug（中）**：`create-meeting.js` 创建会议时未传 `scheduledTime`，导致会议时间字段缺失
4. **Bug（中）**：`toggleFavorite` 在活动页只能收藏不能取消收藏（逻辑上直接 return）
5. **Bug（中）**：`settings.js` 退出登录用 `wx.clearStorageSync()` 会清掉非登录相关的Storage
6. **逻辑问题**：`clearUserInfo()` 没有重置 `loginTime`，导致登录过期判断残留旧时间
7. **代码重复**：`formatTime`/`formatCloudTime` 在多个文件重复定义，建议提取到 `utils/db.js`
8. **代码重复**：`performLogin()` 方法在 index/profile/activity 三个页面重复
9. **安全隐患**：`create-family.js` 获取 openid 失败时降级用 `user_${Date.now()}` 作为 userId，数据不可信
10. **遗漏清理**：`activity.js` 第78行 `wx.removeStorageSync('activityFavorites')` 清理了一个已废弃的 key，但项目中未使用该 key

## Bug 修复记录（2026-03-29）

### 1. 审核申请状态不更新（已修复）
- **问题**：通过后 `join_requests` 的 `status` 没有改变
- **原因**：数据库权限问题，前端无法更新其他用户创建的记录
- **方案**：创建 `reviewRequest` 云函数处理审核逻辑
- **文件**：`cloudfunctions/reviewRequest/index.js`

### 2. 首页标题和成员数（已修复）
- **标题**：从「家庭会议」改为「家晤成长记录」
- **成员数**：使用实际的 `members.length` 而非可能过期的 `familyInfo.memberCount`
- **文件**：`pages/index/index.json`, `pages/index/index.js`

### 3. 「我的」页面新增「邀请好友」（已修复）
- **功能**：在功能菜单添加「邀请好友」选项
- **实现**：点击提示用户右上角分享，分享带邀请码
- **文件**：`pages/profile/profile.wxml`, `pages/profile/profile.js`

### 4. 「我的」页面成员数（已修复）
- **问题**：和首页一样，使用可能过期的 `memberCount`
- **修复**：使用实际的 `members.length`
- **文件**：`pages/profile/profile.js`

### 5. 管理员新增活动不显示（已修复）
- **问题**：`getActivities()` 只返回硬编码的默认活动
- **修复**：从数据库 `activities` 集合读取管理员添加的活动并合并
- **兼容**：处理没有 `status` 字段的旧数据
- **文件**：`utils/db.js`

### 6. 活动页面优化（2026-03-29 修复）
- **去掉年龄段展示**：`activity.wxml` 移除 `ageRange` 显示
- **统一分类**：活动页和管理端分类保持一致 `['全部', '亲子', '户外', '室内', '学习', '运动', '创意', '其他']`
- **新增积分输入**：管理端活动弹窗添加积分字段，默认 10 分
- **文件**：`pages/activity/activity.wxml`, `pages/activity/activity.js`, `pages/profile/admin-dashboard.js`, `pages/profile/admin-dashboard.wxml`

### 7. 主包体积优化 - 配置分包（2026-03-29 修复）
- **问题**：主包 2418KB 超过 2MB 限制，上传失败
- **方案**：配置 6 个分包
  - `package-family`：家庭相关页面（create-family, join-family, review-requests, member-manage）
  - `package-meeting`：会议相关页面（create-meeting, meeting-detail）
  - `package-profile`：个人设置页面（settings, about, admin-dashboard）
  - `package-activity`：活动收藏页面（my-favorites）
  - `package-kid`：儿童页面（kid-home, card-confirm, task-confirm）
  - `package-system`：系统页面（init-db）
- **预加载配置**：首页预加载 family 分包，活动页预加载 activity 分包，个人页预加载 profile 分包
- **结果**：主包从 2.4MB 降至 **0.91MB**
- **文件**：`app.json`, `project.config.json`（添加打包忽略配置）
- **注意**：所有页面跳转路径已更新为分包路径 `/package-xxx/pages/xxx`
