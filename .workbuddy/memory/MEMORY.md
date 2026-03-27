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
