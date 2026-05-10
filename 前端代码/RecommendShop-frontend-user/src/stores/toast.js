import { defineStore } from "pinia"

let hideTimer

export const useToastStore = defineStore("toast", {
  state: () => ({
    message: "",
    type: "info",
    visible: false,
  }),
  actions: {
    show(message, { type = "info", duration = 2000 } = {}) {
      this.message = message
      this.type = type
      this.visible = true
      if (hideTimer) {
        clearTimeout(hideTimer)
      }
      if (duration > 0) {
        hideTimer = setTimeout(() => {
          this.visible = false
        }, duration)
      }
    },
    hide() {
      this.visible = false
      if (hideTimer) {
        clearTimeout(hideTimer)
        hideTimer = null
      }
    },
  },
})
