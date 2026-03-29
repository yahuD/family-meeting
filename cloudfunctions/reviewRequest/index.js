const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_ENV })
const db = cloud.database()
const _ = db.command

exports.main = async (event, context) => {
  const { requestId, action } = event
  const { OPENID } = cloud.getWXContext()

  console.log('[reviewRequest] 开始审核:', { requestId, action, openid: OPENID })

  if (!requestId || !action) {
    return { success: false, error: '参数缺失' }
  }

  if (action !== 'approve' && action !== 'reject') {
    return { success: false, error: '无效的action' }
  }

  try {
    // 获取申请记录
    const reqRes = await db.collection('join_requests').doc(requestId).get()
    const req = reqRes.data

    if (!req) {
      return { success: false, error: '申请记录不存在' }
    }

    if (req.status !== 'pending') {
      return { success: false, error: '该申请已处理' }
    }

    console.log('[reviewRequest] 申请记录:', { _id: req._id, familyId: req.familyId, status: req.status })

    // 验证操作人是否是家庭创建者
    const familyRes = await db.collection('families').doc(req.familyId).get()
    const family = familyRes.data

    if (!family) {
      return { success: false, error: '家庭不存在' }
    }

    // 检查权限：创建者或管理员可以审核
    const membersRes = await db.collection('members').where({
      familyId: req.familyId,
      userId: OPENID
    }).get()

    const myMember = membersRes.data[0]
    if (!myMember || (myMember.role !== 'creator' && myMember.role !== 'admin')) {
      return { success: false, error: '无权限审核' }
    }

    const serverDate = db.serverDate()

    if (action === 'approve') {
      let memberId

      if (req.requestType === 'bind') {
        // 绑定已有成员
        await db.collection('members').doc(req.targetMemberId).update({
          data: {
            userId: req.userId,
            name: req.name,
            avatar: req.avatar || '',
            updateTime: serverDate
          }
        })
        memberId = req.targetMemberId
      } else {
        // 创建新成员
        const memberResult = await db.collection('members').add({
          data: {
            familyId: req.familyId,
            userId: req.userId,
            name: req.name,
            avatar: req.avatar || '',
            role: 'member',
            memberRole: req.memberRole || 'other',
            points: 0,
            joinTime: serverDate,
            updateTime: serverDate
          }
        })
        memberId = memberResult._id

        // 更新成员数量
        await db.collection('families').doc(req.familyId).update({
          data: { memberCount: _.inc(1) }
        })
      }

      // 更新申请状态
      await db.collection('join_requests').doc(requestId).update({
        data: {
          status: 'approved',
          reviewTime: serverDate,
          updateTime: serverDate
        }
      })

      console.log('[reviewRequest] 审核通过完成:', { memberId })
      return { success: true, memberId, action: 'approve' }

    } else {
      // 拒绝申请
      await db.collection('join_requests').doc(requestId).update({
        data: {
          status: 'rejected',
          reviewTime: serverDate,
          updateTime: serverDate
        }
      })

      console.log('[reviewRequest] 审核拒绝完成')
      return { success: true, action: 'reject' }
    }

  } catch (err) {
    console.error('[reviewRequest] 审核失败:', err)
    return { success: false, error: err.message || '审核失败' }
  }
}
