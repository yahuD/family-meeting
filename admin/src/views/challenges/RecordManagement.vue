<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">挑战记录</h2>
      <p class="page-header__description">查看用户的挑战参与记录和每日打卡详情</p>
    </div>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-input
            v-model="filterUser"
            placeholder="搜索用户..."
            clearable
            style="width: 180px"
            @change="handleFilter"
          >
            <template #prefix-icon><t-icon name="search" /></template>
          </t-input>
        </t-form-item>
        <t-form-item>
          <t-date-range-picker
            v-model="filterDateRange"
            placeholder="选择日期范围"
            clearable
            style="width: 260px"
            @change="handleFilter"
          />
        </t-form-item>
        <t-form-item>
          <t-select
            v-model="filterStatus"
            placeholder="选择状态"
            clearable
            style="width: 140px"
            @change="handleFilter"
          >
            <t-option value="all" label="全部状态" />
            <t-option value="active" label="进行中" />
            <t-option value="completed" label="已完成" />
          </t-select>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- Table -->
    <t-card :bordered="false">
      <t-table
        :data="filteredRecords"
        :columns="columns"
        row-key="id"
        hover
        :loading="loading"
        :empty="'暂无挑战记录'"
        :expanded-row-keys="expandedRowKeys"
        @expanded-row-keys-change="handleExpandChange"
      >
        <template #user="{ row }">
          <div class="user-cell">
            <t-avatar size="small">{{ row.user.charAt(0) }}</t-avatar>
            <span>{{ row.user }}</span>
          </div>
        </template>
        <template #completionRate="{ row }">
          <t-progress
            :percentage="Math.round((row.completedDays / row.totalDays) * 100)"
            :label="`${row.completedDays}/${row.totalDays}`"
            :color="getProgressColor(row)"
            size="small"
          />
        </template>
        <template #status="{ row }">
          <t-tag
            :theme="row.status === 'active' ? 'primary' : 'success'"
            variant="light"
          >
            {{ row.status === 'active' ? '进行中' : '已完成' }}
          </t-tag>
        </template>
        <template #operation="{ row }">
          <t-space>
            <t-link theme="primary" @click="viewAiReview(row)">AI 点评</t-link>
          </t-space>
        </template>

        <!-- Expanded row: checkin details -->
        <template #expandedRow="{ row }">
          <div class="expanded-content">
            <h4 class="expanded-title">每日打卡详情</h4>
            <t-table
              :data="getCheckinDetails(row.id)"
              :columns="checkinColumns"
              row-key="day"
              size="small"
              :bordered="true"
              :pagination="false"
            >
              <template #status="{ row: c }">
                <t-tag
                  :theme="c.status === 'done' ? 'success' : 'default'"
                  variant="light"
                  size="small"
                >
                  {{ c.status === 'done' ? '已完成' : '未完成' }}
                </t-tag>
              </template>
              <template #rating="{ row: c }">
                <t-rate v-if="c.rating" :value="c.rating" size="14px" readonly />
                <span v-else style="color: var(--color-text-placeholder)">-</span>
              </template>
            </t-table>
          </div>
        </template>
      </t-table>

      <!-- Pagination -->
      <div class="pagination-wrapper">
        <t-pagination
          v-model="currentPage"
          :total="totalRecords"
          :page-size="pageSize"
          @change="handlePageChange"
        />
      </div>
    </t-card>

    <!-- AI Review Dialog -->
    <t-dialog
      v-model:visible="reviewDialogVisible"
      header="AI 点评"
      width="600px"
      :footer="false"
    >
      <div v-if="currentReview" class="review-dialog">
        <div class="review-meta">
          <span><strong>用户：</strong>{{ currentReview.user }}</span>
          <span><strong>挑战：</strong>{{ currentReview.title }}</span>
          <span><strong>周范围：</strong>{{ currentReview.weekRange }}</span>
        </div>
        <t-divider />
        <div class="review-score">
          <span class="review-score-label">综合评分</span>
          <t-rate :value="currentReview.aiRating" readonly />
        </div>
        <div class="review-content">
          <h4>点评内容</h4>
          <p>{{ currentReview.aiReview }}</p>
        </div>
        <div class="review-suggestions" v-if="currentReview.suggestions">
          <h4>建议</h4>
          <ul>
            <li v-for="(s, i) in currentReview.suggestions" :key="i">{{ s }}</li>
          </ul>
        </div>
      </div>
      <t-loading v-else text="加载中..." />
    </t-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'

