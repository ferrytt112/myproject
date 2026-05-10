<template>
  <div class="page">
    <template v-if="!cartStore.selectedItems.length">
      <div class="container">
        <EmptyState message="暂无可结算商品" icon="cart">
          <p class="empty-hint">请先选择要结算的商品</p>
          <router-link class="btn btn-primary" to="/cart">返回购物车</router-link>
        </EmptyState>
      </div>
    </template>
    <template v-else>
      <div class="container checkout">
        <section class="checkout-main">
          <!-- 收货地址 -->
          <div class="card section">
            <SectionTitle title="收货地址" subtitle="选择或新增收货地址" />
            <div v-if="userStore.userAddresses.length" class="address-list">
              <label
                v-for="address in userStore.userAddresses"
                :key="address.id"
                class="address-card"
                :class="{ active: address.id === selectedAddressId }"
              >
                <span class="radio-wrapper">
                  <input type="radio" name="address" :value="address.id" v-model="selectedAddressId" />
                  <span class="radio-check"></span>
                </span>
                <div class="address-content">
                  <div class="address-header">
                    <strong>{{ address.receiver_name }}</strong>
                    <span class="phone">{{ address.receiver_phone }}</span>
                    <span v-if="address.is_default" class="badge badge-primary">默认</span>
                  </div>
                  <p class="address-detail">
                    {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail_address }}
                  </p>
                </div>
              </label>
            </div>
            <EmptyState v-else message="暂无收货地址" icon="package">
              <p class="empty-hint">请先添加收货地址</p>
            </EmptyState>

            <button class="btn btn-outline btn-add-address" @click="showAddForm = !showAddForm">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="5" x2="12" y2="19"/>
                <line x1="5" y1="12" x2="19" y2="12"/>
              </svg>
              {{ showAddForm ? "收起表单" : "新增地址" }}
            </button>

            <div v-if="showAddForm" class="address-form">
              <div class="form-row">
                <div class="form-group">
                  <label>收货人</label>
                  <input v-model="newAddress.receiver_name" placeholder="收货人姓名" />
                </div>
                <div class="form-group">
                  <label>联系电话</label>
                  <input v-model="newAddress.receiver_phone" placeholder="联系电话" />
                </div>
              </div>
              <div class="form-row form-row-3">
                <div class="form-group">
                  <label>省份</label>
                  <input v-model="newAddress.province" placeholder="省份" />
                </div>
                <div class="form-group">
                  <label>城市</label>
                  <input v-model="newAddress.city" placeholder="城市" />
                </div>
                <div class="form-group">
                  <label>区县</label>
                  <input v-model="newAddress.district" placeholder="区县" />
                </div>
              </div>
              <div class="form-group">
                <label>详细地址</label>
                <input v-model="newAddress.detail_address" placeholder="详细地址（街道、楼栋、门牌号等）" />
              </div>
              <label class="checkbox-label">
                <input v-model="newAddress.is_default" type="checkbox" />
                <span>设为默认地址</span>
              </label>
              <button class="btn btn-primary" @click="addAddress">保存地址</button>
            </div>
          </div>

          <!-- 订单商品 -->
          <div class="card section">
            <SectionTitle title="订单商品" :subtitle="`共 ${cartStore.selectedItems.length} 件商品`" />
            <div class="order-items">
              <div v-for="item in cartStore.selectedItems" :key="item.id" class="order-item">
                <div class="item-image">
                  <img :src="item.product?.main_image" :alt="item.product?.name" />
                </div>
                <div class="item-info">
                  <h4>{{ item.product?.name }}</h4>
                  <p class="item-spec">规格：{{ item.spec?.spec_value || "默认" }}</p>
                </div>
                <div class="item-price">{{ formatCurrency(item.price) }}</div>
                <div class="item-qty">x {{ item.quantity }}</div>
                <div class="item-subtotal">{{ formatCurrency(item.subtotal) }}</div>
              </div>
            </div>
          </div>

          <!-- 支付方式 -->
          <div class="card section">
            <SectionTitle title="支付方式" subtitle="选择支付渠道" />
            <div class="pay-list">
              <label v-for="item in payTypes" :key="item.value" class="pay-item" :class="{ active: payType === item.value }">
                <input type="radio" name="payType" :value="item.value" v-model="payType" />
                <div class="pay-icon" :class="item.icon">
                  <svg v-if="item.value === 1" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1.41 16.09V20h-2.67v-1.93c-1.71-.36-3.16-1.46-3.27-3.4h1.96c.1 1.05.82 1.87 2.65 1.87 1.96 0 2.4-.98 2.4-1.59 0-.83-.44-1.61-2.67-2.14-2.48-.6-4.18-1.62-4.18-3.67 0-1.72 1.39-2.84 3.11-3.21V4h2.67v1.95c1.86.45 2.79 1.86 2.85 3.39H14.3c-.05-1.11-.64-1.87-2.22-1.87-1.5 0-2.4.68-2.4 1.64 0 .84.65 1.39 2.67 1.91s4.18 1.39 4.18 3.91c-.01 1.83-1.38 2.83-3.12 3.16z"/>
                  </svg>
                  <svg v-else-if="item.value === 2" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
                  </svg>
                  <svg v-else viewBox="0 0 24 24" fill="currentColor">
                    <path d="M21 18v1c0 1.1-.9 2-2 2H5c-1.11 0-2-.9-2-2V5c0-1.1.89-2 2-2h14c1.1 0 2 .9 2 2v1h-9c-1.11 0-2 .9-2 2v8c0 1.1.89 2 2 2h9zm-9-2h10V8H12v8zm4-2.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"/>
                  </svg>
                </div>
                <span class="pay-name">{{ item.label }}</span>
                <span class="pay-check" v-if="payType === item.value">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
                    <polyline points="20 6 9 17 4 12"/>
                  </svg>
                </span>
              </label>
            </div>

            <div class="form-group remark-group">
              <label>订单备注</label>
              <textarea v-model="remark" rows="3" placeholder="如有特殊需求，请在此备注（选填）"></textarea>
            </div>
          </div>
        </section>

        <!-- 订单结算 -->
        <aside class="card summary">
          <h3>订单结算</h3>
          <div class="summary-list">
            <div class="summary-row">
              <span>商品金额</span>
              <span class="summary-value">{{ formatCurrency(cartStore.selectedSummary.total) }}</span>
            </div>
            <div class="summary-row">
              <span>运费</span>
              <span class="summary-value free">免运费</span>
            </div>
            <div class="summary-row">
              <span>优惠</span>
              <span class="summary-value">-¥0.00</span>
            </div>
          </div>
          <div class="divider"></div>
          <div class="summary-total">
            <span>应付金额</span>
            <div class="total-price">
              <span class="symbol">¥</span>
              <span class="amount">{{ cartStore.selectedSummary.total.toFixed(2) }}</span>
            </div>
          </div>
          <button class="btn btn-primary btn-lg btn-submit" :disabled="!canSubmit" @click="submitOrder">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="1" y="4" width="22" height="16" rx="2" ry="2"/>
              <line x1="1" y1="10" x2="23" y2="10"/>
            </svg>
            提交订单
          </button>
          <p v-if="!selectedAddressId" class="submit-hint">请先选择收货地址</p>

          <div v-if="notice" class="notice" :class="{ success: createdOrder }">
            <svg v-if="createdOrder" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <line x1="12" y1="8" x2="12" y2="12"/>
              <line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
            {{ notice }}
          </div>

          <div v-if="createdOrder" class="after-order">
            <div class="order-info">
              <span class="order-label">订单号</span>
              <span class="order-no">{{ createdOrder.order_no }}</span>
            </div>
            <div class="after-actions">
              <button class="btn btn-primary btn-lg" @click="payNow">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="1" y="4" width="22" height="16" rx="2" ry="2"/>
                  <line x1="1" y1="10" x2="23" y2="10"/>
                </svg>
                立即支付
              </button>
              <router-link class="btn btn-outline" :to="`/orders/${createdOrder.id}`">
                查看订单详情
              </router-link>
            </div>
          </div>
        </aside>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from "vue"
