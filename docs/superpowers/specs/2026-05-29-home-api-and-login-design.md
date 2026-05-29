# 首页接口 + 登录功能 — 设计方案

> 日期：2026-05-29
> 技术栈：Spring Boot 2.7.18 + MyBatis-Plus 3.5.5 + JWT + Spring Security + H2
> 范围：后端 — 登录认证 + 首页数据接口

---

## 1. 目标

将前端首页的硬编码 Mock 数据替换为真实后端接口，并新增账号密码登录功能，为后续功能迭代打好认证基础。

### 范围

- 账号密码登录（JWT + Spring Security）
- 首页 3 个数据接口（含认证）
- 数据库初始化（H2 开发阶段）
- 前端对接方案（接口契约，不在本次实现范围）

### 非目标

- 注册功能（插入 SQL 提供测试账号）
- 手机验证码登录
- 验证码/限流/防暴力破解
- 角色权限（后续在 Security 框架上扩展）

---

## 2. 数据库设计

### sys_user — 用户表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT | 主键 |
| username | VARCHAR(50) UNIQUE | 登录账号 |
| password | VARCHAR(255) | BCrypt 加密后密码 |
| name | VARCHAR(50) | 真实姓名（用于问候语） |
| store_name | VARCHAR(100) | 门店名称 |
| store_id | BIGINT | 关联门店 ID |
| phone | VARCHAR(20) | 手机号 |
| status | TINYINT DEFAULT 1 | 1-启用 0-禁用 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### store_ranking — 门店排名快照表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT | 主键 |
| store_id | BIGINT | 门店 ID |
| store_name | VARCHAR(100) | 门店名称 |
| rank | INT | 排名 |
| revenue | DECIMAL(12,2) | 营收金额 |
| stat_date | DATE | 统计日期 |

### 初始数据

- 1 个测试用户：`zhangjianguo` / `123456`
- 12 条排名记录（覆盖首页 TOP5 + 完整榜单）

---

## 3. API 设计

所有 API 返回统一格式：`{ "code": 200, "data": T, "message": "" }`

### 3.1 登录

```
POST /api/auth/login
Content-Type: application/json
Body: { "username": "zhangjianguo", "password": "123456" }

Response 200:
{
  "code": 200,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "userName": "张建国",
    "storeName": "朝阳旗舰店"
  }
}

Response 401:
{ "code": 401, "message": "用户名或密码错误", "data": null }
```

- JWT 有效期 24 小时
- payload: `{ sub: userId, username, storeId, iat, exp }`
- 方案 A（Spring Security + JWT Filter），密码 BCrypt 加密

### 3.2 登出

```
POST /api/auth/logout
Header: Authorization: Bearer <token>

Response 200: { "code": 200, "message": "已登出", "data": null }
```

- MVP 阶段仅前端清除 Token，后端不做失效处理（JWT 无状态特性）

### 3.3 用户信息

```
GET /api/home/user-info
Header: Authorization: Bearer <token>

Response 200:
{
  "code": 200,
  "data": {
    "name": "张建国",
    "storeName": "朝阳旗舰店",
    "storeId": 1
  }
}
```

### 3.4 经营 KPI

```
GET /api/home/kpi
Header: Authorization: Bearer <token>

Response 200:
{
  "code": 200,
  "data": {
    "todayRevenue": 12580,      "revenueChange": 12.5,
    "todayOrders": 86,          "ordersChange": 8.3,
    "todayCustomers": 62,       "customersChange": -3.1,
    "storeRank": 12,            "rankChange": 2,
    "monthRevenue": 386000,     "monthOrders": 2486,
    "monthRank": 12
  }
}
```

### 3.5 门店排名

```
GET /api/home/ranking
Header: Authorization: Bearer <token>

Response 200:
{
  "code": 200,
  "data": {
    "rankings": [
      { "rank": 1, "storeName": "朝阳旗舰店", "revenue": 68420 },
      { "rank": 2, "storeName": "海淀中心店", "revenue": 52300 },
      ...
    ]
  }
}
```

