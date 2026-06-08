## Context

门店名称乱码的根本原因是**数据库字符集不匹配**。MySQL 默认字符集可能为 `latin1`，而 `schema.sql` 建表语句未显式指定 `CHARACTER SET utf8mb4`，导致中文数据存入时即被损坏。此外，Spring Boot 响应编码和前端请求头也存在隐式依赖默认值的风险。

**编码链路分析**：

| 环节 | 当前状态 | 问题 |
|------|---------|------|
| MySQL 表字符集 | 未指定（继承数据库默认，可能为 latin1） | 中文写入时损坏，这是**根因** |
| JDBC 连接 | `characterEncoding=utf-8` | 仅设置客户端编码，不影响服务端存储字符集 |
| Spring Boot 响应 | 未显式设置 | 依赖默认 UTF-8，但未在配置中声明 |
| schema.sql 读取 | 未设置 | `spring.sql.init.encoding` 缺失，可能用平台编码读取 |
| 前端请求头 | `Content-Type: application/json`（无 charset） | 浏览器默认 UTF-8，但显式声明更安全 |

**注意**：如果数据已经在数据库中损坏（以 latin1 存储了 utf8 字节），仅修改表字符集无法恢复已有数据，需要重新初始化数据库。

## Goals / Non-Goals

**Goals:**
- 数据库表使用 `utf8mb4` 字符集，确保中文正确存储
- JDBC 连接使用 `characterEncoding=utf8mb4`
- Spring Boot 显式配置响应编码为 UTF-8
- SQL 初始化脚本以 UTF-8 编码读取
- 前端请求头显式声明 `charset=UTF-8`

**Non-Goals:**
- 不修复已损坏的数据库数据（需重建数据库）
- 不处理前端展示层的字体/渲染问题
- 不修改已有种子数据文件的中文内容

## Decisions

### 1. 使用 `utf8mb4` 而非 `utf8`

**选择**：所有字符集配置统一使用 `utf8mb4`。

**原因**：MySQL 的 `utf8` 是阉割版（最多 3 字节），不支持 emoji 和部分 CJK 扩展字符。`utf8mb4` 是完整的 UTF-8 实现（最多 4 字节），是 MySQL 8.0+ 的推荐字符集。

### 2. 通过 `application.yml` 配置 Servlet 编码而非添加 Filter Bean

**选择**：在 `application.yml` 中配置 `server.servlet.encoding.*`。

**原因**：Spring Boot 提供了开箱即用的编码配置属性，无需手写 `CharacterEncodingFilter` Bean。配置更简洁，且 Spring Boot 自动将其注册为最高优先级 Filter。

### 3. 不在后端添加全局 WebMvcConfigurer

**选择**：不创建 `WebMvcConfigurer` 来设置消息转换器的 defaultCharset。

**原因**：Spring Boot 的 `MappingJackson2HttpMessageConverter` 默认使用 UTF-8 编码 JSON。结合 `server.servlet.encoding.charset=UTF-8`，响应编码已完整覆盖。添加 WebMvcConfigurer 会引入不必要的复杂度。

## Risks / Trade-offs

- **风险**：如果数据库已有损坏数据，修改字符集后需要 `DROP TABLE` 重建 → **缓解**：当前为开发环境，种子数据可重新插入，无生产数据风险
- **风险**：JDBC 参数从 `utf-8` 改为 `utf8mb4` 可能不兼容旧 MySQL 版本 → **缓解**：`utf8mb4` 从 MySQL 5.5.3+ 开始支持，当前使用 MySQL 8.0+，完全兼容