// Mock check-in data
const checkinDataMap = {
  1: [
    { day: 1, date: '2026-06-10', status: 'done', note: '今天孩子主动帮我做家务，我表扬了他的具体行为', rating: 4 },
    { day: 2, date: '2026-06-11', status: 'done', note: '孩子自己收拾好了书包和玩具', rating: 5 },
    { day: 3, date: '2026-06-12', status: 'done', note: '今天练习了共情，效果不错', rating: 4 },
    { day: 4, date: '2026-06-13', status: 'skip', note: '', rating: null },
    { day: 5, date: '2026-06-14', status: 'done', note: '坚持练习，孩子更愿意交流了', rating: 5 },
    { day: 6, date: '2026-06-15', status: 'done', note: '', rating: 4 },
    { day: 7, date: '2026-06-16', status: 'done', note: '这周改善明显', rating: 5 }
  ],
  2: [
    { day: 1, date: '2026-06-10', status: 'done', note: '开始尝试不吼不叫练习', rating: 3 },
    { day: 2, date: '2026-06-11', status: 'done', note: '今天忍住了没发脾气', rating: 4 },
    { day: 3, date: '2026-06-12', status: 'skip', note: '加班太晚', rating: null },
    { day: 4, date: '2026-06-13', status: 'done', note: '深呼吸真的有用', rating: 4 },
    { day: 5, date: '2026-06-14', status: 'done', note: '和孩子关系有改善', rating: 5 },
    { day: 6, date: '2026-06-15', status: 'skip', note: '', rating: null },
    { day: 7, date: '2026-06-16', status: 'done', note: '这周只发了两次脾气，进步很大', rating: 4 }
  ],
  3: [
    { day: 1, date: '2026-06-10', status: 'done', note: '睡前回忆一天中孩子的闪光点', rating: 4 },
    { day: 2, date: '2026-06-11', status: 'done', note: '', rating: 3 },
    { day: 3, date: '2026-06-12', status: 'done', note: '寻找闪光点已经变成习惯了', rating: 5 },
    { day: 4, date: '2026-06-13', status: 'done', note: '', rating: 4 },
    { day: 5, date: '2026-06-14', status: 'done', note: '', rating: 4 },
    { day: 6, date: '2026-06-15', status: 'done', note: '孩子今天画画特别专注', rating: 5 },
    { day: 7, date: '2026-06-16', status: 'done', note: '一周坚持，看到了很多之前忽略的闪光点', rating: 5 }
  ],
  4: [
    { day: 1, date: '2026-06-03', status: 'done', note: '', rating: 4 },
    { day: 2, date: '2026-06-04', status: 'done', note: '', rating: 4 },
    { day: 3, date: '2026-06-05', status: 'done', note: '', rating: 5 },
    { day: 4, date: '2026-06-06', status: 'done', note: '', rating: 3 },
    { day: 5, date: '2026-06-07', status: 'done', note: '', rating: 4 },
    { day: 6, date: '2026-06-08', status: 'skip', note: '', rating: null },
    { day: 7, date: '2026-06-09', status: 'done', note: '', rating: 5 }
  ]
}

