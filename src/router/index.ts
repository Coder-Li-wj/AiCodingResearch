import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/home' },
  { path: '/home', name: 'Home', component: () => import('../views/HomePage.vue'), meta: { tabIndex: 0, title: '首页' } },
  { path: '/leaderboard', name: 'Leaderboard', component: () => import('../views/LeaderboardPage.vue'), meta: { title: '完整榜单' } },
  { path: '/store', name: 'Store', component: () => import('../views/StorePage.vue'), meta: { tabIndex: 1, title: '门店' } },
  { path: '/messages', name: 'Messages', component: () => import('../views/MessagesPage.vue'), meta: { tabIndex: 2, title: '消息' } },
  { path: '/profile', name: 'Profile', component: () => import('../views/ProfilePage.vue'), meta: { tabIndex: 3, title: '我的' } }
]

const router = createRouter({ history: createWebHistory(), routes })
export default router
