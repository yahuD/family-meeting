// utils/db.js - 数据库操作工具类（云开发版）

/**
 * 动态获取 wx.cloud 实例
 * 避免模块 require 时 wx.cloud.init() 尚未完成导致 access_token missing
 */
function getCloud() {
  if (!wx.cloud) throw new Error('wx.cloud 不可用，请确认基础库版本 >= 2.2.3')
  return wx.cloud
}

/**
 * 深度清洗云开发返回的数据，将所有 ServerDate 对象转为时间戳数字。
 *
 * 微信云开发从数据库读出的时间字段（serverDate()）在客户端被反序列化为
 * 内部对象（含 $date 属性），直接传给 setData 时，框架无法序列化这类对象，
 * 会在控制台打印 "[] [object Object]" 警告。此函数递归遍历整个返回值，
 * 将这类对象统一转为 number（毫秒时间戳），确保 setData 可安全处理。
 */
function sanitize(val) {
  if (val === null || val === undefined) return val
  // ServerDate 序列化后的格式：{ $date: number }
  if (typeof val === 'object' && !Array.isArray(val) && typeof val.$date === 'number') {
    return val.$date
  }
  // Date 实例 → 时间戳
  if (val instanceof Date) return val.getTime()
  // 数组递归
  if (Array.isArray(val)) return val.map(sanitize)
  // 对象递归：只枚举自有可枚举键，跳过 SDK 内部不可序列化的原型方法
  if (typeof val === 'object') {
    const result = {}
    for (const key of Object.keys(val)) {
      result[key] = sanitize(val[key])
    }
    return result
  }
  return val
}

/**
 * 安全地将任意值序列化为字符串，用于错误日志输出。
 *
 * 直接使用 JSON.stringify(err) 序列化云开发 SDK 错误对象时，可能因循环引用
 * 或不可序列化的属性而抛出 TypeError，导致控制台出现二次 [object Object] 输出。
 * 此函数在序列化失败时降级返回 errMsg / message / toString，永不抛出异常。
 */
function safeStringify(val) {
  if (val === null || val === undefined) return String(val)
  if (typeof val === 'string') return val
  if (typeof val !== 'object') return String(val)
  // 优先取人类可读字段
  if (val.errMsg) return String(val.errMsg)
  if (val.message) return String(val.message)
  try {
    return JSON.stringify(val)
  } catch (e) {
    // 循环引用等情况降级处理
    try { return val.toString() } catch (_) { return '[不可序列化的错误对象]' }
  }
}

/**
 * 将云开发 SDK 返回的错误对象规范化为标准 Error
 * 云开发错误对象通常是 { errCode, errMsg, ... }，没有标准 .message
 * 上层 catch 用 error.message 时若取到 undefined，会导致 showToast title 为 undefined/[object Object]
 */
function normalizeError(err) {
  if (err instanceof Error) return err
  const msg = (typeof err === 'string') ? err : safeStringify(err) || '未知错误'
  const e = new Error(String(msg))
  if (err && err.errCode) e.errCode = err.errCode
  return e
}

// ==================== 家庭成员身份定义 ====================

/**
 * 成员身份列表（roleKey 写入数据库，label 用于展示，emoji 用于头像）
 *
 * 规则：除"其他"外，每种身份在一个家庭内只能有一位真实用户持有
 * （_openid 不为空的 member 才算占用，纯手动添加的离线成员不占用）
 */
const ROLES = [
  { key: 'dad',       label: '爸爸',   emoji: '👨' },
  { key: 'mom',       label: '妈妈',   emoji: '👩' },
  { key: 'grandpa_p', label: '爷爷',   emoji: '👴' },
  { key: 'grandma_p', label: '奶奶',   emoji: '👵' },
  { key: 'grandpa_m', label: '外公',   emoji: '👴' },
  { key: 'grandma_m', label: '外婆',   emoji: '👵' },
  { key: 'child1',    label: '大宝',   emoji: '🧒' },
  { key: 'child2',    label: '二宝',   emoji: '🧒' },
  { key: 'child3',    label: '三宝',   emoji: '🧒' },
  { key: 'other',     label: '其他',   emoji: '🙂' }
]

/**
 * 查询该家庭内已被真实用户占用的身份 key 数组
 * 判断条件：members 中 _openid 不为空（云开发写入时会自动带 _openid）
 * "其他"身份永不列入占用名单（可重复选择）
 */
async function getFamilyTakenRoles(familyId) {
  const res = await query(COLLECTIONS_MEMBERS_PLACEHOLDER, { familyId })
  const members = res.data || []
  return members
    .filter(m => m._openid && m.memberRole && m.memberRole !== 'other')
    .map(m => m.memberRole)
}

// 占位符，COLLECTIONS 对象在下方定义，这里先声明变量避免前向引用
// 实际调用时 COLLECTIONS 已经初始化完成
const COLLECTIONS_MEMBERS_PLACEHOLDER = 'members'

/**
 * 数据库集合名称
 */