// Mock records data
const mockRecords = ref([
  { id: 1, user: '张妈妈', title: '每日具体表扬', weekRange: '2026年6月10日 - 6月16日', completedDays: 6, totalDays: 7, status: 'active' },
  { id: 2, user: '李爸爸', title: '不吼不叫', weekRange: '2026年6月10日 - 6月16日', completedDays: 5, totalDays: 7, status: 'active' },
  { id: 3, user: '王妈妈', title: '发现闪光点', weekRange: '2026年6月10日 - 6月16日', completedDays: 7, totalDays: 7, status: 'active' },
  { id: 4, user: '赵爸爸', title: '睡前感恩', weekRange: '2026年6月3日 - 6月9日', completedDays: 6, totalDays: 7, status: 'completed' },
  { id: 5, user: '刘妈妈', title: '专注陪伴', weekRange: '2026年6月3日 - 6月9日', completedDays: 5, totalDays: 7, status: 'completed' },
  { id: 6, user: '陈爸爸', title: '共情练习', weekRange: '2026年6月10日 - 6月16日', completedDays: 3, totalDays: 7, status: 'active' },
  { id: 7, user: '周妈妈', title: '情绪命名', weekRange: '2026年6月3日 - 6月9日', completedDays: 7, totalDays: 7, status: 'completed' },
  { id: 8, user: '吴爸爸', title: '不吼不叫', weekRange: '2026年6月3日 - 6月9日', completedDays: 4, totalDays: 7, status: 'completed' }
])

// Filters
const filterUser = ref('')
const filterDateRange = ref([])
const filterStatus = ref('all')
const loading = ref(false)

// Expanded rows
const expandedRowKeys = ref([])

// Pagination
const currentPage = ref(1)
const pageSize = ref(10)
const totalRecords = computed(() => filteredRecords.value.length)

// Table columns
const columns = [
  { colKey: 'user', title: '用户', width: 120, cell: 'user' },
  { colKey: 'title', title: '挑战标题', ellipsis: true },
  { colKey: 'weekRange', title: '周范围', width: 210 },
  { colKey: 'completionRate', title: '完成率', width: 200, cell: 'completionRate' },
  { colKey: 'status', title: '状态', width: 90, align: 'center', cell: 'status' },
  { colKey: 'operation', title: '操作', width: 100, align: 'center', cell: 'operation' }
]

const checkinColumns = [
  { colKey: 'day', title: '天数', width: 60, align: 'center' },
  { colKey: 'date', title: '日期', width: 120 },
  { colKey: 'status', title: '状态', width: 90, align: 'center', cell: 'status' },
  { colKey: 'note', title: '打卡备注', ellipsis: true },
  { colKey: 'rating', title: '自评', width: 130, cell: 'rating' }
]

// Computed filtered data
const filteredRecords = computed(() => {
  let data = mockRecords.value
  if (filterUser.value) {
    data = data.filter(item => item.user.includes(filterUser.value))
  }
  if (filterStatus.value && filterStatus.value !== 'all') {
    data = data.filter(item => item.status === filterStatus.value)
  }
  return data
})

function handleFilter() {
  // Reactive
}

function handleExpandChange(keys) {
  expandedRowKeys.value = keys
}

function handlePageChange() {
  // Handled by v-model
}

function getCheckinDetails(recordId) {
  return checkinDataMap[recordId] || []
}

function getProgressColor(row) {
  const rate = row.completedDays / row.totalDays
  if (rate >= 0.8) return { from: '#FF6B5B', to: '#FF8E7A' }
  if (rate >= 0.5) return { from: '#0052D9', to: '#4DB8FF' }
  return { from: '#DCDCDC', to: '#BBBBBB' }
}

// AI Review dialog
const reviewDialogVisible = ref(false)
const currentReview = ref(null)

