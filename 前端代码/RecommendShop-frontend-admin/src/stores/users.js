import { defineStore } from "pinia"
import { apiRequest, fetchAllPages } from "@/utils/request"

export const useUserStore = defineStore("users", {
  state: () => ({
    users: [],
    addressesByUser: {},
    cartByUser: {},
    favoritesByUser: {},
    behaviorsByUser: {},
  }),
  getters: {
    activeUsers: (state) => state.users.filter((user) => user.is_deleted === 0),
    getUserById: (state) => (userId) =>
      state.users.find((user) => user.id === Number(userId)),
    getAddressesByUser: (state) => (userId) => state.addressesByUser[userId] || [],
    getCartByUser: (state) => (userId) => state.cartByUser[userId] || [],
    getFavoritesByUser: (state) => (userId) => state.favoritesByUser[userId] || [],
    getBehaviorsByUser: (state) => (userId) => state.behaviorsByUser[userId] || [],
  },
  actions: {
    upsertUserRecord(user) {
      const index = this.users.findIndex((item) => item.id === user.id)
      if (index >= 0) {
        this.users.splice(index, 1, user)
      } else {
        this.users.unshift(user)
      }
    },
    async fetchUsers(params) {
      const users = await fetchAllPages("/admin/users", { params })
      this.users = users
      return users
    },
    async fetchUserDetail(userId) {
      const user = await apiRequest(`/admin/users/${userId}`)
      if (user) {
        this.upsertUserRecord(user)
      }
      return user
    },
    async addUser(payload) {
      const user = await apiRequest("/admin/users", { method: "POST", data: payload })
      if (user) {
        this.upsertUserRecord(user)
      }
      return user
    },
    async updateUser(userId, patch) {
      const user = await apiRequest(`/admin/users/${userId}`, {
        method: "PUT",
        data: patch,
      })
      if (user) {
        this.upsertUserRecord(user)
      }
      return user
    },
    async toggleUserStatus(userId) {
      const user = await apiRequest(`/admin/users/${userId}/status`, { method: "PATCH" })
      if (user) {
        this.upsertUserRecord(user)
      }
      return user
    },
    async removeUser(userId) {
      const user = await apiRequest(`/admin/users/${userId}`, { method: "DELETE" })
      if (user) {
        this.upsertUserRecord(user)
      }
      return user
    },
    async fetchUserAddresses(userId) {
      const addresses = await fetchAllPages(`/admin/users/${userId}/addresses`)
      this.addressesByUser[userId] = addresses
      return addresses
    },
    async addAddress(userId, payload) {
      const address = await apiRequest(`/admin/users/${userId}/addresses`, {
        method: "POST",
        data: payload,
      })
      if (address) {
        const list = this.addressesByUser[userId] || []
        const index = list.findIndex((item) => item.id === address.id)
        if (index >= 0) {
          list.splice(index, 1, address)
        } else {
          list.unshift(address)
        }
        this.addressesByUser[userId] = list
      }
      return address
    },
    async updateAddress(userId, addressId, patch) {
      const address = await apiRequest(`/admin/users/${userId}/addresses/${addressId}`, {
        method: "PUT",
        data: patch,
      })
      if (address) {
        const list = this.addressesByUser[userId] || []
        const index = list.findIndex((item) => item.id === address.id)
        if (index >= 0) {
          list.splice(index, 1, address)
        } else {
          list.unshift(address)
        }
        this.addressesByUser[userId] = list
      }
      return address
    },
    async removeAddress(userId, addressId) {
      const address = await apiRequest(`/admin/users/${userId}/addresses/${addressId}`, {
        method: "DELETE",
      })
      if (address) {
        const list = this.addressesByUser[userId] || []
        this.addressesByUser[userId] = list.filter((item) => item.id !== address.id)
      }
      return address
    },
    async fetchUserCart(userId) {
      const items = await fetchAllPages(`/admin/users/${userId}/cart`)
      this.cartByUser[userId] = items
      return items
    },
    async fetchUserBehaviors(userId) {
      const behaviors = await fetchAllPages(`/admin/users/${userId}/behaviors`)
      this.behaviorsByUser[userId] = behaviors
      return behaviors
    },
    async fetchUserFavorites(userId) {
      const favorites = await fetchAllPages(`/admin/users/${userId}/favorites`)
      this.favoritesByUser[userId] = favorites
      return favorites
    },
  },
})
