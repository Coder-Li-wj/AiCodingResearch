## Why

首页门店排名列表目前仅展示前 5 名，用户点击"查看完整榜单"链接尚无交互响应。需要实现点击后跳转至完整榜单页面，展示所有门店的完整排名数据，满足用户查看完整排名信息的需求。

## What Changes

- 为首页 RankingList 组件的"查看完整榜单"添加点击跳转到 `/leaderboard` 路由
- 新增完整榜单页面视图，展示全部门店排名列表（含排名、名称、营收）
- 新增完整榜单路由配置
- 扩展 home store，提供完整榜单数据（至少 10 条门店数据）

## Capabilities

### New Capabilities

- `full-leaderboard-page`: 完整榜单页面，展示所有门店的排名列表，支持页面标题栏和返回导航

### Modified Capabilities

- `home-page`: 首页 RankingList 组件中"查看完整榜单"链接改为可点击，点击后跳转至完整榜单页面

## Impact

- [RankingList.vue](src/components/home/RankingList.vue)：为"查看完整榜单"添加 router-link 或点击事件
- [router/index.ts](src/router/index.ts)：新增 `/leaderboard` 路由
- [stores/home.ts](src/stores/home.ts)：扩展店长数据，增加完整榜单数据集
- 新增 `src/views/LeaderboardPage.vue`：完整榜单页面视图
