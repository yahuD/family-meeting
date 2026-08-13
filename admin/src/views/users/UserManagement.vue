<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">用户管理</h2>
      <p class="page-header__description">管理平台用户，查看用户详情、对话历史和挑战记录</p>
    </div>

    <!-- Share Config Card -->
    <t-card :bordered="false" class="mb-16 share-config-card">
      <div class="share-config-row">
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
    <t-card :bordered="false" class="mb-16 filter-card">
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
          <t-select
            v-model="filterAppSource"
            placeholder="来源小程序"
            clearable
            style="width: 150px"
            @change="handleSearch"
          >
            <t-option value="" label="全部来源" />
            <t-option value="family_meeting" label="家晤" />
            <t-option value="parent_type" label="父母型格" />
          </t-select>
        </t-form-item>
        <t-form-item>
          <t-input
            v-model="filterUnionid"
            placeholder="按 UnionID 筛选"
            clearable
            style="width: 220px"
            @change="handleSearch"
          />
        </t-form-item>
        <t-form-item>
          <t-select
            v-model="filterWxReview"
            placeholder="疑似审核"
            clearable
            style="width: 150px"
            @change="handleSearch"
          >
            <t-option value="1" label="疑似审核" />
            <t-option value="0" label="非疑似审核" />
          </t-select>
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
        <template #appSource="{ row }">
          <t-tag :theme="row.appSource === 'parent_type' ? 'warning' : 'primary'" variant="light" size="small">
            {{ row.appSource === 'parent_type' ? '父母型格' : '家晤' }}
          </t-tag>
        </template>
        <template #status="{ row }">
          <t-tag :theme="row.status === '0' ? 'success' : 'danger'" variant="light" size="small">
            {{ row.status === '0' ? '正常' : '停用' }}
          </t-tag>
        </template>
        <template #seedStatus="{ row }">
          <t-tag v-if="row.seedStatus === 'approved'" theme="success" variant="light" size="small">🌱 已通过</t-tag>
          <t-tag v-else-if="row.seedStatus === 'applied'" theme="warning" variant="light" size="small">待审核</t-tag>
          <span v-else>-</span>
        </template>
        <template #wxReviewFlag="{ row }">
          <t-tag v-if="row.wxReviewFlag === 1" theme="warning" variant="light" size="small">疑似审核</t-tag>
          <span v-else>-</span>
        </template>
        <template #parentingStyle="{ row }">
          <t-tag v-if="row.parentingStyle" :theme="styleTheme(row.parentingStyle)" variant="light" size="small">
            {{ styleLabel(row.parentingStyle) }}
          </t-tag>
          <span v-else>-</span>
        </template>
        <template #createTime="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
        <template #lastLoginAt="{ row }">
          {{ row.lastLoginAt ? formatTime(row.lastLoginAt) : '未登录过' }}
        </template>
        <template #operation="{ row }">
          <t-space size="small">
            <t-link theme="primary" @click="openDetail(row)">详情</t-link>
            <t-popconfirm
              :content="row.wxReviewFlag === 1 ? '确认取消标记？' : '确认标记为疑似审核用户？'"
              @confirm="setWxReview(row.userId, row.wxReviewFlag !== 1)"
            >
              <t-link :theme="row.wxReviewFlag === 1 ? 'danger' : 'warning'">
                {{ row.wxReviewFlag === 1 ? '取消标记' : '标记审核' }}
              </t-link>
            </t-popconfirm>
          </t-space>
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
              <span class="info-label">种子用户</span>
              <span class="info-value">
                <t-tag v-if="currentUser.seedStatus === 'approved'" theme="success" variant="light" size="small">🌱 已通过</t-tag>
                <span v-else-if="currentUser.seedStatus === 'applied'">⏳ 待审核</span>
                <span v-else>-</span>
              </span>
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
              <span class="info-label">来源小程序</span>
              <span class="info-value">
                <t-tag :theme="currentUser.appSource === 'parent_type' ? 'warning' : 'primary'" variant="light" size="small">
                  {{ currentUser.appSource === 'parent_type' ? '父母型格' : '家晤' }}
                </t-tag>
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">最后登录时间</span>
              <span class="info-value">{{ currentUser.lastLoginAt ? formatTime(currentUser.lastLoginAt) : '未登录过' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">疑似审核</span>
              <span class="info-value">
                <t-tag v-if="currentUser.wxReviewFlag === 1" theme="warning" variant="light" size="small">疑似审核</t-tag>
                <span v-else>-</span>
                <t-button
                  :theme="currentUser.wxReviewFlag === 1 ? 'default' : 'warning'"
                  variant="outline"
                  size="small"
                  style="margin-left: 8px"
                  @click="setWxReview(currentUser.userId, currentUser.wxReviewFlag !== 1)"
                >{{ currentUser.wxReviewFlag === 1 ? '取消标记' : '标记审核' }}</t-button>
              </span>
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

        <t-card title="育儿风格" :bordered="true" size="small" class="detail-section">
          <div v-if="currentAssessment && currentAssessment.latest" class="assessment-detail">
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">主导风格</span>
                <span class="info-value">
                  <t-tag :theme="styleTheme(currentAssessment.latest.primaryStyle)" variant="light" size="small">
                    {{ currentAssessment.latest.primaryLabel }}
                  </t-tag>
                </span>
              </div>
              <div class="info-item">
                <span class="info-label">次要风格</span>
                <span class="info-value">{{ currentAssessment.latest.secondaryLabel || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">完成时间</span>
                <span class="info-value">{{ currentAssessment.latest.completedAt || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">累计测评次数</span>
                <span class="info-value">{{ currentAssessment.totalCount || 0 }} 次</span>
              </div>
            </div>
            <div class="assessment-scores">
              <span class="info-label">四型得分</span>
              <span class="info-value">{{ scoresText(currentAssessment.latest.scores) }}</span>
            </div>
          </div>
          <div v-else class="assessment-empty">未参与测评</div>
        </t-card>

        <t-card title="场景训练（父母型格）" :bordered="true" size="small" class="detail-section">
          <div v-if="currentScenarioStats" class="scenario-detail">
            <div class="info-row">
              <span class="info-label">训练次数</span>
              <span class="info-value">{{ currentScenarioStats.totalRecords || 0 }} 次</span>
            </div>
            <div class="info-row">
              <span class="info-label">收藏策略</span>
              <span class="info-value">{{ currentScenarioStats.totalCollections || 0 }} 条</span>
            </div>
            <div v-if="currentScenarioStats.recentRecords && currentScenarioStats.recentRecords.length > 0" class="scenario-recent">
              <span class="info-label">最近训练</span>
              <div v-for="r in currentScenarioStats.recentRecords" :key="r.id" class="scenario-record-item">
                <t-tag size="small" variant="light">{{ r.categoryLabel }}</t-tag>
                <span class="scenario-record-title">{{ r.scenarioTitle }}</span>
                <span class="scenario-record-time">{{ r.createdAt ? r.createdAt.slice(0, 10) : '' }}</span>
              </div>
            </div>
          </div>
          <div v-else class="assessment-empty">暂无训练数据</div>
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

        <t-card title="危险操作" :bordered="true" size="small" class="detail-section danger-zone">
          <div class="danger-row">
            <div>
              <span class="danger-title">清空用户业务数据</span>
              <span class="danger-desc">将删除该用户的所有对话、消息、打卡、观察记录、周报、测评记录、AI画像、孩子资料。用户账号保留。</span>
            </div>
            <t-button theme="danger" size="small" @click="showClearDialog = true">清空数据</t-button>
          </div>
        </t-card>
      </div>
      <t-loading v-else text="加载中..." />
    </t-dialog>

    <!-- Clear Data Confirmation Dialog -->
    <t-dialog
      v-model:visible="showClearDialog"
      header="确认清空用户数据"
      :close-btn="true"
      :confirm-btn="null"
      :cancel-btn="null"
      width="440px"
    >
      <div class="clear-confirm">
        <t-alert theme="error" message="此操作不可恢复！将删除该用户的全部业务数据。" style="margin-bottom: 16px" />
        <p class="clear-confirm-text">请输入 <strong>确认清空</strong> 以继续：</p>
        <t-input
          v-model="clearConfirmText"
          placeholder="确认清空"
          style="margin-top: 8px"
        />
        <div style="display: flex; gap: 8px; justify-content: flex-end; margin-top: 20px">
          <t-button theme="default" @click="cancelClear">取消</t-button>
          <t-button
            theme="danger"
            :disabled="clearConfirmText !== '确认清空'"
            :loading="clearingData"
            @click="executeClear"
          >确认清空</t-button>
        </div>
      </div>
    </t-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import { MessagePlugin } from 'tdesign-vue-next'
import { getWechatUsers, getWechatUserChildren, getUserConversations, getShareConfig, updateShareConfig, clearUserData, markWxReview } from '@/api/user'
import { getUserLatestAssessment, getUserStyles } from '@/api/assessment'
import { getUserScenarioStats } from '@/api/scenario'

const users = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const filterAppSource = ref('')
const filterWxReview = ref('')
const filterUnionid = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)
const shareRewardCount = ref(5)
const shareRewardEditable = ref(false)
const showClearDialog = ref(false)
const clearConfirmText = ref('')
const clearingData = ref(false)

const columns = [
  { colKey: 'avatar', title: '头像', width: 70, cell: 'avatar' },
  { colKey: 'nickName', title: '昵称', width: 120 },
  { colKey: 'appSource', title: '来源', width: 100, align: 'center', cell: 'appSource' },
  { colKey: 'shareCount', title: '分享次数', width: 80, align: 'center' },
  { colKey: 'seedStatus', title: '种子用户', width: 90, align: 'center', cell: 'seedStatus' },
  { colKey: 'wxReviewFlag', title: '疑似审核', width: 90, align: 'center', cell: 'wxReviewFlag' },
  { colKey: 'parentingStyle', title: '育儿风格', width: 110, align: 'center', cell: 'parentingStyle' },
  { colKey: 'status', title: '状态', width: 80, align: 'center', cell: 'status' },
  { colKey: 'createTime', title: '注册时间', width: 170, cell: 'createTime', sorter: true },
  { colKey: 'lastLoginAt', title: '最后登录时间', width: 170, cell: 'lastLoginAt', sorter: true },
  { colKey: 'operation', title: '操作', width: 150, align: 'center', cell: 'operation' }
]

// 育儿风格 code → 友好名 / Tag 配色
const STYLE_LABELS = {
  authoritative: '温暖引路型',
  authoritarian: '规则掌舵型',
  permissive: '自由暖阳型',
  uninvolved: '从容放手型',
  mixed: '灵活切换型'
}
const STYLE_THEMES = {
  authoritative: 'success',
  authoritarian: 'warning',
  permissive: 'primary',
  uninvolved: 'default',
  mixed: 'primary'
}

function styleLabel(code) {
  return STYLE_LABELS[code] || code
}

function styleTheme(code) {
  return STYLE_THEMES[code] || 'default'
}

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
    if (filterAppSource.value) {
      params.appSource = filterAppSource.value
    }
    if (filterWxReview.value) {
      params.wxReviewFlag = filterWxReview.value
    }
    if (filterUnionid.value) {
      params.unionid = filterUnionid.value.trim()
    }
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
      lastLoginAt: u.lastLoginAt || '',
      openid: u.openid,
      appSource: u.appSource || 'family_meeting',
      shareCount: u.shareCount || 0,
      lastShareDate: u.lastShareDate || '',
      parentingStyle: '',
      seedStatus: u.seedStatus || '',
      wxReviewFlag: u.wxReviewFlag || 0
    }))
    totalCount.value = total
    loadUserStyles(users.value.map(u => u.userId))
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

// 批量拉取当页用户的最新育儿风格，merge 到行数据
async function loadUserStyles(userIds) {
  if (!userIds || !userIds.length) return
  try {
    const res = await getUserStyles(userIds)
    const rows = res.data || []
    const map = {}
    rows.forEach(r => { map[r.user_id] = r.primary_style })
    users.value = users.value.map(u => ({ ...u, parentingStyle: map[u.userId] || '' }))
  } catch (e) {
    // 风格列加载失败不影响列表展示
  }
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
const currentAssessment = ref(null)
const currentScenarioStats = ref(null)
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

async function openDetail(row) {
  currentUser.value = row
  currentChildren.value = []
  currentConversations.value = []
  currentAssessment.value = null
  currentScenarioStats.value = null
  detailVisible.value = true

  try {
    const [childrenRes, convosRes, assessRes, scenarioRes] = await Promise.all([
      getWechatUserChildren(row.userId),
      getUserConversations(row.userId, { page: 1, pageSize: 5 }),
      getUserLatestAssessment(row.userId).catch(() => null),
      getUserScenarioStats(row.userId).catch(() => null)
    ])
    currentChildren.value = childrenRes.data || childrenRes || []
    if (convosRes.data && convosRes.data.list) {
      currentConversations.value = convosRes.data.list.map(c => ({
        id: c.id, title: c.title, messageCount: c.messageCount, time: c.updatedAt || c.createTime
      }))
    } else if (Array.isArray(convosRes.data)) {
      currentConversations.value = convosRes.data
    }
    if (assessRes && assessRes.data) {
      currentAssessment.value = assessRes.data
    }
    if (scenarioRes && scenarioRes.data) {
      currentScenarioStats.value = scenarioRes.data
    }
  } catch (e) {
    // 详情数据加载失败不影响基本信息展示
  }
}

function scoresText(scores) {
  if (!scores) return '-'
  return ['authoritative', 'authoritarian', 'permissive', 'uninvolved']
    .map(code => `${STYLE_LABELS[code]} ${scores[code] ?? 0}`)
    .join(' · ')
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

function cancelClear() {
  showClearDialog.value = false
  clearConfirmText.value = ''
}

async function executeClear() {
  if (clearConfirmText.value !== '确认清空' || !currentUser.value) return
  clearingData.value = true
  try {
    await clearUserData(currentUser.value.userId)
    showClearDialog.value = false
    clearConfirmText.value = ''
    MessagePlugin.success('用户业务数据已清空')
  } catch (e) {
    MessagePlugin.error('清空失败，请重试')
  } finally {
    clearingData.value = false
  }
}

async function setWxReview(userId, flag) {
  try {
    await markWxReview(userId, flag)
    MessagePlugin.success(flag ? '已标记为疑似审核用户' : '已取消标记')
    const u = users.value.find(x => x.userId === userId)
    if (u) u.wxReviewFlag = flag ? 1 : 0
    if (currentUser.value && currentUser.value.userId === userId) {
      currentUser.value.wxReviewFlag = flag ? 1 : 0
    }
  } catch (e) {
    MessagePlugin.error('操作失败，请重试')
  }
}

onMounted(() => {
  fetchUsers()
  fetchShareConfig()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.share-config-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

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

.assessment-scores {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px dashed $color-border-light;
}

.assessment-empty {
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.scenario-detail {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.scenario-recent {
  margin-top: 6px;
}

.scenario-record-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 0;
  border-bottom: 1px solid var(--color-border-light);
}

.scenario-record-item:last-child {
  border-bottom: none;
}

.scenario-record-title {
  flex: 1;
  font-size: 13px;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.scenario-record-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
  flex-shrink: 0;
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

/* ── Mobile Responsive ── */
@media (max-width: 768px) {
  .share-config-card :deep(.t-card__body) {
    padding: 14px 16px;
  }

  .share-config-row {
    flex-direction: column;
    align-items: flex-start !important;
    gap: 10px;
  }

  .filter-card :deep(.t-card__body) {
    padding: 12px;
  }

  .filter-card :deep(.t-form-inline) {
    flex-wrap: wrap;
    gap: 8px;
  }

  .filter-card :deep(.t-form__item) {
    margin-right: 0;
  }

  .filter-card :deep(.t-input) {
    width: 100% !important;
    max-width: 240px;
  }

  .info-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  :deep(.t-dialog) {
    width: 95vw !important;
    max-width: 95vw !important;
  }

  :deep(.t-dialog__wrapper) {
    width: 95vw !important;
  }

  .detail-section :deep(.t-card__body) {
    padding: 12px;
  }

  .pagination-wrapper {
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .filter-card :deep(.t-input),
  .filter-card :deep(.t-select) {
    max-width: 100%;
  }

  .share-config-card :deep(.t-card__body) {
    padding: 12px;
  }
}

/* ── Danger Zone ── */
.danger-zone {
  border-color: var(--td-error-color-3) !important;

  :deep(.t-card__header) {
    background: var(--td-error-color-1) !important;
    color: var(--td-error-color-7) !important;
  }
}

.danger-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.danger-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--td-error-color-7);
  display: block;
}

.danger-desc {
  font-size: 12px;
  color: var(--td-text-color-secondary);
  margin-top: 4px;
  display: block;
}

.clear-confirm-text {
  font-size: 14px;
  color: var(--td-text-color-primary);
  margin: 0;
}

@media (max-width: 768px) {
  .danger-row {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
