<template>
  <nav class="app-nav" aria-label="主导航">
    <component
      :is="item.external ? 'a' : 'router-link'"
      v-for="item in navItems"
      :key="item.key"
      :to="item.external ? undefined : item.path"
      :href="item.external ? item.href : undefined"
      class="nav-item"
      :class="{ active: !item.external && isActive(item.path) }"
    >
      <span class="nav-icon" v-html="item.icon"></span>
      <span class="nav-label">{{ item.label }}</span>
    </component>
  </nav>
</template>

<script setup>
import { useRoute } from "vue-router"

const route = useRoute()

const navItems = [
  {
    label: "首页",
    key: "home",
    path: "/",
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>',
  },
  {
    label: "商品分类",
    key: "categories",
    path: "/categories",
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>',
  },
  {
    label: "个性化推荐",
    key: "recommend",
    path: "/recommend",
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>',
  },
  {
    label: "购物车",
    key: "cart",
    path: "/cart",
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/><path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/></svg>',
  },
  {
    label: "我的订单",
    key: "orders",
    path: "/orders",
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg>',
  },
  {
    label: "个人中心",
    key: "profile",
    path: "/profile",
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>',
  },
  {
    label: "平台介绍",
    key: "about",
    path: "/about",
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>',
  },
  {
    label: "管理端",
    key: "admin",
    href: "/static/admin/index.html",
    external: true,
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2l7 3v6c0 5-3 9-7 11-4-2-7-6-7-11V5l7-3z"/><path d="M9 12l2 2 4-4"/></svg>',
  },
]

const isActive = (path) => {
  if (path === "/") {
    return route.path === "/"
  }
  return route.path.startsWith(path)
}
</script>

<style scoped>
.app-nav {
  display: flex;
  align-items: center;
  gap: 8px;
  overflow-x: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.app-nav::-webkit-scrollbar {
  display: none;
}

.nav-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 40px;
  padding: 0 12px;
  border-radius: var(--radius-sm);
  border: 1px solid transparent;
  color: var(--color-text-secondary);
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  transition: color var(--transition-fast), border-color var(--transition-fast), background var(--transition-fast);
}

.nav-item:hover {
  color: var(--color-primary);
  border-color: var(--color-primary-100);
  background: var(--color-primary-50);
}

.nav-item.active,
.nav-item.router-link-active {
  color: var(--color-primary-700);
  border-color: var(--color-primary-200);
  background: linear-gradient(180deg, #ffffff, var(--color-primary-50));
  box-shadow: var(--shadow-xs);
}

.nav-icon {
  width: 16px;
  height: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-icon :deep(svg) {
  width: 100%;
  height: 100%;
}

.nav-label {
  line-height: 1;
}

@media (max-width: 860px) {
  .nav-item {
    height: 36px;
    padding: 0 10px;
    font-size: 12px;
  }
}
</style>
