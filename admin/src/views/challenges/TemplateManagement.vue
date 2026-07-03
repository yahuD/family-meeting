<template>
  <div class="page-container table-page">
    <div class="page-header flex-between">
      <div>
        <h2 class="page-header__title">挑战模板管理</h2>
        <p class="page-header__description">管理亲子挑战模板，配置分类、难度和年龄范围</p>
      </div>
      <t-button theme="primary" class="brand-btn" @click="openAddDialog">
        <template #icon><t-icon name="add" /></template>
        添加模板
      </t-button>
    </div>

    <!-- Filter Bar -->
    <t-card :bordered="false" class="mb-16">
      <t-form layout="inline" label-width="0">
        <t-form-item>
          <t-select
            v-model="filterCategory"
            placeholder="选择分类"
            clearable
            style="width: 180px"
            @change="handleFilter"
          >
            <t-option value="" label="全部分类" />
            <t-option value="沟通" label="沟通" />
            <t-option value="情绪" label="情绪" />
            <t-option value="习惯" label="习惯" />
            <t-option value="联结" label="联结" />
          </t-select>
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
            <t-option value="active" label="启用" />
            <t-option value="inactive" label="禁用" />
          </t-select>
        </t-form-item>
        <t-form-item>
          <t-input
            v-model="searchKeyword"
            placeholder="搜索标题..."
            clearable
            style="width: 200px"
            @change="handleFilter"
          >
            <template #prefix-icon><t-icon name="search" /></template>
          </t-input>
        </t-form-item>
        <t-form-item>
          <t-button theme="default" @click="fetchTemplates">
            <template #icon><t-icon name="refresh" /></template>
            刷新
          </t-button>
        </t-form-item>
      </t-form>
    </t-card>

    <!-- Table -->
    <t-card :bordered="false">
      <t-table
        :data="filteredTemplates"
        :columns="columns"
        row-key="id"
        hover
        :loading="loading"
        :empty="'暂无挑战模板数据'"
      >
        <template #category="{ row }">
          <t-tag :theme="categoryTheme[row.category] || 'default'" variant="light">
            {{ row.category }}
          </t-tag>
        </template>
        <template #difficulty="{ row }">
          <t-tag :theme="difficultyTheme[row.difficulty]" variant="outline">
            {{ difficultyLabel[row.difficulty] || row.difficulty }}
          </t-tag>
        </template>
        <template #ageRange="{ row }">
          {{ row.ageRangeMin || 0 }} - {{ row.ageRangeMax || 18 }} 岁
        </template>
        <template #status="{ row }">
          <t-switch
            :value="row.status === 'active'"
            size="small"
            @change="(val) => handleStatusChange(row, val)"
          />
        </template>
        <template #operation="{ row }">
          <t-space>
            <t-link theme="primary" @click="openEditDialog(row)">编辑</t-link>
            <t-popconfirm
              content="确认删除该模板？"
              @confirm="handleDelete(row)"
            >
              <t-link theme="danger">删除</t-link>
            </t-popconfirm>
          </t-space>
        </template>
      </t-table>
    </t-card>

    <!-- Add/Edit Dialog -->
    <t-dialog
      v-model:visible="dialogVisible"
      :header="isEditing ? '编辑挑战模板' : '添加挑战模板'"
      width="560px"
      :confirm-btn="{ content: '保存', theme: 'primary', loading: saving }"
      :cancel-btn="{ content: '取消' }"
      @confirm="handleSave"
      @close="resetForm"
    >
      <t-form
        ref="formRef"
        :data="formData"
        :rules="formRules"
        label-align="top"
      >
        <t-form-item label="标题" name="title">
          <t-input v-model="formData.title" placeholder="请输入挑战标题" />
        </t-form-item>

        <t-form-item label="描述" name="description">
          <t-textarea
            v-model="formData.description"
            placeholder="请输入挑战描述"
            :maxlength="500"
            :autosize="{ minRows: 3, maxRows: 5 }"
          />
        </t-form-item>

        <t-row :gutter="16">
          <t-col :span="6">
            <t-form-item label="分类" name="category">
              <t-select v-model="formData.category" placeholder="选择分类">
                <t-option value="沟通" label="沟通" />
                <t-option value="情绪" label="情绪" />
                <t-option value="习惯" label="习惯" />
                <t-option value="联结" label="联结" />
              </t-select>
            </t-form-item>
          </t-col>

          <t-col :span="6">
            <t-form-item label="难度" name="difficulty">
              <t-select v-model="formData.difficulty" placeholder="选择难度">
                <t-option value="easy" label="简单" />
                <t-option value="medium" label="中等" />
                <t-option value="hard" label="困难" />
              </t-select>
            </t-form-item>
          </t-col>
        </t-row>

        <t-row :gutter="16">
          <t-col :span="4">
            <t-form-item label="最小年龄" name="ageRangeMin">
              <t-input-number v-model="formData.ageRangeMin" :min="0" :max="18" placeholder="0" />
            </t-form-item>
          </t-col>

          <t-col :span="4">
            <t-form-item label="最大年龄" name="ageRangeMax">
              <t-input-number v-model="formData.ageRangeMax" :min="0" :max="18" placeholder="18" />
            </t-form-item>
          </t-col>

          <t-col :span="4">
            <t-form-item label="排序" name="sortOrder">
              <t-input-number v-model="formData.sortOrder" :min="0" placeholder="0" />
            </t-form-item>
          </t-col>
        </t-row>

        <t-form-item label="状态" name="status">
          <t-switch v-model="formData.statusBoolean">
            <template #label="{ value }">{{ value ? '启用' : '禁用' }}</template>
          </t-switch>
        </t-form-item>
      </t-form>
    </t-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { getTemplates, createTemplate, updateTemplate, deleteTemplate, toggleTemplateStatus } from '@/api/challenge'

