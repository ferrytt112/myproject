<template>
  <div class="page">
    <div class="section-card">
      <div class="section-header">
        <div class="section-title">订单列表</div>
        <div class="table-actions">
          <el-button :icon="Refresh" @click="resetFilters">重置筛选</el-button>
        </div>
      </div>
      <div class="toolbar">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索订单号/用户名..."
          :prefix-icon="Search"
          clearable
          style="width: 240px"
        />
        <el-select v-model="filters.status" placeholder="订单状态" clearable style="width: 140px">
          <el-option
            v-for="option in orderStatusOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <el-date-picker
          v-model="filters.range"
          type="daterange"
          range-separator="至"
          start-placeholder="下单起始"
          end-placeholder="下单截止"
          value-format="YYYY-MM-DD"
          style="width: 260px"
        />
      </div>
    </div>

    <div class="data-table-card">
      <el-table :data="filteredOrders" height="calc(100vh - 320px)" border stripe>
        <el-table-column prop="order_no" label="订单编号" width="180" align="center" />
        <el-table-column label="买家" width="140">
          <template #default="scope">
            <div style="font-weight: 500;">{{ getUserName(scope.row.user_id) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="支付金额" width="120">
          <template #default="scope">
            <span style="font-weight: 700; color: var(--admin-danger);">
              {{ formatCurrency(scope.row.pay_amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="120" align="center">
          <template #default="scope">
            <StatusTag :options="orderStatusOptions" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="180">
          <template #default="scope">
            <span style="color: var(--admin-muted); font-size: 13px;">
              {{ formatDateTime(scope.row.created_at) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="收货人" width="120" prop="receiver_name" />
        <el-table-column label="联系电话" width="130" prop="receiver_phone" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button size="small" :icon="View" @click="openDetail(scope.row)">详情</el-button>
              <el-dropdown trigger="click" style="margin-left: 8px;">
                <el-button size="small">管理<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item :disabled="scope.row.status !== 0" @click="openPay(scope.row)" :icon="Wallet">
                      后台支付
                    </el-dropdown-item>
                    <el-dropdown-item :disabled="scope.row.status !== 1" @click="shipOrder(scope.row)" :icon="Promotion">
                      确认发货
                    </el-dropdown-item>
                    <el-dropdown-item :disabled="scope.row.status !== 2" @click="completeOrder(scope.row)" :icon="CircleCheck">
                      确认完成
                    </el-dropdown-item>
                    <el-dropdown-item divided :disabled="scope.row.status !== 0" @click="cancelOrder(scope.row)" :icon="CircleClose">
                      取消订单
                    </el-dropdown-item>
                    <el-dropdown-item type="danger" :disabled="![1, 2].includes(scope.row.status)" @click="refundOrder(scope.row)" :icon="Money">
                      退款处理
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 订单详情抽屉 -->
    <el-drawer v-model="detailVisible" size="760px" title="订单全流程详情">
      <div v-if="selectedOrder" class="drawer-form" style="padding: 0 20px 30px;">
        <el-descriptions :column="2" border title="核心信息" style="margin-bottom: 24px;">
          <el-descriptions-item label="订单编号">{{ selectedOrder.order_no }}</el-descriptions-item>
          <el-descriptions-item label="所属用户">{{ getUserName(selectedOrder.user_id) }}</el-descriptions-item>
          <el-descriptions-item label="支付方式">
            <el-tag size="small" effect="plain">{{ getPayTypeLabel(selectedOrder.pay_type) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <StatusTag :options="orderStatusOptions" :value="selectedOrder.status" />
          </el-descriptions-item>
          <el-descriptions-item label="收货人姓名">{{ selectedOrder.receiver_name }}</el-descriptions-item>
          <el-descriptions-item label="收货联系电话">{{ selectedOrder.receiver_phone }}</el-descriptions-item>
          <el-descriptions-item label="完整收货地址" :span="2">
            {{ selectedOrder.receiver_address }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="form-section" style="margin-bottom: 24px;">
          <div class="form-section-title">购买商品清单</div>
          <el-table :data="orderItems" border stripe size="small">
            <el-table-column label="商品名称" prop="item_name" min-width="200" />
            <el-table-column label="规格信息" prop="item_spec_info" width="140" />
            <el-table-column label="单价" width="100">
              <template #default="scope">{{ formatCurrency(scope.row.price) }}</template>
            </el-table-column>
            <el-table-column label="数量" prop="quantity" width="80" align="center" />
            <el-table-column label="小计" width="100">
              <template #default="scope">
                <span style="font-weight: 600;">{{ formatCurrency(scope.row.total_price) }}</span>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 12px; text-align: right; font-size: 14px;">
            合计支付金额：<span style="font-size: 18px; font-weight: 700; color: var(--admin-danger);">{{ formatCurrency(selectedOrder.pay_amount) }}</span>
          </div>
        </div>

        <div class="form-section" v-if="paymentInfo">
          <div class="form-section-title">资金流水记录</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="系统流水号">
              <span style="font-family: monospace;">{{ paymentInfo?.payment_no || "-" }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="支付状态">
              <StatusTag :options="paymentStatusOptions" :value="paymentInfo?.pay_status || 0" />
            </el-descriptions-item>
            <el-descriptions-item label="买家支付时间">
              {{ formatDateTime(paymentInfo?.pay_time) }}
            </el-descriptions-item>
            <el-descriptions-item label="网关回调时间">
              {{ formatDateTime(paymentInfo?.callback_time) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-drawer>

    <!-- 后台支付对话框 -->
    <el-dialog v-model="payDialogVisible" title="管理端代付" width="400px">
      <el-form label-width="80px" style="padding: 10px 0;">
        <el-form-item label="支付方式">
          <el-select v-model="payType" placeholder="请选择支付渠道" style="width: 100%;">
            <el-option v-for="option in payTypeOptions" :key="option.value" :label="option.label" :value="option.value" />
          </el-select>
        </el-form-item>
        <div class="inline-muted" style="margin-left: 80px; font-size: 12px;">
          * 此操作用于后台补单或线下收款场景。
        </div>
      </el-form>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPay">确认入账</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import {
  Search,
  Refresh,
  View,
  ArrowDown,
  Wallet,
  Promotion,
  CircleCheck,
  CircleClose,
  Money,
} from "@element-plus/icons-vue"
import { useOrderStore } from "@/stores/orders"
import { useUserStore } from "@/stores/users"
import StatusTag from "@/components/StatusTag.vue"
import { orderStatusOptions, payTypeOptions, paymentStatusOptions } from "@/constants/options"
import { formatCurrency, formatDateTime } from "@/utils/format"
import { getOptionLabel } from "@/utils/lookup"

const orderStore = useOrderStore()
const userStore = useUserStore()

const fetchOrders = async () => {
  try {
    await Promise.all([
      orderStore.fetchOrders(),
      userStore.fetchUsers(),
    ])
  } catch (error) {
    ElMessage.error(error.message || "订单数据获取失败")
  }
}

onMounted(fetchOrders)

const filters = reactive({
  keyword: "",
  status: "",
  range: null,
})

const filteredOrders = computed(() =>
  orderStore.orders.filter((order) => {
    const userName = getUserName(order.user_id)
    const keywordMatched =
      !filters.keyword ||
      [order.order_no, userName]
        .filter(Boolean)
        .some((field) => field.includes(filters.keyword))
    const statusMatched = filters.status === "" || order.status === filters.status
    const rangeMatched = !filters.range ||
      (filters.range[0] && filters.range[1]
        ? (() => {
            const orderTime = new Date(order.created_at).getTime()
            const startTime = new Date(`${filters.range[0]}T00:00:00`).getTime()
            const endTime = new Date(`${filters.range[1]}T23:59:59.999`).getTime()
            return orderTime >= startTime && orderTime <= endTime
          })()
        : true)
    return keywordMatched && statusMatched && rangeMatched
  }),
)

const detailVisible = ref(false)
const selectedOrder = ref(null)

const payDialogVisible = ref(false)
const payType = ref(1)
const payOrderId = ref(null)

const openDetail = async (order) => {
  try {
    const detail = await orderStore.fetchOrderDetail(order.id)
    selectedOrder.value = detail?.order || order
    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || "订单详情获取失败")
  }
}

const openPay = (order) => {
  payOrderId.value = order.id
  payType.value = 1
  payDialogVisible.value = true
}

const confirmPay = async () => {
  try {
    await orderStore.markPaid(payOrderId.value, payType.value)
    payDialogVisible.value = false
    ElMessage.success("订单已成功变更为已支付状态")
  } catch (error) {
    ElMessage.error(error.message || "支付状态更新失败")
  }
}

const shipOrder = async (order) => {
  try {
    await ElMessageBox.confirm("确认该订单已发货吗？", "发货确认")
    await orderStore.shipOrder(order.id)
    ElMessage.success("订单状态已更新为待收货")
  } catch (e) {
    if (e?.message) {
      ElMessage.error(e.message)
    }
  }
}

const completeOrder = async (order) => {
  try {
    await ElMessageBox.confirm("确认该订单已送达并完成吗？", "完成确认")
    await orderStore.completeOrder(order.id)
    ElMessage.success("订单已顺利结单")
  } catch (e) {
    if (e?.message) {
      ElMessage.error(e.message)
    }
  }
}

const cancelOrder = async (order) => {
  try {
    await ElMessageBox.confirm("确认要取消该订单吗？", "取消确认", { type: "warning" })
    await orderStore.cancelOrder(order.id)
    ElMessage.success("订单已取消")
  } catch (e) {
    if (e?.message) {
      ElMessage.error(e.message)
    }
  }
}

const refundOrder = async (order) => {
  try {
    await ElMessageBox.confirm("确认对该订单执行全额退款操作吗？", "退款警告", { type: "error" })
    await orderStore.refundOrder(order.id)
    ElMessage.success("退款流程已启动并完成")
  } catch (e) {
    if (e?.message) {
      ElMessage.error(e.message)
    }
  }
}

const resetFilters = () => {
  filters.keyword = ""
  filters.status = ""
  filters.range = null
}

const getUserName = (userId) => userStore.getUserById(userId)?.nickname || "-"
const getPayTypeLabel = (value) => getOptionLabel(payTypeOptions, value)

const orderItems = computed(() =>
  selectedOrder.value ? orderStore.getOrderItemsByOrder(selectedOrder.value.id) : [],
)
const paymentInfo = computed(() =>
  selectedOrder.value ? orderStore.getPaymentByOrder(selectedOrder.value.id) : null,
)
</script>