const COLLECTIONS = {
  FAMILIES: 'families',      // 家庭集合
  MEMBERS: 'members',        // 家庭成员集合
  MEETINGS: 'meetings',       // 会议集合
  AGENDAS: 'agendas',         // 议程集合
  INTERACTIONS: 'interactions',  // 互动记录集合
  ACTIVITIES: 'activities',    // 活动集合
  POINTS: 'points',            // 积分集合
  FAVORITES: 'activity_favorites',  // 活动收藏集合
  TODOS: 'todos',            // 待办事项集合（与议程/会议关联）
  ACTIVITY_PARTICIPATIONS: 'activity_participations',  // 活动参与记录集合
  USERS: 'users'            // 用户信息集合（登录时自动记录）
}

/**
 * 通用查询方法
 */
async function query(collectionName, where = {}, options = {}) {
  const { orderBy, limit = 20, skip = 0, field } = options
  
  let dbQuery = getCloud().database().collection(collectionName).where(where)
  
  if (orderBy) {
    dbQuery = dbQuery.orderBy(orderBy.field, orderBy.order)
  }
  
  if (skip) {
    dbQuery = dbQuery.skip(skip)
  }
  
  if (limit) {
    dbQuery = dbQuery.limit(limit)
  }
  
  if (field) {
    dbQuery = dbQuery.field(field)
  }
  
  try {
    const res = await dbQuery.get()
    // 清洗 ServerDate 对象，防止 setData 时框架输出 "[] [object Object]"
    return sanitize(res)
  } catch (err) {
    // 集合尚未创建时（errCode -502005），视为空集合，返回空数组
    const errMsg = err && (err.errMsg || err.message || '')
    const isNotExist =
      err.errCode === -502005 ||
      errMsg.includes('collection not exists') ||
      errMsg.includes('not exist')
    if (isNotExist) {
      console.warn(`[db] 集合 "${collectionName}" 不存在，请在云开发控制台手动创建该集合。`)
      return { data: [] }
    }
    throw normalizeError(err)
  }
}

/**
 * 获取单条记录
 * 当记录不存在（errCode -503001 / -502005）时返回 { data: null } 而非抛出异常
 */
async function getById(collectionName, id) {
  try {
    const res = await getCloud().database().collection(collectionName).doc(id).get()
    // 清洗 ServerDate 对象，防止 setData 时框架输出 "[] [object Object]"
    return sanitize(res)
  } catch (err) {
    const code = err.errCode || err.code
    const errMsg = err && (err.errMsg || err.message || '')
    // -503001: 记录不存在; -502005: 集合不存在
    const isNotFound =
      code === -503001 ||
      code === -502005 ||
      errMsg.includes('not exist') ||
      errMsg.includes('document not found') ||
      errMsg.includes('no document')
    if (isNotFound) return { data: null }
    throw normalizeError(err)
  }
}

/**
 * 添加记录
 */
async function add(collectionName, data) {
  return await getCloud().database().collection(collectionName).add({
    data: {
      ...data,
      createTime: getCloud().database().serverDate(),
      updateTime: getCloud().database().serverDate()
    }
  })
}

/**
 * 更新记录
 */
async function update(collectionName, id, data) {
  console.log('[update] 开始更新:', collectionName, id, JSON.stringify(data))
  try {
    const result = await getCloud().database().collection(collectionName).doc(id).update({
      data: {
        ...data,
        updateTime: getCloud().database().serverDate()
      }
    })
    console.log('[update] 更新结果:', JSON.stringify(result))
    return result
  } catch (err) {
    console.error('[update] 更新失败:', err)
    throw err
  }
}

/**
 * 删除记录
 */
async function remove(collectionName, id) {
  return await getCloud().database().collection(collectionName).doc(id).remove()
}

/**
 * 统计数量
 */
async function count(collectionName, where = {}) {
  const result = await getCloud().database().collection(collectionName).where(where).count()
  return result.total
}

// ==================== 家庭相关 ====================

/**
 * 脱敏姓名（保留首字，其余替换为 *）
 * 例：张三 → 张*，Alexander → A*******
 */
function maskName(name) {
  if (!name || name.length === 0) return '*'
  if (name.length === 1) return name
  return name[0] + '*'.repeat(name.length - 1)
}

/**
 * 创建家庭
 *
 * 执行顺序：
 *  1. 先创建家庭文档（暂不写 createMemberId，因为此时成员 _id 尚未生成）
 *  2. 再创建创建者的成员文档，获得真实 memberId
 *  3. 最后将真实 memberId 回写到家庭文档的 createMemberId 字段
 *
 * 此前曾传入占位符 'temp' 作为 createMemberId，导致 profile 页面
 * isCreator 判断（familyRes.data.createMemberId === memberId）永远为 false，
 * 创建人看不到「注销家庭」按钮。
 */
