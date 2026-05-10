<template>
  <div class="stat-card">
    <div v-if="icon" class="stat-icon" :style="{ backgroundColor: iconBg, color: iconColor }">
      <el-icon><component :is="icon" /></el-icon>
    </div>
    <div class="stat-info">
      <div class="stat-label">{{ label }}</div>
      <div class="stat-value">{{ value }}</div>
      <div v-if="trend" class="stat-trend" :class="trendClass">
        <el-icon v-if="isTrendUp"><CaretTop /></el-icon>
        <el-icon v-else-if="isTrendDown"><CaretBottom /></el-icon>
        {{ trend }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue"
import { CaretTop, CaretBottom } from "@element-plus/icons-vue"

const props = defineProps({
  label: { type: String, required: true },
  value: { type: [String, Number], required: true },
  trend: { type: String, default: "" },
  icon: { type: Object, default: null },
  iconBg: { type: String, default: "var(--admin-primary-light)" },
  iconColor: { type: String, default: "var(--admin-primary)" },
})

const isTrendUp = computed(() => props.trend.includes("+"))
const isTrendDown = computed(() => props.trend.includes("-"))
const trendClass = computed(() => {
  if (isTrendUp.value) return "trend-up"
  if (isTrendDown.value) return "trend-down"
  return ""
})
</script>