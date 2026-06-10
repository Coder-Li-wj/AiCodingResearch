## Why

钱包中心页面充值按钮目前仅 toast 提示"功能开发中"，需实现充值提醒弹窗，向加盟商展示白名单户名和银行转账信息，引导用户完成线下充值打款。

## What Changes

- 新增充值提醒弹窗组件 `RechargeDialog.vue`，点击充值按钮弹出
- 弹窗展示白名单户名表格（斑马纹、无表头、单元格居中）
- 弹窗展示银行转账信息（充值账号、账户名称支持点击复制）
- WalletPage 充值按钮事件从占位 toast 改为打开弹窗

## Capabilities

### New Capabilities
- `wallet-recharge-dialog`: 充值提醒弹窗，展示白名单户名、银行转账信息，支持复制账号和账户名称

### Modified Capabilities
<!-- 无现有规格需求变更 -->

## Impact

- 新增：`front/src/components/wallet/RechargeDialog.vue`
- 修改：`front/src/views/WalletPage.vue`（引入组件、替换充值按钮事件）
- 新增测试：RechargeDialog 组件测试、WalletPage 测试更新
