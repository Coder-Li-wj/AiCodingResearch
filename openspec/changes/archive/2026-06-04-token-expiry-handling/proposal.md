## Why

当前 Token 过期处理存在三个问题：(1) 使用 `window.location.href` 硬刷新跳转，用户体验差且无法携带重定向参数；(2) localStorage 清理不完整，遗漏了 `userName` 和 `storeName`，也未同步清除 Pinia store 状态；(3) 没有用户提示，用户突然被踢到登录页感到困惑。

## What Changes

- **修复**：`request.ts` 中 401 拦截改为调用 auth store 的 `logout()` 方法，确保 localStorage 和 Pinia 状态一并清除
- **新增**：Token 过期时使用 Vant 的 `showToast` 弹出提示"登录已过期，请重新登录"
- **修复**：将硬跳转 `window.location.href` 改为 Vue Router 的 `router.replace`，支持携带 `redirect` 参数，登录后可回到原页面
- **新增**：`request.ts` 通过延迟导入解决与 auth store、router 的循环依赖问题

## Capabilities

### New Capabilities
- `token-expiry-handling`: 全局 Token 过期拦截处理，包括清除本地缓存、弹出用户提示、路由重定向到登录页

### Modified Capabilities
- `login-auth`: Token 过期时的清理流程从手动清除 localStorage 改为统一调用 auth store 的 logout 方法，401 重定向方式从硬跳转改为 Vue Router 导航

## Impact

- `front/src/utils/request.ts`：401 拦截逻辑重写
- `front/src/stores/auth.ts`：无直接改动，但其 `logout()` 方法变为 401 处理的统一入口
- `front/src/router/index.ts`：无直接改动，但路由守卫的 `redirect` 参数将在登录成功后生效
