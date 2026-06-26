<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">对话监控</h2>
      <p class="page-header__description">监控所有用户的 AI 咨询对话，查看对话内容和质量</p>
    </div>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-input
            v-model="filterKeyword"
            placeholder="搜索用户或关键词..."
            clearable
            style="width: 240px"
            @change="handleFilter"
          >
            <template #prefix-icon><t-icon name="search" /></template>
          </t-input>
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
            <t-option value="active" label="活跃中" />
            <t-option value="ended" label="已结束" />
          </t-select>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- Table -->
    <t-card :bordered="false">
      <t-table
        :data="filteredConversations"
        :columns="columns"
        row-key="id"
        hover
        :loading="loading"
        :empty="'暂无对话记录'"
      >
        <template #user="{ row }">
          <div class="user-cell">
            <t-avatar :image="row.avatar" size="small">{{ row.user.charAt(0) }}</t-avatar>
            <span>{{ row.user }}</span>
          </div>
        </template>
        <template #status="{ row }">
          <t-tag
            :theme="row.status === 'active' ? 'success' : 'default'"
            variant="light"
          >
            {{ row.status === 'active' ? '活跃中' : '已结束' }}
          </t-tag>
        </template>
        <template #childMode="{ row }">
          <t-tag variant="light" :theme="row.childName ? 'primary' : 'default'">
            {{ row.childName || '通用模式' }}
          </t-tag>
        </template>
        <template #lastMessageTime="{ row }">
          {{ formatTime(row.lastMessageTime) }}
        </template>
        <template #operation="{ row }">
          <t-link theme="primary" @click="openDetail(row)">查看详情</t-link>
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

    <!-- Detail Drawer -->
    <t-drawer
      v-model:visible="drawerVisible"
      header="对话详情"
      size="580px"
      :footer="false"
      :close-btn="true"
    >
      <div v-if="currentConversation" class="chat-detail">
        <!-- Meta -->
        <div class="chat-detail-header">
          <div class="chat-meta-item">
            <span class="label">用户</span>
            <span class="value">{{ currentConversation.user }}</span>
          </div>
          <div class="chat-meta-item">
            <span class="label">标题</span>
            <span class="value">{{ currentConversation.title }}</span>
          </div>
          <div class="chat-meta-item">
            <span class="label">消息数</span>
            <span class="value">{{ currentConversation.messageCount }}</span>
          </div>
          <div class="chat-meta-item">
            <span class="label">时间</span>
            <span class="value">{{ formatTime(currentConversation.lastMessageTime) }}</span>
          </div>
        </div>

        <t-divider />

        <!-- Messages -->
        <div class="chat-messages">
          <div
            v-for="msg in currentMessages"
            :key="msg.id"
            class="message-bubble"
            :class="msg.role === 'user' ? 'message-user' : 'message-ai'"
          >
            <div class="message-role">
              <t-tag size="small" :theme="msg.role === 'user' ? 'primary' : 'success'" variant="light">
                {{ msg.role === 'user' ? '用户' : 'AI 教练' }}
              </t-tag>
              <span class="message-time">{{ formatTime(msg.time) }}</span>
            </div>
            <div class="message-text">{{ msg.content }}</div>
          </div>
        </div>

        <t-divider />
        <div class="profile-section">
          <h4 class="profile-section-title">AI 用户画像</h4>
          <t-loading v-if="profileLoading" text="加载中..." size="small" />
          <div v-else-if="userProfileData" class="profile-grid">
            <div class="profile-field" v-if="hasChildren">
              <span class="pf-label">孩子信息</span>
              <span class="pf-value">{{ formatChildren(userProfileData.children) }}</span>
            </div>
            <div class="profile-field" v-if="userProfileData.parentingConcerns?.length">
              <span class="pf-label">育儿关注</span>
              <span class="pf-value">{{ userProfileData.parentingConcerns.join('、') }}</span>
            </div>
            <div class="profile-field" v-if="userProfileData.familyStructure">
              <span class="pf-label">家庭结构</span>
              <span class="pf-value">{{ userProfileData.familyStructure }}</span>
            </div>
            <div class="profile-field" v-if="userProfileData.communicationStyle">
              <span class="pf-label">沟通风格</span>
              <span class="pf-value">{{ userProfileData.communicationStyle }}</span>
            </div>
            <div class="profile-field" v-if="userProfileData.parentingValues">
              <span class="pf-label">养育价值观</span>
              <span class="pf-value">{{ userProfileData.parentingValues }}</span>
            </div>
            <div class="profile-field" v-if="userProfileData.interactionSummary">
              <span class="pf-label">最近互动</span>
              <span class="pf-value">{{ userProfileData.interactionSummary }}</span>
            </div>
          </div>
          <div v-else class="profile-empty">暂无画像数据</div>
        </div>
      </div>
      <t-loading v-else text="加载中..." />
    </t-drawer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import { getConversations, getConversationMessages, getUserProfile } from '@/api/chat'
import { getWechatUsers } from '@/api/user'

const conversations = ref([])
const loading = ref(false)
const userMap = ref({})

const filterKeyword = ref('')
const filterStatus = ref('all')

const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)

const columns = [
  { colKey: 'user', title: '用户', width: 110, cell: 'user' },
  { colKey: 'title', title: '对话标题', ellipsis: true },
  { colKey: 'childMode', title: '对话模式', width: 100, align: 'center', cell: 'childMode' },
  { colKey: 'messageCount', title: '消息数', width: 80, align: 'center' },
  { colKey: 'lastMessageTime', title: '最后消息时间', width: 170, cell: 'lastMessageTime' },
  { colKey: 'status', title: '状态', width: 90, align: 'center', cell: 'status' },
  { colKey: 'operation', title: '操作', width: 100, align: 'center', cell: 'operation' }
]

