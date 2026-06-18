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
            <t-avatar size="small">{{ row.user.charAt(0) }}</t-avatar>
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
      </div>
      <t-loading v-else text="加载中..." />
    </t-drawer>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import dayjs from 'dayjs'

// Mock data
const mockConversations = ref([
  { id: 1, user: '张妈妈', title: '孩子总是不听话怎么办', messageCount: 16, lastMessageTime: new Date(Date.now() - 12 * 60000), status: 'active' },
  { id: 2, user: '李爸爸', title: '如何鼓励孩子主动学习', messageCount: 12, lastMessageTime: new Date(Date.now() - 35 * 60000), status: 'active' },
  { id: 3, user: '王妈妈', title: '老二总是嫉妒老大', messageCount: 22, lastMessageTime: new Date(Date.now() - 60 * 60000), status: 'ended' },
  { id: 4, user: '赵爸爸', title: '孩子沉迷手机游戏', messageCount: 18, lastMessageTime: new Date(Date.now() - 82 * 60000), status: 'active' },
  { id: 5, user: '刘妈妈', title: '睡前哭闹怎么办', messageCount: 10, lastMessageTime: new Date(Date.now() - 120 * 60000), status: 'ended' },
  { id: 6, user: '陈爸爸', title: '孩子不愿意分享玩具', messageCount: 14, lastMessageTime: new Date(Date.now() - 150 * 60000), status: 'active' },
  { id: 7, user: '周妈妈', title: '如何建立规律的作息', messageCount: 9, lastMessageTime: new Date(Date.now() - 180 * 60000), status: 'ended' },
  { id: 8, user: '吴爸爸', title: '孩子在学校被欺负', messageCount: 20, lastMessageTime: new Date(Date.now() - 200 * 60000), status: 'active' },
  { id: 9, user: '郑妈妈', title: '大宝和二宝总是吵架', messageCount: 15, lastMessageTime: new Date(Date.now() - 240 * 60000), status: 'active' },
  { id: 10, user: '孙爸爸', title: '教孩子学会感恩', messageCount: 8, lastMessageTime: new Date(Date.now() - 300 * 60000), status: 'ended' },
  { id: 11, user: '钱妈妈', title: '孩子不愿意去幼儿园', messageCount: 11, lastMessageTime: new Date(Date.now() - 380 * 60000), status: 'ended' },
  { id: 12, user: '杨爸爸', title: '如何培养孩子的独立性', messageCount: 7, lastMessageTime: new Date(Date.now() - 450 * 60000), status: 'ended' }
])

// Filters
const filterKeyword = ref('')
const filterStatus = ref('all')
const loading = ref(false)

// Pagination
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = computed(() => filteredConversations.value.length)

// Table columns
const columns = [
  { colKey: 'user', title: '用户', width: 110, cell: 'user' },
  { colKey: 'title', title: '对话标题', ellipsis: true },
  { colKey: 'messageCount', title: '消息数', width: 80, align: 'center' },
  { colKey: 'lastMessageTime', title: '最后消息时间', width: 170, cell: 'lastMessageTime' },
  { colKey: 'status', title: '状态', width: 90, align: 'center', cell: 'status' },
  { colKey: 'operation', title: '操作', width: 100, align: 'center', cell: 'operation' }
]

// Computed filtered data
const filteredConversations = computed(() => {
  let data = mockConversations.value
  if (filterKeyword.value) {
    const kw = filterKeyword.value.toLowerCase()
    data = data.filter(item =>
      item.user.toLowerCase().includes(kw) ||
      item.title.toLowerCase().includes(kw)
    )
  }
  if (filterStatus.value && filterStatus.value !== 'all') {
    data = data.filter(item => item.status === filterStatus.value)
  }
  return data
})

function handleFilter() {}
function handlePageChange() {}

