## Why

当前「我的」页面直接展示了钱包卡片（余额、提现、银行卡），信息密度过高。需要将其简化为钱包中心入口，降低页面复杂度，钱包相关功能集中到独立页面管理。

## What Changes

- 「我的」页面移除 `WalletCard` 组件，替换为钱包中心入口卡片（黑色半透明背景 + 引导文案）
- 新建 `WalletPage` 占位页面，后续迭代补充钱包功能
- 新增 `/wallet` 路由（需登录鉴权，不在底部标签栏）

## Capabilities

### New Capabilities

- `wallet-center-entry`: 钱包中心入口卡片（ProfilePage）及钱包中心占位页面（WalletPage），含路由配置

### Modified Capabilities

- `profile-page`: 移除 WalletCard 组件展示，改为钱包中心入口卡片

## Impact

- 前端：`ProfilePage.vue`、`WalletPage.vue`（新建）、`router/index.ts`
- 不影响后端 API
- 不影响现有 Store 数据
