# 加盟商管理平台 — 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 基于 Vue 3 + Vant UI 4 搭建加盟商管理平台 H5 应用

**Architecture:** 卡片式布局，Vue Router History 模式，Pinia 状态管理，Vant Tabbar 导航

**Tech Stack:** Vue 3 + TypeScript + Vite + Vue Router 4 (History) + Vant UI 4 + Pinia

---

## 文件结构

```
src/
├── App.vue
├── main.ts
├── router/index.ts
├── stores/{tabbar,home,user}.ts
├── views/{Home,Store,Messages,Profile}Page.vue
├── components/
│   ├── home/{GreetingHeader,MonthlyBar,KpiCard,KpiCardGrid,RankingList}.vue
│   ├── store/{EntryIcon,EntryGrid,QuickActions}.vue
│   ├── messages/{MsgTabs,MsgItem}.vue
│   └── profile/{ProfileHeader,CreditScore,WalletCard,AgreementList}.vue
└── styles/variables.css
```

---


### Task 1: 项目脚手架搭建

**Goal:** 创建 Vite + Vue 3 + TypeScript 项目，安装所有依赖

- [ ] **Step 1.1: 创建项目**

```bash
cd h:/projectStudy/aiCodingDemo
npm create vite@latest . -- --template vue-ts
```

选择 Vue + TypeScript 模板，覆盖当前空目录。

- [ ] **Step 1.2: 安装依赖**

```bash
npm install
npm install vant@^4 vue-router@4 pinia
npm install -D unplugin-vue-components @vant/auto-import-resolver
```

- [ ] **Step 1.3: 配置 Vite 插件 (vite.config.ts)**

```ts
// vite.config.ts
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import Components from 'unplugin-vue-components/vite'
import { VantResolver } from '@vant/auto-import-resolver'

export default defineConfig({
  plugins: [
    vue(),
    Components({
      resolvers: [VantResolver()]
    })
  ]
})
```

- [ ] **Step 1.4: 清理默认文件**

```bash
rm -f src/components/HelloWorld.vue src/style.css src/assets/vue.svg public/vite.svg
```

- [ ] **Step 1.5: 创建目录结构**

```bash
mkdir -p src/router src/stores src/views
mkdir -p src/components/home src/components/store src/components/messages src/components/profile
mkdir -p src/styles
```

- [ ] **Step 1.6: 提交**

```bash
git add -A && git commit -m "feat: scaffold Vue 3 + Vite + Vant 4 project"
```

---

### Task 2: CSS 变量与全局样式

**Goal:** 定义品牌色和页面背景色 CSS 变量

- [ ] **Step 2.1: 创建 src/styles/variables.css**

```css
/* src/styles/variables.css */
:root {
  --color-primary: #1677ff;
  --color-primary-light: #69b1ff;
  --color-success: #52c41a;
  --color-warning: #fa8c16;
  --color-danger: #ff4d4f;
  --color-purple: #722ed1;
  --color-pink: #eb2f96;
  --color-cyan: #13c2c2;
  --bg-page: #f0f2f5;
  --bg-card: #ffffff;
  --text-primary: #333333;
  --text-secondary: #999999;
  --text-hint: #bbbbbb;
  --radius-card: 12px;
  --shadow-card: 0 2px 8px rgba(0, 0, 0, 0.04);
}
```

- [ ] **Step 2.2: 在 main.ts 中引入样式**

```ts
// main.ts — 在文件顶部引入
import 'vant/lib/index.css'
import './styles/variables.css'
```

- [ ] **Step 2.3: 提交**

```bash
git add src/styles/variables.css src/main.ts && git commit -m "feat: add CSS variables and global styles"
```

---

### Task 3: Pinia 状态管理

**Goal:** 创建 3 个 Pinia Store（tabbar / home / user），包含 Mock 数据

- [ ] **Step 3.1: 创建 src/stores/tabbar.ts**

```ts
// src/stores/tabbar.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useTabbarStore = defineStore('tabbar', () => {
  const active = ref(0)

  function setActive(index: number) {
    active.value = index
  }

  return { active, setActive }
})
```

- [ ] **Step 3.2: 创建 src/stores/home.ts**

```ts
// src/stores/home.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface RankingItem {
  rank: number
  name: string
  revenue: number
}

export const useHomeStore = defineStore('home', () => {
  const todayRevenue = ref(12580)
  const todayOrders = ref(86)
  const todayCustomers = ref(62)
  const storeRank = ref(12)
  const revenueChange = ref(12.5)
  const ordersChange = ref(8.3)
  const customersChange = ref(-3.1)
  const rankChange = ref(2)
  const monthRevenue = ref(386000)
  const monthOrders = ref(2486)
  const monthRank = ref(12)

  const rankings = ref<RankingItem[]>([
    { rank: 1, name: '朝阳旗舰店', revenue: 68420 },
    { rank: 2, name: '海淀中心店', revenue: 52300 },
    { rank: 3, name: '西城主力店', revenue: 38900 },
    { rank: 4, name: '东城社区店', revenue: 35200 },
    { rank: 5, name: '南苑新店', revenue: 28150 }
  ])

  return {
    todayRevenue, todayOrders, todayCustomers, storeRank,
    revenueChange, ordersChange, customersChange, rankChange,
    monthRevenue, monthOrders, monthRank, rankings
  }
})
```

