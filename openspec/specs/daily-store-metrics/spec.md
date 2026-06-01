# Daily Store Metrics

## Requirements

### Requirement: Daily store metrics table

系统 SHALL 维护一张 `daily_store_metrics` 表，存储每个门店每日的经营指标数据。

#### Scenario: Table schema

- **WHEN** 系统初始化数据库
- **THEN** `daily_store_metrics` 表存在，包含字段：`id`（主键）、`store_id`（门店ID）、`store_name`（门店名称）、`stat_date`（统计日期）、`revenue`（当日营收，DECIMAL(12,2)）、`orders_count`（当日订单数，INT）、`customers_count`（当日客流量，INT）

### Requirement: Daily store metrics seed data

系统 SHALL 在数据库初始化时插入种子数据，覆盖 12 个门店近 31 天的每日经营指标。

#### Scenario: Seed data coverage

- **WHEN** 数据库初始化完成
- **THEN** 每个门店（store_id 1-12）拥有至少 31 天（含当天）的 `daily_store_metrics` 记录

#### Scenario: Seed data includes today

- **WHEN** 数据库初始化完成
- **THEN** 查询当天日期的 `daily_store_metrics` 数据可返回当前门店的指标

#### Scenario: Seed data includes yesterday

- **WHEN** 数据库初始化完成
- **THEN** 查询前一天日期的 `daily_store_metrics` 数据存在，可供环比计算
