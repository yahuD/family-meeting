<template>
  <div class="page-container table-page">
    <div class="page-header">
      <h2 class="page-header__title">公众号合作</h2>
      <p class="page-header__description">管理育儿公众号号主合作：分配归因码（可指向家晤成长记录 / 父母型格，支持双端）、追踪每号带来的注册与测评、给号主出数据回报</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row" v-if="stats">
      <div class="stat-card">
        <div class="stat-icon stat-icon-purple">
          <t-icon name="usergroup" />
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.totalPartners || 0 }}</span>
          <span class="stat-label">合作号主</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon stat-icon-green">
          <t-icon name="check-circle" />
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.activePartners || 0 }}</span>
          <span class="stat-label">合作中</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon stat-icon-orange">
          <t-icon name="user" />
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.totalRegister || 0 }}</span>
          <span class="stat-label">累计注册</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon stat-icon-rose">
          <t-icon name="edit" />
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.totalAssessed || 0 }}</span>
          <span class="stat-label">累计测评完成</span>
        </div>
      </div>
    </div>

    <!-- 工具条 -->
    <t-card :bordered="false" class="mb-16 filter-card">
      <div class="toolbar">
        <t-radio-group v-model="filterStatus" variant="default-filled" @change="fetchData">
          <t-radio-button value="all">全部</t-radio-button>
          <t-radio-button value="active">合作中</t-radio-button>
          <t-radio-button value="paused">暂停</t-radio-button>
          <t-radio-button value="ended">已结束</t-radio-button>
        </t-radio-group>
        <t-button theme="primary" @click="openCreate">
          <template #icon><t-icon name="add" /></template>
          新增号主
        </t-button>
      </div>
    </t-card>

    <!-- 号主表格 -->
    <t-card :bordered="false">
      <t-table :data="list" :columns="columns" row-key="id" hover :loading="loading" empty="暂无合作号主">
        <template #partnerName="{ row }">
          <div class="partner-name">
            <span>{{ row.partnerName }}</span>
            <span class="remark" v-if="row.remark">{{ row.remark }}</span>
          </div>
        </template>
        <template #codes="{ row }">
          <div class="codes-cell">
            <div class="code-row" v-if="row.sceneCode">
              <span class="code-type">码</span>
              <t-tag theme="warning" variant="light" size="small" :title="`小程序码 scene=${row.sceneCode}（公众号文末放码）`">{{ row.sceneCode }}</t-tag>
              <t-button
                v-for="a in targetAppsOf(row)"
                :key="a"
                theme="default"
                variant="text"
                size="small"
                @click="downloadQrcode(row.sceneCode, a)"
              >
                <template #icon><t-icon name="download" /></template>{{ APP_META[a].short }}码
              </t-button>
              <t-button theme="default" variant="text" size="small" @click="showUsage('scene', row.sceneCode, targetAppsOf(row))">用法</t-button>
            </div>
            <div class="code-row" v-if="row.refCode">
              <span class="code-type">卡</span>
              <t-tag theme="primary" variant="light" size="small" :title="`图文卡片 ref=${row.refCode}（公众号文章内嵌卡片）`">{{ row.refCode }}</t-tag>
              <t-button theme="default" variant="text" size="small" @click="showUsage('ref', row.refCode, targetAppsOf(row))">用法</t-button>
            </div>
            <span v-if="!row.sceneCode && !row.refCode" class="text-muted">—</span>
          </div>
        </template>
        <template #channelType="{ row }">
          <t-tag theme="default" variant="light" size="small">{{ channelTypeLabel(row.channelType) }}</t-tag>
        </template>
        <template #targetApps="{ row }">
          <t-tag
            v-for="a in targetAppsOf(row)"
            :key="a"
            :theme="APP_META[a].color"
            variant="light"
            size="small"
            class="app-tag"
          >{{ APP_META[a].label }}</t-tag>
        </template>
        <template #counts="{ row }">
          <div class="counts-cell counts-cell-col">
            <div class="counts-line">
              <span>注册 <b>{{ row.registerCount || 0 }}</b></span>
              <span>测评 <b>{{ row.assessedCount || 0 }}</b></span>
            </div>
            <div class="counts-split" v-if="row.targetApps === 'both' && row.countsByApp">
              <span>家晤 <b>{{ row.countsByApp.family_meeting?.register || 0 }}</b></span>
              <span>父母 <b>{{ row.countsByApp.parent_type?.register || 0 }}</b></span>
            </div>
          </div>
        </template>
        <template #status="{ row }">
          <t-tag
            :theme="statusTheme(row.status)"
            variant="light"
            size="small"
            style="cursor: pointer"
            @click="toggleStatus(row)"
          >
            {{ statusLabel(row.status) }}
          </t-tag>
        </template>
        <template #action="{ row }">
          <t-button theme="primary" variant="text" size="small" @click="openEdit(row)">编辑</t-button>
        </template>
      </t-table>
    </t-card>

    <!-- 新增号主 Dialog -->
    <t-dialog
      v-model:visible="createVisible"
      header="新增合作号主"
      :confirm-btn="{ content: '创建', loading: creating }"
      :cancel-btn="{ content: '取消' }"
      width="480px"
      @confirm="handleCreate"
    >
      <t-form :data="createForm" label-align="top" @submit="handleCreate">
        <t-form-item label="号主名称（公众号名）" name="partnerName" :rules="[{ required: true, message: '请输入号主名称', type: 'error' }]">
          <t-input v-model="createForm.partnerName" placeholder="如：XX亲子日记" clearable />
        </t-form-item>
        <t-form-item label="合作形态" name="channelType">
          <div class="channel-field">
          <div class="channel-options">
            <div
              class="channel-option"
              :class="{ active: createForm.channelType === 'both' }"
              @click="createForm.channelType = 'both'"
            >
              <t-icon name="usergroup" />
              <span class="channel-title">两者</span>
              <span class="channel-desc">码 + 卡片双通道</span>
            </div>
            <div
              class="channel-option"
              :class="{ active: createForm.channelType === 'scene' }"
              @click="createForm.channelType = 'scene'"
            >
              <t-icon name="qrcode" />
              <span class="channel-title">仅小程序码</span>
              <span class="channel-desc">扫码进首页</span>
            </div>
            <div
              class="channel-option"
              :class="{ active: createForm.channelType === 'ref' }"
              @click="createForm.channelType = 'ref'"
            >
              <t-icon name="browse" />
              <span class="channel-title">仅图文卡片</span>
              <span class="channel-desc">点击直达测评</span>
            </div>
          </div>
          <div class="code-hint">
            <t-icon name="info-circle" />
            <span>创建后自动分配归因码：小程序码 scene=bd_001…，图文卡片 ref=pub_001…；一码两端共用，码图按目标端分别下载</span>
          </div>
          </div>
        </t-form-item>
        <t-form-item label="目标小程序（可多选）" name="targetApps">
          <div class="channel-options app-options">
            <div
              v-for="a in APP_ORDER"
              :key="a"
              class="channel-option"
              :class="{ active: createForm.targetApps.includes(a) }"
              @click="toggleTargetApp(createForm.targetApps, a)"
            >
              <t-icon :name="APP_META[a].icon" />
              <span class="channel-title">{{ APP_META[a].label }}</span>
              <span class="channel-desc">{{ APP_META[a].desc }}</span>
            </div>
          </div>
        </t-form-item>
        <t-form-item label="备注（话题偏好等）" name="remark">
          <t-textarea v-model="createForm.remark" placeholder="如：主打 3-9 岁亲子沟通话题" :autosize="{ minRows: 2, maxRows: 4 }" />
        </t-form-item>
      </t-form>
    </t-dialog>

    <!-- 编辑号主 Dialog -->
    <t-dialog
      v-model:visible="editVisible"
      header="编辑号主"
      :confirm-btn="{ content: '保存', loading: saving }"
      :cancel-btn="{ content: '取消' }"
      width="480px"
      @confirm="handleEdit"
    >
      <t-form :data="editForm" label-align="top" @submit="handleEdit">
        <t-form-item label="号主名称" name="partnerName" :rules="[{ required: true, message: '请输入号主名称', type: 'error' }]">
          <t-input v-model="editForm.partnerName" clearable />
        </t-form-item>
        <t-form-item label="目标小程序（可多选）" name="targetApps">
          <div class="channel-options app-options">
            <div
              v-for="a in APP_ORDER"
              :key="a"
              class="channel-option"
              :class="{ active: editForm.targetApps.includes(a) }"
              @click="toggleTargetApp(editForm.targetApps, a)"
            >
              <t-icon :name="APP_META[a].icon" />
              <span class="channel-title">{{ APP_META[a].label }}</span>
              <span class="channel-desc">{{ APP_META[a].desc }}</span>
            </div>
          </div>
        </t-form-item>
        <t-form-item label="备注" name="remark">
          <t-textarea v-model="editForm.remark" :autosize="{ minRows: 2, maxRows: 4 }" />
        </t-form-item>
        <p class="form-hint">归因码创建后不可修改（用于持续统计），如需更换请新增号主并停用旧的。目标端调整后，码图与卡片路径请按新目标端重新下载/配置。</p>
      </t-form>
    </t-dialog>

    <!-- 归因码使用说明 Dialog -->
    <t-dialog
      v-model:visible="usageVisible"
      :header="usageInfo.type === 'ref' ? '图文卡片使用说明' : '小程序码使用说明'"
      :footer="false"
      width="520px"
    >
      <div class="usage-body">
        <template v-if="usageInfo.type === 'ref'">
          <p class="usage-step"><b>① 插入卡片（无需关联）：</b>号主在公众号图文编辑器工具栏点「小程序」，按下方对应小程序的 AppID 直接插入卡片（微信官方支持图文内插卡片，无需预先关联小程序）。本号主每个目标端各插一张卡，路径分别填写：</p>
          <div v-for="a in usageInfo.apps" :key="a" class="usage-app-section">
            <p class="usage-step"><b>{{ APP_META[a].label }}</b>（AppID <code>{{ APP_META[a].appid }}</code>）
              <t-button theme="default" variant="text" size="small" @click="copyText(APP_META[a].appid)">
                <template #icon><t-icon name="copy" /></template>复制AppID
              </t-button>
            </p>
            <div class="usage-path">
              <code>{{ APP_META[a].page }}?ref={{ usageInfo.code }}</code>
              <t-button theme="primary" variant="text" size="small" @click="copyText(`${APP_META[a].page}?ref=${usageInfo.code}`)">
                <template #icon><t-icon name="copy" /></template>复制路径
              </t-button>
            </div>
            <p class="usage-step">卡片标题建议「{{ APP_META[a].cardTitle }}」</p>
          </div>
          <p class="usage-note">路径中的 <code>?ref={{ usageInfo.code }}</code> 是归因标识，读者点卡片进入小程序后，来源自动记到该号主名下。</p>
        </template>
        <template v-else>
          <p class="usage-step"><b>① 下载码图：</b>点击表格该行对应端的下载按钮，按目标端分别保存 {{ usageInfo.code }} 的小程序码（{{ usageInfo.apps.map(a => APP_META[a].label).join(' / ') }}各一张）</p>
          <p class="usage-step"><b>② 发给号主：</b>请号主把码图放在文章文末或次条</p>
          <p class="usage-step"><b>③ 自动归因：</b>读者扫码进入对应小程序首页，来源自动记到该号主名下：</p>
          <ul class="usage-landing">
            <li v-for="a in usageInfo.apps" :key="a">{{ APP_META[a].label }} → <code>{{ APP_META[a].page }}</code></li>
          </ul>
        </template>
      </div>
    </t-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { getPartnerList, getPartnerStats, createPartner, updatePartner, updatePartnerStatus } from '@/api/partner'

