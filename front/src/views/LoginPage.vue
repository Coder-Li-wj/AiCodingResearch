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
    router.replace('/')
  } catch (e: any) {
    errorMsg.value = e.message || '登录失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-header">
      <h1 class="login-title">商户管理平台</h1>
      <p class="login-subtitle">欢迎回来，请登录您的账户</p>
    </div>

    <div class="login-form">
      <div class="form-item">
        <van-field
          v-model="username"
          label="用户名"
          placeholder="请输入用户名"
          :border="false"
          clearable
        />
      </div>
      <div class="form-item">
        <van-field
          v-model="password"
          type="password"
          label="密码"
          placeholder="请输入密码"
          :border="false"
        />
      </div>

      <div v-if="errorMsg" class="error-msg">{{ errorMsg }}</div>

      <van-button
        type="primary"
        block
        round
        :loading="loading"
        loading-text="登录中..."
        class="login-btn"
        @click="onLogin"
      >
        登录
      </van-button>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #1677ff 0%, #69b1ff 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80px 24px 0;
}

.login-header {
  text-align: center;
  margin-bottom: 48px;
}

.login-title {
  font-size: 28px;
  color: #ffffff;
  font-weight: 700;
  letter-spacing: 2px;
}

.login-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 12px;
}

.login-form {
  width: 100%;
  max-width: 360px;
  background: #ffffff;
  border-radius: 16px;
  padding: 32px 20px 24px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.form-item {
  background: #f5f7fa;
  border-radius: 10px;
  margin-bottom: 16px;
  overflow: hidden;
}

.error-msg {
  color: #ff4d4f;
  font-size: 13px;
  text-align: center;
  margin-bottom: 8px;
  padding: 8px;
  background: #fff2f0;
  border-radius: 8px;
}

.login-btn {
  margin-top: 24px;
  height: 48px;
  font-size: 16px;
}
</style>
