<template>
  <div class="page">
    <div class="container">
      <!-- Hero区域 -->
      <section class="hero card">
        <div class="hero-content">
          <div class="hero-main">
            <div class="hero-badge">全品类精选</div>
            <h1>发现更懂你的优选商品</h1>
            <p class="hero-desc">
              从数码家电到家居日用，系统根据你的偏好实时推荐更合适的商品组合
            </p>
            <div class="hero-actions">
              <router-link class="btn btn-primary btn-lg" to="/categories">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="18" height="18">
                  <rect x="3" y="3" width="7" height="7"/>
                  <rect x="14" y="3" width="7" height="7"/>
                  <rect x="14" y="14" width="7" height="7"/>
                  <rect x="3" y="14" width="7" height="7"/>
                </svg>
                开始选购
              </router-link>
              <router-link class="btn btn-outline btn-lg" to="/recommend">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="18" height="18">
                  <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
                </svg>
                查看推荐
              </router-link>
            </div>
            <div class="hero-features">
              <div class="feature-item">
                <div class="feature-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                  </svg>
                </div>
                <div>
                  <strong>正品保障</strong>
                  <span>品牌直采</span>
                </div>
              </div>
              <div class="feature-item">
                <div class="feature-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="12" cy="12" r="10"/>
                    <polyline points="12 6 12 12 16 14"/>
                  </svg>
                </div>
                <div>
                  <strong>极速发货</strong>
                  <span>48小时内</span>
                </div>
              </div>
              <div class="feature-item">
                <div class="feature-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M14 9V5a3 3 0 0 0-3-3l-4 9v11h11.28a2 2 0 0 0 2-1.7l1.38-9a2 2 0 0 0-2-2.3zM7 22H4a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2h3"/>
                  </svg>
                </div>
                <div>
                  <strong>无忧售后</strong>
                  <span>7天可退换</span>
                </div>
              </div>
            </div>
          </div>
          <div class="hero-sidebar">
            <div class="hot-list">
              <div class="hot-list-header">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.153.433-2.294 1-3a2.5 2.5 0 0 0 2.5 2.5z"/>
                </svg>
                <span>今日热销榜</span>
              </div>
              <div class="hot-items">
                <router-link
                  v-for="(item, index) in hotItems"
                  :key="item.id"
                  :to="`/item/${item.id}`"
                  class="hot-item"
                >
                  <span class="hot-rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
                  <img :src="item.main_image" :alt="item.name" />
                  <div class="hot-info">
                    <div class="hot-name">{{ item.name }}</div>
                    <div class="hot-price">{{ formatCurrency(item.price) }}</div>
                  </div>
                </router-link>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 热门分类 -->
      <section class="section">
        <SectionTitle title="热门分类" subtitle="按场景快速找到所需商品" />
        <div class="grid grid-4">
          <router-link
            v-for="category in topCategories"
            :key="category.id"
            class="category-card card card-hover"
            :to="{ path: '/categories', query: { categoryId: category.id } }"
          >
            <div class="category-info">
              <h3>{{ category.name }}</h3>
              <p>{{ category.description }}</p>
            </div>
            <svg class="category-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </router-link>
        </div>
      </section>

      <!-- 新品优选 -->
      <section class="section">
        <SectionTitle title="新品优选" subtitle="持续上新，热门类目先看">
          <router-link class="btn btn-outline btn-sm" to="/categories">
            查看全部
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </router-link>
        </SectionTitle>
        <div class="grid grid-4">
          <ItemCard v-for="item in newItems" :key="item.id" :item="item" />
        </div>
      </section>

      <!-- 热销榜单 -->
      <section class="section">
        <SectionTitle title="热销榜单" subtitle="高热度商品持续更新">
          <router-link class="btn btn-outline btn-sm" to="/categories">
            查看全部
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </router-link>
        </SectionTitle>
        <div class="grid grid-4">
          <ItemCard v-for="item in hotItems" :key="item.id" :item="item" />
        </div>
      </section>

      <!-- 推荐清单 -->
      <section class="section">
        <SectionTitle title="推荐清单" subtitle="依据你的浏览与收藏偏好生成">
          <router-link class="btn btn-outline btn-sm" to="/recommend">
            查看全部
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </router-link>
        </SectionTitle>
        <div class="grid grid-4">
          <ItemCard v-for="item in recommendItems" :key="item.id" :item="item" />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from "vue"
