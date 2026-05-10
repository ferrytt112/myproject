<template>
  <div class="page">
    <div class="section-card">
      <div class="section-header">
        <div class="section-title">分类管理</div>
        <div class="table-actions">
          <el-button type="primary" :icon="Plus" @click="openCreate">新增分类</el-button>
          <el-button :icon="Refresh" @click="resetFilters">重置筛选</el-button>
        </div>
      </div>
      <div class="toolbar">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索分类名称..."
          :prefix-icon="Search"
          clearable
          style="width: 240px"
        />
        <el-select v-model="filters.status" placeholder="分类状态" clearable style="width: 140px">
          <el-option
            v-for="option in categoryStatusOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
      </div>
    </div>

    <div class="data-table-card">
      <el-table
        :data="filteredCategories"
        row-key="id"
        default-expand-all
        :tree-props="{ children: 'children' }"
        height="calc(100vh - 320px)"
        border
        stripe
      >
        <el-table-column label="分类名称" min-width="200">
          <template #default="scope">
            <div style="display: flex; align-items: center; gap: 10px;">
              <el-avatar
                v-if="scope.row.icon"
                :size="28"
                :src="scope.row.icon"
                shape="square"
                style="background: transparent;"
              />
              <div style="font-weight: 600; color: var(--admin-text);">{{ scope.row.name }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="层级" width="100" align="center">
          <template #default="scope">
            <el-tag size="small" :type="scope.row.level === 1 ? 'primary' : 'info'" effect="plain">
              {{ scope.row.level }}级分类
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort_order" label="排序权重" width="100" align="center" />
        <el-table-column label="启用状态" width="120" align="center">
          <template #default="scope">
            <StatusTag :options="categoryStatusOptions" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">
            <span style="color: var(--admin-muted); font-size: 13px;">
              {{ formatDateTime(scope.row.created_at) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button size="small" :icon="Edit" @click="openEdit(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" plain :icon="Delete" @click="removeCategory(scope.row)">
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分类编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px">
      <el-form :model="form" label-width="80px" style="padding-top: 10px;">
        <el-form-item label="分类名称">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="上级分类">
          <el-select v-model="form.parent_id" placeholder="设为顶级分类" style="width: 100%;">
            <el-option :value="0" label="顶级分类" />
            <el-option
              v-for="option in parentOptions"
              :key="option.id"
              :label="option.name"
              :value="option.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="分类图标">
          <el-input v-model="form.icon" placeholder="图标URL地址" />
        </el-form-item>
        <el-form-item label="分类描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="分类备注说明" />
        </el-form-item>
        <div style="display: flex; gap: 10px;">
          <el-form-item label="排序序号" style="flex: 1;">
            <el-input-number v-model="form.sort_order" :min="0" style="width: 100%;" />
          </el-form-item>
          <el-form-item label="状态" style="flex: 1;" label-width="50px">
            <el-select v-model="form.status" placeholder="请选择" style="width: 100%;">
              <el-option
                v-for="option in categoryStatusOptions"
                :key="option.value"
                :label="option.label"
                :value="option.value"
              />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确认保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import { Plus, Refresh, Search, Edit, Delete } from "@element-plus/icons-vue"
import { useCatalogStore } from "@/stores/catalog"
import StatusTag from "@/components/StatusTag.vue"
import { categoryStatusOptions } from "@/constants/options"
import { formatDateTime } from "@/utils/format"

const catalogStore = useCatalogStore()

const fetchCategories = async () => {
  try {
    await catalogStore.fetchCategories()
  } catch (error) {
    ElMessage.error(error.message || "分类列表获取失败")
  }
}

onMounted(fetchCategories)

const filters = reactive({
  keyword: "",
  status: "",
})

const filteredCategories = computed(() => {
  const categories = catalogStore.categoryTree
  const filterNode = (nodes) =>
    nodes.reduce((result, node) => {
      const children = node.children ? filterNode(node.children) : []
      const keywordMatched = !filters.keyword || node.name.includes(filters.keyword)
      const statusMatched = filters.status === "" || node.status === filters.status
      if (keywordMatched && statusMatched) {
        result.push({ ...node, children })
        return result
      }
      // 保留命中子节点的父节点，避免搜索子分类时树形结构被整体过滤掉。
      if (children.length) {
        result.push({ ...node, children })
      }
      return result
    }, [])
  return filterNode(categories)
})

const parentOptions = computed(() => catalogStore.activeCategories.filter((item) => item.level === 1))

const dialogVisible = ref(false)
const dialogTitle = ref("新增分类")
const editingId = ref(null)
const form = reactive({
  name: "",
  parent_id: 0,
  icon: "",
  description: "",
  sort_order: 0,
  status: 1,
})

const openCreate = () => {
  dialogTitle.value = "新增分类"
  editingId.value = null
  Object.assign(form, {
    name: "",
    parent_id: 0,
    icon: "",
    description: "",
    sort_order: 0,
    status: 1,
  })
  dialogVisible.value = true
}

const openEdit = (category) => {
  dialogTitle.value = "编辑分类信息"
  editingId.value = category.id
  Object.assign(form, {
    name: category.name,
    parent_id: category.parent_id,
    icon: category.icon,
    description: category.description,
    sort_order: category.sort_order,
    status: category.status,
  })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.name) {
    ElMessage.warning("请输入分类名称")
    return
  }
  try {
    if (editingId.value) {
      await catalogStore.updateCategory(editingId.value, { ...form })
      ElMessage.success("分类信息已更新")
    } else {
      await catalogStore.addCategory({ ...form })
      ElMessage.success("新分类已成功录入")
    }
    dialogVisible.value = false
  } catch (error) {
    ElMessage.error(error.message || "分类保存失败")
  }
}

const removeCategory = async (category) => {
  try {
    await ElMessageBox.confirm("确认要删除该分类吗？如果存在子分类或关联商品可能导致显示异常。", "警告", {
      confirmButtonText: "确定删除",
      cancelButtonText: "取消",
      type: "warning",
    })
    await catalogStore.removeCategory(category.id)
    ElMessage.success("分类已成功移除")
  } catch (error) {
    if (error?.message) {
      ElMessage.error(error.message)
    }
  }
}

const resetFilters = () => {
  filters.keyword = ""
  filters.status = ""
}
</script>
