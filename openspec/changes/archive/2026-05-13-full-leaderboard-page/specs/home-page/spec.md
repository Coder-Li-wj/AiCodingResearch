## MODIFIED Requirements

### Requirement: 首页占位视图

系统 SHALL 提供一个首页页面，页面背景颜色为 #f0f2f5。

该页面 SHALL 包含问候头部、月度营收概览、KPI 指标卡片网格以及门店排名列表组件。

门店排名列表组件 SHALL 展示 Top 5 门店排名，并包含"查看完整榜单"链接，点击后跳转至 `/leaderboard` 完整榜单页面。

#### Scenario: 显示首页

- **WHEN** 用户导航至首页标签
- **THEN** 页面显示问候头部、月度营收概览、KPI 指标卡片和 Top 5 门店排名列表

#### Scenario: 点击查看完整榜单

- **WHEN** 用户点击门店排名列表中的"查看完整榜单"链接
- **THEN** 系统导航至 `/leaderboard` 完整榜单页面
