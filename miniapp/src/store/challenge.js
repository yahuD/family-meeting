import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import challengeApi from '@/api/challenge'

export const useChallengeStore = defineStore('challenge', () => {
  // ── State ──
  const currentChallenge = ref(null)
  const templates = ref([])
  const history = ref([])
  const todayCheckin = ref(null) // null=未打卡, 'done'=做到了, 'miss'=没做到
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

  // 获取当前是周几的打卡状态
  function getDayStatus(dayIndex) {
    if (!currentChallenge.value) return { checked: false, isToday: false }
    const checkins = currentChallenge.value.checkins || []
    const now = new Date()
    const todayDay = now.getDay() === 0 ? 6 : now.getDay() - 1 // 周一=0, 周日=6
    return {
      checked: checkins[dayIndex] === 1,
      isToday: dayIndex === todayDay
    }
  }

  // ── Actions ──

  /**
   * 获取当前挑战
   */
  async function fetchCurrent() {
    try {
      const res = await challengeApi.getCurrent()
      const data = res.data || res
      if (data && data.id) {
        currentChallenge.value = data
        // 自动判断今天是否已打卡
        const now = new Date()
        const todayDay = now.getDay() === 0 ? 6 : now.getDay() - 1
        const checkins = data.checkins || []
        if (checkins[todayDay] === 1) {
          todayCheckin.value = 'done'
        }
      }
    } catch (e) {
      console.error('[ChallengeStore] 获取当前挑战失败:', e)
    }
  }

  /**
   * 获取挑战模板
   */
  async function fetchTemplates() {
    try {
      const res = await challengeApi.getTemplates()
      templates.value = res.data || res
    } catch (e) {
      console.error('[ChallengeStore] 获取模板失败:', e)
    }
  }

  /**
   * 获取历史记录
   */
  async function fetchHistory() {
    try {
      const res = await challengeApi.getHistory()
      history.value = res.data || res
    } catch (e) {
      console.error('[ChallengeStore] 获取历史失败:', e)
    }
  }

  /**
   * 报名/切换挑战
   */
  async function enroll() {
    if (!selectedTemplate.value) return false
    try {
      await challengeApi.enroll(selectedTemplate.value.id)
      // 创建新的当前挑战
      currentChallenge.value = {
        id: `active-${Date.now()}`,
        templateId: selectedTemplate.value.id,
        title: selectedTemplate.value.title,
        category: selectedTemplate.value.category,
        week: (currentChallenge.value?.week || 23) + 1,
        year: 2026,
        startDate: new Date().toISOString().split('T')[0],
        endDate: new Date(Date.now() + 7 * 86400000).toISOString().split('T')[0],
        streak: 1,
        checkins: [0, 0, 0, 0, 0, 0, 0]
      }
      todayCheckin.value = null
      todayNote.value = ''
      showEnrollModal.value = false
      selectedTemplate.value = null
      return true
    } catch (e) {
      // Mock enrollment
      currentChallenge.value = {
        id: `active-${Date.now()}`,
        templateId: selectedTemplate.value.id,
        title: selectedTemplate.value.title,
        category: selectedTemplate.value.category,
        week: (currentChallenge.value?.week || 23) + 1,
        year: 2026,
        startDate: new Date().toISOString().split('T')[0],
        endDate: new Date(Date.now() + 7 * 86400000).toISOString().split('T')[0],
        streak: (currentChallenge.value?.streak || 0) + 1,
        checkins: [0, 0, 0, 0, 0, 0, 0]
      }
      todayCheckin.value = null
      todayNote.value = ''
      showEnrollModal.value = false
      selectedTemplate.value = null
      return true
    }
  }

  /**
   * 每日打卡
   */
  async function checkin(status, note) {
    const now = new Date()
    const todayDay = now.getDay() === 0 ? 6 : now.getDay() - 1

    try {
      await challengeApi.checkin({
        challengeId: currentChallenge.value?.id,
        day: todayDay,
        status,
        note
      })
    } catch (e) {
      // Mock: 本地更新打卡状态
    }

    todayCheckin.value = status
    todayNote.value = note || ''

    if (currentChallenge.value) {
      const checkins = [...(currentChallenge.value.checkins || [0, 0, 0, 0, 0, 0, 0])]
      checkins[todayDay] = 1
      currentChallenge.value = { ...currentChallenge.value, checkins }
    }
  }

  /**
   * 打开选挑战弹窗
   */
  function openEnrollModal() {
    showEnrollModal.value = true
    selectedTemplate.value = null
  }

  /**
   * 关闭选挑战弹窗
   */
  function closeEnrollModal() {
    showEnrollModal.value = false
    selectedTemplate.value = null
  }

  /**
   * 选择模板
   */
  function selectTemplate(template) {
    selectedTemplate.value = template
  }

  return {
    // State
    currentChallenge,
    templates,
    history,
    todayCheckin,
    todayNote,
    showEnrollModal,
    selectedTemplate,
    // Getters
    currentProgress,
    weekLabel,
    dayLabels,
    getDayStatus,
    // Actions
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
