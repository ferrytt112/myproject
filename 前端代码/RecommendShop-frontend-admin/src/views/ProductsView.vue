<template>
  <div class="page">
    <div class="section-card">
      <div class="section-header">
        <div class="section-title">商品列表</div>
        <div class="table-actions">
          <el-button type="primary" :icon="Plus" @click="openCreate">新增商品</el-button>
          <el-button :icon="Refresh" @click="resetFilters">重置筛选</el-button>
        </div>
      </div>
      <div class="toolbar">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索商品名称/品牌..."
          :prefix-icon="Search"
          clearable
          style="width: 240px"
        />
        <el-select v-model="filters.category" placeholder="选择分类" clearable style="width: 180px">
          <el-option
            v-for="option in categoryOptions"
            :key="option.id"
            :label="option.label"
            :value="option.id"
          />
        </el-select>
        <el-select v-model="filters.status" placeholder="商品状态" clearable style="width: 140px">
          <el-option
            v-for="option in itemStatusOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
      </div>
    </div>

    <div class="data-table-card">
      <el-table :data="filteredItems" height="calc(100vh - 320px)" border stripe>
        <el-table-column label="商品信息" min-width="280">
          <template #default="scope">
            <div style="display: flex; align-items: center; gap: 14px;">
              <el-image
                :src="scope.row.main_image"
                class="image-thumb"
                :preview-src-list="[scope.row.main_image]"
                preview-teleported
              />
              <div style="overflow: hidden;">
                <div style="font-weight: 600; color: var(--admin-text);" class="text-truncate">
                  {{ scope.row.name }}
                </div>
                <div class="inline-muted text-truncate" style="font-size: 12px; margin-top: 2px;">
                  {{ scope.row.subtitle }}
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="140">
          <template #default="scope">
            <el-tag effect="plain" type="info" size="small">
              {{ getCategoryName(scope.row.category_id) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="120">
          <template #default="scope">
            <span style="font-weight: 700; color: var(--admin-danger);">
              {{ formatCurrency(scope.row.price) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100" align="center">
          <template #default="scope">
            <span :style="{ color: scope.row.stock < 10 ? 'var(--admin-danger)' : 'inherit' }">
              {{ scope.row.stock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <StatusTag :options="itemStatusOptions" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="标签" width="160">
          <template #default="scope">
            <div style="display: flex; flex-wrap: wrap; gap: 4px;">
              <el-tag v-if="scope.row.is_hot" size="small" type="warning" effect="dark">热销</el-tag>
              <el-tag v-if="scope.row.is_new" size="small" type="success" effect="dark">新品</el-tag>
              <el-tag v-if="scope.row.is_recommend" size="small" type="primary" effect="dark">推荐</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button size="small" :icon="Edit" @click="openEdit(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" plain :icon="Delete" @click="removeItem(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import { Search, Plus, Refresh, Edit, Delete } from "@element-plus/icons-vue"
import { useRouter } from "vue-router"
import { useCatalogStore } from "@/stores/catalog"
import StatusTag from "@/components/StatusTag.vue"
import { itemStatusOptions } from "@/constants/options"
import { formatCurrency } from "@/utils/format"

const router = useRouter()
const catalogStore = useCatalogStore()

const fetchItems = async () => {
  try {
    await Promise.all([
      catalogStore.fetchItems(),
      catalogStore.fetchCategories(),
    ])
  } catch (error) {
    ElMessage.error(error.message || "商品列表获取失败")
  }
}

onMounted(fetchItems)

const filters = reactive({
  keyword: "",
  category: "",
  status: "",
})

const filteredItems = computed(() =>
  catalogStore.items.filter((item) => {
    if (item.is_deleted) return false
    const keywordMatched =
      !filters.keyword ||
      [item.name, item.subtitle, item.brand].filter(Boolean).some((field) =>
        field.includes(filters.keyword),
      )
    const categoryMatched = !filters.category || item.category_id === filters.category
    const statusMatched = filters.status === "" || item.status === filters.status
    return keywordMatched && categoryMatched && statusMatched
  }),
)

const categoryOptions = computed(() => {
  const options = []
  const walk = (nodes, prefix = "") => {
    nodes.forEach((node) => {
      options.push({ id: node.id, label: `${prefix}${node.name}` })
      if (node.children?.length) {
        walk(node.children, `${prefix}— `)
      }
    })
  }
  walk(catalogStore.categoryTree)
  return options
})

const openCreate = () => {
  router.push("/products/new")
}

const openEdit = (item) => {
  router.push(`/products/${item.id}`)
}

const removeItem = async (item) => {
  try {
    await ElMessageBox.confirm("确认删除该商品吗？此操作不可撤销。", "警告", {
      confirmButtonText: "确定删除",
      cancelButtonText: "取消",
      type: "error",
    })
    await catalogStore.removeItem(item.id)
    ElMessage.success("商品已成功删除")
  } catch (error) {
    if (error?.message) {
      ElMessage.error(error.message)
    }
  }
}

const resetFilters = () => {
  filters.keyword = ""
  filters.category = ""
  filters.status = ""
}

const getCategoryName = (categoryId) => catalogStore.getCategoryById(categoryId)?.name || "-"
</script>

<style scoped>
.text-truncate {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
