<template>
  <div class="page">
    <div class="container categories-page">
      <aside class="sidebar card">
        <div class="sidebar-header">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="7" height="7"/>
            <rect x="14" y="3" width="7" height="7"/>
            <rect x="14" y="14" width="7" height="7"/>
            <rect x="3" y="14" width="7" height="7"/>
          </svg>
          <h3>商品分类</h3>
        </div>
        <div class="category-list">
          <div v-for="category in categoryTree" :key="category.id" class="category-group">
            <button
              class="category-main"
              :class="{ active: category.id === activeCategoryId }"
              @click="setCategory(category.id)"
            >
              <span class="category-name">{{ category.name }}</span>
              <span class="category-count">{{ getCategoryItemCount(category.id) }}</span>
            </button>
            <div v-if="category.children?.length" class="sub-list">
              <button
                v-for="child in category.children"
                :key="child.id"
                class="category-sub"
                :class="{ active: child.id === activeCategoryId }"
                @click="setCategory(child.id)"
              >
                {{ child.name }}
              </button>
            </div>
          </div>
        </div>
      </aside>

      <section class="main-content">
        <div class="card filter-bar">
          <div class="filter-info">
            <h2>{{ activeCategory?.name || "全部商品" }}</h2>
            <p>{{ activeCategory?.description || "覆盖数码、家居、个护等高频商品" }}</p>
          </div>
          <div class="filter-actions">
            <div class="sort-select">
              <label>排序方式</label>
              <select v-model="sortType">
                <option value="default">默认排序</option>
                <option value="priceAsc">价格从低到高</option>
                <option value="priceDesc">价格从高到低</option>
                <option value="salesDesc">销量优先</option>
              </select>
            </div>
            <div class="result-count">
              共 <strong>{{ displayItems.length }}</strong> 件商品
            </div>
          </div>
        </div>

        <div v-if="displayItems.length" class="grid grid-3 items-grid">
          <ItemCard v-for="item in displayItems" :key="item.id" :item="item" />
        </div>
        <EmptyState v-else message="该分类暂无商品" icon="package">
          <p class="empty-hint">试试查看其他分类吧</p>
        </EmptyState>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from "vue"
import { useRoute } from "vue-router"
import { useCatalogStore } from "@/stores/catalog"
import { useToastStore } from "@/stores/toast"
import ItemCard from "@/components/ItemCard.vue"
import EmptyState from "@/components/EmptyState.vue"

const route = useRoute()
const catalogStore = useCatalogStore()
const toast = useToastStore()

const sortType = ref("default")
const activeCategoryId = ref(null)

const categoryTree = computed(() => catalogStore.categoryTree)
const activeCategory = computed(() =>
  activeCategoryId.value ? catalogStore.getCategoryById(activeCategoryId.value) : null,
)

const getCategoryItemCount = (categoryId) => {
  return catalogStore.getItemsByCategory(categoryId).length
}

const rawItems = computed(() => {
  if (!activeCategoryId.value) return catalogStore.activeItems
  return catalogStore.getItemsByCategory(activeCategoryId.value)
})

const displayItems = computed(() => {
  const items = [...rawItems.value]
  if (sortType.value === "priceAsc") {
    items.sort((a, b) => a.price - b.price)
  }
  if (sortType.value === "priceDesc") {
    items.sort((a, b) => b.price - a.price)
  }
  if (sortType.value === "salesDesc") {
    items.sort((a, b) => b.sales - a.sales)
  }
  return items
})

const setCategory = (categoryId) => {
  activeCategoryId.value = categoryId
}

const initCategory = () => {
  const queryId = Number(route.query.categoryId)
  if (queryId) {
    activeCategoryId.value = queryId
    return
  }
  activeCategoryId.value = null
}

onMounted(async () => {
  const result = await catalogStore.ensureCatalog()
  if (result?.ok === false) {
    toast.show(result.message || "商品数据加载失败", { type: "error" })
  }
  initCategory()
})
watch(() => route.query.categoryId, initCategory)
</script>

<style scoped>
.categories-page {
  display: grid;
  grid-template-columns: 270px 1fr;
  gap: 18px;
  align-items: start;
}

.sidebar {
  padding: 0;
  position: sticky;
  top: calc(var(--header-height) + 18px);
  overflow: hidden;
}

.sidebar-header {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 16px;
  border-bottom: 1px solid var(--color-border);
  background: linear-gradient(180deg, #f8fbff, #f2f7ff);
}

.sidebar-header svg {
  width: 18px;
  height: 18px;
  color: var(--color-primary);
}

.sidebar-header h3 {
  font-size: 15px;
  font-weight: 700;
}

.category-list {
  max-height: calc(100vh - var(--header-height) - 80px);
  overflow-y: auto;
  padding: 10px;
}

.category-group {
  margin-bottom: 6px;
}

.category-main {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-secondary);
  text-align: left;
}

.category-main:hover {
  background: var(--color-surface);
}

.category-main.active {
  color: var(--color-primary-700);
  background: var(--color-primary-50);
}

.category-name {
  flex: 1;
  min-width: 0;
}

.category-count {
  min-width: 24px;
  text-align: center;
  border-radius: 8px;
  padding: 2px 6px;
  font-size: 11px;
  color: var(--color-muted);
  background: #ffffff;
  border: 1px solid var(--color-border);
}

.category-main.active .category-count {
  color: var(--color-primary-700);
  border-color: var(--color-primary-200);
  background: #ffffff;
}

.sub-list {
  padding: 8px 12px 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.category-sub {
  padding: 5px 10px;
  border-radius: var(--radius-full);
  background: var(--color-surface);
  font-size: 12px;
  color: var(--color-muted);
}

.category-sub.active {
  background: var(--color-primary-100);
  color: var(--color-primary-700);
}

.main-content {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 14px;
  padding: 16px 18px;
}

.filter-info h2 {
  font-size: 21px;
  font-weight: 800;
  margin-bottom: 4px;
}

.filter-info p {
  font-size: 12px;
  color: var(--color-muted);
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 14px;
}

.sort-select {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sort-select label {
  margin: 0;
  font-size: 12px;
  white-space: nowrap;
  color: var(--color-muted);
}

.sort-select select {
  width: auto;
  min-width: 150px;
  height: 34px;
  padding-top: 6px;
  padding-bottom: 6px;
  font-size: 12px;
}

.result-count {
  color: var(--color-muted);
  font-size: 12px;
}

.result-count strong {
  color: var(--color-primary-700);
}

.items-grid {
  min-height: 360px;
}

.empty-hint {
  margin-top: 6px;
  font-size: 12px;
  color: var(--color-muted);
}

@media (max-width: 1024px) {
  .categories-page {
    grid-template-columns: 1fr;
  }

  .sidebar {
    position: static;
  }

  .category-list {
    max-height: 250px;
  }

  .filter-bar {
    flex-direction: column;
    align-items: flex-start;
  }

  .filter-actions {
    width: 100%;
    justify-content: space-between;
  }
}

@media (max-width: 640px) {
  .filter-actions {
    flex-direction: column;
    align-items: stretch;
  }

  .sort-select,
  .sort-select select {
    width: 100%;
  }
}
</style>
