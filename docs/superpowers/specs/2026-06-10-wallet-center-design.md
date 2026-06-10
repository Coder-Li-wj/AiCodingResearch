# 钱包中心 — 设计方案

> 日期：2026-06-10
> 状态：全栈实现，主页面 + 后端 API，子页面 toast 提示

---

## 1. 范围

基于「我的」页面钱包入口卡片，实现完整的钱包中心主页，包含后端 API 和数据库。

- 钱包中心主页（4 模块完整布局）
- 后端 2 张新表 + 1 个 API
- 子页面（我的账户/银行卡管理/收支汇总等）本次不做，点击 toast 提示

---

## 2. 页面布局

整体背景：蓝色渐变 `#3a7bd5 → #a0c8f8` 到 150px，下方 `#f1f1f1`。

### 模块1 — 余额卡片

- 整卡背景：蓝色→白色平滑渐变 `#7eb3f5 → #bedaf8 → #e8f0fa → #fff`
- 总余额：标签 18px 灰色，数值 36px 黑色加粗，右侧 👁 图标点击切换明文/`****`
- 下方三列并排（竖线分隔）：
  - 门店余额汇总 → 「一键提现」按钮（白底蓝边）
  - 充值账号余额 → 「提现到门店」按钮（白底蓝边）
  - 需充值汇总 + ⓘ → 「充值」按钮（蓝底白字），数值黑色
- 所有按钮宽度 `fit-content`

### 模块2 — 入口卡片

- 两个卡片并排：我的账户（浅红背景 `#fef5f5`）、银行卡管理（浅蓝背景 `#f0f5fe`）
- 左右结构：左侧标题 + 查看按钮（白底蓝边），右侧 icon
- icon 使用 https://remixicon.com 的 RiUserLine、RiBankCardLine

### 模块3 — 账户明细

- 白色卡片列表，每项包含：
  - 行1：门店名称（左）| 余额数值 + `>`（右），余额黑色加粗
  - 行2：需充值/元、待补缴/元 居中均匀分布，数值在标签下方
  - 行3：提现 / 账单明细 / 收支明细 两端对齐

### 模块4 — 说明

- 直接底部文字展示，无卡片容器
- 仅"说明"标题加粗，内容为 6 条术语解释

### 按钮交互

| 触发元素 | 行为 |
|----------|------|
| 👁 小眼睛 | 切换所有金额明文/`****` |
| ⓘ 图标 | toast：需充值汇总 = 门店总余额 + 充值账号余额 - 总待缴金额 |
| 模块1/2/3 所有按钮和跳转 | toast："功能开发中" |

---

## 3. 数据库

方案 A — 2 张新表，计算字段在 Service 层聚合。

```sql
CREATE TABLE wallet (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    recharge_balance DECIMAL(12,2) NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE store_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    wallet_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    store_name VARCHAR(100) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0,
    need_recharge DECIMAL(12,2) NOT NULL DEFAULT 0,
    pending_payment DECIMAL(12,2) NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

计算逻辑：
- **总余额** = `SUM(store_account.balance) + wallet.recharge_balance`
- **门店余额汇总** = `SUM(store_account.balance)`
- **需充值汇总** = `SUM(store_account.balance) + wallet.recharge_balance - SUM(store_account.pending_payment)`

种子数据：为 data.sql 中已有的测试用户（store_id=1 朝阳旗舰店，对应 sys_user 中第一条记录）创建 wallet 和 store_account 示例数据。wallet 关联 userId=1，store_account 关联 wallet_id=1，覆盖 store_id 1 和 2 两家店。

---

## 4. API

```
GET /api/wallet  →  钱包主页数据（鉴权：requiresAuth）
```

响应结构：

```json
{
  "walletId": 1,
  "rechargeBalance": 4380.50,
  "totalBalance": 52380.50,
  "storeBalanceTotal": 48000.00,
  "needRechargeTotal": 2500.00,
  "accounts": [
    {
      "id": 1,
      "storeName": "朝阳旗舰店",
      "balance": 28000.00,
      "needRecharge": 1200.00,
      "pendingPayment": 800.00
    }
  ]
}
```

后端分层：`WalletController` → `WalletService` → `WalletMapper` + `StoreAccountMapper`，沿用现有模式。

### 用户识别

当前 JWT 鉴权中 `getCurrentStoreId()` 从 `Authentication.credentials` 取的是 storeId。钱包按 userId 归属，识别链路：

```
JWT storeId → sys_user(storeId) → userId → wallet(userId)
```

在 Controller 中通过 `SysUserMapper` 查出当前用户，再查 wallet。

---

## 5. 前端

### 新增文件

| 文件 | 操作 |
|------|------|
| `front/src/stores/wallet.ts` | 新建 — 钱包状态管理 |
| `front/src/views/WalletPage.vue` | **重写** — 替换现有占位页 |

### 改动文件

| 文件 | 操作 |
|------|------|
| `front/src/views/ProfilePage.vue` | 钱包入口卡片中 emoji 替换为 remixicon |
| `front/src/router/index.ts` | 无改动（路由已存在） |

### useWalletStore

| 状态 | 类型 | 说明 |
|------|------|------|
| `walletData` | ref | API 响应数据 |
| `showAmount` | ref(true) | 金额显隐 |
| `loading` | ref | 加载态 |
| `fetchWallet()` | function | 调用 GET /api/wallet |

### 组件规范

- 使用 Vant UI 组件：`van-icon`、`van-toast`
- 使用 https://remixicon.com 图标（RiEyeLine、RiEyeOffLine、RiInformationLine、RiArrowRightSLine 等）
- 样式 scoped，CSS 变量使用项目已有 `variables.css`

### 金额显隐

- `showAmount` 为 true 时显示数值（保留 2 位小数）
- `showAmount` 为 false 时显示 `****`
- 仅前端切换，不请求后端

---

## 6. 非目标

- 我的账户、银行卡管理、门店收支汇总等子页面
- 提现、充值、账单明细、收支明细功能
- 金额显隐状态后端持久化
