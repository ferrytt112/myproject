<template>
  <div class="page">
    <div class="section-card">
      <div class="section-header">
        <div class="section-title">
          <el-icon style="margin-right: 8px;"><Goods /></el-icon>
          {{ isEdit ? "编辑商品详情" : "录入新商品" }}
        </div>
        <div class="table-actions">
          <el-button @click="goBack" :icon="ArrowLeft">返回列表</el-button>
          <el-button type="primary" :icon="Check" @click="saveProduct">保存并提交</el-button>
        </div>
      </div>
      <div class="toolbar" style="padding: 10px 16px; display: flex; justify-content: space-between;">
        <div style="display: flex; gap: 12px; align-items: center;">
          <el-tag v-if="isEdit" effect="dark" size="small">ID: {{ editingId }}</el-tag>
          <span class="inline-muted" style="font-size: 13px;">
            更新于：{{ formatDateTime(form.updated_at || form.created_at) || '尚未发布' }}
          </span>
        </div>
        <div v-if="isEdit">
          <el-tag :type="form.status === 1 ? 'success' : 'info'" size="small">
            {{ form.status === 1 ? '上架中' : '已下架' }}
          </el-tag>
        </div>
      </div>
    </div>

    <div class="section-card">
      <el-form :model="form" label-width="100px" label-position="top">
        <div class="form-grid">
          <!-- 基础信息 -->
          <div class="form-section">
            <div class="form-section-title">基础经营信息</div>
            <div class="grid-2-col">
              <el-form-item label="商品名称" required>
                <el-input v-model="form.name" placeholder="请输入商品标题" />
              </el-form-item>
              <el-form-item label="商品副标题">
                <el-input v-model="form.subtitle" placeholder="卖点/促销信息" />
              </el-form-item>
              <el-form-item label="所属分类" required>
                <el-select v-model="form.category_id" placeholder="选择分类" style="width: 100%;">
                  <el-option
                    v-for="option in categoryOptions"
                    :key="option.id"
                    :label="option.label"
                    :value="option.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="品牌名称">
                <el-input v-model="form.brand" placeholder="填写商品品牌" />
              </el-form-item>
              <el-form-item label="计量单位">
                <el-input v-model="form.unit" placeholder="如：包/件/台" />
              </el-form-item>
              <el-form-item label="主图链接">
                <el-input v-model="form.main_image" placeholder="URL地址">
                  <template #append>
                    <el-upload
                      :show-file-list="false"
                      :http-request="handleMainImageUpload"
                      accept="image/*"
                    >
                      <el-button :icon="Picture">上传图片</el-button>
                    </el-upload>
                  </template>
                </el-input>
              </el-form-item>
            </div>
          </div>

          <!-- 价格库存 -->
          <div class="form-section">
            <div class="form-section-title">价格与库存控制</div>
            <div class="grid-3-col">
              <el-form-item label="当前售价">
                <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%;" />
              </el-form-item>
              <el-form-item label="商品原价">
                <el-input-number v-model="form.original_price" :min="0" :precision="2" style="width: 100%;" />
              </el-form-item>
              <el-form-item label="当前总库存">
                <el-input-number v-model="form.stock" :min="0" style="width: 100%;" />
              </el-form-item>
              <el-form-item label="物流重量(kg)">
                <el-input-number v-model="form.weight" :min="0" :step="0.1" style="width: 100%;" />
              </el-form-item>
              <el-form-item label="显示权重">
                <el-input-number v-model="form.sort_order" :min="0" style="width: 100%;" />
              </el-form-item>
              <el-form-item label="营销状态">
                <el-select v-model="form.status" style="width: 100%;">
                  <el-option
                    v-for="option in itemStatusOptions"
                    :key="option.value"
                    :label="option.label"
                    :value="option.value"
                  />
                </el-select>
              </el-form-item>
            </div>
            <el-form-item label="商品标签">
              <el-checkbox-group v-model="tagGroup">
                <el-checkbox value="is_hot">热销爆款</el-checkbox>
                <el-checkbox value="is_new">新品上市</el-checkbox>
                <el-checkbox value="is_recommend">站长推荐</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </div>
        </div>

        <div class="form-section">
          <div class="form-section-title">图文详情描述</div>
          <div class="editor-wrapper" style="border: 1px solid var(--admin-border);">
            <Toolbar :editor="editorRef" :defaultConfig="toolbarConfig" style="border-bottom: 1px solid var(--admin-border);" />
            <Editor
              v-model="editorHtml"
              :defaultConfig="editorConfig"
              style="height: 400px; overflow-y: hidden;"
              @onCreated="handleCreated"
            />
          </div>
        </div>
      </el-form>
    </div>

    <!-- 关联内容 -->
    <div v-if="isEdit" class="grid-2-col" style="align-items: start;">
      <div class="section-card">
        <div class="section-header">
          <div class="section-title">相册管理</div>
          <div class="table-actions">
            <el-button type="primary" size="small" :icon="Plus" @click="openImageDialog()">上传图片</el-button>
          </div>
        </div>
        <el-table :data="currentImages" max-height="300" border>
          <el-table-column label="预览" width="80" align="center">
            <template #default="scope">
              <el-image :src="scope.row.image_url" class="image-thumb" fit="cover" :preview-src-list="[scope.row.image_url]" preview-teleported />
            </template>
          </el-table-column>
          <el-table-column prop="sort_order" label="排序" width="70" align="center" />
          <el-table-column label="属性" width="80" align="center">
            <template #default="scope">
              <el-tag v-if="scope.row.is_main" size="small" type="success" effect="plain">主图</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" min-width="150" align="center">
            <template #default="scope">
              <el-button link type="primary" @click="openImageDialog(scope.row)">编辑</el-button>
              <el-button link type="primary" :disabled="Boolean(scope.row.is_main)" @click="setMain(scope.row)">设为主图</el-button>
              <el-button link type="danger" @click="removeImage(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="section-card">
        <div class="section-header">
          <div class="section-title">规格/SKU 维护</div>
          <div class="table-actions">
            <el-button type="primary" size="small" :icon="Plus" @click="openSpecDialog()">新增规格项</el-button>
          </div>
        </div>
        <el-table :data="currentSpecs" max-height="300" border>
          <el-table-column prop="spec_name" label="规格名" width="100" />
          <el-table-column prop="spec_value" label="属性值" width="100" />
          <el-table-column prop="price_adjust" label="调价" width="80" align="center" />
          <el-table-column prop="stock" label="库存" width="80" align="center" />
          <el-table-column label="操作" min-width="120" align="center">
            <template #default="scope">
              <el-button link type="primary" @click="openSpecDialog(scope.row)">编辑</el-button>
              <el-button link type="danger" @click="removeSpec(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 弹窗部分 -->
    <el-dialog v-model="imageDialogVisible" title="媒体资源库" width="440px">
      <el-form :model="imageForm" label-width="80px" style="padding-top: 10px;">
        <el-form-item label="资源地址">
          <el-input v-model="imageForm.image_url" placeholder="图片URL">
            <template #append>
              <el-upload
                :show-file-list="false"
                :http-request="handleGalleryUpload"
                accept="image/*"
              >
                <el-button>上传图片</el-button>
              </el-upload>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="显示排序">
          <el-input-number v-model="imageForm.sort_order" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="设为主图">
          <el-switch v-model="imageForm.is_main" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="imageDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveImage">确认保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="specDialogVisible" title="SKU 规格定义" width="460px">
      <el-form :model="specForm" label-width="80px" style="padding-top: 10px;">
        <div style="display: flex; gap: 10px;">
          <el-form-item label="规格维度" style="flex: 1;">
            <el-input v-model="specForm.spec_name" placeholder="例:颜色" />
          </el-form-item>
          <el-form-item label="具体值" style="flex: 1;" label-width="60px">
            <el-input v-model="specForm.spec_value" placeholder="例:白色" />
          </el-form-item>
        </div>
        <div style="display: flex; gap: 10px;">
          <el-form-item label="价格偏移" style="flex: 1;">
            <el-input-number v-model="specForm.price_adjust" :min="0" style="width: 100%;" />
          </el-form-item>
          <el-form-item label="SKU库存" style="flex: 1;" label-width="70px">
            <el-input-number v-model="specForm.stock" :min="0" style="width: 100%;" />
          </el-form-item>
        </div>
        <el-form-item label="关联图片">
          <el-input v-model="specForm.image_url" placeholder="选填: 规格专用图">
            <template #append>
              <el-upload
                :show-file-list="false"
                :http-request="handleSpecUpload"
                accept="image/*"
              >
                <el-button>上传图片</el-button>
              </el-upload>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="specDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveSpec">保存规格项</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, shallowRef, watch } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import { useRoute, useRouter } from "vue-router"