// Mock messages for conversation detail
const mockMessages = {
  1: [
    { id: 1, role: 'user', content: '最近孩子总是不听话，我说什么他都反着来，有时候还故意摔东西。我试过讲道理，也试过惩罚，都没用。', time: new Date(Date.now() - 12 * 60000) },
    { id: 2, role: 'ai', content: '我理解你的感受。从发展心理学的角度看，孩子"反着来"通常不是故意对抗，而是在测试边界、寻求自主权。在给出具体建议之前，想先了解：孩子多大了？这种情况是从什么时候开始的？', time: new Date(Date.now() - 11 * 60000) },
    { id: 3, role: 'user', content: '孩子5岁，大概从两个月前开始的。之前虽然也调皮，但没有现在这么严重。', time: new Date(Date.now() - 10 * 60000) },
    { id: 4, role: 'ai', content: '5岁是一个自我意识快速发展的阶段（皮亚杰的前运算阶段后期），孩子开始有更强烈的"我的意愿"。同时生活中有没有发生什么变化？比如搬家、上幼儿园、家里有新生儿？', time: new Date(Date.now() - 9 * 60000) },
    { id: 5, role: 'user', content: '啊...你这么一说，确实我们家3个月前多了个二宝。会不会是这个原因？', time: new Date(Date.now() - 8 * 60000) },
    { id: 6, role: 'ai', content: '这很可能是核心原因。新生儿的到来会让大孩子感到"被遗忘"，于是通过"负面行为"来获取父母的关注——即使是批评，也比被忽视好。这是非常常见且正常的反应。\n\n【沟通脚本建议】\n下次孩子闹脾气时，试试这样说：\n"妈妈看到你很生气（情绪命名），是不是因为妈妈最近陪弟弟/妹妹比较多，你觉得妈妈不够关心你了？"（共情 + 猜测需求）\n\n【每天可以做的】\n1. 每天安排15-20分钟的"特别时间"，只陪大宝一个人\n2. 让大宝参与照顾二宝的小任务（递尿布、唱歌），让他觉得自己的角色很重要\n3. 当着大宝的面，对二宝说"你看哥哥/姐姐多厉害，以后你要向他学习哦"', time: new Date(Date.now() - 7 * 60000) }
  ]
}

// Drawer
const drawerVisible = ref(false)
const currentConversation = ref(null)
const currentMessages = ref([])

function openDetail(row) {
  currentConversation.value = row
  currentMessages.value = []

  drawerVisible.value = true

  // Load mock messages
  setTimeout(() => {
    currentMessages.value = mockMessages[row.id] || generateMockMessages(row)
  }, 400)
}

function generateMockMessages(row) {
  return [
    { id: 1, role: 'user', content: row.title, time: new Date(row.lastMessageTime.getTime() - 300000) },
    { id: 2, role: 'ai', content: '谢谢你的信任和分享。让我从专业的教育心理学角度来和你一起看看这个问题。请先告诉我更具体的情况，比如孩子的年龄和具体行为表现？', time: new Date(row.lastMessageTime.getTime() - 240000) },
    { id: 3, role: 'user', content: '孩子今年上小学了，最近出现了这些问题。', time: new Date(row.lastMessageTime.getTime() - 180000) },
    { id: 4, role: 'ai', content: '了解到孩子刚上小学，这是一个重要的过渡期。从阿德勒心理学的角度看，孩子在这个阶段需要建立"社会兴趣"和"归属感"。以下是一些针对性的建议：\n\n【沟通脚本】\n"爸爸/妈妈注意到你最近有些不一样，我想听听你的感受。"（开放式提问，不评判）\n\n【关键原则】\n1. 先连接再纠正\n2. 看到孩子行为背后的需求\n3. 给予选择权而非命令', time: new Date(row.lastMessageTime.getTime() - 120000) },
    { id: 5, role: 'user', content: '谢谢你的建议，我会试试的', time: new Date(row.lastMessageTime.getTime() - 60000) },
    { id: 6, role: 'ai', content: '很高兴能帮到你。记住：改变需要时间，不要对自己或孩子太苛刻。每一点进步都值得庆祝。你愿意下周来告诉我试行的效果吗？', time: row.lastMessageTime }
  ]
}

function formatTime(date) {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}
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
</style>
