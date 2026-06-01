## Context

当前系统使用 H2 内存数据库，`HomeService.getKpi()` 返回硬编码模拟数据。需要切换到 MySQL 实现数据持久化，并将 KPI 数据改为基于真实每日经营指标表查询计算。

现有 `HomeService.getUserInfo()` 和 `HomeService.getRankings()` 已经查询数据库，切换 MySQL 后仅需修改数据源配置即可，逻辑不变。

## Goals / Non-Goals

**Goals:**
- 数据库从 H2 切换到 MySQL（本地 `demo` 库）
- 新建 `daily_store_metrics` 表，存储每日门店经营指标
- `getKpi()` 基于 `daily_store_metrics` 实时计算所有字段
- 提供 12 门店 × 31 天的种子数据
- 单元测试适配新 Mapper，覆盖边界情况

**Non-Goals:**
- `getUserInfo()` 和 `getRankings()` 逻辑不变
- API 契约（字段名、类型、响应格式）不变
- 不修改认证模块
- 不新增外部依赖

## Decisions

| 决策 | 选择 | 备选方案 | 理由 |
|------|------|---------|------|
| 数据表设计 | 单表 `daily_store_metrics` | 拆分为指标表+汇总表 | 单表简单，环比和排名通过 SQL 实时计算，无数据冗余 |
| 排名计算 | MySQL `RANK()` 窗口函数 | Java 层拉全量排序 | 利用数据库能力，减少数据传输 |
| 环比计算 | 查询前一天数据后在 Java 层计算 | 纯 SQL 子查询 | 两个简单查询比嵌套 SQL 更易读，性能差异可忽略 |
| 种子数据 | 12门店×31天合理随机波动 | 全随机或全固定 | 保证环比和月度汇总可验证 |
| 边界处理 | 无数据时返回 null | 抛异常或返回默认值 | 前端可优雅降级（显示 "—"） |

## Risks / Trade-offs

- **[风险] `RANK()` 依赖 MySQL 8+** → 当前 MySQL 8.0 已广泛使用，非问题
- **[风险] 种子数据日期硬编码可能过期** → 使用 `CURRENT_DATE` 动态生成相对日期
- **[权衡] 环比变化在 Java 层算而非 SQL** → 代码更清晰，12 个门店的数据量不存在性能瓶颈