import { useRouter } from "vue-router"
import { useCartStore } from "@/stores/cart"
import { useUserStore } from "@/stores/user"
import { useOrdersStore } from "@/stores/orders"
import { useToastStore } from "@/stores/toast"
import { formatCurrency } from "@/utils/format"
import SectionTitle from "@/components/SectionTitle.vue"
import EmptyState from "@/components/EmptyState.vue"

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()
const ordersStore = useOrdersStore()
const toast = useToastStore()

const showAddForm = ref(false)
const remark = ref("")
const notice = ref("")
const createdOrder = ref(null)

const selectedAddressId = ref(userStore.defaultAddress?.id || null)
const payType = ref(1)

const payTypes = [
  { label: "支付宝", value: 1, icon: "alipay" },
  { label: "微信支付", value: 2, icon: "wechat" },
  { label: "余额支付", value: 3, icon: "wallet" },
]

const mobilePhonePattern = /^1\d{10}$/

const newAddress = reactive({
  receiver_name: "",
  receiver_phone: "",
  province: "",
  city: "",
  district: "",
  detail_address: "",
  is_default: false,
})

const canSubmit = computed(() => cartStore.selectedItems.length && selectedAddressId.value && !createdOrder.value)

const validateAddress = () => {
  const payload = {
    receiver_name: newAddress.receiver_name.trim(),
    receiver_phone: newAddress.receiver_phone.trim(),
    province: newAddress.province.trim(),
    city: newAddress.city.trim(),
    district: newAddress.district.trim(),
    detail_address: newAddress.detail_address.trim(),
    is_default: Boolean(newAddress.is_default),
  }
  Object.assign(newAddress, payload)

  const missing = []
  if (!payload.receiver_name) missing.push("收货人")
  if (!payload.receiver_phone) missing.push("联系电话")
  if (!payload.province) missing.push("省份")
  if (!payload.city) missing.push("城市")
  if (!payload.district) missing.push("区县")
  if (!payload.detail_address) missing.push("详细地址")
  if (missing.length) {
    const message = `请完善收货地址：${missing.join("、")}`
    notice.value = message
    toast.show(message, { type: "warning" })
    return false
  }
  if (!mobilePhonePattern.test(payload.receiver_phone)) {
    const message = "请输入正确的 11 位手机号"
    notice.value = message
    toast.show(message, { type: "warning" })
    return false
  }
  return true
}

