# 加盟商管理平台 — 整体设计方案

> 日期：2026-05-12
> 技术栈：Vue 3 + Vite + Vue Router 4 (History) + Vant UI 4 + Pinia
> 平台：移动端 H5
> 方案：A — 轻量卡片式

---

## 1. 项目定位

面向加盟商的管理平台，为加盟店管理者提供经营数据查看、门店业务管理、消息待办处理、个人中心等一站式服务。

### 用户角色

- **加盟商/店长**：管理单个门店的经营者

### MVP 范围

| 标签 | 定位 | 核心内容 |
|------|------|----------|
| 首页 | 经营数据看板 | 今日营收、订单数、客户数、门店排名 |
| 门店 | 功能入口聚合 | 商品管理、订单管理、员工管理、资质管理、合同管理、异动管理 |
| 消息 | 待办与消息中心 | 待办（审核/审批）、通知（系统/业绩/活动）、任务（平台下发） |
| 我的 | 个人中心 | 信用分（分数/排名/记录/权益）、钱包（余额/提现/明细/银行卡）、协议、个人信息 |

---

## 2. 信息架构

```
App.vue
├── RouterView (页面容器)
├── Tabbar (底部标签栏，固定在视口底部)
│
├── /home → HomePage
│   ├── GreetingHeader (问候语 + 日期 + 门店名)
│   ├── MonthlySummaryBar (本月营收/订单/排名概览)
│   ├── KpiCardGrid (今日营收 / 订单数 / 客户数 / 门店排名)
│   └── RankingList (门店排名详情列表)
│
├── /store → StorePage
│   ├── PageHeader (门店管理 + 当前门店名)
│   ├── EntryGrid (6 个功能入口：商品/订单/员工/资质/合同/异动管理)
│   └── QuickActions (快捷操作：营业报表/活动报名/公告通知)
│
├── /messages → MessagesPage
│   ├── MsgTabs (待办 | 通知 | 任务)
│   └── MsgList (消息列表，按分类分组)
│       ├── MsgItem (图标 + 标题 + 描述 + 时间 + 状态标签)
│
├── /profile → ProfilePage
│   ├── ProfileHeader (头像 + 姓名 + 门店 + 手机号 + 身份证)
│   ├── CreditScoreCard (信用分环图 + 排名 + 权益列表)
│   ├── WalletCard (余额 + 提现/银行卡按钮)
│   └── AgreementList (协议列表 + 签署状态)
│
└── Pinia Stores
    ├── useTabbarStore (当前激活标签索引)
    ├── useHomeStore (首页经营数据)
    └── useUserStore (用户信息 + 信用分 + 钱包)
```

### 路由表

| 路径 | 页面组件 | 标签栏 |
|------|----------|--------|
| `/home` | HomePage | 首页 |
| `/store` | StorePage | 门店 |
| `/messages` | MessagesPage | 消息 |
| `/profile` | ProfilePage | 我的 |
| `/` | Redirect → `/home` | — |

路由模式：History（无 `#` 符号）

---

## 3. 页面设计

### 3.1 首页 — 经营数据看板

**区域结构（从上到下）：**

1. **顶部渐变背景区**（蓝色渐变 #1677ff → #69b1ff）
   - 问候语：动态 "早上好/下午好/晚上好，{姓名}"
   - 日期 + 门店名称
   - 头像（圆形，半透明白色边框）
   - 本月概览条：本月营收 / 本月订单 / 本月排名（半透明底，白色文字）

