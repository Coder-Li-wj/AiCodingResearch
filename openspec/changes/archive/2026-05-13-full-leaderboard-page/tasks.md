## 1. 数据层扩展

- [x] 1.1 在 `src/stores/home.ts` 中新增 `allRankings` 数据（至少 10 条门店排名数据）

## 2. 页面和路由

- [x] 2.1 创建 `src/views/LeaderboardPage.vue` 完整榜单页面视图，包含固定标题栏（"完整榜单"+ 返回按钮）和可滚动榜单列表
- [x] 2.2 在 `src/router/index.ts` 中新增 `/leaderboard` 路由配置

## 3. 交互串联

- [x] 3.1 修改 `src/components/home/RankingList.vue`，将"查看完整榜单"改为 `<router-link>` 实现点击跳转
