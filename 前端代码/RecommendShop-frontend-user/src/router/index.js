import { createRouter, createWebHistory } from 'vue-router'
import { getStoredToken } from '@/utils/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  scrollBehavior() {
    return { top: 0 }
  },
  routes: [
    { path: '/', name: 'home', component: () => import('@/views/HomeView.vue') },
    { path: '/categories', name: 'categories', component: () => import('@/views/CategoriesView.vue') },
    { path: '/recommend', name: 'recommend', component: () => import('@/views/RecommendView.vue') },
    { path: '/cart', name: 'cart', component: () => import('@/views/CartView.vue') },
    { path: '/checkout', name: 'checkout', component: () => import('@/views/CheckoutView.vue') },
    { path: '/orders', name: 'orders', component: () => import('@/views/OrdersView.vue'), meta: { requiresAuth: true } },
    {
      path: '/orders/:orderId',
      name: 'order-detail',
      component: () => import('@/views/OrderDetailView.vue'),
      props: true,
      meta: { requiresAuth: true },
    },
    { path: '/profile', name: 'profile', component: () => import('@/views/ProfileView.vue') },
    { path: '/about', name: 'about', component: () => import('@/views/AboutView.vue') },
    { path: '/auth', name: 'auth', component: () => import('@/views/AuthView.vue') },
    { path: '/item/:itemId', name: 'item-detail', component: () => import('@/views/ItemDetailView.vue'), props: true },
    { path: '/search', name: 'search', component: () => import('@/views/SearchView.vue') },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})

router.beforeEach((to) => {
  if (to.meta?.requiresAuth && !getStoredToken()) {
    return { path: '/auth', query: { redirect: to.fullPath } }
  }
  return true
})

export default router


const routeTitleMap = {
  home: "首页",
  categories: "商品分类",
  recommend: "个性化推荐",
  cart: "购物车",
  checkout: "结算",
  orders: "我的订单",
  "order-detail": "订单详情",
  profile: "个人中心",
  about: "平台介绍",
  auth: "账号中心",
  "item-detail": "商品详情",
  search: "搜索结果",
}

router.afterEach((to) => {
  const pageTitle = routeTitleMap[to.name] || "首页"
  document.title = `${pageTitle} - 个性化推荐电商系统`
})
