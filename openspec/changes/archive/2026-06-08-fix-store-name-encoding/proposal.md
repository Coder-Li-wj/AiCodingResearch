## Why

门店名称（如"朝阳旗舰店"、"海淀中心店"）在页面显示为乱码。当前编码配置链条存在多处缺失，中文数据在存储、传输、显示任一环节都可能因字符集不一致而损坏。需要排查并修复从数据库到前端展示的完整编码链路。

## What Changes

- **修复**：`schema.sql` 建表语句添加 `DEFAULT CHARSET=utf8mb4`，确保数据库表级字符集正确
- **修复**：`application.yml` 添加 `server.servlet.encoding` 配置，显式设置 Spring Boot 响应编码为 UTF-8
- **修复**：`application.yml` 添加 `spring.sql.init.encoding=utf-8`，确保 schema.sql/data.sql 以 UTF-8 读取
- **修复**：`application.yml` JDBC URL 改为 `characterEncoding=utf8mb4`，与 MySQL 推荐的 utf8mb4 字符集一致
- **修复**：`request.ts` 中 Content-Type 头添加 `charset=UTF-8`
- **新增**：添加 `CharacterEncodingFilter` 或 WebMvcConfigurer 确保所有请求/响应使用 UTF-8

## Capabilities

### Modified Capabilities
- `mysql-database`：数据库表字符集从默认（可能是 latin1）改为 utf8mb4

### New Capabilities
- `encoding-fix`：全链路 UTF-8 编码配置，覆盖数据库、JDBC、Spring Boot、前端请求头

## Impact

- `back/src/main/resources/db/schema.sql`：所有 CREATE TABLE 添加 `DEFAULT CHARSET=utf8mb4`
- `back/src/main/resources/application.yml`：添加 servlet encoding 和 sql init encoding 配置，修改 JDBC URL 参数
- `back/src/main/java/com/demo/config/`：新增编码配置类
- `front/src/utils/request.ts`：Content-Type 添加 charset