- [ ] **Step 3.3: 创建 src/stores/user.ts**

```ts
// src/stores/user.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface Benefit {
  name: string
  enabled: boolean
  requiredScore?: number
}

export interface Agreement {
  name: string
  status: 'signed' | 'pending'
}

export const useUserStore = defineStore('user', () => {
  const name = ref('张建国')
  const avatar = ref('')
  const storeName = ref('朝阳旗舰店')
  const role = ref('店长')
  const phone = ref('138****6789')
  const idCard = ref('310***********1234')
  const creditScore = ref(720)
  const creditRank = ref(156)
  const creditChange = ref(15)
  const balance = ref(52380.50)

  const benefits = ref<Benefit[]>([
    { name: '优先发货', enabled: true },
    { name: '免保证金', enabled: true },
    { name: '低息贷款', enabled: false, requiredScore: 720 },
    { name: '广告扶持', enabled: false, requiredScore: 750 }
  ])

  const agreements = ref<Agreement[]>([
    { name: '加盟合作协议', status: 'signed' },
    { name: '品牌授权协议', status: 'signed' },
    { name: '年度补充协议', status: 'pending' }
  ])

  return {
    name, avatar, storeName, role, phone, idCard,
    creditScore, creditRank, creditChange, balance,
    benefits, agreements
  }
})
```

- [ ] **Step 3.4: 提交**

```bash
git add src/stores/ && git commit -m "feat: add Pinia stores with mock data"
```

---


### Task 4: 路由配置

- [ ] **Step 4.1: 创建 src/router/index.ts**

```ts
// src/router/index.ts
import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/home' },
  { path: '/home', name: 'Home', component: () => import('../views/HomePage.vue'), meta: { tabIndex: 0, title: '首页' } },
  { path: '/store', name: 'Store', component: () => import('../views/StorePage.vue'), meta: { tabIndex: 1, title: '门店' } },
  { path: '/messages', name: 'Messages', component: () => import('../views/MessagesPage.vue'), meta: { tabIndex: 2, title: '消息' } },
  { path: '/profile', name: 'Profile', component: () => import('../views/ProfilePage.vue'), meta: { tabIndex: 3, title: '我的' } }
]

const router = createRouter({ history: createWebHistory(), routes })
export default router
```

- [ ] **Step 4.2: 提交**
```bash
git add src/router/ && git commit -m "feat: add Vue Router with History mode"
```

---

### Task 5: 首页组件

- [ ] **Step 5.1: 创建 src/components/home/GreetingHeader.vue**

```vue
<!-- src/components/home/GreetingHeader.vue -->
<script setup lang="ts">
import { computed } from 'vue'
import { useUserStore } from '../../stores/user'

const user = useUserStore()
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return '早上好'
  if (hour < 18) return '下午好'
  return '晚上好'
})
const today = computed(() => {
  const d = new Date()
  return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0')
})
</script>

<template>
  <div class="greeting-header">
    <div class="greeting-top">
      <div>
        <h2 class="greeting-text">{{ greeting }}，{{ user.name }} 👋</h2>
        <p class="greeting-date">{{ today }} · {{ user.storeName }}</p>
      </div>
      <div class="avatar">👤</div>
    </div>
    <slot />
  </div>
</template>

<style scoped>
.greeting-header {
  background: linear-gradient(135deg, #1677ff, #4096ff, #69b1ff);
  padding: 20px 16px 32px;
  border-radius: 0 0 20px 20px;
}
.greeting-top { display: flex; align-items: center; justify-content: space-between; }
.greeting-text { font-size: 18px; color: #fff; font-weight: 700; margin: 0; }
.greeting-date { font-size: 12px; color: rgba(255,255,255,0.7); margin: 6px 0 0; }
.avatar {
  width: 44px; height: 44px; border-radius: 50%;
  background: rgba(255,255,255,0.25); display: flex; align-items: center;
  justify-content: center; font-size: 22px; border: 2px solid rgba(255,255,255,0.4);
}
</style>
```

- [ ] **Step 5.2: 创建 src/components/home/MonthlyBar.vue**