import {
  ArrowLeft,
  Check,
  Plus,
  Goods,
  Picture,
} from "@element-plus/icons-vue"
import { Editor, Toolbar } from "@wangeditor/editor-for-vue"
import "@wangeditor/editor/dist/css/style.css"
import { useCatalogStore } from "@/stores/catalog"
import { useAdminStore } from "@/stores/admin"
import { itemStatusOptions } from "@/constants/options"
import { formatDateTime } from "@/utils/format"
import { apiRequest } from "@/utils/request"

const catalogStore = useCatalogStore()
const adminStore = useAdminStore()
const route = useRoute()
const router = useRouter()

const editingId = ref(null)
const isEdit = computed(() => Boolean(editingId.value))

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

const form = reactive({
  category_id: "",
  name: "",
  subtitle: "",
  main_image: "",
  detail: "",
  price: 0,
  original_price: 0,
  stock: 0,
  unit: "",
  weight: 0,
  brand: "",
  status: 0,
  is_hot: false,
  is_new: false,
  is_recommend: false,
  sort_order: 0,
  created_at: "",
  updated_at: "",
})

const tagGroup = computed({
  get: () => {
    const tags = []
    if (form.is_hot) tags.push("is_hot")
    if (form.is_new) tags.push("is_new")
    if (form.is_recommend) tags.push("is_recommend")
    return tags
  },
  set: (val) => {
    form.is_hot = val.includes("is_hot")
    form.is_new = val.includes("is_new")
    form.is_recommend = val.includes("is_recommend")
  }
})