async function createFamily(familyName, creatorInfo) {
  // 第一步：创建家庭（createMemberId 留空，稍后回填）
  const result = await add(COLLECTIONS.FAMILIES, {
    name: familyName,
    avatar: '',
    inviteCode: generateInviteCode(),
    memberCount: 1,
    createMemberId: '',
    createUserId: creatorInfo.userId || '',  // 冗余存储创建者 openid，用于 isCreator 兜底判断
    createTime: getCloud().database().serverDate()
  })
  const familyId = result._id

  // 第二步：创建者成为家庭管理员，获得真实 memberId
  const memberResult = await add(COLLECTIONS.MEMBERS, {
    familyId,
    userId: creatorInfo.userId,
    name: creatorInfo.name,
    avatar: creatorInfo.avatar || '',
    role: 'admin',
    memberRole: creatorInfo.memberRole || 'other',
    points: 0,
    joinTime: getCloud().database().serverDate()
  })
  const memberId = memberResult._id

  // 第三步：将真实 memberId 回写到家庭文档，保证 isCreator 判断准确
  await update(COLLECTIONS.FAMILIES, familyId, { createMemberId: memberId })

  return {
    _id: familyId,
    memberId
  }
}

/**
 * 通过邀请码加入家庭
 */
async function joinFamilyByCode(inviteCode, memberInfo) {
  // 通过邀请码查找家庭
  const families = await query(COLLECTIONS.FAMILIES, { inviteCode })
  
  if (!families.data || families.data.length === 0) {
    throw new Error('邀请码无效')
  }
  
  const family = families.data[0]
  
  // 检查是否已经是家庭成员
  const members = await query(COLLECTIONS.MEMBERS, {
    familyId: family._id,
    userId: memberInfo.userId
  })
  
  if (members.data && members.data.length > 0) {
    throw new Error('您已经是家庭成员了')
  }
  
  // 添加成员
  const result = await add(COLLECTIONS.MEMBERS, {
    familyId: family._id,
    userId: memberInfo.userId,
    name: memberInfo.name,
    avatar: memberInfo.avatar || '',
    role: 'member',
    memberRole: memberInfo.memberRole || 'other',
    points: 0,
    joinTime: getCloud().database().serverDate()
  })
  
  // 更新家庭成员数量
  await getCloud().database().collection(COLLECTIONS.FAMILIES).doc(family._id).update({
    data: {
      memberCount: getCloud().database().command.inc(1)
    }
  })
  
  return result
}

/**
 * 获取家庭成员列表
 */
async function getFamilyMembers(familyId) {
  return await query(COLLECTIONS.MEMBERS, { familyId })
}

/**
 * 通过邀请码查找家庭（含创建人脱敏姓名），不自动加入
 */
async function findFamilyByCode(inviteCode) {
  const families = await query(COLLECTIONS.FAMILIES, { inviteCode })
  if (!families.data || families.data.length === 0) {
    return null
  }
  const family = families.data[0]

  // 查询创建者昵称
  let creatorNameMasked = '管理员'
  try {
    const adminRes = await query(COLLECTIONS.MEMBERS, {
      familyId: family._id,
      role: 'admin'
    }, { limit: 1 })
    if (adminRes.data && adminRes.data.length > 0) {
      creatorNameMasked = maskName(adminRes.data[0].name || '管理员')
    }
  } catch (e) { /* ignore */ }

  return {
    ...family,
    creatorNameMasked
  }
}

// ==================== 加入申请/审核相关 ====================

const COLLECTIONS_JOIN_REQUESTS = 'join_requests'

/**
 * 提交加入家庭申请
 * status: pending / approved / rejected
 * applicantInfo: { userId, name, avatar, memberRole?, requestType?, targetMemberId? }
 */
async function submitJoinRequest(familyId, applicantInfo) {
  // 检查是否已有待审核申请
  const existing = await query(COLLECTIONS_JOIN_REQUESTS, {
    familyId,
    userId: applicantInfo.userId,
    status: 'pending'
  })
  if (existing.data && existing.data.length > 0) {
    throw new Error('您已提交过申请，请等待管理员审核')
  }
  // 检查是否已是成员（绑定申请时不需要检查，因为目标成员未绑定）
  if (applicantInfo.requestType !== 'bind') {
    const memberCheck = await query(COLLECTIONS.MEMBERS, {
      familyId,
      userId: applicantInfo.userId
    })
    if (memberCheck.data && memberCheck.data.length > 0) {
      throw new Error('您已经是该家庭成员了')
    }
  }

  return await add(COLLECTIONS_JOIN_REQUESTS, {
    familyId,
    userId: applicantInfo.userId,
    name: applicantInfo.name,
    avatar: applicantInfo.avatar || '',
    memberRole: applicantInfo.memberRole || 'other',
    requestType: applicantInfo.requestType || 'create', // 'create' | 'bind'
    targetMemberId: applicantInfo.targetMemberId || '',
    status: 'pending'
  })
}

/**
 * 查询家庭的待审核申请列表（管理员使用）
 */
async function getPendingJoinRequests(familyId) {
  return await query(COLLECTIONS_JOIN_REQUESTS, {
    familyId,
    status: 'pending'
  }, { orderBy: { field: 'createTime', order: 'asc' } })
}

/**
 * 审核加入申请
 * action: 'approve' | 'reject'
 */