```vue
<!-- src/components/home/MonthlyBar.vue -->
<script setup lang="ts">
import { useHomeStore } from '../../stores/home'
const home = useHomeStore()
</script>

<template>
  <div class="monthly-bar">
    <div class="monthly-item">
      <span class="monthly-label">本月营收</span>
      <span class="monthly-value">¥{{ (home.monthRevenue / 10000).toFixed(1) }}万</span>
    </div>
    <div class="monthly-item">
      <span class="monthly-label">本月订单</span>
      <span class="monthly-value">{{ home.monthOrders.toLocaleString() }}</span>
    </div>
    <div class="monthly-item">
      <span class="monthly-label">本月排名</span>
      <span class="monthly-value">TOP {{ home.monthRank }}</span>
    </div>
  </div>
</template>

<style scoped>
.monthly-bar {
  display: flex; justify-content: space-between;
  margin-top: 20px; background: rgba(255,255,255,0.15);
  border-radius: 10px; padding: 10px 16px;
}
.monthly-item { text-align: center; }
.monthly-label { font-size: 11px; color: rgba(255,255,255,0.7); }
.monthly-value { display: block; font-size: 16px; color: #fff; font-weight: 700; }
</style>
```

- [ ] **Step 5.3: 创建 src/components/home/KpiCard.vue**

```vue
<!-- src/components/home/KpiCard.vue -->
<script setup lang="ts">
defineProps<{
  icon: string; label: string; value: string | number
  change: number; color: string
}>()
</script>

<template>
  <div class="kpi-card" :style="{ borderTopColor: color }">
    <div class="kpi-header">
      <span class="kpi-icon" :style="{ background: 'linear-gradient(135deg, ' + color + ', ' + color + '99)' }">{{ icon }}</span>
      <span class="kpi-label">{{ label }}</span>
    </div>
    <div class="kpi-value" :style="{ color }">{{ value }}</div>
    <span class="kpi-change" :class="change >= 0 ? 'up' : 'down'">
      {{ change >= 0 ? '↑' : '↓' }} {{ Math.abs(change) }}% 较昨日
    </span>
  </div>
</template>

<style scoped>
.kpi-card {
  background: #fff; border-radius: 12px; padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); border-top: 3px solid;
}
.kpi-header { display: flex; align-items: center; gap: 8px; }
.kpi-icon {
  width: 32px; height: 32px; border-radius: 8px;
  display: flex; align-items: center; justify-content: center; font-size: 14px;
}
.kpi-label { font-size: 11px; color: #999; }
.kpi-value { font-size: 24px; font-weight: 700; margin: 10px 0 4px; }
.kpi-change { font-size: 10px; padding: 2px 6px; border-radius: 4px; }
.kpi-change.up { background: #f6ffed; color: #52c41a; }
.kpi-change.down { background: #fff2e8; color: #fa8c16; }
</style>
```

- [ ] **Step 5.4: 创建 src/components/home/KpiCardGrid.vue**

```vue
<!-- src/components/home/KpiCardGrid.vue -->
<script setup lang="ts">
import { useHomeStore } from '../../stores/home'
import KpiCard from './KpiCard.vue'

const home = useHomeStore()
const cards = [
  { icon: '💰', label: '今日营收', value: '¥' + home.todayRevenue.toLocaleString(), change: home.revenueChange, color: '#1677ff' },
  { icon: '📋', label: '订单数', value: home.todayOrders, change: home.ordersChange, color: '#52c41a' },
  { icon: '👥', label: '客户数', value: home.todayCustomers, change: home.customersChange, color: '#fa8c16' },
  { icon: '🏆', label: '门店排名', value: 'NO.' + home.storeRank, change: home.rankChange, color: '#722ed1' }
]
</script>

<template>
  <div class="kpi-grid">
    <KpiCard v-for="card in cards" :key="card.label" v-bind="card" />
  </div>
</template>

<style scoped>
.kpi-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 10px;
  padding: 0 16px; margin-top: -16px; position: relative; z-index: 1;
}
</style>
```

- [ ] **Step 5.5: 创建 src/components/home/RankingList.vue**

```vue
<!-- src/components/home/RankingList.vue -->
<script setup lang="ts">
import { useHomeStore } from '../../stores/home'
const home = useHomeStore()
const medalColors = ['#ffd700', '#c0c0c0', '#cd7f32']
function medalStyle(i: number) {
  if (i < 3) return { background: 'linear-gradient(135deg, ' + medalColors[i] + ', ' + medalColors[i] + 'cc)' }
  return { background: '#f0f0f0', color: '#999' }
}
</script>

<template>
  <div class="ranking-card">
    <div class="ranking-title">
      <span>门店排名详情</span>
      <span class="ranking-more">查看完整榜单 →</span>
    </div>
    <div v-for="(item, index) in home.rankings" :key="item.rank"
      class="ranking-item" :class="{ 'last-item': index === home.rankings.length - 1 }">
      <span class="rank-badge" :style="medalStyle(index)">{{ item.rank }}</span>
      <span class="rank-name">{{ item.name }}</span>
      <span class="rank-revenue">¥{{ item.revenue.toLocaleString() }}</span>
    </div>
  </div>
</template>

<style scoped>
.ranking-card { background: #fff; border-radius: 12px; padding: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.ranking-title { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; font-size: 14px; font-weight: 600; color: #333; }
.ranking-more { font-size: 11px; color: #1677ff; font-weight: 400; }
.ranking-item { display: flex; align-items: center; padding: 10px 0; border-bottom: 1px solid #f5f5f5; }
.ranking-item.last-item { border-bottom: none; }
.rank-badge { width: 22px; height: 22px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 10px; color: #fff; font-weight: 700; flex-shrink: 0; }
.rank-name { flex: 1; margin-left: 10px; font-size: 13px; color: #333; }
.rank-revenue { font-size: 13px; font-weight: 600; color: #1677ff; }
</style>
```

