## Context

当前 `LoginPage.vue` 使用 `van-field` + `van-button`，样式简单（纯蓝渐变底 + 白色卡片），缺乏品牌感和视觉层次。本次优化仅涉及 UI 重写，不动业务逻辑。

## Goals / Non-Goals

**Goals:**
- 实现插画视觉风登录页面，层次丰富、品牌感强
- 保持登录业务逻辑不变（表单校验、loading、错误处理、路由跳转、auth store）

**Non-Goals:**
- 不修改后端 API
- 不新增组件文件（所有样式内联在 LoginPage.vue 中）
- 不新增依赖
- 不加记住登录、第三方登录等功能

## Decisions

### 输入框：原生 input 替代 van-field

`van-field` 的 label/icon 布局受限，难以实现方案中的左侧独立图标前缀 + 焦点边框变色效果。原生 input 更灵活，样式控制更精准。

### 按钮：保留 van-button

复用 Vant 内置的 `loading` 状态和 `loading-text` 属性，只需覆盖背景、圆角、阴影等视觉样式。

### 样式策略：scoped 内联

变更范围单一（仅 LoginPage.vue），不抽独立 CSS 文件或组件，避免过度工程化。

## Risks / Trade-offs

- 移除 `van-field` 后失去 Vant 的表单校验样式 → 自行实现错误提示样式，范围可控
- 原生 input 在 iOS Safari 下可能有默认样式 → 通过 `-webkit-appearance: none` 重置
