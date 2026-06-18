import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import challengeApi from '@/api/challenge'

// 分类图标映射（使用 static/images 下的图片）
const categoryIcons = {
  '沟通': '/static/images/challenge.png',
  '情绪': '/static/images/challenge.png',
  '陪伴': '/static/images/challenge.png',
  '仪式': '/static/images/challenge.png',
  '亲密': '/static/images/challenge.png',
  '习惯': '/static/images/challenge.png',
  '联结': '/static/images/challenge.png'
}

// 难度映射
const difficultyMap = {
  'easy': '简单',
  'medium': '中等',
  'hard': '挑战'
}

// 映射后端模板数据为前端格式
function mapTemplate(t) {
  return {
    id: t.id,
    title: t.title,
    category: t.category,
    categoryIcon: categoryIcons[t.category] || '/static/images/challenge.png',
    desc: t.description || t.desc,
    difficulty: difficultyMap[t.difficulty] || t.difficulty || '中等',
    duration: '7天'
  }
}

// 将打卡记录列表转为周一到周日的 [0/1] 数组
function checkinsToArray(checkins, weekStart) {
  const arr = [0, 0, 0, 0, 0, 0, 0]
  if (!checkins || !Array.isArray(checkins)) return arr
  const start = weekStart ? new Date(weekStart) : null
  checkins.forEach(c => {
    if (!c) return
    const date = c.checkinDate || c.checkin_date
    if (!date) return
    const d = new Date(date)
    if (start && d >= start) {
      const diff = Math.floor((d - start) / 86400000)
      if (diff >= 0 && diff < 7) arr[diff] = c.completed === 1 || c.completed === true ? 1 : 0
    }
  })
  return arr
}