const addAddress = async () => {
  if (!validateAddress()) return
  const result = await userStore.addAddress({ ...newAddress })
  if (result?.ok === false) {
    notice.value = result.message || "地址保存失败"
    toast.show(notice.value, { type: "error" })
    return
  }
  selectedAddressId.value = result.data?.id || null
  showAddForm.value = false
  Object.assign(newAddress, {
    receiver_name: "",
    receiver_phone: "",
    province: "",
    city: "",
    district: "",
    detail_address: "",
    is_default: false,
  })
  notice.value = "地址已保存"
  toast.show(notice.value, { type: "success" })
}

const submitOrder = async () => {
  if (!selectedAddressId.value) {
    notice.value = "请选择收货地址"
    toast.show(notice.value, { type: "warning" })
    return
  }
  const result = await ordersStore.createOrder({
    items: cartStore.selectedItems,
    addressId: selectedAddressId.value,
    remark: remark.value,
    useCart: true,
  })
  if (result?.ok === false) {
    notice.value = result.message || "订单提交失败"
    toast.show(notice.value, { type: "error" })
    return
  }
  const detailResult = await ordersStore.fetchOrderDetail(result.data.id)
  if (detailResult?.ok === false) {
    toast.show(detailResult.message || "订单详情刷新失败", { type: "warning" })
  }
  const cartResult = await cartStore.fetchCart()
  if (!cartResult.ok) {
    toast.show(cartResult.message || "购物车刷新失败", { type: "warning" })
  }
  createdOrder.value = result.data
  notice.value = "订单已提交，正在跳转订单页面"
  toast.show("订单已提交，正在跳转订单页面", { type: "success" })
  router.push("/orders")
}

