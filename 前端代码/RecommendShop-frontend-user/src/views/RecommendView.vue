<template>
  <div class="page">
    <div class="container">
      <section class="section">
        <div class="card overview">
          <div>
            <h2>为你推荐</h2>
            <p>根据浏览、收藏与下单行为动态更新推荐结果。</p>
          </div>
          <div class="overview-stats">
            <div>
              <strong>{{ behaviorStats.view }}</strong>
              <span>浏览</span>
            </div>
            <div>
              <strong>{{ behaviorStats.favorite }}</strong>
              <span>收藏</span>
            </div>
            <div>
              <strong>{{ behaviorStats.cart }}</strong>
              <span>加购</span>
            </div>
            <div>
              <strong>{{ behaviorStats.purchase }}</strong>
              <span>购买</span>
            </div>
          </div>
        </div>
      </section>

      <section class="section">
        <SectionTitle title="猜你喜欢" subtitle="根据你的兴趣精选" />
        <div v-if="recommendItems.length" class="grid grid-4">
          <ItemCard v-for="item in recommendItems" :key="item.id" :item="item" />
        </div>
        <EmptyState v-else message="暂无推荐记录，先去逛逛首页吧。" />
      </section>

      <section class="section">
        <SectionTitle title="收藏精选" subtitle="你收藏的好物" />
        <div v-if="favoriteItems.length" class="grid grid-4">
          <ItemCard v-for="item in favoriteItems" :key="item.id" :item="item" />
        </div>
        <EmptyState v-else message="你还没有收藏商品。" />
      </section>

      <section class="section">
        <SectionTitle title="热门推荐" subtitle="热度榜单持续更新" />
        <div class="grid grid-4">
          <ItemCard v-for="item in hotItems" :key="item.id" :item="item" />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from "vue"
import { useCatalogStore } from "@/stores/catalog"
import { useBehaviorStore } from "@/stores/behavior"
import { useToastStore } from "@/stores/toast"
import SectionTitle from "@/components/SectionTitle.vue"
import ItemCard from "@/components/ItemCard.vue"
import EmptyState from "@/components/EmptyState.vue"

const catalogStore = useCatalogStore()
const behaviorStore = useBehaviorStore()
const toast = useToastStore()

const recommendItems = computed(() => {
  if (behaviorStore.recommendationItems.length) {
    return behaviorStore.recommendationItems
  }
  return catalogStore.activeItems.filter((item) => item.is_recommend).slice(0, 12)
})
const hotItems = computed(() => catalogStore.activeItems.filter((item) => item.is_hot).slice(0, 4))
const favoriteItems = computed(() => {
  const ids = behaviorStore.favoriteItems.map((fav) => fav.item_id)
  return catalogStore.activeItems.filter((item) => ids.includes(item.id))
})

const behaviorStats = computed(() => {
  const stats = { view: 0, favorite: 0, cart: 0, purchase: 0 }
  behaviorStore.userBehaviors.forEach((item) => {
    if (item.behavior_type === 1) stats.view += 1
    if (item.behavior_type === 2) stats.favorite += 1
    if (item.behavior_type === 3) stats.cart += 1
    if (item.behavior_type === 4) stats.purchase += 1
  })
  return stats
})

const notifyIfError = (result, fallback) => {
  if (!result || result.ok !== false) return
  if (result.message === "请先登录") return
  toast.show(result.message || fallback, { type: "error" })
}

onMounted(async () => {
  notifyIfError(await catalogStore.ensureCatalog(), "商品数据加载失败")
  notifyIfError(await behaviorStore.fetchBehaviors(), "行为记录加载失败")
  notifyIfError(await behaviorStore.fetchFavorites(), "收藏加载失败")
  notifyIfError(await behaviorStore.fetchRecommendations(), "推荐加载失败")
})
</script>

<style scoped>
.overview {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 18px 20px;
  background: linear-gradient(120deg, #f8fbff, #eef4ff);
  border: 1px solid var(--color-border-strong);
}

.overview h2 {
  font-size: 22px;
  margin-bottom: 4px;
}

.overview p {
  color: var(--color-text-secondary);
  font-size: 13px;
}

.overview-stats {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.overview-stats div {
  min-width: 90px;
  border-radius: 12px;
  border: 1px solid var(--color-border);
  background: #ffffff;
  padding: 8px 10px;
  text-align: center;
}

.overview-stats strong {
  display: block;
  font-size: 18px;
  color: var(--color-primary-700);
}

.overview-stats span {
  font-size: 11px;
  color: var(--color-muted);
}

@media (max-width: 900px) {
  .overview {
    flex-direction: column;
    align-items: flex-start;
  }

  .overview-stats {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>
