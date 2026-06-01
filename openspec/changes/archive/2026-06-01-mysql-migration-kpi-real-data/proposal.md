## Why

当前 `GET /api/home/kpi` 返回硬编码模拟数据，无法反映真实经营情况。数据库使用 H2 内存模式，重启即丢失数据，需要切换到 MySQL 以支持数据持久化和真实查询。

## What Changes

- 数据库从 H2 内存数据库切换到 MySQL（本地 `demo` 库）
- 新增 `daily_store_metrics` 表，存储每个门店每日的经营指标（营收、订单数、客流量）
- `getKpi()` 方法改为查询 `daily_store_metrics` 表，实时计算 KPI 各字段（今日指标、环比变化、排名、月度汇总）
- 新增 12 门店 × 31 天的种子数据，覆盖环比计算和月度汇总场景
- `getUserInfo()` 和 `getRankings()` 逻辑不变，仅数据源从 H2 切换到 MySQL

## Capabilities

### New Capabilities
- `daily-store-metrics`: 每日门店经营指标数据表及数据访问层，为 KPI 计算提供数据基础
- `mysql-database`: MySQL 数据库配置替代 H2，支持数据持久化

### Modified Capabilities
- `home-api`: KPI 接口从返回模拟数据改为基于 `daily_store_metrics` 表实时计算，API 契约（字段名和类型）不变

## Impact

- **配置**：`application.yml` 数据源从 H2 改为 MySQL
- **数据库**：新增 `daily_store_metrics` 表，保留 `sys_user` 和 `store_ranking` 表结构不变
- **代码**：`HomeService.getKpi()` 重写为真实查询，新增 `DailyStoreMetric` Entity 和 `DailyStoreMetricMapper`
- **测试**：`HomeServiceTest` 适配新 Mapper，新增 `DailyStoreMetricMapper` 的 Mock
- **依赖**：无需新增依赖，MySQL 驱动已存在
