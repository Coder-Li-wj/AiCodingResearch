# MySQL Database

## Requirements

### Requirement: MySQL datasource configuration

系统 SHALL 使用 MySQL 作为数据库，替代 H2 内存数据库。

#### Scenario: MySQL connection

- **WHEN** 系统启动
- **THEN** 数据源连接到 MySQL `demo` 数据库，驱动为 `com.mysql.cj.jdbc.Driver`，连接参数包含 `characterEncoding=UTF-8`，并通过 HikariCP `connection-init-sql` 执行 `SET NAMES utf8mb4`

#### Scenario: Schema and data initialization

- **WHEN** 系统首次启动
- **THEN** 自动执行 `db/schema.sql` 建表和 `db/data.sql` 插入种子数据，所有表默认字符集为 `utf8mb4`，SQL 文件以 UTF-8 编码读取

#### Scenario: Table charset

- **WHEN** `sys_user`、`store_ranking`、`daily_store_metrics` 表被创建
- **THEN** 每张表使用 `DEFAULT CHARSET=utf8mb4`，确保中文数据正确存储

### Requirement: H2 configuration removal

系统 SHALL 移除 H2 相关配置（数据源、控制台）。

#### Scenario: No H2 console

- **WHEN** 系统启动后
- **THEN** `/h2-console` 路径不可访问