const filteredConversations = computed(() => {
  let data = conversations.value
  if (filterKeyword.value) {
    const kw = filterKeyword.value.toLowerCase()
    data = data.filter(item =>
      (item.user || '').toLowerCase().includes(kw) ||
      (item.title || '').toLowerCase().includes(kw)
    )
  }
  return data
})

async function fetchConversations() {
  loading.value = true
  try {
    const res = await getConversations({ page: currentPage.value, pageSize: pageSize.value })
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
      total = list.length
    }
    conversations.value = list.map(c => {
      const u = userMap.value[c.userId]
      return {
        id: c.id,
        userId: c.userId,
        user: u ? u.nickname : `用户${c.userId}`,
        avatar: u?.avatarUrl || '',
        title: c.title || '未命名对话',
        childName: c.childName || c.child_name || null,
        messageCount: c.messageCount || 0,
        lastMessageTime: c.updatedAt || c.updated_at || c.createdAt,
        status: c.isDeleted ? 'ended' : 'active'
      }
    })
    totalCount.value = total
  } catch (e) {
    console.error('获取对话列表失败:', e)
  } finally {
    loading.value = false
  }
}

async function fetchUsers() {
  try {
    const res = await getWechatUsers({ page: 1, pageSize: 1000 })
    let list = []
    if (res.data && res.data.list) {
      list = res.data.list
    } else if (res.data && res.data.rows) {
      list = res.data.rows
    } else if (Array.isArray(res.data)) {
      list = res.data
    }
    const map = {}
    list.forEach(u => {
      map[u.id] = { nickname: u.nickname || '', avatarUrl: u.avatarUrl || '' }
    })
    userMap.value = map
  } catch (e) {
    console.error('获取用户列表失败:', e)
  }
}

function handleFilter() {}
function handlePageChange() {
  fetchConversations()
}

// Drawer
const drawerVisible = ref(false)
const currentConversation = ref(null)
const currentMessages = ref([])
const profileLoading = ref(false)
const userProfileData = ref(null)
const hasChildren = ref(false)

async function openDetail(row) {
  currentConversation.value = row
  currentMessages.value = []
  drawerVisible.value = true

  try {
    const res = await getConversationMessages(row.id)
    const list = Array.isArray(res.data) ? res.data : []
    currentMessages.value = list.map(m => ({
      id: m.id,
      role: m.role,
      content: m.content,
      time: m.createdAt || m.created_at
    }))
  } catch (e) {
    console.error('获取对话消息失败:', e)
  }

  // 加载用户画像
  profileLoading.value = true
  userProfileData.value = null
  hasChildren.value = false
  try {
    const profileRes = await getUserProfile(row.userId)
    const profile = profileRes.data
    if (profile && profile.profileJson) {
      const parsed = typeof profile.profileJson === 'string'
        ? JSON.parse(profile.profileJson)
        : profile.profileJson
      userProfileData.value = parsed
      hasChildren.value = parsed.children && typeof parsed.children === 'object'
        && Object.keys(parsed.children).length > 0
    }
  } catch (e) {
    console.error('获取用户画像失败:', e)
  } finally {
    profileLoading.value = false
  }
}

function formatTime(date) {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

function formatChildren(children) {
  if (!children || typeof children !== 'object') return '-'
  return Object.entries(children).map(([name, info]) => {
    const parts = []
    if (info.age) parts.push(info.age + '岁')
    if (info.grade) parts.push(info.grade)
    if (info.gender) parts.push(info.gender === 'boy' ? '男' : info.gender === 'girl' ? '女' : '')
    return name + (parts.length ? '（' + parts.join(' · ') + '）' : '')
  }).join('；')
}

onMounted(async () => {
  await fetchUsers()
  fetchConversations()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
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

.chat-detail {
  &-header {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px;
    padding: 8px 0;
  }

  .chat-meta-item {
    .label {
      font-size: 12px;
      color: var(--color-text-tertiary);
      display: block;
      margin-bottom: 2px;
      font-weight: 500;
    }
    .value {
      font-size: 14px;
      color: var(--color-text-primary);
      font-weight: 500;
    }
  }
}

.chat-messages {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 4px 0;
}

.message-bubble {
  padding: 16px;
  border-radius: $radius-lg;
  max-width: 88%;

  &.message-user {
    align-self: flex-start;
    background: $color-bg-secondary;
    border-bottom-left-radius: $radius-xs;

    .message-text {
      color: var(--color-text-primary);
    }
  }

  &.message-ai {
    align-self: flex-end;
    background: linear-gradient(135deg, $brand-primary-50, $brand-primary-100);
    border: 1px solid $brand-primary-100;
    border-bottom-right-radius: $radius-xs;
    box-shadow: 0 1px 3px rgba(255, 140, 66, 0.06);

    .message-text {
      color: var(--color-text-primary);
    }
  }

  .message-role {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 8px;
  }

  .message-time {
    font-size: 11px;
    color: var(--color-text-tertiary);
  }

  .message-text {
    font-size: 14px;
    line-height: 1.7;
    white-space: pre-wrap;
  }
}

.profile-section {
  &-title {
    font-size: 14px;
    font-weight: 600;
    color: var(--color-text-primary);
    margin-bottom: 12px;
  }

  .profile-grid {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  .profile-field {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 6px 0;
    border-bottom: 1px solid var(--color-border-light);

    .pf-label {
      font-size: 12px;
      color: var(--color-text-tertiary);
      min-width: 72px;
      flex-shrink: 0;
    }

    .pf-value {
      font-size: 13px;
      color: var(--color-text-primary);
      line-height: 1.5;
    }
  }

  .profile-empty {
    font-size: 13px;
    color: var(--color-text-tertiary);
    padding: 8px 0;
  }
}
</style>
