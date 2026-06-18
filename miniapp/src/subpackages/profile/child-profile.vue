<template>
  <view class="child-profile-page">
    <scroll-view class="cp-content" scroll-y>
      <!-- Info tip -->
      <view class="info-tip">
        💡 设置孩子的年龄后，AI 会根据该年龄段的发展特点给出更精准的建议。聊天时可以随时切换当前在聊的孩子。
      </view>

      <!-- Child list -->
      <view class="menu-section">
        <view
          v-for="child in userStore.children"
          :key="child.id"
          class="child-row"
        >
          <view class="child-info">
            <view class="child-avatar">
              <text>{{ child.avatar || (child.gender === 'girl' ? '👧' : '👦') }}</text>
            </view>
            <view class="child-details">
              <text class="child-name">{{ child.name }}</text>
              <text class="child-age">{{ child.gender === 'girl' ? '女' : '男' }} · {{ child.age }} 岁</text>
            </view>
          </view>
          <button class="child-edit-btn" @click="openEditModal(child)" hover-class="none">
            编辑 ›
          </button>
        </view>

        <!-- Add child button -->
        <view class="add-child-btn" @click="openAddModal">
          <text class="add-icon">+</text>
          <text>添加孩子</text>
        </view>
      </view>

      <!-- Empty state -->
      <empty-state
        v-if="userStore.children.length === 0"
        icon="👶"
        title="还未添加孩子信息"
        description="添加孩子后，AI 将根据孩子年龄\n提供更精准的沟通建议"
      />
    </scroll-view>

    <!-- Child form modal -->
    <view class="modal-overlay" :class="{ show: showModal }" @click="closeModal">
      <view class="modal-content" @click.stop>
        <text class="modal-title">{{ isEditing ? '编辑孩子信息' : '添加孩子' }}</text>

        <!-- Avatar picker -->
        <view class="form-group">
          <text class="form-label">头像</text>
          <view class="avatar-picker">
            <view
              v-for="avatar in avatarOptions"
              :key="avatar"
              class="avatar-option"
              :class="{ selected: form.avatar === avatar }"
              @click="form.avatar = avatar"
            >
              <text>{{ avatar }}</text>
            </view>
          </view>
        </view>

        <!-- Name input -->
        <view class="form-group">
          <text class="form-label">名字</text>
          <input
            class="form-input"
            v-model="form.name"
            type="text"
            placeholder="请输入孩子名字"
            maxlength="10"
          />
        </view>

        <!-- Age stepper -->
        <view class="form-group">
          <text class="form-label">年龄</text>
          <view class="age-stepper">
            <button
              class="stepper-btn"
              :disabled="form.age <= 0"
              @click="adjustAge(-1)"
              hover-class="none"
            >
              −
            </button>
            <text class="age-value">{{ form.age }} 岁</text>
            <button
              class="stepper-btn"
              :disabled="form.age >= 18"
              @click="adjustAge(1)"
              hover-class="none"
            >
              +
            </button>
          </view>
        </view>

        <!-- Gender -->
        <view class="form-group">
          <text class="form-label">性别</text>
          <view class="gender-buttons">
            <button
              class="gender-btn"
              :class="{ selected: form.gender === 'boy' }"
              @click="form.gender = 'boy'"
              hover-class="none"
            >
              👦 男孩
            </button>
            <button
              class="gender-btn"
              :class="{ selected: form.gender === 'girl' }"
              @click="form.gender = 'girl'"
              hover-class="none"
            >
              👧 女孩
            </button>
          </view>
        </view>

        <!-- Actions -->
        <view class="modal-actions">
          <button
            v-if="isEditing"
            class="action-btn danger"
            @click="onDelete"
            hover-class="none"
          >
            删除
          </button>
          <button
            class="action-btn primary"
            :disabled="!form.name.trim()"
            @click="onSave"
            hover-class="none"
          >
            保存
          </button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import EmptyState from '@/components/empty-state/empty-state.vue'

const userStore = useUserStore()

const showModal = ref(false)
const isEditing = ref(false)
const editingId = ref(null)

const avatarOptions = ['👦', '👧', '🧒', '👶', '👲', '🧑', '👼', '🎒']

const form = reactive({
  avatar: '👦',
  name: '',
  age: 7,
  gender: 'boy'
})

onMounted(() => {
  uni.setNavigationBarTitle({ title: '孩子信息' })
  if (!userStore.isInitialized) {
    userStore.restoreFromStorage()
  }
})

function resetForm() {
  form.avatar = '👦'
  form.name = ''
  form.age = 7
  form.gender = 'boy'
}

function openAddModal() {
  isEditing.value = false
  editingId.value = null
  resetForm()
  showModal.value = true
}

function openEditModal(child) {
  isEditing.value = true
  editingId.value = child.id
  form.avatar = child.avatar || (child.gender === 'girl' ? '👧' : '👦')
  form.name = child.name
  form.age = child.age
  form.gender = child.gender
  showModal.value = true
}

