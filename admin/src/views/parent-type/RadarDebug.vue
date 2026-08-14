<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">成长雷达</h2>
      <p class="page-header__description">按用户 ID 调试查看 7 维成长雷达数据</p>
    </div>

    <!-- 查询区 -->
    <t-card :bordered="false" class="mb-16 filter-card">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-input
            v-model="queryUserId"
            placeholder="输入用户 ID"
            clearable
            style="width: 200px"
            @enter="fetchRadar"
          />
        </t-form-item>
        <t-form-item>
          <t-button theme="primary" :loading="loading" @click="fetchRadar">
            <template #icon><t-icon name="search" /></template>
            查询
          </t-button>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- 空态提示 -->
    <t-card v-if="!radarData && !loading" :bordered="false">
      <div class="empty-hint">输入用户 ID 查看该用户的 7 维成长雷达数据</div>
    </t-card>

    <!-- 雷达结果 -->
    <t-card v-if="radarData" :bordered="false">
      <div class="radar-header">
        <div v-if="radarData.avatarUrl" class="radar-avatar">
          <t-avatar :image="radarData.avatarUrl" size="48px" />
        </div>
        <div>
          <div class="radar-user-id">用户 #{{ queryUserId }}</div>
          <div class="radar-meta">
            {{ radarData.hasAssessment ? '已完成评估 · ' + (radarData.assessedAt || '') : '尚未完成育儿风格评估' }}
          </div>
        </div>
      </div>

      <div class="dimension-list">
        <div v-for="d in DIMENSIONS" :key="d.key" class="dimension-row">
          <div class="dimension-label">{{ d.label }}</div>
          <t-progress
            class="dimension-progress"
            :percentage="Math.round((radarData.dimensions[d.key] || 0) * 10)"
            :color="d.color"
            :label="(radarData.dimensions[d.key] || 0).toFixed(1)"
          />
        </div>
      </div>

      <div class="radar-footer">生成时间：{{ radarData.generatedAt || '—' }}</div>
    </t-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { getAdminRadar } from '@/api/profile'

const DIMENSIONS = [
  { key: 'styleAwareness', label: '风格觉察', color: '#E8A87C' },
  { key: 'scenarioPractice', label: '场景实践', color: '#7EB8A0' },
  { key: 'emotionalWisdom', label: '情绪智慧', color: '#9B8EC7' },
  { key: 'boundarySetting', label: '边界建立', color: '#7EA8C7' },
  { key: 'strategyCollection', label: '策略沉淀', color: '#F0D875' },
  { key: 'actionConversion', label: '行动转化', color: '#D98B9E' },
  { key: 'partnerResonance', label: '伴侣共鸣', color: '#B59A6B' }
]

const queryUserId = ref('')
const radarData = ref(null)
const loading = ref(false)

async function fetchRadar() {
  const uid = Number(queryUserId.value)
  if (!uid) return

  loading.value = true
  radarData.value = null
  try {
    const res = await getAdminRadar(uid)
    radarData.value = res.data || null
  } catch (e) {
    console.warn('获取雷达数据失败', e)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.empty-hint {
  padding: 40px 0;
  text-align: center;
  color: var(--color-text-tertiary);
  font-size: 14px;
}

.radar-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border-light);
  margin-bottom: 20px;
}

.radar-user-id {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.radar-meta {
  margin-top: 4px;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.dimension-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dimension-row {
  display: flex;
  align-items: center;
  gap: 16px;
}

.dimension-label {
  width: 80px;
  font-size: 13px;
  color: var(--color-text-secondary);
  flex-shrink: 0;
}

.dimension-progress {
  flex: 1;
}

.radar-footer {
  margin-top: 20px;
  font-size: 12px;
  color: var(--color-text-tertiary);
  text-align: right;
}
</style>
