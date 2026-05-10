<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="brand">
        <div>
          <div class="title">个性化推荐电商系统</div>
          <div class="subtitle">管理控制台</div>
        </div>
      </div>
      <el-menu
        class="menu"
        :default-active="activePath"
        router
        background-color="transparent"
        text-color="#e9f2ff"
        active-text-color="#1d4ed8"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据看板</span>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/categories">
          <el-icon><Menu /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/products">
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/reviews">
          <el-icon><ChatDotSquare /></el-icon>
          <span>评价管理</span>
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/payments">
          <el-icon><Wallet /></el-icon>
          <span>支付记录</span>
        </el-menu-item>
        <el-menu-item index="/admins">
          <el-icon><Setting /></el-icon>
          <span>账号权限</span>
        </el-menu-item>
        <el-menu-item index="/logs">
          <el-icon><List /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <div class="admin-card">
          <el-avatar :size="36" :src="currentAdmin?.avatar">
            {{ currentAdmin?.real_name?.slice(0, 1) || "A" }}
          </el-avatar>
          <div style="min-width: 0;">
            <div class="admin-name text-truncate">{{ currentAdmin?.real_name || "系统管理员" }}</div>
            <div class="admin-role">{{ currentAdmin?.role === 2 ? "高级权限" : "运营账号" }}</div>
          </div>
        </div>
      </div>
    </aside>

    <div class="main-area">
      <header class="global-topbar">
        <div class="topbar-left">
          <div class="page-title">{{ pageTitle }}</div>
          <div class="page-breadcrumb">
            <span>管理控制台</span>
            <el-icon :size="10"><ArrowRight /></el-icon>
            <span>{{ pageTitle }}</span>
          </div>
        </div>
        <div class="topbar-right">
          <el-input
            v-model="searchKeyword"
            class="nav-search"
            placeholder="搜索模块 / 订单编号"
            :prefix-icon="Search"
            clearable
          />
          <el-button text circle>
            <el-icon :size="20"><Bell /></el-icon>
          </el-button>
          <el-dropdown trigger="click">
            <div class="user-chip">
              <el-avatar :size="24" :src="currentAdmin?.avatar">
                {{ currentAdmin?.real_name?.slice(0, 1) || "A" }}
              </el-avatar>
              <span>{{ currentAdmin?.real_name || "系统管理员" }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from "vue"
import { useRoute, useRouter } from "vue-router"
import {
  DataAnalysis,
  User,
  Menu,
  Goods,
  ChatDotSquare,
  Document,
  Wallet,
  Setting,
  List,
  Search,
  Bell,
  SwitchButton,
  ArrowRight,
  ArrowDown,
} from "@element-plus/icons-vue"
import { useAdminStore } from "@/stores/admin"
import { ElMessage, ElMessageBox } from "element-plus"

const route = useRoute()
const activePath = computed(() => {
  if (route.path.startsWith("/products")) return "/products"
  return route.path
})
const pageTitle = computed(() => route.meta?.title || "管理控制台")

const adminStore = useAdminStore()
const currentAdmin = computed(() => adminStore.currentAdmin)

const router = useRouter()
const searchKeyword = ref("")

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm("确认退出当前管理账号吗？", "退出确认", { type: "warning" })
    adminStore.logout()
    router.push("/login")
    ElMessage.success("已退出登录")
  } catch (error) {
    return
  }
}
</script>

<style scoped>
.text-truncate {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
