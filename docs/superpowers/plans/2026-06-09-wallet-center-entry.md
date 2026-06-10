# 钱包中心入口 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在「我的」页面用黑色半透明入口卡片替代 WalletCard 组件，点击跳转至独立的钱包中心占位页面。

**Architecture:** 修改 ProfilePage 的模板和导入，移除 WalletCard 引用并新增入口卡片；新建 WalletPage 占位组件（van-nav-bar + 空内容）；在路由表注册 `/wallet` 路径（requiresAuth，不在标签栏）。

**Tech Stack:** Vue 3 + Vant 4 + Vue Router 4 + TypeScript

---

### Task 1: 创建 WalletPage 占位页面

**Files:**
- Create: `front/src/views/WalletPage.vue`

- [ ] **Step 1: 创建 WalletPage.vue**

```vue
<script setup lang="ts">
</script>

<template>
  <div class="wallet-page">
    <van-nav-bar title="钱包中心" />
    <div class="wallet-content">
      <!-- 后续迭代填充功能 -->
    </div>
  </div>
</template>

<style scoped>
.wallet-page {
  background: #f0f2f5;
  min-height: 100vh;
}
.wallet-content {
  padding: 16px;
}
</style>
```

- [ ] **Step 2: 提交**

```bash
git add front/src/views/WalletPage.vue
git commit -m "feat: add WalletPage placeholder component"
```

---

### Task 2: 添加 /wallet 路由

**Files:**
- Modify: `front/src/router/index.ts`

- [ ] **Step 1: 在路由表新增 /wallet 路由**

在 `routes` 数组中，`/profile` 路由之后添加：

```typescript
  { path: '/wallet', name: 'Wallet', component: () => import('../views/WalletPage.vue'), meta: { title: '钱包中心', requiresAuth: true } },
```

修改后的 `routes` 数组完整内容：

```typescript
const routes: RouteRecordRaw[] = [
  { path: '/login', name: 'Login', component: () => import('../views/LoginPage.vue') },
  { path: '/', redirect: '/home' },
  { path: '/home', name: 'Home', component: () => import('../views/HomePage.vue'), meta: { tabIndex: 0, title: '首页', requiresAuth: true } },
  { path: '/leaderboard', name: 'Leaderboard', component: () => import('../views/LeaderboardPage.vue'), meta: { title: '完整榜单', requiresAuth: true } },
  { path: '/store', name: 'Store', component: () => import('../views/StorePage.vue'), meta: { tabIndex: 1, title: '门店', requiresAuth: true } },
  { path: '/messages', name: 'Messages', component: () => import('../views/MessagesPage.vue'), meta: { tabIndex: 2, title: '消息', requiresAuth: true } },
  { path: '/profile', name: 'Profile', component: () => import('../views/ProfilePage.vue'), meta: { tabIndex: 3, title: '我的', requiresAuth: true } },
  { path: '/wallet', name: 'Wallet', component: () => import('../views/WalletPage.vue'), meta: { title: '钱包中心', requiresAuth: true } }
]
```

- [ ] **Step 2: 提交**

```bash
git add front/src/router/index.ts
git commit -m "feat: add /wallet route"
```

---

### Task 3: 替换 ProfilePage 中的 WalletCard 为入口卡片

**Files:**
- Modify: `front/src/views/ProfilePage.vue`

- [ ] **Step 1: 移除 WalletCard 导入，替换模板**

**修改 script：** 删除 `import WalletCard from '../components/profile/WalletCard.vue'` 这一行。

**修改 template：** 将 `<WalletCard />` 替换为入口卡片：

```vue
    <div class="wallet-entry" @click="$router.push('/wallet')">
      <div class="wallet-entry-left">
        <span class="wallet-entry-icon">💳</span>
        <div>
          <div class="wallet-entry-title">钱包中心</div>
          <div class="wallet-entry-desc">账户和银行卡都在这里管理啦~</div>
        </div>
      </div>
      <van-icon name="arrow" color="#fff" />
    </div>
```

**修改后的完整文件：**

```vue
<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useAuthStore } from '../stores/auth'
import ProfileHeader from '../components/profile/ProfileHeader.vue'
import CreditScore from '../components/profile/CreditScore.vue'
import AgreementList from '../components/profile/AgreementList.vue'

const user = useUserStore()
const auth = useAuthStore()
const router = useRouter()

onMounted(() => {
  user.fetchUserInfo()
})

function onLogout() {
  auth.logout()
  router.replace('/login')
}
</script>

<template>
  <div class="profile-page">
    <ProfileHeader />
    <CreditScore />
    <div class="wallet-entry" @click="$router.push('/wallet')">
      <div class="wallet-entry-left">
        <span class="wallet-entry-icon">💳</span>
        <div>
          <div class="wallet-entry-title">钱包中心</div>
          <div class="wallet-entry-desc">账户和银行卡都在这里管理啦~</div>
        </div>
      </div>
      <van-icon name="arrow" color="#fff" />
    </div>
    <AgreementList />
    <div class="logout-section">
      <van-button type="danger" block round @click="onLogout">退出登录</van-button>
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.profile-page { background: #f0f2f5; min-height: 100vh; }
.wallet-entry {
  display: flex; align-items: center; justify-content: space-between;
  background: rgba(0, 0, 0, 0.8); border-radius: 12px; padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04); margin: 0 16px 12px;
  cursor: pointer;
}
.wallet-entry-left {
  display: flex; align-items: center; gap: 12px;
}
.wallet-entry-icon {
  font-size: 28px;
}
.wallet-entry-title {
  font-size: 14px; font-weight: 600; color: #fff;
}
.wallet-entry-desc {
  font-size: 11px; color: rgba(255, 255, 255, 0.65); margin-top: 2px;
}
.logout-section { margin: 24px 16px; }
.safe-bottom { height: 60px; }
</style>
```

- [ ] **Step 2: 提交**

```bash
git add front/src/views/ProfilePage.vue
git commit -m "feat: replace WalletCard with wallet center entry card"
```

---

### Task 4: 验证

- [ ] **Step 1: 启动前端开发服务器**

```bash
cd front && npm run dev
```

- [ ] **Step 2: 浏览器验证**

1. 登录后进入「我的」标签页
2. 验证黑色半透明入口卡片显示正常（标题白色、说明文案半透明白色、箭头可见）
3. 点击入口卡片 → 确认跳转到 `/wallet` 页面
4. 确认钱包中心页面显示标题「钱包中心」、内容区为空
5. 从钱包页面通过浏览器返回，确认回到「我的」页面
