// 云函数：dissolveFamily
// 服务端执行，不受 _openid 权限限制，可删除家庭内所有关联记录
//
// 调用方式（客户端）：
//   wx.cloud.callFunction({ name: 'dissolveFamily', data: { familyId } })
//
// 返回：
//   { success: true }  成功
//   { success: false, message: '...' }  失败（familyId 缺失等）

const cloud = require('wx-server-sdk')

cloud.init({ env: cloud.DYNAMIC_CURRENT_ENV })

const db = cloud.database()

// 集合名称（与客户端 db.js 保持一致）
const COLLECTIONS = {
  FAMILIES:    'families',
  MEMBERS:     'members',
  MEETINGS:    'meetings',
  AGENDAS:     'agendas',
  INTERACTIONS:'interactions',
  POINTS:      'points',
  FAVORITES:   'activity_favorites',
  TODOS:       'todos',
  PARTICIPATIONS: 'activity_participations'
}
const COLL_JOIN_REQUESTS = 'join_requests'

/**
 * 批量删除集合中 where 条件匹配的所有记录
 * 云函数端使用 collection.where().remove() 一次性批量删除，无需逐条遍历
 */
async function deleteWhere(collName, where) {
  try {
    await db.collection(collName).where(where).remove()
  } catch (e) {
    // 集合不存在或无记录时跳过
    const msg = String(e && (e.message || e.errMsg) || '')
    if (!msg.includes('not exist') && !msg.includes('-502005')) {
      console.warn(`[dissolveFamily] 批量删除 ${collName} 失败:`, msg)
    }
  }
}

exports.main = async (event) => {
  const { familyId } = event

  if (!familyId) {
    return { success: false, message: 'familyId 不能为空' }
  }

  try {
    // 1. 删除所有家庭成员
    await deleteWhere(COLLECTIONS.MEMBERS, { familyId })

    // 2. 删除所有会议
    await deleteWhere(COLLECTIONS.MEETINGS, { familyId })

    // 3. 删除所有积分记录
    await deleteWhere(COLLECTIONS.POINTS, { familyId })

    // 4. 删除所有加入申请
    await deleteWhere(COLL_JOIN_REQUESTS, { familyId })

    // 5. 删除所有待办事项
    await deleteWhere(COLLECTIONS.TODOS, { familyId })

    // 6. 删除所有活动参与记录
    await deleteWhere(COLLECTIONS.PARTICIPATIONS, { familyId })

    // 7. 最后删除家庭文档本体
    try {
      await db.collection(COLLECTIONS.FAMILIES).doc(familyId).remove()
    } catch (e) {
      const msg = String(e && (e.message || e.errMsg) || '')
      // 已不存在则视为成功
      if (!msg.includes('not exist') && !msg.includes('-503001')) {
        throw e
      }
    }

    return { success: true }
  } catch (err) {
    const msg = String(err && (err.message || err.errMsg) || '未知错误')
    console.error('[dissolveFamily] 执行失败:', msg)
    return { success: false, message: msg }
  }
}
