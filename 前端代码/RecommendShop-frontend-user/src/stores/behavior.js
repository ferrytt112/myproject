import { defineStore } from "pinia"
import { apiRequest, fetchAllPages } from "@/utils/request"
import { getStoredToken } from "@/utils/auth"
import { normalizeItemImages } from "@/utils/media"

export const useBehaviorStore = defineStore("behavior", {
  state: () => ({
    behaviors: [],
    favorites: [],
    recommendations: [],
  }),
  getters: {
    userBehaviors: (state) =>
      [...state.behaviors].sort((a, b) => new Date(b.created_at) - new Date(a.created_at)),
    favoriteItems: (state) => state.favorites,
    isFavorite: (state) => (itemId) =>
      state.favorites.some((fav) => fav.item_id === itemId),
    recommendationItems: (state) => state.recommendations,
  },
  actions: {
    async fetchBehaviors() {
      if (!getStoredToken()) return { ok: false, message: "请先登录", data: [] }
      try {
        const items = await fetchAllPages("/behaviors")
        this.behaviors = items
        return { ok: true, data: items }
      } catch (error) {
        this.behaviors = []
        return { ok: false, message: error.message || "行为记录获取失败", data: [] }
      }
    },
    async fetchFavorites() {
      if (!getStoredToken()) return { ok: false, message: "请先登录", data: [] }
      try {
        const items = await fetchAllPages("/behaviors/favorites")
        this.favorites = items
        return { ok: true, data: items }
      } catch (error) {
        this.favorites = []
        return { ok: false, message: error.message || "收藏列表获取失败", data: [] }
      }
    },
    async fetchRecommendations(limit = 12) {
      if (!getStoredToken()) return { ok: false, message: "请先登录", data: [] }
      try {
        const data = await apiRequest("/behaviors/recommendations", {
          params: { limit },
        })
        const items = (data?.items || []).map(normalizeItemImages)
        this.recommendations = items
        return { ok: true, data: items }
      } catch (error) {
        this.recommendations = []
        return { ok: false, message: error.message || "推荐获取失败", data: [] }
      }
    },
    async logBehavior(payload) {
      if (!getStoredToken()) return { ok: false, message: "请先登录" }
      try {
        const data = await apiRequest("/behaviors", {
          method: "POST",
          data: payload,
        })
        if (data) {
          this.behaviors.unshift(data)
        }
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "行为记录失败" }
      }
    },
    async toggleFavorite(itemId) {
      if (!getStoredToken()) return { ok: false, message: "请先登录" }
      try {
        const data = await apiRequest("/behaviors/favorites", {
          method: "POST",
          data: { item_id: itemId },
        })
        const action = data ? "added" : "removed"
        if (!data) {
          this.favorites = this.favorites.filter((fav) => fav.item_id !== itemId)
        } else {
          const index = this.favorites.findIndex((fav) => fav.id === data.id)
          if (index >= 0) {
            this.favorites[index] = data
          } else {
            this.favorites.unshift(data)
          }
        }
        return { ok: true, action }
      } catch (error) {
        return { ok: false, message: error.message || "收藏失败" }
      }
    },
    reset() {
      this.behaviors = []
      this.favorites = []
      this.recommendations = []
    },
  },
})
