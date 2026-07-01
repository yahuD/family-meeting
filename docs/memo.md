1.基于现有的代码，熟悉整个项目的架构和功能，输出一份项目文档到当前目录下，文档名称为`project.md`
2.如果存在`project.md`文件，则直接更新该文件
3.项目要基于腾讯云的cloudbase环境开发，采用混合架构，管理端：前端采用vue3，后端采用java springboot，数据库采用mysql，缓存采用redis；小程序：使用uni-app框架
4.需要部署到腾讯云的cloudbase环境，所以需要提供一个可执行的docker镜像，镜像名称为`family-meeting`
5.小程序聚焦于家庭亲子关系的成长，提供一个简单的界面，所有小程序上实现的功能都要聚焦围绕这个目标展开。
6.小程序依赖服务端，服务端负责提供AI能力，AI能力的核心是通过专业的教育专家身份，为用户提供专业的教育建议和日常沟通指导。
7.必要情况，可推翻小程序现有的功能，重新编排需求和计划，以满足用户的新需求。
8.有任何疑问，可以随时和我沟通，以确保我的目标和意图你完全理解


2026-06-26
1.AI输出的内容好像是md格式的，怎么在聊天界面里面显示出来md格式的内容
2.管理后台，系统设置，AI引擎设置，温度有什么用，最大token确认下有没有起作用，为什么我设置了别的数值，刷新后又是2000了
3.怎么设置合适的token和温度
4.✅ 对话监控，增加一列，显示使用的是什么模式，是通用还是针对指定的孩子（已实现：fm_conversations.child_name + ChatMonitor.vue 对话模式列）
5.✅ 管理后台，仪表盘，需要更新各项数据

2026-06-26 晚间
✅ AI 记忆系统一期上线：
  - 短期记忆：每次 API 调用携带最近 N 条历史消息（默认20，可配置0-50）
  - 用户画像：每次对话后异步提取用户关键信息，JSON 增量深合并，注入 system prompt
  - 对话模式感知：fm_conversations.child_name 标记，切换孩子自动隔离上下文
  - 小程序：新增"AI 了解的我"页面（subpackages/profile/ai-profile）
  - 管理后台：Settings 可配置上下文消息数，ChatMonitor 显示对话模式 + 用户画像
  待后续迭代：
  - 中长期记忆（对话摘要 + 向量 RAG）
  - 画像准确性优化（用户反馈纠偏机制）

2026-07-01
📋 客户端版本检测方案（规划中，待后续实现）
  - 需求：服务端需要知道当前用户使用的小程序版本（2.3.0 / 2.4.0），以便按版本控制功能开关、灰度发布、API 兼容
  - 原理：微信平台自动在每个 wx.request 的 HTTP Referer 头中注入版本号
    格式：https://servicewechat.com/{appid}/{version}/page-frame.html
    例如：https://servicewechat.com/wx55340aa5e9d3729c/2.3.0/page-frame.html
  - 实现：纯服务端改动，无需修改小程序代码
    1. 新增 ClientVersionInterceptor 或扩展现有 RefererFilter，从 Referer 中正则提取版本号
    2. 存入 request attribute（request.setAttribute("clientVersion", "2.3.0")）
    3. Controller / Service 通过 @RequestAttribute 或 request.getAttribute 获取
    4. 可进一步写入 sys_config 或缓存，配合管理后台做版本化功能开关
  - 注意：开发版 Referer 含 "devtools"、体验版含 "trial"，不含版本号，需兜底处理
  - 参考：server/common/.../filter/RefererFilter.java 已有 Referer 读取逻辑，可复用思路

✅ 「一刻」重大改版：家长挑战 → 家长观察记录
  - 核心方向：从"每周挑战打卡"转变为"每日观察记录"（一句话记录孩子日常瞬间）
  - 数据库：新增 fm_child_observations 表（user_id + child_profile_id + content + mood + observed_at）
  - 后端：ObservationController + ObservationService + Mapper（完整 CRUD API，/v1/observations）
  - 小程序：重写 moment.vue（观察输入框 + 心情选择 + 孩子关联 + 历史时间线）
  - AI 联动：buildSystemPrompt 自动注入近7天观察记录，AI 回复关联家长真实记录的场景
  - 设计决策：观察通过 child_profile_id（FK → fm_child_profiles.id）关联孩子，避免跨家庭同名问题
  - 原挑战系统保留不动，后续评估是否 soft-deprecate
  - ✅ 照片功能：观察记录支持可选照片上传
    - 数据库：V8__observation_image.sql — fm_child_observations 加 image_url + thumb_url 字段
    - 后端：ObservationService.uploadImage() + POST /v1/observations/upload-image
    - 缩略图：Thumbnailator 200×200 等比缩放
    - 存储路径：{profile}/observations/{userId}/{yyyyMMdd}/{uuid}.jpg（通过 /profile/ 映射访问）
    - 小程序：moment.vue — 输入区照片选择按钮 + 预览 + 删除，记录列表缩略图展示 + 点击预览原图
