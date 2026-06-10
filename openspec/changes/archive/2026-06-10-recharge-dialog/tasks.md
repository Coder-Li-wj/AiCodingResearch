## 1. 充值弹窗组件

- [ ] 1.1 新建 `front/src/components/wallet/RechargeDialog.vue`，使用 van-popup（position="center" round），实现弹窗标题"充值提醒"居中加粗、提示文本 #999、白名单表格（斑马纹、无表头、居中、第一列加粗）、银行转账信息（灰色复制 icon + 剪贴板复制 + toast 反馈）、底部单按钮"确定"铺满关闭弹窗
- [ ] 1.2 白名单户名和银行信息本期硬编码在组件内

## 2. WalletPage 集成

- [ ] 2.1 修改 `front/src/views/WalletPage.vue`，引入 RechargeDialog 组件，新增 `showRechargeDialog` ref，充值按钮 @click 替换为 `showRechargeDialog = true`

## 3. 测试

- [ ] 3.1 新建 `front/src/components/wallet/__tests__/RechargeDialog.test.ts`，覆盖：弹窗显隐、白名单表格渲染、复制按钮点击、确定按钮关闭
- [ ] 3.2 更新 `front/src/views/__tests__/WalletPage.test.ts`，新增测试：充值按钮点击后弹窗出现

## 4. 验证

- [ ] 4.1 运行 `cd front && npx vitest run`，确认所有测试通过
