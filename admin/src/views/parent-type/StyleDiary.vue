<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">风格日记</h2>
      <p class="page-header__description">查看所有用户的风格日记生成情况与统计数据</p>
    </div>

    <!-- Stats -->
    <div class="stats-row" v-if="stats">
      <div class="stat-card">
        <span class="stat-value">{{ stats.totalScenarioRecords || 0 }}</span>
        <span class="stat-label">场景训练总次数</span>
      </div>
      <div class="stat-card">
        <span class="stat-value">{{ stats.totalCollections || 0 }}</span>
        <span class="stat-label">策略收藏总数</span>
      </div>
      <div class="stat-card">
        <span class="stat-value">{{ stats.totalDiaries || 0 }}</span>
        <span class="stat-label">周报生成次数</span>
      </div>
      <div class="stat-card">
        <span class="stat-value">{{ stats.totalScenarioUsers || 0 }}</span>
        <span class="stat-label">参与用户</span>
      </div>
    </div>

    <!-- Category Distribution -->
    <t-row :gutter="16" class="mb-16" v-if="stats">
      <t-col :span="6" v-if="stats.scenarioByCategory && stats.scenarioByCategory.length">
        <t-card title="场景训练分布" :bordered="false">
          <div v-for="item in stats.scenarioByCategory" :key="item.scenario_category" class="dist-row">
            <span>{{ catLabel(item.scenario_category) }}</span>
            <t-tag theme="primary" variant="light">{{ item.cnt }}</t-tag>
          </div>
        </t-card>
      </t-col>
      <t-col :span="6" v-if="stats.collectionsByCategory && stats.collectionsByCategory.length">
        <t-card title="策略收藏分布" :bordered="false">
          <div v-for="item in stats.collectionsByCategory" :key="item.category" class="dist-row">
            <span>{{ catLabel(item.category) }}</span>
            <t-tag theme="success" variant="light">{{ item.cnt }}</t-tag>
          </div>
        </t-card>
      </t-col>
    </t-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getOverview } from '@/api/scenario'

const catLabels = { emotion: '情绪冲突', rule: '规则执行', study: '学习习惯', habit: '生活习惯', social: '社交冲突', independence: '自主独立' }
function catLabel(c) { return catLabels[c] || c || '—' }

const stats = ref(null)

onMounted(() => fetchData())

async function fetchData() {
  try {
    const res = await getOverview()
    const data = res.data || res
    // 适配多种返回格式
    if (data && typeof data === 'object' && !Array.isArray(data)) {
      stats.value = data
    }
  } catch (e) {
    console.warn('获取风格日记统计失败', e)
  }
}
</script>

<style scoped>
.stats-row { display: flex; gap: 16px; margin-bottom: 24px; flex-wrap: wrap; }
.stat-card {
  flex: 1; min-width: 140px; background: #fff; border-radius: 8px;
  padding: 20px 24px; box-shadow: 0 1px 3px rgba(0,0,0,.06);
  display: flex; flex-direction: column; gap: 4px;
}
.stat-value { font-size: 32px; font-weight: 700; color: var(--td-brand-color); }
.stat-value-sm { font-size: 24px; }
.stat-label { font-size: 14px; color: #666; }
.dist-row { display: flex; justify-content: space-between; align-items: center; padding: 8px 0; border-bottom: 1px solid #f0f0f0; font-size: 14px; }
.dist-row:last-child { border-bottom: none; }
</style>
