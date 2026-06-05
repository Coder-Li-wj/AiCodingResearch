# Token 过期处理优化 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 当 API 请求返回 401 时，统一通过 auth store 的 `logout()` 清除状态、用 Vant `showToast` 提示用户、用 Vue Router 导航跳转登录页并携带 redirect 参数。

**Architecture:** `request.ts` 的 401 分支使用动态 `import()` 加载 auth store 和 router 实例来打破循环依赖。auth store 的 `logout()` 成为清除认证状态的唯一入口，同时被用户主动登出和 Token 过期自动登出复用。LoginPage 增加对 `redirect` query 参数的支持。

**Tech Stack:** Vue 3.5 + Pinia 3 + Vue Router 4 + Vant 4.9 + TypeScript 6.0 + Vitest 4.1

**循环依赖分析：**
- `stores/auth.ts` → 静态导入 `request.ts`（`import { request } from '../utils/request'`）
- `stores/user.ts` → 静态导入 `request.ts`
- `stores/home.ts` → 静态导入 `request.ts`
- `router/index.ts` → 静态导入 views → views 导入 stores → stores 导入 `request.ts`
- 因此 `request.ts` 不能静态导入 auth store 或 router，必须在运行时动态加载

---

### Task 1: 修改 request.ts 的 401 拦截逻辑

**Files:**
- Modify: `front/src/utils/request.ts`

- [ ] **Step 1: 将 401 处理改为动态导入方式**

将 `request.ts` 中第 29-34 行的 401 处理块替换为以下内容：

```typescript
  if (res.status === 401) {
    const [{ useAuthStore }, { showToast }, router] = await Promise.all([
      import('../stores/auth'),
      import('vant'),
      import('../router')
    ])

    useAuthStore().logout()

    showToast('登录已过期，请重新登录')

    const currentPath = router.default.currentRoute.value.fullPath
    router.default.replace({ name: 'Login', query: { redirect: currentPath } })

    throw new Error('登录已过期，请重新登录')
  }
```

**修改前的代码（第 29-34 行）：**
```typescript
  if (res.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    window.location.href = '/login'
    throw new Error('未授权，请重新登录')
  }
```

修改后的完整文件应为：

```typescript
const BASE_URL = '/api'

interface Result<T> {
  code: number
  data: T
  message: string
}

function getToken(): string | null {
  return localStorage.getItem('token')
}

export async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...((options?.headers as Record<string, string>) || {})
  }

  const token = getToken()
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  const res = await fetch(`${BASE_URL}${url}`, {
    ...options,
    headers
  })

  if (res.status === 401) {
    const [{ useAuthStore }, { showToast }, router] = await Promise.all([
      import('../stores/auth'),
      import('vant'),
      import('../router')
    ])

    useAuthStore().logout()

    showToast('登录已过期，请重新登录')

    const currentPath = router.default.currentRoute.value.fullPath
    router.default.replace({ name: 'Login', query: { redirect: currentPath } })

    throw new Error('登录已过期，请重新登录')
  }

  const json: Result<T> = await res.json()

  if (json.code !== 200) {
    throw new Error(json.message || '请求失败')
  }

  return json.data
}
```

- [ ] **Step 2: 验证 TypeScript 编译通过**

```bash
cd front && npx vue-tsc --noEmit
```

预期：无类型错误。Vite 原生支持动态 `import()`，TypeScript 也不需要对动态导入做额外配置。

- [ ] **Step 3: 提交**

```bash
git add front/src/utils/request.ts
git commit -m "fix: 优化 Token 过期处理 — 统一通过 auth store logout 清除、Toast 提示、Router 跳转

401 拦截从手动操作 localStorage + window.location.href 硬刷新改为：
- 动态导入 auth store 和 router 打破循环依赖
- 调用 auth store logout() 统一清除状态
- Vant showToast 提示用户
- Vue Router replace 跳转并携带 redirect 参数

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

### Task 2: 修改 LoginPage 支持登录后回跳

**Files:**
- Modify: `front/src/views/LoginPage.vue`

- [ ] **Step 1: 修改 onLogin 成功后的跳转逻辑**

将 `LoginPage.vue` 中 `onLogin` 函数的第 28 行 `router.replace('/')` 替换为读取 `redirect` query 参数：

```typescript
    const redirect = router.currentRoute.value.query.redirect as string | undefined
    router.replace(redirect || '/')
```

**修改前的代码（第 27-28 行）：**
```typescript
    await auth.login(username.value.trim(), password.value)
    router.replace('/')
```

**修改后的代码（第 27-29 行）：**
```typescript
    await auth.login(username.value.trim(), password.value)
    const redirect = router.currentRoute.value.query.redirect as string | undefined
    router.replace(redirect || '/')
```

- [ ] **Step 2: 验证 TypeScript 编译通过**

```bash
cd front && npx vue-tsc --noEmit
```

预期：无类型错误。

- [ ] **Step 3: 提交**

```bash
git add front/src/views/LoginPage.vue
git commit -m "feat: LoginPage 支持登录后回跳 — 读取 redirect query 参数

