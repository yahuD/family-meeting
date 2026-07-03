<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <div class="login-logo">
          <t-icon name="home" size="32px" style="color: #fff;" />
        </div>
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
            @enter="handleLogin"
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
              @enter="handleLogin"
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
    captchaImg.value = ''
    MessagePlugin.warning('验证码加载失败，点击刷新重试')
  }
}

async function handleLogin() {
  if (loading.value) return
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
  background:
    radial-gradient(ellipse at 20% 50%, rgba(255, 140, 66, 0.12) 0%, transparent 50%),
    radial-gradient(ellipse at 80% 20%, rgba(255, 168, 110, 0.08) 0%, transparent 50%),
    radial-gradient(ellipse at 50% 80%, rgba(255, 107, 91, 0.05) 0%, transparent 50%),
    linear-gradient(135deg, #FFF5F3 0%, #FFE8E4 30%, #F8F7F4 60%, #EDF4FC 100%);
  padding: 24px;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: -120px;
    right: -120px;
    width: 400px;
    height: 400px;
    border-radius: 50%;
    background: radial-gradient(circle, rgba(255, 140, 66, 0.15) 0%, transparent 70%);
    pointer-events: none;
  }

  &::after {
    content: '';
    position: absolute;
    bottom: -80px;
    left: -80px;
    width: 300px;
    height: 300px;
    border-radius: 50%;
    background: radial-gradient(circle, rgba(74, 144, 217, 0.08) 0%, transparent 70%);
    pointer-events: none;
  }
}

.login-card {
  width: 420px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: $radius-2xl;
  padding: 48px 40px 36px;
  box-shadow:
    0 4px 24px rgba(0, 0, 0, 0.06),
    0 16px 48px rgba(255, 140, 66, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.6);
  position: relative;
  z-index: 1;
}

.login-header {
  text-align: center;
  margin-bottom: 36px;
}

.login-logo {
  width: 64px;
  height: 64px;
  border-radius: 18px;
  background: linear-gradient(135deg, $brand-primary, $brand-primary-dark);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  box-shadow: 0 4px 16px rgba(255, 140, 66, 0.3);

  .logo-icon-svg {
    width: 36px;
    height: 36px;
  }
}

.login-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 6px;
  letter-spacing: 0.5px;
}

.login-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  font-weight: 400;
}

.login-error {
  margin-bottom: 16px;
}

.login-btn {
  margin-top: 8px;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 10px;
  box-shadow: 0 4px 14px rgba(255, 140, 66, 0.3);
  transition: all 0.2s ease;

  &:hover {
    box-shadow: 0 6px 20px rgba(255, 140, 66, 0.4);
    transform: translateY(-1px);
  }
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.captcha-img {
  height: 44px;
  width: 120px;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid $color-border;
  flex-shrink: 0;
  transition: all 0.2s ease;

  &:hover {
    border-color: $brand-primary-light;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  }
}

.login-footer {
  text-align: center;
  margin-top: 28px;
  font-size: 12px;
  color: var(--color-text-tertiary);
  padding-top: 20px;
  border-top: 1px solid $color-border-light;
}

/* ── Mobile Responsive ── */
@media (max-width: 480px) {
  .login-page {
    padding: 16px;
  }

  .login-card {
    width: 100%;
    padding: 32px 24px 28px;
    border-radius: $radius-xl;
  }

  .login-logo {
    width: 52px;
    height: 52px;
    border-radius: 14px;
  }

  .login-title {
    font-size: 20px;
  }

  .captcha-img {
    width: 100px;
    height: 40px;
  }
}
</style>