- [ ] **Step 5.6: 提交**
```bash
git add src/components/home/ && git commit -m "feat: add home page components"
```

---

### Task 6: 门店组件

- [ ] **Step 6.1: 创建 src/components/store/EntryIcon.vue**

```vue
<!-- src/components/store/EntryIcon.vue -->
<script setup lang="ts">
defineProps<{ icon: string; label: string; color: string }>()
</script>

<template>
  <div class="entry-icon">
    <div class="entry-icon-bg" :style="{ background: 'linear-gradient(135deg, ' + color + ', ' + color + '99)' }">
      {{ icon }}
    </div>
    <span class="entry-label">{{ label }}</span>
  </div>
</template>

<style scoped>
.entry-icon { text-align: center; }
.entry-icon-bg {
  width: 48px; height: 48px; border-radius: 14px; display: flex;
  align-items: center; justify-content: center; margin: 0 auto 10px; font-size: 22px;
}
.entry-label { font-size: 12px; color: #333; font-weight: 500; }
</style>
```

- [ ] **Step 6.2: 创建 src/components/store/EntryGrid.vue**

```vue
<!-- src/components/store/EntryGrid.vue -->
<script setup lang="ts">
import EntryIcon from './EntryIcon.vue'

const entries = [
  { icon: '📦', label: '商品管理', color: '#1677ff' },
  { icon: '📋', label: '订单管理', color: '#52c41a' },
  { icon: '👥', label: '员工管理', color: '#fa8c16' },
  { icon: '📜', label: '资质管理', color: '#722ed1' },
  { icon: '📝', label: '合同管理', color: '#eb2f96' },
  { icon: '🔄', label: '异动管理', color: '#13c2c2' }
]
</script>

<template>
  <div class="entry-grid">
    <EntryIcon v-for="e in entries" :key="e.label" v-bind="e" />
  </div>
</template>

<style scoped>
.entry-grid {
  display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 12px;
}
</style>
```

- [ ] **Step 6.3: 创建 src/components/store/QuickActions.vue**

```vue
<!-- src/components/store/QuickActions.vue -->
<template>
  <div class="quick-actions">
    <div class="actions-title">快捷操作</div>
    <div class="actions-row">
      <div class="action-item" style="background:#f6ffed;border-color:#d9f7be;">
        <span style="font-size:18px;">📊</span>
        <span style="font-size:10px;color:#52c41a;margin-top:4px;">营业报表</span>
      </div>
      <div class="action-item" style="background:#fff7e6;border-color:#ffe7ba;">
        <span style="font-size:18px;">🎯</span>
        <span style="font-size:10px;color:#fa8c16;margin-top:4px;">活动报名</span>
      </div>
      <div class="action-item" style="background:#f0f5ff;border-color:#d6e4ff;">
        <span style="font-size:18px;">📢</span>
        <span style="font-size:10px;color:#1677ff;margin-top:4px;">公告通知</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.quick-actions { background: #fff; border-radius: 12px; padding: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.04); }
.actions-title { font-size: 13px; font-weight: 600; color: #333; margin-bottom: 12px; }
.actions-row { display: flex; gap: 10px; }
.action-item {
  flex: 1; border-radius: 8px; padding: 12px; text-align: center; border: 1px solid;
  display: flex; flex-direction: column; align-items: center;
}
</style>
```

- [ ] **Step 6.4: 提交**
```bash
git add src/components/store/ && git commit -m "feat: add store page components"
```

---

### Task 7: 消息组件

- [ ] **Step 7.1: 创建 src/components/messages/MsgTabs.vue**

```vue
<!-- src/components/messages/MsgTabs.vue -->
<script setup lang="ts">
import { ref } from 'vue'

defineProps<{ active: number }>()
const emit = defineEmits<{ (e: 'update:active', v: number): void }>()

const tabs = [
  { name: '待办', count: 3 },
  { name: '通知', count: 12 },
  { name: '任务', count: 5 }
]

const badgeColors = ['#ff4d4f', '#fa8c16', '#1677ff']
</script>

<template>
  <div class="msg-tabs">
    <div
      v-for="(tab, i) in tabs" :key="tab.name"
      class="msg-tab" :class="{ active: active === i }"
      @click="emit('update:active', i)"
    >
      {{ tab.name }}
      <span class="tab-badge" :style="{ background: badgeColors[i] }">{{ tab.count }}</span>
    </div>
  </div>
</template>

<style scoped>
.msg-tabs {
  display: flex; background: #fff; border-bottom: 1px solid #f0f0f0;
  position: sticky; top: 0; z-index: 10;
}
.msg-tab {
  flex: 1; text-align: center; padding: 14px 0; font-size: 14px; color: #999;
  cursor: pointer;
}
.msg-tab.active { color: #1677ff; border-bottom: 2px solid #1677ff; font-weight: 600; }
.tab-badge {
  color: #fff; font-size: 10px; padding: 1px 6px; border-radius: 8px; margin-left: 4px;
}
</style>
```

