# 完整榜单页面 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 首页点击"查看完整榜单"后跳转到 `/leaderboard` 页面，展示全部门店排名列表。

**Architecture:** 在 home store 中扩展 `allRankings` 数据，新建 `LeaderboardPage.vue` 视图组件，通过 Vue Router `<router-link>` 从首页 RankingList 组件跳转至新路由 `/leaderboard`。

**Tech Stack:** Vue 3 + TypeScript + Pinia + Vue Router

---

## 文件结构

| 文件 | 操作 | 职责 |
|---|---|---|
| `src/stores/home.ts` | 修改 | 新增 `allRankings` 数组（10 条以上门店排名数据） |
| `src/views/LeaderboardPage.vue` | 新建 | 完整榜单页面：固定标题栏 + 可滚动排名列表 |
| `src/router/index.ts` | 修改 | 新增 `/leaderboard` 路由配置 |
| `src/components/home/RankingList.vue` | 修改 | "查看完整榜单"改为 `<router-link>` |

---

### Task 1: 扩展 home store 数据

**Files:**
- Modify: `src/stores/home.ts`

- [ ] **Step 1: 新增 `allRankings` 数组**

在 `useHomeStore` 中，在 `rankings` 定义之后添加 `allRankings`：

```typescript
const allRankings = ref<RankingItem[]>([
  { rank: 1, name: '朝阳旗舰店', revenue: 68420 },
  { rank: 2, name: '海淀中心店', revenue: 52300 },
  { rank: 3, name: '西城主力店', revenue: 38900 },
  { rank: 4, name: '东城社区店', revenue: 35200 },
  { rank: 5, name: '南苑新店', revenue: 28150 },
  { rank: 6, name: '丰台万达店', revenue: 25600 },
  { rank: 7, name: '通州新城店', revenue: 23800 },
  { rank: 8, name: '昌平回龙观店', revenue: 21200 },
  { rank: 9, name: '大兴天宫院店', revenue: 18900 },
  { rank: 10, name: '石景山万达店', revenue: 16500 },
  { rank: 11, name: '顺义中央店', revenue: 14200 },
  { rank: 12, name: '房山长阳店', revenue: 12100 }
])
```

然后在 return 语句的导出对象中，在 `rankings` 之后添加：

```typescript
allRankings
```

最终 `home.ts` 完整文件如下：

```typescript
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

  const allRankings = ref<RankingItem[]>([
    { rank: 1, name: '朝阳旗舰店', revenue: 68420 },
    { rank: 2, name: '海淀中心店', revenue: 52300 },
    { rank: 3, name: '西城主力店', revenue: 38900 },
    { rank: 4, name: '东城社区店', revenue: 35200 },
    { rank: 5, name: '南苑新店', revenue: 28150 },
    { rank: 6, name: '丰台万达店', revenue: 25600 },
    { rank: 7, name: '通州新城店', revenue: 23800 },
    { rank: 8, name: '昌平回龙观店', revenue: 21200 },
    { rank: 9, name: '大兴天宫院店', revenue: 18900 },
    { rank: 10, name: '石景山万达店', revenue: 16500 },
    { rank: 11, name: '顺义中央店', revenue: 14200 },
    { rank: 12, name: '房山长阳店', revenue: 12100 }
  ])

  return {
    todayRevenue, todayOrders, todayCustomers, storeRank,
    revenueChange, ordersChange, customersChange, rankChange,
    monthRevenue, monthOrders, monthRank, rankings, allRankings
  }
})
```

- [ ] **Step 2: 验证 TypeScript 编译通过**

```bash
npx vue-tsc --noEmit
```

Expected: 无错误输出（如同改动前一样）。

- [ ] **Step 3: Commit**

```bash
git add src/stores/home.ts
git commit -m "feat: add allRankings data to home store for full leaderboard"
```

---

### Task 2: 创建完整榜单页面视图

**Files:**
- Create: `src/views/LeaderboardPage.vue`

- [ ] **Step 1: 创建 LeaderboardPage.vue**

```vue
<script setup lang="ts">
import { useHomeStore } from '../stores/home'
import { useRouter } from 'vue-router'

const home = useHomeStore()
const router = useRouter()

const medalColors = ['#ffd700', '#c0c0c0', '#cd7f32']

function medalStyle(i: number) {
  if (i < 3) return { background: 'linear-gradient(135deg, ' + medalColors[i] + ', ' + medalColors[i] + 'cc)' }
  return { background: '#f0f0f0', color: '#999' }
}

function goBack() {
  router.back()
}
</script>

<template>
  <div class="leaderboard-page">
    <div class="leaderboard-header">
      <span class="back-btn" @click="goBack">&lt; 返回</span>
      <span class="leaderboard-title">完整榜单</span>
      <span class="placeholder"></span>
    </div>
    <div class="leaderboard-list">
      <div v-for="(item, index) in home.allRankings" :key="item.rank"
        class="ranking-item" :class="{ 'last-item': index === home.allRankings.length - 1 }">
        <span class="rank-badge" :style="medalStyle(index)">{{ item.rank }}</span>
        <span class="rank-name">{{ item.name }}</span>
        <span class="rank-revenue">¥{{ item.revenue.toLocaleString() }}</span>
      </div>
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.leaderboard-page { background: #fff; min-height: 100vh; }
.leaderboard-header {
  position: sticky; top: 0; z-index: 10;
  display: flex; align-items: center; justify-content: space-between;
  height: 44px; padding: 0 16px;
  background: #fff; border-bottom: 1px solid #f0f0f0;
}
.back-btn { font-size: 14px; color: #1677ff; cursor: pointer; }
.leaderboard-title { font-size: 16px; font-weight: 600; color: #333; }
.placeholder { width: 44px; }
.leaderboard-list { padding: 0 16px; }
.ranking-item {
  display: flex; align-items: center; padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}
.ranking-item.last-item { border-bottom: none; }
.rank-badge {
  width: 24px; height: 24px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 11px; color: #fff; font-weight: 700; flex-shrink: 0;
}
.rank-name { flex: 1; margin-left: 12px; font-size: 14px; color: #333; }
.rank-revenue { font-size: 14px; font-weight: 600; color: #1677ff; }
.safe-bottom { height: 20px; }
</style>
```

