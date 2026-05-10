import { defineStore } from "pinia"
import { apiRequest, fetchAllPages } from "@/utils/request"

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

export const useCatalogStore = defineStore("catalog", {
  state: () => ({
    categories: [],
    items: [],
    itemImagesByItem: {},
    itemSpecsByItem: {},
  }),
  getters: {
    activeCategories: (state) => state.categories.filter((item) => item.is_deleted === 0),
    categoryTree() {
      return buildTree(this.activeCategories)
    },
    getCategoryById: (state) => (categoryId) =>
      state.categories.find((item) => item.id === Number(categoryId)),
    getItemById: (state) => (itemId) =>
      state.items.find((item) => item.id === Number(itemId)),
    getImagesByItem: (state) => (itemId) => {
      const images = state.itemImagesByItem[itemId] || []
      return [...images].sort((a, b) => a.sort_order - b.sort_order)
    },
    getSpecsByItem: (state) => (itemId) => state.itemSpecsByItem[itemId] || [],
    getSpecById: (state) => (specId) => {
      const entries = Object.values(state.itemSpecsByItem)
      for (const specs of entries) {
        const found = specs.find((spec) => spec.id === Number(specId))
        if (found) return found
      }
      return null
    },
  },
  actions: {
    async fetchCategories(params) {
      const categories = await fetchAllPages("/admin/categories", { params })
      this.categories = categories
      return categories
    },
    async fetchItems(params) {
      const items = await fetchAllPages("/admin/items", { params })
      this.items = items
      return items
    },
    upsertItemRecord(item) {
      const index = this.items.findIndex((entry) => entry.id === item.id)
      if (index >= 0) {
        this.items.splice(index, 1, item)
      } else {
        this.items.unshift(item)
      }
    },
    async fetchItemDetail(itemId) {
      const item = await apiRequest(`/admin/items/${itemId}`)
      if (item) {
        this.upsertItemRecord(item)
      }
      return item
    },
    async addCategory(payload) {
      const category = await apiRequest("/admin/categories", { method: "POST", data: payload })
      if (category) {
        const index = this.categories.findIndex((entry) => entry.id === category.id)
        if (index >= 0) {
          this.categories.splice(index, 1, category)
        } else {
          this.categories.push(category)
        }
      }
      return category
    },
    async updateCategory(categoryId, patch) {
      const category = await apiRequest(`/admin/categories/${categoryId}`, {
        method: "PUT",
        data: patch,
      })
      if (category) {
        const index = this.categories.findIndex((entry) => entry.id === category.id)
        if (index >= 0) {
          this.categories.splice(index, 1, category)
        }
      }
      return category
    },
    async removeCategory(categoryId) {
      const category = await apiRequest(`/admin/categories/${categoryId}`, {
        method: "DELETE",
      })
      if (category) {
        const index = this.categories.findIndex((entry) => entry.id === category.id)
        if (index >= 0) {
          this.categories.splice(index, 1, category)
        }
      }
      return category
    },
    async addItem(payload) {
      const item = await apiRequest("/admin/items", { method: "POST", data: payload })
      if (item) {
        this.upsertItemRecord(item)
      }
      return item
    },
    async updateItem(itemId, patch) {
      const item = await apiRequest(`/admin/items/${itemId}`, {
        method: "PUT",
        data: patch,
      })
      if (item) {
        this.upsertItemRecord(item)
      }
      return item
    },
    async removeItem(itemId) {
      const item = await apiRequest(`/admin/items/${itemId}`, {
        method: "DELETE",
      })
      if (item) {
        this.upsertItemRecord(item)
      }
      return item
    },
    async fetchItemImages(itemId) {
      const images = await fetchAllPages(`/admin/items/${itemId}/images`)
      this.itemImagesByItem[itemId] = images
      return images
    },
    async addItemImage(itemId, payload) {
      const image = await apiRequest(`/admin/items/${itemId}/images`, {
        method: "POST",
        data: payload,
      })
      if (image) {
        const list = this.itemImagesByItem[itemId] || []
        const index = list.findIndex((entry) => entry.id === image.id)
        if (index >= 0) {
          list.splice(index, 1, image)
        } else {
          list.push(image)
        }
        if (image.is_main) {
          list.forEach((entry) => {
            entry.is_main = entry.id === image.id ? 1 : 0
          })
          const item = this.items.find((entry) => entry.id === Number(itemId))
          if (item) {
            item.main_image = image.image_url
          }
        }
        this.itemImagesByItem[itemId] = list
      }
      return image
    },
    async updateItemImage(imageId, payload) {
      const image = await apiRequest(`/admin/items/images/${imageId}`, {
        method: "PUT",
        data: payload,
      })
      if (image) {
        const list = this.itemImagesByItem[image.item_id] || []
        const index = list.findIndex((entry) => entry.id === image.id)
        if (index >= 0) {
          list.splice(index, 1, image)
        } else {
          list.push(image)
        }
        if (image.is_main) {
          list.forEach((entry) => {
            entry.is_main = entry.id === image.id ? 1 : 0
          })
          const item = this.items.find((entry) => entry.id === image.item_id)
          if (item) {
            item.main_image = image.image_url
          }
        }
        this.itemImagesByItem[image.item_id] = list
      }
      return image
    },
    async removeItemImage(imageId) {
      const image = await apiRequest(`/admin/items/images/${imageId}`, {
        method: "DELETE",
      })
      if (image) {
        const list = this.itemImagesByItem[image.item_id] || []
        this.itemImagesByItem[image.item_id] = list.filter((entry) => entry.id !== image.id)
      }
      return image
    },
    async setMainImage(itemId, image) {
      if (!image) return null
      const payload = {
        image_url: image.image_url,
        sort_order: image.sort_order || 0,
        is_main: true,
      }
      return this.updateItemImage(image.id, payload)
    },
    async fetchItemSpecs(itemId) {
      const specs = await fetchAllPages(`/admin/items/${itemId}/specs`)
      this.itemSpecsByItem[itemId] = specs
      return specs
    },
    async addItemSpec(itemId, payload) {
      const spec = await apiRequest(`/admin/items/${itemId}/specs`, {
        method: "POST",
        data: payload,
      })
      if (spec) {
        const list = this.itemSpecsByItem[itemId] || []
        const index = list.findIndex((entry) => entry.id === spec.id)
        if (index >= 0) {
          list.splice(index, 1, spec)
        } else {
          list.push(spec)
        }
        this.itemSpecsByItem[itemId] = list
      }
      return spec
    },
    async updateItemSpec(specId, payload) {
      const spec = await apiRequest(`/admin/items/specs/${specId}`, {
        method: "PUT",
        data: payload,
      })
      if (spec) {
        const list = this.itemSpecsByItem[spec.item_id] || []
        const index = list.findIndex((entry) => entry.id === spec.id)
        if (index >= 0) {
          list.splice(index, 1, spec)
        } else {
          list.push(spec)
        }
        this.itemSpecsByItem[spec.item_id] = list
      }
      return spec
    },
    async removeItemSpec(specId) {
      const spec = await apiRequest(`/admin/items/specs/${specId}`, {
        method: "DELETE",
      })
      if (spec) {
        const list = this.itemSpecsByItem[spec.item_id] || []
        this.itemSpecsByItem[spec.item_id] = list.filter((entry) => entry.id !== spec.id)
      }
      return spec
    },
  },
})
