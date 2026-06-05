## Context

当前 `request.ts` 在收到 401 响应时直接操作 `window.location.href` 进行硬页面跳转。这种方式有以下问题：

- **用户体验差**：页面硬刷新，无法携带 `redirect` 参数实现登录后回跳
- **状态清理不完整**：手动清除 `token` 和 `user` 两个 key，遗漏了 `userName` 和 `storeName`，且 Pinia auth store 的响应式状态未被同步
- **无用户提示**：用户突然跳转到登录页，不知道发生了什么

项目使用 Vant 4（`showToast` 可直接导入）、Pinia（auth store 有完整的 `logout()` 方法）、Vue Router 4（支持 `replace` + `query`）。

## Goals / Non-Goals

**Goals:**
- 401 时统一通过 auth store 的 `logout()` 清理所有状态，避免清理遗漏
- 使用 Vant `showToast` 弹出用户可见的提示
- 使用 Vue Router 导航替代硬跳转，携带 `redirect` 参数实现登录后回跳
- 解决 `request.ts` 与 auth store/router 之间的循环依赖

**Non-Goals:**
- 不修改后端 JWT 过期策略
- 不修改刷新 token 的机制（目前无 refresh token）
- 不修改路由守卫逻辑
- 不修改 auth store 的 `logout()` 实现

## Decisions

### 1. 使用动态 import 解决循环依赖

**选择**：在 401 处理分支内使用 `const { useAuthStore } = await import('../stores/auth')` 和 `const router = (await import('../router')).default` 动态导入。

**原因**：
- `stores/auth.ts` 静态导入了 `request.ts`（`import { request } from '../utils/request'`）
- `router/index.ts` 静态导入了 views，views 导入了 stores，stores 导入了 `request.ts`
- 在 `request.ts` 中静态导入任意一个都会形成循环依赖，导致运行时获取到未初始化的模块
- 动态 `import()` 在运行时按需加载，此时所有模块已完成初始化，不存在循环依赖问题

**备选方案**：将 logout 逻辑复制一份到 request.ts 中。不采用，因为会导致状态清理逻辑分散在两处。

### 2. 使用 `showToast` 而非 `showNotifyToast`

**选择**：使用 Vant 4 的 `showToast`。

**原因**：`showToast` 是轻量级居中提示，2 秒后自动消失，适合"操作结果反馈"场景。`showNotifyToast` 是顶部通知条，更适合系统级通知。Token 过期属于操作结果反馈场景。

### 3. 401 处理中不调用后端 logout API

**选择**：不在 401 拦截中请求 `POST /api/auth/logout`。

**原因**：Token 已过期，后端已无法验证身份，调用 logout API 也会返回 401，无实际意义。仅做前端清理即可。

## Risks / Trade-offs

- **风险**：动态 import 可能在某些打包环境下产生额外的网络请求（code splitting）→ **缓解**：动态 import 的模块已经被静态引用链包含，Vite 会自动识别并复用已有 chunk，不会产生额外请求
- **风险**：多请求并发时可能触发多次 toast 和多次清理→ **缓解**：auth store 的 `logout()` 具有幂等性（重复调用不会出错），Vant `showToast` 默认是单例（新 toast 会替换旧 toast），行为合理
