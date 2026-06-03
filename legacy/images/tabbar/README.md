# 底部导航图标说明

## 当前状态
已创建 SVG 格式的图标文件，位于 `images/tabbar/` 目录下。

## 图标列表
- `home.svg` - 首页（未选中）
- `home-active.svg` - 首页（选中）
- `records.svg` - 记录（未选中）
- `records-active.svg` - 记录（选中）
- `activity.svg` - 活动（未选中）
- `activity-active.svg` - 活动（选中）
- `profile.svg` - 我的（未选中）
- `profile-active.svg` - 我的（选中）

## 需要的操作
微信小程序的 tabBar 图标必须使用 PNG 格式，需要将 SVG 转换为 PNG。

### 方法1：使用在线工具（推荐）
1. 访问在线 SVG 转 PNG 工具，如：
   - https://www.aconvert.com/cn/image/svg-to-png/
   - https://cloudconvert.com/svg-to-png
2. 上传 SVG 文件
3. 设置尺寸为 81x81 像素
4. 下载 PNG 文件
5. 将 PNG 文件重命名为对应的文件名（去除 .svg 后缀）
6. 将所有 PNG 文件放入 `images/tabbar/` 目录
7. 删除原有的 SVG 文件

### 方法2：使用命令行工具
如果安装了 Node.js，可以使用 `sharp` 或 `sharp-cli`：

```bash
# 安装 sharp-cli
npm install -g sharp-cli

# 转换所有 SVG 到 PNG
sharp-cli -i home.svg -o home.png -w 81 -h 81
sharp-cli -i home-active.svg -o home-active.png -w 81 -h 81
sharp-cli -i records.svg -o records.png -w 81 -h 81
sharp-cli -i records-active.svg -o records-active.png -w 81 -h 81
sharp-cli -i activity.svg -o activity.png -w 81 -h 81
sharp-cli -i activity-active.svg -o activity-active.png -w 81 -h 81
sharp-cli -i profile.svg -o profile.png -w 81 -h 81
sharp-cli -i profile-active.svg -o profile-active.png -w 81 -h 81
```

### 方法3：使用设计软件
1. 使用 Figma、Sketch、Adobe XD 或其他设计软件
2. 打开 SVG 文件
3. 导出为 PNG 格式
4. 设置尺寸为 81x81 像素
5. 保存到 `images/tabbar/` 目录

### 方法4：使用开发者工具（最简单）
如果你没有合适的工具，可以：
1. 使用截图工具截图 SVG 预览
2. 使用画图工具调整大小到 81x81 像素
3. 保存为 PNG 格式

## 文件要求
- 格式：PNG
- 尺寸：建议 81x81 像素（微信推荐）
- 颜色：未选中状态使用灰色 (#636E72)，选中状态使用主题色 (#FF9F43)
- 背景：透明

## 完成后
1. 确保所有 PNG 文件都在 `images/tabbar/` 目录下
2. 文件名与 app.json 中的配置一致
3. 重新编译小程序
4. 检查底部导航栏是否显示图标

## 注意事项
- PNG 文件必须存在，否则 tabBar 不会显示
- 文件名必须与 app.json 中的配置完全一致
- 图标大小建议不超过 40kb
