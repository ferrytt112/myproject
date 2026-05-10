<template>
  <div class="page">
    <div class="container">
      <template v-if="item">
        <!-- 商品详情卡片 -->
        <section class="card detail-card">
          <div class="media-section">
            <div class="main-image">
              <img :src="activeImage" :alt="item.name" />
            </div>
            <div class="thumbs-list">
              <button
                v-for="image in images"
                :key="image.id"
                class="thumb-item"
                :class="{ active: image.image_url === activeImage }"
                @click="activeImage = image.image_url"
              >
                <img :src="image.image_url" :alt="item.name" />
              </button>
            </div>
          </div>

          <div class="info-section">
            <div class="tags">
              <span v-if="item.is_new" class="tag tag-new">新品上市</span>
              <span v-if="item.is_hot" class="tag tag-hot">热销爆款</span>
              <span v-if="item.is_recommend" class="tag tag-recommend">精选推荐</span>
            </div>

            <h1>{{ item.name }}</h1>
            <p class="subtitle">{{ item.subtitle }}</p>

            <div class="rating-row">
              <RatingStars :rating="averageRating" :show-score="true" />
              <span class="review-count">{{ reviews.length }} 条评价</span>
            </div>

            <div class="price-box">
              <div class="price-main">
                <span class="price-label">价格</span>
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ displayPrice }}</span>
              </div>
              <span v-if="item.original_price" class="price-origin">
                原价 ¥{{ item.original_price }}
              </span>
            </div>

            <div class="meta-info">
              <div class="meta-item">
                <span class="meta-label">品牌</span>
                <span class="meta-value">{{ item.brand }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">库存</span>
                <span class="meta-value" :class="{ low: item.stock < 10 }">
                  {{ item.stock < 10 ? '仅剩 ' + item.stock + ' 件' : item.stock + ' 件' }}
                </span>
              </div>
              <div class="meta-item">
                <span class="meta-label">销量</span>
                <span class="meta-value">{{ item.sales }}+</span>
              </div>
            </div>

            <div v-if="specs.length" class="specs-section">
              <h4>规格选择</h4>
              <div class="spec-options">
                <button
                  v-for="spec in specs"
                  :key="spec.id"
                  class="spec-btn"
                  :class="{ active: spec.id === selectedSpecId }"
                  @click="selectedSpecId = spec.id"
                >
                  {{ spec.spec_value }}
                  <span v-if="spec.price_adjust" class="spec-adjust">
                    {{ spec.price_adjust > 0 ? '+' : '' }}{{ spec.price_adjust }}
                  </span>
                </button>
              </div>
            </div>

            <div class="quantity-section">
              <h4>购买数量</h4>
              <QuantityStepper v-model="quantity" :max="item.stock" />
            </div>

            <div class="action-section">
              <button class="btn-icon btn-favorite" :class="{ active: isFavorite }" @click="toggleFavorite">
                <svg viewBox="0 0 24 24" :fill="isFavorite ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2">
                  <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
                </svg>
                {{ isFavorite ? '已收藏' : '收藏' }}
              </button>
              <button class="btn btn-primary btn-lg btn-add-cart" @click="addToCart">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="9" cy="21" r="1"/>
                  <circle cx="20" cy="21" r="1"/>
                  <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>
                </svg>
                加入购物车
              </button>
            </div>

            <div class="detail-content">
              <h4>商品详情</h4>
              <p>{{ item.detail }}</p>
            </div>
          </div>
        </section>

        <!-- 用户评价 -->
        <section class="section">
          <SectionTitle title="用户评价" :subtitle="`共 ${reviews.length} 条评价`" />
          <div v-if="reviews.length" class="reviews-grid">
            <div v-for="review in reviews" :key="review.id" class="card review-card">
              <div class="review-header">
                <div class="reviewer">
                  <div class="reviewer-avatar">{{ review.is_anonymous ? '匿' : '用' }}</div>
                  <span>{{ review.is_anonymous ? '匿名用户' : '用户' }}</span>
                </div>
                <RatingStars :rating="review.rating" />
              </div>
              <p class="review-content">{{ review.content }}</p>
              <span class="review-time">{{ formatDateTime(review.created_at) }}</span>
            </div>
          </div>
          <EmptyState v-else message="暂无评价" icon="orders">
            <p class="empty-hint">购买后可以评价哦</p>
          </EmptyState>
        </section>

        <!-- 相似推荐 -->
        <section class="section">
          <SectionTitle title="相似推荐" subtitle="看看同类商品" />
          <div class="grid grid-4">
            <ItemCard v-for="product in similarItems" :key="product.id" :item="product" />
          </div>
        </section>
      </template>

      <EmptyState v-else message="商品不存在或已下架">
        <router-link class="btn btn-primary" to="/">返回首页</router-link>
      </EmptyState>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from "vue"
import { useRoute, useRouter } from "vue-router"
import { useCatalogStore } from "@/stores/catalog"
import { useCartStore } from "@/stores/cart"
import { useBehaviorStore } from "@/stores/behavior"
import { useOrdersStore } from "@/stores/orders"
import { useToastStore } from "@/stores/toast"
import { formatDateTime } from "@/utils/format"
import SectionTitle from "@/components/SectionTitle.vue"
import ItemCard from "@/components/ItemCard.vue"
import RatingStars from "@/components/RatingStars.vue"
import QuantityStepper from "@/components/QuantityStepper.vue"
import EmptyState from "@/components/EmptyState.vue"

const route = useRoute()
const router = useRouter()
const catalogStore = useCatalogStore()
const cartStore = useCartStore()
const behaviorStore = useBehaviorStore()
const ordersStore = useOrdersStore()
const toast = useToastStore()

const itemId = computed(() => Number(route.params.itemId))
const item = computed(() => catalogStore.getItemById(itemId.value))

const images = computed(() => catalogStore.getImagesByItem(itemId.value))
const activeImage = ref("")

const specs = computed(() => catalogStore.getSpecsByItem(itemId.value))
const selectedSpecId = ref(specs.value[0]?.id || null)
const quantity = ref(1)

const selectedSpec = computed(() => specs.value.find((spec) => spec.id === selectedSpecId.value))
const displayPrice = computed(() => (Number(item.value?.price || 0) + Number(selectedSpec.value?.price_adjust || 0)).toFixed(2))

const reviews = computed(() => ordersStore.getReviewsByItem(itemId.value))
const averageRating = computed(() => {
  if (!reviews.value.length) return 0
  return reviews.value.reduce((sum, item) => sum + item.rating, 0) / reviews.value.length
})

const similarItems = computed(() => {
  if (!item.value) return []
  return catalogStore
    .getItemsByCategory(item.value.category_id)
    .filter((product) => product.id !== item.value.id)
    .slice(0, 4)
})

const isFavorite = computed(() => behaviorStore.isFavorite(itemId.value))

const addToCart = async () => {
  const safeQuantity = Number.isFinite(quantity.value)
    ? Math.max(1, Math.floor(Number(quantity.value)))
    : 1
  if (safeQuantity !== quantity.value) {
    quantity.value = safeQuantity
    toast.show("购买数量已自动调整为有效值", { type: "warning" })
  }
  const result = await cartStore.addItem(itemId.value, selectedSpecId.value, safeQuantity)
  if (!result?.ok) {
    toast.show(result?.message || "加入购物车失败", { type: "warning" })
    router.push("/auth")
    return
  }
  toast.show("已加入购物车", { type: "success" })
  await behaviorStore.logBehavior({
    item_id: itemId.value,
    category_id: item.value?.category_id,
    behavior_type: 3,
  })
}

const toggleFavorite = async () => {
  const result = await behaviorStore.toggleFavorite(itemId.value)
  if (!result?.ok) {
    toast.show(result?.message || "收藏操作失败", { type: "warning" })
    if (result?.message === "请先登录") {
      router.push("/auth")
    }
    return
  }
  toast.show(result.action === "removed" ? "已取消收藏" : "已加入收藏", { type: "success" })
  await behaviorStore.logBehavior({
    item_id: itemId.value,
    category_id: item.value?.category_id,
    behavior_type: 2,
  })
}

const loadDetail = async (id) => {
  const detailResult = await catalogStore.fetchItemDetail(id)
  if (!detailResult.ok) {
    toast.show(detailResult.message || "商品详情加载失败", { type: "error" })
    return
  }
  const reviewResult = await ordersStore.fetchItemReviews(id)
  if (reviewResult?.ok === false) {
    toast.show(reviewResult.message || "评价加载失败", { type: "error" })
  }
  const favoriteResult = await behaviorStore.fetchFavorites()
  if (favoriteResult?.ok === false && favoriteResult.message !== "请先登录") {
    toast.show(favoriteResult.message || "收藏加载失败", { type: "error" })
  }
  await catalogStore.increaseViewCount(id)
  await behaviorStore.logBehavior({
    item_id: id,
    category_id: catalogStore.getItemById(id)?.category_id,
    behavior_type: 1,
  })
  if (images.value.length) {
    activeImage.value = images.value[0].image_url
  } else if (item.value?.main_image) {
    activeImage.value = item.value.main_image
  }
}

onMounted(() => {
  if (!itemId.value) return
  loadDetail(itemId.value)
})

watch(itemId, (value) => {
  if (!value) return
  loadDetail(value)
})

watch(specs, (value) => {
  if (!value.length) {
    selectedSpecId.value = null
    return
  }
  if (!value.find((spec) => spec.id === selectedSpecId.value)) {
    selectedSpecId.value = value[0].id
  }
})
</script>

<style scoped>
.detail-card {
  display: grid;
  grid-template-columns: 1.04fr 1fr;
  gap: 22px;
  padding: 22px;
  margin-bottom: 24px;
}

.media-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.main-image {
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid var(--color-border);
  background: #f6faff;
}

.main-image img {
  width: 100%;
  height: 380px;
  object-fit: cover;
}

.thumbs-list {
  display: flex;
  gap: 10px;
  overflow-x: auto;
}

.thumb-item {
  width: 72px;
  height: 72px;
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid var(--color-border);
}

.thumb-item.active {
  border-color: var(--color-primary-500);
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.12);
}

