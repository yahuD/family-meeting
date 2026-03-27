// cloudfunctions/initCards/index.js
// 云函数：初始化卡片模板库
// 调用一次即可，重复调用会跳过已存在的卡片（通过 cardKey 去重）

const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_ENV })

// ==================== 默认卡片模板 ====================
// icon 字段存 emoji，前端展示时可替换为 SVG

const DEFAULT_CARDS = [
  // ---------- 特权卡 privilege ----------
  {
    cardKey: 'privilege_night_owl',
    name: '夜枭特权',
    category: 'privilege',
    rarity: 'rare',
    description: '今晚可以晚睡 30 分钟',
    icon: '🦉',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 10
  },
  {
    cardKey: 'privilege_food_choice',
    name: '美食决策者',
    category: 'privilege',
    rarity: 'common',
    description: '今天晚饭由我来选',
    icon: '🍽️',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 11
  },
  {
    cardKey: 'privilege_chore_skip',
    name: '免责令',
    category: 'privilege',
    rarity: 'epic',
    description: '免除一次家务任务',
    icon: '🛡️',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 12
  },
  {
    cardKey: 'privilege_screen_time',
    name: '屏幕自由',
    category: 'privilege',
    rarity: 'rare',
    description: '今天额外多玩 30 分钟手机/平板',
    icon: '📱',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 13
  },
  {
    cardKey: 'privilege_snack',
    name: '零食通行证',
    category: 'privilege',
    rarity: 'common',
    description: '今天可以多吃一次零食',
    icon: '🍪',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 14
  },
  {
    cardKey: 'privilege_weekend_boss',
    name: '周末掌权者',
    category: 'privilege',
    rarity: 'epic',
    description: '本周末活动由我来安排',
    icon: '👑',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 15
  },
  {
    cardKey: 'privilege_trip',
    name: '全家出游令',
    category: 'privilege',
    rarity: 'legend',
    description: '获得一次家庭出游提案权，全家投票决定',
    icon: '✈️',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 16
  },

  // ---------- 成就卡 achievement ----------
  {
    cardKey: 'achievement_chore_master',
    name: '家务小能手',
    category: 'achievement',
    rarity: 'common',
    description: '本周完成 3 次家务任务获得',
    icon: '🧹',
    requiresConfirm: false,
    achievementCondition: { type: 'task_count', taskCategory: 'chore', count: 3, period: 'week' },
    isActive: true,
    sortOrder: 20
  },
  {
    cardKey: 'achievement_study_star',
    name: '学习之星',
    category: 'achievement',
    rarity: 'common',
    description: '连续 5 天完成学习任务',
    icon: '⭐',
    requiresConfirm: false,
    achievementCondition: { type: 'streak', taskCategory: 'study', days: 5 },
    isActive: true,
    sortOrder: 21
  },
  {
    cardKey: 'achievement_full_attendance',
    name: '全勤奖章',
    category: 'achievement',
    rarity: 'rare',
    description: '本月无任务缺席',
    icon: '🎖️',
    requiresConfirm: false,
    achievementCondition: { type: 'full_month', period: 'month' },
    isActive: true,
    sortOrder: 22
  },
  {
    cardKey: 'achievement_mvp',
    name: '家庭 MVP',
    category: 'achievement',
    rarity: 'epic',
    description: '本月积分家庭第一',
    icon: '🏆',
    requiresConfirm: false,
    achievementCondition: { type: 'rank_first', period: 'month' },
    isActive: true,
    sortOrder: 23
  },
  {
    cardKey: 'achievement_legend_100',
    name: '传奇贡献者',
    category: 'achievement',
    rarity: 'legend',
    description: '完成 100 个任务里程碑',
    icon: '💎',
    requiresConfirm: false,
    achievementCondition: { type: 'total_tasks', count: 100 },
    isActive: true,
    sortOrder: 24
  },

  // ---------- 惊喜卡 surprise ----------
  {
    cardKey: 'surprise_gift',
    name: '神秘礼物',
    category: 'surprise',
    rarity: 'rare',
    description: '家长准备的一个小惊喜礼物',
    icon: '🎁',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 30
  },
  {
    cardKey: 'surprise_double_points',
    name: '双倍积分',
    category: 'surprise',
    rarity: 'common',
    description: '下一个任务完成后积分 ×2',
    icon: '✨',
    requiresConfirm: false,
    isActive: true,
    sortOrder: 31
  },
  {
    cardKey: 'surprise_revive',
    name: '幸运复活',
    category: 'surprise',
    rarity: 'common',
    description: '下一次任务失败不扣分',
    icon: '🍀',
    requiresConfirm: false,
    isActive: true,
    sortOrder: 32
  },
  {
    cardKey: 'surprise_wish',
    name: '愿望代金券',
    category: 'surprise',
    rarity: 'epic',
    description: '提出一个合理愿望，家长认真考虑',
    icon: '🌟',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 33
  },
  {
    cardKey: 'surprise_jackpot',
    name: '超级大奖',
    category: 'surprise',
    rarity: 'legend',
    description: '一个你真正想要的大愿望（家长事先设定内容）',
    icon: '🎰',
    requiresConfirm: true,
    jackpotContent: '',   // 家长在后台设定大奖内容
    isActive: true,
    sortOrder: 34
  },

  // ---------- 家庭连接卡 family ----------
  {
    cardKey: 'family_companion',
    name: '专属陪伴',
    category: 'family',
    rarity: 'rare',
    description: '家长专属陪伴 1 小时，活动孩子决定',
    icon: '🤗',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 40
  },
  {
    cardKey: 'family_story',
    name: '故事时光',
    category: 'family',
    rarity: 'common',
    description: '今晚家长讲一个故事/读一本书',
    icon: '📖',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 41
  },
  {
    cardKey: 'family_cooking',
    name: '厨房搭档',
    category: 'family',
    rarity: 'common',
    description: '和家长一起做一道菜',
    icon: '👨‍🍳',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 42
  },
  {
    cardKey: 'family_movie',
    name: '电影之夜',
    category: 'family',
    rarity: 'rare',
    description: '全家一起看孩子选的电影',
    icon: '🎬',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 43
  },
  {
    cardKey: 'family_time_capsule',
    name: '时光胶囊',
    category: 'family',
    rarity: 'legend',
    description: '全家一起写下对彼此的话，封存一年后开启',
    icon: '💌',
    requiresConfirm: true,
    isActive: true,
    sortOrder: 44
  }
]

exports.main = async (event, context) => {
  const db = cloud.database()

  try {
    // 查询已存在的 cardKey，避免重复写入
    const existRes = await db.collection('cards')
      .field({ cardKey: true })
      .limit(200)
      .get()

    const existingKeys = new Set((existRes.data || []).map(c => c.cardKey).filter(Boolean))

    const toInsert = DEFAULT_CARDS.filter(c => !existingKeys.has(c.cardKey))

    if (toInsert.length === 0) {
      return {
        success: true,
        message: `卡片库已是最新，共 ${existingKeys.size} 张卡片，无需重复初始化`,
        inserted: 0
      }
    }

    const now = db.serverDate()
    const insertPromises = toInsert.map(card =>
      db.collection('cards').add({
        data: { ...card, createTime: now }
      })
    )
    await Promise.all(insertPromises)

    return {
      success: true,
      message: `初始化完成，新增 ${toInsert.length} 张卡片，跳过 ${existingKeys.size} 张已有卡片`,
      inserted: toInsert.length,
      skipped: existingKeys.size
    }
  } catch (err) {
    console.error('[initCards] 初始化失败：', err.message || err)
    return { success: false, error: err.message || '初始化失败' }
  }
}
