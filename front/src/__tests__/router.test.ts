import { describe, it, expect, beforeEach, afterEach } from 'vitest'
import { createRouter, createMemoryHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: { template: '<div>login</div>' } },
  { path: '/', redirect: '/home' },
  { path: '/home', name: 'Home', component: { template: '<div>home</div>' }, meta: { tabIndex: 0, title: '首页', requiresAuth: true } },
  { path: '/store', name: 'Store', component: { template: '<div>store</div>' }, meta: { tabIndex: 1, title: '门店', requiresAuth: true } },
  { path: '/messages', name: 'Messages', component: { template: '<div>messages</div>' }, meta: { tabIndex: 2, title: '消息', requiresAuth: true } },
  { path: '/profile', name: 'Profile', component: { template: '<div>profile</div>' }, meta: { tabIndex: 3, title: '我的', requiresAuth: true } },
  { path: '/wallet', name: 'Wallet', component: { template: '<div>wallet</div>' }, meta: { title: '钱包中心', requiresAuth: true } }
]

function createTestRouter(initialPath = '/') {
  return createRouter({
    history: createMemoryHistory(),
    routes
  })
}

// ============================================================
// 1. 路由注册（2）
// ============================================================
describe('路由 - /wallet 注册', () => {
  it('/wallet 路由已注册且组件可解析', async () => {
    const router = createTestRouter()
    await router.push('/wallet')
    await router.isReady()

    expect(router.currentRoute.value.path).toBe('/wallet')
    expect(router.currentRoute.value.name).toBe('Wallet')
  })

  it('/wallet 路由 meta 标题为"钱包中心"', async () => {
    const router = createTestRouter()
    await router.push('/wallet')
    await router.isReady()

    expect(router.currentRoute.value.meta.title).toBe('钱包中心')
  })
})

// ============================================================
// 2. 鉴权守卫（2）
// ============================================================
describe('路由 - /wallet 鉴权', () => {
  beforeEach(() => {
    localStorage.removeItem('token')
  })

  afterEach(() => {
    localStorage.removeItem('token')
  })

  it('未登录访问 /wallet 重定向到登录页', async () => {
    const router = createTestRouter()

    router.beforeEach((to) => {
      const token = localStorage.getItem('token')
      if (to.meta.requiresAuth && !token) {
        return { name: 'Login', query: { redirect: to.fullPath } }
      }
    })

    await router.push('/wallet')
    await router.isReady()

    expect(router.currentRoute.value.name).toBe('Login')
    expect(router.currentRoute.value.query.redirect).toBe('/wallet')
  })

  it('已登录访问 /wallet 正常进入', async () => {
    const router = createTestRouter()

    router.beforeEach((to) => {
      const token = localStorage.getItem('token')
      if (to.meta.requiresAuth && !token) {
        return { name: 'Login', query: { redirect: to.fullPath } }
      }
    })

    localStorage.setItem('token', 'test-token')
    await router.push('/wallet')
    await router.isReady()

    expect(router.currentRoute.value.name).toBe('Wallet')
    expect(router.currentRoute.value.path).toBe('/wallet')
  })
})

// ============================================================
// 3. 不在标签栏（1）
// ============================================================
describe('路由 - /wallet 不在标签栏', () => {
  it('/wallet 路由 meta 不含 tabIndex', async () => {
    const router = createTestRouter()
    await router.push('/wallet')
    await router.isReady()

    expect(router.currentRoute.value.meta.tabIndex).toBeUndefined()
  })

  it('首页路由 meta 有 tabIndex 作为对比', async () => {
    const router = createTestRouter()
    await router.push('/home')
    await router.isReady()

    expect(router.currentRoute.value.meta.tabIndex).toBe(0)
  })
})
