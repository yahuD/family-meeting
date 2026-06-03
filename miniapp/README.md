# 家晤小程序 (MiniApp)

基于 Uni-app (Vue3) 构建的跨端小程序，支持微信、支付宝、抖音等多平台。

## 技术栈
- **框架**: Uni-app 3.x (Vue3)
- **状态管理**: Pinia
- **UI 组件**: uni-ui
- **构建工具**: Vite

## 目录结构
```
miniapp/
├── src/
│   ├── pages/          # 主包页面（TabBar）
│   │   ├── index/      # 首页
│   │   ├── records/    # 记录
│   │   ├── activity/   # 活动
│   │   └── profile/    # 我的
│   ├── subpackages/    # 分包
│   │   ├── family/     # 家庭管理
│   │   ├── meeting/    # 计划管理
│   │   ├── kid/        # 儿童专区
│   │   ├── ai/         # AI 助手
│   │   └── profile/    # 设置相关
│   ├── components/     # 公共组件
│   ├── api/            # API 请求层
│   ├── store/          # Pinia stores
│   ├── utils/          # 工具函数
│   ├── styles/         # 全局样式
│   └── static/         # 静态资源
├── manifest.json       # Uni-app 配置
├── pages.json          # 路由/TabBar 配置
└── package.json
```

## 开发
```bash
# 安装依赖
npm install

# 微信小程序
npm run dev:mp-weixin

# 支付宝小程序
npm run dev:mp-alipay

# 构建
npm run build:mp-weixin
```
