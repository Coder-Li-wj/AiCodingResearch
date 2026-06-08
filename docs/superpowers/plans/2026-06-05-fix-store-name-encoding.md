# 门店名称乱码修复 实施方案

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 修复门店名称（中文）在页面显示为乱码的问题，确保从数据库到前端的全链路 UTF-8 编码一致。

**Architecture:** 这是一个纯配置修复，无需新增代码文件。修改集中在三个文件：MySQL 建表语句添加 utf8mb4 字符集、Spring Boot 配置文件显式声明 UTF-8 编码、前端请求头添加 charset 声明。根因是 schema.sql 未指定表字符集，导致 MySQL 使用默认字符集（可能为 latin1）存储中文数据。

**Tech Stack:** MySQL 8.0+, Spring Boot 2.7.18, Vue 3 + Vite, fetch API

---

## 文件结构

| 文件 | 操作 | 职责 |
|------|------|------|
| `back/src/main/resources/db/schema.sql` | 修改 | 三张表添加 `DEFAULT CHARSET=utf8mb4` |
| `back/src/main/resources/application.yml` | 修改 | 添加 servlet encoding、sql init encoding、修正 JDBC 参数 |
| `front/src/utils/request.ts` | 修改 | Content-Type 添加 `charset=UTF-8` |

---

### Task 1: schema.sql — 建表语句添加 utf8mb4 字符集

**Files:**
- Modify: `back/src/main/resources/db/schema.sql`

- [ ] **Step 1: 修改 schema.sql，三张表添加 DEFAULT CHARSET=utf8mb4**

将 `schema.sql` 中三张 `CREATE TABLE` 语句的末尾加上 `DEFAULT CHARSET=utf8mb4`：

```sql
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50) NOT NULL,
    store_name VARCHAR(100) NOT NULL,
    store_id BIGINT NOT NULL,
    phone VARCHAR(20),
    status TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS store_ranking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id BIGINT NOT NULL,
    store_name VARCHAR(100) NOT NULL,
    `rank` INT NOT NULL,
    revenue DECIMAL(12,2) NOT NULL,
    stat_date DATE NOT NULL
) DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS daily_store_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id BIGINT NOT NULL,
    store_name VARCHAR(100) NOT NULL,
    stat_date DATE NOT NULL,
    revenue DECIMAL(12,2) NOT NULL DEFAULT 0,
    orders_count INT NOT NULL DEFAULT 0,
    customers_count INT NOT NULL DEFAULT 0
) DEFAULT CHARSET=utf8mb4;
```

- [ ] **Step 2: 提交 schema.sql 修改**

```bash
git add back/src/main/resources/db/schema.sql
git commit -m "fix: schema.sql 表字符集设置为 utf8mb4，防止中文乱码"
```

---

### Task 2: application.yml — Spring Boot 编码配置

**Files:**
- Modify: `back/src/main/resources/application.yml`

- [ ] **Step 1: 添加 servlet 编码、sql init 编码，修正 JDBC URL 参数**

修改 `application.yml` 的 `server` 和 `spring` 部分：

```yaml
server:
  port: 8080
  servlet:
    encoding:
      charset: UTF-8
      enabled: true
      force: true

spring:
  application:
    name: back
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/demo?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8mb4
    username: root
    password: root
  sql:
    init:
      mode: always
      schema-locations: classpath:db/schema.sql
      data-locations: classpath:db/data.sql
      encoding: utf-8
```

具体修改点：
1. `server` 下新增 `servlet.encoding` 块（charset: UTF-8, enabled: true, force: true）
2. JDBC URL 中 `characterEncoding=utf-8` 改为 `characterEncoding=utf8mb4`
3. `spring.sql.init` 下新增 `encoding: utf-8`

- [ ] **Step 2: 提交 application.yml 修改**

```bash
git add back/src/main/resources/application.yml
git commit -m "fix: 配置 Spring Boot 全链路 UTF-8 编码 — servlet、sql init、JDBC"
```

---

### Task 3: request.ts — 前端请求头添加 charset

**Files:**
- Modify: `front/src/utils/request.ts`

- [ ] **Step 1: Content-Type 添加 charset=UTF-8**

修改 `request.ts` 第 17 行：

```typescript
const headers: Record<string, string> = {
    'Content-Type': 'application/json;charset=UTF-8',
    ...((options?.headers as Record<string, string>) || {})
  }
```

- [ ] **Step 2: 提交 request.ts 修改**

```bash
git add front/src/utils/request.ts
git commit -m "fix: 前端请求头 Content-Type 添加 charset=UTF-8"
```

---

### Task 4: 数据库重建与端到端验证

- [ ] **Step 1: 重建数据库表**

在 MySQL 中删除旧表，让 Spring Boot 用新的 schema.sql 重建：

```bash
mysql -u root -proot -e "DROP TABLE IF EXISTS demo.daily_store_metrics; DROP TABLE IF EXISTS demo.store_ranking; DROP TABLE IF EXISTS demo.sys_user;"
```

- [ ] **Step 2: 启动后端并验证表字符集**

```bash
cd back && mvn spring-boot:run
```

在另一个终端验证字符集：

```bash
mysql -u root -proot -e "SHOW CREATE TABLE demo.sys_user\G" | grep -i charset
```

**Expected:** `DEFAULT CHARSET=utf8mb4`

- [ ] **Step 3: 验证种子数据中文正确存储**

```bash
mysql -u root -proot -e "SELECT id, name, store_name FROM demo.sys_user;"
```

**Expected:** 显示 `张建国` 和 `朝阳旗舰店` 而非乱码

- [ ] **Step 4: 启动前端并验证 API 响应头**

```bash
cd front && npm run dev
```

浏览器 DevTools Network 面板检查 `/api/home/user-info` 响应：
- 响应头 `Content-Type` 包含 `charset=UTF-8`
- 响应体中 `storeName` 为 `"朝阳旗舰店"`（非乱码）

- [ ] **Step 5: 页面视觉验证**

依次检查以下页面，确认门店名称中文正常显示：
- 首页 — [GreetingHeader.vue](front/src/components/home/GreetingHeader.vue) 问候语区域
- 首页 — [RankingList.vue](front/src/components/home/RankingList.vue) 排行榜
- 排行榜页 — [LeaderboardPage.vue](front/src/views/LeaderboardPage.vue)
- 门店管理页 — [StorePage.vue](front/src/views/StorePage.vue)
- 个人资料页 — [ProfileHeader.vue](front/src/components/profile/ProfileHeader.vue)

---

## 自检清单

**1. Spec 覆盖：**
- encoding-fix 规格 "数据库表字符集" → Task 1（schema.sql）
- encoding-fix 规格 "JDBC 连接使用 utf8mb4" → Task 2（application.yml JDBC URL）
- encoding-fix 规格 "SQL 初始化脚本编码" → Task 2（spring.sql.init.encoding）
- encoding-fix 规格 "Servlet 响应编码" → Task 2（server.servlet.encoding）
- encoding-fix 规格 "前端请求头声明编码" → Task 3（request.ts）
- mysql-database 规格 "Table charset" → Task 1

**2. Placeholder 扫描：** 无 TBD/TODO/占位符。

**3. 类型一致性：** 本计划只涉及配置字符串修改，无类型/接口/方法签名变更。
