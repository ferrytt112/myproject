import { defineStore } from "pinia"
import { apiRequest, fetchAllPages } from "@/utils/request"

export const useOrderStore = defineStore("orders", {
  state: () => ({
    orders: [],
    payments: [],
    reviews: [],
    orderItemsByOrderId: {},
    paymentByOrderId: {},
  }),
  getters: {
    getOrderById: (state) => (orderId) =>
      state.orders.find((order) => order.id === Number(orderId)),
    getOrderItemsByOrder: (state) => (orderId) =>
      state.orderItemsByOrderId[orderId] || [],
    getPaymentByOrder: (state) => (orderId) =>
      state.paymentByOrderId[orderId] || null,
  },
  actions: {
    upsertOrderRecord(order) {
      const index = this.orders.findIndex((item) => item.id === order.id)
      if (index >= 0) {
        this.orders.splice(index, 1, order)
      } else {
        this.orders.unshift(order)
      }
    },
    upsertPaymentRecord(payment) {
      if (!payment) return
      const index = this.payments.findIndex((item) => item.id === payment.id)
      if (index >= 0) {
        this.payments.splice(index, 1, payment)
      } else {
        this.payments.unshift(payment)
      }
      if (payment.order_id) {
        this.paymentByOrderId[payment.order_id] = payment
      }
    },
    upsertReviewRecord(review) {
      const index = this.reviews.findIndex((item) => item.id === review.id)
      if (index >= 0) {
        this.reviews.splice(index, 1, review)
      } else {
        this.reviews.unshift(review)
      }
    },
    async fetchOrders(params) {
      const orders = await fetchAllPages("/admin/orders", { params })
      this.orders = orders
      return orders
    },
    async fetchOrderDetail(orderId) {
      const detail = await apiRequest(`/admin/orders/${orderId}`)
      if (detail?.order) {
        this.upsertOrderRecord(detail.order)
      }
      if (detail?.items) {
        this.orderItemsByOrderId[orderId] = detail.items
      }
      if (detail?.payment) {
        this.paymentByOrderId[orderId] = detail.payment
        this.upsertPaymentRecord(detail.payment)
      } else {
        this.paymentByOrderId[orderId] = null
      }
      return detail
    },
    async markPaid(orderId, payType) {
      const detail = await apiRequest(`/admin/orders/${orderId}/mark-paid`, {
        method: "POST",
        data: { pay_type: payType },
      })
      if (detail?.order) {
        this.upsertOrderRecord(detail.order)
      }
      if (detail?.items) {
        this.orderItemsByOrderId[orderId] = detail.items
      }
      if (detail?.payment) {
        this.paymentByOrderId[orderId] = detail.payment
        this.upsertPaymentRecord(detail.payment)
      }
      return detail
    },
    async shipOrder(orderId) {
      const order = await apiRequest(`/admin/orders/${orderId}/ship`, { method: "POST" })
      if (order) {
        this.upsertOrderRecord(order)
      }
      return order
    },
    async completeOrder(orderId) {
      const order = await apiRequest(`/admin/orders/${orderId}/complete`, { method: "POST" })
      if (order) {
        this.upsertOrderRecord(order)
      }
      return order
    },
    async cancelOrder(orderId) {
      const order = await apiRequest(`/admin/orders/${orderId}/cancel`, { method: "POST" })
      if (order) {
        this.upsertOrderRecord(order)
      }
      return order
    },
    async refundOrder(orderId) {
      const order = await apiRequest(`/admin/orders/${orderId}/refund`, { method: "POST" })
      if (order) {
        this.upsertOrderRecord(order)
      }
      await this.fetchOrderDetail(orderId)
      return order
    },
    async fetchPayments(params) {
      const payments = await fetchAllPages("/admin/payments", { params })
      this.payments = payments
      payments.forEach((payment) => {
        if (payment.order_id) {
          this.paymentByOrderId[payment.order_id] = payment
        }
      })
      return payments
    },
    async fetchReviews(params) {
      const reviews = await fetchAllPages("/admin/reviews", { params })
      this.reviews = reviews
      return reviews
    },
    async updateReviewStatus(reviewId, status) {
      const review = await apiRequest(`/admin/reviews/${reviewId}/status`, {
        method: "PATCH",
        data: { status },
      })
      if (review) {
        this.upsertReviewRecord(review)
      }
      return review
    },
    async replyReview(reviewId, replyContent) {
      const review = await apiRequest(`/admin/reviews/${reviewId}/reply`, {
        method: "POST",
        data: { reply_content: replyContent },
      })
      if (review) {
        this.upsertReviewRecord(review)
      }
      return review
    },
  },
})
