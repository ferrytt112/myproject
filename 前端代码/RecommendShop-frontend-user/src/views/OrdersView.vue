<template>
  <div class="page">
    <div class="container">
      <section class="card orders-header">
        <div class="header-title">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
            <polyline points="14 2 14 8 20 8"/>
            <line x1="16" y1="13" x2="8" y2="13"/>
            <line x1="16" y1="17" x2="8" y2="17"/>
          </svg>
          <h2>我的订单</h2>
        </div>
        <div class="tabs">
          <button
            v-for="tab in tabs"
            :key="tab.value"
            class="tab"
            :class="{ active: activeStatus === tab.value }"
            @click="activeStatus = tab.value"
          >
            {{ tab.label }}
            <span v-if="getTabCount(tab.value) > 0" class="tab-count">{{ getTabCount(tab.value) }}</span>
          </button>
        </div>
      </section>

      <section v-if="filteredOrders.length" class="orders-list">
        <div v-for="order in filteredOrders" :key="order.id" class="card order-card">
          <div class="order-header">
            <div class="order-info">
              <span class="order-no">订单号：{{ order.order_no }}</span>
              <span class="order-time">{{ formatDateTime(order.created_at) }}</span>
            </div>
            <StatusBadge :status="order.status" />
          </div>

          <div class="order-items">
            <router-link
              v-for="item in getOrderItems(order.id)"
              :key="item.id"
              :to="`/item/${item.item_id}`"
              class="order-item"
            >
              <img :src="item.item_image" :alt="item.item_name" />
              <div class="item-info">
                <h4>{{ item.item_name }}</h4>
                <p>规格：{{ item.item_spec_info || "默认" }}</p>
              </div>
              <div class="item-price">{{ formatCurrency(item.price) }}</div>
              <div class="item-qty">x{{ item.quantity }}</div>
            </router-link>
          </div>

          <div class="order-footer">
            <div class="order-total">
              <span>共 {{ getOrderItemsCount(order.id) }} 件商品</span>
              <span class="total-label">合计：</span>
              <span class="total-amount">{{ formatCurrency(order.pay_amount) }}</span>
            </div>
            <div class="order-actions">
              <router-link class="btn btn-outline btn-sm" :to="`/orders/${order.id}`">
                查看详情
              </router-link>
              <button v-if="order.status === 0" class="btn btn-primary btn-sm" @click="payOrder(order)">
                立即支付
              </button>
              <button v-if="order.status === 0" class="btn btn-ghost btn-sm" @click="cancelOrder(order)">
                取消订单
              </button>
              <button v-if="order.status === 2" class="btn btn-primary btn-sm" @click="confirmReceipt(order)">
                确认收货
              </button>
              <button v-if="order.status === 3" class="btn btn-outline btn-sm" @click="goReview(order)">
                去评价
              </button>
            </div>
          </div>
        </div>
      </section>

      <EmptyState v-else message="暂无订单记录" icon="orders">
        <p class="empty-hint">快去挑选心仪的商品下单吧</p>
        <router-link class="btn btn-primary" to="/">去购物</router-link>
      </EmptyState>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue"
import { useRouter } from "vue-router"
import { useOrdersStore } from "@/stores/orders"
import { useToastStore } from "@/stores/toast"
import { formatCurrency, formatDateTime } from "@/utils/format"
import StatusBadge from "@/components/StatusBadge.vue"
import EmptyState from "@/components/EmptyState.vue"

const ordersStore = useOrdersStore()
const router = useRouter()
const toast = useToastStore()

const tabs = [
  { label: "全部", value: -1 },
  { label: "待支付", value: 0 },
  { label: "待发货", value: 1 },
  { label: "已发货", value: 2 },
  { label: "已完成", value: 3 },
  { label: "已取消", value: 4 },
]

const activeStatus = ref(-1)

const filteredOrders = computed(() => {
  if (activeStatus.value === -1) return ordersStore.userOrders
  return ordersStore.userOrders.filter((order) => order.status === activeStatus.value)
})

const getTabCount = (status) => {
  if (status === -1) return ordersStore.userOrders.length
  return ordersStore.userOrders.filter((order) => order.status === status).length
}

