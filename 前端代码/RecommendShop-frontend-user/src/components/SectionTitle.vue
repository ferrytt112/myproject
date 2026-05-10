<template>
  <div class="section-title">
    <div class="title-content">
      <h2>{{ title }}</h2>
      <p v-if="subtitle">{{ subtitle }}</p>
    </div>
    <div class="title-action">
      <slot />
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: "" },
})
</script>

<style scoped>
.section-title {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.title-content {
  min-width: 0;
}

h2 {
  font-size: 21px;
  font-weight: 800;
  color: var(--color-text);
  line-height: 1.25;
}

p {
  margin-top: 6px;
  font-size: 13px;
  color: var(--color-muted);
}

.title-action {
  flex-shrink: 0;
}

@media (max-width: 640px) {
  .section-title {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
