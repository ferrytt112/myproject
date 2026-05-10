<template>
  <div class="page">
    <div class="section-card">
      <div class="section-header">
        <div class="section-title">支付记录</div>
        <div class="table-actions">
          <el-button :icon="Refresh" @click="resetFilters">重置筛选</el-button>
        </div>
      </div>
      <div class="toolbar">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索支付流水/订单号..."
          :prefix-icon="Search"
          clearable
          style="width: 240px"
        />
        <el-select v-model="filters.status" placeholder="支付状态" clearable style="width: 140px">
          <el-option
            v-for="option in paymentStatusOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <el-select v-model="filters.payType" placeholder="支付方式" clearable style="width: 140px">
          <el-option v-for="option in payTypeOptions" :key="option.value" :label="option.label" :value="option.value" />
        </el-select>
      </div>
    </div>

    <div class="data-table-card">
      <el-table :data="filteredPayments" height="calc(100vh - 320px)" border stripe>
        <el-table-column prop="payment_no" label="支付流水号" width="180" align="center" />
        <el-table-column prop="order_no" label="关联订单号" width="180" align="center" />
        <el-table-column label="支付金额" width="120">
          <template #default="scope">
            <span style="font-weight: 700; color: var(--admin-danger);">
              {{ formatCurrency(scope.row.pay_amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="支付渠道" width="120" align="center">
          <template #default="scope">
            <el-tag size="small" effect="plain">{{ getPayTypeLabel(scope.row.pay_type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="支付状态" width="120" align="center">
          <template #default="scope">
            <StatusTag :options="paymentStatusOptions" :value="scope.row.pay_status" />
          </template>
        </el-table-column>
        <el-table-column label="交易完成时间" width="180">
          <template #default="scope">
            <span style="color: var(--admin-muted); font-size: 13px;">
              {{ formatDateTime(scope.row.pay_time) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="网关回调反馈" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            <span style="font-family: monospace; font-size: 12px;">{{ scope.row.callback_content || "无回调记录" }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from "vue"
import { ElMessage } from "element-plus"
import { Search, Refresh } from "@element-plus/icons-vue"
import { useOrderStore } from "@/stores/orders"
import StatusTag from "@/components/StatusTag.vue"
import { payTypeOptions, paymentStatusOptions } from "@/constants/options"
import { formatCurrency, formatDateTime } from "@/utils/format"
import { getOptionLabel } from "@/utils/lookup"

const orderStore = useOrderStore()

const fetchPayments = async () => {
  try {
    await orderStore.fetchPayments()
  } catch (error) {
    ElMessage.error(error.message || "支付记录获取失败")
  }
}

onMounted(fetchPayments)

const filters = reactive({
  keyword: "",
  status: "",
  payType: "",
})

const filteredPayments = computed(() =>
  orderStore.payments.filter((payment) => {
    const keywordMatched =
      !filters.keyword ||
      [payment.payment_no, payment.order_no]
        .filter(Boolean)
        .some((field) => field.includes(filters.keyword))
    const statusMatched = filters.status === "" || payment.pay_status === filters.status
    const typeMatched = filters.payType === "" || payment.pay_type === filters.payType
    return keywordMatched && statusMatched && typeMatched
  }),
)

const resetFilters = () => {
  filters.keyword = ""
  filters.status = ""
  filters.payType = ""
}

const getPayTypeLabel = (value) => getOptionLabel(payTypeOptions, value)
</script>