登录成功后检查路由 query 中的 redirect 参数，有则跳转到该路径，无则默认跳转到 /。

配合 Token 过期 401 拦截中的 redirect 传参使用，用户在登录过期后可回到之前的页面。

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

### Task 3: 更新 LoginPage 测试

**Files:**
- Modify: `front/src/views/__tests__/LoginPage.test.ts`

- [ ] **Step 1: 添加 redirect 回跳测试用例**

在测试文件末尾（第 268 行 `})` 之后、文件结束之前）添加新的测试分组：

```typescript
// ============================================================
// 9. Redirect 回跳（2）
// ============================================================
describe('LoginPage - Redirect 回跳', () => {
  it('登录成功后跳转到 redirect 参数指定的页面', async () => {
    const user = userEvent.setup()
    const { router } = renderComponent()
    await router.push({ name: 'Login', query: { redirect: '/leaderboard' } })
    await router.isReady()

    mockLogin.mockResolvedValue({ token: 'xxx', userName: 'u1', storeName: 's1' })

    await user.type(screen.getByPlaceholderText('请输入用户名'), 'user1')
    await user.type(screen.getByPlaceholderText('请输入密码'), 'pass1')
    await user.click(screen.getByRole('button', { name: '登录' }))
    await router.isReady()

    expect(mockLogin).toHaveBeenCalledWith('user1', 'pass1')
    expect(router.currentRoute.value.path).toBe('/leaderboard')
  })

  it('无 redirect 参数时登录成功跳转首页', async () => {
    const user = userEvent.setup()
    const { router } = renderComponent()
    mockLogin.mockResolvedValue({ token: 'xxx', userName: 'u1', storeName: 's1' })

    await user.type(screen.getByPlaceholderText('请输入用户名'), 'user1')
    await user.type(screen.getByPlaceholderText('请输入密码'), 'pass1')
    await user.click(screen.getByRole('button', { name: '登录' }))
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/')
  })
})
```

- [ ] **Step 2: 运行新增测试验证失败（TDD 红灯）**

```bash
cd front && npx vitest run src/views/__tests__/LoginPage.test.ts
```

预期：新增的两个测试 FAIL，因为 LoginPage 还没修改（第 2 个测试可能通过因为现有逻辑就是跳 `/`，但第 1 个会失败因为还没读 redirect）。

实际上此时 Task 2 已经完成，所以这些测试应该直接 PASS。

- [ ] **Step 3: 运行所有测试确认通过**

```bash
cd front && npx vitest run
```

预期：全部 10 组测试（原有 8 组 + 新增 2 组）PASS。

- [ ] **Step 4: 提交**

```bash
git add front/src/views/__tests__/LoginPage.test.ts
git commit -m "test: 新增 LoginPage redirect 回跳测试用例

- 登录成功后跳转到 redirect 参数指定的页面
- 无 redirect 参数时登录成功跳转首页

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

### Task 4: 全量回归验证

- [ ] **Step 1: 运行全量测试**

```bash
cd front && npx vitest run
```

预期：所有测试 PASS，总数应为 10 组（原 8 组 LoginPage 测试 + 新增 2 组 redirect 测试）。

- [ ] **Step 2: 验证开发服务器启动正常**

```bash
cd front && npx vite build
```

预期：构建成功，无警告或错误。特别注意动态 import 的 chunk 分割是否正常（Vite 应自动处理）。

---

## 自检清单

**1. Spec 覆盖检查：**
- ✅ `token-expiry-handling/spec.md` → 需求"Token 过期时清除所有本地缓存" → Task 1 (调用 `logout()`)
- ✅ `token-expiry-handling/spec.md` → 需求"Token 过期时弹窗提示用户" → Task 1 (`showToast`)
- ✅ `token-expiry-handling/spec.md` → 需求"Token 过期后使用路由导航跳转登录页" → Task 1 (`router.replace` + redirect)
- ✅ `login-auth/spec.md` → 需求"前端 401 统一处理" → Task 1 (通过 auth store logout)
- ✅ `login-auth/spec.md` → 需求"Logout" 扩充 → Task 1 (复用 logout 方法)
- ✅ `login-auth/spec.md` → 场景"登录成功后跳回原页面" → Task 2 (LoginPage redirect)

**2. 可用性验证：**
- ✅ 无 TBD/TODO/占位符
- ✅ 每个代码步骤都包含完整可执行的代码
- ✅ 所有文件路径精确
- ✅ 所有命令包含预期结果

**3. 类型一致性：**
- ✅ `request.ts` 和 `LoginPage.vue` 中的 `redirect` query 参数名一致
- ✅ `request.ts` 中 `router.default.currentRoute.value.fullPath` 与 router 实例 API 一致
- ✅ auth store `logout()` 方法签名在 plan 和现有代码中一致