const CHANNEL_TYPE_LABELS = { scene: '仅小程序码', ref: '仅图文卡片', both: '两者' }
const STATUS_LABELS = { active: '合作中', paused: '暂停', ended: '已结束' }
const STATUS_THEMES = { active: 'success', paused: 'warning', ended: 'default' }

/** 目标小程序元数据：码图/卡片路径/AppID 均按端区分 */
const APP_META = {
  parent_type: {
    label: '父母型格', short: '父母', color: 'primary', icon: 'compass',
    desc: '育儿风格探索', appid: 'wxc2208ee33835b8fe', page: 'pages/index/index',
    cardTitle: '测一测你是哪种育儿风格',
  },
  family_meeting: {
    label: '家晤成长记录', short: '家晤', color: 'success', icon: 'chat',
    desc: 'AI 亲子成长陪伴', appid: 'wx55340aa5e9d3729c', page: 'pages/chat/chat',
    cardTitle: 'AI 育儿专家，随时聊聊你的难题',
  },
}
const APP_ORDER = ['parent_type', 'family_meeting']

/** targetApps 存储值（parent_type/family_meeting/both）→ 数组；空/未知按存量语义视为父母型格 */
function targetAppsOf(row) {
  if (row.targetApps === 'both') return ['parent_type', 'family_meeting']
  if (row.targetApps === 'family_meeting') return ['family_meeting']
  return ['parent_type']
}

