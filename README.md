# 家庭会议 uni-app 项目

## 项目介绍
这是一个家庭会议管理应用，帮助家庭记录和总结会议内容，促进亲子沟通。

## 技术栈
- uni-app 3.x
- Vue 3
- Sass

## 运行方式

### H5端
```bash
npm install
npm run dev:h5
```

### 微信小程序
```bash
npm run dev:mp-weixin
```

## 项目结构
```
├── src/                   # 源代码目录
│   ├── pages/             # 页面组件
│   │   ├── login/         # 登录页
│   │   ├── index/         # 首页
│   │   ├── theme/         # 主题推荐
│   │   ├── meeting/       # 会议记录
│   │   ├── compare/       # 同龄对比
│   │   ├── family/        # 家庭档案
│   │   ├── add-meeting/   # 新建会议
│   │   ├── meeting-detail/# 会议详情
│   │   ├── profile/       # 个人中心
│   │   ├── settings/      # 设置
│   │   └── statistics/    # 数据统计
│   ├── components/        # 公共组件
│   ├── App.vue            # 应用入口
│   ├── main.js            # 入口文件
│   ├── pages.json         # 页面配置
│   ├── manifest.json      # 应用配置
│   └── uni.scss           # 全局样式
├── docs/                  # 文档和资源
│   └── html/              # 原始静态HTML页面（已归档）
├── index.html             # H5入口
├── vite.config.js         # Vite配置
└── package.json           # 项目依赖
```

## 功能模块

| 模块 | 功能描述 |
|------|----------|
| 登录 | 用户登录注册 |
| 首页 | 会议概览、待办事项、快捷入口 |
| 主题推荐 | AI推荐话题、热门话题、分类浏览 |
| 会议记录 | 历史会议列表、会议统计、新建会议 |
| 同龄对比 | 热门话题排行、家庭参与度对比 |
| 家庭档案 | 家庭成员、价值观、成长里程碑 |
| 会议详情 | 会议决议、会议纪要、参与人员 |
| 个人中心 | 用户数据、功能设置、退出登录 |
| 设置 | 账号设置、通知设置、隐私设置 |
| 数据统计 | 会议趋势、决议完成率、参与情况 |

## 注意事项

- H5端访问地址：http://localhost:8080
- 微信小程序需要在微信开发者工具中导入 `dist/dev/mp-weixin` 目录
- 原始静态HTML页面保存在 `docs/html/` 目录下，可供参考