.thumb-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info-section {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tag {
  height: 24px;
  line-height: 24px;
  padding: 0 10px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 700;
}

.tag-new {
  color: var(--color-primary-700);
  background: var(--color-primary-50);
}

.tag-hot {
  color: #0c4a6e;
  background: #e0f2fe;
}

.tag-recommend {
  color: #065f46;
  background: #d1fae5;
}

.info-section h1 {
  font-size: 28px;
  line-height: 1.35;
}

.subtitle {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.rating-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-count {
  font-size: 12px;
  color: var(--color-muted);
}

.price-box {
  padding: 14px 16px;
  border-radius: 14px;
  border: 1px solid var(--color-border);
  background: linear-gradient(180deg, #f8fbff, #eef4ff);
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.price-main {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.price-label {
  font-size: 12px;
  color: var(--color-muted);
  margin-right: 6px;
}

.price-symbol {
  font-size: 16px;
  color: var(--color-danger);
  font-weight: 700;
}

.price-value {
  font-size: 32px;
  color: var(--color-danger);
  line-height: 1;
  font-weight: 800;
}

.price-origin {
  font-size: 13px;
  color: var(--color-muted);
  text-decoration: line-through;
}

.meta-info {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.meta-item {
  padding: 10px;
  border-radius: 10px;
  border: 1px solid var(--color-border);
  background: #ffffff;
}

.meta-label {
  display: block;
  font-size: 11px;
  color: var(--color-muted);
}

.meta-value {
  margin-top: 4px;
  font-size: 14px;
  font-weight: 700;
}

.meta-value.low {
  color: var(--color-danger);
}

.specs-section h4,
.quantity-section h4,
.detail-content h4 {
  font-size: 14px;
  margin-bottom: 8px;
}

.spec-options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.spec-btn {
  padding: 8px 12px;
  border-radius: 10px;
  border: 1px solid var(--color-border);
  background: #ffffff;
  font-size: 13px;
  color: var(--color-text-secondary);
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.spec-btn.active {
  color: var(--color-primary-700);
  border-color: var(--color-primary-200);
  background: var(--color-primary-50);
}

.spec-adjust {
  font-size: 11px;
  color: var(--color-muted);
}

.action-section {
  display: flex;
  gap: 10px;
}

.btn-icon {
  min-width: 76px;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  background: #ffffff;
  color: var(--color-muted);
  font-size: 12px;
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: 10px;
}

.btn-icon svg {
  width: 18px;
  height: 18px;
}

.btn-favorite.active,
.btn-favorite:hover {
  color: var(--color-danger);
  border-color: #fca5a5;
  background: var(--color-danger-50);
}

.btn-add-cart {
  flex: 1;
  height: 42px;
}

.btn-add-cart svg {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
}

.detail-content {
  padding: 12px;
  border-radius: 10px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
}

.detail-content p {
  font-size: 13px;
  line-height: 1.7;
  color: var(--color-text-secondary);
}

.reviews-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.review-card {
  padding: 14px;
}

.review-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.reviewer {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.reviewer-avatar {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: var(--color-primary-50);
  color: var(--color-primary-700);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
}

.review-content {
  font-size: 13px;
  color: var(--color-text-secondary);
  line-height: 1.6;
}

.review-time,
.empty-hint {
  font-size: 12px;
  color: var(--color-muted);
}

@media (max-width: 1024px) {
  .detail-card {
    grid-template-columns: 1fr;
  }

  .main-image img {
    height: 300px;
  }

  .reviews-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .meta-info {
    grid-template-columns: 1fr;
  }

  .action-section {
    flex-direction: column;
  }

  .btn-icon {
    flex-direction: row;
    justify-content: center;
  }
}
</style>