function toggleTargetApp(arr, app) {
  const i = arr.indexOf(app)
  if (i >= 0) {
    if (arr.length > 1) arr.splice(i, 1)
    else MessagePlugin.warning('至少选择一个目标小程序')
  } else {
    arr.push(app)
  }
}

const columns = [
  { colKey: 'id', title: 'ID', width: 60 },
  { colKey: 'partnerName', title: '号主名称', width: 200, cell: 'partnerName' },
  { colKey: 'codes', title: '归因码', width: 300, cell: 'codes' },
  { colKey: 'channelType', title: '合作形态', width: 110, align: 'center', cell: 'channelType' },
  { colKey: 'targetApps', title: '目标端', width: 160, align: 'center', cell: 'targetApps' },
  { colKey: 'counts', title: '注册 / 测评', width: 150, align: 'center', cell: 'counts' },
  { colKey: 'status', title: '状态', width: 100, align: 'center', cell: 'status' },
  { colKey: 'createdAt', title: '创建时间', width: 170 },
  { colKey: 'action', title: '操作', width: 80, align: 'center', cell: 'action' }
]

const list = ref([])
const stats = ref(null)
const loading = ref(false)
const filterStatus = ref('all')

const createVisible = ref(false)
const creating = ref(false)
const createForm = ref({ partnerName: '', channelType: 'both', targetApps: ['parent_type', 'family_meeting'], remark: '' })