const templates = ref([])
const loading = ref(false)
const filterCategory = ref('')
const filterStatus = ref('all')
const searchKeyword = ref('')

const columns = [
  { colKey: 'title', title: '标题', ellipsis: true, width: 180 },
  { colKey: 'category', title: '分类', width: 80, align: 'center', cell: 'category' },
  { colKey: 'difficulty', title: '难度', width: 80, align: 'center', cell: 'difficulty' },
  { colKey: 'ageRange', title: '年龄范围', width: 110, align: 'center', cell: 'ageRange' },
  { colKey: 'sortOrder', title: '排序', width: 60, align: 'center' },
  { colKey: 'status', title: '状态', width: 80, align: 'center', cell: 'status' },
  { colKey: 'operation', title: '操作', width: 140, align: 'center', cell: 'operation' }
]

const categoryTheme = { '沟通': 'primary', '情绪': 'warning', '习惯': 'success', '联结': 'danger' }
const difficultyTheme = { easy: 'success', medium: 'warning', hard: 'danger' }
const difficultyLabel = { easy: '简单', medium: '中等', hard: '困难' }

const filteredTemplates = computed(() => {
  let data = templates.value
  if (filterCategory.value) {
    data = data.filter(item => item.category === filterCategory.value)
  }
  if (filterStatus.value && filterStatus.value !== 'all') {
    data = data.filter(item => item.status === filterStatus.value)
  }
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    data = data.filter(item =>
      (item.title || '').toLowerCase().includes(kw) ||
      (item.description || '').toLowerCase().includes(kw)
    )
  }
  return data
})

function handleFilter() {}

async function fetchTemplates() {
  loading.value = true
  try {
    const res = await getTemplates()
    if (Array.isArray(res.data)) {
      templates.value = res.data
    } else if (Array.isArray(res)) {
      templates.value = res
    }
  } catch (e) {
    console.error('获取模板列表失败:', e)
    MessagePlugin.error('获取模板列表失败')
  } finally {
    loading.value = false
  }
}

// Dialog
const dialogVisible = ref(false)
const isEditing = ref(false)
const saving = ref(false)
const editingId = ref(null)
const formRef = ref(null)

const formData = reactive({
  title: '',
  description: '',
  category: '',
  difficulty: '',
  ageRangeMin: 3,
  ageRangeMax: 12,
  sortOrder: 0,
  statusBoolean: true
})

const formRules = {
  title: [{ required: true, message: '请输入挑战标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入挑战描述', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }]
}

function openAddDialog() {
  isEditing.value = false
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEditing.value = true
  editingId.value = row.id
  formData.title = row.title || ''
  formData.description = row.description || ''
  formData.category = row.category || ''
  formData.difficulty = row.difficulty || ''
  formData.ageRangeMin = row.ageRangeMin || 3
  formData.ageRangeMax = row.ageRangeMax || 12
  formData.sortOrder = row.sortOrder || 0
  formData.statusBoolean = row.status === 'active'
  dialogVisible.value = true
}

function resetForm() {
  Object.assign(formData, {
    title: '',
    description: '',
    category: '',
    difficulty: '',
    ageRangeMin: 3,
    ageRangeMax: 12,
    sortOrder: 0,
    statusBoolean: true
  })
  formRef.value?.reset()
}

async function handleSave() {
  const valid = await formRef.value.validate()
  if (!valid) return

  saving.value = true
  const payload = {
    title: formData.title,
    description: formData.description,
    category: formData.category,
    difficulty: formData.difficulty,
    ageRangeMin: formData.ageRangeMin,
    ageRangeMax: formData.ageRangeMax,
    sortOrder: formData.sortOrder,
    status: formData.statusBoolean ? 'active' : 'inactive'
  }

  try {
    if (isEditing.value) {
      await updateTemplate(editingId.value, payload)
      MessagePlugin.success('更新成功')
    } else {
      await createTemplate(payload)
      MessagePlugin.success('添加成功')
    }
    dialogVisible.value = false
    resetForm()
    fetchTemplates()
  } catch (e) {
    MessagePlugin.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function handleStatusChange(row) {
  try {
    await toggleTemplateStatus(row.id)
    MessagePlugin.success(row.status === 'active' ? '已禁用' : '已启用')
    fetchTemplates()
  } catch (e) {
    MessagePlugin.error(e.message || '操作失败')
  }
}

async function handleDelete(row) {
  try {
    await deleteTemplate(row.id)
    MessagePlugin.success('删除成功')
    fetchTemplates()
  } catch (e) {
    MessagePlugin.error(e.message || '删除失败')
  }
}

onMounted(() => {
  fetchTemplates()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.mb-16 {
  :deep(.t-card) {
    border-radius: $radius-lg;
    border: 1px solid $color-border-light;
  }
}

:deep(.t-table) {
  border-radius: $radius-lg;
}

/* ── Mobile Responsive ── */
@media (max-width: 768px) {
  :deep(.t-dialog) {
    width: 95% !important;
    max-width: 95vw !important;
  }
}
</style>
