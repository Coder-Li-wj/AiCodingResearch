## ADDED Requirements

### Requirement: 全局状态管理

系统 SHALL 使用 Pinia 作为全局状态管理库，管理应用级别的共享状态。

系统 SHALL 提供一个 `tabbar` store，用于存储当前底部标签栏的激活标签索引。

应用启动时，Pinia 实例 SHALL 在 Vue 应用实例中完成注册。

#### Scenario: 标签切换时状态更新

- **WHEN** 用户点击底部标签栏中的不同标签
- **THEN** Pinia tabbar store 中的 `active` 字段更新为对应标签的索引值（0-3）

#### Scenario: 默认激活标签状态

- **WHEN** 应用首次加载
- **THEN** Pinia tabbar store 中的 `active` 字段初始值为 0（首页）

#### Scenario: Pinia Devtools 可调试

- **WHEN** 开发者打开 Vue Devtools
- **THEN** 可以在 Pinia 面板中查看 tabbar store 的状态和变化历史
