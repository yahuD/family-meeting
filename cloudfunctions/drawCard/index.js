// cloudfunctions/drawCard/index.js
// 云函数：抽卡逻辑（概率/保底/扣积分/写库）

const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_ENV })

// ==================== 常量 ====================

const RARITY = {
  COMMON: 'common',   // 普通  60%
  RARE: 'rare',       // 稀有  25%
  EPIC: 'epic',       // 史诗  12%
  LEGEND: 'legend'    // 传说   3%
}

// 基础概率（百分比）
const BASE_PROB = {
  [RARITY.COMMON]: 60,
  [RARITY.RARE]:   25,
  [RARITY.EPIC]:   12,
  [RARITY.LEGEND]:  3
}

// 保底阈值：连续 N 次未出该稀有度，下一次必出
const PITY = {
  [RARITY.EPIC]:   10,  // 10 连必出史诗
  [RARITY.LEGEND]: 30   // 30 连必出传说
}

// 抽卡费用（积分）
const DRAW_COST = {
  single: 50,   // 单抽
  multi:  220   // 五连抽
}

// ==================== 核心逻辑 ====================

/**
 * 根据当前保底计数，决定本次抽卡的稀有度
 * @param {number} drawCount   距上次出史诗的连续次数
 * @param {number} legendCount 距上次出传说的连续次数
 * @returns {string} rarity
 */
function rollRarity(drawCount, legendCount) {
  // 传说保底：达到阈值必出
  if (legendCount >= PITY[RARITY.LEGEND]) {
    return RARITY.LEGEND
  }
  // 史诗保底：达到阈值必出（但传说已触发时不覆盖）
  if (drawCount >= PITY[RARITY.EPIC]) {
    return RARITY.EPIC
  }

  // 普通随机
  const rand = Math.random() * 100
  if (rand < BASE_PROB[RARITY.LEGEND]) return RARITY.LEGEND
  if (rand < BASE_PROB[RARITY.LEGEND] + BASE_PROB[RARITY.EPIC]) return RARITY.EPIC
  if (rand < BASE_PROB[RARITY.LEGEND] + BASE_PROB[RARITY.EPIC] + BASE_PROB[RARITY.RARE]) return RARITY.RARE
  return RARITY.COMMON
}

/**
 * 从卡池中随机抽取一张指定稀有度的卡
 * @param {Array} pool  已过滤为对应稀有度的卡片数组
 * @returns {object} card
 */
function pickCard(pool) {
  const idx = Math.floor(Math.random() * pool.length)
  return pool[idx]
}

/**
 * 更新保底计数：出了对应稀有度则重置，否则 +1
 */
function updatePityCounters(rarity, drawCount, legendCount) {
  // 出了传说：两个计数都重置
  if (rarity === RARITY.LEGEND) {
    return { drawCount: 0, legendCount: 0 }
  }
  // 出了史诗：史诗计数重置，传说计数继续累积
  if (rarity === RARITY.EPIC) {
    return { drawCount: 0, legendCount: legendCount + 1 }
  }
  // 普通/稀有：两个计数都 +1
  return { drawCount: drawCount + 1, legendCount: legendCount + 1 }
}

// ==================== 主函数 ====================

