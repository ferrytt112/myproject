<template>
  <div class="page">
    <div class="container">
      <section class="card section search-header">
        <div>
          <h2>搜索结果</h2>
          <p>关键词：{{ keyword || "-" }}</p>
        </div>
        <div class="history">
          <span>搜索历史：</span>
          <button v-for="word in searchHistory" :key="word" class="badge" @click="search(word)">
            {{ word }}
          </button>
        </div>
      </section>

      <section class="section">
        <div v-if="results.length" class="grid grid-3">
          <ItemCard v-for="item in results" :key="item.id" :item="item" />
        </div>
        <EmptyState v-else message="没有找到相关商品" />
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from "vue"
import { useRoute, useRouter } from "vue-router"
import { useCatalogStore } from "@/stores/catalog"
import { useBehaviorStore } from "@/stores/behavior"
import { useToastStore } from "@/stores/toast"
import ItemCard from "@/components/ItemCard.vue"
import EmptyState from "@/components/EmptyState.vue"

const route = useRoute()
const router = useRouter()
const catalogStore = useCatalogStore()
const behaviorStore = useBehaviorStore()
const toast = useToastStore()

const keyword = ref(route.query.q || "")
const results = ref([])

const searchHistory = computed(() => {
  const words = behaviorStore.userBehaviors
    .filter((item) => item.behavior_type === 5 && item.behavior_value)
    .map((item) => item.behavior_value)
  return [...new Set(words)].slice(0, 6)
})

const search = (value) => {
  router.push({ path: "/search", query: { q: value } })
}

const fetchResults = async (value) => {
  if (!value) {
    results.value = []
    return
  }
  const result = await catalogStore.searchItems(value)
  if (result?.ok === false) {
    toast.show(result.message || "搜索失败，请稍后再试", { type: "error" })
    results.value = []
    return
  }
  results.value = result.data
}

watch(
  () => route.query.q,
  async (value) => {
    keyword.value = value || ""
    await fetchResults(keyword.value)
  },
  { immediate: true },
)

onMounted(() => {
  behaviorStore.fetchBehaviors()
})
</script>

<style scoped>
.search-header {
  padding: 16px 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
}

.search-header h2 {
  font-size: 22px;
  margin-bottom: 4px;
}

.search-header p {
  font-size: 12px;
  color: var(--color-muted);
}

.history {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
  font-size: 12px;
  color: var(--color-muted);
}

.history .badge {
  background: #ffffff;
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
}

.history .badge:hover {
  border-color: var(--color-primary-200);
  color: var(--color-primary-700);
}

@media (max-width: 760px) {
  .search-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
