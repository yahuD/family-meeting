// 云函数：clearAllData
// 服务端执行，不受客户端权限限制，一次性清空所有集合的全部数据
//
// 调用方式（客户端）：
//   wx.cloud.callFunction({ name: 'clearAllData' })
//
// 返回：
//   { success: true, totalDeleted: N, details: { col: count, ... } }
//   { success: false, message: '...' }

const cloud = require('wx-server-sdk')

cloud.init({ env: cloud.DYNAMIC_CURRENT_ENV })

const db = cloud.database()

// 需要清空的所有集合
const ALL_COLLECTIONS = [
  'users',
  'families',
  'members',
  'meetings',
  'agendas',
  'interactions',
  'activities',
  'points',
  'activity_favorites',
  'todos',
  'activity_participations',
  'join_requests',
  'ai_logs'
]

/**
 * 清空单个集合的所有文档
 * 云函数端可使用 where({}).remove() 批量删除，无需逐条遍历
 * 返回删除的文档数（若集合不存在则返回 0）
 */
async function clearCollection(collName) {
  try {
    // 云函数端 where({}) 配合 remove() 可批量删除所有记录
    const res = await db.collection(collName).where({
      _id: db.command.exists(true)
    }).remove()
    const deleted = (res && res.removed) || 0
    console.log(`[clearAllData] ${collName}: 删除 ${deleted} 条`)
    return deleted
  } catch (e) {
    const msg = String(e && (e.message || e.errMsg) || '')
    // 集合不存在时跳过，不视为错误
    if (msg.includes('not exist') || msg.includes('-502005')) {
      console.log(`[clearAllData] ${collName}: 集合不存在，跳过`)
      return 0
    }
    console.error(`[clearAllData] ${collName} 清空失败:`, msg)
    throw e
  }
}

exports.main = async (event, context) => {
  // 安全校验：要求调用方传入 confirm 字段
  if (event.confirm !== 'DELETE') {
    return { success: false, message: '缺少确认参数，操作被拒绝' }
  }

  const details = {}
  const errors = []
  let totalDeleted = 0

  for (const col of ALL_COLLECTIONS) {
    try {
      const count = await clearCollection(col)
      details[col] = count
      totalDeleted += count
    } catch (e) {
      const msg = String(e && (e.message || e.errMsg) || '未知错误')
      details[col] = `ERROR: ${msg}`
      errors.push(col)
    }
  }

  if (errors.length > 0) {
    console.error('[clearAllData] 部分集合清空失败:', errors)
    return {
      success: false,
      message: `部分集合清空失败：${errors.join(', ')}`,
      totalDeleted,
      details
    }
  }

  console.log(`[clearAllData] 全部清空完成，共删除 ${totalDeleted} 条`)
  return { success: true, totalDeleted, details }
}
