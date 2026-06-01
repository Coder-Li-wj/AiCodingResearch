# MySQL Database

## Requirements

### Requirement: MySQL datasource configuration

系统 SHALL 使用 MySQL 作为数据库，替代 H2 内存数据库。

#### Scenario: MySQL connection

- **WHEN** 系统启动
- **THEN** 数据源连接到 MySQL `demo` 数据库，驱动为 `com.mysql.cj.jdbc.Driver`

#### Scenario: Schema and data initialization

- **WHEN** 系统首次启动
- **THEN** 自动执行 `db/schema.sql` 建表和 `db/data.sql` 插入种子数据

### Requirement: H2 configuration removal

系统 SHALL 移除 H2 相关配置（数据源、控制台）。

#### Scenario: No H2 console

- **WHEN** 系统启动后
- **THEN** `/h2-console` 路径不可访问
