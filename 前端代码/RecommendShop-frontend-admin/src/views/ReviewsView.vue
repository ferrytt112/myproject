<template>
  <div class="page">
    <div class="section-card">
      <div class="section-header">
        <div class="section-title">评价管理</div>
        <div class="table-actions">
          <el-button :icon="Refresh" @click="resetFilters">重置筛选</el-button>
        </div>
      </div>
      <div class="toolbar">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索商品/买家/评价内容..."
          :prefix-icon="Search"
          clearable
          style="width: 260px"
        />
        <el-select v-model="filters.status" placeholder="显示状态" clearable style="width: 140px">
          <el-option
            v-for="option in reviewStatusOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <el-select v-model="filters.rating" placeholder="评分筛选" clearable style="width: 120px">
          <el-option v-for="star in 5" :key="star" :label="`${star} 星`" :value="star" />
        </el-select>
      </div>
    </div>

    <div class="data-table-card">
      <el-table :data="filteredReviews" height="calc(100vh - 320px)" border stripe>
        <el-table-column label="商品信息" min-width="200">
          <template #default="scope">
            <div style="font-weight: 600; color: var(--admin-text);">{{ getItemName(scope.row.item_id) }}</div>
            <div class="inline-muted" style="font-size: 12px; margin-top: 2px;">
              订单编号: {{ getOrderNo(scope.row.order_id) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="买家" width="120">
          <template #default="scope">
            <div style="font-weight: 500;">{{ getUserName(scope.row.user_id) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="评分等级" width="140" align="center">
          <template #default="scope">
            <el-rate v-model="scope.row.rating" disabled text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column label="评价详情" min-width="250">
          <template #default="scope">
            <div style="margin-bottom: 8px; line-height: 1.5;">{{ scope.row.content || "暂无评价内容" }}</div>
            <div v-if="scope.row.reply_content" class="form-section" style="padding: 8px 12px; border-radius: 6px; margin-top: 8px;">
              <div style="font-size: 12px; color: var(--admin-primary); font-weight: 600; margin-bottom: 4px;">商家回复：</div>
              <div style="font-size: 13px; color: var(--admin-text-light);">{{ scope.row.reply_content }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="晒图" width="160">
          <template #default="scope">
            <div style="display: flex; flex-wrap: wrap; gap: 4px;">
              <el-image
                v-for="(img, index) in parseImages(scope.row.images)"
                :key="index"
                :src="img"
                style="width: 40px; height: 40px; border-radius: 4px; border: 1px solid var(--admin-border-light);"
                fit="cover"
                :preview-src-list="parseImages(scope.row.images)"
                :initial-index="index"
                preview-teleported
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="显示状态" width="100" align="center">
          <template #default="scope">
            <StatusTag :options="reviewStatusOptions" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="评价时间" width="170">
          <template #default="scope">
            <span style="color: var(--admin-muted); font-size: 13px;">
              {{ formatDateTime(scope.row.created_at) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button size="small" :icon="ChatDotRound" @click="openReply(scope.row)">回复</el-button>
              <el-button
                size="small"
                :type="scope.row.status === 1 ? 'warning' : 'success'"
                plain
                @click="toggleStatus(scope.row)"
              >
                {{ scope.row.status === 1 ? '隐藏' : '显示' }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyVisible" title="商家回复评价" width="460px">
      <div style="margin-bottom: 12px; font-size: 13px; color: var(--admin-text-light);">
        买家评价：{{ currentReviewContent }}
      </div>
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="5"
        placeholder="请输入针对该评价的回复内容..."
        maxlength="200"
        show-word-limit
      />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import { Refresh, Search, ChatDotRound } from "@element-plus/icons-vue"
import { useOrderStore } from "@/stores/orders"
import { useUserStore } from "@/stores/users"
import { useCatalogStore } from "@/stores/catalog"
import StatusTag from "@/components/StatusTag.vue"
import { reviewStatusOptions } from "@/constants/options"
import { formatDateTime } from "@/utils/format"

const orderStore = useOrderStore()
const userStore = useUserStore()
const catalogStore = useCatalogStore()

const fetchReviews = async () => {
  try {
    await Promise.all([
      orderStore.fetchReviews(),
      userStore.fetchUsers(),
      catalogStore.fetchItems(),
    ])
  } catch (error) {
    ElMessage.error(error.message || "评价列表获取失败")
  }
}

onMounted(fetchReviews)

const filters = reactive({
  keyword: "",
  status: "",
  rating: "",
})

const filteredReviews = computed(() =>
  orderStore.reviews.filter((review) => {
    const itemName = getItemName(review.item_id)
    const userName = getUserName(review.user_id)
    const keywordMatched =
      !filters.keyword ||
      [itemName, userName, review.content]
        .filter(Boolean)
        .some((field) => field.includes(filters.keyword))
    const statusMatched = filters.status === "" || review.status === filters.status
    const ratingMatched = filters.rating === "" || review.rating === filters.rating
    return keywordMatched && statusMatched && ratingMatched
  }),
)

const getUserName = (userId) => userStore.getUserById(userId)?.nickname || "-"
const getItemName = (itemId) => catalogStore.getItemById(itemId)?.name || "-"
const getOrderNo = (orderId) => orderStore.getOrderById(orderId)?.order_no || "-"
const parseImages = (images) => (images ? images.split(",").filter(Boolean) : [])

const replyVisible = ref(false)
const replyContent = ref("")
const replyingId = ref(null)
const currentReviewContent = ref("")

const openReply = (review) => {
  replyingId.value = review.id
  replyContent.value = review.reply_content || ""
  currentReviewContent.value = review.content || "暂无内容"
  replyVisible.value = true
}

const submitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning("请输入回复内容")
    return
  }
  try {
    await orderStore.replyReview(replyingId.value, replyContent.value)
    replyVisible.value = false
    ElMessage.success("评价回复已发布")
  } catch (error) {
    ElMessage.error(error.message || "评价回复失败")
  }
}

const toggleStatus = async (review) => {
  const isHidden = review.status === 1
  try {
    await ElMessageBox.confirm(`确认要${isHidden ? '隐藏' : '显示'}该条评价吗？`, "提示")
    const nextStatus = isHidden ? 0 : 1
    await orderStore.updateReviewStatus(review.id, nextStatus)
    ElMessage.success(`操作成功，评价已${isHidden ? '隐藏' : '展示'}`)
  } catch (e) {
    if (e?.message) {
      ElMessage.error(e.message)
    }
  }
}

const resetFilters = () => {
  filters.keyword = ""
  filters.status = ""
  filters.rating = ""
}
</script>
