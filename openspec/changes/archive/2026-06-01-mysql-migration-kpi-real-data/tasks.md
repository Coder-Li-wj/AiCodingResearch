## 1. 数据库配置

- [ ] 1.1 修改 `application.yml`：数据源从 H2 切换到 MySQL，移除 H2 console 配置，保留 H2 注释供参考

## 2. 数据表与种子数据

- [ ] 2.1 修改 `db/schema.sql`：新增 `daily_store_metrics` 建表 DDL
- [ ] 2.2 修改 `db/data.sql`：新增 12 门店 × 31 天种子数据（含当天和前一天），现有 `store_ranking` 种子数据不变

## 3. Entity 与 Mapper

- [ ] 3.1 新增 `entity/DailyStoreMetric.java`：对应 `daily_store_metrics` 表
- [ ] 3.2 新增 `mapper/DailyStoreMetricMapper.java`：继承 BaseMapper，添加 `getTodayRank` 和 `getMonthRank` 自定义 SQL

## 4. Service 层

- [ ] 4.1 修改 `service/HomeService.java`：`getKpi()` 改为查询 `daily_store_metrics` 实时计算所有 KPI 字段（今日指标、环比变化率、排名、月度汇总），注入 `DailyStoreMetricMapper`

## 5. 单元测试

- [ ] 5.1 修改 `test/.../HomeServiceTest.java`：新增 `@Mock DailyStoreMetricMapper`，重写 `getKpi` 相关测试用例覆盖有数据、无当天数据、无前一天数据、排名变化等场景
- [ ] 5.2 运行 `mvn test` 确保所有测试通过
