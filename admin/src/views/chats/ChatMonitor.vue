<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-header__title">对话监控</h2>
      <p class="page-header__description">按用户查看 AI 对话，点击头像查看该用户的对话历史</p>
    </div>

    <!-- User Cards Grid -->
    <t-loading :loading="loading" text="加载中...">
      <div v-if="!loading && userCards.length === 0" class="empty-state">
        <t-icon name="chat" size="48px" style="color: var(--td-text-color-placeholder)" />
        <p>暂无对话数据</p>
      </div>

      <div v-else class="user-card-grid">
        <t-card
          v-for="user in userCards"
          :key="user.userId"
          :bordered="false"
          class="user-card"
          hover-shadow
          @click="openUserConversations(user)"
        >
          <div class="user-card-inner">
            <t-avatar
              :image="user.avatarUrl"
              size="56px"
              class="user-avatar"
            >
              {{ user.nickname?.charAt(0) || '用' }}
            </t-avatar>
            <div class="user-name">{{ user.nickname || '用户' + user.userId }}</div>
            <div class="user-meta">
              <t-tag theme="primary" variant="light" size="small">
                {{ user.conversationCount }} 个对话
              </t-tag>
            </div>
            <div class="user-last-time">{{ formatRelative(user.lastMessageTime) }}</div>
          </div>
        </t-card>
      </div>
    </t-loading>

    <!-- Drawer: User's Conversations / Message Detail -->
    <t-drawer
      v-model:visible="drawerVisible"
      :header="drawerTitle"
      size="580px"
      :footer="false"
      :close-btn="true"
      @close="onDrawerClose"
    >
      <!-- Level 1: Conversation list for a user -->
      <div v-if="drawerMode === 'conversations'" class="drawer-conversations">
        <t-loading v-if="convListLoading" text="加载中..." />
        <div v-else-if="convList.length === 0" class="empty-small">该用户暂无对话</div>
        <div
          v-for="conv in convList"
          :key="conv.id"
          class="conv-item"
          @click="openMessageDetail(conv)"
        >
          <div class="conv-item-top">
            <span class="conv-title">{{ conv.title || '未命名对话' }}</span>
            <t-tag variant="light" :theme="conv.childName ? 'primary' : 'default'" size="small">
              {{ conv.childName || '通用模式' }}
            </t-tag>
          </div>
          <div class="conv-item-bottom">
            <span class="conv-msg-count">{{ conv.messageCount || 0 }} 条消息</span>
            <span class="conv-time">{{ formatTime(conv.lastMessageTime) }}</span>
          </div>
        </div>
      </div>

      <!-- Level 2: Message detail for a conversation -->
      <div v-else-if="drawerMode === 'messages'" class="drawer-messages">
        <div class="msg-back" @click="backToConversations">
          <t-icon name="chevron-left" /> 返回对话列表
        </div>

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
              <div class="message-role-right">
                <t-tag v-if="getFeedbackBadge(msg.id)" size="small" :theme="getFeedbackBadge(msg.id).theme" variant="light">
                  {{ getFeedbackBadge(msg.id).label }}
                </t-tag>
                <span class="message-time">{{ formatTime(msg.time) }}</span>
              </div>
            </div>
            <div class="message-text">{{ msg.content }}</div>
          </div>
        </div>

        <t-divider />
        <div class="profile-section">
          <h4 class="profile-section-title">AI 用户画像</h4>
          <t-loading v-if="profileLoading" text="加载中..." size="small" />
          <template v-else>
          <div v-if="profileMeta?.lastExtractStatus" class="extract-status" :class="'es-' + profileMeta.lastExtractStatus">
            <span class="pf-label">提取状态</span>
            <span class="pf-value">
              {{ extractStatusLabel }}
              <template v-if="profileMeta.lastExtractAt"> · {{ dayjs(profileMeta.lastExtractAt).format('MM-DD HH:mm') }}</template>
              <div v-if="profileMeta.lastExtractError" class="es-error">{{ profileMeta.lastExtractError }}</div>
            </span>
          </div>
          <div v-if="hasProfileFields" class="profile-grid">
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
            <div class="profile-field" v-if="userProfileData.parentingStyle?.primary">
              <span class="pf-label">教养风格</span>
              <span class="pf-value">{{ parentingStyleText }}</span>
            </div>
          </div>
          <div v-else class="profile-empty">{{ profileEmptyText }}</div>
          <div v-if="chatFailures.length" class="failure-section">
            <h4 class="profile-section-title">最近对话失败记录（最多 20 条）</h4>
            <div v-for="f in chatFailures" :key="f.id" class="failure-row">
              <span class="fr-time">{{ dayjs(f.createdAt).format('MM-DD HH:mm') }}</span>
              <span class="fr-stage">{{ f.stage }}</span>
              <span v-if="f.scenarioId != null" class="fr-scene">场景{{ f.scenarioId }}<template v-if="f.childAge != null">·{{ f.childAge }}岁</template></span>
              <span class="fr-error">{{ f.error }}</span>
            </div>
          </div>
          </template>
        </div>
      </div>
    </t-drawer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import { getConversations, getConversationMessages, getUserProfile, getFeedbackBatch, getChatFailures } from '@/api/chat'
