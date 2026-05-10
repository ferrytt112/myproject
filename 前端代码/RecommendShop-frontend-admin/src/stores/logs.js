import { defineStore } from "pinia"
import { fetchAllPages } from "@/utils/request"

export const useLogStore = defineStore("logs", {
  state: () => ({
    logs: [],
  }),
  getters: {
    latestLogs: (state) =>
      [...state.logs].sort((a, b) => new Date(b.created_at) - new Date(a.created_at)),
  },
  actions: {
    async fetchLogs(params) {
      const logs = await fetchAllPages("/admin/logs", { params })
      this.logs = logs
      return logs
    },
  },
})
