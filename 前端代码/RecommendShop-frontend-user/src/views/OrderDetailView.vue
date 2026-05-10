<template>
  <div class="page">
    <div class="container detail">
      <section v-if="order" class="detail-main">
        <div class="card section">
          <div class="detail-header">
            <div>
              <h2>订单详情</h2>
              <p>订单号：{{ order.order_no }}</p>
            </div>
            <StatusBadge :status="order.status" />
          </div>
          <div class="timeline">
            <div class="timeline-item" :class="{ active: order.status >= 0 }">
              <span>下单</span>
              <small>{{ formatDateTime(order.created_at) }}</small>
            </div>
            <div class="timeline-item" :class="{ active: order.status >= 1 }">
              <span>已支付</span>
              <small>{{ formatDateTime(order.pay_time) }}</small>
            </div>
            <div class="timeline-item" :class="{ active: order.status >= 2 }">
              <span>已发货</span>
              <small>{{ formatDateTime(order.delivery_time) }}</small>
            </div>
            <div class="timeline-item" :class="{ active: order.status >= 3 }">
              <span>已完成</span>
              <small>{{ formatDateTime(order.receive_time) }}</small>
            </div>
          </div>
        </div>

        <div class="card section">
          <SectionTitle title="收货信息" />
          <p>{{ order.receiver_name }} {{ order.receiver_phone }}</p>
          <p>{{ order.receiver_address }}</p>
          <p v-if="order.remark">备注：{{ order.remark }}</p>
        </div>

        <div class="card section">
          <SectionTitle title="商品信息" />
          <div v-for="item in orderItems" :key="item.id" class="order-item">
            <img :src="item.item_image" :alt="item.item_name" />
            <div class="order-info">
              <h4>{{ item.item_name }}</h4>
              <p>规格：{{ item.item_spec_info || "默认" }}</p>
            </div>
            <div class="order-price">{{ formatCurrency(item.price) }}</div>
            <div class="order-qty">x {{ item.quantity }}</div>
            <div class="order-total">{{ formatCurrency(item.total_price) }}</div>
          </div>
        </div>

        <div class="card section">
          <SectionTitle title="支付记录" />
          <div v-if="payment" class="payment-info">
            <p>支付流水号：{{ payment.payment_no }}</p>
            <p>支付方式：{{ payTypeMap[payment.pay_type] || "-" }}</p>
            <p>支付时间：{{ formatDateTime(payment.pay_time) }}</p>
            <p>支付状态：{{ paymentStatusMap[payment.pay_status]?.label || "-" }}</p>
          </div>
          <p v-else class="muted">暂无支付记录</p>
        </div>

        <div class="card section">
          <SectionTitle title="评价与反馈" subtitle="订单完成后可评价商品" />
          <div v-for="item in orderItems" :key="item.id" class="review-item">
            <div class="review-header">
              <strong>{{ item.item_name }}</strong>
              <RatingStars :rating="getReview(item.id)?.rating || 0" />
            </div>
            <div v-if="getReview(item.id)" class="review-content">
              <p>{{ getReview(item.id)?.content }}</p>
            </div>
            <div v-else-if="order.status === 3" class="review-form">
              <label>评分</label>
              <select v-model.number="reviewForms[item.id].rating">
                <option v-for="score in 5" :key="score" :value="score">{{ score }} 星</option>
              </select>
              <textarea v-model="reviewForms[item.id].content" rows="3" placeholder="写下你的评价"></textarea>
              <label>
                <input type="checkbox" v-model="reviewForms[item.id].is_anonymous" /> 匿名评价
              </label>
              <button class="btn btn-primary" @click="submitReview(item.id)">提交评价</button>
            </div>
            <p v-else class="muted">订单完成后可评价</p>
          </div>
        </div>
      </section>

      <aside v-if="order" class="card action-panel">
        <h3>订单操作</h3>
        <div class="summary-row">
          <span>商品金额</span>
          <strong>{{ formatCurrency(order.total_amount) }}</strong>
        </div>
        <div class="summary-row">
          <span>运费</span>
          <strong>{{ formatCurrency(order.freight_amount) }}</strong>
        </div>
        <div class="summary-row">
          <span>优惠</span>
          <strong>{{ formatCurrency(order.discount_amount) }}</strong>
        </div>
        <div class="divider"></div>
        <div class="summary-row total">
          <span>应付金额</span>
          <strong>{{ formatCurrency(order.pay_amount) }}</strong>
        </div>

        <div class="actions">
          <button v-if="order.status === 0" class="btn btn-primary" @click="payNow">立即支付</button>
          <button v-if="order.status === 0" class="btn btn-outline" @click="cancel">取消订单</button>
          <button v-if="order.status === 2" class="btn btn-primary" @click="confirm">确认收货</button>
          <button v-if="order.status === 1 || order.status === 2" class="btn btn-outline" @click="refund">
            申请退款
          </button>
        </div>
        <p class="muted">订单状态以接口返回为准</p>
      </aside>

      <EmptyState v-else message="订单不存在或已删除">
        <router-link class="btn btn-primary" to="/orders">返回订单列表</router-link>
      </EmptyState>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, watch } from "vue"