const editVisible = ref(false)
const saving = ref(false)
const editForm = ref({ id: null, partnerName: '', remark: '', targetApps: [] })

function channelTypeLabel(type) {
  return CHANNEL_TYPE_LABELS[type] || type || '—'
}
function statusLabel(status) {
  return STATUS_LABELS[status] || status || '—'
}
function statusTheme(status) {
  return STATUS_THEMES[status] || 'default'
}

async function fetchData() {
  loading.value = true
  try {
    const params = {}
    if (filterStatus.value && filterStatus.value !== 'all') params.status = filterStatus.value
    const [listRes, statsRes] = await Promise.all([getPartnerList(params), getPartnerStats()])
    const data = listRes.data
    list.value = Array.isArray(data) ? data : (data?.list || data?.rows || [])
    stats.value = statsRes.data
  } catch (e) {
    console.warn('获取号主数据失败', e)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  createForm.value = { partnerName: '', channelType: 'both', targetApps: ['parent_type', 'family_meeting'], remark: '' }
  createVisible.value = true
}

async function handleCreate() {
  if (!createForm.value.partnerName?.trim()) {
    MessagePlugin.warning('请输入号主名称')
    return
  }
  if (!createForm.value.targetApps?.length) {
    MessagePlugin.warning('至少选择一个目标小程序')
    return
  }
  creating.value = true
  try {
    await createPartner({ ...createForm.value })
    MessagePlugin.success('号主已创建，归因码已自动分配')
    createVisible.value = false
    fetchData()
  } catch (e) {
    MessagePlugin.error(e?.message || '创建失败')
  } finally {
    creating.value = false
  }
}

function openEdit(row) {
  editForm.value = { id: row.id, partnerName: row.partnerName, remark: row.remark || '', targetApps: [...targetAppsOf(row)] }
  editVisible.value = true
}

async function handleEdit() {
  if (!editForm.value.partnerName?.trim()) {
    MessagePlugin.warning('请输入号主名称')
    return
  }
  if (!editForm.value.targetApps?.length) {
    MessagePlugin.warning('至少选择一个目标小程序')
    return
  }
  saving.value = true
  try {
    await updatePartner(editForm.value.id, {
      partnerName: editForm.value.partnerName,
      remark: editForm.value.remark,
      targetApps: editForm.value.targetApps,
    })
    MessagePlugin.success('已保存')
    editVisible.value = false
    fetchData()
  } catch (e) {
    MessagePlugin.error(e?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

const usageVisible = ref(false)
const usageInfo = ref({ type: '', code: '', apps: ['parent_type'] })

function showUsage(type, code, apps) {
  usageInfo.value = { type, code, apps: apps?.length ? apps : ['parent_type'] }
  usageVisible.value = true
}

function copyText(text) {
  try {
    navigator.clipboard.writeText(text)
    MessagePlugin.success('已复制')
  } catch (e) {
    const ta = document.createElement('textarea')
    ta.value = text
    document.body.appendChild(ta)
    ta.select()
    document.execCommand('copy')
    document.body.removeChild(ta)
    MessagePlugin.success('已复制')
  }
}

async function toggleStatus(row) {
  const next = row.status === 'active' ? 'paused' : 'active'
  try {
    await updatePartnerStatus(row.id, next)
    MessagePlugin.success(next === 'active' ? '已启用' : '已暂停')
    fetchData()
  } catch (e) {
    MessagePlugin.error(e?.message || '操作失败')
  }
}

/** app: parent_type / family_meeting — 同一 scene 两端各一张码图 */
async function downloadQrcode(sceneCode, app) {
  const meta = APP_META[app] || APP_META.parent_type
  try {
    const res = await fetch(`/api/v1/assessments/poster-qrcode?scene=${encodeURIComponent(sceneCode)}&app=${app}`)
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    const blob = await res.blob()
    const a = document.createElement('a')
    a.href = URL.createObjectURL(blob)
    a.download = `${sceneCode}-${meta.label}.png`
    a.click()
    URL.revokeObjectURL(a.href)
    MessagePlugin.success(`「${meta.label}」专属小程序码已下载，可发给号主嵌入文章`)
  } catch (e) {
    console.warn('下载小程序码失败', e)
    MessagePlugin.error('下载失败，请确认该端已是此号主的目标小程序')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}
.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px;
  background: var(--color-bg-white);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  transition: all 0.2s ease;
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.06);
  border-color: color-mix(in srgb, var(--brand-primary) 40%, transparent);
}
.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  flex-shrink: 0;
}
.stat-icon-purple { background: linear-gradient(135deg, #7C3AED, #A78BFA); }
.stat-icon-green { background: linear-gradient(135deg, #2BA471, #52C795); }
.stat-icon-orange { background: linear-gradient(135deg, #E37318, #F29D5C); }
.stat-icon-rose { background: linear-gradient(135deg, #E84A7A, #F28BA8); }
.stat-body {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1.1;
}
.stat-label {
  font-size: 13px;
  color: var(--color-text-secondary);
}
.partner-name {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.remark {
  font-size: 12px;
  color: var(--color-text-tertiary);
  max-width: 180px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.codes-cell {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.code-row {
  display: flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
}
.code-type {
  font-size: 12px;
  line-height: 1.4;
  color: var(--color-text-tertiary);
  border: 1px solid var(--color-border);
  border-radius: 4px;
  padding: 0 5px;
  flex-shrink: 0;
}
.counts-cell {
  display: flex;
  gap: 12px;
  justify-content: center;
}
.counts-cell-col {
  flex-direction: column;
  gap: 4px;
}
.counts-line,
.counts-split {
  display: flex;
  gap: 12px;
  justify-content: center;
}
.counts-split {
  font-size: 12px;
  color: var(--color-text-secondary);
}
.counts-cell b {
  color: var(--color-text-primary);
}
.usage-app-section {
  border-left: 3px solid var(--brand-primary-100, #ffd9c2);
  padding-left: 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.usage-landing {
  margin: 0;
  padding-left: 20px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.usage-landing code {
  font-family: 'JetBrains Mono', 'Consolas', monospace;
  color: var(--brand-primary);
}
.text-muted {
  color: var(--color-text-tertiary);
}
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.form-hint {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-top: 8px;
}
.code-hint {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--color-text-secondary);
  background: var(--color-bg);
  border: 1px dashed var(--color-border);
  border-radius: 8px;
  padding: 8px 10px;
  margin-top: 12px;
  width: 100%;
  box-sizing: border-box;

  .t-icon {
    margin-top: 2px;
    color: var(--brand-primary);
    flex-shrink: 0;
  }
}
.channel-field {
  display: flex;
  flex-direction: column;
  width: 100%;
}
.mb-16 {
  margin-bottom: 16px;
}
.channel-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  width: 100%;
}
.app-options {
  grid-template-columns: repeat(2, 1fr);
}
.app-tag {
  margin: 0 4px 2px 0;
}
.channel-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 16px 8px 14px;
  border: 1.5px solid var(--color-border);
  border-radius: 12px;
  cursor: pointer;
  text-align: center;
  background: var(--color-bg);
  transition: all 0.2s ease;
  user-select: none;

  .t-icon {
    font-size: 26px;
    color: var(--color-text-secondary);
    transition: color 0.2s ease;
  }

  &:hover {
    border-color: var(--brand-primary);
    background: var(--color-bg-white);
  }

  &.active {
    border-color: var(--brand-primary);
    background: var(--brand-primary-light);
    box-shadow: 0 0 0 3px color-mix(in srgb, var(--brand-primary) 12%, transparent);

    .t-icon {
      color: var(--brand-primary);
    }

    .channel-title {
      color: var(--brand-primary);
    }
  }
}
.channel-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-top: 4px;
  transition: color 0.2s ease;
}
.channel-desc {
  font-size: 12px;
  color: var(--color-text-tertiary);
}
.usage-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
  font-size: 13px;
  color: var(--color-text-primary);
  line-height: 1.6;
}
.usage-step {
  margin: 0;
}
.usage-step b {
  font-weight: 600;
}
.usage-path {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  background: var(--color-bg);
  border: 1px dashed var(--color-border);
  border-radius: 8px;
  padding: 8px 12px;
  margin: 4px 0;
}
.usage-path code,
.usage-note code {
  font-family: 'JetBrains Mono', 'Consolas', monospace;
  color: var(--brand-primary);
}
.usage-note {
  margin: 0;
  font-size: 12px;
  color: var(--color-text-tertiary);
  background: var(--brand-primary-light);
  border-radius: 8px;
  padding: 8px 10px;
}
</style>
