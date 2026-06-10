## Context

钱包中心页面已实现余额展示，但充值按钮为占位操作（toast"功能开发中"）。需实现充值提醒弹窗，通过 Vant `van-popup` 组件承载自定义内容，向加盟商展示白名单户名和银行转账信息。

技术约束：Vue 3 + Vant 4 + TypeScript，组件需与现有项目结构一致。

## Goals / Non-Goals

**Goals:**
- 点击充值按钮弹出充值提醒弹窗
- 弹窗展示白名单户名表格（斑马纹、无表头、居中）
- 弹窗展示银行转账信息，充值账号和账户名称支持一键复制
- 确定按钮关闭弹窗

**Non-Goals:**
- 后端 API 对接
- 真实支付/充值流程
- 白名单户名动态获取（本期硬编码）

## Decisions

**1. 弹窗容器选型：van-popup 而非 van-dialog**

van-dialog 的 message 插槽对复杂自定义内容（表格、复制按钮等交互）支持有限，van-popup (`position="center"` + `round`) 提供完整的内容区自由度，更适合当前场景。

**2. 组件封装：独立 RechargeDialog.vue**

弹窗内容包含表格布局、复制交互等独立逻辑，封装为独立组件避免 WalletPage 膨胀，也便于后续复用和测试。通过 `v-model:show` 双向绑定控制显隐。

**3. 复制功能：navigator.clipboard.writeText()**

纯前端 API，无需额外依赖。使用 Vant `showSuccessToast` 提供用户反馈。

**4. 数据：本期硬编码**

白名单户名和银行信息写死在组件中，后续可改为 props 传入或 API 获取，改动成本低。

## Risks / Trade-offs

- [navigator.clipboard 兼容性] → 非 HTTPS 环境下可能不可用，使用 toast 提示降级方案
- [白名单数据硬编码] → 变更需改代码发版，后续改为 API 获取
