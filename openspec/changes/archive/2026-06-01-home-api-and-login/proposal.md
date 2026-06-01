## Why

当前前端首页所有数据（经营 KPI、门店排名、用户信息）均为 Pinia Store 中硬编码的 Mock 数据，且无登录认证机制。需要提供真实后端接口和认证能力，为后续功能迭代打好基础。

## What Changes

- 新增账号密码登录接口，使用 JWT + Spring Security 认证方案
- 新增首页 3 个数据接口：用户信息、经营 KPI、门店排名
- 新增 2 张数据库表：`sys_user`（用户）、`store_ranking`（排名快照）
- 添加 Spring Security 和 jjwt 依赖
- 通过 SQL 初始化测试用户和排名数据

## Capabilities

### New Capabilities

- `login-auth`: 账号密码登录认证，JWT 令牌签发与校验，Spring Security 过滤器链，BCrypt 密码加密
- `home-api`: 首页数据接口，含用户信息、今日/本月经营 KPI、门店排名列表，均需认证后访问

### Modified Capabilities

<!-- 本次不修改任何现有前端 spec -->

## Impact

- 新增 Maven 依赖：`spring-boot-starter-security`、`jjwt-api/impl/jackson` (0.11.5)
- 新增 Java 文件：config/、util/、entity/、dto/、mapper/、service/、controller/ 约 16 个文件
- 新增资源文件：`db/schema.sql`、`db/data.sql`
- 修改文件：`application.yml`（JWT 配置）、`pom.xml`（新增依赖）
- H2 数据库自动初始化，不影响已有开发环境
