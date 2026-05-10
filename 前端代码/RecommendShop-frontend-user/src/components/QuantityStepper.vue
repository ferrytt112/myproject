<template>
  <div class="stepper">
    <button class="btn-control" :disabled="modelValue <= 1" @click="decrease">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <line x1="5" y1="12" x2="19" y2="12" />
      </svg>
    </button>
    <input :value="modelValue" type="number" min="1" @input="onInput" @blur="onBlur" />
    <button class="btn-control" @click="increase">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <line x1="12" y1="5" x2="12" y2="19" />
        <line x1="5" y1="12" x2="19" y2="12" />
      </svg>
    </button>
  </div>
</template>

<script setup>
const props = defineProps({
  modelValue: { type: Number, default: 1 },
  min: { type: Number, default: 1 },
  max: { type: Number, default: 999 },
})

const emit = defineEmits(["update:modelValue"])

const clampValue = (value) => Math.min(props.max, Math.max(props.min, value))

const decrease = () => {
  emit("update:modelValue", Math.max(props.min, props.modelValue - 1))
}

const increase = () => {
  emit("update:modelValue", Math.min(props.max, props.modelValue + 1))
}

const onInput = (event) => {
  const raw = event.target.value
  if (raw === "") return
  const value = Number(raw)
  if (Number.isNaN(value)) return
  const nextValue = clampValue(Math.floor(value))
  if (nextValue !== value) {
    event.target.value = String(nextValue)
  }
  if (nextValue !== props.modelValue) {
    emit("update:modelValue", nextValue)
  }
}

const onBlur = (event) => {
  const value = Number(event.target.value)
  if (Number.isNaN(value)) {
    event.target.value = String(props.min)
    emit("update:modelValue", props.min)
    return
  }
  const nextValue = clampValue(Math.floor(value))
  event.target.value = String(nextValue)
  if (nextValue !== props.modelValue) {
    emit("update:modelValue", nextValue)
  }
}
</script>

<style scoped>
.stepper {
  display: inline-flex;
  align-items: center;
  border: 1px solid var(--color-border-strong);
  border-radius: var(--radius-sm);
  overflow: hidden;
  background: #ffffff;
}

.btn-control {
  width: 34px;
  height: 34px;
  background: var(--color-surface);
  color: var(--color-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: background var(--transition-fast), color var(--transition-fast);
}

.btn-control:hover:not(:disabled) {
  background: var(--color-primary-50);
  color: var(--color-primary);
}

.btn-control:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.btn-control svg {
  width: 15px;
  height: 15px;
}

input {
  width: 52px;
  height: 34px;
  border: none;
  border-left: 1px solid var(--color-border);
  border-right: 1px solid var(--color-border);
  border-radius: 0;
  text-align: center;
  padding: 0;
  font-size: 13px;
  font-weight: 700;
  box-shadow: none;
}

input:focus {
  box-shadow: none;
  background: #f9fbff;
}

input::-webkit-outer-spin-button,
input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

input[type="number"] {
  -moz-appearance: textfield;
}
</style>
