import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  { path: '/login', name: 'Login', component: () => import('../views/LoginPage.vue') },
  { path: '/', redirect: '/home' },
  { path: '/home', name: 'Home', component: () => import('../views/HomePage.vue'), meta: { tabIndex: 0, title: '首页', requiresAuth: true } },
  { path: '/leaderboard', name: 'Leaderboard', component: () => import('../views/LeaderboardPage.vue'), meta: { title: '完整榜单', requiresAuth: true } },
  { path: '/store', name: 'Store', component: () => import('../views/StorePage.vue'), meta: { tabIndex: 1, title: '门店', requiresAuth: true } },
  { path: '/messages', name: 'Messages', component: () => import('../views/MessagesPage.vue'), meta: { tabIndex: 2, title: '消息', requiresAuth: true } },
  { path: '/profile', name: 'Profile', component: () => import('../views/ProfilePage.vue'), meta: { tabIndex: 3, title: '我的', requiresAuth: true } },
  { path: '/wallet', name: 'Wallet', component: () => import('../views/WalletPage.vue'), meta: { title: '钱包中心', requiresAuth: true } }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, _from) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    return { name: 'Login', query: { redirect: to.fullPath } }
  }
  if (to.name === 'Login' && token) {
    return { name: 'Home' }
  }
})

export default router
