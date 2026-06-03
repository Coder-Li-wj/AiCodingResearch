# 登录页面视觉优化 — 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将 LoginPage.vue 的 UI 升级为插画视觉风设计，保留业务逻辑不变

**Architecture:** 单文件修改 — 仅重写 `<template>` 和 `<style scoped>`，`<script setup>` 保持不变。输入框用原生 `<input>` 替代 `van-field`，按钮保留 `van-button`

**Tech Stack:** Vue 3 + Vant UI 4 + TypeScript

---

## 文件结构

| 操作 | 文件 | 职责 |
|------|------|------|
| 修改 | `front/src/views/LoginPage.vue` | 登录页面：渐变装饰头部 + 悬浮表单卡片 + 底部装饰 |

---

### Task 1: 重写 LoginPage.vue 的模板和样式

**Files:**
- Modify: `front/src/views/LoginPage.vue`

- [ ] **Step 1.1: 确认当前文件内容**

读取 `front/src/views/LoginPage.vue`，确认 `<script setup>` 内容如下，后续不改动：

```ts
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
```

- [ ] **Step 1.2: 替换 `<template>` 块**

将现有 `<template>...</template>` 整体替换为：

```html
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
          <span class="input-icon">👤</span>
          <input
            v-model="username"
            class="native-input"
            type="text"
            placeholder="请输入用户名"
            autocomplete="username"
          />
        </div>

        <div class="input-wrapper">
          <span class="input-icon">🔒</span>
          <input
            v-model="password"
            class="native-input"
            type="password"
            placeholder="请输入密码"
            autocomplete="current-password"
          />
        </div>

        <div class="forgot-link">忘记密码？</div>

        <div v-if="errorMsg" class="error-msg">{{ errorMsg }}</div>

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
          还没有账号？<span class="link-text">立即注册</span>
        </div>
      </div>

      <div class="bottom-dots">
        <span v-for="i in 3" :key="i" class="dot" :style="{ opacity: [0.2, 0.15, 0.1][i - 1] }"></span>
      </div>
    </div>
  </div>
</template>
```

- [ ] **Step 1.3: 替换 `<style scoped>` 块**

将现有 `<style scoped>...</style>` 整体替换为：

```css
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
  height: 48px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 2px;
}
.login-btn :deep(.van-button) {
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
```

- [ ] **Step 1.4: 检查 TypeScript 编译**

运行 TypeScript 类型检查，确保无编译错误：

```bash
cd front && npx vue-tsc --noEmit
```

Expected: 无类型错误（Exit code 0）。

---

### Task 2: 浏览器视觉验证

**Files:**
- 无代码变更，仅验证

- [ ] **Step 2.1: 启动开发服务器**

```bash
cd front && npm run dev
```

- [ ] **Step 2.2: 在浏览器中验证以下项**

访问 `http://localhost:5173/login`，逐项检查：

1. **顶部渐变头部**：蓝色渐变从深到浅（#1677ff → #bae0ff），160 度角
2. **装饰光斑**：3 个半透明圆形分布在不同位置（左上、右上、底部居中）
3. **Logo 图标**：🏪 居中，80×80px，毛玻璃效果（半透明白底 + 模糊边框）
4. **主标题**："商户管理平台"，白色 24px 粗体，字间距 3px
5. **英文副标题**："FRANCHISE MANAGEMENT"，白色半透明，字间距 1px
6. **分隔线**：标题下方的横线-圆点-横线装饰
7. **表单卡片**：白色圆角卡片，向上偏移 16px 覆盖在渐变区底部
8. **输入框**：灰底（#f7f8fc），48px 高，左侧 emoji 图标（👤/🔒），占位文字 "请输入用户名"/"请输入密码"
9. **输入框焦点态**：点击输入框，边框变为 #1677ff
10. **忘记密码**：右对齐蓝色链接，11px
11. **登录按钮**：蓝色渐变背景，圆角 12px，带阴影，宽 100%
12. **注册引导**："还没有账号？立即注册"，居中，浅灰文字 + 蓝色链接
13. **底部装饰点**：3 个蓝色圆点，8px，透明度递减

- [ ] **Step 2.3: 验证登录功能**

1. 空用户名点击登录 → 显示 "请输入用户名" 红色错误提示
2. 空密码点击登录 → 显示 "请输入密码" 红色错误提示
3. 输入正确凭据（如 `zhangsan` / `password123`）→ 按钮显示 loading 动画 + "登录中..." → 跳转至 `/home`
4. 输入错误凭据 → 显示 "用户名或密码错误" 红色错误提示

---

### Task 3: 视觉微调（如需要）

**Files:**
- Modify: `front/src/views/LoginPage.vue` (style 部分)

- [ ] **Step 3.1: 对照设计方案微调**

与设计文档 `docs/superpowers/specs/2026-06-01-login-page-redesign.md` 逐项对比，调整以下可能需要微调的部分：

- 输入框间距（margin-bottom: 14px → 可能需要精确对齐）
- 卡片向上偏移量（margin-top: -16px → 根据实际视觉效果调整）
- 按钮与输入框间距（forgot-link 的 padding-bottom: 18px → 可根据视觉调整）
- 底部装饰点大小和间距

- [ ] **Step 3.2: 最终确认**

确保 `<script setup>` 逻辑未被修改，`van-button` 的 `loading` 状态正常显示。
