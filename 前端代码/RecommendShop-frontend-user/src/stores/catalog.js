import { defineStore } from "pinia"
import { apiRequest, fetchAllPages } from "@/utils/request"
import { normalizeCategoryIcon, normalizeImageRecord, normalizeItemImages } from "@/utils/media"

const buildTree = (categories) => {
  const map = new Map()
  categories.forEach((category) => map.set(category.id, { ...category, children: [] }))
  const roots = []
  map.forEach((category) => {
    if (category.parent_id && map.has(category.parent_id)) {
      map.get(category.parent_id).children.push(category)
    } else {
      roots.push(category)
    }
  })
  map.forEach((category) => {
    category.children.sort((a, b) => a.sort_order - b.sort_order)
  })
  return roots.sort((a, b) => a.sort_order - b.sort_order)
}

const getDescendantIds = (categories, categoryId) => {
  const children = categories.filter((item) => item.parent_id === categoryId)
  const ids = children.map((item) => item.id)
  children.forEach((child) => {
    ids.push(...getDescendantIds(categories, child.id))
  })
  return ids
}

export const useCatalogStore = defineStore("catalog", {
  state: () => ({
    categories: [],
    items: [],
    itemImages: [],
    itemSpecs: [],
  }),
  getters: {
    categoryTree: (state) => buildTree(state.categories.filter((item) => item.status === 1)),
    topCategories: (state) =>
      state.categories
        .filter((item) => item.level === 1 && item.status === 1)
        .sort((a, b) => a.sort_order - b.sort_order),
    getCategoryById: (state) => (id) => state.categories.find((item) => item.id === Number(id)),
    getItemById: (state) => (id) => state.items.find((item) => item.id === Number(id)),
    getImagesByItem: (state) => (itemId) =>
      state.itemImages
        .filter((image) => image.item_id === Number(itemId))
        .sort((a, b) => a.sort_order - b.sort_order),
    getSpecsByItem: (state) => (itemId) =>
      state.itemSpecs.filter((spec) => spec.item_id === Number(itemId)),
    getItemsByCategory: (state) => (categoryId) => {
      const category = state.categories.find((item) => item.id === Number(categoryId))
      if (!category) return []
      const ids = [category.id, ...getDescendantIds(state.categories, category.id)]
      return state.items.filter((item) => ids.includes(item.category_id) && item.status === 1)
    },
    activeItems: (state) => state.items.filter((item) => item.status === 1 && !item.is_deleted),
  },
  actions: {
    async fetchCatalog() {
      try {
        const [categories, items] = await Promise.all([
          fetchAllPages("/categories"),
          fetchAllPages("/items"),
        ])
        this.categories = categories.map(normalizeCategoryIcon)
        this.items = items.map(normalizeItemImages)
        return { ok: true }
      } catch (error) {
        this.categories = []
        this.items = []
        return { ok: false, message: error.message || "商品数据获取失败" }
      }
    },
    async ensureCatalog() {
      if (this.categories.length && this.items.length) return { ok: true }
      return this.fetchCatalog()
    },
    async fetchItemDetail(itemId) {
      try {
        const data = await apiRequest(`/items/${itemId}`)
        if (data?.item) {
          const normalized = normalizeItemImages(data.item)
          const index = this.items.findIndex((item) => item.id === normalized.id)
          if (index >= 0) {
            this.items[index] = normalized
          } else {
            this.items.push(normalized)
          }
        }
        if (data?.images) {
          this.itemImages = this.itemImages.filter((image) => image.item_id !== itemId)
          this.itemImages.push(...data.images.map(normalizeImageRecord))
        }
        if (data?.specs) {
          this.itemSpecs = this.itemSpecs.filter((spec) => spec.item_id !== itemId)
          this.itemSpecs.push(...data.specs)
        }
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "商品详情获取失败" }
      }
    },
    async searchItems(keyword) {
      try {
        const data = await apiRequest("/items", {
          params: { keyword, page_size: 100 },
        })
        const items = data?.items || []
        const normalized = items.map(normalizeItemImages)
        normalized.forEach((entry) => {
          const index = this.items.findIndex((item) => item.id === entry.id)
          if (index >= 0) {
            this.items[index] = entry
          } else {
            this.items.push(entry)
          }
        })
        return { ok: true, data: normalized }
      } catch (error) {
        return { ok: false, message: error.message || "商品搜索失败", data: [] }
      }
    },
    updateStock(itemId, quantity) {
      const target = this.items.find((item) => item.id === Number(itemId))
      if (!target) return
      target.stock = Math.max(0, target.stock - quantity)
      target.sales += quantity
    },
    async increaseViewCount(itemId) {
      try {
        const data = await apiRequest(`/items/${itemId}/view`, { method: "POST" })
        if (data) {
          const normalized = normalizeItemImages(data)
          const index = this.items.findIndex((item) => item.id === normalized.id)
          if (index >= 0) {
            this.items[index] = { ...this.items[index], ...normalized }
          } else {
            this.items.push(normalized)
          }
        }
      } catch (error) {
        // noop: view count failure should not block UI
      }
    },
  },
})
