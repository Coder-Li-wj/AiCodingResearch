## Why

钱包中心入口页面已创建（wallet-center-entry），但仍是占位状态。加盟商需要查看钱包余额、门店账户明细来管理资金，这是平台经营管理的核心需求。

## What Changes

- 实现钱包中心主页完整布局（余额卡片 + 入口卡片 + 账户明细列表 + 说明文本）
- 新增后端 2 张数据库表（wallet、store_account）及种子数据
- 新增 GET /api/wallet 接口，返回钱包余额和门店账户列表
- 前端 WalletPage.vue 重写，使用 remixicon 图标和 Vant UI 组件
- 金额显隐切换（小眼睛）+ 各按钮 toast 提示
- ProfilePage 钱包入口卡片 emoji 替换为 remixicon

## Capabilities

### New Capabilities

- `wallet-center-home`: 钱包中心主页 — 余额展示、账户明细列表、后端 API，子页面功能预留

### Modified Capabilities

<!-- No existing spec-level requirement changes -->

## Impact

- 后端：新增 WalletController、WalletService、WalletMapper、StoreAccountMapper；新增 Wallet、StoreAccount Entity；新增 DTO；数据库 schema/data SQL 扩展
- 前端：重写 WalletPage.vue，新建 useWalletStore，微调 ProfilePage.vue 入口卡片图标
- 数据：新增 wallet + store_account 表结构及种子数据