import { getWechatUsers } from '@/api/user'

const loading = ref(false)
const userCards = ref([])

const drawerVisible = ref(false)
const drawerMode = ref('conversations')
const drawerTitle = ref('')
const currentUser = ref(null)

const convList = ref([])
const convListLoading = ref(false)

const currentMessages = ref([])
const feedbackMap = ref({})
const profileLoading = ref(false)
const userProfileData = ref(null)
const hasChildren = ref(false)
// 画像行原始元数据（含提取状态），userProfileData 是解析后的 profileJson
const profileMeta = ref(null)
const chatFailures = ref([])

const EXTRACT_STATUS_LABELS = {
  success: '提取成功',
  empty: '已提取 · 本次对话无新信息',
  invalid_json: '提取失败 · 模型返回非法 JSON',
  api_error: '提取失败 · AI API 调用异常',
  error: '提取失败 · 内部异常'
}
const extractStatusLabel = computed(() =>
  EXTRACT_STATUS_LABELS[profileMeta.value?.lastExtractStatus] || profileMeta.value?.lastExtractStatus || '')

const hasProfileFields = computed(() => {
  const d = userProfileData.value
  if (!d) return false
  return hasChildren.value
    || d.parentingConcerns?.length || d.familyStructure || d.communicationStyle
    || d.parentingValues || d.interactionSummary || d.parentingStyle?.primary
})

const profileEmptyText = computed(() => {
  if (!profileMeta.value) return '暂无画像数据（尚未触发过提取）'
  if (profileMeta.value.lastExtractStatus === 'empty') return '已尝试提取，但对话中暂无可提取信息'
  return '暂无画像字段'
})

const parentingStyleText = computed(() => {
  const ps = userProfileData.value?.parentingStyle
  if (!ps) return ''
  let t = ps.primaryLabel || ps.primary
  if (ps.secondary) t += `（次要：${ps.secondaryLabel || ps.secondary}）`
  if (ps.traits?.length) t += `；特质：${ps.traits.join('、')}`
  return t
})

