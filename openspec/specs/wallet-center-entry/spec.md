## ADDED Requirements

### Requirement: 钱包中心入口卡片

在「我的」页面中，系统 SHALL 显示钱包中心入口卡片，替代原有的 WalletCard 组件。

入口卡片规格：
- 背景色：`rgba(0, 0, 0, 0.8)`（黑色 80% 透明度）
- 标题：「💳 钱包中心」，白色文字，右侧箭头图标
- 说明文案：「账户和银行卡都在这里管理啦~」，文字颜色 `rgba(255, 255, 255, 0.65)`
- 圆角卡片样式，与页面其他卡片保持一致的间距

#### Scenario: 显示钱包中心入口

- **WHEN** 用户导航至「我的」标签页
- **THEN** 页面显示黑色半透明入口卡片，包含标题、说明文案和箭头图标

#### Scenario: 点击入口跳转

- **WHEN** 用户点击钱包中心入口卡片
- **THEN** 系统导航至 `/wallet` 路由

### Requirement: 钱包中心占位页面

系统 SHALL 提供钱包中心占位页面 `WalletPage.vue`。

页面规格：
- 顶部 `van-nav-bar`，标题「钱包中心」，左侧无返回箭头
- 内容区域为空，留待后续迭代

#### Scenario: 访问钱包中心页面

- **WHEN** 用户导航至 `/wallet`
- **THEN** 显示标题为「钱包中心」的页面，内容区域为空

### Requirement: 钱包中心路由

系统 SHALL 在路由表中注册 `/wallet` 路径。

路由配置：
- 路径：`/wallet`
- 组件：`WalletPage`（懒加载）
- 鉴权：`requiresAuth: true`
- 标签栏：不显示

#### Scenario: 未登录访问钱包页面

- **WHEN** 未登录用户访问 `/wallet`
- **THEN** 系统重定向至登录页面

#### Scenario: 已登录访问钱包页面

- **WHEN** 已登录用户访问 `/wallet`
- **THEN** 系统显示钱包中心页面
