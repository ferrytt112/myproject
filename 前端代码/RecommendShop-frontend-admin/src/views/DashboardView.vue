<template>
  <div class="page">
    <div class="stat-grid">
      <StatCard
        label="累计注册用户"
        :value="totalUsers"
        trend="+2.5% 较昨日"
        :icon="User"
        icon-bg="#e0f2fe"
        icon-color="#0284c7"
      />
      <StatCard
        label="在售商品"
        :value="totalItems"
        trend="12% 新品占比"
        :icon="Goods"
        icon-bg="#f0fdf4"
        icon-color="#16a34a"
      />
      <StatCard
        label="订单总量"
        :value="totalOrders"
        trend="+8.1% 近7日"
        :icon="Document"
        icon-bg="#fef9c3"
        icon-color="#ca8a04"
      />
      <StatCard
        label="累计成交额"
        :value="formatCurrency(totalRevenue)"
        trend="+¥2,680 今日"
        :icon="Wallet"
        icon-bg="#e0ecff"
        icon-color="#1d4ed8"
      />
      <StatCard
        label="待处理订单"
        :value="pendingOrders"
        trend="需及时跟进"
        :icon="Clock"
        icon-bg="#fff1f2"
        icon-color="#e11d48"
      />
      <StatCard
        label="待审核评论"
        :value="pendingReviews"
        trend="建议尽快回复"
        :icon="ChatDotSquare"
        icon-bg="#eff6ff"
        icon-color="#3b82f6"
      />
    </div>

    <div class="chart-grid">
      <div class="chart-card">
        <div class="chart-title">订单状态分布</div>
        <div ref="orderStatusRef" style="height: 300px"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">分类销售额占比</div>
        <div ref="categorySalesRef" style="height: 300px"></div>
      </div>
      <div class="chart-card" style="grid-column: span 1">
        <div class="chart-title">近7日订单趋势</div>
        <div ref="orderTrendRef" style="height: 300px"></div>
      </div>
    </div>

    <div class="section-card">
      <div class="section-header">
        <div class="section-title">最新订单动态</div>
        <div class="table-summary">当前显示最近 6 条订单</div>
      </div>
      <el-table :data="recentOrders" border stripe>
        <el-table-column prop="order_no" label="订单编号" min-width="180" />
        <el-table-column label="用户" min-width="140">
          <template #default="scope">
            <div style="font-weight: 500;">{{ getUserName(scope.row.user_id) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="支付金额" min-width="120">
          <template #default="scope">
            <span style="color: var(--admin-danger); font-weight: 600;">
              {{ formatCurrency(scope.row.pay_amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="120">
          <template #default="scope">
            <StatusTag :options="orderStatusOptions" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="180">
          <template #default="scope">
            <span style="color: var(--admin-muted);">{{ formatDateTime(scope.row.created_at) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue"
import { ElMessage } from "element-plus"
import dayjs from "dayjs"
import {
  User,
  Goods,
  Document,
  Wallet,
  Clock,
  ChatDotSquare,
} from "@element-plus/icons-vue"
import { useChart } from "@/composables/useChart"
import { useUserStore } from "@/stores/users"
import { useCatalogStore } from "@/stores/catalog"
import { orderStatusOptions } from "@/constants/options"
import { formatCurrency, formatDateTime } from "@/utils/format"
import StatCard from "@/components/StatCard.vue"
import StatusTag from "@/components/StatusTag.vue"
import { apiRequest } from "@/utils/request"

const userStore = useUserStore()
const catalogStore = useCatalogStore()

const stats = ref({
  total_users: 0,
  total_items: 0,
  total_orders: 0,
  total_revenue: 0,
  pending_orders: 0,
  pending_reviews: 0,
  order_status_distribution: {},
  category_sales: {},
  order_trend: [],
  recent_orders: [],
})

const fetchDashboard = async () => {
  try {
    await Promise.all([
      catalogStore.fetchCategories(),
      userStore.fetchUsers(),
    ])
    const data = await apiRequest("/admin/dashboard")
    if (data) {
      stats.value = data
    }
  } catch (error) {
    ElMessage.error(error.message || "仪表盘数据加载失败")
  }
}

onMounted(fetchDashboard)

const totalUsers = computed(() => stats.value.total_users || 0)
const totalItems = computed(() => stats.value.total_items || 0)
const totalOrders = computed(() => stats.value.total_orders || 0)
const totalRevenue = computed(() => stats.value.total_revenue || 0)
const pendingOrders = computed(() => stats.value.pending_orders || 0)
const pendingReviews = computed(() => stats.value.pending_reviews || 0)

const recentOrders = computed(() => stats.value.recent_orders || [])

const getUserName = (userId) => userStore.getUserById(userId)?.nickname || "-"

const orderStatusData = computed(() =>
  orderStatusOptions.map((option) => ({
    value: Number(stats.value.order_status_distribution?.[option.value] || 0),
    name: option.label,
  }))
)

const orderStatusChartOptions = computed(() => ({
  tooltip: { trigger: "item" },
  legend: { bottom: 0, icon: "circle", textStyle: { color: "#64748b" } },
  color: ["#3b82f6", "#10b981", "#f59e0b", "#ef4444", "#94a3b8"],
  series: [
    {
      type: "pie",
      radius: ["45%", "70%"],
      center: ["50%", "42%"],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 8, borderColor: "#fff", borderWidth: 2 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: "bold" } },
      data: orderStatusData.value,
    },
  ],
}))

const categorySalesData = computed(() => {
  return catalogStore.activeCategories
    .map((category) => ({
      name: category.name,
      value: Number((stats.value.category_sales?.[category.id] || 0).toFixed(2)),
    }))
    .sort((a, b) => b.value - a.value)
    .slice(0, 8)
})

const categorySalesOptions = computed(() => ({
  tooltip: { trigger: "item" },
  legend: { bottom: 0, icon: "circle", textStyle: { color: "#64748b" } },
  series: [
    {
      type: "pie",
      radius: "65%",
      center: ["50%", "42%"],
      itemStyle: { borderRadius: 8 },
      data: categorySalesData.value,
      label: { color: "#475569", fontSize: 11 },
    },
  ],
}))

const orderTrendData = computed(() =>
  (stats.value.order_trend || []).map((entry) => ({
    label: dayjs(entry.date).format("MM/DD"),
    count: entry.count,
  }))
)

const orderTrendOptions = computed(() => ({
  grid: { left: 40, right: 20, top: 20, bottom: 40 },
  tooltip: { trigger: "axis" },
  xAxis: {
    type: "category",
    boundaryGap: false,
    data: orderTrendData.value.map((item) => item.label),
    axisLine: { lineStyle: { color: "#e2e8f0" } },
    axisLabel: { color: "#94a3b8" },
  },
  yAxis: {
    type: "value",
    axisLine: { show: false },
    splitLine: { lineStyle: { color: "#f1f5f9" } },
    axisLabel: { color: "#94a3b8" },
  },
  series: [
    {
      type: "line",
      smooth: true,
      data: orderTrendData.value.map((item) => item.count),
      lineStyle: { width: 3, color: "#3b82f6" },
      areaStyle: {
        color: {
          type: "linear",
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: "rgba(59, 130, 246, 0.2)" },
            { offset: 1, color: "rgba(59, 130, 246, 0)" },
          ],
        },
      },
      symbol: "circle",
      symbolSize: 8,
      itemStyle: { color: "#3b82f6", borderWidth: 2, borderColor: "#fff" },
    },
  ],
}))

const { chartRef: orderStatusRef } = useChart(orderStatusChartOptions)
const { chartRef: categorySalesRef } = useChart(categorySalesOptions)
const { chartRef: orderTrendRef } = useChart(orderTrendOptions)
</script>