- [ ] **Step 7.2: 创建 src/components/messages/MsgItem.vue**

```vue
<!-- src/components/messages/MsgItem.vue -->
<script setup lang="ts">
defineProps<{
  icon: string; iconBg: string; title: string
  desc: string; time: string; tag: string; tagColor: string
}>()
</script>

<template>
  <div class="msg-item">
    <div class="msg-icon" :style="{ background: iconBg }">{{ icon }}</div>
    <div class="msg-body">
      <div class="msg-title">{{ title }}</div>
      <div class="msg-desc">{{ desc }}</div>
      <div class="msg-time">{{ time }}</div>
    </div>
    <span class="msg-tag" :style="{ background: tagColor }">{{ tag }}</span>
  </div>
</template>

<style scoped>
.msg-item {
  background: #fff; border-radius: 10px; padding: 14px; margin-bottom: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.03); display: flex; align-items: flex-start; gap: 12px;
}
.msg-icon {
  width: 36px; height: 36px; border-radius: 10px; display: flex;
  align-items: center; justify-content: center; font-size: 16px; flex-shrink: 0;
}
.msg-body { flex: 1; min-width: 0; }
.msg-title { font-size: 13px; color: #333; font-weight: 500; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.msg-desc { font-size: 11px; color: #bbb; margin-top: 4px; }
.msg-time { font-size: 10px; color: #ccc; margin-top: 4px; }
.msg-tag { color: #fff; font-size: 10px; padding: 3px 8px; border-radius: 10px; flex-shrink: 0; }
</style>
```

- [ ] **Step 7.3: 提交**
```bash
git add src/components/messages/ && git commit -m "feat: add messages page components"
```

---

### Task 8: 我的组件

- [ ] **Step 8.1: 创建 src/components/profile/ProfileHeader.vue**

```vue
<!-- src/components/profile/ProfileHeader.vue -->
<script setup lang="ts">
import { useUserStore } from '../../stores/user'
const user = useUserStore()
</script>

<template>
  <div class="profile-header">
    <div class="profile-info">
      <div class="profile-avatar">👤</div>
      <div class="profile-text">
        <div class="profile-name">{{ user.name }}</div>
        <div class="profile-store">{{ user.storeName }} · {{ user.role }}</div>
      </div>
      <span class="edit-btn">编辑资料 →</span>
    </div>
    <div class="profile-details">
      <span>📱 {{ user.phone }}</span>
      <span>🆔 {{ user.idCard }}</span>
    </div>
  </div>
</template>

<style scoped>
.profile-header {
  background: linear-gradient(135deg, #1677ff, #4096ff, #69b1ff);
  padding: 24px 16px 28px; border-radius: 0 0 20px 20px;
}
.profile-info { display: flex; align-items: center; gap: 14px; }
.profile-avatar {
  width: 56px; height: 56px; border-radius: 50%; background: rgba(255,255,255,0.25);
  display: flex; align-items: center; justify-content: center; font-size: 28px;
  border: 2px solid rgba(255,255,255,0.4); flex-shrink: 0;
}
.profile-text { flex: 1; }
.profile-name { font-size: 18px; color: #fff; font-weight: 700; }
.profile-store { font-size: 12px; color: rgba(255,255,255,0.7); margin-top: 4px; }
.edit-btn {
  background: rgba(255,255,255,0.2); border-radius: 16px;
  padding: 6px 14px; color: #fff; font-size: 11px;
}
.profile-details { display: flex; gap: 16px; margin-top: 16px; font-size: 11px; color: rgba(255,255,255,0.7); }
</style>
```

- [ ] **Step 8.2: 创建 src/components/profile/CreditScore.vue**

