import { defineStore } from "pinia"
import { apiRequest, fetchAllPages } from "@/utils/request"
import { clearStoredToken, getStoredToken, setStoredToken } from "@/utils/auth"
import { useBehaviorStore } from "@/stores/behavior"
import { useCartStore } from "@/stores/cart"
import { useOrdersStore } from "@/stores/orders"

export const useUserStore = defineStore("user", {
  state: () => ({
    token: getStoredToken(),
    currentUser: null,
    addresses: [],
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    userAddresses: (state) => state.addresses.filter((address) => address.is_deleted === 0),
    defaultAddress() {
      return this.userAddresses.find((address) => address.is_default === 1) || this.userAddresses[0]
    },
  },
  actions: {
    async loadSession() {
      if (!this.token) return
      try {
        const profile = await this.fetchProfile()
        if (!profile) {
          this.logout()
          return
        }
        const ordersStore = useOrdersStore()
        ordersStore.setCurrentUserId(this.currentUser?.id)
        await this.fetchAddresses()
        await this.loadUserData()
      } catch (error) {
        this.logout()
      }
    },
    async login({ username, password }) {
      try {
        const data = await apiRequest("/auth/login", {
          method: "POST",
          data: { username, password },
        })
        setStoredToken(data.token)
        this.token = data.token
        this.currentUser = data.user
        const ordersStore = useOrdersStore()
        ordersStore.setCurrentUserId(data.user?.id)
        await this.fetchAddresses()
        await this.loadUserData()
        return { ok: true }
      } catch (error) {
        return { ok: false, message: error.message || "登录失败" }
      }
    },
    async register(payload) {
      try {
        const data = await apiRequest("/auth/register", {
          method: "POST",
          data: payload,
        })
        setStoredToken(data.token)
        this.token = data.token
        this.currentUser = data.user
        const ordersStore = useOrdersStore()
        ordersStore.setCurrentUserId(data.user?.id)
        await this.fetchAddresses()
        await this.loadUserData()
        return { ok: true }
      } catch (error) {
        return { ok: false, message: error.message || "注册失败" }
      }
    },
    logout() {
      clearStoredToken()
      this.token = ""
      this.currentUser = null
      this.addresses = []
      const cartStore = useCartStore()
      const behaviorStore = useBehaviorStore()
      const ordersStore = useOrdersStore()
      cartStore.reset()
      behaviorStore.reset()
      ordersStore.setCurrentUserId(null)
      ordersStore.reset()
    },
    async fetchProfile() {
      try {
        const data = await apiRequest("/users/me")
        this.currentUser = data
        return data
      } catch (error) {
        return null
      }
    },
    async loadUserData() {
      if (!this.token) return
      const cartStore = useCartStore()
      const behaviorStore = useBehaviorStore()
      const ordersStore = useOrdersStore()
      await Promise.allSettled([
        cartStore.fetchCart(),
        behaviorStore.fetchBehaviors(),
        behaviorStore.fetchFavorites(),
        ordersStore.fetchOrders(),
        ordersStore.fetchUserReviews(),
      ])
    },
    async updateProfile(patch) {
      try {
        const data = await apiRequest("/users/me", {
          method: "PUT",
          data: patch,
        })
        this.currentUser = data
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "资料更新失败" }
      }
    },
    async fetchAddresses() {
      try {
        const items = await fetchAllPages("/users/me/addresses")
        this.addresses = items
        return { ok: true, data: items }
      } catch (error) {
        this.addresses = []
        return { ok: false, message: error.message || "地址获取失败", data: [] }
      }
    },
    async addAddress(payload) {
      try {
        const data = await apiRequest("/users/me/addresses", {
          method: "POST",
          data: payload,
        })
        await this.fetchAddresses()
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "地址保存失败" }
      }
    },
    async updateAddress(addressId, payload) {
      try {
        const data = await apiRequest(`/users/me/addresses/${addressId}`, {
          method: "PUT",
          data: payload,
        })
        await this.fetchAddresses()
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "地址更新失败" }
      }
    },
    async removeAddress(addressId) {
      try {
        const data = await apiRequest(`/users/me/addresses/${addressId}`, {
          method: "DELETE",
        })
        await this.fetchAddresses()
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "地址删除失败" }
      }
    },
    async setDefaultAddress(addressId) {
      try {
        const data = await apiRequest(`/users/me/addresses/${addressId}/default`, {
          method: "PATCH",
        })
        await this.fetchAddresses()
        return { ok: true, data }
      } catch (error) {
        return { ok: false, message: error.message || "默认地址设置失败" }
      }
    },
  },
})
