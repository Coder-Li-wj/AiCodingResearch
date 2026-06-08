## 1. 数据库字符集修复

- [ ] 1.1 修改 `schema.sql`：所有 CREATE TABLE 语句末尾添加 `DEFAULT CHARSET=utf8mb4`
- [ ] 1.2 修改 `application.yml`：JDBC URL 中 `characterEncoding=utf-8` 改为 `characterEncoding=utf8mb4`
- [ ] 1.3 修改 `application.yml`：添加 `spring.sql.init.encoding=utf-8` 配置
- [ ] 1.4 重建数据库（DROP TABLE 后重新启动，让 schema.sql 重新建表）

## 2. Spring Boot 响应编码修复

- [ ] 2.1 修改 `application.yml`：添加 `server.servlet.encoding.charset=UTF-8` 和 `server.servlet.encoding.enabled=true`
- [ ] 2.2 修改 `application.yml`：添加 `server.servlet.encoding.force=true` 确保强制使用 UTF-8

## 3. 前端请求头修复

- [ ] 3.1 修改 `request.ts`：Content-Type 从 `application/json` 改为 `application/json;charset=UTF-8`

## 4. 验证

- [ ] 4.1 启动后端，确认表字符集为 utf8mb4：`SHOW CREATE TABLE sys_user`
- [ ] 4.2 启动前端，浏览器 DevTools 检查 API 响应头确认 `Content-Type: application/json;charset=UTF-8`
- [ ] 4.3 页面验证：首页问候区、排行榜、门店管理页、个人资料页的门店名称中文显示正常