async function fetchData() {
  loading.value = true
  try {
    const [convRes, usersRes] = await Promise.all([
      getConversations({ page: 1, pageSize: 1000 }),
      getWechatUsers({ page: 1, pageSize: 1000 })
    ])

    // Build user map
    let userList = []
    if (usersRes.data?.list) userList = usersRes.data.list
    else if (usersRes.data?.rows) userList = usersRes.data.rows
    else if (Array.isArray(usersRes.data)) userList = usersRes.data
    const userMap = {}
    userList.forEach(u => {
      userMap[u.id] = { nickname: u.nickname || '', avatarUrl: u.avatarUrl || '' }
    })

    // Build conversation list
    let convList = []
    if (convRes.data?.list) convList = convRes.data.list
    else if (convRes.data?.rows) convList = convRes.data.rows
    else if (Array.isArray(convRes.data)) convList = convRes.data

    // Group by userId
    const grouped = {}
    convList.forEach(c => {
      if (!grouped[c.userId]) {
        grouped[c.userId] = {
          userId: c.userId,
          conversationCount: 0,
          lastMessageTime: null
        }
      }
      grouped[c.userId].conversationCount++
      const t = c.updatedAt || c.updated_at || c.createdAt
      if (!grouped[c.userId].lastMessageTime || t > grouped[c.userId].lastMessageTime) {
        grouped[c.userId].lastMessageTime = t
      }
    })

    // Convert to cards with user info, sorted by lastMessageTime desc
    userCards.value = Object.values(grouped)
      .map(g => ({
        userId: g.userId,
        nickname: userMap[g.userId]?.nickname || '',
        avatarUrl: userMap[g.userId]?.avatarUrl || '',
        conversationCount: g.conversationCount,
        lastMessageTime: g.lastMessageTime
      }))
      .sort((a, b) => {
        const ta = a.lastMessageTime || ''
        const tb = b.lastMessageTime || ''
        return tb.localeCompare(ta)
      })
  } catch (e) {
    console.error('加载对话数据失败:', e)
  } finally {
    loading.value = false
  }
}

async function openUserConversations(user) {
  currentUser.value = user
  drawerTitle.value = (user.nickname || '用户' + user.userId) + ' 的对话'
  drawerMode.value = 'conversations'
  drawerVisible.value = true

  convListLoading.value = true
  try {
    const res = await getConversations({ page: 1, pageSize: 50 })
    let list = []
    if (res.data?.list) list = res.data.list
    else if (res.data?.rows) list = res.data.rows
    else if (Array.isArray(res.data)) list = res.data

    convList.value = list
      .filter(c => c.userId === user.userId)
      .sort((a, b) => {
        const ta = a.updatedAt || a.updated_at || a.createdAt || ''
        const tb = b.updatedAt || b.updated_at || b.createdAt || ''
        return tb.localeCompare(ta)
      })
      .map(c => ({
        id: c.id,
        title: c.title,
        childName: c.childName || c.child_name || null,
        messageCount: c.messageCount || 0,
        lastMessageTime: c.updatedAt || c.updated_at || c.createdAt
      }))
  } catch (e) {
    console.error('获取用户对话列表失败:', e)
  } finally {
    convListLoading.value = false
  }
}

async function openMessageDetail(conv) {
  drawerMode.value = 'messages'
  drawerTitle.value = conv.title || '对话详情'
  currentMessages.value = []

  try {
    const res = await getConversationMessages(conv.id)
    const list = Array.isArray(res.data) ? res.data : (res.data?.list || res.data?.rows || [])
    currentMessages.value = list.map(m => ({
      id: m.id,
      role: m.role,
      content: m.content,
      time: m.createdAt || m.created_at
    }))
  } catch (e) {
    console.error('获取对话消息失败:', e)
  }

  // Load feedback for AI messages
  fetchFeedbackForMessages()

  // Load user profile + extraction status + recent chat failures
  profileLoading.value = true
  userProfileData.value = null
  hasChildren.value = false
  profileMeta.value = null
  chatFailures.value = []
  try {
    const [profileRes, failuresRes] = await Promise.all([
      getUserProfile(currentUser.value.userId),
      getChatFailures(currentUser.value.userId).catch(() => null)
    ])
    const profile = profileRes.data
    if (profile) {
      profileMeta.value = profile
      if (profile.profileJson) {
        const parsed = typeof profile.profileJson === 'string'
          ? JSON.parse(profile.profileJson)
          : profile.profileJson
        userProfileData.value = parsed
        hasChildren.value = parsed.children && typeof parsed.children === 'object'
          && Object.keys(parsed.children).length > 0
      }
    }
    if (failuresRes?.data) chatFailures.value = failuresRes.data
  } catch (e) {
    console.error('获取用户画像失败:', e)
  } finally {
    profileLoading.value = false
  }
}

