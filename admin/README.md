# 家晤管理后台 (Admin)

基于 Vue3 + Vite + TDesign Vue 构建的管理后台。

## 技术栈
- **框架**: Vue 3 + Vite
- **UI 组件**: TDesign Vue Next
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP**: Axios

## 目录结构
```
admin/
├── src/
│   ├── views/          # 页面视图
│   │   ├── dashboard/  # 数据看板
│   │   ├── users/      # 用户管理
│   │   ├── families/   # 家庭管理
│   │   ├── activities/ # 活动管理
│   │   └── settings/   # 系统设置
│   ├── components/     # 公共组件
│   ├── api/            # API 请求层
│   ├── store/          # Pinia stores
│   ├── router/         # 路由配置
│   ├── utils/          # 工具函数
│   └── styles/         # 全局样式
├── index.html
├── vite.config.ts
└── package.json
```

## 开发
```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建
npm run build
```
