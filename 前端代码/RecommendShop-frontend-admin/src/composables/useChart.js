import { onBeforeUnmount, onMounted, ref, watch } from "vue"
import * as echarts from "echarts"

export const useChart = (optionsRef) => {
  const chartRef = ref(null)
  let instance = null

  const resize = () => {
    if (instance) instance.resize()
  }

  const init = () => {
    if (!chartRef.value) return
    instance = echarts.init(chartRef.value)
    if (optionsRef.value) {
      instance.setOption(optionsRef.value)
    }
  }

  onMounted(() => {
    init()
    window.addEventListener("resize", resize)
  })

  watch(
    optionsRef,
    (value) => {
      if (instance && value) {
        instance.setOption(value)
      }
    },
    { deep: true },
  )

  onBeforeUnmount(() => {
    window.removeEventListener("resize", resize)
    if (instance) {
      instance.dispose()
      instance = null
    }
  })

  return { chartRef }
}
