## Why

当前登录页面样式过于简单（蓝色渐变背景 + 白色表单卡片），缺乏品牌感和视觉层次，不符合商户管理平台的专业定位。需要升级为更具设计感、层次更丰富的插画视觉风格。

## What Changes

- 重写登录页面 UI：顶部渐变装饰区（光斑 + Logo + 中英文标题 + 分隔线），悬浮表单卡片（图标前缀输入框 + 登录按钮 + 注册引导），底部装饰点
- 输入框从 `van-field` 改为原生 `<input>`，便于自定义图标前缀和焦点边框样式
- 登录按钮保留 `van-button`，自定义渐变和阴影样式
- 登录逻辑（表单校验、loading、错误处理、路由跳转、auth store 调用）保持不变

## Capabilities

### New Capabilities
- `login-page-ui`: 登录页面视觉升级，包含渐变装饰头部、毛玻璃 Logo、图标前缀输入框、渐变按钮、底部装饰

### Modified Capabilities
<!-- 纯 UI 变更，不涉及后端 API 规格变更 -->

## Impact

- 修改文件：`front/src/views/LoginPage.vue`（仅 `<template>` 和 `<style scoped>` 重写，`<script setup>` 逻辑不变）
- 不影响：路由、auth store、后端 API、其他页面