```vue
<!-- src/components/profile/CreditScore.vue -->
<script setup lang="ts">
import { useUserStore } from '../../stores/user'
const user = useUserStore()

function scoreDeg(score: number) { return (score / 850) * 360 }
</script>

<template>
  <div class="credit-card">
    <div class="credit-top">
      <span class="credit-title">🌟 信用分</span>
      <span class="credit-link">信用记录 →</span>
    </div>
    <div class="credit-main">
      <div class="score-ring" :style="{ background: 'conic-gradient(#52c41a 0deg, #52c41a ' + scoreDeg(user.creditScore) + 'deg, #f0f0f0 ' + scoreDeg(user.creditScore) + 'deg)' }">
        <div class="score-inner">
          <div class="score-value">{{ user.creditScore }}</div>
          <div class="score-level">良好</div>
        </div>
      </div>
      <div class="score-meta">
        <div class="meta-row"><span>全国排名</span><span class="meta-val">TOP {{ user.creditRank }}</span></div>
        <div class="meta-row"><span>较上月</span><span class="meta-val up">↑ {{ user.creditChange }}分</span></div>
      </div>
    </div>
    <div class="benefits-title">专属权益</div>
    <div class="benefits-grid">
      <div v-for="b in user.benefits" :key="b.name"
        class="benefit-item" :class="{ enabled: b.enabled, disabled: !b.enabled }">
        <span :style="{ opacity: b.enabled ? 1 : 0.4 }">{{ b.enabled ? '✅' : '🔒' }}</span>
        <div>
          <div class="benefit-name">{{ b.name }}</div>
          <div class="benefit-status">{{ b.enabled ? '已开通' : (b.requiredScore + '分可开通') }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.credit-card {
  background: #fff; border-radius: 12px; padding: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08); margin: -10px 16px 12px; position: relative; z-index: 1;
}
.credit-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.credit-title { font-size: 14px; font-weight: 600; color: #333; }
.credit-link { font-size: 11px; color: #1677ff; }
.credit-main { display: flex; align-items: center; gap: 12px; margin-bottom: 14px; }
.score-ring {
  width: 72px; height: 72px; border-radius: 50%; display: flex; align-items: center; justify-content: center;
}
.score-inner {
  width: 56px; height: 56px; border-radius: 50%; background: #fff;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
}
.score-value { font-size: 22px; font-weight: 700; color: #52c41a; }
.score-level { font-size: 9px; color: #999; }
.score-meta { flex: 1; }
.meta-row { font-size: 11px; color: #666; display: flex; justify-content: space-between; margin-bottom: 8px; }
.meta-val { color: #1677ff; font-weight: 600; }
.meta-val.up { color: #52c41a; }
.benefits-title { font-size: 12px; font-weight: 600; color: #333; margin-bottom: 8px; }
.benefits-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.benefit-item { border-radius: 8px; padding: 10px; display: flex; align-items: center; gap: 6px; }
.benefit-item.enabled { background: #f6ffed; border: 1px solid #d9f7be; }
.benefit-item.disabled { background: #fafafa; border: 1px solid #f0f0f0; }
.benefit-name { font-size: 11px; font-weight: 500; }
.benefit-item.enabled .benefit-name { color: #333; }
.benefit-item.disabled .benefit-name { color: #bbb; }
.benefit-status { font-size: 9px; }
.benefit-item.enabled .benefit-status { color: #999; }
.benefit-item.disabled .benefit-status { color: #ccc; }
</style>
```

- [ ] **Step 8.3: 创建 src/components/profile/WalletCard.vue**

```vue
<!-- src/components/profile/WalletCard.vue -->
<script setup lang="ts">
import { useUserStore } from '../../stores/user'
const user = useUserStore()
</script>

<template>
  <div class="wallet-card">
    <div class="wallet-top">
      <span class="wallet-title">💳 我的钱包</span>
      <span class="wallet-link">收支明细 →</span>
    </div>
    <div class="balance-area">
      <div class="balance-label">账户余额 (元)</div>
      <div class="balance-value">¥{{ user.balance.toLocaleString() }}</div>
    </div>
    <div class="wallet-actions">
      <div class="wallet-btn primary">提现</div>
      <div class="wallet-btn secondary">银行卡</div>
    </div>
  </div>
</template>

<style scoped>
.wallet-card {
  background: #fff; border-radius: 12px; padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04); margin: 0 16px 12px;
}
.wallet-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.wallet-title { font-size: 14px; font-weight: 600; color: #333; }
.wallet-link { font-size: 11px; color: #1677ff; }
.balance-area { text-align: center; padding: 12px 0; }
.balance-label { font-size: 11px; color: #999; }
.balance-value { font-size: 32px; font-weight: 700; color: #333; margin-top: 6px; }
.wallet-actions { display: flex; gap: 10px; }
.wallet-btn { flex: 1; border-radius: 8px; padding: 10px; text-align: center; font-size: 13px; font-weight: 500; }
.wallet-btn.primary { background: linear-gradient(135deg, #1677ff, #4096ff); color: #fff; }
.wallet-btn.secondary { background: #f0f5ff; color: #1677ff; }
</style>
```

- [ ] **Step 8.4: 创建 src/components/profile/AgreementList.vue**