async function fetchFeedbackForMessages() {
  const aiMsgIds = currentMessages.value
    .filter(m => m.role === 'ai' || m.role === 'assistant')
    .map(m => m.id)
  if (aiMsgIds.length === 0) return

  try {
    const res = await getFeedbackBatch(aiMsgIds)
    feedbackMap.value = res.data || res || {}
  } catch (e) {
    console.error('获取反馈状态失败:', e)
  }
}

function getFeedbackBadge(msgId) {
  const fb = feedbackMap.value[msgId]
  if (!fb) return null
  if (fb.feedback === 'positive') return { label: '有帮助 👍', theme: 'success' }
  if (fb.feedback === 'negative') return { label: '不太对 👎', theme: 'danger' }
  return null
}

function backToConversations() {
  drawerMode.value = 'conversations'
  drawerTitle.value = (currentUser.value?.nickname || '用户' + currentUser.value?.userId) + ' 的对话'
}

function onDrawerClose() {
  drawerMode.value = 'conversations'
  currentMessages.value = []
  feedbackMap.value = {}
}

function formatTime(date) {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

function formatRelative(date) {
  if (!date) return '-'
  const d = dayjs(date)
  const now = dayjs()
  if (d.isSame(now, 'day')) return '今天 ' + d.format('HH:mm')
  if (d.isSame(now.subtract(1, 'day'), 'day')) return '昨天 ' + d.format('HH:mm')
  return d.format('MM-DD HH:mm')
}

function formatChildren(children) {
  if (!children || typeof children !== 'object') return '-'
  const genericNames = ['child', '孩子', '宝宝', '小朋友', '儿子', '女儿', 'kid', 'baby']
  return Object.entries(children).map(([name, info]) => {
    const parts = []
    if (info.age) parts.push(info.age + '岁')
    if (info.grade) parts.push(info.grade)
    if (info.gender) parts.push(info.gender === 'boy' ? '男' : info.gender === 'girl' ? '女' : '')
    const displayName = genericNames.includes(name.toLowerCase()) ? '未知孩子' : name
    return displayName + (parts.length ? '（' + parts.join(' · ') + '）' : '')
  }).join('；')
}

onMounted(async () => {
  fetchData()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  color: var(--td-text-color-placeholder);
  gap: 12px;
  font-size: 14px;
}

/* ── User Card Grid ── */
.user-card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 16px;
}

.user-card {
  cursor: pointer;
  border-radius: $radius-lg;
  border: 1px solid $color-border-light;
  transition: all 0.2s ease;

  &:hover {
    border-color: var(--td-brand-color);
  }

  :deep(.t-card__body) {
    padding: 24px 16px;
  }
}

.user-card-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  text-align: center;
}

.user-avatar {
  flex-shrink: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--td-text-color-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 100%;
}

.user-meta {
  display: flex;
  gap: 6px;
}

.user-last-time {
  font-size: 12px;
  color: var(--td-text-color-placeholder);
}

/* ── Drawer ── */
.drawer-conversations {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.empty-small {
  text-align: center;
  padding: 40px 0;
  color: var(--td-text-color-placeholder);
  font-size: 13px;
}

.conv-item {
  padding: 16px;
  border-radius: $radius-md;
  cursor: pointer;
  transition: background 0.15s;
  border: 1px solid transparent;

  &:hover {
    background: var(--td-bg-color-container-hover);
    border-color: var(--td-border-level-1-color);
  }
}

.conv-item-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
}

.conv-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--td-text-color-primary);
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.conv-item-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.conv-msg-count {
  font-size: 12px;
  color: var(--td-text-color-secondary);
}

