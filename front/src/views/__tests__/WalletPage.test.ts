import { describe, it, expect, vi } from 'vitest'
import { render, screen, cleanup } from '@testing-library/vue'
import userEvent from '@testing-library/user-event'
import { createPinia, setActivePinia } from 'pinia'
import { createRouter, createMemoryHistory } from 'vue-router'
import WalletPage from '../WalletPage.vue'

const { mockRequest } = vi.hoisted(() => {
  const mockWalletData = {
    walletId: 1,
    rechargeBalance: 4380.50,
    totalBalance: 52380.50,
    storeBalanceTotal: 48000.00,
    needRechargeTotal: 50880.50,
    accounts: [
      { id: 1, storeName: '朝阳旗舰店', balance: 28000.00, needRecharge: 1200.00, pendingPayment: 800.00 },
      { id: 2, storeName: '海淀中心店', balance: 20000.00, needRecharge: 1300.00, pendingPayment: 700.00 }
    ]
  }
  return { mockRequest: vi.fn().mockResolvedValue(mockWalletData) }
})

vi.mock('../../utils/request', () => ({
  request: mockRequest
}))

function renderComponent() {
  cleanup()
  const pinia = createPinia()
  setActivePinia(pinia)
  const router = createRouter({
    history: createMemoryHistory('/wallet'),
    routes: [
      { path: '/wallet', name: 'Wallet', component: WalletPage }
    ]
  })
  return { ...render(WalletPage, { global: { plugins: [pinia, router] } }), router }
}

describe('WalletPage - 页面结构', () => {
  it('渲染总余额区域', async () => {
    renderComponent()
    expect(await screen.findByText('总余额')).toBeInTheDocument()
    expect(await screen.findByText('52380.50')).toBeInTheDocument()
  })

  it('渲染门店余额汇总和按钮', async () => {
    renderComponent()
    expect(await screen.findByText('门店余额汇总')).toBeInTheDocument()
    expect(screen.getByText('一键提现')).toBeInTheDocument()
  })

  it('渲染充值账号余额和按钮', async () => {
    renderComponent()
    expect(await screen.findByText('充值账号余额')).toBeInTheDocument()
    expect(screen.getByText('提现到门店')).toBeInTheDocument()
  })

  it('渲染需充值汇总和按钮', async () => {
    renderComponent()
    expect(await screen.findByText('充值')).toBeInTheDocument()
  })

  it('渲染入口卡片', async () => {
    renderComponent()
    expect(await screen.findByText('我的账户')).toBeInTheDocument()
    expect(screen.getByText('银行卡管理')).toBeInTheDocument()
  })

  it('渲染账户明细列表', async () => {
    renderComponent()
    expect(await screen.findByText('朝阳旗舰店')).toBeInTheDocument()
    expect(screen.getByText('海淀中心店')).toBeInTheDocument()
  })

  it('渲染说明文字', async () => {
    renderComponent()
    expect(await screen.findByText('说明')).toBeInTheDocument()
    expect(screen.getByText(/资金管理工具的统称/)).toBeInTheDocument()
  })

  it('点击充值按钮打开充值弹窗', async () => {
    renderComponent()
    const rechargeBtn = await screen.findByText('充值')
    await userEvent.click(rechargeBtn)
    expect(await screen.findByText('尊敬的加盟商朋友：')).toBeInTheDocument()
  })
})