import { useRoute } from "vue-router"
import { useOrdersStore } from "@/stores/orders"
import { useToastStore } from "@/stores/toast"
import { formatCurrency, formatDateTime, payTypeMap, paymentStatusMap } from "@/utils/format"
import SectionTitle from "@/components/SectionTitle.vue"
import RatingStars from "@/components/RatingStars.vue"
import StatusBadge from "@/components/StatusBadge.vue"
import EmptyState from "@/components/EmptyState.vue"

const route = useRoute()
const ordersStore = useOrdersStore()
const toast = useToastStore()

const orderId = Number(route.params.orderId)
const order = computed(() => ordersStore.getOrderById(orderId))
const orderItems = computed(() =>
  order.value ? ordersStore.getOrderItemsByOrder(orderId) : [],
)
const payment = computed(() => ordersStore.getPaymentByOrder(orderId))

const reviewForms = reactive({})

watch(
  orderItems,
  (items) => {
    items.forEach((item) => {
      if (!reviewForms[item.id]) {
        reviewForms[item.id] = { rating: 5, content: "", is_anonymous: false }
      }
    })
  },
  { immediate: true },
)

const getReview = (orderItemId) => ordersStore.getReviewByOrderItem(orderItemId)

const submitReview = async (orderItemId) => {
  const form = reviewForms[orderItemId]
  if (!form.content) {
    toast.show("请填写评价内容", { type: "warning" })
    return
  }
  const result = await ordersStore.addReview({
    orderItemId,
    rating: form.rating,
    content: form.content,
    is_anonymous: form.is_anonymous,
  })
  if (result?.ok === false) {
    toast.show(result.message || "评价提交失败", { type: "error" })
    return
  }
  toast.show("评价提交成功", { type: "success" })
}

const payNow = async () => {
  const result = await ordersStore.payOrder(orderId, 1)
  if (result?.ok === false) {
    toast.show(result.message || "支付失败，请稍后重试", { type: "error" })
    return
  }
  toast.show("支付成功", { type: "success" })
}

const cancel = async () => {
  const result = await ordersStore.cancelOrder(orderId)
  if (result?.ok === false) {
    toast.show(result.message || "订单取消失败", { type: "error" })
    return
  }
  toast.show("订单已取消", { type: "success" })
}

const confirm = async () => {
  const result = await ordersStore.confirmReceipt(orderId)
  if (result?.ok === false) {
    toast.show(result.message || "确认收货失败", { type: "error" })
    return
  }
  toast.show("已确认收货", { type: "success" })
}

const refund = async () => {
  const result = await ordersStore.requestRefund(orderId)
  if (result?.ok === false) {
    toast.show(result.message || "退款申请失败", { type: "error" })
    return
  }
  toast.show("退款申请已提交", { type: "success" })
}

onMounted(async () => {
  if (orderId) {
    const result = await ordersStore.fetchOrderDetail(orderId)
    if (result?.ok === false) {
      toast.show(result.message || "订单详情获取失败", { type: "error" })
    }
  }
})
</script>

<style scoped>
.detail {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 16px;
}

.detail-main {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.section {
  padding: 14px;
}

.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.detail-header h2 {
  font-size: 22px;
  margin-bottom: 2px;
}

.detail-header p {
  font-size: 12px;
  color: var(--color-muted);
}

.timeline {
  margin-top: 12px;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 8px;
}

.timeline-item {
  padding: 10px;
  border-radius: 10px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  color: var(--color-muted);
  font-size: 11px;
  display: grid;
  gap: 4px;
}

.timeline-item.active {
  color: var(--color-primary-700);
  background: var(--color-primary-50);
  border-color: var(--color-primary-200);
}

.order-item {
  display: grid;
  grid-template-columns: 64px 1fr 90px 50px 90px;
  gap: 10px;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid var(--color-border);
}

.order-item:last-child {
  border-bottom: none;
}

.order-item img {
  width: 64px;
  height: 64px;
  border-radius: 10px;
  object-fit: cover;
}

.order-info h4 {
  font-size: 14px;
  margin-bottom: 4px;
}

.order-info p,
.payment-info p,
.muted {
  font-size: 12px;
  color: var(--color-muted);
}

.order-price,
.order-total {
  font-size: 13px;
  font-weight: 700;
}

.order-qty {
  font-size: 12px;
  color: var(--color-muted);
}

.review-item {
  padding: 10px 0;
  border-bottom: 1px solid var(--color-border);
}

.review-item:last-child {
  border-bottom: none;
}

.review-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.review-form {
  display: grid;
  gap: 8px;
  margin-top: 8px;
}

.action-panel {
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  position: sticky;
  top: calc(var(--header-height) + 18px);
  align-self: start;
}

.action-panel h3 {
  font-size: 16px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
}

.summary-row.total {
  font-size: 18px;
  font-weight: 800;
}

.actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

@media (max-width: 1024px) {
  .detail {
    grid-template-columns: 1fr;
  }

  .action-panel {
    position: static;
  }
}

@media (max-width: 760px) {
  .timeline {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .order-item {
    grid-template-columns: 64px 1fr;
  }

  .order-price,
  .order-qty,
  .order-total {
    grid-column: 2;
  }
}
</style>
