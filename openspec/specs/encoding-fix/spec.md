# Encoding Fix

## Requirements

### Requirement: 数据库表字符集

系统 SHALL 使用 `utf8mb4` 字符集存储所有中文数据。

#### Scenario: 建表语句指定字符集

- **WHEN** 系统执行 `schema.sql` 建表
- **THEN** `sys_user`、`store_ranking`、`daily_store_metrics` 三张表的默认字符集均为 `utf8mb4`

#### Scenario: JDBC 连接使用 UTF-8

- **WHEN** 应用连接 MySQL 数据库
- **THEN** JDBC URL 参数包含 `characterEncoding=UTF-8`，并通过 HikariCP `connection-init-sql` 执行 `SET NAMES utf8mb4`

### Requirement: SQL 初始化脚本编码

系统 SHALL 以 UTF-8 编码读取 `schema.sql` 和 `data.sql` 文件。

#### Scenario: SQL 初始化文件编码

- **WHEN** Spring Boot 执行 SQL 初始化脚本
- **THEN** 使用 UTF-8 编码读取文件内容，中文种子数据不出现乱码

### Requirement: HTTP 响应编码

系统 SHALL 在所有 HTTP 响应中显式声明 UTF-8 编码。

#### Scenario: Servlet 响应编码

- **WHEN** Spring Boot 处理 HTTP 请求
- **THEN** 响应头 `Content-Type` 包含 `charset=UTF-8`，且响应体使用 UTF-8 编码

#### Scenario: 前端请求头声明编码

- **WHEN** 前端发起 API 请求
- **THEN** 请求头 `Content-Type` 为 `application/json;charset=UTF-8`