const editorRef = shallowRef()
const editorHtml = ref("")
const toolbarConfig = {}
const editorConfig = {
  placeholder: "请输入商品详情描述...",
  MENU_CONF: {
    uploadImage: {
      server: "/api/upload",
      fieldName: "file",
      headers: adminStore.token ? { Authorization: `Bearer ${adminStore.token}` } : {},
      customInsert(res, insertFn) {
        const url = res?.data?.url
        if (url) {
          insertFn(url)
          return
        }
        ElMessage.error("图片上传失败")
      },
    },
  },
}

const handleCreated = (editor) => {
  editorRef.value = editor
}

watch(editorHtml, (value) => {
  form.detail = value
})

onBeforeUnmount(() => {
  if (editorRef.value) {
    editorRef.value.destroy()
  }
})

const resetForm = () => {
  Object.assign(form, {
    category_id: "",
    name: "",
    subtitle: "",
    main_image: "",
    detail: "",
    price: 0,
    original_price: 0,
    stock: 0,
    unit: "",
    weight: 0,
    brand: "",
    status: 0,
    is_hot: false,
    is_new: false,
    is_recommend: false,
    sort_order: 0,
    created_at: "",
    updated_at: "",
  })
}

const applyItem = (item) => {
  Object.assign(form, {
    category_id: item.category_id,
    name: item.name,
    subtitle: item.subtitle,
    main_image: item.main_image,
    detail: item.detail,
    price: item.price,
    original_price: item.original_price || 0,
    stock: item.stock,
    unit: item.unit,
    weight: item.weight || 0,
    brand: item.brand,
    status: item.status,
    is_hot: Boolean(item.is_hot),
    is_new: Boolean(item.is_new),
    is_recommend: Boolean(item.is_recommend),
    sort_order: item.sort_order,
    created_at: item.created_at,
    updated_at: item.updated_at,
  })
}

const loadFromRoute = async () => {
  try {
    await catalogStore.fetchCategories()
    const id = route.params.id
    if (id) {
      const item = await catalogStore.fetchItemDetail(id)
      if (!item) {
        ElMessage.error("目标商品不存在，已返回列表")
        router.replace("/products")
        return
      }
      editingId.value = item.id
      applyItem(item)
      await Promise.all([
        catalogStore.fetchItemImages(item.id),
        catalogStore.fetchItemSpecs(item.id),
      ])
    } else {
      editingId.value = null
      resetForm()
    }
    editorHtml.value = form.detail || ""
  } catch (error) {
    ElMessage.error(error.message || "商品数据加载失败")
  }
}

watch(() => route.params.id, () => { loadFromRoute() }, { immediate: true })
onMounted(() => {
  if (!route.params.id) {
    catalogStore.fetchCategories().catch(() => {})
  }
})

const currentImages = computed(() =>
  editingId.value ? catalogStore.getImagesByItem(editingId.value) : [],
)
const currentSpecs = computed(() =>
  editingId.value ? catalogStore.getSpecsByItem(editingId.value) : [],
)

const buildPayload = () => ({
  ...form,
  category_id: Number(form.category_id),
  price: Number(form.price || 0),
  original_price: form.original_price ? Number(form.original_price) : null,
  stock: Number(form.stock || 0),
  weight: form.weight ? Number(form.weight) : null,
  is_hot: form.is_hot,
  is_new: form.is_new,
  is_recommend: form.is_recommend,
})