exports.main = async (event, context) => {
  const wxContext = cloud.getWXContext()
  const openid = wxContext.OPENID

  if (!openid) {
    return { success: false, error: '未登录' }
  }

  const { memberId, familyId, drawType = 'single' } = event

  if (!memberId || !familyId) {
    return { success: false, error: '参数缺失：memberId / familyId' }
  }

  if (drawType !== 'single' && drawType !== 'multi') {
    return { success: false, error: '无效的抽卡类型' }
  }

  const drawCount = drawType === 'single' ? 1 : 5
  const cost = drawType === 'single' ? DRAW_COST.single : DRAW_COST.multi

  const db = cloud.database()
  const _ = db.command

  try {
    // -------- 1. 查询积分，校验是否够用 --------
    const pointsRes = await db.collection('points')
      .where({ memberId, familyId })
      .limit(1)
      .get()

    const pointsDoc = pointsRes.data && pointsRes.data[0]
    const currentPoints = pointsDoc ? (pointsDoc.totalPoints || 0) : 0

    if (currentPoints < cost) {
      return {
        success: false,
        error: `积分不足，需要 ${cost} 分，当前 ${currentPoints} 分`
      }
    }

    // -------- 2. 查询保底计数 --------
    const pityRes = await db.collection('draw_records')
      .where({ memberId, familyId })
      .limit(1)
      .get()

    const pityDoc = pityRes.data && pityRes.data[0]
    let pityDrawCount  = pityDoc ? (pityDoc.drawCount  || 0) : 0
    let pityLegendCount = pityDoc ? (pityDoc.legendCount || 0) : 0
    let totalDraws     = pityDoc ? (pityDoc.totalDraws  || 0) : 0

    // -------- 3. 加载卡池（按稀有度分组，只取 isActive=true 且非成就类型的卡） --------
    const cardsRes = await db.collection('cards')
      .where({
        isActive: true,
        category: _.neq('achievement')
      })
      .limit(200)
      .get()

    const allCards = cardsRes.data || []

    const cardPool = {
      [RARITY.COMMON]:  allCards.filter(c => c.rarity === RARITY.COMMON),
      [RARITY.RARE]:    allCards.filter(c => c.rarity === RARITY.RARE),
      [RARITY.EPIC]:    allCards.filter(c => c.rarity === RARITY.EPIC),
      [RARITY.LEGEND]:  allCards.filter(c => c.rarity === RARITY.LEGEND)
    }

    // 若某个稀有度卡池为空，用低一档填充（避免保底后无牌可抽）
    if (cardPool[RARITY.LEGEND].length === 0) cardPool[RARITY.LEGEND] = cardPool[RARITY.EPIC].length > 0 ? cardPool[RARITY.EPIC] : allCards
    if (cardPool[RARITY.EPIC].length === 0)   cardPool[RARITY.EPIC]   = cardPool[RARITY.RARE].length > 0 ? cardPool[RARITY.RARE] : allCards
    if (cardPool[RARITY.RARE].length === 0)   cardPool[RARITY.RARE]   = cardPool[RARITY.COMMON].length > 0 ? cardPool[RARITY.COMMON] : allCards
    if (cardPool[RARITY.COMMON].length === 0) cardPool[RARITY.COMMON] = allCards

    if (allCards.length === 0) {
      return { success: false, error: '卡片库暂无卡片，请联系管理员添加' }
    }

    // -------- 4. 循环抽卡 --------
    const drawnCards = []

    for (let i = 0; i < drawCount; i++) {
      const rarity = rollRarity(pityDrawCount, pityLegendCount)
      const pool = cardPool[rarity]
      const card = pickCard(pool)

      drawnCards.push({
        cardId:    card._id,
        cardName:  card.name,
        rarity:    card.rarity,
        category:  card.category,
        description: card.description,
        icon:      card.icon || '',
        requiresConfirm: card.requiresConfirm !== false
      })

      // 更新保底计数（每一抽单独推进）
      const counters = updatePityCounters(rarity, pityDrawCount, pityLegendCount)
      pityDrawCount   = counters.drawCount
      pityLegendCount = counters.legendCount
      totalDraws++
    }

    // -------- 5. 批量写入 user_cards --------
    const now = db.serverDate()
    const userCardPromises = drawnCards.map(card =>
      db.collection('user_cards').add({
        data: {
          memberId,
          familyId,
          _openid: openid,
          cardId:      card.cardId,
          cardName:    card.cardName,
          rarity:      card.rarity,
          category:    card.category,
          description: card.description,
          icon:        card.icon,
          requiresConfirm: card.requiresConfirm,
          source:      'draw',
          status:      'unused',
          obtainedAt:  now,
          usedAt:      null,
          confirmedBy: null
        }
      })
    )
    await Promise.all(userCardPromises)

    // -------- 6. 扣除积分 --------
    if (pointsDoc) {
      await db.collection('points').doc(pointsDoc._id).update({
        data: {
          totalPoints: _.inc(-cost),
          updateTime:  now
        }
      })
    }

    // -------- 7. 更新/创建保底计数记录 --------
    const pityData = {
      memberId,
      familyId,
      drawCount:   pityDrawCount,
      legendCount: pityLegendCount,
      totalDraws,
      lastDrawAt:  now
    }

    if (pityDoc) {
      await db.collection('draw_records').doc(pityDoc._id).update({ data: pityData })
    } else {
      await db.collection('draw_records').add({ data: { ...pityData, _openid: openid } })
    }

    // -------- 8. 返回结果 --------
    return {
      success: true,
      drawnCards,
      remainingPoints: currentPoints - cost,
      totalDraws,
      pity: {
        drawCount:   pityDrawCount,
        legendCount: pityLegendCount
      }
    }

  } catch (err) {
    console.error('[drawCard] 抽卡异常：', err.message || err)
    return { success: false, error: err.message || '抽卡失败，请重试' }
  }
}
