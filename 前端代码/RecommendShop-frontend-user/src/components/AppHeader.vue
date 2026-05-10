<template>
  <header class="header-shell">
    <div class="container header-top">
      <router-link class="brand" to="/">
        <span class="brand-info">
          <strong>个性化推荐电商系统</strong>
          <small>智能推荐 · 便捷购物体验</small>
        </span>
      </router-link>

      <div class="header-actions">
        <router-link class="action-item cart-link" to="/cart">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="9" cy="21" r="1" />
            <circle cx="20" cy="21" r="1" />
            <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6" />
          </svg>
          <span class="action-text">购物车</span>
          <span v-if="cartCount > 0" class="cart-count">{{ cartCount > 99 ? "99+" : cartCount }}</span>
        </router-link>

        <template v-if="userStore.isLoggedIn">
          <router-link class="action-item user-link" to="/profile">
            <div class="user-avatar">
              <img v-if="userAvatar" :src="userAvatar" alt="头像" />
              <span v-else>{{ userInitial }}</span>
            </div>
            <span class="action-text user-name">{{ userStore.currentUser?.nickname || "用户" }}</span>
          </router-link>
          <button class="btn btn-outline btn-sm" type="button" @click="onLogout">退出登录</button>
        </template>

        <router-link v-else class="btn btn-primary btn-sm" to="/auth">登录 / 注册</router-link>
      </div>
    </div>

    <div class="container header-bottom">
      <AppNav class="header-nav" />
      <form class="search-box" @submit.prevent="onSearch">
        <div class="search-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8" />
            <path d="M21 21l-4.35-4.35" />
          </svg>
        </div>
        <input
          v-model.trim="keyword"
          type="text"
          placeholder="搜索手机、家电、家居等商品"
          class="search-input"
        />
        <button class="search-btn" type="submit">搜索</button>
      </form>
    </div>
  </header>
</template>

<script setup>
import { computed, ref } from "vue"
import { useRouter } from "vue-router"
import { useUserStore } from "@/stores/user"
import { useCartStore } from "@/stores/cart"
import { useBehaviorStore } from "@/stores/behavior"
import { normalizeAssetUrl } from "@/utils/media"
import AppNav from "@/components/AppNav.vue"

const router = useRouter()
const keyword = ref("")
const userStore = useUserStore()
const cartStore = useCartStore()
const behaviorStore = useBehaviorStore()

const cartCount = computed(() => cartStore.totalCount)
const userInitial = computed(() => userStore.currentUser?.nickname?.slice(0, 1) || "U")
const userAvatar = computed(() => normalizeAssetUrl(userStore.currentUser?.avatar || ""))

const onSearch = async () => {
  if (!keyword.value) return
  await behaviorStore.logBehavior({
    behavior_type: 5,
    behavior_value: keyword.value,
  })
  router.push({ path: "/search", query: { q: keyword.value } })
}

const onLogout = () => {
  userStore.logout()
  router.push("/")
}
</script>

<style scoped>
.header-shell {
  position: sticky;
  top: 0;
  z-index: 120;
  background: rgba(244, 249, 255, 0.94);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid var(--color-border-strong);
  box-shadow: 0 8px 22px rgba(26, 72, 154, 0.09);
}

.header-top {
  min-height: var(--header-top-height);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.brand-info {
  display: inline-flex;
  flex-direction: column;
  min-width: 0;
}

.brand-info strong {
  font-size: 18px;
  font-weight: 800;
  color: var(--color-text);
  line-height: 1.2;
}

.brand-info small {
  margin-top: 3px;
  font-size: 12px;
  color: var(--color-muted);
}

.header-actions {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.action-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 38px;
  padding: 0 12px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--color-border);
  background: #ffffff;
  color: var(--color-text-secondary);
  font-weight: 600;
  font-size: 13px;
  transition: border-color var(--transition-fast), color var(--transition-fast), background var(--transition-fast);
}

.action-item:hover {
  color: var(--color-primary);
  border-color: var(--color-primary-200);
  background: var(--color-primary-50);
}

.action-item svg {
  width: 17px;
  height: 17px;
}

.action-text {
  white-space: nowrap;
}

.cart-link {
  position: relative;
}

.cart-count {
  position: absolute;
  top: -7px;
  right: -8px;
  min-width: 19px;
  height: 19px;
  padding: 0 4px;
  border-radius: var(--radius-full);
  background: #dc2626;
  color: #ffffff;
  font-size: 11px;
  line-height: 19px;
  text-align: center;
  font-weight: 700;
}

.user-link {
  padding-right: 10px;
}

.user-avatar {
  width: 26px;
  height: 26px;
  border-radius: 8px;
  background: linear-gradient(135deg, var(--color-primary-500), var(--color-primary));
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  overflow: hidden;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-name {
  max-width: 96px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.header-bottom {
  min-height: var(--header-bottom-height);
  display: grid;
  grid-template-columns: 1fr 360px;
  align-items: center;
  gap: 14px;
  border-top: 1px solid var(--color-border-light);
}

.header-nav {
  min-width: 0;
}

.search-box {
  display: flex;
  align-items: center;
  border: 1px solid var(--color-border-strong);
  border-radius: var(--radius-sm);
  background: #ffffff;
  overflow: hidden;
  box-shadow: var(--shadow-xs);
}

.search-box:focus-within {
  border-color: var(--color-primary-200);
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.search-icon {
  width: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-muted);
}

.search-icon svg {
  width: 16px;
  height: 16px;
}

.search-input {
  flex: 1;
  border: none;
  border-radius: 0;
  padding: 9px 0;
  box-shadow: none;
}

.search-input:focus {
  box-shadow: none;
}

.search-btn {
  height: 38px;
  padding: 0 14px;
  border-radius: 0;
  border-left: 1px solid var(--color-border);
  color: var(--color-primary-700);
  font-weight: 700;
  background: linear-gradient(180deg, #ffffff, #f0f6ff);
}

.search-btn:hover {
  background: linear-gradient(180deg, var(--color-primary-50), #eaf2ff);
}

@media (max-width: 1024px) {
  .header-top {
    min-height: auto;
    padding: 12px 0;
    flex-wrap: wrap;
  }

  .header-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .header-bottom {
    min-height: auto;
    grid-template-columns: 1fr;
    gap: 10px;
    padding: 10px 0;
  }
}

@media (max-width: 640px) {
  .brand-info strong {
    font-size: 16px;
  }

  .brand-info small,
  .user-name {
    display: none;
  }

  .header-actions {
    gap: 8px;
  }

  .action-item {
    padding: 0 9px;
  }

  .action-text {
    font-size: 12px;
  }
}
</style>
