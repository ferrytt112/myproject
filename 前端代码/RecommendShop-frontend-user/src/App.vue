<template>
  <div class="app-shell">
    <AppHeader />
    <main class="main-content">
      <router-view />
    </main>
    <AppFooter />
    <AppToast />
  </div>
</template>

<script setup>
import { onMounted } from "vue"
import AppHeader from "@/components/AppHeader.vue"
import AppFooter from "@/components/AppFooter.vue"
import AppToast from "@/components/AppToast.vue"
import { useCatalogStore } from "@/stores/catalog"
import { useUserStore } from "@/stores/user"
import { useToastStore } from "@/stores/toast"

const catalogStore = useCatalogStore()
const userStore = useUserStore()
const toast = useToastStore()

onMounted(async () => {
  const result = await catalogStore.ensureCatalog()
  if (result?.ok === false) {
    toast.show(result.message || "商品数据加载失败", { type: "error" })
  }
  await userStore.loadSession()
})
</script>
