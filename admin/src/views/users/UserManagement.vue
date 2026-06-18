<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">用户管理</h2>
      <p class="page-header__description">管理平台用户，查看用户详情、对话历史和挑战记录</p>
    </div>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-input
            v-model="searchKeyword"
            placeholder="搜索昵称或 OpenID..."
            clearable
            style="width: 260px"
            @change="handleSearch"
          >
            <template #prefix-icon><t-icon name="search" /></template>
          </t-input>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- Table -->
    <t-card :bordered="false">
      <t-table
        :data="filteredUsers"
        :columns="columns"
        row-key="id"
        hover
        :loading="loading"
        :empty="'暂无用户数据'"
      >
        <template #avatar="{ row }">
          <t-avatar :image="row.avatar" size="medium">
            {{ row.nickname.charAt(0) }}
          </t-avatar>
        </template>
        <template #childCount="{ row }">
          <t-tag theme="primary" variant="light" size="small">
            {{ row.childCount }} 个孩子
          </t-tag>
        </template>
        <template #createTime="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
        <template #operation="{ row }">
          <t-link theme="primary" @click="openDetail(row)">详情</t-link>
        </template>
      </t-table>

      <!-- Pagination -->
      <div class="pagination-wrapper">
        <t-pagination
          v-model="currentPage"
          :total="totalCount"
          :page-size="pageSize"
          @change="handlePageChange"
        />
      </div>
    </t-card>

    <!-- User Detail Dialog -->
    <t-dialog
      v-model:visible="detailVisible"
      header="用户详情"
      width="700px"
      :footer="false"
    >
      <div v-if="currentUser" class="user-detail">
        <!-- Basic Info -->
        <t-card title="基本信息" :bordered="true" size="small" class="detail-section">
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">头像</span>
              <t-avatar :image="currentUser.avatar" size="50px">{{ currentUser.nickname.charAt(0) }}</t-avatar>
            </div>
            <div class="info-item">
              <span class="info-label">昵称</span>
              <span class="info-value">{{ currentUser.nickname }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">OpenID</span>
              <span class="info-value mono">{{ currentUser.openid }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">孩子数量</span>
              <span class="info-value">{{ currentUser.childCount }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">注册时间</span>
              <span class="info-value">{{ formatTime(currentUser.createTime) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">最后活跃</span>
              <span class="info-value">{{ formatTime(currentUser.lastActive) }}</span>
            </div>
          </div>
        </t-card>

        <!-- Children List -->
        <t-card title="孩子信息" :bordered="true" size="small" class="detail-section">
          <t-table
            :data="currentChildren"
            :columns="childrenColumns"
            row-key="id"
            size="small"
            :pagination="false"
            :empty="'暂无孩子信息'"
          >
            <template #gender="{ row: c }">
              {{ c.gender === 'male' ? '男孩' : c.gender === 'female' ? '女孩' : '未设置' }}
            </template>
          </t-table>
        </t-card>

        <!-- Recent Conversations -->
        <t-card title="最近对话" :bordered="true" size="small" class="detail-section">
          <t-table
            :data="currentConversations"
            :columns="detailChatColumns"
            row-key="id"
            size="small"
            :pagination="false"
            :empty="'暂无对话记录'"
            max-height="200"
          >
            <template #time="{ row: c }">{{ formatTime(c.time) }}</template>
          </t-table>
        </t-card>

        <!-- Challenge History -->
        <t-card title="挑战历史" :bordered="true" size="small" class="detail-section">
          <t-table
            :data="currentChallenges"
            :columns="challengeHistoryColumns"
            row-key="id"
            size="small"
            :pagination="false"
            :empty="'暂无挑战记录'"
            max-height="200"
          >
            <template #completion="{ row: c }">
              <t-progress
                :percentage="Math.round((c.completed / c.total) * 100)"
                :label="`${c.completed}/${c.total}`"
                size="small"
                :color="c.completed === c.total ? { from: '#2BA471', to: '#56D18C' } : undefined"
              />
            </template>
          </t-table>
        </t-card>
      </div>
      <t-loading v-else text="加载中..." />
    </t-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import dayjs from 'dayjs'

// Mock data
const mockUsers = ref([
  { id: 1, nickname: '张妈妈', avatar: '', openid: 'oABC123def456ghi789', childCount: 2, createTime: new Date('2026-04-15'), lastActive: new Date(Date.now() - 12 * 60000) },
  { id: 2, nickname: '李爸爸', avatar: '', openid: 'oDEF234ghi567jkl890', childCount: 1, createTime: new Date('2026-04-18'), lastActive: new Date(Date.now() - 35 * 60000) },
  { id: 3, nickname: '王妈妈', avatar: '', openid: 'oGHI345jkl678mno901', childCount: 3, createTime: new Date('2026-04-20'), lastActive: new Date(Date.now() - 60 * 60000) },
  { id: 4, nickname: '赵爸爸', avatar: '', openid: 'oJKL456mno789pqr012', childCount: 1, createTime: new Date('2026-04-22'), lastActive: new Date(Date.now() - 120 * 60000) },
  { id: 5, nickname: '刘妈妈', avatar: '', openid: 'oMNO567pqr890stu123', childCount: 2, createTime: new Date('2026-04-25'), lastActive: new Date(Date.now() - 240 * 60000) },
  { id: 6, nickname: '陈爸爸', avatar: '', openid: 'oPQR678stu901vwx234', childCount: 1, createTime: new Date('2026-05-01'), lastActive: new Date(Date.now() - 380 * 60000) },
  { id: 7, nickname: '周妈妈', avatar: '', openid: 'oSTU789vwx012yz3456', childCount: 2, createTime: new Date('2026-05-03'), lastActive: new Date(Date.now() - 500 * 60000) },
  { id: 8, nickname: '吴爸爸', avatar: '', openid: 'oVWX890yz1234ab5678', childCount: 1, createTime: new Date('2026-05-05'), lastActive: new Date(Date.now() - 720 * 60000) },
  { id: 9, nickname: '郑妈妈', avatar: '', openid: 'oYZA901bc2345cd6789', childCount: 2, createTime: new Date('2026-05-08'), lastActive: new Date(Date.now() - 1440 * 60000) },
  { id: 10, nickname: '孙爸爸', avatar: '', openid: 'oBCD012cd3456ef7890', childCount: 1, createTime: new Date('2026-05-10'), lastActive: new Date(Date.now() - 2880 * 60000) },
  { id: 11, nickname: '钱妈妈', avatar: '', openid: 'oCDE123ef4567gh8901', childCount: 3, createTime: new Date('2026-05-12'), lastActive: new Date(Date.now() - 4320 * 60000) },
  { id: 12, nickname: '杨爸爸', avatar: '', openid: 'oDEF234gh5678ij9012', childCount: 1, createTime: new Date('2026-05-15'), lastActive: new Date(Date.now() - 5760 * 60000) }
])

// Filters
const searchKeyword = ref('')
const loading = ref(false)

// Pagination
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = computed(() => filteredUsers.value.length)

// Table columns
const columns = [
  { colKey: 'avatar', title: '头像', width: 70, cell: 'avatar' },
  { colKey: 'nickname', title: '昵称', width: 120 },
  { colKey: 'openid', title: 'OpenID', width: 220, ellipsis: true },
  { colKey: 'childCount', title: '孩子数量', width: 100, align: 'center', cell: 'childCount' },
  { colKey: 'createTime', title: '注册时间', width: 170, cell: 'createTime' },
  { colKey: 'operation', title: '操作', width: 80, align: 'center', cell: 'operation' }
]

// Computed filtered data
const filteredUsers = computed(() => {
  if (!searchKeyword.value) return mockUsers.value
  const kw = searchKeyword.value.toLowerCase()
  return mockUsers.value.filter(u =>
    u.nickname.toLowerCase().includes(kw) ||
    u.openid.toLowerCase().includes(kw)
  )
})

function handleSearch() {}
function handlePageChange() {}

// Detail dialog
const detailVisible = ref(false)
const currentUser = ref(null)
const currentChildren = ref([])
const currentConversations = ref([])
const currentChallenges = ref([])

const childrenColumns = [
  { colKey: 'name', title: '名字', width: 100 },
  { colKey: 'age', title: '年龄', width: 60, align: 'center' },
  { colKey: 'gender', title: '性别', width: 80, align: 'center', cell: 'gender' }
]

const detailChatColumns = [
  { colKey: 'title', title: '对话标题', ellipsis: true },
  { colKey: 'messageCount', title: '消息数', width: 70, align: 'center' },
  { colKey: 'time', title: '时间', width: 150, cell: 'time' }
]

const challengeHistoryColumns = [
  { colKey: 'title', title: '挑战名称', ellipsis: true },
  { colKey: 'weekRange', title: '周期', width: 170 },
  { colKey: 'completion', title: '完成情况', width: 150, cell: 'completion' }
]

// Mock children data by user id
const childrenData = {
  1: [{ id: 1, name: '小明', age: 5, gender: 'male' }, { id: 2, name: '小芳', age: 2, gender: 'female' }],
  2: [{ id: 3, name: '乐乐', age: 7, gender: 'male' }],
  3: [{ id: 4, name: '豆豆', age: 8, gender: 'male' }, { id: 5, name: '果果', age: 5, gender: 'female' }, { id: 6, name: '芽芽', age: 1, gender: 'female' }],
  4: [{ id: 7, name: '天天', age: 10, gender: 'male' }],
  5: [{ id: 8, name: '糖糖', age: 4, gender: 'female' }, { id: 9, name: '果冻', age: 6, gender: 'male' }],
  6: [{ id: 10, name: '星星', age: 3, gender: 'female' }],
  7: [{ id: 11, name: '大宝', age: 9, gender: 'male' }, { id: 12, name: '二宝', age: 4, gender: 'female' }],
  8: [{ id: 13, name: '小宇', age: 6, gender: 'male' }],
  9: [{ id: 14, name: '妞妞', age: 5, gender: 'female' }, { id: 15, name: '球球', age: 3, gender: 'male' }],
  10: [{ id: 16, name: '阳阳', age: 8, gender: 'male' }],
  11: [{ id: 17, name: '朵朵', age: 6, gender: 'female' }, { id: 18, name: '仔仔', age: 4, gender: 'male' }, { id: 19, name: '咪咪', age: 1, gender: 'female' }],
  12: [{ id: 20, name: '浩浩', age: 7, gender: 'male' }]
}

function openDetail(row) {
  currentUser.value = row
  currentChildren.value = childrenData[row.id] || []
  currentConversations.value = []
  currentChallenges.value = []
  detailVisible.value = true

  // Simulate loading detail data
  setTimeout(() => {
    currentConversations.value = [
      { id: 1, title: '孩子总是不听话怎么办', messageCount: 12, time: new Date(Date.now() - 12 * 60000) },
      { id: 2, title: '如何培养孩子的阅读习惯', messageCount: 8, time: new Date(Date.now() - 2 * 86400000) },
      { id: 3, title: '分离焦虑的处理方法', messageCount: 15, time: new Date(Date.now() - 5 * 86400000) }
    ]

    currentChallenges.value = [
      { id: 1, title: '每日具体表扬', weekRange: '2026年6月10日 - 6月16日', completed: 6, total: 7 },
      { id: 2, title: '专注陪伴', weekRange: '2026年6月3日 - 6月9日', completed: 5, total: 7 },
      { id: 3, title: '睡前感恩', weekRange: '2026年5月27日 - 6月2日', completed: 7, total: 7 }
    ]
  }, 400)
}

function formatTime(date) {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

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

/* ── Table Card ── */
:deep(.t-table) {
  border-radius: $radius-lg;
}

.user-detail {
  .detail-section {
    margin-bottom: 16px;
    border-radius: $radius-md;
    border: 1px solid $color-border-light;

    :deep(.t-card__header) {
      padding: 14px 16px;
      font-size: 14px;
      font-weight: 600;
      color: var(--color-text-primary);
      background: $brand-primary-50;
      border-bottom: 1px solid $color-border-light;
    }

    :deep(.t-card__body) {
      padding: 16px;
    }
  }
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;

  .info-label {
    font-size: 12px;
    color: var(--color-text-tertiary);
    font-weight: 500;
  }

  .info-value {
    font-size: 14px;
    color: var(--color-text-primary);

    &.mono {
      font-family: 'SF Mono', 'Courier New', monospace;
      font-size: 12px;
      color: var(--color-text-secondary);
      word-break: break-all;
    }
  }
}
</style>