2. **KPI 指标卡片区**（2×2 网格）
   - 每张卡片：彩色顶部边框 + 渐变图标 + 指标名称 + 数值 + 环比趋势标签
   - 4 个指标各分配独立颜色：
     - 今日营收：蓝色 (#1677ff) | 图标 💰
     - 订单数：绿色 (#52c41a) | 图标 📋
     - 客户数：橙色 (#fa8c16) | 图标 👥
     - 门店排名：紫色 (#722ed1) | 图标 🏆
   - 环比标签：上涨绿色底，下跌橙色底

3. **门店排名详情卡片**
   - 标题行："门店排名详情" + "查看完整榜单 →" 链接
   - 排名列表，前三名使用金银铜勋章样式（#ffd700 / #c0c0c0 / #cd7f32）
   - 每项显示：排名数字、门店名、营收金额

**交互：** 点击排名卡片 → 跳转完整排名页面（后续迭代）

### 3.2 门店 — 功能入口聚合

**区域结构（从上到下）：**

1. **页面标题栏**："门店管理" + 当前门店名

2. **功能入口网格**（3×2，6 个入口）
   - 每个入口：圆角图标（48px，渐变背景）+ 功能名称
   - 各入口独立配色：
     - 商品管理：蓝色 | 📦
     - 订单管理：绿色 | 📋
     - 员工管理：橙色 | 👥
     - 资质管理：紫色 | 📜
     - 合同管理：粉色 | 📝
     - 异动管理：青色 | 🔄

3. **快捷操作区**
   - 横向 3 列：营业报表(绿) / 活动报名(橙) / 公告通知(蓝)
   - 浅色底 + 彩色边框 + 小图标

**交互：** 点击入口 → 跳转对应功能页面（后续迭代）

### 3.3 消息 — 待办中心

**区域结构（从上到下）：**

1. **分类 Tab 栏**（粘性定位）
   - 三个 Tab：待办 | 通知 | 任务
   - 每个 Tab 显示未读角标（红色数字）
   - 当前激活 Tab 底部蓝色指示线

2. **消息列表**（按分类分组）
   - 组标题："待审核事项"、"待处理审批" 等
   - 每条消息：左侧类型图标 + 标题 + 描述文字 + 相对时间 + 右侧状态标签
   - 状态标签类型：
     - 红色 "待处理" — 需要立即操作
     - 橙色 "即将到期" — 有时间限制
     - 蓝色 "进行中" — 任务类

**交互：** 点击消息 → 跳转详情/处理页（后续迭代）

### 3.4 我的 — 个人中心

**区域结构（从上到下）：**

1. **个人信息头部**（蓝色渐变）
   - 头像（圆形）+ 姓名 + 门店名 + 角色
   - 手机号（脱敏）+ 身份证号（脱敏）
   - "编辑资料 →" 按钮

2. **信用分卡片**（白色，向上偏移覆盖渐变区）
   - 环形得分图（conic-gradient 实现）+ 分数 + 评级
   - 全国排名 + 较上月变化
   - 专属权益 2×2 网格：
     - 已开通：绿色底 + ✅ + 权益名称 + "已开通"
     - 未开通：灰色底 + 🔒 (半透明) + 权益名称 + "X分可开通"

3. **钱包卡片**
   - 账户余额（大字突出）
   - 两个操作按钮：提现（渐变蓝色） / 银行卡（浅色底）

4. **协议列表**
   - 行项：协议名称 + 签署状态标签
   - 状态：已签署（绿色）、待签署（橙色）

**交互：** 点击信用分 → 信用详情页；点击提现/银行卡 → 对应操作页（后续迭代）

---

## 4. 组件树

```
src/
├── App.vue
├── main.ts
├── router/index.ts
├── stores/
│   ├── tabbar.ts          # useTabbarStore
│   ├── home.ts            # useHomeStore
│   └── user.ts            # useUserStore
├── views/
│   ├── HomePage.vue
│   ├── StorePage.vue
│   ├── MessagesPage.vue
│   └── ProfilePage.vue
├── components/
│   ├── common/
│   │   └── PageShell.vue       # 页面通用容器
│   ├── home/
│   │   ├── GreetingHeader.vue  # 问候语头部
│   │   ├── MonthlyBar.vue      # 本月概览条
│   │   ├── KpiCard.vue         # 单个KPI卡片
│   │   ├── KpiCardGrid.vue     # KPI 2×2网格
│   │   └── RankingList.vue     # 门店排名列表
│   ├── store/
│   │   ├── EntryIcon.vue       # 单个功能入口图标
│   │   ├── EntryGrid.vue       # 功能入口网格
│   │   └── QuickActions.vue    # 快捷操作区
│   ├── messages/
│   │   ├── MsgTabs.vue         # 分类Tab栏
│   │   └── MsgItem.vue         # 单条消息
│   └── profile/
│       ├── ProfileHeader.vue   # 个人信息头部
│       ├── CreditScore.vue     # 信用分卡片
│       ├── WalletCard.vue      # 钱包卡片
│       └── AgreementList.vue   # 协议列表
└── styles/
    └── variables.css           # CSS 变量（品牌色、间距等）
```

---

## 5. 状态管理设计

### useTabbarStore

```ts
// stores/tabbar.ts
interface TabbarState {
  active: number  // 0-3，当前激活标签索引
}
```

### useHomeStore

```ts
// stores/home.ts
interface HomeState {
  todayRevenue: number       // 今日营收
  todayOrders: number        // 订单数
  todayCustomers: number     // 客户数
  storeRank: number          // 门店排名
  revenueChange: number      // 营收环比（百分比）
  ordersChange: number       // 订单环比
  customersChange: number    // 客户环比
  rankChange: number         // 排名变化
  monthRevenue: number       // 本月营收
  monthOrders: number        // 本月订单
  rankings: RankingItem[]    // 排名列表
}
```

### useUserStore

```ts
// stores/user.ts
interface UserState {
  name: string
  avatar: string
  storeName: string
  role: string
  phone: string
  idCard: string
  creditScore: number
  creditRank: number
  balance: number
  benefits: BenefitItem[]
  agreements: AgreementItem[]
}
```

---

## 6. 设计决策汇总

| 决策项 | 选择 | 理由 |
|--------|------|------|
| 整体风格 | 轻量卡片式 | Vant 原生支持，开发效率高，视觉清晰 |
| 首页布局 | 渐变头部 + 2×2 KPI 网格 + 排名列表 | 品牌感强，数据突出一目了然 |
| 门店布局 | 3×2 图标网格 + 快捷操作 | 6 个入口均匀分布，快捷区补充高频操作 |
| 消息结构 | 顶部 3 Tab + 分组列表 | 分类清晰，待办/通知/任务分别管理 |
| 个人中心 | 卡片纵向堆叠 | 每块信息独立，层次分明 |
| 配色策略 | 每项功能独立色系 | 视觉区分明显，用户可快速定位 |
| KPI 环比 | 彩色标签（绿涨橙跌） | 一眼识别经营趋势 |
| 信用分 | 环形仪表盘 | 直观展示分数等级 |
| 权益列表 | 已开通/未开通分色 | 激励用户提升信用分 |

---

## 7. 非目标（本期不做）

- 登录/鉴权系统
- 后端 API 对接（使用 Mock 数据）
- ECharts 图表
- 各功能入口的二级页面
- 消息推送
- 提现/支付功能实现
