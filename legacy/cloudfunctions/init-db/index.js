// cloudfunctions/init-db/index.js - 初始化数据库集合
const cloud = require('wx-server-sdk')

cloud.init()

const db = cloud.database()
const _ = db.command

// 要创建的集合列表
const collections = [
  'families',
  'members',
  'meetings', 
  'agendas',
  'interactions',
  'activities',
  'points'
]

exports.main = async (event, context) => {
  const results = []
  
  // 获取环境信息
  const envId = cloud.DYNAMIC_CURRENT_ENV
  
  results.push({
    message: `环境ID: ${envId}`,
    status: 'info'
  })
  
  results.push({
    message: '请在云开发控制台手动创建以下集合：',
    collections: collections,
    status: 'manual'
  })
  
  // 测试数据库连接
  try {
    await db.collection('families').count()
    results.push({
      message: 'families 集合已存在',
      status: 'exists'
    })
  } catch(e) {
    results.push({
      message: 'families 集合不存在，需要创建',
      status: 'not_exists'
    })
  }
  
  return {
    success: true,
    envId: envId,
    results: results
  }
}
