import { defineStore } from "pinia"
import { apiRequest, fetchAllPages } from "@/utils/request"
import { clearStoredToken, getStoredToken, setStoredToken } from "@/utils/auth"

export const useAdminStore = defineStore("admin", {
  state: () => ({
    admins: [],
    currentAdmin: null,
    token: getStoredToken(),
    profileLoaded: false,
  }),
  getters: {
    activeAdmins: (state) => state.admins.filter((admin) => admin.is_deleted === 0),
    isLoggedIn: (state) => Boolean(state.token),
  },
  actions: {
    async login({ username, password, remember }) {
      try {
        const data = await apiRequest("/admin/auth/login", {
          method: "POST",
          data: { username, password },
        })
        this.token = data?.token || ""
        setStoredToken(this.token, remember !== false)
        this.currentAdmin = data?.admin || null
        this.profileLoaded = true
        return { ok: true }
      } catch (error) {
        return { ok: false, message: error.message }
      }
    },
    logout() {
      clearStoredToken()
      this.token = ""
      this.currentAdmin = null
      this.profileLoaded = false
    },
    async fetchProfile() {
      if (!this.token) {
        this.currentAdmin = null
        this.profileLoaded = true
        return null
      }
      try {
        const data = await apiRequest("/admin/auth/me")
        this.currentAdmin = data
        this.profileLoaded = true
        return data
      } catch (error) {
        this.logout()
        return null
      }
    },
    async fetchAdmins() {
      const admins = await fetchAllPages("/admin/admins")
      this.admins = admins
      return admins
    },
    upsertAdminRecord(admin) {
      const index = this.admins.findIndex((item) => item.id === admin.id)
      if (index >= 0) {
        this.admins.splice(index, 1, admin)
      } else {
        this.admins.unshift(admin)
      }
      if (this.currentAdmin && this.currentAdmin.id === admin.id) {
        this.currentAdmin = admin
      }
    },
    async addAdmin(payload) {
      const admin = await apiRequest("/admin/admins", {
        method: "POST",
        data: payload,
      })
      if (admin) {
        this.upsertAdminRecord(admin)
      }
      return admin
    },
    async updateAdmin(adminId, patch) {
      const admin = await apiRequest(`/admin/admins/${adminId}`, {
        method: "PUT",
        data: patch,
      })
      if (admin) {
        this.upsertAdminRecord(admin)
      }
      return admin
    },
    async toggleStatus(adminId) {
      const admin = await apiRequest(`/admin/admins/${adminId}/status`, {
        method: "PATCH",
      })
      if (admin) {
        this.upsertAdminRecord(admin)
      }
      return admin
    },
    async resetPassword(adminId) {
      const admin = await apiRequest(`/admin/admins/${adminId}/reset`, {
        method: "POST",
      })
      if (admin) {
        this.upsertAdminRecord(admin)
      }
      return admin
    },
    async removeAdmin(adminId) {
      const admin = await apiRequest(`/admin/admins/${adminId}`, {
        method: "DELETE",
      })
      if (admin) {
        this.upsertAdminRecord(admin)
      }
      return admin
    },
  },
})