.conv-time {
  font-size: 12px;
  color: var(--td-text-color-placeholder);
}

/* ── Message Detail ── */
.msg-back {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--td-brand-color);
  cursor: pointer;
  margin-bottom: 16px;
  font-weight: 500;

  &:hover {
    opacity: 0.8;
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

    .message-text { color: var(--td-text-color-primary); }
  }

  &.message-ai {
    align-self: flex-end;
    background: linear-gradient(135deg, $brand-primary-50, $brand-primary-100);
    border: 1px solid $brand-primary-100;
    border-bottom-right-radius: $radius-xs;

    .message-text { color: var(--td-text-color-primary); }
  }

  .message-role {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 8px;
  }

  .message-role-right {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .message-time {
    font-size: 11px;
    color: var(--td-text-color-placeholder);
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
    border-bottom: 1px solid var(--td-border-level-1-color);

    .pf-label {
      font-size: 12px;
      color: var(--td-text-color-placeholder);
      min-width: 72px;
      flex-shrink: 0;
    }

    .pf-value {
      font-size: 13px;
      color: var(--td-text-color-primary);
      line-height: 1.5;
    }
  }

  .profile-empty {
    font-size: 13px;
    color: var(--td-text-color-placeholder);
    padding: 8px 0;
  }

  .extract-status {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 6px 8px;
    margin-bottom: 8px;
    border-radius: 4px;
    font-size: 12px;
    background: var(--td-bg-color-secondarycontainer);

    .pf-label {
      color: var(--td-text-color-placeholder);
      min-width: 72px;
      flex-shrink: 0;
    }

    .pf-value { color: var(--td-text-color-secondary); }

    &.es-success { background: var(--td-success-color-1); }
    &.es-empty { background: var(--td-bg-color-secondarycontainer); }
    &.es-invalid_json, &.es-api_error, &.es-error { background: var(--td-warning-color-1); }

    .es-error {
      margin-top: 2px;
      font-size: 11px;
      color: var(--td-text-color-secondary);
      word-break: break-all;
    }
  }

  .failure-section {
    margin-top: 12px;

    .failure-row {
      display: flex;
      flex-wrap: wrap;
      align-items: baseline;
      gap: 8px;
      padding: 4px 0;
      font-size: 12px;
      border-bottom: 1px dashed var(--td-border-level-1-color);

      .fr-time { color: var(--td-text-color-placeholder); flex-shrink: 0; }
      .fr-stage {
        color: var(--td-text-color-primary);
        background: var(--td-bg-color-secondarycontainer);
        padding: 0 6px;
        border-radius: 3px;
        flex-shrink: 0;
      }
      .fr-scene { color: var(--td-text-color-secondary); flex-shrink: 0; }
      .fr-error { color: var(--td-text-color-secondary); word-break: break-all; }
    }
  }
}

/* ── Mobile Responsive ── */
@media (max-width: 768px) {
  .user-card-grid {
    grid-template-columns: repeat(auto-fill, minmax(130px, 1fr));
    gap: 12px;
  }

  .user-card :deep(.t-card__body) {
    padding: 18px 12px;
  }

  .user-avatar {
    width: 44px;
    height: 44px;
  }

  .user-name {
    font-size: 13px;
  }

  .message-bubble {
    max-width: 95%;
  }

  // TDesign drawer: width is set as inline style on __content-wrapper
  :deep(.t-drawer__content-wrapper) {
    width: 100vw !important;
  }

  :deep(.t-drawer) {
    max-width: 100vw;
  }

  .chat-messages {
    gap: 12px;
    padding: 2px 0;
  }

  .message-bubble {
    padding: 14px;
  }

  .message-role {
    flex-wrap: wrap;
    gap: 6px;
  }

  .message-role-right {
    margin-left: 0;
  }
}

@media (max-width: 480px) {
  .user-card-grid {
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
    gap: 8px;
  }

  .message-text {
    font-size: 13px;
  }
}
</style>
