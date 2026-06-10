# 钱包中心入口 — 设计方案

> 日期：2026-06-09
> 状态：入口先实现，页面内容后续迭代

---

## 1. 范围

- 「我的」页面将现有 `WalletCard` 替换为简洁入口
- 新建 `WalletPage` 占位页面
- 添加 `/wallet` 路由

## 2. ProfilePage 入口

替换现有 `WalletCard` 组件为钱包中心入口卡片：

- 卡片背景：黑色 80% 透明度（`rgba(0, 0, 0, 0.8)`）
- 标题：「💳 钱包中心」，白色文字，右侧箭头
- 说明文案：「账户和银行卡都在这里管理啦~」，半透明白色（`rgba(255,255,255,0.65)`），确保与深色背景有足够对比
- 点击跳转 `/wallet`

## 3. WalletPage 占位页

- `van-nav-bar` 顶部导航，标题「钱包中心」，无返回箭头
- 内容区域预留，后续迭代补充功能

## 4. 路由

| 路径 | 页面 | 鉴权 | 标签栏 |
|------|------|------|--------|
| `/wallet` | WalletPage | requiresAuth | 否 |

## 5. 改动文件

| 文件 | 操作 |
|------|------|
| `front/src/views/ProfilePage.vue` | 移除 `WalletCard` 导入和使用，替换为入口卡片 |
| `front/src/views/WalletPage.vue` | 新建 — 占位页面 |
| `front/src/router/index.ts` | 新增 `/wallet` 路由 |

## 6. 非目标

- 钱包功能实现（余额、收支明细、银行卡、提现）
- 后端 API
