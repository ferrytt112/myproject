<template>
  <div class="page">
    <div class="section-card">
      <div class="section-header">
        <div class="section-title">操作日志</div>
        <div class="table-actions">
          <el-button :icon="Refresh" @click="resetFilters">重置筛选</el-button>
        </div>
      </div>
      <div class="toolbar">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索日志内容/操作人..."
          :prefix-icon="Search"
          clearable
          style="width: 260px"
        />
        <el-select v-model="filters.module" placeholder="所属模块" clearable style="width: 140px">
          <el-option v-for="module in modules" :key="module" :label="module" :value="module" />
        </el-select>
        <el-select v-model="filters.action" placeholder="操作动作" clearable style="width: 140px">
          <el-option v-for="action in actions" :key="action" :label="action" :value="action" />
        </el-select>
      </div>
    </div>

    <div class="data-table-card">
      <el-table :data="filteredLogs" height="calc(100vh - 320px)" border stripe>
        <el-table-column prop="created_at" label="操作时间" width="180">
          <template #default="scope">
            <span style="color: var(--admin-muted); font-size: 13px;">
              {{ formatDateTime(scope.row.created_at) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="admin_name" label="操作人员" width="120" align="center">
          <template #default="scope">
            <el-tag size="small" effect="plain">{{ scope.row.admin_name }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="功能模块" width="140" align="center" />
        <el-table-column prop="action" label="具体动作" width="100" align="center">
          <template #default="scope">
            <b style="color: var(--admin-primary);">{{ scope.row.action }}</b>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="操作描述" min-width="250" show-overflow-tooltip />
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" :icon="View" @click="openDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 日志详情弹窗 -->
    <el-dialog v-model="detailVisible" title="系统操作日志详请" width="600px">
      <div v-if="selectedLog" style="padding: 10px 0;">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="操作人">{{ selectedLog.admin_name }}</el-descriptions-item>
          <el-descriptions-item label="所属模块">{{ selectedLog.module }}</el-descriptions-item>
          <el-descriptions-item label="执行动作">{{ selectedLog.action }}</el-descriptions-item>
          <el-descriptions-item label="操作描述">{{ selectedLog.content }}</el-descriptions-item>
          <el-descriptions-item label="请求地址">
            <span style="font-family: monospace;">{{ selectedLog.request_url }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="请求方法">
            <el-tag size="small" type="info">{{ selectedLog.request_method }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="请求参数">
            <pre style="font-size: 12px; background: #f8fafc; padding: 10px; border-radius: 4px; overflow: auto; max-height: 150px;">{{ selectedLog.request_params || "无参数" }}</pre>
          </el-descriptions-item>
          <el-descriptions-item label="客户端IP">{{ selectedLog.ip_address }}</el-descriptions-item>
          <el-descriptions-item label="浏览器标识" :span="1">
            <div style="font-size: 11px; color: var(--admin-muted); line-height: 1.4;">{{ selectedLog.user_agent }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="记录时间">{{ formatDateTime(selectedLog.created_at) }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭详情</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { ElMessage } from "element-plus"
import { Search, Refresh, View } from "@element-plus/icons-vue"
import { useLogStore } from "@/stores/logs"
import { formatDateTime } from "@/utils/format"

const logStore = useLogStore()

const fetchLogs = async () => {
  try {
    await logStore.fetchLogs()
  } catch (error) {
    ElMessage.error(error.message || "日志获取失败")
  }
}

onMounted(fetchLogs)

const filters = reactive({
  keyword: "",
  module: "",
  action: "",
})

const modules = computed(() => [...new Set(logStore.logs.map((log) => log.module))])
const actions = computed(() => [...new Set(logStore.logs.map((log) => log.action))])

const filteredLogs = computed(() =>
  logStore.latestLogs.filter((log) => {
    const keywordMatched =
      !filters.keyword ||
      [log.content, log.admin_name].filter(Boolean).some((field) => field.includes(filters.keyword))
    const moduleMatched = !filters.module || log.module === filters.module
    const actionMatched = !filters.action || log.action === filters.action
    return keywordMatched && moduleMatched && actionMatched
  }),
)

const detailVisible = ref(false)
const selectedLog = ref(null)

const openDetail = (log) => {
  selectedLog.value = log
  detailVisible.value = true
}

const resetFilters = () => {
  filters.keyword = ""
  filters.module = ""
  filters.action = ""
}
</script>
