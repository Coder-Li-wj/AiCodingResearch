# Token Expiry Handling

## ADDED Requirements

### Requirement: Token 过期时清除所有本地缓存

当后端返回 HTTP 401 状态码时，系统 SHALL 清除所有与认证相关的本地存储数据，包括 `token`、`userName`、`storeName`，并同步重置 Pinia auth store 的响应式状态。

#### Scenario: 单次 401 请求清理

- **WHEN** 用户发起 API 请求且后端返回 401
- **THEN** localStorage 中移除 `token`、`userName`、`storeName` 三个 key
- **AND** Pinia auth store 中的 `token`、`userName`、`storeName` 均变为空字符串
- **AND** Pinia auth store 中的 `isLoggedIn` 变为 false

#### Scenario: 多次 401 并发请求不重复出错

- **WHEN** 多个 API 请求同时返回 401
- **THEN** 每个请求均触发清理，但不会因重复清理而抛出异常

### Requirement: Token 过期时弹窗提示用户

当后端返回 HTTP 401 状态码时，系统 SHALL 使用 Vant 的 `showToast` 展示"登录已过期，请重新登录"提示信息。

#### Scenario: Toast 展示

- **WHEN** 用户发起 API 请求且后端返回 401
- **THEN** 页面上展示 `showToast` 提示，内容为"登录已过期，请重新登录"

### Requirement: Token 过期后使用路由导航跳转登录页

当后端返回 HTTP 401 状态码时，系统 SHALL 使用 Vue Router 的 `replace` 方法跳转到登录页，并携带当前页面路径作为 `redirect` 查询参数。

#### Scenario: 路由重定向携带原页面路径

- **WHEN** 用户在 `/home` 页面发起 API 请求且后端返回 401
- **THEN** 页面路由跳转到 `/login?redirect=/home`

#### Scenario: 登录成功后跳回原页面

- **WHEN** 用户在 `/login?redirect=/leaderboard` 页面输入正确的用户名密码完成登录
- **THEN** 登录成功后路由跳转到 `/leaderboard`
