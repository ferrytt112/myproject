import { createRouter, createWebHashHistory } from "vue-router"
import AdminLayout from "@/layouts/AdminLayout.vue"
import DashboardView from "@/views/DashboardView.vue"
import UsersView from "@/views/UsersView.vue"
import CategoriesView from "@/views/CategoriesView.vue"
import ProductsView from "@/views/ProductsView.vue"
import ProductEditView from "@/views/ProductEditView.vue"
import ReviewsView from "@/views/ReviewsView.vue"
import OrdersView from "@/views/OrdersView.vue"
import PaymentsView from "@/views/PaymentsView.vue"
import AdminsView from "@/views/AdminsView.vue"
import LogsView from "@/views/LogsView.vue"
import LoginView from "@/views/LoginView.vue"
import { useAdminStore } from "@/stores/admin"

const routes = [
  {
    path: "/login",
    name: "login",
    component: LoginView,
    meta: { title: "管理端登录" },
  },
  {
    path: "/",
    component: AdminLayout,
    children: [
      { path: "", redirect: "/dashboard" },
      {
        path: "dashboard",
        name: "dashboard",
        component: DashboardView,
        meta: { title: "数据看板" },
      },
      {
        path: "users",
        name: "users",
        component: UsersView,
        meta: { title: "用户管理" },
      },
      {
        path: "categories",
        name: "categories",
        component: CategoriesView,
        meta: { title: "分类管理" },
      },
      {
        path: "products",
        name: "products",
        component: ProductsView,
        meta: { title: "商品管理" },
      },
      {
        path: "products/new",
        name: "product-create",
        component: ProductEditView,
        meta: { title: "新增商品" },
      },
      {
        path: "products/:id(\\d+)",
        name: "product-edit",
        component: ProductEditView,
        meta: { title: "编辑商品" },
      },
      {
        path: "reviews",
        name: "reviews",
        component: ReviewsView,
        meta: { title: "评价管理" },
      },
      {
        path: "orders",
        name: "orders",
        component: OrdersView,
        meta: { title: "订单管理" },
      },
      {
        path: "payments",
        name: "payments",
        component: PaymentsView,
        meta: { title: "支付记录" },
      },
      {
        path: "admins",
        name: "admins",
        component: AdminsView,
        meta: { title: "账号权限" },
      },
      {
        path: "logs",
        name: "logs",
        component: LogsView,
        meta: { title: "操作日志" },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach(async (to) => {
  const adminStore = useAdminStore()
  if (adminStore.isLoggedIn && !adminStore.profileLoaded) {
    await adminStore.fetchProfile()
  }
  if (to.path === "/login") {
    return adminStore.isLoggedIn ? "/dashboard" : true
  }
  if (!adminStore.isLoggedIn) {
    return "/login"
  }
  return true
})

router.afterEach((to) => {
  const title = to.meta?.title
    ? `${to.meta.title} - 个性化推荐电商系统管理端`
    : "个性化推荐电商系统管理端"
  document.title = title
})

export default router
