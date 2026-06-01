## Context

当前项目为 Vue 3 + TypeScript + Pinia + Vue Router 的 H5 移动端应用，采用底部标签栏导航。首页 RankingList 组件展示门店排名 Top 5，并有一个"查看完整榜单 →"文字链接，但该链接目前无任何交互行为。

## Goals / Non-Goals

**Goals:**
- 点击"查看完整榜单"能跳转到一个独立的完整榜单页面
- 完整榜单页面展示所有门店（至少 10 条）的排名、名称、营收
- 榜单页面有标题栏和返回按钮，支持返回首页

**Non-Goals:**
- 不包含榜单筛选、搜索、排序功能
- 不涉及后端 API（数据使用前端 mock）
- 不修改底部标签栏结构

## Decisions

1. **路由方式**：使用 Vue Router `<router-link>` 替代编程式导航
   - 原因：语义化 HTML，SEO 友好，与项目现有模式一致
   - 备选：`useRouter().push()` — 但在纯链接场景下过度
   
2. **数据扩展**：在 home store 中新增 `allRankings` 数组
   - 原因：完整榜单与首页榜单共享数据域，放在同 store 减少碎片化
   - 备选：单独的 leaderboard store — 当前数据量小，拆分过度

3. **页面结构**：独立的 `LeaderboardPage.vue` 视图 + `/leaderboard` 路由
   - 原因：遵循项目现有的 pages 模式，路由扁平化
   - 备选：使用弹窗/抽屉 — 不符合移动端全屏浏览体验

4. **返回导航**：使用自定义标题栏（非原生导航栏）
   - 原因：项目使用的是全屏 Web 应用模式，无原生导航栏可用
   - 实现：固定顶部的标题栏，带返回箭头按钮，调用 `router.back()`

## Risks / Trade-offs

- 榜单数据仍为前端 mock，后续接入真实 API 时需调整 store 数据获取逻辑 → 当前 mock 数据结构与预期 API 响应一致，调整成本低
- 榜单页面不在底部标签栏中，用户需点击返回回到首页 → 这是符合预期的导航行为，不会造成用户困惑
