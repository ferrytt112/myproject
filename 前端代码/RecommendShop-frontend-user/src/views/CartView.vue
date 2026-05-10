<template>
  <div class="page">
    <div class="container cart-page">
      <section class="cart-main">
        <div class="card cart-header">
          <label class="select-all">
            <input type="checkbox" :checked="cartStore.isAllSelected" @change="toggleAll" />
            <span>全选</span>
          </label>
          <div class="header-info">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="9" cy="21" r="1"/>
              <circle cx="20" cy="21" r="1"/>
              <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>
            </svg>
            <span>购物车</span>
            <span class="count-badge">{{ cartStore.totalCount }}</span>
          </div>
        </div>

        <div v-if="cartStore.cartDetails.length" class="cart-items">
          <div v-for="item in cartStore.cartDetails" :key="item.id" class="card cart-item">
            <label class="item-checkbox">
              <input type="checkbox" :checked="item.is_selected === 1" @change="toggleItem(item.id)" />
            </label>
            <router-link :to="`/item/${item.product?.id}`" class="item-image">
              <img :src="item.product?.main_image" :alt="item.product?.name" />
            </router-link>
            <div class="item-info">
              <router-link :to="`/item/${item.product?.id}`" class="item-name">
                {{ item.product?.name }}
              </router-link>
              <div class="item-spec">
                <span class="spec-label">规格</span>
                <span class="spec-value">{{ item.spec?.spec_value || "默认" }}</span>
              </div>
              <div class="item-price">{{ formatCurrency(item.price) }}</div>
            </div>
            <div class="item-quantity">
              <QuantityStepper
                :model-value="item.quantity"
                @update:model-value="(value) => updateQuantity(item.id, value)"
              />
            </div>
            <div class="item-subtotal">
              <span class="subtotal-label">小计</span>
              <span class="subtotal-value">{{ formatCurrency(item.subtotal) }}</span>
            </div>
            <button class="btn-remove" @click="removeItem(item.id)">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="3 6 5 6 21 6"/>
                <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
              </svg>
            </button>
          </div>
        </div>
        <EmptyState v-else message="购物车空空如也" icon="cart">
          <p class="empty-hint">快去挑选心仪的商品吧</p>
          <router-link class="btn btn-primary" to="/">去逛逛</router-link>
        </EmptyState>
      </section>

      <aside class="card summary-card">
        <div class="summary-header">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2"/>
            <rect x="9" y="3" width="6" height="4" rx="1"/>
            <line x1="9" y1="12" x2="15" y2="12"/>
            <line x1="9" y1="16" x2="15" y2="16"/>
          </svg>
          <h3>结算信息</h3>
        </div>
        <div class="summary-content">
          <div class="summary-row">
            <span>已选商品</span>
            <strong>{{ cartStore.selectedSummary.count }} 件</strong>
          </div>
          <div class="summary-row">
            <span>商品金额</span>
            <strong>{{ formatCurrency(cartStore.selectedSummary.total) }}</strong>
          </div>
          <div class="summary-row">
            <span>运费</span>
            <strong class="free">免运费</strong>
          </div>
          <div class="divider"></div>
          <div class="summary-row total">
            <span>应付金额</span>
            <strong class="total-price">{{ formatCurrency(cartStore.selectedSummary.total) }}</strong>
          </div>
        </div>
        <div class="summary-actions">
          <router-link
            class="btn btn-primary btn-lg checkout-btn"
            :class="{ disabled: !cartStore.selectedItems.length }"
            to="/checkout"
          >
            去结算 ({{ cartStore.selectedSummary.count }})
          </router-link>
          <button
            class="btn btn-outline clear-btn"
            :disabled="!cartStore.selectedItems.length"
            @click="clearSelected"
          >
            清空已选
          </button>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from "vue"
import { useCartStore } from "@/stores/cart"
import { useUserStore } from "@/stores/user"
import { useToastStore } from "@/stores/toast"
import { formatCurrency } from "@/utils/format"
import QuantityStepper from "@/components/QuantityStepper.vue"
import EmptyState from "@/components/EmptyState.vue"

const cartStore = useCartStore()
const userStore = useUserStore()
const toast = useToastStore()

onMounted(async () => {
  if (userStore.isLoggedIn) {
    const result = await cartStore.fetchCart()
    if (result?.ok === false) {
      toast.show(result.message || "购物车加载失败", { type: "error" })
    }
  }
})

const toggleAll = async (event) => {
  const result = await cartStore.toggleSelectAll(event.target.checked)
  if (result?.ok === false) {
    toast.show(result.message || "全选更新失败", { type: "error" })
  }
}

