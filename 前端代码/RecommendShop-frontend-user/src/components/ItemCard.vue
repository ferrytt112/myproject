<template>
  <article class="item-card card card-hover">
    <div class="image-wrapper" @click="goDetail">
      <img :src="item.main_image" :alt="item.name" class="item-image" />
      <div class="tags">
        <span v-if="item.is_new" class="tag tag-new">新品</span>
        <span v-if="item.is_hot" class="tag tag-hot">热销</span>
        <span v-if="item.is_recommend" class="tag tag-recommend">推荐</span>
      </div>
      <div class="image-overlay">
        <span class="view-detail">查看详情</span>
      </div>
    </div>

    <div class="content">
      <h3 class="item-name" @click="goDetail">{{ item.name }}</h3>
      <p class="item-subtitle">{{ item.subtitle }}</p>

      <div class="price-row">
        <div class="price">
          <span class="price-symbol">¥</span>
          <span class="price-value">{{ priceInt }}</span>
          <span class="price-decimal">.{{ priceDecimal }}</span>
        </div>
        <span v-if="item.original_price" class="origin-price">¥{{ item.original_price }}</span>
      </div>

      <div class="item-meta">
        <span class="sales">销量 {{ item.sales || 0 }}</span>
        <span class="stock" :class="{ low: item.stock < 10 }">{{ item.stock < 10 ? "库存紧张" : "现货" }}</span>
      </div>

      <div v-if="showActions" class="actions">
        <button class="btn-action btn-favorite" :class="{ active: isFavorite }" @click="toggleFavorite">
          <svg viewBox="0 0 24 24" :fill="isFavorite ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2">
            <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />
          </svg>
        </button>
        <button class="btn btn-primary btn-cart" @click="addToCart">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="9" cy="21" r="1" />
            <circle cx="20" cy="21" r="1" />
            <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6" />
          </svg>
          加入购物车
        </button>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed } from "vue"
import { useRouter } from "vue-router"
import { useCartStore } from "@/stores/cart"
import { useCatalogStore } from "@/stores/catalog"
import { useBehaviorStore } from "@/stores/behavior"
import { useToastStore } from "@/stores/toast"

const props = defineProps({
  item: { type: Object, required: true },
  showActions: { type: Boolean, default: true },
})

const router = useRouter()
const cartStore = useCartStore()
const catalogStore = useCatalogStore()
const behaviorStore = useBehaviorStore()
const toast = useToastStore()

const isFavorite = computed(() => behaviorStore.isFavorite(props.item.id))

const priceInt = computed(() => Math.floor(props.item.price))
const priceDecimal = computed(() => {
  const decimal = (props.item.price % 1).toFixed(2).substring(2)
  return decimal
})

const addToCart = async () => {
  let specs = catalogStore.getSpecsByItem(props.item.id)
  if (!specs.length) {
    const detailResult = await catalogStore.fetchItemDetail(props.item.id)
    if (!detailResult.ok) {
      toast.show(detailResult.message || "商品详情加载失败", { type: "error" })
      return
    }
    specs = catalogStore.getSpecsByItem(props.item.id)
  }
  const defaultSpec = specs[0]
  const result = await cartStore.addItem(props.item.id, defaultSpec?.id || null, 1)
  if (!result?.ok) {
    toast.show(result?.message || "加入购物车失败", { type: "warning" })
    router.push("/auth")
    return
  }
  toast.show("已加入购物车", { type: "success" })
  await behaviorStore.logBehavior({
    item_id: props.item.id,
    category_id: props.item.category_id,
    behavior_type: 3,
  })
}

const toggleFavorite = async () => {
  const result = await behaviorStore.toggleFavorite(props.item.id)
  if (!result?.ok) {
    toast.show(result?.message || "收藏操作失败", { type: "warning" })
    if (result?.message === "请先登录") {
      router.push("/auth")
    }
    return
  }
  toast.show(result.action === "removed" ? "已取消收藏" : "已加入收藏", { type: "success" })
  await behaviorStore.logBehavior({
    item_id: props.item.id,
    category_id: props.item.category_id,
    behavior_type: 2,
  })
}

const goDetail = () => {
  router.push(`/item/${props.item.id}`)
}
</script>

<style scoped>
.item-card {
  overflow: hidden;
  border-radius: 18px;
}

.image-wrapper {
  position: relative;
  padding: 12px;
  background: linear-gradient(180deg, #f8fbff, #f2f7ff);
  cursor: pointer;
}

.item-image {
  width: 100%;
  height: 210px;
  border-radius: 14px;
  object-fit: cover;
  transition: transform var(--transition-slow);
}

.item-card:hover .item-image {
  transform: scale(1.03);
}

.tags {
  position: absolute;
  top: 18px;
  left: 18px;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.tag {
  height: 22px;
  padding: 0 9px;
  border-radius: var(--radius-full);
  font-size: 11px;
  line-height: 22px;
  font-weight: 700;
}

.tag-new {
  color: #1d4ed8;
  background: #dbeafe;
}

.tag-hot {
  color: #0c4a6e;
  background: #e0f2fe;
}

.tag-recommend {
  color: #065f46;
  background: #d1fae5;
}

.image-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(7, 26, 67, 0.4);
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.item-card:hover .image-overlay {
  opacity: 1;
}

.view-detail {
  height: 32px;
  line-height: 32px;
  padding: 0 14px;
  border-radius: var(--radius-full);
  background: #ffffff;
  color: var(--color-primary-700);
  font-size: 12px;
  font-weight: 700;
}

.content {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.item-name {
  font-size: 15px;
  line-height: 1.45;
  font-weight: 700;
  color: var(--color-text);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  cursor: pointer;
}

.item-name:hover {
  color: var(--color-primary);
}

.item-subtitle {
  min-height: 20px;
  color: var(--color-muted);
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.price-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
}

.price {
  color: var(--color-danger);
  display: inline-flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 13px;
  font-weight: 700;
}

.price-value {
  font-size: 24px;
  line-height: 1;
  font-weight: 800;
}

.price-decimal {
  font-size: 13px;
  font-weight: 700;
}

.origin-price {
  font-size: 12px;
  color: var(--color-muted);
  text-decoration: line-through;
}

.item-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: var(--color-muted);
  font-size: 12px;
}

.stock.low {
  color: var(--color-danger);
}

.actions {
  margin-top: 6px;
  display: flex;
  gap: 8px;
}

.btn-action {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  border: 1px solid var(--color-border);
  background: #ffffff;
  color: var(--color-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: border-color var(--transition-fast), color var(--transition-fast), background var(--transition-fast);
}

.btn-action svg {
  width: 16px;
  height: 16px;
}

.btn-favorite:hover,
.btn-favorite.active {
  color: var(--color-danger);
  border-color: #fca5a5;
  background: var(--color-danger-50);
}

.btn-cart {
  flex: 1;
  height: 38px;
  font-size: 13px;
}

.btn-cart svg {
  width: 16px;
  height: 16px;
}

@media (max-width: 768px) {
  .item-image {
    height: 170px;
  }

  .content {
    padding: 14px;
  }
}
</style>
