## Context

项目从零开始，需要搭建一个基于 Vue 3 + Vant UI 4 的移动端 H5 应用骨架。底部标签栏是移动端应用的标准导航模式，Vant UI 提供了成熟的 Tabbar 组件。选择先搭建导航框架，各页面留空占位，便于后续功能模块并行开发。

## Goals / Non-Goals

**Goals:**
- 使用 Vite 创建 Vue 3 项目，安装 Vant UI 4、Vue Router 4、Pinia
- 搭建底部标签栏，包含首页、门店、消息、我的 4 个标签
- 每个标签页使用不同背景颜色区分
- 标签切换通过 Vue Router（History 模式）实现，支持 URL 路由
- 使用 Pinia 管理全局状态（当前激活标签索引等）

**Non-Goals:**
- 不实现各页面的具体业务功能
- 不处理登录鉴权、用户认证等高级功能
- 不涉及后端 API 对接

## Decisions

| 决策 | 选择 | 理由 |
|------|------|------|
| 构建工具 | Vite | Vue 3 官方推荐，开发体验好，HMR 快 |
| UI 框架 | Vant 4 | 与 Vue 3 兼容的版本，提供 Tabbar 组件 |
| 路由方案 | Vue Router 4（History 模式） | URL 更简洁美观，无 # 符号，符合用户需求 |
| 状态管理 | Pinia | Vue 3 官方推荐的状态管理库，Vuex 的替代方案，TypeScript 友好 |
| 标签栏实现 | Vant Tabbar + Vue Router | Vant Tabbar 提供 UI，Router 管理页面切换 |
| 页面背景色 | 首页 #E3F2FD（蓝）、门店 #E8F5E9（绿）、消息 #FFF3E0（橙）、我的 #F3E5F5（紫） | 柔和色调，视觉区分明显但不刺眼 |

## Risks / Trade-offs

- **Vant UI 版本兼容性**：Vant 3 支持 Vue 3，Vant 4 是最新版。需确保使用 Vant 4（最新且维护活跃）→ 安装时指定 `vant@^4`
- **History 模式需要服务端配置**：直接访问子路径会 404，需服务端配置 SPA fallback → 开发阶段 Vite 已处理，生产部署时需配置 Nginx/静态服务器 fallback 规则
