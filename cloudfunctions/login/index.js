// cloudfunctions/login/index.js
// 云函数：获取用户登录态

const cloud = require('wx-server-sdk')

cloud.init({ env: cloud.DYNAMIC_CURRENT_ENV })

const COLLECTION_USERS = 'users'

exports.main = async (event, context) => {
  const wxContext = cloud.getWXContext()
  const openid = wxContext.OPENID
  const appid = wxContext.APPID
  const unionid = wxContext.UNIONID

  // 记录/更新用户信息到 users 集合
  if (openid) {
    try {
      const db = cloud.database()
      const _ = db.command

      // 查询是否已存在用户记录
      const existRes = await db.collection(COLLECTION_USERS)
        .where({ _openid: openid })
        .limit(1)
        .get()

      if (existRes.data && existRes.data.length > 0) {
        // 已存在，更新最后登录时间
        await db.collection(COLLECTION_USERS).doc(existRes.data[0]._id).update({
          data: {
            lastLoginTime: db.serverDate()
          }
        })
      } else {
        // 不存在，创建新用户记录
        await db.collection(COLLECTION_USERS).add({
          data: {
            _openid: openid,
            appid: appid,
            unionid: unionid || '',
            createTime: db.serverDate(),
            lastLoginTime: db.serverDate()
          }
        })
      }
    } catch (e) {
      console.warn('[login] 用户记录写入失败:', e.message)
    }
  }
  
  return {
    openid: openid,
    appid: appid,
    unionid: unionid
  }
}
