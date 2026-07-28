import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import observationApi from '@/api/observation'

/**
 * 观察记录 Store
 */
export const useObservationStore = defineStore('observation', () => {
  const observations = ref([])
  const todayRecords = ref([])
  const todayRecorded = ref(false)
  const loading = ref(false)
  const submitting = ref(false)
  const referencedIds = ref([])

  const groupedByDate = computed(() => {
    const map = {}
    observations.value.forEach(o => {
      const date = o.observedAt || o.observed_at
      if (!date) return
      if (!map[date]) map[date] = []
      map[date].push(o)
    })
    return Object.entries(map)
      .sort(([a], [b]) => b.localeCompare(a))
      .map(([date, items]) => ({
        date,
        items: items.sort((a, b) => {
          const ta = a.createdAt || a.created_at || ''
          const tb = b.createdAt || b.created_at || ''
          return tb.localeCompare(ta)
        })
      }))
  })

  const totalCount = computed(() => observations.value.length)

  async function fetchAll() {
    loading.value = true
    try {
      const res = await observationApi.list()
      observations.value = (res.data || res) || []
      persistToStorage()
    } catch (e) {
      console.error('[ObservationStore] 获取记录失败:', e)
    } finally {
      loading.value = false
    }
  }

  async function checkToday() {
    try {
      const res = await observationApi.hasTodayRecord()
      todayRecorded.value = !!(res.data || res)
    } catch (e) {
      // ignore
    }
  }

  async function fetchToday() {
    try {
      const today = new Date().toISOString().split('T')[0]
      const res = await observationApi.list(today)
      todayRecords.value = (res.data || res) || []
      todayRecorded.value = todayRecords.value.length > 0
      persistToStorage()
    } catch (e) {
      console.error('[ObservationStore] 获取今日记录失败:', e)
    }
  }

  async function uploadImage(filePath) {
    try {
      const res = await observationApi.uploadImage(filePath)
      return res.data || res
    } catch (e) {
      console.error('[ObservationStore] 上传照片失败:', e)
      throw e
    }
  }

  async function submit(content, mood, childProfileId, imageUrl, thumbUrl) {
    submitting.value = true
    try {
      const data = { content, mood, childProfileId, imageUrl, thumbUrl }
      await observationApi.create(data)
      await fetchAll()
      await fetchToday()
    } catch (e) {
      console.error('[ObservationStore] 提交失败:', e)
      throw e
    } finally {
      submitting.value = false
    }
  }

  async function editRecord(id, content, mood, childProfileId, imageUrl, thumbUrl) {
    try {
      const data = { content, mood, childProfileId, imageUrl, thumbUrl }
      await observationApi.update(id, data)
      await fetchAll()
      await fetchToday()
    } catch (e) {
      console.error('[ObservationStore] 编辑失败:', e)
      throw e
    }
  }

  async function fetchReferencedIds() {
    try {
      const res = await observationApi.getReferencedIds()
      referencedIds.value = (res.data || res) || []
    } catch (e) {
      // ignore
    }
  }

  const CACHE_KEY = 'obs-cache'

  function persistToStorage() {
    try {
      uni.setStorageSync(CACHE_KEY, JSON.stringify({
        observations: observations.value,
        todayRecords: todayRecords.value,
        todayRecorded: todayRecorded.value,
        referencedIds: referencedIds.value,
        cachedAt: Date.now()
      }))
    } catch (e) { /* ignore */ }
  }

  function restoreFromStorage() {
    try {
      const stored = uni.getStorageSync(CACHE_KEY)
      if (stored) {
        const parsed = JSON.parse(stored)
        observations.value = parsed.observations || []
        todayRecords.value = parsed.todayRecords || []
        todayRecorded.value = parsed.todayRecorded || false
        referencedIds.value = parsed.referencedIds || []
        return true
      }
    } catch (e) { /* ignore */ }
    return false
  }

  async function deleteRecord(id) {
    try {
      await observationApi.remove(id)
      await fetchAll()
      await fetchToday()
    } catch (e) {
      console.error('[ObservationStore] 删除失败:', e)
      throw e
    }
  }

  return {
    observations,
    todayRecords,
    todayRecorded,
    loading,
    submitting,
    groupedByDate,
    totalCount,
    referencedIds,
    fetchAll,
    checkToday,
    fetchToday,
    uploadImage,
    submit,
    editRecord,
    deleteRecord,
    fetchReferencedIds,
    persistToStorage,
    restoreFromStorage
  }
})
