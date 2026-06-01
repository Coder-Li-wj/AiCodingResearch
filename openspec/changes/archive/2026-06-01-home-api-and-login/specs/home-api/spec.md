## ADDED Requirements

### Requirement: User info endpoint

系统 SHALL 提供用户信息接口 `GET /api/home/user-info`，返回当前登录用户的姓名和门店信息。

#### Scenario: Get current user info

- **WHEN** 已认证用户调用 `GET /api/home/user-info`
- **THEN** 系统返回 HTTP 200，响应体 `data` 包含 `name`、`storeName`、`storeId` 字段

### Requirement: KPI data endpoint

系统 SHALL 提供经营 KPI 数据接口 `GET /api/home/kpi`，返回当前门店的今日和本月经营指标。

#### Scenario: Get KPI data for current store

- **WHEN** 已认证用户调用 `GET /api/home/kpi`
- **THEN** 系统返回 HTTP 200，响应体 `data` 包含以下字段：
  `todayRevenue`、`revenueChange`、`todayOrders`、`ordersChange`、
  `todayCustomers`、`customersChange`、`storeRank`、`rankChange`、
  `monthRevenue`、`monthOrders`、`monthRank`

#### Scenario: KPI response uses correct types

- **WHEN** 收到 KPI 响应
- **THEN** 金额类字段（todayRevenue、monthRevenue）为整数，环比类字段（revenueChange、ordersChange 等）为浮点数，排名类字段（storeRank、monthRank、rankChange）为整数

### Requirement: Store ranking endpoint

系统 SHALL 提供门店排名接口 `GET /api/home/ranking`，返回所有门店的排名列表。

#### Scenario: Get store ranking list

- **WHEN** 已认证用户调用 `GET /api/home/ranking`
- **THEN** 系统返回 HTTP 200，响应体 `data.rankings` 为数组，每项包含 `rank`（整数）、`storeName`（字符串）、`revenue`（整数）字段

#### Scenario: Ranking list is ordered by rank

- **WHEN** 收到排名列表响应
- **THEN** `rankings` 数组按 `rank` 字段升序排列，前三条为排名 1、2、3

### Requirement: Unified API response format

系统 SHALL 对所有 `/api/**` 接口使用统一的响应格式。

#### Scenario: Success response format

- **WHEN** 接口调用成功
- **THEN** 响应体格式为 `{ "code": 200, "data": <具体数据>, "message": "ok" }`

#### Scenario: Error response format

- **WHEN** 接口调用失败（如参数校验失败、认证失败）
- **THEN** 响应体格式为 `{ "code": <错误码>, "data": null, "message": "<错误描述>" }`
