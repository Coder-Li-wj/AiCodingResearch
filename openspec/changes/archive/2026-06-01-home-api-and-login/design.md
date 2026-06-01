## Context

当前后端是 Spring Boot 2.7.18 + MyBatis-Plus 3.5.5 的空项目，仅有健康检查接口。前端首页使用 Pinia Store 硬编码 Mock 数据。需从零搭建认证体系和首页数据接口。

约束：JDK 8，H2 内存数据库（开发阶段），无需注册流程（SQL 初始化测试用户）。

## Goals / Non-Goals

**Goals:**
- 实现账号密码登录，返回 JWT Token
- 实现 Spring Security + JWT Filter 认证链路
- 提供首页所需的 3 个数据接口（用户信息、KPI、排名）
- H2 数据库自动建表 + 测试数据初始化
- 统一 API 响应格式 `{ code, data, message }`

**Non-Goals:**
- 注册功能（SQL 提供测试账号）
- 手机验证码登录
- Token 刷新机制（过期后重新登录）
- 暴力破解防护、验证码、限流
- 角色权限（RBAC）

## Decisions

### 1. 认证方案：Spring Security + JWT Filter

**选型**：JWT + OncePerRequestFilter 实现，禁用 Session

**替代方案**：
- SimplerToken + HandlerInterceptor：更轻量但缺少 Security 框架扩展点
- Session + Cookie：移动端 H5/WebView 场景不可靠

**决策理由**：SecurityContextHolder 提供标准的认证上下文获取方式，后续扩展权限控制无需重构。

### 2. JWT 库：jjwt 0.11.5

**替代方案**：
- jjwt 0.12.x：需要 JDK 11+，当前 JDK 8 不兼容
- java-jwt：API 繁琐

**决策理由**：jjwt 0.11.5 是最后一个支持 JDK 8 的大版本，社区成熟。

### 3. 密码加密：BCrypt

Spring Security 推荐，`PasswordEncoder` 接口实现，`BCryptPasswordEncoder` 作为 Bean 注入。

### 4. API 拆分策略：按前端组件边界拆 3 个接口

**接口划分**：
- `GET /api/home/user-info` → 对应 GreetingHeader + ProfileHeader
- `GET /api/home/kpi` → 对应 MonthlyBar + KpiCardGrid
- `GET /api/home/ranking` → 对应 RankingList

**替代方案**：单接口聚合（一次返回所有首页数据）

**决策理由**：各模块可独立刷新、缓存、降级，后续升级为微服务时改造成本低。

### 5. 数据库初始化：schema.sql + data.sql

Spring Boot 自动执行 `classpath:db/schema.sql` 和 `db/data.sql`。开发阶段零配置，切换 MySQL 只需连接配置。

### 6. 分层架构

Controller → Service → Mapper (MyBatis-Plus BaseMapper)，DTO 用于接口出参解耦，统一响应封装 `Result<T>`。

## Risks / Trade-offs

- **[JWT 无状态限制]**：登出后 Token 在服务端无法即时失效，MVP 阶段前端删除 Token 即可，后续可加 Redis 黑名单 → **缓解**：Token 有效期 24h，风险可控
- **[KPI 数据模拟]**：经营数据暂时硬编码在 Service 层返回，非从真实业务系统聚合 → **缓解**：接口契约已定义，后续替换 Service 实现即可，不影响前端
- **[排名全量返回]**：当前 12 条数据量小无性能问题，数据量增长后需加分页 → **缓解**：返回结构预留分页字段扩展空间
- **[H2 数据不持久化]**：`jdbc:h2:mem:demo` 每次重启数据丢失 → **缓解**：初始化 SQL 自动填充，开发阶段可接受
