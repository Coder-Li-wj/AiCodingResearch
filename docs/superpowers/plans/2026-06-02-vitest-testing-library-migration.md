# Vitest + Testing Library 测试框架迁移 — 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将前端测试从 @vue/test-utils 迁移到 @testing-library/vue，用 Testing Library 风格重写 LoginPage.test.ts

**Architecture:** 单文件重写 — 移除 @vue/test-utils 依赖，安装 @testing-library/vue + user-event + jest-dom，新增 vitest.setup.ts 注册 jest-dom 匹配器，微调 vite.config.ts 测试配置，用 render/screen/userEvent 重写 20 个测试用例

**Tech Stack:** Vitest 4 + @testing-library/vue 9 + @testing-library/user-event 14 + @testing-library/jest-dom 6

---

## 文件结构

| 操作 | 文件 | 职责 |
|------|------|------|
| 修改 | `front/package.json` | 依赖变更：移除 @vue/test-utils，添加 3 个 Testing Library 包 |
| 创建 | `front/vitest.setup.ts` | 注册 jest-dom 匹配器到 Vitest |
| 修改 | `front/vite.config.ts` | test 配置：移除 `/// <reference types="vitest" />`，新增 setupFiles，移除 globals |
| 删除+创建 | `front/src/views/__tests__/LoginPage.test.ts` | 用 Testing Library API 重写 |

---

### Task 1: 依赖变更

**Files:**
- Modify: `front/package.json`

- [ ] **Step 1.1: 卸载 @vue/test-utils，安装 Testing Library 包**

```bash
cd front && npm uninstall @vue/test-utils && npm install --save-dev @testing-library/vue @testing-library/user-event @testing-library/jest-dom
```

- [ ] **Step 1.2: 验证 package.json devDependencies**

```bash
cd front && node -e "const p = require('./package.json'); const d = p.devDependencies; console.log('jest-dom:', d['@testing-library/jest-dom']); console.log('user-event:', d['@testing-library/user-event']); console.log('vue:', d['@testing-library/vue']); console.log('vue-test-utils:', d['@vue/test-utils']);"
```

Expected: jest-dom/user-event/vue 有版本号，vue-test-utils 为 `undefined`。

- [ ] **Step 1.3: 安装依赖**

```bash
cd front && npm install
```

- [ ] **Step 1.4: 提交**

```bash
git add front/package.json front/package-lock.json
git commit -m "chore: replace @vue/test-utils with @testing-library/vue, user-event, jest-dom"
```

---

### Task 2: 配置更新

**Files:**
- Create: `front/vitest.setup.ts`
- Modify: `front/vite.config.ts`

- [ ] **Step 2.1: 新建 vitest.setup.ts**

创建 `front/vitest.setup.ts`：

```ts
import '@testing-library/jest-dom/vitest'
```

- [ ] **Step 2.2: 修改 vite.config.ts**

当前 `front/vite.config.ts` 内容：
```ts
/// <reference types="vitest" />
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import Components from 'unplugin-vue-components/vite'
import { VantResolver } from '@vant/auto-import-resolver'

export default defineConfig({
  plugins: [
    vue(),
    Components({
      resolvers: [VantResolver()]
    })
  ],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  test: {
    environment: 'jsdom',
    globals: true,
    css: true,
    server: {
      deps: {
        inline: ['vant']
      }
    }
  }
})
```

修改为（移除 `/// <reference types="vitest" />`，移除 `globals: true`，新增 `setupFiles`）：

```ts
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import Components from 'unplugin-vue-components/vite'
import { VantResolver } from '@vant/auto-import-resolver'

export default defineConfig({
  plugins: [
    vue(),
    Components({
      resolvers: [VantResolver()]
    })
  ],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  test: {
    environment: 'jsdom',
    css: true,
    setupFiles: ['./vitest.setup.ts'],
    server: {
      deps: {
        inline: ['vant']
      }
    }
  }
})
```

