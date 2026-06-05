<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

const username = ref('')
const password = ref('')
const loading = ref(false)
const errorMsg = ref('')

async function onLogin() {
  if (!username.value.trim()) {
    errorMsg.value = '请输入用户名'
    return
  }
  if (!password.value.trim()) {
    errorMsg.value = '请输入密码'
    return
  }

  errorMsg.value = ''
  loading.value = true
  try {
    await auth.login(username.value.trim(), password.value)
    const redirect = router.currentRoute.value.query.redirect as string | undefined
    const safeRedirect = redirect && isValidRedirect(redirect) ? redirect : '/'
    router.replace(safeRedirect)
  } catch (e: any) {
    errorMsg.value = e.message || '登录失败，请重试'
  } finally {
    loading.value = false
  }
}

function isValidRedirect(path: string): boolean {
  return path.startsWith('/') && !path.startsWith('//')
}
</script>

<template>
  <div class="login-page">
    <div class="header-section">
      <div class="deco-circle deco-1"></div>
      <div class="deco-circle deco-2"></div>
      <div class="deco-circle deco-3"></div>

      <div class="logo-icon">🏪</div>
      <h1 class="main-title">商户管理平台</h1>
      <p class="sub-title">FRANCHISE MANAGEMENT</p>

      <div class="divider">
        <span class="divider-line left"></span>
        <span class="divider-dot"></span>
        <span class="divider-line right"></span>
      </div>
    </div>

    <div class="form-section">
      <div class="form-card">
        <div class="input-wrapper">
          <label class="input-icon" for="login-username" aria-label="用户名">👤</label>
          <input
            id="login-username"
            v-model="username"
            class="native-input"
            type="text"
            placeholder="请输入用户名"
            autocomplete="username"
          />
          <button
            v-if="username"
            class="clear-btn"
            type="button"
            aria-label="清空用户名"
            @click="username = ''"
          >✕</button>
        </div>

        <div class="input-wrapper">
          <label class="input-icon" for="login-password" aria-label="密码">🔒</label>
          <input
            id="login-password"
            v-model="password"
            class="native-input"
            type="password"
            placeholder="请输入密码"
            autocomplete="current-password"
          />
        </div>

        <div class="forgot-link" role="button" tabindex="0">忘记密码？</div>

        <div class="error-msg" :class="{ visible: errorMsg }">{{ errorMsg || ' ' }}</div>

        <van-button
          color="linear-gradient(135deg, #1677ff, #4096ff)"
          block
          :loading="loading"
          loading-text="登录中..."
          class="login-btn"
          @click="onLogin"
        >
          登录
        </van-button>

        <div class="register-link">
          还没有账号？<span class="link-text" role="button" tabindex="0">立即注册</span>
        </div>
      </div>

      <div class="bottom-dots">
        <span v-for="i in 3" :key="i" class="dot" :style="{ opacity: [0.2, 0.15, 0.1][i - 1] }"></span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
}

/* ===== 顶部渐变装饰区 ===== */
.header-section {
  background: linear-gradient(160deg, #1677ff 0%, #4096ff 40%, #69b1ff 70%, #bae0ff 100%);
  padding: 36px 24px 44px;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
}
.deco-1 {
  width: 140px; height: 140px;
  top: -40px; left: -30px;
  background: rgba(255,255,255,0.06);
}
.deco-2 {
  width: 90px; height: 90px;
  top: 60px; right: -20px;
  background: rgba(255,255,255,0.08);
}
.deco-3 {
  width: 200px; height: 200px;
  bottom: -50px; left: 40%;
  background: rgba(255,255,255,0.04);
}

.logo-icon {
  width: 80px; height: 80px;
  border-radius: 24px;
  background: rgba(255,255,255,0.18);
  backdrop-filter: blur(10px);
  border: 1.5px solid rgba(255,255,255,0.25);
  box-shadow: 0 8px 32px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 38px;
  margin-bottom: 16px;
  position: relative;
  z-index: 1;
}

.main-title {
  font-size: 24px;
  color: #ffffff;
  font-weight: 800;
  letter-spacing: 3px;
  margin: 0;
  position: relative;
  z-index: 1;
}

.sub-title {
  font-size: 13px;
  color: rgba(255,255,255,0.8);
  letter-spacing: 1px;
  margin: 8px 0 0;
  position: relative;
  z-index: 1;
}

.divider {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-top: 14px;
  position: relative;
  z-index: 1;
}
.divider-line {
  height: 1px;
  background: rgba(255,255,255,0.4);
  border-radius: 1px;
}
.divider-line.left { width: 24px; }
.divider-line.right { width: 32px; }
.divider-dot {
  width: 5px; height: 5px;
  background: rgba(255,255,255,0.6);
  border-radius: 50%;
}

/* ===== 表单卡片区 ===== */
.form-section {
  padding: 0 16px 24px;
  margin-top: -16px;
  position: relative;
  z-index: 2;
}

.form-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 28px 20px 22px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.08);
}

.input-wrapper {
  display: flex;
  align-items: center;
  background: #f7f8fc;
  border-radius: 12px;
  height: 48px;
  padding: 0 14px;
  margin-bottom: 14px;
  border: 1px solid #eef0f5;
  transition: border-color 0.2s;
}
.input-wrapper:focus-within {
  border-color: #1677ff;
}

.input-icon {
  font-size: 18px;
  flex-shrink: 0;
  margin-right: 10px;
  cursor: text;
  user-select: none;
}

.clear-btn {
  flex-shrink: 0;
  width: 20px; height: 20px;
  border: none;
  background: rgba(0,0,0,0.08);
  color: #999;
  border-radius: 50%;
  font-size: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  padding: 0;
  line-height: 1;
}
.clear-btn:hover {
  background: rgba(0,0,0,0.15);
  color: #666;
}

.native-input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  font-size: 13px;
  color: #333;
  min-width: 0;
  -webkit-appearance: none;
}
.native-input::placeholder {
  color: #bfbfbf;
}

.forgot-link {
  font-size: 11px;
  color: #1677ff;
  text-align: right;
  padding: 6px 4px 18px;
  cursor: pointer;
}

.error-msg {
  color: #ff4d4f;
  font-size: 13px;
  text-align: center;
  margin-bottom: 8px;
  min-height: 35px;
  padding: 8px;
  background: #fff2f0;
  border-radius: 8px;
  visibility: hidden;
}
.error-msg.visible {
  visibility: visible;
}

.login-btn {
  height: 48px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 2px;
  border-radius: 12px;
  box-shadow: 0 6px 20px rgba(22,119,255,0.3);
}

.register-link {
  text-align: center;
  font-size: 11px;
  color: #bbb;
  margin-top: 20px;
}
.register-link .link-text {
  color: #1677ff;
  font-weight: 500;
  cursor: pointer;
}

/* ===== 底部装饰点 ===== */
.bottom-dots {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 28px;
}
.dot {
  width: 8px; height: 8px;
  background: #1677ff;
  border-radius: 50%;
}
</style>