```vue
<!-- src/components/profile/AgreementList.vue -->
<script setup lang="ts">
import { useUserStore } from '../../stores/user'
const user = useUserStore()

function statusStyle(status: string) {
  return status === 'signed'
    ? { text: '已签署', bg: '#f6ffed', color: '#52c41a' }
    : { text: '待签署', bg: '#fff7e6', color: '#fa8c16' }
}
</script>

<template>
  <div class="agreement-card">
    <div class="agreement-title">📄 我的协议</div>
    <div v-for="a in user.agreements" :key="a.name" class="agreement-item">
      <span class="agreement-name">{{ a.name }}</span>
      <span class="agreement-status" :style="{ background: statusStyle(a.status).bg, color: statusStyle(a.status).color }">
        {{ statusStyle(a.status).text }}
      </span>
    </div>
  </div>
</template>

<style scoped>
.agreement-card {
  background: #fff; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.04); margin: 0 16px 12px;
}
.agreement-title {
  padding: 14px 16px; font-size: 14px; font-weight: 600;
  color: #333; border-bottom: 1px solid #f5f5f5;
}
.agreement-item {
  padding: 13px 16px; display: flex; justify-content: space-between;
  align-items: center; border-bottom: 1px solid #f5f5f5;
}
.agreement-item:last-child { border-bottom: none; }
.agreement-name { font-size: 13px; color: #333; }
.agreement-status { font-size: 10px; padding: 2px 8px; border-radius: 4px; }
</style>
```

- [ ] **Step 8.5: 提交**
```bash
git add src/components/profile/ && git commit -m "feat: add profile page components"
```

---

### Task 9: 页面组装与 App.vue

- [ ] **Step 9.1: 创建 src/views/HomePage.vue**

```vue
<!-- src/views/HomePage.vue -->
<script setup lang="ts">
import GreetingHeader from '../components/home/GreetingHeader.vue'
import MonthlyBar from '../components/home/MonthlyBar.vue'
import KpiCardGrid from '../components/home/KpiCardGrid.vue'
import RankingList from '../components/home/RankingList.vue'
</script>

<template>
  <div class="home-page">
    <GreetingHeader>
      <MonthlyBar />
    </GreetingHeader>
    <KpiCardGrid />
    <div class="section">
      <RankingList />
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.home-page { background: #f0f2f5; min-height: 100vh; }
.section { padding: 14px 16px; }
.safe-bottom { height: 60px; }
</style>
```

- [ ] **Step 9.2: 创建 src/views/StorePage.vue**

```vue
<!-- src/views/StorePage.vue -->
<script setup lang="ts">
import { useUserStore } from '../stores/user'
import EntryGrid from '../components/store/EntryGrid.vue'
import QuickActions from '../components/store/QuickActions.vue'

const user = useUserStore()
</script>

<template>
  <div class="store-page">
    <div class="store-header">
      <span class="store-title">门店管理</span>
      <span class="store-name">{{ user.storeName }}</span>
    </div>
    <EntryGrid />
    <div class="section">
      <QuickActions />
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.store-page { background: #f0f2f5; min-height: 100vh; padding: 16px; }
.store-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.store-title { font-size: 18px; font-weight: 700; color: #333; }
.store-name { font-size: 11px; color: #999; }
.section { margin-top: 16px; }
.safe-bottom { height: 60px; }
</style>
```

- [ ] **Step 9.3: 创建 src/views/MessagesPage.vue**

```vue
<!-- src/views/MessagesPage.vue -->
<script setup lang="ts">
import { ref } from 'vue'
import MsgTabs from '../components/messages/MsgTabs.vue'
import MsgItem from '../components/messages/MsgItem.vue'

const activeTab = ref(0)

const todoItems = [
  { icon: '📋', iconBg: '#fff7e6', title: '商品上架申请待审核', desc: '张伟提交了3个新品上架申请', time: '10分钟前', tag: '待处理', tagColor: '#ff4d4f' },
  { icon: '🔄', iconBg: '#f0f5ff', title: '员工异动审批', desc: '李红申请调岗至朝阳旗舰店', time: '30分钟前', tag: '待处理', tagColor: '#ff4d4f' },
  { icon: '✅', iconBg: '#f6ffed', title: '合同续签审批', desc: '门店租赁合同即将到期，需续签审批', time: '1小时前', tag: '即将到期', tagColor: '#fa8c16' }
]

const noticeItems = [
  { icon: '🔔', iconBg: '#f0f5ff', title: '系统升级通知', desc: '平台将于5月15日凌晨进行系统升级', time: '2小时前', tag: '系统', tagColor: '#1677ff' },
  { icon: '📈', iconBg: '#f6ffed', title: '业绩提醒', desc: '本月业绩目标已完成85%，继续加油！', time: '5小时前', tag: '业绩', tagColor: '#52c41a' }
]

const taskItems = [
  { icon: '📝', iconBg: '#fff7e6', title: '完成本月经营报表', desc: '请于5月20日前提交本月经营数据', time: '1天前', tag: '进行中', tagColor: '#1677ff' }
]
</script>

<template>
  <div class="messages-page">
    <MsgTabs v-model:active="activeTab" />
    <div class="msg-list">
      <template v-if="activeTab === 0">
        <div class="group-label">待审核事项</div>
        <MsgItem v-for="item in todoItems.slice(0, 2)" :key="item.title" v-bind="item" />
        <div class="group-label">待处理审批</div>
        <MsgItem v-for="item in todoItems.slice(2)" :key="item.title" v-bind="item" />
      </template>
      <template v-if="activeTab === 1">
        <div class="group-label">系统通知</div>
        <MsgItem v-for="item in noticeItems" :key="item.title" v-bind="item" />
      </template>
      <template v-if="activeTab === 2">
        <div class="group-label">平台任务</div>
        <MsgItem v-for="item in taskItems" :key="item.title" v-bind="item" />
      </template>
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.messages-page { background: #f0f2f5; min-height: 100vh; }
.msg-list { padding: 12px 16px; }
.group-label { font-size: 11px; color: #999; margin-bottom: 8px; padding: 4px 0; }
.group-label + .group-label { margin-top: 16px; }
.safe-bottom { height: 60px; }
</style>
```