const payNow = async () => {
  if (!createdOrder.value) return
  const result = await ordersStore.payOrder(createdOrder.value.id, payType.value)
  if (result?.ok === false) {
    toast.show(result.message || "支付失败，请稍后重试", { type: "error" })
    return
  }
  toast.show("支付成功，正在跳转订单详情", { type: "success" })
  router.push(`/orders/${createdOrder.value.id}`)
}

watch(
  () => userStore.defaultAddress,
  (value) => {
    if (!selectedAddressId.value && value?.id) {
      selectedAddressId.value = value.id
    }
  },
)

onMounted(async () => {
  if (userStore.isLoggedIn) {
    const [addressResult, cartResult] = await Promise.all([
      userStore.fetchAddresses(),
      cartStore.fetchCart(),
    ])
    if (addressResult?.ok === false) {
      toast.show(addressResult.message || "地址加载失败", { type: "error" })
    }
    if (cartResult?.ok === false) {
      toast.show(cartResult.message || "购物车加载失败", { type: "error" })
    }
  }
})
</script>

<style scoped>
.checkout {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 24px;
  align-items: start;
}

.checkout-main {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.section {
  padding: 24px;
}

/* Address Styles */
.address-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.address-card {
  display: flex;
  gap: 16px;
  align-items: flex-start;
  padding: 16px;
  border-radius: var(--radius-lg);
  border: 1.5px solid var(--color-border);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.address-card:hover {
  border-color: var(--color-primary-100);
  background: var(--color-surface);
}

.address-card.active {
  border-color: var(--color-primary);
  background: linear-gradient(135deg, rgba(14, 165, 233, 0.04), rgba(56, 189, 248, 0.08));
}

.radio-wrapper {
  position: relative;
  width: 20px;
  height: 20px;
  flex-shrink: 0;
  margin-top: 2px;
}

.radio-wrapper input {
  position: absolute;
  opacity: 0;
  width: 100%;
  height: 100%;
  cursor: pointer;
}

.radio-check {
  width: 20px;
  height: 20px;
  border: 2px solid var(--color-border);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-fast);
}

.radio-wrapper input:checked + .radio-check {
  border-color: var(--color-primary);
  background: var(--color-primary);
}

.radio-wrapper input:checked + .radio-check::after {
  content: '';
  width: 6px;
  height: 6px;
  background: #ffffff;
  border-radius: 50%;
}

.address-content {
  flex: 1;
}

.address-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.address-header strong {
  font-size: 15px;
}

.address-header .phone {
  color: var(--color-text-secondary);
  font-size: 14px;
}

.address-detail {
  font-size: 14px;
  color: var(--color-muted);
  line-height: 1.5;
}

.btn-add-address {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-add-address svg {
  width: 18px;
  height: 18px;
}

.address-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--color-border);
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-secondary);
}

.form-group input,
.form-group textarea {
  padding: 12px 14px;
  border: 1.5px solid var(--color-border);
  border-radius: var(--radius-md);
  font-size: 14px;
  transition: all var(--transition-fast);
  background: #ffffff;
  resize: none;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(14, 165, 233, 0.1);
}

.form-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.form-row-3 {
  grid-template-columns: repeat(3, 1fr);
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  cursor: pointer;
}

.checkbox-label input {
  width: 18px;
  height: 18px;
  accent-color: var(--color-primary);
}

/* Order Items */
.order-items {
  display: flex;
  flex-direction: column;
}

.order-item {
  display: grid;
  grid-template-columns: 80px 1fr 100px 60px 100px;
  gap: 16px;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid var(--color-border);
}