- [ ] **Step 2: 验证 TypeScript 编译通过**

```bash
npx vue-tsc --noEmit
```

Expected: 无错误输出。

- [ ] **Step 3: Commit**

```bash
git add src/views/LeaderboardPage.vue
git commit -m "feat: add LeaderboardPage view with full ranking list"
```

---

### Task 3: 新增 /leaderboard 路由

**Files:**
- Modify: `src/router/index.ts`

- [ ] **Step 1: 添加 leaderboard 路由**

在 `routes` 数组中，在 home 路由之后添加 leaderboard 路由。

`src/router/index.ts` 修改后完整内容：

```typescript
import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/home' },
  { path: '/home', name: 'Home', component: () => import('../views/HomePage.vue'), meta: { tabIndex: 0, title: '首页' } },
  { path: '/leaderboard', name: 'Leaderboard', component: () => import('../views/LeaderboardPage.vue'), meta: { title: '完整榜单' } },
  { path: '/store', name: 'Store', component: () => import('../views/StorePage.vue'), meta: { tabIndex: 1, title: '门店' } },
  { path: '/messages', name: 'Messages', component: () => import('../views/MessagesPage.vue'), meta: { tabIndex: 2, title: '消息' } },
  { path: '/profile', name: 'Profile', component: () => import('../views/ProfilePage.vue'), meta: { tabIndex: 3, title: '我的' } }
]

const router = createRouter({ history: createWebHistory(), routes })
export default router
```

- [ ] **Step 2: 验证 TypeScript 编译通过**

```bash
npx vue-tsc --noEmit
```

Expected: 无错误输出。

- [ ] **Step 3: Commit**

```bash
git add src/router/index.ts
git commit -m "feat: add /leaderboard route"
```

---

### Task 4: RankingList 添加跳转链接

**Files:**
- Modify: `src/components/home/RankingList.vue`

- [ ] **Step 1: 将"查看完整榜单"改为 `<router-link>`**

将 `<span class="ranking-more">查看完整榜单 →</span>` 替换为 `<router-link to="/leaderboard" class="ranking-more">查看完整榜单 →</router-link>`。

`src/components/home/RankingList.vue` 修改后完整 template：

```vue
<template>
  <div class="ranking-card">
    <div class="ranking-title">
      <span>门店排名详情</span>
      <router-link to="/leaderboard" class="ranking-more">查看完整榜单 →</router-link>
    </div>
    <div v-for="(item, index) in home.rankings" :key="item.rank"
      class="ranking-item" :class="{ 'last-item': index === home.rankings.length - 1 }">
      <span class="rank-badge" :style="medalStyle(index)">{{ item.rank }}</span>
      <span class="rank-name">{{ item.name }}</span>
      <span class="rank-revenue">¥{{ item.revenue.toLocaleString() }}</span>
    </div>
  </div>
</template>
```

不需要修改 `<script setup>` 或 `<style>` 部分——`<router-link>` 由 Vue Router 全局注册，且已有 `.ranking-more` 样式无需调整。

- [ ] **Step 2: 验证 TypeScript 编译通过**

```bash
npx vue-tsc --noEmit
```

Expected: 无错误输出。

- [ ] **Step 3: 启动开发服务器手动验证**

```bash
npx vite --host 0.0.0.0
```

打开浏览器：
1. 确认首页底部榜单卡片显示"查看完整榜单 →"链接（蓝色可点击样式）
2. 点击"查看完整榜单 →"，确认跳转到 `/leaderboard` 页面
3. 确认完整榜单页面展示 12 条门店数据，前三名有金/银/铜徽章
4. 点击"< 返回"，确认回到首页
5. 确认首页榜单卡片仍显示 Top 5

- [ ] **Step 4: Commit**

```bash
git add src/components/home/RankingList.vue
git commit -m "feat: link RankingList 'view full' to /leaderboard via router-link"
```

---

## 自检清单

| 检查项 | 状态 |
|---|---|
| Spec 覆盖：完整榜单页面展示（查看、返回、滚动） | Task 2 |
| Spec 覆盖：首页链接跳转 | Task 4 |
| Spec 覆盖：前三名金/银/铜徽章 | Task 2（复用 Task 1 现有逻辑） |
| Spec 覆盖：营收格式化显示 | Task 2（toLocaleString） |
| Design 决策：使用 `<router-link>` | Task 4 |
| Design 决策：数据在 home store | Task 1 |
| Design 决策：固定标题栏 + router.back() | Task 2 |
| 无 placeholder/TODO | ✅ |
| 类型一致性：`RankingItem` 接口未改动 | ✅ |
