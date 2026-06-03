// 云函数：删除或更新家庭成员
const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_ENV })

exports.main = async (event, context) => {
  const { action, memberId, familyId, updateData } = event

  if (!memberId) {
    return { success: false, message: '参数不完整' }
  }

  const db = cloud.database()

  try {
    if (action === 'update') {
      // 更新成员信息（姓名、角色等）
      const data = {}
      if (updateData) {
        if (updateData.name !== undefined) data.name = updateData.name
        if (updateData.memberRole !== undefined) data.memberRole = updateData.memberRole
      }
      await db.collection('members').doc(memberId).update({ data })
      return { success: true }
    }

    if (action === 'delete') {
      if (!familyId) return { success: false, message: '缺少 familyId' }

      // 1. 删除成员记录
      await db.collection('members').doc(memberId).remove()

      // 2. 更新家庭成员数量
      await db.collection('families').doc(familyId).update({
        data: { memberCount: db.command.inc(-1) }
      })

      return { success: true }
    }

    return { success: false, message: '未知操作' }
  } catch (err) {
    console.error(`[deleteMember] ${action} 失败`, err)
    return { success: false, message: err.message || '操作失败' }
  }
}