const toggleItem = async (id) => {
  const result = await cartStore.toggleSelection(id)
  if (result?.ok === false) {
    toast.show(result.message || "选择状态更新失败", { type: "error" })
  }
}

const updateQuantity = async (id, value) => {
  const result = await cartStore.updateQuantity(id, value)
  if (result?.ok === false) {
    toast.show(result.message || "数量更新失败", { type: "error" })
  }
}

const removeItem = async (id) => {
  const result = await cartStore.removeItem(id)
  if (result?.ok === false) {
    toast.show(result.message || "删除失败", { type: "error" })
    return
  }
  toast.show("商品已删除", { type: "success" })
}

const clearSelected = async () => {
  const result = await cartStore.clearSelected()
  if (result?.ok === false) {
    toast.show(result.message || "清空已选失败", { type: "error" })
    return
  }
  toast.show("已清空选中商品", { type: "success" })
}
</script>

<style scoped>
.cart-page {
  display: grid;
  grid-template-columns: 1fr 330px;
  gap: 18px;
  align-items: start;
}

.cart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  margin-bottom: 12px;
}

.select-all {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.select-all input,
.item-checkbox input {
  width: 18px;
  height: 18px;
  accent-color: var(--color-primary);
}

.header-info {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 14px;
  font-weight: 700;
}

.header-info svg {
  width: 18px;
  height: 18px;
  color: var(--color-primary);
}

.count-badge {
  min-width: 22px;
  height: 22px;
  line-height: 22px;
  text-align: center;
  border-radius: var(--radius-full);
  font-size: 12px;
  color: #fff;
  background: var(--color-primary);
}

.cart-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.cart-item {
  position: relative;
  display: grid;
  grid-template-columns: 34px 92px 1fr 120px 100px 34px;
  gap: 14px;
  align-items: center;
  padding: 14px;
}

.item-image img {
  width: 92px;
  height: 92px;
  border-radius: 12px;
  object-fit: cover;
}

.item-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  font-weight: 700;
  color: var(--color-text);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-name:hover {
  color: var(--color-primary);
}

.item-spec {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
}

.spec-label {
  color: var(--color-muted);
}

.spec-value {
  padding: 2px 8px;
  border-radius: var(--radius-full);
  background: var(--color-surface);
  color: var(--color-text-secondary);
}

.item-price {
  font-size: 16px;
  font-weight: 800;
  color: var(--color-danger);
}

.item-quantity {
  display: flex;
  justify-content: center;
}

.item-subtotal {
  text-align: right;
}

.subtotal-label {
  display: block;
  font-size: 11px;
  color: var(--color-muted);
}

.subtotal-value {
  font-size: 16px;
  font-weight: 800;
  color: var(--color-text);
}

.btn-remove {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  color: var(--color-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.btn-remove:hover {
  color: var(--color-danger);
  background: var(--color-danger-50);
}

.btn-remove svg {
  width: 16px;
  height: 16px;
}

.summary-card {
  padding: 0;
  position: sticky;
  top: calc(var(--header-height) + 18px);
  overflow: hidden;
}

.summary-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-surface);
}

.summary-header svg {
  width: 18px;
  height: 18px;
  color: var(--color-primary);
}

.summary-header h3 {
  font-size: 15px;
}

.summary-content {
  padding: 14px 16px;
}

.summary-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 13px;
}

.summary-row span {
  color: var(--color-muted);
}

.summary-row strong {
  color: var(--color-text);
}

.summary-row .free {
  color: var(--color-success);
}

.summary-row.total span {
  color: var(--color-text);
  font-weight: 700;
}

.total-price {
  font-size: 22px;
  color: var(--color-danger);
}

.summary-actions {
  padding: 0 16px 16px;
  display: grid;
  gap: 10px;
}

.checkout-btn,
.clear-btn {
  width: 100%;
}

.checkout-btn.disabled {
  pointer-events: none;
  opacity: 0.55;
}

.empty-hint {
  font-size: 13px;
  color: var(--color-muted);
  margin: 6px 0 10px;
}

@media (max-width: 1100px) {
  .cart-page {
    grid-template-columns: 1fr;
  }

  .summary-card {
    position: static;
  }
}

@media (max-width: 860px) {
  .cart-item {
    grid-template-columns: 34px 82px 1fr;
    gap: 12px;
  }

  .item-quantity,
  .item-subtotal {
    grid-column: 2 / 4;
    justify-content: flex-start;
    text-align: left;
  }

  .item-price {
    font-size: 14px;
  }

  .btn-remove {
    position: absolute;
    top: 8px;
    right: 8px;
  }
}
</style>
