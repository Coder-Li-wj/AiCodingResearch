# Login Auth

## Requirements

### Requirement: User login

系统 SHALL 提供账号密码登录接口，校验用户凭据后返回 JWT Token。

#### Scenario: Login success

- **WHEN** 用户以正确的用户名和密码调用 `POST /api/auth/login`
- **THEN** 系统返回 HTTP 200，响应体包含 `token`、`userName`、`storeName` 字段

#### Scenario: Login failure with wrong credentials

- **WHEN** 用户以错误的用户名或密码调用 `POST /api/auth/login`
- **THEN** 系统返回 HTTP 401，响应体 `message` 为 "用户名或密码错误"

#### Scenario: Login with disabled account

- **WHEN** 禁用状态（status=0）的用户调用 `POST /api/auth/login`
- **THEN** 系统返回 HTTP 401，响应体 `message` 为 "账户已被禁用"

### Requirement: JWT token signing

系统 SHALL 使用 HMAC-SHA256 算法签发 JWT Token，Payload 包含 `sub`（用户 ID）、`username`（登录名）、`storeId`（门店 ID）、`iat`（签发时间）、`exp`（过期时间），有效期 24 小时。

#### Scenario: Token contains required claims

- **WHEN** 用户登录成功
- **THEN** 返回的 JWT Token 解码后包含 `sub`、`username`、`storeId`、`iat`、`exp` 字段

#### Scenario: Token expires after 24 hours

- **WHEN** 使用超出 24 小时有效期的 Token 访问认证接口
- **THEN** 系统返回 HTTP 401

### Requirement: 前端 401 统一处理

当前端请求收到 HTTP 401 响应时，系统 SHALL 统一通过 auth store 的 `logout()` 方法清除所有认证状态，而非手动操作 localStorage。

#### Scenario: 通过 auth store logout 清理状态

- **WHEN** API 请求返回 401
- **THEN** 调用 auth store 的 `logout()` 方法完成状态清理
- **AND** 不使用 `window.location.href` 进行硬页面跳转
- **AND** 不使用 `localStorage.removeItem` 直接操作存储

### Requirement: Authenticated API access

系统 SHALL 对所有 `/api/**` 路径（除 `/api/auth/login` 外）进行 JWT Token 校验。请求必须在 `Authorization` Header 中携带 `Bearer <token>`。

#### Scenario: Access protected endpoint with valid token

- **WHEN** 用户携带有效 Token 访问 `GET /api/home/kpi`
- **THEN** 系统正常返回数据

#### Scenario: Access protected endpoint without token

- **WHEN** 用户未携带 Token 访问 `GET /api/home/kpi`
- **THEN** 系统返回 HTTP 401

#### Scenario: Access protected endpoint with expired token

- **WHEN** 用户携带已过期 Token 访问 `GET /api/home/kpi`
- **THEN** 系统返回 HTTP 401

### Requirement: Logout

系统 SHALL 提供登出接口。MVP 阶段后端不做 Token 失效处理，前端清除 Token 即完成登出。auth store 的 `logout()` 方法作为前端登出的唯一入口，同时被用户主动登出和 Token 过期自动登出两种场景复用。

#### Scenario: Logout returns success

- **WHEN** 用户携带有效 Token 调用 `POST /api/auth/logout`
- **THEN** 系统返回 HTTP 200，`message` 为 "已登出"

#### Scenario: Token 过期自动登出复用 logout 方法

- **WHEN** 后端返回 HTTP 401
- **THEN** 系统调用 auth store 的 `logout()` 方法清除状态（与用户主动登出使用相同逻辑）

### Requirement: Password encryption

系统 SHALL 使用 BCrypt 算法对用户密码进行不可逆加密存储，密码原文不出现在日志或响应中。

#### Scenario: Stored password is BCrypt hash

- **WHEN** 查询数据库中的用户密码字段
- **THEN** 密码以 `$2a$` 开头的 BCrypt 密文形式存储

#### Scenario: Login verification uses BCrypt matching

- **WHEN** 用户登录时提供密码原文
- **THEN** 系统通过 `BCryptPasswordEncoder.matches()` 比对密文，而非明文比对