- [ ] **Step 9.4: 创建 src/views/ProfilePage.vue**

```vue
<!-- src/views/ProfilePage.vue -->
<script setup lang="ts">
import ProfileHeader from '../components/profile/ProfileHeader.vue'
import CreditScore from '../components/profile/CreditScore.vue'
import WalletCard from '../components/profile/WalletCard.vue'
import AgreementList from '../components/profile/AgreementList.vue'
</script>

<template>
  <div class="profile-page">
    <ProfileHeader />
    <CreditScore />
    <WalletCard />
    <AgreementList />
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.profile-page { background: #f0f2f5; min-height: 100vh; }
.safe-bottom { height: 60px; }
</style>
```

- [ ] **Step 9.5: 改造 src/App.vue**

```vue
<!-- src/App.vue -->
<script setup lang="ts">
import { watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useTabbarStore } from './stores/tabbar'

const router = useRouter()
const route = useRoute()
const tabbar = useTabbarStore()

watch(() => route.meta.tabIndex, (val) => {
  if (typeof val === 'number') tabbar.setActive(val)
}, { immediate: true })

function onTabChange(index: number) {
  tabbar.setActive(index)
  const paths = ['/home', '/store', '/messages', '/profile']
  router.push(paths[index])
}
</script>

<template>
  <div class="app-container">
    <router-view />
    <van-tabbar :model-value="tabbar.active" @change="onTabChange" safe-area-inset-bottom>
      <van-tabbar-item icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item icon="shop-o">门店</van-tabbar-item>
      <van-tabbar-item icon="chat-o">消息</van-tabbar-item>
      <van-tabbar-item icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }
.app-container { min-height: 100vh; background: #f0f2f5; }
</style>
```

- [ ] **Step 9.6: 提交**
```bash
git add src/views/ src/App.vue && git commit -m "feat: assemble page views and App.vue with tabbar"
```

---

### Task 10: main.ts 入口配置

- [ ] **Step 10.1: 修改 src/main.ts**

```ts
// src/main.ts
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import 'vant/lib/index.css'
import './styles/variables.css'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.mount('#app')
```

- [ ] **Step 10.2: 修改 index.html title**

```html
<!-- index.html — 修改 title 标签 -->
<title>加盟商管理平台</title>
```

- [ ] **Step 10.3: 提交**
```bash
git add src/main.ts index.html && git commit -m "feat: configure main.ts entry with Pinia + Router"
```

---

### Task 11: 验证

- [ ] **Step 11.1: 启动开发服务器**

```bash
npm run dev
```

- [ ] **Step 11.2: 验证清单**

在浏览器中逐项验证：

1. [ ] URL 为 History 模式 (http://localhost:5173/home，无 # 号)
2. [ ] 默认进入 /home，首页标签激活，显示蓝色渐变头部
3. [ ] 4 个 KPI 卡片正确显示（营收/订单/客户/排名），各有独立配色
4. [ ] 门店排名列表显示金银铜勋章样式
5. [ ] 点击底部"门店"标签，切换到门店页，6 个功能入口 3×2 网格
6. [ ] 点击"消息"标签，Tab 切换（待办/通知/任务），列表显示角标和状态标签
7. [ ] 点击"我的"标签，显示个人信息、信用分环形图、钱包余额、协议列表
8. [ ] 标签栏始终固定在视口底部，页面内容可滚动
9. [ ] URL 路径随标签切换同步变化 (/home、/store、/messages、/profile)

- [ ] **Step 11.3: 修复问题 (如有)**

根据验证结果修复任何显示异常。检查点：
- 组件是否正确引入（unplugin-vue-components 按需加载 Vant 组件）
- 页面背景色是否正确 (#f0f2f5)
- 各组件 scoped 样式是否正常渲染

- [ ] **Step 11.4: 最终提交**

```bash
git add -A && git commit -m "chore: final verification and cleanup"
```

---

## 完成检查清单

- [ ] 4 个标签页均可正常切换
- [ ] 所有组件渲染正确，无控制台错误
- [ ] History 模式路由工作正常
- [ ] Pinia Store 状态在 Vue Devtools 中可见
- [ ] 移动端视口适配正常（375px 宽度测试）