.order-item:last-child {
  border-bottom: none;
}

.item-image {
  width: 72px;
  height: 72px;
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-surface);
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-info h4 {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 6px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-spec {
  font-size: 12px;
  color: var(--color-muted);
}

.item-price {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.item-qty {
  font-size: 14px;
  color: var(--color-muted);
  text-align: center;
}

.item-subtotal {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-danger);
  text-align: right;
}

/* Payment Types */
.pay-list {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.pay-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px;
  border-radius: var(--radius-lg);
  border: 1.5px solid var(--color-border);
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}

.pay-item input {
  position: absolute;
  opacity: 0;
}

.pay-item:hover {
  border-color: var(--color-primary-100);
}

.pay-item.active {
  border-color: var(--color-primary);
  background: linear-gradient(135deg, rgba(14, 165, 233, 0.04), rgba(56, 189, 248, 0.08));
}

.pay-icon {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.pay-icon svg {
  width: 20px;
  height: 20px;
}

.pay-icon.alipay {
  background: #1677ff;
  color: #ffffff;
}

.pay-icon.wechat {
  background: #07c160;
  color: #ffffff;
}

.pay-icon.wallet {
  background: var(--color-warning);
  color: #ffffff;
}

.pay-name {
  font-size: 14px;
  font-weight: 500;
}

.pay-check {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 20px;
  height: 20px;
  background: var(--color-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pay-check svg {
  width: 12px;
  height: 12px;
  color: #ffffff;
}

.remark-group {
  margin-top: 0;
}

/* Summary Card */
.summary {
  padding: 24px;
  position: sticky;
  top: calc(var(--header-height) + 18px);
}

.summary h3 {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 20px;
}

.summary-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.summary-value {
  font-weight: 500;
  color: var(--color-text);
}

.summary-value.free {
  color: var(--color-success);
}

.divider {
  height: 1px;
  background: var(--color-border);
  margin: 16px 0;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.summary-total > span {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.total-price {
  display: flex;
  align-items: baseline;
  color: var(--color-danger);
}

.total-price .symbol {
  font-size: 16px;
  font-weight: 600;
}

.total-price .amount {
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
}

.btn-submit {
  width: 100%;
  gap: 10px;
}

.btn-submit svg {
  width: 20px;
  height: 20px;
}

.submit-hint {
  text-align: center;
  font-size: 13px;
  color: var(--color-muted);
  margin-top: 12px;
}

.notice {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  border-radius: var(--radius-md);
  font-size: 13px;
  background: var(--color-warning-50);
  color: var(--color-warning);
  margin-top: 16px;
}

.notice svg {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
}

.notice.success {
  background: var(--color-success-50);
  color: var(--color-success);
}

.after-order {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--color-border);
}

.order-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: var(--color-surface);
  border-radius: var(--radius-md);
  margin-bottom: 16px;
}

.order-label {
  font-size: 13px;
  color: var(--color-muted);
}

.order-no {
  font-size: 14px;
  font-weight: 600;
  font-family: monospace;
}

.after-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.after-actions .btn {
  width: 100%;
  justify-content: center;
}

.after-actions .btn svg {
  width: 18px;
  height: 18px;
}

.empty-hint {
  font-size: 13px;
  color: var(--color-muted);
  margin-top: 4px;
  margin-bottom: 12px;
}

/* Responsive */
@media (max-width: 1024px) {
  .checkout {
    grid-template-columns: 1fr;
  }

  .summary {
    position: static;
  }

  .order-item {
    grid-template-columns: 72px 1fr;
    gap: 12px;
  }

  .item-price,
  .item-qty,
  .item-subtotal {
    display: none;
  }

  .item-info h4::after {
    content: ' x' attr(data-qty);
  }
}

@media (max-width: 768px) {
  .form-row,
  .form-row-3 {
    grid-template-columns: 1fr;
  }

  .pay-list {
    flex-direction: column;
  }
}
</style>
