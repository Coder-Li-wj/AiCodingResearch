# MySQL 迁移 + KPI 真实数据 — 设计方案

> 日期：2026-06-01
> 技术栈：Spring Boot 2.7.18 + MyBatis-Plus 3.5.5 + MySQL + JWT
> 范围：后端 — 数据库从 H2 切换到 MySQL，KPI 接口从模拟数据改为实时查询

---

## 1. 目标

- 将数据库从 H2 内存数据库切换到 MySQL
- 将 `getKpi()` 的硬编码模拟数据替换为基于 `daily_store_metrics` 表的实时查询
- 保持 `getUserInfo()` 和 `getRankings()` 现有逻辑不变

---

## 2. 数据库设计

### 2.1 现有表保持不变

- `sys_user` — 用户表
- `store_ranking` — 门店排名快照表

### 2.2 新增表 `daily_store_metrics`

存储每个门店每日的经营指标，KPI 所有字段由此表实时计算。

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT | 主键 |
| store_id | BIGINT | 门店 ID |
| store_name | VARCHAR(100) | 门店名称 |
| stat_date | DATE | 统计日期 |
| revenue | DECIMAL(12,2) | 当日营收 |
| orders_count | INT | 当日订单数 |
| customers_count | INT | 当日客流量 |

### 2.3 种子数据

- 12 个门店 × 31 天（当月 1 日至 today），每天有合理随机波动的营收/订单/客流数据
- 确保当天数据可查，前一天数据存在（供环比计算）

---

## 3. MySQL 配置

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/demo?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8
    username: root
    password: root
  sql:
    init:
      mode: always
      schema-locations: classpath:db/schema.sql
      data-locations: classpath:db/data.sql
```

- 移除 `h2.console` 配置
- `application.yml` 中注释保留 H2 配置供参考（不删除）

---

## 4. KPI 计算逻辑

`GET /api/home/kpi` 返回字段及计算方式：

| 字段 | 计算方式 |
|------|---------|
| todayRevenue | `daily_store_metrics` 当天 revenue |
| todayOrders | 当天 orders_count |
| todayCustomers | 当天 customers_count |
| revenueChange | `(今天revenue - 昨天revenue) / 昨天revenue * 100`，保留 1 位小数 |
| ordersChange | 同上，基于 orders_count |
| customersChange | 同上，基于 customers_count |
| storeRank | 当天按 revenue 降序，`RANK()` 窗口函数 |
| rankChange | `昨天排名 - 今天排名`（正数=上升，负数=下降） |
| monthRevenue | 本月（stat_date 在当前月）该门店 `SUM(revenue)` |
| monthOrders | 本月 `SUM(orders_count)` |
| monthRank | 本月门店按 `SUM(revenue)` 降序，`RANK()` 窗口函数 |

### 边界处理

- 前一天无数据 → 环比变化字段返回 `null`
- 当天无数据 → 所有字段返回 `null`，不抛异常

---

## 5. 代码变更

### 5.1 新增文件

```
entity/DailyStoreMetric.java      — 对应 daily_store_metrics 表
mapper/DailyStoreMetricMapper.java — BaseMapper + 两个自定义 SQL（排名查询）
```

**DailyStoreMetricMapper 自定义方法**：

```java
@Select("SELECT rnk FROM (SELECT store_id, " +
    "RANK() OVER (ORDER BY revenue DESC) AS rnk " +
    "FROM daily_store_metrics WHERE stat_date = #{date}) t " +
    "WHERE store_id = #{storeId}")
Integer getTodayRank(@Param("storeId") Long storeId, @Param("date") LocalDate date);

@Select("SELECT rnk FROM (SELECT store_id, " +
    "RANK() OVER (ORDER BY SUM(revenue) DESC) AS rnk " +
    "FROM daily_store_metrics WHERE stat_date BETWEEN #{startDate} AND #{endDate} " +
    "GROUP BY store_id) t WHERE store_id = #{storeId}")
Integer getMonthRank(@Param("storeId") Long storeId,
                     @Param("startDate") LocalDate startDate,
                     @Param("endDate") LocalDate endDate);
```

### 5.2 修改文件

| 文件 | 变更 |
|------|------|
| `application.yml` | H2 → MySQL 数据源配置 |
| `db/schema.sql` | 新增 `daily_store_metrics` 建表 DDL |
| `db/data.sql` | 新增 12门店×31天 种子数据 |
| `service/HomeService.java` | `getKpi()` 改为真实数据库查询 |
| `test/.../HomeServiceTest.java` | 适配新的 Mapper 调用（Mock 改为 Mock DailyStoreMetricMapper） |

### 5.3 不变文件

- `AuthService`、`AuthController`、`SecurityConfig`、`JwtUtil` 等认证模块
- `HomeController` 接口签名不变
- `KpiResponse` DTO 字段不变
- `Result` 统一响应封装不变

---

## 6. 测试策略

### 单元测试（Mock Mapper，不连数据库）

- `getKpi` 当天有数据 → 返回完整 KPI，环比变化正确
- `getKpi` 前一天无数据 → 环比变化字段为 null，不抛异常
- `getKpi` 当天无数据 → 返回 null 字段，不抛异常
- `getKpi` 排名上升/下降 → rankChange 正确计算
- `getUserInfo` → 保持现有测试
- `getRankings` → 保持现有测试

### 集成测试

- `@SpringBootTest` 连真实 MySQL，验证 KPI 查询返回预期结构

### 不受影响

- `AuthServiceTest`、`JwtUtilTest`、`ResultTest` 无需修改

---

## 7. 设计决策

| 决策项 | 选择 | 理由 |
|--------|------|------|
| 数据库 | MySQL | 用户要求，更接近生产环境 |
| 数据表设计 | 单表 `daily_store_metrics` | 结构简单，环比和排名实时计算，无冗余 |
| 排名计算 | MySQL `RANK()` | 避免 Java 层拉全量数据排序，利用数据库能力 |
| 环比计算 | 查询前一天数据后 Java 计算 | 逻辑简单，无需复杂 SQL |
| 种子数据 | 12门店×31天 | 覆盖本月汇总和环比计算的全部场景 |
| 测试数据库 | 继续用 H2（单元测试 Mock）| 单元测试不依赖外部数据库，速度快 |
