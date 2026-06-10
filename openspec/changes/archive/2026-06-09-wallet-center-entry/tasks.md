## 1. 钱包中心入口

- [ ] 1.1 ProfilePage 移除 WalletCard 导入和使用，替换为钱包中心入口卡片（黑色半透明背景、标题、说明文案、点击跳转）
- [ ] 1.2 创建 WalletPage 占位页面（van-nav-bar 无返回箭头，内容区域预留）

## 2. 路由配置

- [ ] 2.1 在 router/index.ts 新增 `/wallet` 路由（懒加载，requiresAuth，不在标签栏）

## 3. 验证

- [ ] 3.1 启动前端，验证入口卡片展示效果和点击跳转
