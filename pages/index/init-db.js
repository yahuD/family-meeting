// pages/index/init-db.js - 数据库初始化页面
const db = require('../../utils/db.js')

Page({
  data: {
    loading: false,
    message: '',
    collections: [
      { name: 'families', desc: '家庭信息' },
      { name: 'members', desc: '家庭成员' },
      { name: 'meetings', desc: '会议记录' },
      { name: 'agendas', desc: '会议议程' },
      { name: 'interactions', desc: '会议互动' },
      { name: 'activities', desc: '亲子活动' },
      { name: 'points', desc: '积分记录' }
    ]
  },

  onLoad() {
    this.initDatabase()
  },

  async initDatabase() {
    this.setData({ loading: true, message: '正在初始化数据库...' })
    
    const results = []
    
    for (const col of this.data.collections) {
      try {
        // 尝试查询集合（如果不存在会报错）
        await db.count(col.name)
        results.push({ name: col.name, status: 'ok', desc: col.desc })
      } catch (e) {
        results.push({ name: col.name, status: 'error', desc: col.desc, error: e.message })
      }
    }
    
    this.setData({ 
      loading: false,
      message: '数据库初始化完成！',
      results: results
    })
    
    // 检查是否有错误
    const hasError = results.some(r => r.status === 'error')
    if (hasError) {
      wx.showModal({
        title: '提示',
        content: '部分数据库集合未创建，是否查看创建指南？',
        success: (res) => {
          if (res.confirm) {
            this.showGuide()
          }
        }
      })
    } else {
      wx.showToast({ title: '初始化成功', icon: 'success' })
    }
  },

  showGuide() {
    const guide = `请按以下步骤创建数据库集合：

1. 打开微信开发者工具
2. 点击右侧「云开发」按钮
3. 在云开发控制台，点击「数据库」
4. 点击「+」添加集合
5. 依次创建以下集合：
   - families（家庭信息）
   - members（家庭成员）
   - meetings（会议记录）
   - agendas（会议议程）
   - interactions（会议互动）
   - activities（亲子活动）
   - points（积分记录）

创建后刷新页面即可正常使用。`
    
    wx.showModal({
      title: '数据库创建指南',
      content: guide,
      showCancel: false
    })
  }
})
