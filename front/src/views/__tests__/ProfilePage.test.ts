import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, cleanup } from '@testing-library/vue'
import userEvent from '@testing-library/user-event'
import { createPinia, setActivePinia } from 'pinia'
import { createRouter, createMemoryHistory } from 'vue-router'
import ProfilePage from '../ProfilePage.vue'

const { mockLogout } = vi.hoisted(() => ({
  mockLogout: vi.fn()
}))

vi.mock('../../stores/auth', () => ({
  useAuthStore: vi.fn(() => ({
    logout: mockLogout
  }))
}))

vi.mock('../../stores/user', () => ({
  useUserStore: vi.fn(() => ({
    name: '',
    storeName: '',
    fetchUserInfo: vi.fn()
  }))
}))

// 桩化子组件，避免渲染内部细节
vi.mock('../../components/profile/ProfileHeader.vue', () => ({
  default: { template: '<div class="mock-profile-header">ProfileHeader</div>' }
}))
vi.mock('../../components/profile/CreditScore.vue', () => ({
  default: { template: '<div class="mock-credit-score">CreditScore</div>' }
}))
vi.mock('../../components/profile/AgreementList.vue', () => ({
  default: { template: '<div class="mock-agreement-list">AgreementList</div>' }
}))

function renderComponent() {
  cleanup()
  const pinia = createPinia()
  setActivePinia(pinia)
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/profile', name: 'Profile', component: ProfilePage },
      { path: '/wallet', name: 'Wallet', component: { template: '<div>wallet page</div>' } },
      { path: '/login', name: 'Login', component: { template: '<div>login</div>' } },
      { path: '/', redirect: '/profile' }
    ]
  })
  router.push('/profile')
  return { ...render(ProfilePage, { global: { plugins: [pinia, router] } }), router }
}

beforeEach(() => {
  mockLogout.mockReset()
})

// ============================================================
// 1. 钱包中心入口卡片（5）
// ============================================================
describe('ProfilePage - 钱包中心入口', () => {
  it('渲染钱包中心入口卡片标题', () => {
    renderComponent()
    expect(screen.getByText('钱包中心')).toBeInTheDocument()
  })

  it('渲染说明文案', () => {
    renderComponent()
    expect(screen.getByText('账户和银行卡都在这里管理啦~')).toBeInTheDocument()
  })

  it('渲染钱包图标', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.ri-bank-card-line')).toBeInTheDocument()
  })

  it('入口卡片包含 wallet-entry 样式类', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.wallet-entry')).toBeInTheDocument()
  })

  it('入口卡片元素正确渲染', () => {
    const { container } = renderComponent()
    const entry = container.querySelector('.wallet-entry') as HTMLElement
    expect(entry).not.toBeNull()
  })
})

// ============================================================
// 2. 点击跳转（2）
// ============================================================
describe('ProfilePage - 点击入口跳转', () => {
  it('点击钱包入口卡片跳转到 /wallet', async () => {
    const user = userEvent.setup()
    const { router } = renderComponent()
    await router.isReady()

    const entry = screen.getByText('钱包中心')
    await user.click(entry)
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/wallet')
  })

  it('点击入口卡片后路由名称为 Wallet', async () => {
    const user = userEvent.setup()
    const { router } = renderComponent()
    await router.isReady()

    await user.click(screen.getByText('钱包中心'))
    await router.isReady()

    expect(router.currentRoute.value.name).toBe('Wallet')
  })
})

// ============================================================
// 3. 不渲染 WalletCard（1）
// ============================================================
describe('ProfilePage - 不显示 WalletCard', () => {
  it('不渲染账户余额相关内容', () => {
    renderComponent()
    expect(screen.queryByText('💳 我的钱包')).not.toBeInTheDocument()
    expect(screen.queryByText('账户余额 (元)')).not.toBeInTheDocument()
    expect(screen.queryByText('提现')).not.toBeInTheDocument()
    expect(screen.queryByText('银行卡')).not.toBeInTheDocument()
  })
})

// ============================================================
// 4. 退出登录（1）
// ============================================================
describe('ProfilePage - 退出登录', () => {
  it('点击退出登录调用 logout 并跳转登录页', async () => {
    const user = userEvent.setup()
    const { router } = renderComponent()
    await router.isReady()

    await user.click(screen.getByRole('button', { name: '退出登录' }))
    await router.isReady()

    expect(mockLogout).toHaveBeenCalled()
    expect(router.currentRoute.value.path).toBe('/login')
  })
})