- [ ] **Step 2.3: 提交**

```bash
git add front/vitest.setup.ts front/vite.config.ts
git commit -m "chore: add vitest.setup.ts for jest-dom matchers, update vite config"
```

---

### Task 3: 测试文件重写

**Files:**
- Delete: `front/src/views/__tests__/LoginPage.test.ts`
- Create: `front/src/views/__tests__/LoginPage.test.ts`

- [ ] **Step 3.1: 删除现有测试文件**

```bash
rm front/src/views/__tests__/LoginPage.test.ts
```

- [ ] **Step 3.2: 创建新的 LoginPage.test.ts**

创建 `front/src/views/__tests__/LoginPage.test.ts`，完整内容如下：

```ts
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen } from '@testing-library/vue'
import userEvent from '@testing-library/user-event'
import { createPinia, setActivePinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import LoginPage from '../LoginPage.vue'

const { mockLogin } = vi.hoisted(() => ({
  mockLogin: vi.fn()
}))

vi.mock('../../stores/auth', () => ({
  useAuthStore: vi.fn(() => ({
    login: mockLogin
  }))
}))

function renderComponent() {
  const pinia = createPinia()
  setActivePinia(pinia)
  const router = createRouter({
    history: createWebHistory(),
    routes: [
      { path: '/', name: 'Home', component: { template: '<div>home</div>' } },
      { path: '/login', component: LoginPage }
    ]
  })
  return { ...render(LoginPage, { global: { plugins: [pinia, router] } }), router }
}

beforeEach(() => {
  mockLogin.mockReset()
})

// ============================================================
// 1. 表单校验
// ============================================================
describe('LoginPage - 表单校验', () => {
  it('空用户名点击登录显示"请输入用户名"', async () => {
    const user = userEvent.setup()
    renderComponent()
    await user.click(screen.getByRole('button', { name: '登录' }))
    expect(screen.getByText('请输入用户名')).toBeInTheDocument()
  })

  it('空密码点击登录显示"请输入密码"', async () => {
    const user = userEvent.setup()
    renderComponent()
    await user.type(screen.getByPlaceholderText('请输入用户名'), 'testuser')
    await user.click(screen.getByRole('button', { name: '登录' }))
    expect(screen.getByText('请输入密码')).toBeInTheDocument()
  })

  it('填入用户名后错误提示消失', async () => {
    const user = userEvent.setup()
    renderComponent()
    await user.click(screen.getByRole('button', { name: '登录' }))
    expect(screen.getByText('请输入用户名')).toBeInTheDocument()

    await user.type(screen.getByPlaceholderText('请输入用户名'), 'user1')
    await user.type(screen.getByPlaceholderText('请输入密码'), 'pass1')
    mockLogin.mockResolvedValue({ token: 'xxx', userName: 'user1', storeName: 's1' })
    await user.click(screen.getByRole('button', { name: '登录' }))

    expect(screen.queryByText('请输入用户名')).not.toBeInTheDocument()
  })
})

// ============================================================
// 2. 登录流程
// ============================================================
describe('LoginPage - 登录流程', () => {
  it('登录成功跳转首页', async () => {
    const user = userEvent.setup()
    const { router } = renderComponent()
    mockLogin.mockResolvedValue({ token: 'xxx', userName: 'u1', storeName: 's1' })

    await user.type(screen.getByPlaceholderText('请输入用户名'), 'user1')
    await user.type(screen.getByPlaceholderText('请输入密码'), 'pass1')
    await user.click(screen.getByRole('button', { name: '登录' }))
    await router.isReady()

    expect(mockLogin).toHaveBeenCalledWith('user1', 'pass1')
    expect(router.currentRoute.value.path).toBe('/')
  })

  it('登录失败显示服务端错误信息', async () => {
    const user = userEvent.setup()
    renderComponent()
    mockLogin.mockRejectedValue(new Error('用户名或密码错误'))

    await user.type(screen.getByPlaceholderText('请输入用户名'), 'user1')
    await user.type(screen.getByPlaceholderText('请输入密码'), 'wrong')
    await user.click(screen.getByRole('button', { name: '登录' }))

    expect(screen.getByText('用户名或密码错误')).toBeInTheDocument()
  })

  it('登录失败无 message 时显示默认错误', async () => {
    const user = userEvent.setup()
    renderComponent()
    mockLogin.mockRejectedValue({})

    await user.type(screen.getByPlaceholderText('请输入用户名'), 'user1')
    await user.type(screen.getByPlaceholderText('请输入密码'), 'pass1')
    await user.click(screen.getByRole('button', { name: '登录' }))

    expect(screen.getByText('登录失败，请重试')).toBeInTheDocument()
  })
})

// ============================================================
// 3. Loading 状态
// ============================================================
describe('LoginPage - Loading 状态', () => {
  it('登录中按钮显示 loading', async () => {
    const user = userEvent.setup()
    renderComponent()
    mockLogin.mockReturnValue(new Promise(() => {}))

    await user.type(screen.getByPlaceholderText('请输入用户名'), 'user1')
    await user.type(screen.getByPlaceholderText('请输入密码'), 'pass1')
    await user.click(screen.getByRole('button', { name: '登录' }))

    // van-button loading 状态下按钮文本变为 loading-text
    expect(screen.getByRole('button')).toHaveTextContent('登录中')
  })

  it('登录完成后 loading 关闭', async () => {
    const user = userEvent.setup()
    renderComponent()
    mockLogin.mockRejectedValue(new Error('err'))

    await user.type(screen.getByPlaceholderText('请输入用户名'), 'user1')
    await user.type(screen.getByPlaceholderText('请输入密码'), 'pass1')
    await user.click(screen.getByRole('button', { name: '登录' }))

    // loading 关闭后按钮恢复显示"登录"
    expect(screen.getByRole('button')).toHaveTextContent('登录')
  })
})

// ============================================================
// 4. 初始状态
// ============================================================
describe('LoginPage - 初始状态', () => {
  it('页面渲染后不显示错误提示', () => {
    renderComponent()
    expect(screen.queryByText('请输入用户名')).not.toBeInTheDocument()
    expect(screen.queryByText('请输入密码')).not.toBeInTheDocument()
  })

  it('输入框初始为空', () => {
    renderComponent()
    const usernameInput = screen.getByPlaceholderText('请输入用户名') as HTMLInputElement
    const passwordInput = screen.getByPlaceholderText('请输入密码') as HTMLInputElement
    expect(usernameInput.value).toBe('')
    expect(passwordInput.value).toBe('')
  })
})

// ============================================================
// 5. UI 视觉结构 — 头部
// ============================================================
describe('LoginPage - UI 头部', () => {
  it('渲染渐变装饰头部区域', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.header-section')).toBeInTheDocument()
  })

  it('渲染三个装饰光斑', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.deco-1')).toBeInTheDocument()
    expect(container.querySelector('.deco-2')).toBeInTheDocument()
    expect(container.querySelector('.deco-3')).toBeInTheDocument()
  })

  it('渲染毛玻璃 Logo 图标', () => {
    renderComponent()
    expect(screen.getByText('🏪')).toBeInTheDocument()
  })

  it('渲染主标题和英文副标题', () => {
    renderComponent()
    expect(screen.getByText('商户管理平台')).toBeInTheDocument()
    expect(screen.getByText('FRANCHISE MANAGEMENT')).toBeInTheDocument()
  })

  it('渲染分隔线', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.divider')).toBeInTheDocument()
    expect(container.querySelector('.divider-line.left')).toBeInTheDocument()
    expect(container.querySelector('.divider-dot')).toBeInTheDocument()
    expect(container.querySelector('.divider-line.right')).toBeInTheDocument()
  })
})

// ============================================================
// 6. UI 视觉结构 — 表单卡片
// ============================================================
describe('LoginPage - UI 表单', () => {
  it('渲染 form-card 容器', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.form-card')).toBeInTheDocument()
  })

  it('渲染两个输入框', () => {
    renderComponent()
    expect(screen.getByPlaceholderText('请输入用户名')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('请输入密码')).toBeInTheDocument()
  })

  it('输入框为 text 和 password 类型', () => {
    renderComponent()
    const textInput = screen.getByPlaceholderText('请输入用户名')
    const passwordInput = screen.getByPlaceholderText('请输入密码')
    expect(textInput).toHaveAttribute('type', 'text')
    expect(passwordInput).toHaveAttribute('type', 'password')
  })

  it('输入框有 autocomplete 属性', () => {
    renderComponent()
    expect(screen.getByPlaceholderText('请输入用户名')).toHaveAttribute('autocomplete', 'username')
    expect(screen.getByPlaceholderText('请输入密码')).toHaveAttribute('autocomplete', 'current-password')
  })

  it('渲染忘记密码链接', () => {
    renderComponent()
    expect(screen.getByText('忘记密码？')).toBeInTheDocument()
  })

  it('渲染注册引导文案', () => {
    renderComponent()
    expect(screen.getByText('还没有账号？')).toBeInTheDocument()
    expect(screen.getByText('立即注册')).toBeInTheDocument()
  })

  it('渲染登录按钮', () => {
    renderComponent()
    const btn = screen.getByRole('button', { name: '登录' })
    expect(btn).toBeInTheDocument()
  })
})

// ============================================================
// 7. UI 视觉结构 — 底部
// ============================================================
describe('LoginPage - UI 底部', () => {
  it('渲染底部装饰点容器', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.bottom-dots')).toBeInTheDocument()
  })

  it('渲染 3 个装饰圆点', () => {
    const { container } = renderComponent()
    const dots = container.querySelectorAll('.dot')
    expect(dots.length).toBe(3)
  })

  it('装饰点透明度依次为 0.2 / 0.15 / 0.1', () => {
    const { container } = renderComponent()
    const dots = container.querySelectorAll('.dot')
    expect((dots[0] as HTMLElement).style.opacity).toBe('0.2')
    expect((dots[1] as HTMLElement).style.opacity).toBe('0.15')
    expect((dots[2] as HTMLElement).style.opacity).toBe('0.1')
  })
})

// ============================================================
// 8. v-model 双向绑定
// ============================================================
describe('LoginPage - v-model 绑定', () => {
  it('输入用户名后值同步更新', async () => {
    const user = userEvent.setup()
    renderComponent()
    const input = screen.getByPlaceholderText('请输入用户名') as HTMLInputElement
    await user.type(input, 'zhangsan')
    expect(input.value).toBe('zhangsan')
  })

  it('输入密码后值同步更新', async () => {
    const user = userEvent.setup()
    renderComponent()
    const input = screen.getByPlaceholderText('请输入密码') as HTMLInputElement
    await user.type(input, 'secret123')
    expect(input.value).toBe('secret123')
  })
})
```

- [ ] **Step 3.3: 提交**

```bash
git add front/src/views/__tests__/LoginPage.test.ts
git commit -m "test: rewrite LoginPage tests with @testing-library/vue and user-event"
```

---

### Task 4: 验证

**Files:**
- 无代码变更

- [ ] **Step 4.1: 运行测试**

```bash
cd front && npm test
```

Expected: 20 个测试全部通过，exit code 0。

- [ ] **Step 4.2: 确认无 @vue/test-utils 残留引用**

```bash
cd front && grep -r "vue/test-utils" src/ --include="*.ts" --include="*.vue"
```

Expected: 无输出（无残留引用）。

- [ ] **Step 4.3: 提交**

```bash
# 无文件需要提交，上一步已提交
```