async function reviewJoinRequest(requestId, action) {
  const db = getCloud().database()
  const _ = db.command
  console.log('[reviewJoinRequest] 开始审核申请:', requestId, action)

  // 获取申请记录
  const rawReqRes = await db.collection(COLLECTIONS_JOIN_REQUESTS).doc(requestId).get()
  const reqRes = sanitize(rawReqRes)
  const req = reqRes.data
  if (!req) throw new Error('申请记录不存在')
  if (req.status !== 'pending') throw new Error('该申请已处理')
  console.log('[reviewJoinRequest] 申请记录:', { _id: req._id, status: req.status, requestType: req.requestType })

  if (action === 'approve') {
    // 判断申请类型
    if (req.requestType === 'bind') {
      // 绑定已有成员：更新成员的 userId、name、avatar
      const existingMemberRes = await db.collection(COLLECTIONS.MEMBERS).doc(req.targetMemberId).get()
      const existingMember = sanitize(existingMemberRes)

      if (!existingMember || !existingMember.data) {
        throw new Error('目标成员不存在')
      }

      await db.collection(COLLECTIONS.MEMBERS).doc(req.targetMemberId).update({
        data: {
          userId: req.userId,
          name: req.name,
          avatar: req.avatar || ''
        }
      })

      // 更新申请状态
      console.log('[reviewJoinRequest] 更新申请状态为 approved')
      try {
        const updateResult = await update(COLLECTIONS_JOIN_REQUESTS, requestId, {
          status: 'approved',
          reviewTime: getCloud().database().serverDate()
        })
        console.log('[reviewJoinRequest] 状态更新完成:', JSON.stringify(updateResult))
      } catch (updateErr) {
        console.error('[reviewJoinRequest] 状态更新失败:', updateErr)
        throw updateErr
      }
      return { memberId: req.targetMemberId, action: 'bind' }
    } else {
      // 创建新成员：普通加入流程
      const memberResult = await add(COLLECTIONS.MEMBERS, {
        familyId: req.familyId,
        userId: req.userId,
        name: req.name,
        avatar: req.avatar || '',
        role: 'member',
        memberRole: req.memberRole || 'other',
        points: 0,
        joinTime: db.serverDate()
      })
      console.log('[reviewJoinRequest] 创建新成员成功:', memberResult._id)

      // 更新成员数量
      await db.collection(COLLECTIONS.FAMILIES).doc(req.familyId).update({
        data: { memberCount: db.command.inc(1) }
      })

      // 更新申请状态
      console.log('[reviewJoinRequest] 更新申请状态为 approved')
      try {
        const updateResult = await update(COLLECTIONS_JOIN_REQUESTS, requestId, {
          status: 'approved',
          reviewTime: getCloud().database().serverDate()
        })
        console.log('[reviewJoinRequest] 状态更新完成:', JSON.stringify(updateResult))
      } catch (updateErr) {
        console.error('[reviewJoinRequest] 状态更新失败:', updateErr)
        throw updateErr
      }
      return { memberId: memberResult._id, action: 'create' }
    }
  } else {
    console.log('[reviewJoinRequest] 更新申请状态为 rejected')
    try {
      const updateResult = await update(COLLECTIONS_JOIN_REQUESTS, requestId, {
        status: 'rejected',
        reviewTime: getCloud().database().serverDate()
      })
      console.log('[reviewJoinRequest] 状态更新完成:', JSON.stringify(updateResult))
    } catch (updateErr) {
      console.error('[reviewJoinRequest] 状态更新失败:', updateErr)
      throw updateErr
    }
    return {}
  }
}

/**
 * 查询某用户的加入申请状态（用户自己查看）
 */
async function getMyJoinRequests(userId) {
  return await query(COLLECTIONS_JOIN_REQUESTS, { userId }, {
    orderBy: { field: 'createTime', order: 'desc' },
    limit: 10
  })
}

// ==================== 会议相关 ====================

/**
 * 创建计划
 * @param {string|null} familyId - 家庭ID，可为空（单人模式）
 */
async function createMeeting(familyId, meetingData) {
  const data = {
    title: meetingData.title,
    description: meetingData.description || '',
    status: 'pending',
    agendaItems: meetingData.agendaItems || [],
    participants: [],
    record: '',
    scheduledTime: meetingData.scheduledTime,
    startTime: null,
    endTime: null,
    createMemberId: meetingData.createMemberId
  }
  // 单人模式：允许 familyId 为空
  if (familyId) {
    data.familyId = familyId
  }
  return await add(COLLECTIONS.MEETINGS, data)
}

/**
 * 获取家庭会议列表
 */
async function getFamilyMeetings(familyId, status) {
  const where = { familyId }
  if (status) {
    where.status = status
  }
  return await query(COLLECTIONS.MEETINGS, where, { 
    orderBy: { field: 'createTime', order: 'desc' } 
  })
}

// ==================== 积分相关 ====================

/**
 * 添加积分
 */
async function addPoints(memberId, points, reason) {
  const pointsRecord = {
    memberId,
    points: Math.abs(points),
    type: points > 0 ? 'add' : 'deduct',
    reason,
    createTime: getCloud().database().serverDate()
  }
  
  await add(COLLECTIONS.POINTS, pointsRecord)
  
  // 更新成员积分
  await getCloud().database().collection(COLLECTIONS.MEMBERS).doc(memberId).update({
    data: {
      points: getCloud().database().command.inc(points)
    }
  })
}

