## Context

当前 ProfilePage 直接展示 `WalletCard` 组件（含余额、提现、银行卡按钮）。需求是将钱包信息收敛到独立页面，ProfilePage 仅保留入口卡片。

技术栈：Vue 3 + Vant 4 + Vue Router 4 (History)，移动端 H5。

## Goals / Non-Goals

**Goals:**
- ProfilePage 用简洁入口卡片替代 WalletCard
- 新建 WalletPage 占位页面，为后续功能迭代预留空间
- 添加 `/wallet` 路由

**Non-Goals:**
- 钱包功能实现（余额、收支明细、银行卡、提现）
- 后端 API
- WalletCard 组件删除（保留但不引用）

## Decisions

| 决策 | 选择 | 理由 |
|------|------|------|
| 入口样式 | 黑色 80% 透明背景卡片 | 与其他白色卡片形成视觉对比，突出入口 |
| 说明文案颜色 | 半透明白 `rgba(255,255,255,0.65)` | 与黑色背景有足够对比度，阅读舒适 |
| 钱包页面导航 | `van-nav-bar` 无返回箭头 | 用户通过底部标签栏返回即可 |
| 路由鉴权 | `requiresAuth: true` | 钱包涉及敏感信息，必须登录后访问 |
| 标签栏 | 不在底部标签栏 | 钱包是二级页面，非一级导航 |

## Risks / Trade-offs

- WalletCard 组件保留但不再被引用 → 无风险，后续钱包页面可能复用其样式逻辑
- 入口卡片用纯黑背景可能与整体设计风格不完全统一 → 视觉上刻意形成差异化，突显入口
