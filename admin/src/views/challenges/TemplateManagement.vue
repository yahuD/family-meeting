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
          <t-tag :theme="categoryTheme[row.category]" variant="light">
            {{ row.category }}
          </t-tag>
        </template>
        <template #difficulty="{ row }">
          <t-tag :theme="difficultyTheme[row.difficulty]" variant="outline">
            {{ difficultyLabel[row.difficulty] }}
          </t-tag>
        </template>
        <template #ageRange="{ row }">
          {{ row.ageMin }} - {{ row.ageMax }} 岁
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
            <t-form-item label="最小年龄" name="ageMin">
              <t-input-number v-model="formData.ageMin" :min="0" :max="18" placeholder="0" />
            </t-form-item>
          </t-col>

          <t-col :span="4">
            <t-form-item label="最大年龄" name="ageMax">
              <t-input-number v-model="formData.ageMax" :min="0" :max="18" placeholder="18" />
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
import { ref, reactive, computed, nextTick } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'

// Mock data
const mockTemplates = ref([
  { id: 1, title: '每日具体表扬', description: '每天找一件孩子的具体行为进行真诚表扬，而非笼统的"你真棒"', category: '沟通', difficulty: 'easy', ageMin: 3, ageMax: 12, sortOrder: 1, status: 'active' },
  { id: 2, title: '不吼不叫', description: '当孩子引发愤怒时，先暂停10秒深呼吸，再用温和坚定的语气沟通', category: '情绪', difficulty: 'medium', ageMin: 3, ageMax: 18, sortOrder: 2, status: 'active' },
  { id: 3, title: '专注陪伴', description: '每天有15分钟完全放下手机，全身心陪伴孩子做TA想做的事', category: '习惯', difficulty: 'easy', ageMin: 2, ageMax: 18, sortOrder: 3, status: 'active' },
  { id: 4, title: '每日倾听', description: '每天留出10分钟，认真倾听孩子说话，不打断不评判', category: '沟通', difficulty: 'easy', ageMin: 3, ageMax: 18, sortOrder: 4, status: 'active' },
  { id: 5, title: '情绪命名', description: '帮助孩子识别并命名自己的情绪，如"你现在感到很生气对吗"', category: '情绪', difficulty: 'medium', ageMin: 2, ageMax: 10, sortOrder: 5, status: 'active' },
  { id: 6, title: '发现闪光点', description: '每天发现并记录孩子的一个闪光点或进步', category: '习惯', difficulty: 'easy', ageMin: 3, ageMax: 18, sortOrder: 6, status: 'active' },
  { id: 7, title: '共情练习', description: '当孩子情绪低落时，先说"我理解你的感受"再进行引导', category: '沟通', difficulty: 'medium', ageMin: 3, ageMax: 18, sortOrder: 7, status: 'active' },
  { id: 8, title: '睡前感恩', description: '睡前和孩子一起说出今天感恩的3件事', category: '联结', difficulty: 'easy', ageMin: 3, ageMax: 12, sortOrder: 8, status: 'active' }
])

let nextId = 9

// Filters
const filterCategory = ref('')
const filterStatus = ref('all')
const searchKeyword = ref('')
const loading = ref(false)

// Table columns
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

// Computed filtered data
const filteredTemplates = computed(() => {
  let data = mockTemplates.value
  if (filterCategory.value) {
    data = data.filter(item => item.category === filterCategory.value)
  }
  if (filterStatus.value && filterStatus.value !== 'all') {
    data = data.filter(item => item.status === filterStatus.value)
  }
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    data = data.filter(item => item.title.toLowerCase().includes(kw) || item.description.toLowerCase().includes(kw))
  }
  return data
})

function handleFilter() {
  // Computed property handles this reactively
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
  ageMin: 3,
  ageMax: 12,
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
  formData.title = row.title
  formData.description = row.description
  formData.category = row.category
  formData.difficulty = row.difficulty
  formData.ageMin = row.ageMin
  formData.ageMax = row.ageMax
  formData.sortOrder = row.sortOrder
  formData.statusBoolean = row.status === 'active'
  dialogVisible.value = true
}

function resetForm() {
  formData.title = ''
  formData.description = ''
  formData.category = ''
  formData.difficulty = ''
  formData.ageMin = 3
  formData.ageMax = 12
  formData.sortOrder = 0
  formData.statusBoolean = true
  formRef.value?.reset()
}

async function handleSave() {
  const valid = await formRef.value.validate()
  if (!valid) return

  saving.value = true

  try {
    const templateData = {
      title: formData.title,
      description: formData.description,
      category: formData.category,
      difficulty: formData.difficulty,
      ageMin: formData.ageMin,
      ageMax: formData.ageMax,
      sortOrder: formData.sortOrder,
      status: formData.statusBoolean ? 'active' : 'inactive'
    }

    if (isEditing.value) {
      const idx = mockTemplates.value.findIndex(t => t.id === editingId.value)
      if (idx !== -1) {
        mockTemplates.value[idx] = { ...mockTemplates.value[idx], ...templateData }
      }
      MessagePlugin.success('更新成功')
    } else {
      mockTemplates.value.push({ id: nextId++, ...templateData })
      MessagePlugin.success('添加成功')
    }

    dialogVisible.value = false
    resetForm()
  } catch (e) {
    MessagePlugin.error('保存失败')
  } finally {
    saving.value = false
  }
}

function handleStatusChange(row, value) {
  const idx = mockTemplates.value.findIndex(t => t.id === row.id)
  if (idx !== -1) {
    mockTemplates.value[idx].status = value ? 'active' : 'inactive'
    MessagePlugin.success(value ? '已启用' : '已禁用')
  }
}

function handleDelete(row) {
  const idx = mockTemplates.value.findIndex(t => t.id === row.id)
  if (idx !== -1) {
    mockTemplates.value.splice(idx, 1)
    MessagePlugin.success('删除成功')
  }
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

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
</style>
