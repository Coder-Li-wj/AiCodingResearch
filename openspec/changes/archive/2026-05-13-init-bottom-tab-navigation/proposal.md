## Why

项目处于初始化阶段，需要一个基础的移动端 H5 应用骨架。底部标签栏（Tabbar）是移动端应用最核心的导航模式，先搭建好这个框架，后续各页面功能才能在此基础上并行开发。

## What Changes

- 使用 Vue 3 + Vite + Vant UI 4 初始化项目脚手架
- 配置底部标签栏（Tabbar），包含 4 个标签：首页、门店、消息、我的
- 为每个标签创建对应的占位页面，使用不同背景颜色区分
- 配置 Vue Router 路由（History 模式），支持标签切换
- 配置 Pinia 状态管理，为后续跨页面状态共享打基础

## Capabilities

### New Capabilities

- `bottom-tab-navigation`: 底部标签栏导航框架，包含 4 个标签页的切换逻辑和图标配置
- `home-page`: 首页占位页面
- `store-page`: 门店占位页面
- `messages-page`: 消息占位页面
- `profile-page`: 我的占位页面
- `state-management`: 全局状态管理框架（Pinia），存储当前激活标签索引等全局状态

### Modified Capabilities

<!-- 首次初始化，无已有能力变更 -->

## Impact

- 全新项目，无已有代码受影响
- 技术栈依赖：Vue 3、Vite、Vue Router 4（History 模式）、Vant UI 4、Pinia
- 目标平台：移动端 H5（微信公众号、移动端浏览器）
