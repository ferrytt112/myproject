<template>
  <span class="status-badge" :class="[badgeClass, { 'with-dot': showDot }]">
    <span v-if="showDot" class="status-dot"></span>
    {{ meta.label }}
  </span>
</template>

<script setup>
import { computed } from "vue"
import { orderStatusMap } from "@/utils/format"

const props = defineProps({
  status: { type: [Number, String], required: true },
  map: { type: Object, default: () => orderStatusMap },
  showDot: { type: Boolean, default: true },
})

const meta = computed(() => props.map[props.status] || { label: "未知", type: "" })

const badgeClass = computed(() => {
  if (meta.value.type === "primary") return "status-primary"
  if (meta.value.type === "success") return "status-success"
  if (meta.value.type === "warning") return "status-warning"
  if (meta.value.type === "danger") return "status-danger"
  return "status-default"
})
</script>

<style scoped>
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 28px;
  padding: 0 10px;
  border-radius: 8px;
  border: 1px solid transparent;
  font-size: 12px;
  font-weight: 700;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: currentColor;
}

.status-primary {
  color: var(--color-primary-700);
  background: var(--color-primary-50);
  border-color: var(--color-primary-100);
}

.status-success {
  color: var(--color-success);
  background: var(--color-success-50);
  border-color: #b7ebd4;
}

.status-warning {
  color: var(--color-warning);
  background: var(--color-warning-50);
  border-color: #f5dba9;
}

.status-danger {
  color: var(--color-danger);
  background: var(--color-danger-50);
  border-color: #fecaca;
}

.status-default {
  color: var(--color-muted);
  background: var(--color-surface);
  border-color: var(--color-border);
}
</style>
