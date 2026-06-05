# Login Auth

## ADDED Requirements

### Requirement: 前端 401 统一处理

当前端请求收到 HTTP 401 响应时，系统 SHALL 统一通过 auth store 的 `logout()` 方法清除所有认证状态，而非手动操作 localStorage。

#### Scenario: 通过 auth store logout 清理状态

- **WHEN** API 请求返回 401
- **THEN** 调用 auth store 的 `logout()` 方法完成状态清理
- **AND** 不使用 `window.location.href` 进行硬页面跳转
- **AND** 不使用 `localStorage.removeItem` 直接操作存储

## MODIFIED Requirements

### Requirement: Logout

系统 SHALL 提供登出接口。MVP 阶段后端不做 Token 失效处理，前端清除 Token 即完成登出。auth store 的 `logout()` 方法作为前端登出的唯一入口，同时被用户主动登出和 Token 过期自动登出两种场景复用。

#### Scenario: Logout returns success

- **WHEN** 用户携带有效 Token 调用 `POST /api/auth/logout`
- **THEN** 系统返回 HTTP 200，`message` 为 "已登出"

#### Scenario: Token 过期自动登出复用 logout 方法

- **WHEN** 后端返回 HTTP 401
- **THEN** 系统调用 auth store 的 `logout()` 方法清除状态（与用户主动登出使用相同逻辑）