import { useCatalogStore } from "@/stores/catalog"
import { useToastStore } from "@/stores/toast"
import { formatCurrency } from "@/utils/format"
import SectionTitle from "@/components/SectionTitle.vue"
import ItemCard from "@/components/ItemCard.vue"

const catalogStore = useCatalogStore()
const toast = useToastStore()

onMounted(async () => {
  const result = await catalogStore.ensureCatalog()
  if (result?.ok === false) {
    toast.show(result.message || "商品数据加载失败", { type: "error" })
  }
})

const topCategories = computed(() => catalogStore.topCategories)
const newItems = computed(() => catalogStore.activeItems.filter((item) => item.is_new).slice(0, 4))
const hotItems = computed(() => catalogStore.activeItems.filter((item) => item.is_hot).slice(0, 4))
const recommendItems = computed(() =>
  catalogStore.activeItems.filter((item) => item.is_recommend).slice(0, 4),
)
</script>

<style scoped>
.hero {
  margin-bottom: 24px;
  overflow: hidden;
  border-radius: 22px;
  border: 1px solid var(--color-border-strong);
  background: linear-gradient(135deg, #f8fbff 0%, #edf4ff 50%, #f4f8ff 100%);
}

.hero-content {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  min-height: 400px;
}

.hero-main {
  padding: 42px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hero-badge {
  width: fit-content;
  padding: 6px 12px;
  border-radius: var(--radius-full);
  background: var(--color-primary-50);
  border: 1px solid var(--color-primary-100);
  color: var(--color-primary-700);
  font-size: 12px;
  font-weight: 700;
  margin-bottom: 16px;
}

.hero h1 {
  font-size: 34px;
  line-height: 1.26;
  color: var(--color-text);
  margin-bottom: 12px;
}

.hero-desc {
  max-width: 520px;
  font-size: 15px;
  line-height: 1.75;
  color: var(--color-text-secondary);
  margin-bottom: 24px;
}

.hero-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 28px;
}

.hero-features {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 12px;
  background: #ffffff;
  border: 1px solid var(--color-border);
}

.feature-icon {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: var(--color-primary-50);
  color: var(--color-primary-600);
  display: flex;
  align-items: center;
  justify-content: center;
}

.feature-icon svg {
  width: 18px;
  height: 18px;
}

.feature-item strong {
  display: block;
  font-size: 13px;
}

.feature-item span {
  font-size: 11px;
  color: var(--color-muted);
}

.hero-sidebar {
  padding: 22px;
  background: #ffffff;
  border-left: 1px solid var(--color-border);
}

.hot-list {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.hot-list-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 700;
  color: var(--color-text);
  padding-bottom: 14px;
  border-bottom: 1px solid var(--color-border);
}

.hot-list-header svg {
  width: 18px;
  height: 18px;
  color: var(--color-primary);
}

.hot-items {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.hot-item {
  display: grid;
  grid-template-columns: 22px 56px 1fr;
  gap: 10px;
  align-items: center;
  padding: 8px;
  border-radius: 12px;
  border: 1px solid transparent;
  transition: background var(--transition-fast), border-color var(--transition-fast);
}

.hot-item:hover {
  border-color: var(--color-border);
  background: var(--color-surface);
}

.hot-rank {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  background: var(--color-surface);
  color: var(--color-muted);
  font-size: 11px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}

.hot-rank.top {
  background: var(--color-primary);
  color: #ffffff;
}

.hot-item img {
  width: 56px;
  height: 56px;
  border-radius: 10px;
  object-fit: cover;
}

.hot-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.hot-price {
  margin-top: 3px;
  font-size: 13px;
  font-weight: 700;
  color: var(--color-danger);
}

.category-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 18px;
}

.category-info h3 {
  font-size: 16px;
  margin-bottom: 5px;
}

.category-info p {
  font-size: 12px;
  color: var(--color-muted);
}

.category-arrow {
  width: 18px;
  height: 18px;
  color: var(--color-muted);
  transition: transform var(--transition-fast), color var(--transition-fast);
}

.category-card:hover .category-arrow {
  transform: translateX(3px);
  color: var(--color-primary);
}

@media (max-width: 1100px) {
  .hero-content {
    grid-template-columns: 1fr;
  }

  .hero-sidebar {
    border-left: none;
    border-top: 1px solid var(--color-border);
  }

  .hot-items {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .hero-main {
    padding: 26px;
  }

  .hero h1 {
    font-size: 26px;
  }

  .hero-actions {
    flex-direction: column;
  }

  .hero-actions .btn {
    width: 100%;
  }

  .hot-items {
    grid-template-columns: 1fr;
  }
}
</style>