/**
 * 获取成员积分记录
 */
async function getMemberPointsHistory(memberId) {
  return await query(COLLECTIONS.POINTS, { memberId }, {
    orderBy: { field: 'createTime', order: 'desc' }
  })
}

// ==================== 工具函数 ====================

/**
 * 生成邀请码
 */
function generateInviteCode() {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789'
  let code = ''
  for (let i = 0; i < 6; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  return code
}

/**
 * 格式化日期
 */
function formatDate(date) {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/**
 * 格式化时间
 */
function formatTime(date) {
  const d = new Date(date)
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  return `${hour}:${minute}`
}

// ==================== 活动相关 ====================

/**
 * 格式化参与家庭数显示
 * 超过1万显示x.x万，超过1千显示x.x千
 */
function formatFamilyCount(count) {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  } else if (count >= 1000) {
    return (count / 1000).toFixed(1) + 'k'
  }
  return String(count)
}

/**
 * 获取预设亲子活动列表
 * familyCount 为模拟的参与家庭数（真实感数字：热门活动更多）
 */
function getDefaultActivities() {
  const activities = [
    { id: '1',  category: '家务', title: '整理房间',   description: '和家人一起整理自己的房间，培养良好的生活习惯', points: 10, duration: '30分钟', ageRange: '6-18岁', familyCount: 28630 },
    { id: '2',  category: '家务', title: '洗碗',       description: '晚餐后帮忙洗碗，从小事做起培养责任感',         points: 5,  duration: '20分钟', ageRange: '8-18岁', familyCount: 19540 },
    { id: '3',  category: '家务', title: '垃圾分类',   description: '学习垃圾分类知识并付诸行动',                   points: 8,  duration: '15分钟', ageRange: '6-18岁', familyCount: 12380 },
    { id: '4',  category: '阅读', title: '亲子共读',   description: '和父母一起阅读绘本或书籍，共享阅读的乐趣',     points: 15, duration: '30分钟', ageRange: '3-12岁', familyCount: 41260 },
    { id: '5',  category: '阅读', title: '读书分享',   description: '把最近读到的好书分享给家人',                   points: 10, duration: '20分钟', ageRange: '6-18岁', familyCount: 16820 },
    { id: '6',  category: '厨艺', title: '制作早餐',   description: '亲手为家人准备一顿温馨的早餐',                 points: 20, duration: '30分钟', ageRange: '8-18岁', familyCount: 32150 },
    { id: '7',  category: '厨艺', title: '烘焙小点心', description: '和家人一起做蛋糕或饼干，享受动手的乐趣',       points: 25, duration: '60分钟', ageRange: '8-18岁', familyCount: 38470 },
    { id: '8',  category: '运动', title: '晨跑',       description: '清晨和家人一起跑步，开启元气满满的一天',       points: 15, duration: '30分钟', ageRange: '6-18岁', familyCount: 22190 },
    { id: '9',  category: '运动', title: '打羽毛球',   description: '和家人进行羽毛球对战，增进亲子感情',           points: 15, duration: '40分钟', ageRange: '6-18岁', familyCount: 29860 },
    { id: '10', category: '运动', title: '跳绳',       description: '一起跳绳计数，挑战家庭记录',                   points: 10, duration: '20分钟', ageRange: '6-18岁', familyCount: 17430 },
    { id: '11', category: '手工', title: '绘画',       description: '用画笔记录美好时光，创作属于家庭的艺术作品',   points: 15, duration: '40分钟', ageRange: '4-18岁', familyCount: 25670 },
    { id: '12', category: '手工', title: '折纸',       description: '学习折纸技巧，折出可爱的小动物',               points: 10, duration: '30分钟', ageRange: '4-18岁', familyCount: 14950 },
    { id: '13', category: '手工', title: '做手工',     description: '用各种材料制作有趣的手工作品',                 points: 20, duration: '60分钟', ageRange: '6-18岁', familyCount: 21380 },
    { id: '14', category: '会议', title: '家庭会议',   description: '坐在一起讨论家庭事务，每个人的声音都很重要',   points: 10, duration: '30分钟', ageRange: '6-18岁', familyCount: 35920 },
    { id: '15', category: '会议', title: '制定计划',   description: '一起参与制定家庭周末计划',                     points: 8,  duration: '20分钟', ageRange: '6-18岁', familyCount: 18650 },
    { id: '16', category: '户外', title: '散步',       description: '饭后和家人一起散步，聊聊今天的趣事',           points: 8,  duration: '30分钟', ageRange: '3-18岁', familyCount: 44230 },
    { id: '17', category: '户外', title: '骑行',       description: '骑上自行车，和家人一起探索附近的路线',         points: 15, duration: '60分钟', ageRange: '8-18岁', familyCount: 26780 },
    { id: '18', category: '户外', title: '野餐',       description: '带上美食，到公园享受一次快乐的家庭野餐',       points: 20, duration: '半天',   ageRange: '3-18岁', familyCount: 39150 },
    { id: '19', category: '情感', title: '感谢家人',   description: '说出心里的感谢，让家人感受到你的爱',           points: 10, duration: '10分钟', ageRange: '3-18岁', familyCount: 31640 },
    { id: '20', category: '情感', title: '拥抱家人',   description: '一个温暖的拥抱，胜过千言万语',                 points: 5,  duration: '5分钟',  ageRange: '3-18岁', familyCount: 52310 },
    { id: '21', category: '情感', title: '帮助父母',   description: '主动帮父母分担一件家务，表达你的关心',         points: 15, duration: '20分钟', ageRange: '4-18岁', familyCount: 27890 }
  ]
  
  // 格式化参与家庭数显示
  return activities.map(a => ({
    ...a,
    familyCountStr: formatFamilyCount(a.familyCount)
  }))
}

/**
 * 获取活动列表（合并默认活动和数据库中的活动）
 */
async function getActivities(category) {
  // 1. 获取默认活动
  const defaultActivities = getDefaultActivities()
  
  // 2. 从数据库获取管理员添加的活动（兼容没有status字段的旧数据）
  let dbActivities = []
  try {
    const db = getCloud().database()
    const result = await db
      .collection(COLLECTIONS.ACTIVITIES)
      .where(
        db.command.or([
          { status: 'active' },
          { status: db.command.exists(false) } // 兼容旧数据
        ])
      )
      .orderBy('createdAt', 'desc')
      .get()
    
    dbActivities = (result.data || []).map(a => ({
      id: a._id,
      category: a.category,
      title: a.title,
      description: a.description,
      points: a.points || 10,
      duration: a.estimatedTime || a.duration || '30分钟',
      ageRange: a.ageRange || '3-18岁',
      familyCount: a.participantCount || a.favoriteCount || 0,
      familyCountStr: formatFamilyCount(a.participantCount || a.favoriteCount || 0),
      isCustom: true // 标记为自定义活动
    }))
    console.log('[getActivities] 从数据库加载活动:', dbActivities.length)
  } catch (err) {
    console.error('[getActivities] 加载数据库活动失败:', err)
  }
  
  // 3. 合并活动列表（数据库活动在前）
  const allActivities = [...dbActivities, ...defaultActivities]
  
  if (category && category !== '全部') {
    return { data: allActivities.filter(a => a.category === category) }
  }
  
  return { data: allActivities }
}

// ==================== 活动收藏（云端）====================

/**
 * 查询用户已收藏的活动 ID 列表
 * 微信云开发客户端查询时会自动附加 _openid 过滤，无需额外传 userId 条件
 */
async function getMyFavoriteIds() {
  const res = await query(COLLECTIONS.FAVORITES, {}, { limit: 200 })
  return (res.data || []).map(item => String(item.activityId))
}

/**
 * 查询用户收藏的完整活动列表（含活动详情）
 */
async function getMyFavorites() {
  const res = await query(COLLECTIONS.FAVORITES, {}, {
    orderBy: { field: 'createTime', order: 'desc' },
    limit: 200
  })
  const favoriteRecords = res.data || []
  if (favoriteRecords.length === 0) return { data: [] }

  // 用静态活动数据匹配
  const allActivities = getDefaultActivities()
  const result = favoriteRecords.map(record => {
    const activity = allActivities.find(a => String(a.id) === String(record.activityId))
    if (!activity) return null
    return { ...activity, favoriteId: record._id, favoriteTime: record.createTime }
  }).filter(Boolean)

  return { data: result }
}

/**
 * 切换收藏状态（已收藏则取消，未收藏则添加）
 * 返回 { isFavorited: boolean }
 * 微信云开发客户端查询自动附加 _openid，只需用 activityId 做条件
 * 兼容云端旧数据 activityId 可能为数字或字符串两种情况
 */
async function toggleActivityFavorite(userId, activityId) {
  const activityIdStr = String(activityId)
  // 同时用 in 匹配字符串和数字两种类型，兼容历史数据
  const db_ = getCloud().database()
  const existing = await db_.collection(COLLECTIONS.FAVORITES)
    .where(db_.command.or([
      { activityId: activityIdStr },
      { activityId: Number(activityId) || activityIdStr }
    ]))
    .limit(1)
    .get()
    .catch(() => ({ data: [] }))

  if (existing.data && existing.data.length > 0) {
    // 已收藏 → 取消
    const recordId = existing.data[0]._id
    await getCloud().database().collection(COLLECTIONS.FAVORITES).doc(recordId).remove()
    return { isFavorited: false }
  } else {
    // 未收藏 → 添加（存字符串类型，_openid 由云开发自动注入）
    await add(COLLECTIONS.FAVORITES, { activityId: activityIdStr })
    return { isFavorited: true }
  }
}

// ==================== 待办事项 ====================

/**
 * 添加待办事项
 *
 * todos 文档结构：
 * {
 *   familyId:    string   — 所属家庭
 *   meetingId:   string   — 所属会议
 *   meetingTitle:string   — 会议标题（冗余，用于 records 页面展示）
 *   agendaIndex: number   — 所属议程下标（0-based）
 *   agendaTitle: string   — 议程标题（冗余）
 *   content:     string   — 待办内容，如"买绘本读物"
 *   assigneeId:  string   — 待办人 memberId（可为空）
 *   assigneeName:string   — 待办人姓名（冗余，避免二次查询）
 *   done:        boolean  — 是否已完成（预留，records 页可标记完成）
 *   createTime:  Date
 * }
 *
 * @param {object} todoData
 */
async function addTodo(todoData) {
  return await add(COLLECTIONS.TODOS, {
    familyId:     todoData.familyId,
    meetingId:    todoData.meetingId,
    meetingTitle: todoData.meetingTitle || '',
    agendaIndex:  todoData.agendaIndex,
    agendaTitle:  todoData.agendaTitle || '',
    content:      todoData.content,
    assigneeId:   todoData.assigneeId || '',
    assigneeName: todoData.assigneeName || '',
    done:         false,
    createTime:   getCloud().database().serverDate()
  })
}

/**
 * 删除待办事项（仅本条，不级联）
 * @param {string} todoId
 */
async function deleteTodo(todoId) {
  return await remove(COLLECTIONS.TODOS, todoId)
}

/**
 * 标记待办事项完成/未完成
 * @param {string} todoId
 * @param {boolean} done
 */
async function setTodoDone(todoId, done) {
  return await update(COLLECTIONS.TODOS, todoId, { done: !!done })
}

/**
 * 查询某次会议下所有待办事项（按议程下标 + 创建时间排序）
 * @param {string} meetingId
 */
async function getTodosByMeeting(meetingId) {
  return await query(COLLECTIONS.TODOS, { meetingId }, {
    orderBy: { field: 'agendaIndex', order: 'asc' },
    limit: 200
  })
}

/**
 * 查询当前登录用户被分配的所有待办事项（records 页"待办列表"Tab 使用）
 * 注意：微信云开发客户端查询时会自动加 _openid 过滤，
 * 但 assigneeId 是由其他人填入的，不带 _openid，因此必须通过 memberId 查询。
 * @param {string} assigneeId  待办人 memberId
 */
async function getTodosByMember(assigneeId) {
  return await query(COLLECTIONS.TODOS, { assigneeId }, {
    orderBy: { field: 'createTime', order: 'desc' },
    limit: 200
  })
}

/**
 * 查询家庭内所有成员的所有待办事项（records 页"全家待办"使用）
 * @param {string} familyId
 */
async function getTodosByFamily(familyId) {
  return await query(COLLECTIONS.TODOS, { familyId }, {
    orderBy: { field: 'createTime', order: 'desc' },
    limit: 200
  })
}

// ==================== 注销家庭 ====================

/**
 * 注销（解散）家庭：删除该家庭及所有关联数据。
 *
 * 删除顺序：
 *  1. 成员记录（members）
 *  2. 会议记录（meetings）
 *  3. 积分记录（points）
 *  4. 加入申请（join_requests）
 *  5. 家庭记录（families）
 *
 * 【重要说明 - 客户端权限限制】
 * 微信云开发客户端 SDK 的 doc().remove() 只能删除 _openid 与当前登录
 * 用户匹配的记录。家庭中其他成员创建的 members / meetings / points 等
 * 记录无法在客户端直接删除，必须借助云函数（服务端无权限限制）。
 *
 * 因此本函数采用以下策略：
 * 1. 尝试调用云函数 dissolveFamily（如已部署）执行全量删除；
 * 2. 若云函数不存在，退回到"仅删除当前用户有权限的记录"的客户端模式，
 *    并最终删除 families 文档（families 集合权限需设为"所有用户可读写"）。
 *
 * 活动（activities）为全局静态数据，不属于具体家庭，不删除。
 *
 * @param {string} familyId  要解散的家庭 _id
 */
async function dissolveFamily(familyId) {
  if (!familyId) throw new Error('familyId 不能为空')

  // ── 优先尝试云函数（服务端权限，可删除所有关联记录） ──
  try {
    const cfRes = await getCloud().callFunction({
      name: 'dissolveFamily',
      data: { familyId }
    })
    const result = cfRes.result || {}
    if (result.success) {
      return // 云函数成功，直接返回
    }
    // 云函数返回了业务错误
    throw new Error(result.message || '云函数 dissolveFamily 返回失败')
  } catch (cfErr) {
    const cfMsg = String(cfErr && (cfErr.message || cfErr.errMsg) || '')
    // 如果只是"云函数不存在"，降级到客户端模式；否则直接抛出
    const isMissing =
      cfMsg.includes('not found') ||
      cfMsg.includes('FunctionName') ||
      cfMsg.includes('无此云函数') ||
      cfMsg.includes('errCode: -1') ||
      cfMsg.includes('cloud function') ||
      cfMsg.includes('callFunction') ||
      cfMsg.includes('-404') ||
      cfMsg.includes('does not exist')

    if (!isMissing) {
      // 云函数存在但执行出错，抛出给上层
      throw new Error('注销家庭失败：' + cfMsg.slice(0, 80))
    }
    // 云函数不存在 → 降级到客户端模式（仅删除自己有权限的记录）
    console.warn('[dissolveFamily] 云函数不存在，降级为客户端模式（仅删除当前用户创建的记录）')
  }

  // ── 客户端降级模式 ──
  // 注意：此模式下只能删除 _openid === 当前用户的记录
  // 其他成员的 members / points 等记录会被跳过，不影响主流程

  /**
   * 查询 + 逐条删除（跳过无权限的记录）
   * @param {string} collName 集合名
   * @param {object} where    查询条件
   * @param {number} limitCount 最多删除条数
   */
  async function deleteWhere(collName, where, limitCount = 100) {
    try {
      const res = await query(collName, where, { limit: limitCount })
      const records = res.data || []
      for (const record of records) {
        try {
          await remove(collName, record._id)
        } catch (e) {
          // 权限不足或已不存在时跳过，不阻断整体流程
          const msg = String(e && (e.errMsg || e.message) || '')
          if (!msg.includes('permission denied') && !msg.includes('not exist') && !msg.includes('errCode: -502005')) {
            console.warn(`[dissolveFamily] 删除 ${collName}/${record._id} 失败:`, safeStringify(e))
          }
        }
      }
    } catch (e) {
      const msg = safeStringify(e)
      // 集合不存在时直接跳过
      if (!msg.includes('-502005') && !msg.includes('not exist')) {
        console.warn(`[dissolveFamily] 查询 ${collName} 失败:`, msg)
      }
    }
  }

  // 1. 删除家庭成员（含自己以及其他有权限的成员）
  await deleteWhere(COLLECTIONS.MEMBERS, { familyId })
  // 2. 删除会议
  await deleteWhere(COLLECTIONS.MEETINGS, { familyId })
  // 3. 删除积分记录
  await deleteWhere(COLLECTIONS.POINTS, { familyId })
  // 4. 删除加入申请
  await deleteWhere(COLLECTIONS_JOIN_REQUESTS, { familyId })
  // 5. 最后删除家庭本体
  //    需要 families 集合的数据库权限设置为"所有用户可读写"，或创建者操作
  try {
    await remove(COLLECTIONS.FAMILIES, familyId)
  } catch (e) {
    const msg = String(e && (e.errMsg || e.message) || '')
    // 已不存在则视为成功
    if (!msg.includes('not exist') && !msg.includes('-503001') && !msg.includes('-502005')) {
      throw new Error(
        '家庭记录删除失败，请检查数据库权限设置（families 集合需允许创建者删除）。\n原始错误：' +
        msg.slice(0, 100)
      )
    }
  }
}

// ==================== 活动参与记录 ====================

/**
 * 添加活动参与记录
 * activityParticipations 集合结构：
 * {
 *   familyId: string,           // 所属家庭ID（新增，用于隔离不同家庭的数据）
 *   activityId: number,          // 活动ID
 *   activityTitle: string,        // 活动标题（冗余）
 *   activityPoints: number,       // 活动积分（冗余）
 *   memberIds: string[],          // 参与的成员ID数组
 *   memberNames: string,          // 参与的成员姓名（逗号分隔，冗余）
 *   photoUrls: string[],          // 照片云存储URL数组
 *   createTime: timestamp,        // 参与时间（自动由云开发添加）
 * }
 */
async function addActivityParticipation(data) {
  return await add(COLLECTIONS.ACTIVITY_PARTICIPATIONS, {
    familyId: data.familyId || '',
    activityId: data.activityId,
    activityTitle: data.activityTitle,
    activityPoints: data.activityPoints,
    memberIds: data.memberIds,
    memberNames: data.memberNames,
    photoUrls: data.photoUrls
  })
}

/**
 * 获取活动参与记录列表
 * @param {string} familyId - 可选，按家庭ID过滤，不传则返回当前用户有权限访问的记录
 */
async function getActivityParticipations(familyId, limit = 100) {
  const db_ = getCloud().database()
  const _ = db_.command
  try {
    let query = db_.collection(COLLECTIONS.ACTIVITY_PARTICIPATIONS)
    
    if (familyId) {
      query = query.where({ familyId })
    }
    
    const res = await query
      .orderBy('createTime', 'desc')
      .limit(limit)
      .get()
    return { data: sanitize(res.data || []) }
  } catch (err) {
    console.error('获取活动参与记录失败：', safeStringify(err))
    return { data: [] }
  }
}

module.exports = {
  COLLECTIONS,
  COLLECTIONS_JOIN_REQUESTS,
  ROLES,
  getFamilyTakenRoles,
  query,
  getById,
  add,
  update,
  remove,
  count,
  maskName,
  createFamily,
  joinFamilyByCode,
  findFamilyByCode,
  getFamilyMembers,
  submitJoinRequest,
  getPendingJoinRequests,
  reviewJoinRequest,
  getMyJoinRequests,
  createMeeting,
  getFamilyMeetings,
  addPoints,
  getMemberPointsHistory,
  getActivities,
  getMyFavoriteIds,
  getMyFavorites,
  toggleActivityFavorite,
  addTodo,
  deleteTodo,
  setTodoDone,
  getTodosByMeeting,
  getTodosByMember,
  getTodosByFamily,
  dissolveFamily,
  addActivityParticipation,
  getActivityParticipations,
  formatDate,
  formatTime,
  sanitize,
  safeStringify
}
