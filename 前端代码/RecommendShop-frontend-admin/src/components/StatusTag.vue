<template>
  <el-tag :type="tagType" effect="light" size="small">{{ label }}</el-tag>
</template>

<script setup>
import { computed } from "vue"
import { getOptionLabel, getOptionType } from "@/utils/lookup"

const props = defineProps({
  options: { type: Array, required: true },
  value: { type: [String, Number], required: true },
})

const label = computed(() => getOptionLabel(props.options, props.value))
const tagType = computed(() => getOptionType(props.options, props.value))
</script>