function closeModal() {
  showModal.value = false
}

function adjustAge(delta) {
  const newAge = form.age + delta
  if (newAge >= 0 && newAge <= 18) {
    form.age = newAge
  }
}

async function onSave() {
  if (!form.name.trim()) return

  const data = {
    name: form.name.trim(),
    age: form.age,
    gender: form.gender,
    avatar: form.avatar
  }

  if (isEditing.value) {
    const ok = await userStore.updateChild(editingId.value, data)
    if (ok) uni.showToast({ title: '信息已更新', icon: 'success' })
  } else {
    const child = await userStore.addChild(data)
    if (child) uni.showToast({ title: '已添加', icon: 'success' })
  }

  closeModal()
}

async function onDelete() {
  uni.showModal({
    title: '确认删除',
    content: `确定要删除"${form.name}"的信息吗？`,
    success: async (res) => {
      if (res.confirm) {
        const ok = await userStore.deleteChild(editingId.value)
        if (ok) uni.showToast({ title: '已删除', icon: 'success' })
        closeModal()
      }
    }
  })
}
</script>

<style scoped>
.child-profile-page {
  height: 100vh;
  background: var(--bg);
}

.cp-content {
  height: 100%;
  padding: 32rpx;
}

.info-tip {
  font-size: 26rpx;
  color: var(--text-tertiary);
  line-height: 1.6;
  margin-bottom: 32rpx;
}

.menu-section {
  background: #FFFFFF;
  border-radius: 32rpx;
  box-shadow: var(--shadow-card);
  overflow: hidden;
}

.child-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 40rpx;
  border-bottom: 1px solid var(--border);
}

.child-row:last-child {
  border-bottom: none;
}

.child-info {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.child-avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: var(--color-primary-light);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
}

.child-details {
  display: flex;
  flex-direction: column;
}

.child-name {
  font-size: 30rpx;
  font-weight: 600;
  color: var(--text-primary);
}

.child-age {
  font-size: 24rpx;
  color: var(--text-tertiary);
}

.child-edit-btn {
  font-size: 26rpx;
  color: var(--color-primary);
  background: none;
  border: none;
  padding: 8rpx 16rpx;
}

.add-child-btn {
  padding: 32rpx;
  border: 4rpx dashed var(--border);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  color: var(--text-tertiary);
  font-size: 28rpx;
}

.add-child-btn:active {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.add-icon {
  font-size: 40rpx;
  font-weight: 300;
}

/* Modal */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 100;
  display: none;
  align-items: center;
  justify-content: center;
}

.modal-overlay.show {
  display: flex;
}

.modal-content {
  background: #FFFFFF;
  border-radius: 32rpx;
  padding: 48rpx 40rpx;
  width: 620rpx;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-title {
  font-size: 34rpx;
  font-weight: 700;
  color: var(--text-primary);
  text-align: center;
  display: block;
  margin-bottom: 40rpx;
}

.form-group {
  margin-bottom: 32rpx;
}

.form-label {
  font-size: 28rpx;
  font-weight: 600;
  color: var(--text-primary);
  display: block;
  margin-bottom: 16rpx;
}

.form-input {
  width: 100%;
  height: 80rpx;
  border: 1px solid var(--border);
  border-radius: 16rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  background: var(--bg);
  box-sizing: border-box;
}

.avatar-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.avatar-option {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  border: 4rpx solid transparent;
  background: var(--bg);
}

.avatar-option.selected {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.age-stepper {
  display: flex;
  align-items: center;
  gap: 32rpx;
  justify-content: center;
}

.stepper-btn {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  border: 2rpx solid var(--border);
  background: #FFFFFF;
  font-size: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  color: var(--text-primary);
  line-height: 1;
}

.stepper-btn:disabled {
  opacity: 0.3;
}

.age-value {
  font-size: 40rpx;
  font-weight: 700;
  color: var(--color-primary);
  min-width: 100rpx;
  text-align: center;
}

.gender-buttons {
  display: flex;
  gap: 24rpx;
}

.gender-btn {
  flex: 1;
  padding: 24rpx;
  border-radius: 24rpx;
  border: 4rpx solid var(--border);
  background: #FFFFFF;
  font-size: 28rpx;
  color: var(--text-secondary);
  text-align: center;
}

.gender-btn.selected {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
  color: var(--color-primary-dark);
  font-weight: 600;
}

.modal-actions {
  display: flex;
  gap: 20rpx;
  margin-top: 16rpx;
}

.action-btn {
  flex: 1;
  padding: 24rpx;
  border-radius: 24rpx;
  font-size: 30rpx;
  font-weight: 600;
  border: none;
  text-align: center;
}

.action-btn.primary {
  background: var(--color-primary);
  color: #FFFFFF;
}

.action-btn.primary:disabled {
  background: #CCC;
}

.action-btn.danger {
  background: #FFFFFF;
  color: var(--danger);
  border: 2rpx solid var(--danger);
}
</style>
