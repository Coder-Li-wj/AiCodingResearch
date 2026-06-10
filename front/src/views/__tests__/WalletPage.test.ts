import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/vue'
import { createPinia, setActivePinia } from 'pinia'
import { createRouter, createMemoryHistory } from 'vue-router'
import WalletPage from '../WalletPage.vue'

function renderComponent() {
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

// ============================================================
// 1. 页面结构（4）
// ============================================================
describe('WalletPage - 页面结构', () => {
  it('渲染导航栏标题"钱包中心"', () => {
    renderComponent()
    expect(screen.getByText('钱包中心')).toBeInTheDocument()
  })

  it('渲染内容区域容器', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.wallet-content')).toBeInTheDocument()
  })

  it('页面根元素包含 wallet-page 类', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.wallet-page')).toBeInTheDocument()
  })

  it('导航栏无返回箭头', () => {
    const { container } = renderComponent()
    expect(container.querySelector('.van-nav-bar__arrow')).not.toBeInTheDocument()
  })
})