export const useChallengeStore = defineStore('challenge', () => {
  // ── State ──
  const currentChallenge = ref(null)
  const templates = ref([])
  const history = ref([])
  const todayCheckin = ref(null)
  const todayNote = ref('')
  const showEnrollModal = ref(false)
  const selectedTemplate = ref(null)

  // ── Getters ──
  const currentProgress = computed(() => {
    if (!currentChallenge.value) return { completed: 0, total: 7, percentage: 0 }
    const checkins = currentChallenge.value.checkins || [0, 0, 0, 0, 0, 0, 0]
    const completed = checkins.filter(c => c === 1).length
    return {
      completed,
      total: 7,
      percentage: Math.round((completed / 7) * 100)
    }
  })

  const weekLabel = computed(() => {
    if (!currentChallenge.value) return ''
    return `第${currentChallenge.value.week}周`
  })

  const dayLabels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

  function getDayStatus(dayIndex) {
    if (!currentChallenge.value) return { checked: false, isToday: false }
    const checkins = currentChallenge.value.checkins || []
    const now = new Date()
    const todayDay = now.getDay() === 0 ? 6 : now.getDay() - 1
    return {
      checked: checkins[dayIndex] === 1,
      isToday: dayIndex === todayDay
    }
  }

  // ── Actions ──

  async function fetchCurrent() {
    try {
      const res = await challengeApi.getCurrent()
      const data = res.data || res
      if (data && data.challenge) {
        const c = data.challenge
        const weekStart = c.weekStart || c.week_start
        const weekEnd = c.weekEnd || c.week_end
        const weekStartDate = weekStart ? new Date(weekStart) : new Date()
        const weekNumber = Math.ceil((weekStartDate.getTime() - new Date(weekStartDate.getFullYear(), 0, 1).getTime()) / (7 * 86400000))
        const checkinsArr = checkinsToArray(data.checkins || [], weekStart)

        currentChallenge.value = {
          id: c.id,
          templateId: c.templateId || c.template_id,
          title: c.title,
          category: c.category || '',
          week: c.week || weekNumber,
          year: c.year || weekStartDate.getFullYear(),
          startDate: weekStart || '',
          endDate: weekEnd || '',
          streak: c.streak || 1,
          checkins: checkinsArr
        }

        // 自动判断今天是否已打卡
        const now = new Date()
        const todayDay = now.getDay() === 0 ? 6 : now.getDay() - 1
        if (checkinsArr[todayDay] === 1) {
          todayCheckin.value = 'done'
        }
      }
    } catch (e) {
      console.error('[ChallengeStore] 获取当前挑战失败:', e)
    }
  }

  async function fetchTemplates() {
    try {
      const res = await challengeApi.getTemplates()
      const list = res.data || res
      if (Array.isArray(list)) {
        templates.value = list.map(mapTemplate)
      }
    } catch (e) {
      console.error('[ChallengeStore] 获取模板失败:', e)
    }
  }

  async function fetchHistory() {
    try {
      const res = await challengeApi.getHistory()
      const data = res.data || res
      const list = data.rows || data.list || (Array.isArray(data) ? data : [])
      if (Array.isArray(list)) {
        history.value = list.map((h, index) => ({
          id: h.id,
          week: h.week || (currentChallenge.value?.week || 0) - index - 1,
          year: h.year || new Date(h.weekStart || h.week_start).getFullYear(),
          title: h.title,
          category: h.category || '',
          completionRate: h.checkedDays || h.checked_days || 0,
          review: h.aiReview || h.ai_review || '',
          highlights: h.highlights || '',
          trend: h.trend || ''
        }))
      }
    } catch (e) {
      console.error('[ChallengeStore] 获取历史失败:', e)
    }
  }

  async function enroll() {
    if (!selectedTemplate.value) return false
    try {
      const res = await challengeApi.enroll(selectedTemplate.value.id)
      const c = (res.data || res) || {}
      const weekStart = c.weekStart || c.week_start || new Date().toISOString().split('T')[0]
      const weekEnd = c.weekEnd || c.week_end || new Date(Date.now() + 7 * 86400000).toISOString().split('T')[0]
      const weekStartDate = new Date(weekStart)
      const weekNumber = Math.ceil((weekStartDate.getTime() - new Date(weekStartDate.getFullYear(), 0, 1).getTime()) / (7 * 86400000))

      currentChallenge.value = {
        id: c.id || `active-${Date.now()}`,
        templateId: selectedTemplate.value.id,
        title: c.title || selectedTemplate.value.title,
        category: c.category || selectedTemplate.value.category,
        week: weekNumber,
        year: weekStartDate.getFullYear(),
        startDate: weekStart,
        endDate: weekEnd,
        streak: 1,
        checkins: [0, 0, 0, 0, 0, 0, 0]
      }
      todayCheckin.value = null
      todayNote.value = ''
      showEnrollModal.value = false
      selectedTemplate.value = null
      return true
    } catch (e) {
      console.error('[ChallengeStore] 报名挑战失败:', e)
      uni.showToast({ title: e.message || '报名失败，请稍后重试', icon: 'none' })
      return false
    }
  }

  async function checkin(status, note) {
    const now = new Date()
    const todayDay = now.getDay() === 0 ? 6 : now.getDay() - 1

    try {
      await challengeApi.checkin({
        userChallengeId: currentChallenge.value?.id,
        completed: status === 'done',
        note: note || ''
      })
    } catch (e) {
      console.error('[ChallengeStore] 打卡失败:', e)
      uni.showToast({ title: e.message || '打卡失败，请稍后重试', icon: 'none' })
      return
    }

    todayCheckin.value = status
    todayNote.value = note || ''

    if (currentChallenge.value) {
      const checkins = [...(currentChallenge.value.checkins || [0, 0, 0, 0, 0, 0, 0])]
      checkins[todayDay] = 1
      currentChallenge.value = { ...currentChallenge.value, checkins }
    }
  }

  function openEnrollModal() {
    showEnrollModal.value = true
    selectedTemplate.value = null
  }

  function closeEnrollModal() {
    showEnrollModal.value = false
    selectedTemplate.value = null
  }

  function selectTemplate(template) {
    selectedTemplate.value = template
  }

  return {
    currentChallenge,
    templates,
    history,
    todayCheckin,
    todayNote,
    showEnrollModal,
    selectedTemplate,
    currentProgress,
    weekLabel,
    dayLabels,
    getDayStatus,
    fetchCurrent,
    fetchTemplates,
    fetchHistory,
    enroll,
    checkin,
    openEnrollModal,
    closeEnrollModal,
    selectTemplate
  }
})
