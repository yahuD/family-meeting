/**
 * 挑战 (Moment) API
 */
import { get, post, del } from './request'

/**
 * 获取挑战模板列表
 */
export function getTemplates() {
  return get('/api/v1/challenges/templates').catch(() => ({
    code: 200,
    data: [
      {
        id: 't1',
        title: '每日具体表扬',
        category: '沟通',
        categoryIcon: '💬',
        desc: '每天给孩子一个具体的行为表扬，而不是笼统的"你真棒"',
        difficulty: '简单',
        duration: '7天'
      },
      {
        id: 't2',
        title: '情绪接纳练习',
        category: '情绪',
        categoryIcon: '🧘',
        desc: '当孩子有情绪时，先用语言描述他的感受，不急着解决问题。每天记录一次情绪接纳的经历',
        difficulty: '中等',
        duration: '7天'
      },
      {
        id: 't3',
        title: '高质量陪伴',
        category: '陪伴',
        categoryIcon: '🎮',
        desc: '每天至少 15 分钟不受打扰的一对一陪伴时间，完全由孩子主导活动',
        difficulty: '中等',
        duration: '7天'
      },
      {
        id: 't4',
        title: '家庭会议主持人',
        category: '仪式',
        categoryIcon: '🏠',
        desc: '本周负责主持一次家庭会议（或家庭分享时间），让每个人都有机会表达',
        difficulty: '挑战',
        duration: '7天'
      },
      {
        id: 't5',
        title: '拥抱计划',
        category: '亲密',
        categoryIcon: '🤗',
        desc: '每天给孩子至少 3 次真诚的拥抱，并说出一个你欣赏他的地方',
        difficulty: '简单',
        duration: '7天'
      }
    ]
  }))
}

/**
 * 获取当前进行的挑战
 */
export function getCurrent() {
  return get('/api/v1/challenges/current').catch(() => ({
    code: 200,
    data: {
      id: 'active-1',
      templateId: 't1',
      title: '每日具体表扬',
      category: '沟通',
      week: 24,
      year: 2026,
      startDate: '2026-06-15',
      endDate: '2026-06-21',
      streak: 3,
      checkins: [1, 1, 0, 0, 0, 0, 0] // Mon-Sun, 1=done, 0=pending
    }
  }))
}

/**
 * 参与/切换挑战
 */
export function enroll(templateId) {
  return post('/api/v1/challenges/enroll', { templateId })
}

/**
 * 每日打卡
 */
export function checkin(data) {
  return post('/api/v1/challenges/checkin', data)
}

/**
 * 获取挑战历史
 */
export function getHistory() {
  return get('/api/v1/challenges/history').catch(() => ({
    code: 200,
    data: [
      {
        id: 'hist-1',
        week: 23,
        year: 2026,
        title: '情绪接纳练习',
        category: '情绪',
        completionRate: 6,
        review: '这一周的练习中，你在面对孩子情绪时的表现有了明显提升。特别是在周二的发脾气事件中，你成功地运用了情绪描述的方法，让孩子感受到了被理解。不过在处理你自己的情绪方面还有提升空间。',
        highlights: '成功运用情绪描述方法处理了孩子的发脾气事件',
        trend: '从第1天到第7天，你在情绪接纳方面的表现稳步提升'
      },
      {
        id: 'hist-2',
        week: 22,
        year: 2026,
        title: '高质量陪伴',
        category: '陪伴',
        completionRate: 5,
        review: '本周的高质量陪伴任务完成得不错！你坚持了5天的15分钟陪伴时间。孩子明显更愿意和你分享他的想法了。',
        highlights: '连续坚持15分钟不受打扰的陪伴时间',
        trend: '陪伴质量稳步提升，孩子分享意愿增强'
      },
      {
        id: 'hist-3',
        week: 21,
        year: 2026,
        title: '每日具体表扬',
        category: '沟通',
        completionRate: 7,
        review: '完美完成！你每天都坚持了具体表扬，孩子在这一周里明显更加自信了。特别值得一提的是，你学会了区分"表扬"和"鼓励"，这让你的语言更有力量。',
        highlights: '完美达成7天全勤，孩子自信心明显提升',
        trend: '从笼统表扬到具体行为的精准描述，表扬质量逐步提升'
      }
    ]
  }))
}

/**
 * 生成 AI 周度回顾
 */
export function generateReview(challengeId) {
  return post(`/api/v1/challenges/${challengeId}/review`)
}

export default { getTemplates, getCurrent, enroll, checkin, getHistory, generateReview }