function viewAiReview(row) {
  currentReview.value = null
  reviewDialogVisible.value = true

  // Simulate loading AI review
  setTimeout(() => {
    const reviews = {
      1: {
        user: '张妈妈',
        title: '每日具体表扬',
        weekRange: '2026年6月10日 - 6月16日',
        aiRating: 4.5,
        aiReview: '本周完成率85.7%，表现优秀。张妈妈在"每日具体表扬"方面取得了显著进步。从打卡记录看，您在表扬时越来越具体化，从第1天的简单记录到后面能够详细描述孩子的具体行为和表扬方式。建议继续保持，并尝试在表扬的同时引导孩子自我肯定。',
        suggestions: [
          '可以尝试在表扬后问孩子"你觉得这件事你做得怎么样"来促进自我反思',
          '除了行为表扬，也可以关注孩子努力的过程而非仅结果',
          '下次可以尝试让其他家庭成员也参与到表扬中来'
        ]
      },
      2: {
        user: '李爸爸',
        title: '不吼不叫',
        weekRange: '2026年6月10日 - 6月16日',
        aiRating: 3.5,
        aiReview: '本周完成率71.4%。李爸爸在情绪控制方面有一定进步，但也有两天未能完成。从打卡记录看，"深呼吸暂停法"对您比较有效，成功帮助避免了两次可能的冲突。建议针对容易触发情绪的场景做预先准备。',
        suggestions: [
          '识别触发情绪的主要场景并提前做好心理准备',
          '可以和孩子达成"冷静信号"约定，互相提醒',
          '向伴侣或家人寻求支持，在压力大时可以短暂"换手"'
        ]
      },
      3: {
        user: '王妈妈',
        title: '发现闪光点',
        weekRange: '2026年6月10日 - 6月16日',
        aiRating: 4.8,
        aiReview: '本周完成率100%！王妈妈在"发现闪光点"上做到了全勤打卡，非常出色。从记录看，您不仅关注到了孩子的积极行为，还注意到了孩子内在品质的成长。最后一天的记录特别触动人心——通过寻找闪光点，您重新发现了许多被日常忙碌掩盖的美好。这就是正面管教的核心价值。',
        suggestions: [
          '建议将这些闪光点制作成"家庭闪光墙"，可视化展示',
          '可以每周和孩子一起回顾这些闪光点',
          '尝试开启新的联结类挑战，深化亲子关系'
        ]
      }
    }

    currentReview.value = reviews[row.id] || {
      user: row.user,
      title: row.title,
      weekRange: row.weekRange,
      aiRating: 4.0,
      aiReview: '本周挑战参与情况良好。用户展现了持续的亲子成长意愿。继续坚持，良好的亲子关系需要日积月累的努力。',
      suggestions: ['保持练习的连续性', '尝试记录更多细节', '考虑邀请家人一起参与']
    }
  }, 600)
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.expanded-content {
  padding: 20px 24px;
  background: linear-gradient(135deg, #FAFBFC, $color-bg);
  border-radius: $radius-md;
}

.expanded-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* ── Filter Card ── */
.mb-16 {
  :deep(.t-card) {
    border-radius: $radius-lg;
    border: 1px solid $color-border-light;
  }
}

/* ── AI Review Dialog ── */
.review-dialog {
  .review-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 24px;
    font-size: 14px;
    color: var(--color-text-secondary);

    span strong {
      color: var(--color-text-primary);
    }
  }

  .review-score {
    display: flex;
    align-items: center;
    gap: 12px;
    margin: 20px 0;
    padding: 12px 16px;
    background: $brand-primary-50;
    border-radius: $radius-md;

    &-label {
      font-weight: 600;
      font-size: 14px;
      color: var(--color-text-primary);
    }
  }

  .review-content,
  .review-suggestions {
    margin-bottom: 16px;

    h4 {
      font-size: 14px;
      font-weight: 600;
      margin-bottom: 8px;
      color: var(--color-text-primary);
      display: flex;
      align-items: center;
      gap: 6px;

      &::before {
        content: '';
        width: 3px;
        height: 14px;
        background: $brand-primary;
        border-radius: 2px;
      }
    }

    p {
      font-size: 14px;
      line-height: 1.8;
      color: var(--color-text-secondary);
    }
  }

  .review-suggestions ul {
    padding-left: 20px;
    list-style: none;

    li {
      font-size: 14px;
      line-height: 1.8;
      color: var(--color-text-secondary);
      position: relative;
      padding-left: 16px;

      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 10px;
        width: 6px;
        height: 6px;
        border-radius: 50%;
        background: $brand-primary-light;
      }
    }
  }
}
</style>