const getOrderItems = (orderId) => ordersStore.getOrderItemsByOrder(orderId)
const getOrderItemsCount = (orderId) => getOrderItems(orderId).reduce((sum, item) => sum + item.quantity, 0)

const payOrder = async (order) => {
  const result = await ordersStore.payOrder(order.id, 1)
  if (result?.ok === false) {
    toast.show(result.message || "支付失败，请稍后重试", { type: "error" })
    return
  }
  toast.show("支付成功", { type: "success" })
}

const cancelOrder = async (order) => {
  const result = await ordersStore.cancelOrder(order.id)
  if (result?.ok === false) {
    toast.show(result.message || "订单取消失败", { type: "error" })
    return
  }
  toast.show("订单已取消", { type: "success" })
}

const confirmReceipt = async (order) => {
  const result = await ordersStore.confirmReceipt(order.id)
  if (result?.ok === false) {
    toast.show(result.message || "确认收货失败", { type: "error" })
    return
  }
  toast.show("已确认收货", { type: "success" })
}

const goReview = (order) => {
  router.push(`/orders/${order.id}`)
}

const loadOrders = async () => {
  const result = await ordersStore.fetchOrders()
  if (result?.ok === false) {
    toast.show(result.message || "订单获取失败", { type: "error" })
    return
  }
  const orders = result.data || []
  const detailResults = await Promise.all(
    orders.map((order) => ordersStore.fetchOrderDetail(order.id)),
  )
  const failed = detailResults.find((detail) => detail?.ok === false)
  if (failed) {
    toast.show(failed.message || "订单详情加载失败", { type: "error" })
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders-header {
  padding: 16px 18px;
  margin-bottom: 14px;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
}

.header-title svg {
  width: 20px;
  height: 20px;
  color: var(--color-primary);
}

.header-title h2 {
  font-size: 22px;
}

.tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.tab {
  height: 34px;
  padding: 0 12px;
  border-radius: 9px;
  font-size: 12px;
  font-weight: 700;
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
  background: #ffffff;
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.tab.active {
  color: var(--color-primary-700);
  border-color: var(--color-primary-200);
  background: var(--color-primary-50);
}

.tab-count {
  min-width: 18px;
  height: 18px;
  line-height: 18px;
  text-align: center;
  font-size: 11px;
  border-radius: var(--radius-full);
  background: var(--color-surface);
}

.order-card {
  overflow: hidden;
  padding: 0;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  background: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.order-no {
  font-size: 13px;
  font-weight: 700;
}

.order-time {
  font-size: 11px;
  color: var(--color-muted);
}

.order-items {
  padding: 12px 16px;
}

.order-item {
  display: grid;
  grid-template-columns: 74px 1fr auto auto;
  gap: 12px;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid var(--color-border-light);
}

.order-item:last-child {
  border-bottom: none;
}

.order-item img {
  width: 74px;
  height: 74px;
  border-radius: 10px;
  object-fit: cover;
}

.item-info h4 {
  font-size: 14px;
  font-weight: 700;
  line-height: 1.4;
  margin-bottom: 5px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-info p {
  font-size: 12px;
  color: var(--color-muted);
}

.item-price {
  font-size: 14px;
  font-weight: 700;
}

.item-qty {
  font-size: 12px;
  color: var(--color-muted);
}

.order-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
  border-top: 1px solid var(--color-border);
  background: #f8fbff;
}

.order-total {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 13px;
  color: var(--color-muted);
}

.total-label {
  color: var(--color-text-secondary);
}

.total-amount {
  font-size: 18px;
  color: var(--color-danger);
  font-weight: 800;
}

.order-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.empty-hint {
  font-size: 13px;
  color: var(--color-muted);
  margin: 6px 0 12px;
}

@media (max-width: 860px) {
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .order-item {
    grid-template-columns: 64px 1fr;
  }

  .item-price,
  .item-qty {
    grid-column: 2;
  }

  .order-footer {
    flex-direction: column;
    align-items: flex-start;
  }

  .order-actions {
    width: 100%;
  }
}
</style>
