<template>
  <view class="child-profile-page">
    <scroll-view class="cp-content" scroll-y>
      <!-- Info tip -->
      <view class="info-tip">
        💡 设置孩子的年龄后，系统会根据该年龄段的发展特点给出更精准的建议。聊天时可以随时切换当前在聊的孩子。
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
        icon-name="user-doodle"
        icon-color="#E8815A"
        title="还未添加孩子信息"
        description="添加孩子后，系统将根据孩子年龄提供更精准的沟通建议"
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

<style lang="scss" scoped>
.child-profile-page {
  height: 100vh;
  background: $fm-paper;
}

.cp-content {
  height: 100%;
  padding: 32rpx;
}

.info-tip {
  font-size: 24rpx;
  color: $fm-ink-soft;
  line-height: 1.6;
  margin-bottom: 32rpx;
  padding: 20rpx 24rpx;
  background: $fm-kraft-soft;
  border: 1.5rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-input);
}

.menu-section {
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
  overflow: hidden;
}

.child-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-bottom: 1.5rpx dashed rgba(196, 168, 130, 0.3);
}

.child-row:last-child { border-bottom: none; }

.child-info {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.child-avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: var(--fm-radius-avatar);
  background: $fm-peach-soft;
  border: 2rpx dashed $fm-peach;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  transform: var(--fm-tilt-left);
  box-shadow: var(--fm-shadow-xs);
}

.child-details {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.child-name {
  font-size: 30rpx;
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
}

.child-age {
  font-size: 22rpx;
  color: $fm-peach;
  background: $fm-peach-soft;
  padding: 2rpx 12rpx;
  border-radius: var(--fm-radius-badge);
  border: 1.5rpx dashed $fm-peach;
  font-weight: 600;
  display: inline-block;
  width: fit-content;
}

.child-edit-btn {
  font-size: 24rpx;
  color: $fm-peach;
  background: transparent;
  border: 1.5rpx dashed $fm-peach;
  border-radius: var(--fm-radius-badge);
  padding: 6rpx 16rpx;
  line-height: 1.4;

  &::after { border: none; }
  &:active { background: $fm-peach-soft; }
}

.add-child-btn {
  padding: 32rpx;
  border-top: 2rpx dashed $fm-kraft-border;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  color: $fm-peach;
  font-size: 28rpx;
  font-weight: 600;
  background: $fm-peach-soft;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &:active { background: rgba(232, 129, 90, 0.15); }
}

.add-icon {
  font-size: 40rpx;
  font-weight: 300;
}

/* Modal */
.modal-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: var(--fm-overlay);
  z-index: 100;
  display: none;
  align-items: center;
  justify-content: center;
}

.modal-overlay.show { display: flex; }

.modal-content {
  background: $fm-card;
  border: var(--fm-border);
  border-radius: var(--fm-radius-hero);
  padding: 48rpx 40rpx;
  width: 620rpx;
  max-height: 80vh;
  overflow-y: auto;
  box-shadow: var(--fm-shadow-hero);
}

.modal-title {
  font-size: 34rpx;
  font-weight: 700;
  color: $fm-ink;
  text-align: center;
  display: block;
  margin-bottom: 40rpx;
  letter-spacing: var(--fm-tracking-tight);
}

.form-group {
  margin-bottom: 32rpx;
}

.form-label {
  font-size: 26rpx;
  font-weight: 600;
  color: $fm-ink-soft;
  display: block;
  margin-bottom: 16rpx;
}

.form-input {
  width: 100%;
  height: 80rpx;
  border: 2rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-input);
  padding: 0 24rpx;
  font-size: 28rpx;
  background: $fm-paper;
  box-sizing: border-box;

  &:focus {
    border-color: $fm-peach;
    background: $fm-peach-soft;
  }
}

.avatar-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.avatar-option {
  width: 80rpx;
  height: 80rpx;
  border-radius: var(--fm-radius-avatar);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  border: 2rpx dashed $fm-kraft-border;
  background: $fm-card;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &.selected {
    border-color: $fm-peach;
    border-style: solid;
    background: $fm-peach-soft;
    transform: scale(1.08);
  }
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
  border: 2rpx dashed $fm-kraft-border;
  background: $fm-card;
  font-size: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  color: $fm-ink;
  line-height: 1;

  &::after { border: none; }
  &:active { background: $fm-peach-soft; border-color: $fm-peach; }
  &:disabled { opacity: 0.3; }
}

.age-value {
  font-size: 40rpx;
  font-weight: 700;
  color: $fm-peach;
  min-width: 100rpx;
  text-align: center;
}

.gender-buttons {
  display: flex;
  gap: 20rpx;
}

.gender-btn {
  flex: 1;
  padding: 20rpx;
  border-radius: var(--fm-radius-btn);
  border: 2rpx dashed $fm-kraft-border;
  background: $fm-card;
  font-size: 28rpx;
  color: $fm-ink-soft;
  text-align: center;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &.selected {
    border-color: $fm-peach;
    border-style: solid;
    background: $fm-peach-soft;
    color: $fm-peach-deep;
    font-weight: 600;
  }
}

.modal-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 16rpx;
}

.action-btn {
  flex: 1;
  padding: 22rpx;
  border-radius: var(--fm-radius-btn);
  font-size: 28rpx;
  font-weight: 600;
  border: none;
  text-align: center;
  letter-spacing: var(--fm-tracking-wide);

  &::after { border: none; }

  &.primary {
    background: $fm-peach;
    color: #FFFFFF;
    box-shadow: var(--fm-shadow-btn);
    &:active { background: $fm-peach-deep; transform: translate(1rpx, 2rpx); }
  }

  &.primary:disabled {
    background: $fm-kraft-border;
    opacity: 0.6;
    box-shadow: none;
  }

  &.danger {
    background: $fm-card;
    color: $fm-danger;
    border: 2rpx dashed $fm-danger;
    &:active { background: $fm-danger-soft; }
  }
}
</style>
