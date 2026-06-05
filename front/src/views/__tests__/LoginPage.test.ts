import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, cleanup } from '@testing-library/vue'
import userEvent from '@testing-library/user-event'
import { createPinia, setActivePinia } from 'pinia'
import { createRouter, createMemoryHistory } from 'vue-router'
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
  cleanup()
  const pinia = createPinia()
  setActivePinia(pinia)
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'Home', component: { template: '<div>home</div>' } },
      { path: '/login', name: 'Login', component: LoginPage }
    ]
  })
  return { ...render(LoginPage, { global: { plugins: [pinia, router] } }), router }
}

beforeEach(() => {
  mockLogin.mockReset()
})

// ============================================================
// 1. 表单校验（3）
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

  it('校验通过后错误提示消失', async () => {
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
// 2. 登录流程（3）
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
// 3. Loading 状态（2）
// ============================================================
describe('LoginPage - Loading 状态', () => {
  it('登录中按钮显示 loading', async () => {
    const user = userEvent.setup()
    renderComponent()
    mockLogin.mockReturnValue(new Promise(() => {}))

    await user.type(screen.getByPlaceholderText('请输入用户名'), 'user1')
    await user.type(screen.getByPlaceholderText('请输入密码'), 'pass1')
    await user.click(screen.getByRole('button', { name: '登录' }))

    expect(screen.getByRole('button', { name: /登录/ })).toHaveTextContent('登录中...')
  })

  it('登录完成后 loading 关闭', async () => {
    const user = userEvent.setup()
    renderComponent()
    mockLogin.mockRejectedValue(new Error('err'))

    await user.type(screen.getByPlaceholderText('请输入用户名'), 'user1')
    await user.type(screen.getByPlaceholderText('请输入密码'), 'pass1')
    await user.click(screen.getByRole('button', { name: '登录' }))

    expect(screen.getByRole('button', { name: /登录/ })).toHaveTextContent('登录')
  })
})

// ============================================================
// 4. 初始状态（2）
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
// 5. UI 视觉结构 — 头部（4）
// ============================================================
describe('LoginPage - UI 头部', () => {
  it('渲染渐变装饰头部区域', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.header-section')).toBeInTheDocument()
  })

  it('渲染装饰光斑和分隔线', () => {
    const { container } = renderComponent()
    // 三个装饰光斑
    expect(container.querySelector('.deco-1')).toBeInTheDocument()
    expect(container.querySelector('.deco-2')).toBeInTheDocument()
    expect(container.querySelector('.deco-3')).toBeInTheDocument()
    // 分隔线
    expect(container.querySelector('.divider')).toBeInTheDocument()
    expect(container.querySelector('.divider-line.left')).toBeInTheDocument()
    expect(container.querySelector('.divider-dot')).toBeInTheDocument()
    expect(container.querySelector('.divider-line.right')).toBeInTheDocument()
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
})

// ============================================================
// 6. UI 视觉结构 — 表单卡片（4）
// ============================================================
describe('LoginPage - UI 表单', () => {
  it('渲染 form-card 容器和输入框', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.form-card')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('请输入用户名')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('请输入密码')).toBeInTheDocument()
  })

  it('输入框属性正确', () => {
    renderComponent()
    const textInput = screen.getByPlaceholderText('请输入用户名')
    const passwordInput = screen.getByPlaceholderText('请输入密码')
    expect(textInput).toHaveAttribute('type', 'text')
    expect(passwordInput).toHaveAttribute('type', 'password')
    expect(textInput).toHaveAttribute('autocomplete', 'username')
    expect(passwordInput).toHaveAttribute('autocomplete', 'current-password')
  })

  it('渲染输入框图标、忘记密码链接和注册引导', () => {
    const { container } = renderComponent()
    // 输入框 icon
    const icons = container.querySelectorAll('.input-icon')
    expect(icons.length).toBe(2)
    expect(icons[0].textContent).toBe('👤')
    expect(icons[1].textContent).toBe('🔒')
    // 忘记密码
    expect(screen.getByText('忘记密码？')).toBeInTheDocument()
    // 注册引导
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
// 7. UI 视觉结构 — 底部（1）
// ============================================================
describe('LoginPage - UI 底部', () => {
  it('渲染底部 3 个装饰圆点', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.bottom-dots')).toBeInTheDocument()
    const dots = container.querySelectorAll('.dot')
    expect(dots.length).toBe(3)
  })
})

// ============================================================
// 8. v-model 双向绑定（2）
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

// ============================================================
// 9. Redirect 回跳（1）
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
})
