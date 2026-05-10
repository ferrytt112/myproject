import { defineStore } from "pinia"
import { apiRequest, fetchAllPages } from "@/utils/request"
import { getStoredToken } from "@/utils/auth"
import { normalizeItemImages } from "@/utils/media"

export const useCartStore = defineStore("cart", {
  state: () => ({
    items: [],
  }),
  getters: {
    cartDetails: (state) => state.items,
    selectedItems() {
      return this.cartDetails.filter((item) => item.is_selected === 1)
    },
    totalCount() {
      return this.items.reduce((sum, item) => sum + item.quantity, 0)
    },
    selectedSummary() {
      const total = this.selectedItems.reduce((sum, item) => sum + item.subtotal, 0)
      return {
        count: this.selectedItems.reduce((sum, item) => sum + item.quantity, 0),
        total: Number(total.toFixed(2)),
      }
    },
    isAllSelected() {
      return this.items.length > 0 && this.items.every((item) => item.is_selected === 1)
    },
  },
  actions: {
    async fetchCart() {
      try {
        const items = await fetchAllPages("/cart")
        this.items = items.map((item) => ({
          ...item,
          product: item.product ? normalizeItemImages(item.product) : null,
        }))
        return { ok: true, data: this.items }
      } catch (error) {
        this.items = []
        return { ok: false, message: error.message || "购物车获取失败", data: [] }
      }
    },
    async addItem(itemId, specId, quantity = 1) {
      if (!getStoredToken()) return { ok: false, message: "请先登录" }
      try {
        const data = await apiRequest("/cart", {
          method: "POST",
          data: {
            item_id: itemId,
            item_spec_id: specId,
            quantity,
          },
        })
        const entry = {
          ...data,
          product: data?.product ? normalizeItemImages(data.product) : null,
        }
        const index = this.items.findIndex((item) => item.id === entry.id)
        if (index >= 0) {
          this.items[index] = entry
        } else {
          this.items.unshift(entry)
        }
        return { ok: true }
      } catch (error) {
        return { ok: false, message: error.message || "加入购物车失败" }
      }
    },
    async updateQuantity(cartId, quantity) {
      try {
        const data = await apiRequest(`/cart/${cartId}`, {
          method: "PUT",
          data: { quantity },
        })
        const entry = {
          ...data,
          product: data?.product ? normalizeItemImages(data.product) : null,
        }
        const index = this.items.findIndex((item) => item.id === cartId)
        if (index >= 0) {
          this.items[index] = entry
        }
        return { ok: true, data: entry }
      } catch (error) {
        return { ok: false, message: error.message || "数量更新失败" }
      }
    },
    async toggleSelection(cartId) {
      try {
        const target = this.items.find((item) => item.id === cartId)
        const nextValue = target ? target.is_selected !== 1 : true
        const data = await apiRequest(`/cart/${cartId}/select`, {
          method: "PATCH",
          data: { selected: nextValue },
        })
        const entry = {
          ...data,
          product: data?.product ? normalizeItemImages(data.product) : null,
        }
        const index = this.items.findIndex((item) => item.id === cartId)
        if (index >= 0) {
          this.items[index] = entry
        }
        return { ok: true, data: entry }
      } catch (error) {
        return { ok: false, message: error.message || "选择状态更新失败" }
      }
    },
    async toggleSelectAll(value) {
      try {
        await apiRequest("/cart/select-all", {
          method: "PATCH",
          data: { selected: value },
        })
        this.items = this.items.map((item) => ({
          ...item,
          is_selected: value ? 1 : 0,
        }))
        return { ok: true }
      } catch (error) {
        return { ok: false, message: error.message || "全选更新失败" }
      }
    },
    async removeItem(cartId) {
      try {
        await apiRequest(`/cart/${cartId}`, { method: "DELETE" })
        this.items = this.items.filter((item) => item.id !== cartId)
        return { ok: true }
      } catch (error) {
        return { ok: false, message: error.message || "删除失败" }
      }
    },
    async clearSelected() {
      try {
        await apiRequest("/cart/selected", { method: "DELETE" })
        this.items = this.items.filter((item) => item.is_selected !== 1)
        return { ok: true }
      } catch (error) {
        return { ok: false, message: error.message || "清空已选失败" }
      }
    },
    reset() {
      this.items = []
    },
  },
})
