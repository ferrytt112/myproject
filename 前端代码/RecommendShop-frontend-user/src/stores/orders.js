import { defineStore } from "pinia"
import { apiRequest, fetchAllPages } from "@/utils/request"
import { normalizeAssetUrl } from "@/utils/media"

export const useOrdersStore = defineStore("orders", {
  state: () => ({
    currentUserId: null,
    orders: [],
    orderItems: [],
    payments: [],
    reviews: [],
  }),
  getters: {
    userOrders: (state) =>
      [...state.orders].sort((a, b) => new Date(b.created_at) - new Date(a.created_at)),
    getOrderById: (state) => (orderId) =>
      state.orders.find((order) => order.id === Number(orderId)),
    getOrderItemsByOrder: (state) => (orderId) =>
      state.orderItems.filter((item) => item.order_id === Number(orderId)),
    getPaymentByOrder: (state) => (orderId) =>
      state.payments.find((payment) => payment.order_id === Number(orderId)),
    getReviewsByItem: (state) => (itemId) =>
      state.reviews.filter((review) => review.item_id === Number(itemId) && review.status === 1),
    getReviewByOrderItem: (state) => (orderItemId) =>
      state.reviews.find((review) => review.order_item_id === Number(orderItemId)),
    userReviews: (state) =>
      state.currentUserId
        ? state.reviews.filter((review) => review.user_id === state.currentUserId)
        : [],
  },
  actions: {
    setCurrentUserId(userId) {
      this.currentUserId = userId ? Number(userId) : null
    },
    async fetchOrders({ status } = {}) {
      try {
        const items = await fetchAllPages("/orders", {
          params: status === undefined || status === null ? {} : { status },
        })
        this.orders = items
        return { ok: true, data: items }
      } catch (error) {
        this.orders = []
        return { ok: false, message: error.message || "订单获取失败", data: [] }
      }
    },
    async fetchOrderDetail(orderId) {
      try {
        const data = await apiRequest(`/orders/${orderId}`)
        if (data?.order) {
          const index = this.orders.findIndex((order) => order.id === data.order.id)
          if (index >= 0) {
            this.orders[index] = data.order
          } else {
            this.orders.unshift(data.order)
          }
        }
        if (data?.items) {
          const normalizedItems = data.items.map((item) => ({
            ...item,
            item_image: normalizeAssetUrl(item.item_image || ""),
          }))
          this.orderItems = this.orderItems.filter((item) => item.order_id !== orderId)
          this.orderItems.push(...normalizedItems)
        }
        if (data?.payment) {
          const index = this.payments.findIndex((item) => item.order_id === data.payment.order_id)
          if (index >= 0) {
            this.payments[index] = data.payment
          } else {
            this.payments.push(data.payment)
          }
        }
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "订单详情获取失败" }
      }
    },
    async createOrder({ items, addressId, remark, useCart = true }) {
      try {
        const payloadItems = items.map((item) => ({
          item_id: item.item_id || item.product?.id,
          item_spec_id: item.item_spec_id ?? item.spec?.id ?? null,
          quantity: item.quantity,
          cart_id: item.id,
        }))
        const order = await apiRequest("/orders", {
          method: "POST",
          data: {
            address_id: addressId,
            remark,
            use_cart: useCart,
            items: payloadItems,
          },
        })
        if (order) {
          const index = this.orders.findIndex((item) => item.id === order.id)
          if (index >= 0) {
            this.orders[index] = order
          } else {
            this.orders.unshift(order)
          }
        }
        return { ok: true, data: order }
      } catch (error) {
        return { ok: false, message: error.message || "订单创建失败" }
      }
    },
    async payOrder(orderId, payType) {
      try {
        const data = await apiRequest(`/orders/${orderId}/pay`, {
          method: "POST",
          data: { pay_type: payType },
        })
        await this.fetchOrderDetail(orderId)
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "支付失败" }
      }
    },
    async cancelOrder(orderId) {
      try {
        const data = await apiRequest(`/orders/${orderId}/cancel`, { method: "POST" })
        if (data) {
          const index = this.orders.findIndex((order) => order.id === data.id)
          if (index >= 0) {
            this.orders[index] = data
          }
        }
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "订单取消失败" }
      }
    },
    async shipOrder(orderId) {
      try {
        const data = await apiRequest(`/orders/${orderId}/ship`, { method: "POST" })
        if (data) {
          const index = this.orders.findIndex((order) => order.id === data.id)
          if (index >= 0) {
            this.orders[index] = data
          }
        }
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "订单发货失败" }
      }
    },
    async confirmReceipt(orderId) {
      try {
        const data = await apiRequest(`/orders/${orderId}/confirm`, { method: "POST" })
        if (data) {
          const index = this.orders.findIndex((order) => order.id === data.id)
          if (index >= 0) {
            this.orders[index] = data
          }
        }
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "确认收货失败" }
      }
    },
    async requestRefund(orderId) {
      try {
        const data = await apiRequest(`/orders/${orderId}/refund`, { method: "POST" })
        if (data) {
          const index = this.orders.findIndex((order) => order.id === data.id)
          if (index >= 0) {
            this.orders[index] = data
          }
        }
        await this.fetchOrderDetail(orderId)
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "退款申请失败" }
      }
    },
    async fetchUserReviews() {
      try {
        const items = await fetchAllPages("/reviews")
        items.forEach((review) => {
          const index = this.reviews.findIndex((item) => item.id === review.id)
          if (index >= 0) {
            this.reviews[index] = review
          } else {
            this.reviews.push(review)
          }
        })
        return { ok: true, data: items }
      } catch (error) {
        return { ok: false, message: error.message || "评价获取失败", data: [] }
      }
    },
    async fetchItemReviews(itemId) {
      try {
        const items = await fetchAllPages(`/items/${itemId}/reviews`)
        items.forEach((review) => {
          const index = this.reviews.findIndex((item) => item.id === review.id)
          if (index >= 0) {
            this.reviews[index] = review
          } else {
            this.reviews.push(review)
          }
        })
        return { ok: true, data: items }
      } catch (error) {
        return { ok: false, message: error.message || "评价获取失败", data: [] }
      }
    },
    async addReview({ orderItemId, rating, content, is_anonymous }) {
      try {
        const data = await apiRequest("/reviews", {
          method: "POST",
          data: {
            order_item_id: orderItemId,
            rating,
            content,
            is_anonymous,
          },
        })
        if (data) {
          const index = this.reviews.findIndex((item) => item.id === data.id)
          if (index >= 0) {
            this.reviews[index] = data
          } else {
            this.reviews.unshift(data)
          }
        }
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "评价提交失败" }
      }
    },
    reset() {
      this.orders = []
      this.orderItems = []
      this.payments = []
      this.reviews = []
    },
  },
})