- 默认返回全量排名（当前 12 条），前端按需截取首页 TOP5

---

## 4. 项目分层结构

```
back/src/main/java/com/demo/
├── Application.java
├── config/
│   ├── SecurityConfig.java          # Security 过滤器链 + 密码编码器
│   └── JwtAuthenticationFilter.java # OncePerRequestFilter 实现
├── util/
│   └── JwtUtil.java                 # 生成/解析 JWT
├── entity/
│   ├── SysUser.java                 # 用户 Entity
│   └── StoreRanking.java            # 排名 Entity
├── dto/
│   ├── LoginRequest.java            # { username, password }
│   ├── LoginResponse.java           # { token, userName, storeName }
│   ├── KpiResponse.java             # KPI 字段聚合
│   └── RankingResponse.java         # 单个排名项
├── mapper/
│   ├── SysUserMapper.java           # BaseMapper<SysUser>
│   └── StoreRankingMapper.java      # BaseMapper<StoreRanking>
├── service/
│   ├── AuthService.java             # 登录校验、密码加密
│   └── HomeService.java             # 按 storeId 组装首页数据
├── controller/
│   ├── AuthController.java          # /api/auth/*
│   └── HomeController.java          # /api/home/*
└── common/
    └── Result.java                  # 统一响应封装
```

---

## 5. 认证流程

```
用户登录           Security 过滤链              业务处理
  │                    │                         │
  ├─ POST /api/auth/login ──► 放行（白名单）      │
  │                    │                         ├─ AuthService 校验
  │                    │                         ├─ 密码 BCrypt.matches()
  │                    │                         └─ 生成 JWT 返回
  │                    │                         │
  ├─ GET /api/home/kpi ──► JwtAuthenticationFilter │
  │                    ├─ 从 Header 取 Token      │
  │                    ├─ JwtUtil.parseToken()     │
  │                    ├─ 存 userId 到 SecurityContext
  │                    └─ 放行 ────────────────► HomeService
  │                                               ├─ 从 SecurityContext 取 storeId
  │                                               └─ 返回该门店 KPI 数据
```

### SecurityConfig 白名单

- `POST /api/auth/login` — 无需认证
- 其他 `/api/**` — 需要认证
- H2 Console — 允许 iframe 嵌入

---

## 6. 前端对接契约（本次不实现）

前端改造点（供后续 plan 使用）：

1. **新增 `stores/auth.ts`** — 调用 login 接口，存 Token
2. **新增 `stores/home.ts`** — 替换硬编码为 API 调用
3. **新增请求拦截器** — 自动在 Header 带 Authorization
4. **登录页面** — 账号密码表单（Vant `van-form`）
5. **路由守卫** — 无 Token 跳转登录页

```
login(credentials) → 获取 Token → 存入 localStorage
                       ↓
后续请求自动带 Header: { Authorization: "Bearer <token>" }
                       ↓
/api/home/kpi  →  替换 useHomeStore 中的 ref 硬编码
/api/home/ranking  →  替换 rankings / allRankings
/api/home/user-info  →  替换 useUserStore 中的用户信息
```

---

## 7. 依赖清单（仅新增）

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.11.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
</dependency>
```

---

## 8. 设计决策

| 决策项 | 选择 | 理由 |
|--------|------|------|
| 认证方案 | Spring Security + JWT | 用户选择，企业标准，可扩展性强 |
| 密码加密 | BCrypt | Spring Security 默认，不可逆 |
| JWT 库 | jjwt 0.11.5 | 成熟稳定，兼容 JDK 8 |
| API 拆分 | 3 个独立接口 | 用户选择，职责清晰 |
| 排名接口 | 一次返回全量 | MVP 简单，数据量小（12 条） |
| KPI 计算 | 当前返回模拟数据 | 后续对接实际经营系统后改为实时计算 |
| 数据库 | H2 内存 + 初始化 SQL | 开发阶段零配置，切换 MySQL 只需改连接配置 |
