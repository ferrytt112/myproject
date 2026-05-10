<template>
  <transition name="toast-fade">
    <div v-if="toast.visible" class="app-toast" :class="`toast-${toast.type}`" role="status" aria-live="polite">
      {{ toast.message }}
    </div>
  </transition>
</template>

<script setup>
import { useToastStore } from "@/stores/toast"

const toast = useToastStore()
</script>

<style scoped>
.app-toast {
  position: fixed;
  top: 18px;
  right: 18px;
  max-width: min(360px, calc(100vw - 24px));
  min-height: 42px;
  padding: 10px 14px;
  border-radius: 12px;
  border: 1px solid var(--color-border-strong);
  box-shadow: var(--shadow-md);
  background: #ffffff;
  color: var(--color-text);
  font-size: 13px;
  font-weight: 600;
  z-index: 1400;
  display: flex;
  align-items: center;
}

.toast-success {
  border-color: #9adfbe;
  color: #036d44;
  background: #ecfdf5;
}

.toast-warning {
  border-color: #f2d39a;
  color: #9a4f00;
  background: #fffbeb;
}

.toast-error {
  border-color: #fecaca;
  color: #991b1b;
  background: #fef2f2;
}

.toast-fade-enter-active,
.toast-fade-leave-active {
  transition: opacity var(--transition-normal), transform var(--transition-normal);
}

.toast-fade-enter-from,
.toast-fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>
