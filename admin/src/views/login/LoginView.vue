<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <span class="login-logo">🧸</span>
        <h1 class="login-title">家晤管理后台</h1>
        <p class="login-desc">AI 亲子沟通教练</p>
      </div>

      <t-form
        ref="formRef"
        :data="loginForm"
        :rules="rules"
        label-align="top"
        @submit="handleLogin"
      >
        <t-form-item label="用户名" name="username">
          <t-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            size="large"
            clearable
          >
            <template #prefix-icon>
              <t-icon name="user" />
            </template>
          </t-input>
        </t-form-item>

        <t-form-item label="密码" name="password">
          <t-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            clearable
            @keyup.enter="handleLogin"
          >
            <template #prefix-icon>
              <t-icon name="lock-on" />
            </template>
          </t-input>
        </t-form-item>

        <t-form-item label="验证码" name="code">
          <div class="captcha-row">
            <t-input
              v-model="loginForm.code"
              placeholder="请输入验证码"
              size="large"
              style="flex: 1"
              @keyup.enter="handleLogin"
            />
            <img
              v-if="captchaImg"
              :src="captchaImg"
              class="captcha-img"
              @click="refreshCaptcha"
              title="点击刷新验证码"
            />
          </div>
        </t-form-item>

        <t-form-item name="remember">
          <t-checkbox v-model="loginForm.remember">记住密码</t-checkbox>
        </t-form-item>

        <t-alert v-if="errorMsg" theme="error" :message="errorMsg" class="login-error" />

        <t-button
          theme="primary"
          type="submit"
          size="large"
          block
          :loading="loading"
          class="brand-btn login-btn"
        >
          {{ loading ? '登录中...' : '登 录' }}
        </t-button>
      </t-form>

      <div class="login-footer">
        <span>默认管理员: admin / admin123</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getCaptcha } from '@/api/auth'
import { MessagePlugin } from 'tdesign-vue-next'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const errorMsg = ref('')
const captchaImg = ref('')
const captchaUuid = ref('')

const loginForm = reactive({
  username: localStorage.getItem('remembered_username') || '',
  password: localStorage.getItem('remembered_password') || '',
  code: '',
  remember: !!localStorage.getItem('remembered_username')
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

onMounted(() => {
  refreshCaptcha()
})

async function refreshCaptcha() {
  try {
    const res = await getCaptcha()
    if (res.code === 200) {
      captchaUuid.value = res.uuid
      captchaImg.value = `data:image/gif;base64,${res.img}`
    }
  } catch (e) {
    // 获取验证码失败，使用 mock 模式
    captchaImg.value = ''
  }
}

async function handleLogin() {
  const valid = await formRef.value.validate()
  if (!valid) return

  loading.value = true
  errorMsg.value = ''

  try {
    await userStore.login(
      loginForm.username,
      loginForm.password,
      loginForm.code || '',
      captchaUuid.value || ''
    )

    if (loginForm.remember) {
      localStorage.setItem('remembered_username', loginForm.username)
      localStorage.setItem('remembered_password', loginForm.password)
    } else {
      localStorage.removeItem('remembered_username')
      localStorage.removeItem('remembered_password')
    }

    MessagePlugin.success('登录成功')
    const redirect = route.query.redirect || '/dashboard'
    router.push(redirect)
  } catch (error) {
    errorMsg.value = error.message || '登录失败，请检查用户名和密码'
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FF8C42 0%, #FFA86E 50%, #FFB88C 100%);
  padding: 24px;
}

.login-card {
  width: 420px;
  background: #fff;
  border-radius: $radius-large;
  padding: 48px 40px 36px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}

.login-header {
  text-align: center;
  margin-bottom: 36px;
}

.login-logo {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
}

.login-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 6px;
}

.login-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.login-error {
  margin-bottom: 16px;
}

.login-btn {
  margin-top: 8px;
  height: 44px;
  font-size: 16px;
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.captcha-img {
  height: 44px;
  width: 120px;
  border-radius: 6px;
  cursor: pointer;
  border: 1px solid var(--td-component-stroke, #dcdcdc);
  flex-shrink: 0;
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 12px;
  color: var(--color-text-placeholder);
}
</style>