const saveProduct = async () => {
  if (!form.name || !form.category_id) {
    ElMessage.warning("请至少填写商品名称并选择所属分类")
    return
  }
  const payload = buildPayload()
  try {
    if (editingId.value) {
      const updated = await catalogStore.updateItem(editingId.value, payload)
      if (updated) {
        applyItem(updated)
      }
      ElMessage.success("商品基础资料已保存")
      return
    }
    const newItem = await catalogStore.addItem(payload)
    if (!newItem) return
    editingId.value = newItem.id
    applyItem(newItem)
    router.replace(`/products/${newItem.id}`)
    ElMessage.success("商品已创建，请继续维护相册和规格")
  } catch (error) {
    ElMessage.error(error.message || "商品保存失败")
  }
}

const goBack = () => {
  router.push("/products")
}

const uploadImageFile = async (file) => {
  const formData = new FormData()
  formData.append("file", file)
  const data = await apiRequest("/upload", { method: "POST", data: formData })
  return data?.url
}

const createUploadHandler = (setter) => async (options) => {
  try {
    const url = await uploadImageFile(options.file)
    if (url) {
      setter(url)
      options.onSuccess?.({ url })
    } else {
      throw new Error("图片上传失败")
    }
  } catch (error) {
    ElMessage.error(error.message || "图片上传失败")
    options.onError?.(error)
  }
}

const handleMainImageUpload = createUploadHandler((url) => {
  form.main_image = url
})

const imageDialogVisible = ref(false)
const imageEditingId = ref(null)
const imageForm = reactive({
  image_url: "",
  sort_order: 0,
  is_main: false,
})

const openImageDialog = (image = null) => {
  imageEditingId.value = image?.id || null
  Object.assign(imageForm, {
    image_url: image?.image_url || "",
    sort_order: image?.sort_order || 0,
    is_main: Boolean(image?.is_main),
  })
  imageDialogVisible.value = true
}
const handleGalleryUpload = createUploadHandler((url) => {
  imageForm.image_url = url
})

const saveImage = async () => {
  if (!editingId.value) return
  if (!imageForm.image_url) {
    ElMessage.warning("图片资源地址不能为空")
    return
  }
  try {
    if (imageEditingId.value) {
      await catalogStore.updateItemImage(imageEditingId.value, {
        ...imageForm,
        is_main: imageForm.is_main,
      })
    } else {
      await catalogStore.addItemImage(editingId.value, {
        ...imageForm,
        is_main: imageForm.is_main,
      })
    }
    if (imageForm.is_main) {
      form.main_image = imageForm.image_url
    }
    imageDialogVisible.value = false
    ElMessage.success("相册已更新")
  } catch (error) {
    ElMessage.error(error.message || "图片保存失败")
  }
}

const setMain = async (image) => {
  try {
    await catalogStore.setMainImage(editingId.value, image)
    form.main_image = image.image_url
    ElMessage.success("已切换主图")
  } catch (error) {
    ElMessage.error(error.message || "主图更新失败")
  }
}

const removeImage = async (image) => {
  try {
    await ElMessageBox.confirm("确定从相册中移除此图片吗？", "提示")
    await catalogStore.removeItemImage(image.id)
    ElMessage.success("图片已移除")
  } catch (error) {
    if (error?.message) {
      ElMessage.error(error.message)
    }
  }
}

const specDialogVisible = ref(false)
const specEditingId = ref(null)
const specForm = reactive({
  spec_name: "",
  spec_value: "",
  price_adjust: 0,
  stock: 0,
  image_url: "",
})

const openSpecDialog = (spec = null) => {
  specEditingId.value = spec?.id || null
  Object.assign(specForm, {
    spec_name: spec?.spec_name || "",
    spec_value: spec?.spec_value || "",
    price_adjust: spec?.price_adjust || 0,
    stock: spec?.stock || 0,
    image_url: spec?.image_url || "",
  })
  specDialogVisible.value = true
}

const handleSpecUpload = createUploadHandler((url) => {
  specForm.image_url = url
})

const saveSpec = async () => {
  if (!editingId.value) return
  if (!specForm.spec_name || !specForm.spec_value) {
    ElMessage.warning("请完善规格项的名称与对应值")
    return
  }
  try {
    if (specEditingId.value) {
      await catalogStore.updateItemSpec(specEditingId.value, { ...specForm })
    } else {
      await catalogStore.addItemSpec(editingId.value, { ...specForm })
    }
    specDialogVisible.value = false
    ElMessage.success("SKU规格项已同步")
  } catch (error) {
    ElMessage.error(error.message || "规格保存失败")
  }
}

const removeSpec = async (spec) => {
  try {
    await ElMessageBox.confirm("确定删除此规格配置吗？", "提示")
    await catalogStore.removeItemSpec(spec.id)
    ElMessage.success("规格项已移除")
  } catch (error) {
    if (error?.message) {
      ElMessage.error(error.message)
    }
  }
}
</script>

<style scoped>
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.grid-2-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.grid-3-col {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

@media (max-width: 1200px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
