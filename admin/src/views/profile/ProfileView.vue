<template>
  <div class="profile-page">
    <!-- 用户信息卡片 -->
    <t-card title="基本信息" class="info-card">
      <t-descriptions :column="2" bordered>
        <t-descriptions-item label="用户名称">
          {{ userInfo?.user?.userName || '-' }}
        </t-descriptions-item>
        <t-descriptions-item label="昵称">
          <template v-if="editing">
            <t-input v-model="editForm.nickName" size="small" style="width:200px" />
          </template>
          <template v-else>{{ userInfo?.user?.nickName || '-' }}</template>
        </t-descriptions-item>
        <t-descriptions-item label="手机号码">
          <template v-if="editing">
            <t-input v-model="editForm.phonenumber" size="small" style="width:200px" />
          </template>
          <template v-else>{{ userInfo?.user?.phonenumber || '-' }}</template>
        </t-descriptions-item>
        <t-descriptions-item label="邮箱">
          <template v-if="editing">
            <t-input v-model="editForm.email" size="small" style="width:200px" />
          </template>
          <template v-else>{{ userInfo?.user?.email || '-' }}</template>
        </t-descriptions-item>
        <t-descriptions-item label="角色">
          {{ userInfo?.roleGroup || '-' }}
        </t-descriptions-item>
        <t-descriptions-item label="创建时间">
          {{ userInfo?.user?.createTime || '-' }}
        </t-descriptions-item>
      </t-descriptions>

      <div class="info-actions">
        <template v-if="!editing">
          <t-button theme="primary" variant="outline" @click="startEdit">
            <template #icon><t-icon name="edit" /></template>
            编辑资料
          </t-button>
        </template>
        <template v-else>
          <t-button theme="primary" :loading="saving" @click="saveProfile">
            <template #icon><t-icon name="check" /></template>
            保存
          </t-button>
          <t-button theme="default" variant="outline" @click="cancelEdit" style="margin-left:12px">取消</t-button>
        </template>
      </div>
    </t-card>

    <!-- 修改密码 -->
    <t-card title="修改密码" class="pwd-card">
      <t-form
        ref="pwdFormRef"
        :data="pwdForm"
        :rules="pwdRules"
        label-width="100px"
        @submit="changePassword"
      >
        <t-form-item label="旧密码" name="oldPassword">
          <t-input
            v-model="pwdForm.oldPassword"
            type="password"
            placeholder="请输入旧密码"
            style="width:280px"
          />
        </t-form-item>

        <t-form-item label="新密码" name="newPassword">
          <t-input
            v-model="pwdForm.newPassword"
            type="password"
            placeholder="请输入新密码（至少6位）"
            style="width:280px"
          />
        </t-form-item>

        <t-form-item label="确认密码" name="confirmPassword">
          <t-input
            v-model="pwdForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            style="width:280px"
          />
        </t-form-item>

        <t-form-item>
          <t-button theme="primary" type="submit" :loading="changing">
            修改密码
          </t-button>
        </t-form-item>
      </t-form>
    </t-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getUserInfo, updatePassword } from '@/api/auth'
import { put } from '@/api/request'
import { MessagePlugin } from 'tdesign-vue-next'

const userStore = useUserStore()

const userInfo = ref(null)
const editing = ref(false)
const saving = ref(false)
const changing = ref(false)

const editForm = reactive({
  nickName: '',
  phonenumber: '',
  email: '',
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const pwdFormRef = ref(null)

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (val) => val === pwdForm.newPassword,
      message: '两次输入的密码不一致',
      trigger: 'blur',
    },
  ],
}

async function loadProfile() {
  try {
    const res = await getUserInfo()
    userInfo.value = res.data || res
  } catch (e) {
    MessagePlugin.error('加载个人信息失败')
  }
}

function startEdit() {
  editForm.nickName = userInfo.value?.user?.nickName || ''
  editForm.phonenumber = userInfo.value?.user?.phonenumber || ''
  editForm.email = userInfo.value?.user?.email || ''
  editing.value = true
}

function cancelEdit() {
  editing.value = false
}

async function saveProfile() {
  saving.value = true
  try {
    await put('/system/user/profile', editForm, { baseURL: '' })
    MessagePlugin.success('保存成功')
    editing.value = false
    userStore.getInfo()
    loadProfile()
  } catch (e) {
    MessagePlugin.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function changePassword({ validateResult }) {
  if (validateResult !== true) return

  changing.value = true
  try {
    await updatePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword,
    })
    MessagePlugin.success('密码修改成功，请重新登录')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
    // 延迟退出，让用户看到提示
    setTimeout(() => {
      userStore.logout()
    }, 1500)
  } catch (e) {
    MessagePlugin.error(e.message || '密码修改失败')
  } finally {
    changing.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.profile-page {
  max-width: 800px;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.info-card {
  :deep(.t-descriptions) {
    font-size: 14px;
  }
}

.info-actions {
  margin-top: 20px;
}

.pwd-card {
  :deep(.t-form) {
    margin-top: 8px;
  }
}

/* ── Mobile Responsive ── */
@media (max-width: 768px) {
  .profile-page {
    padding: 16px;
    gap: 16px;
  }

  .info-card :deep(.t-descriptions) {
    font-size: 13px;
  }

  :deep(.t-input) {
    width: 100% !important;
  }
}

@media (max-width: 480px) {
  .profile-page {
    padding: 12px;
    gap: 12px;
  }

  :deep(.t-descriptions) {
    display: block;

    .t-descriptions__item {
      display: flex;
      flex-direction: column;
      gap: 4px;
      padding: 10px 0;
      border-bottom: 1px solid var(--td-border-level-1-color);
    }
  }
}
</style>
