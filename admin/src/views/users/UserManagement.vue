<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">用户管理</h2>
      <p class="page-header__description">管理平台用户，查看用户详情、对话历史和挑战记录</p>
    </div>

    <!-- Share Config Card -->
    <t-card :bordered="false" class="mb-16">
      <div style="display: flex; align-items: center; justify-content: space-between;">
        <div>
          <span style="font-weight: 600; font-size: 14px;">分享奖励配置</span>
          <span style="margin-left: 12px; color: var(--color-text-tertiary); font-size: 13px;">
            用户每日分享小程序可额外获得对话次数
          </span>
        </div>
        <div style="display: flex; align-items: center; gap: 8px;">
          <span v-if="!shareRewardEditable" style="font-size: 24px; font-weight: 700; color: var(--color-brand);">
            {{ shareRewardCount }}
          </span>
          <t-input
            v-else
            v-model="shareRewardCount"
            type="number"
            style="width: 80px"
            size="small"
          />
          <span style="font-size: 14px; color: var(--color-text-secondary);">次/天</span>
          <t-button
            v-if="!shareRewardEditable"
            theme="default"
            size="small"
            @click="shareRewardEditable = true"
          >修改</t-button>
          <t-button
            v-else
            theme="primary"
            size="small"
            @click="saveShareReward"
          >保存</t-button>
        </div>
      </div>
    </t-card>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-input
            v-model="searchKeyword"
            placeholder="搜索昵称..."
            clearable
            style="width: 260px"
            @change="handleSearch"
          >
            <template #prefix-icon><t-icon name="search" /></template>
          </t-input>
        </t-form-item>
        <t-form-item>
          <t-button theme="default" @click="fetchUsers">
            <template #icon><t-icon name="refresh" /></template>
            刷新
          </t-button>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- Table -->
    <t-card :bordered="false">
      <t-table
        :data="filteredUsers"
        :columns="columns"
        row-key="userId"
        hover
        :loading="loading"
        :empty="'暂无用户数据'"
        :sort="sortInfo"
        @sort-change="handleSortChange"
      >
        <template #avatar="{ row }">
          <t-avatar :image="row.avatar" size="medium">
            {{ (row.nickName || '').charAt(0) }}
          </t-avatar>
        </template>
        <template #status="{ row }">
          <t-tag :theme="row.status === '0' ? 'success' : 'danger'" variant="light" size="small">
            {{ row.status === '0' ? '正常' : '停用' }}
          </t-tag>
        </template>
        <template #createTime="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
        <template #updatedAt="{ row }">
          {{ formatTime(row.updatedAt) }}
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
        <t-card title="基本信息" :bordered="true" size="small" class="detail-section">
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">头像</span>
              <t-avatar :image="currentUser.avatar" size="50px">{{ (currentUser.nickName || '').charAt(0) }}</t-avatar>
            </div>
            <div class="info-item">
              <span class="info-label">昵称</span>
              <span class="info-value">{{ currentUser.nickName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">性别</span>
              <span class="info-value">{{ currentUser.sex === '0' ? '男' : currentUser.sex === '1' ? '女' : '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">累计分享</span>
              <span class="info-value">{{ currentUser.shareCount || 0 }} 次</span>
            </div>
            <div class="info-item">
              <span class="info-label">最近分享</span>
              <span class="info-value">{{ currentUser.lastShareDate || '未分享' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">注册时间</span>
              <span class="info-value">{{ formatTime(currentUser.createTime) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">最后登录时间</span>
              <span class="info-value">{{ formatTime(currentUser.updatedAt) }}</span>
            </div>
          </div>
        </t-card>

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
              {{ c.gender === 'boy' ? '男孩' : c.gender === 'girl' ? '女孩' : '未设置' }}
            </template>
          </t-table>
        </t-card>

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
import { ref, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import { MessagePlugin } from 'tdesign-vue-next'
import { getWechatUsers, getWechatUserChildren, getUserConversations, getUserChallenges, getShareConfig, updateShareConfig } from '@/api/user'

const users = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)
const shareRewardCount = ref(5)
const shareRewardEditable = ref(false)

const columns = [
  { colKey: 'avatar', title: '头像', width: 70, cell: 'avatar' },
  { colKey: 'nickName', title: '昵称', width: 120 },
  { colKey: 'shareCount', title: '分享次数', width: 80, align: 'center' },
  { colKey: 'status', title: '状态', width: 80, align: 'center', cell: 'status' },
  { colKey: 'createTime', title: '注册时间', width: 170, cell: 'createTime', sorter: true },
  { colKey: 'updatedAt', title: '最后登录时间', width: 170, cell: 'updatedAt', sorter: true },
  { colKey: 'operation', title: '操作', width: 80, align: 'center', cell: 'operation' }
]

const filteredUsers = computed(() => {
  if (!searchKeyword.value) return users.value
  const kw = searchKeyword.value.toLowerCase()
  return users.value.filter(u =>
    (u.nickName || '').toLowerCase().includes(kw)
  )
})

const sortInfo = ref({ sortBy: '', descending: true })

function handleSortChange(sort) {
  if (!sort) {
    sortInfo.value = { sortBy: '', descending: true }
  } else {
    // TDesign sort info: { sortBy: string, descending: boolean }
    sortInfo.value = { sortBy: sort.sortBy, descending: sort.descending }
  }
  fetchUsers()
}

async function fetchUsers() {
  loading.value = true
  try {
    const params = { page: currentPage.value, pageSize: pageSize.value }
    if (sortInfo.value.sortBy) {
      // Map column key to DB column name
      const fieldMap = { createTime: 'created_at', updatedAt: 'updated_at' }
      params.sortField = fieldMap[sortInfo.value.sortBy] || 'created_at'
      params.sortOrder = sortInfo.value.descending ? 'DESC' : 'ASC'
    }
    const res = await getWechatUsers(params)
    let list = []
    let total = 0
    if (res.data && res.data.list) {
      list = res.data.list
      total = res.data.total || 0
    } else if (res.data && res.data.rows) {
      list = res.data.rows
      total = res.data.total || 0
    } else if (Array.isArray(res.data)) {
      list = res.data
      total = res.total || list.length
    }
    users.value = list.map(u => ({
      userId: u.id,
      nickName: u.nickname || '',
      avatar: u.avatarUrl || '',
      email: '',
      sex: '2',
      status: '0',
      createTime: u.createdAt || u.createTime,
      updatedAt: u.updatedAt || '',
      openid: u.openid,
      shareCount: u.shareCount || 0,
      lastShareDate: u.lastShareDate || ''
    }))
    totalCount.value = total
  } catch (e) {
    console.error('获取用户列表失败:', e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchUsers()
}

function handlePageChange(pageInfo) {
  currentPage.value = pageInfo.current
  fetchUsers()
}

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

async function openDetail(row) {
  currentUser.value = row
  currentChildren.value = []
  currentConversations.value = []
  currentChallenges.value = []
  detailVisible.value = true

  try {
    const [childrenRes, convosRes, challengesRes] = await Promise.all([
      getWechatUserChildren(row.userId),
      getUserConversations(row.userId, { page: 1, pageSize: 5 }),
      getUserChallenges(row.userId, { page: 1, pageSize: 5 })
    ])
    currentChildren.value = childrenRes.data || childrenRes || []
    if (convosRes.data && convosRes.data.list) {
      currentConversations.value = convosRes.data.list.map(c => ({
        id: c.id, title: c.title, messageCount: c.messageCount, time: c.updatedAt || c.createTime
      }))
    } else if (Array.isArray(convosRes.data)) {
      currentConversations.value = convosRes.data
    }
    if (challengesRes.data && challengesRes.data.list) {
      currentChallenges.value = challengesRes.data.list
    } else if (Array.isArray(challengesRes.data)) {
      currentChallenges.value = challengesRes.data
    }
  } catch (e) {
    // 详情数据加载失败不影响基本信息展示
  }
}

function formatTime(date) {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

async function fetchShareConfig() {
  try {
    const res = await getShareConfig()
    if (res.data) {
      shareRewardCount.value = res.data.rewardCount || 5
    }
  } catch (e) {
    console.error('获取分享配置失败:', e)
  }
}

async function saveShareReward() {
  try {
    await updateShareConfig({ rewardCount: shareRewardCount.value })
    shareRewardEditable.value = false
    MessagePlugin.success('分享奖励次数已更新')
  } catch (e) {
    MessagePlugin.error('保存失败')
  }
}

onMounted(() => {
  fetchUsers()
  fetchShareConfig()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.mb-16 {
  :deep(.t-card) {
    border-radius: $radius-lg;
    border: 1px solid $color-border-light;
  }
}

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
