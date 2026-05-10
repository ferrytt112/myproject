<template>
  <div class="page">
    <div class="section-card">
      <div class="section-header">
        <div class="section-title">用户列表</div>
        <div class="table-actions">
          <el-button type="primary" :icon="Plus" @click="openCreate">新增用户</el-button>
          <el-button :icon="Refresh" @click="resetFilters">重置筛选</el-button>
        </div>
      </div>
      <div class="toolbar">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索用户名/手机号/邮箱..."
          :prefix-icon="Search"
          clearable
          style="width: 260px"
        />
        <el-select v-model="filters.status" placeholder="用户状态" clearable style="width: 140px">
          <el-option
            v-for="option in userStatusOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
      </div>
    </div>

    <div class="data-table-card">
      <el-table :data="filteredUsers" height="calc(100vh - 320px)" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="用户信息" min-width="200">
          <template #default="scope">
            <div style="display: flex; align-items: center; gap: 12px;">
              <el-avatar :size="36" :src="scope.row.avatar" style="background-color: var(--admin-primary-light); color: var(--admin-primary);">
                {{ scope.row.nickname?.slice(0, 1) || "用" }}
              </el-avatar>
              <div style="overflow: hidden;">
                <div style="font-weight: 600; color: var(--admin-text);">{{ scope.row.nickname || scope.row.username }}</div>
                <div class="inline-muted" style="font-size: 12px;">{{ scope.row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="状态" width="100" align="center">
          <template #default="scope">
            <StatusTag :options="userStatusOptions" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="最近登录" width="170">
          <template #default="scope">
            <span style="color: var(--admin-muted); font-size: 13px;">
              {{ formatDateTime(scope.row.last_login_time) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button size="small" :icon="View" @click="openDetail(scope.row)">详情</el-button>
              <el-button size="small" :icon="Edit" @click="openEdit(scope.row)">编辑</el-button>
              <el-dropdown trigger="click" style="margin-left: 8px;">
                <el-button size="small">更多<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="toggleStatus(scope.row)">
                      {{ scope.row.status === 1 ? "禁用账号" : "启用账号" }}
                    </el-dropdown-item>
                    <el-dropdown-item type="danger" @click="removeUser(scope.row)">
                      <span style="color: var(--admin-danger);">删除用户</span>
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 用户表单弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" label-width="80px" class="drawer-form" style="padding: 10px 0;">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="登录账号" :disabled="Boolean(editingId)" />
        </el-form-item>
        <el-form-item label="登录密码">
          <el-input v-model="form.password" placeholder="留空则不修改" type="password" show-password />
        </el-form-item>
        <el-form-item label="用户昵称">
          <el-input v-model="form.nickname" placeholder="显示名称" />
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="form.phone" placeholder="联系手机" />
        </el-form-item>
        <el-form-item label="电子邮箱">
          <el-input v-model="form.email" placeholder="联系邮箱" />
        </el-form-item>
        <div style="display: flex; gap: 20px;">
          <el-form-item label="性别" style="flex: 1;">
            <el-select v-model="form.gender" placeholder="请选择">
              <el-option v-for="option in genderOptions" :key="option.value" :label="option.label" :value="option.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态" style="flex: 1;">
            <el-select v-model="form.status" placeholder="请选择">
              <el-option v-for="option in userStatusOptions" :key="option.value" :label="option.label" :value="option.value" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="用户生日">
          <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="头像URL">
          <el-input v-model="form.avatar" placeholder="图片链接" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div style="padding-bottom: 10px;">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">保存并提交</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" size="720px" title="用户综合档案">
      <div v-if="selectedUser" class="drawer-form" style="padding: 0 20px 20px;">
        <el-descriptions :column="2" border title="基本资料">
          <el-descriptions-item label="用户名">{{ selectedUser.username }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ selectedUser.nickname }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ selectedUser.phone || "未绑定" }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ selectedUser.email || "未绑定" }}</el-descriptions-item>
          <el-descriptions-item label="账号状态">
            <StatusTag :options="userStatusOptions" :value="selectedUser.status" />
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatDateTime(selectedUser.created_at) }}</el-descriptions-item>
        </el-descriptions>

        <el-tabs style="margin-top: 24px;">
          <el-tab-pane label="收货地址">
            <div class="table-actions" style="margin-bottom: 16px;">
              <el-button type="primary" size="small" :icon="Plus" @click="openAddressDialog()">新增收货地址</el-button>
            </div>
            <el-table :data="userAddresses" max-height="300" border>
              <el-table-column prop="receiver_name" label="收货人" width="100" />
              <el-table-column prop="receiver_phone" label="联系电话" width="120" />
              <el-table-column label="收货地址">
                <template #default="scope">
                  <div style="font-size: 13px;">{{ formatAddress(scope.row) }}</div>
                </template>
              </el-table-column>
              <el-table-column label="默认" width="70" align="center">
                <template #default="scope">
                  <el-tag v-if="scope.row.is_default" size="small" type="success" effect="plain">是</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="140" align="center">
                <template #default="scope">
                  <el-button link type="primary" size="small" @click="openAddressDialog(scope.row)">编辑</el-button>
                  <el-button link type="danger" size="small" @click="removeAddress(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="购物车">
            <el-table :data="userCartItems" max-height="300" border>
              <el-table-column label="商品名称">
                <template #default="scope">
                  {{ getItemName(scope.row.item_id) }}
                </template>
              </el-table-column>
              <el-table-column prop="quantity" label="数量" width="80" align="center" />
              <el-table-column label="选定规格">
                <template #default="scope">
                  {{ getSpecName(scope.row.item_spec_id) }}
                </template>
              </el-table-column>
              <el-table-column label="勾选" width="70" align="center">
                <template #default="scope">
                  <el-icon v-if="scope.row.is_selected" color="var(--admin-success)"><CircleCheck /></el-icon>
                  <el-icon v-else color="var(--admin-muted)"><CircleClose /></el-icon>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="用户行为">
            <el-table :data="userBehaviors" max-height="300" border>
              <el-table-column label="行为类型" width="100">
                <template #default="scope">
                  <el-tag size="small" effect="plain">{{ getBehaviorLabel(scope.row.behavior_type) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="涉及商品">
                <template #default="scope">
                  {{ getItemName(scope.row.item_id) }}
                </template>
              </el-table-column>
              <el-table-column prop="behavior_value" label="记录值/关键词" />
              <el-table-column label="发生时间" width="160">
                <template #default="scope">
                  <span style="font-size: 12px; color: var(--admin-muted);">{{ formatDateTime(scope.row.created_at) }}</span>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-drawer>

    <!-- 地址编辑弹窗 -->
    <el-dialog v-model="addressDialogVisible" title="收货地址管理" width="460px" append-to-body>
      <el-form :model="addressForm" label-width="80px" style="padding-top: 10px;">
        <el-form-item label="收货人">
          <el-input v-model="addressForm.receiver_name" placeholder="姓名" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="addressForm.receiver_phone" placeholder="手机号" />
        </el-form-item>
        <div style="display: flex; gap: 10px;">
          <el-form-item label="省份" style="flex: 1;">
            <el-input v-model="addressForm.province" />
          </el-form-item>
          <el-form-item label="城市" label-width="40px" style="flex: 1;">
            <el-input v-model="addressForm.city" />
          </el-form-item>
        </div>
        <el-form-item label="区/县">
          <el-input v-model="addressForm.district" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="addressForm.detail_address" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="addressForm.is_default" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">确认保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import { Plus, Refresh, Search, View, Edit, ArrowDown, CircleCheck, CircleClose } from "@element-plus/icons-vue"
import { useUserStore } from "@/stores/users"
import { useCatalogStore } from "@/stores/catalog"
import StatusTag from "@/components/StatusTag.vue"
import { behaviorTypeOptions, genderOptions, userStatusOptions } from "@/constants/options"
import { formatDateTime } from "@/utils/format"
import { getOptionLabel } from "@/utils/lookup"

const userStore = useUserStore()
const catalogStore = useCatalogStore()

const fetchUsers = async () => {
  try {
    await Promise.all([
      userStore.fetchUsers(),
      catalogStore.fetchItems(),
    ])
  } catch (error) {
    ElMessage.error(error.message || "用户列表获取失败")
  }
}

onMounted(fetchUsers)

const filters = reactive({
  keyword: "",
  status: "",
})

const filteredUsers = computed(() => {
  return userStore.activeUsers.filter((user) => {
    const keywordMatched =
      !filters.keyword ||
      [user.username, user.nickname, user.phone, user.email]
        .filter(Boolean)
        .some((field) => field.includes(filters.keyword))
    const statusMatched = filters.status === "" || user.status === filters.status
    return keywordMatched && statusMatched
  })
})

const dialogVisible = ref(false)
const dialogTitle = ref("新增用户")
const editingId = ref(null)
const formRef = ref(null)
const form = reactive({
  username: "",
  password: "",
  nickname: "",
  phone: "",
  email: "",
  gender: 0,
  birthday: "",
  avatar: "",
  status: 1,
})

const mobilePattern = /^1[3-9]\d{9}$/
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

const isHttpUrl = (value) => {
  if (!value) return true
  try {
    const url = new URL(value)
    return ["http:", "https:"].includes(url.protocol)
  } catch {
    return false
  }
}

const detailVisible = ref(false)
const selectedUser = ref(null)

const addressDialogVisible = ref(false)
const addressEditingId = ref(null)
const addressForm = reactive({
  receiver_name: "",
  receiver_phone: "",
  province: "",
  city: "",
  district: "",
  detail_address: "",
  postal_code: "",
  is_default: false,
})

const openCreate = () => {
  dialogTitle.value = "新增用户"
  editingId.value = null
  Object.assign(form, {
    username: "",
    password: "",
    nickname: "",
    phone: "",
    email: "",
    gender: 0,
    birthday: "",
    avatar: "",
    status: 1,
  })
  dialogVisible.value = true
}

const openEdit = (user) => {
  dialogTitle.value = "编辑用户资料"
  editingId.value = user.id
  Object.assign(form, {
    username: user.username,
    password: "",
    nickname: user.nickname,
    phone: user.phone,
    email: user.email,
    gender: user.gender,
    birthday: user.birthday,
    avatar: user.avatar,
    status: user.status,
  })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.username) {
    ElMessage.warning("请输入用户名")
    return
  }
  if (form.password && form.password.length < 6) {
    ElMessage.warning("密码长度至少 6 位")
    return
  }
  if (form.phone && !mobilePattern.test(form.phone)) {
    ElMessage.warning("手机号格式不正确，请输入 11 位中国大陆手机号")
    return
  }
  if (form.email && !emailPattern.test(form.email)) {
    ElMessage.warning("邮箱格式不正确")
    return
  }
  if (form.avatar && !isHttpUrl(form.avatar)) {
    ElMessage.warning("头像 URL 仅支持 http 或 https 地址")
    return
  }
  const normalizedBirthday =
    typeof form.birthday === "string" && form.birthday.trim()
      ? form.birthday.trim()
      : null
  try {
    if (editingId.value) {
      const payload = {
        nickname: form.nickname,
        phone: form.phone,
        email: form.email,
        avatar: form.avatar,
        gender: form.gender,
        status: form.status,
      }
      if (normalizedBirthday) {
        payload.birthday = normalizedBirthday
      }
      if (form.password) {
        payload.password = form.password
      }
      await userStore.updateUser(editingId.value, payload)
      ElMessage.success("用户信息已更新")
    } else {
      if (!form.password) {
        ElMessage.warning("请输入初始登录密码")
        return
      }
      const payload = { ...form }
      if (normalizedBirthday) {
        payload.birthday = normalizedBirthday
      } else {
        delete payload.birthday
      }
      await userStore.addUser(payload)
      ElMessage.success("新用户已成功录入")
    }
    dialogVisible.value = false
  } catch (error) {
    ElMessage.error(error.message || "用户保存失败")
  }
}

const openDetail = async (user) => {
  selectedUser.value = user
  detailVisible.value = true
  try {
    await Promise.all([
      userStore.fetchUserAddresses(user.id),
      userStore.fetchUserCart(user.id),
      userStore.fetchUserBehaviors(user.id),
      userStore.fetchUserFavorites(user.id),
    ])
    const cartItems = userStore.getCartByUser(user.id)
    const itemIds = [...new Set(cartItems.map((item) => item.item_id).filter(Boolean))]
    await Promise.all(itemIds.map((itemId) => catalogStore.fetchItemSpecs(itemId)))
  } catch (error) {
    ElMessage.error(error.message || "用户详情加载失败")
  }
}

const toggleStatus = async (user) => {
  try {
    const action = user.status === 1 ? "禁用" : "启用"
    await ElMessageBox.confirm(
      `确认要${action}该用户账号吗？`,
      "提示",
      { confirmButtonText: "确认", cancelButtonText: "取消", type: "warning" }
    )
    await userStore.toggleUserStatus(user.id)
    ElMessage.success(`用户账号已${action}`)
  } catch (error) {
    if (error?.message) {
      ElMessage.error(error.message)
    }
  }
}

const removeUser = async (user) => {
  try {
    await ElMessageBox.confirm("确认要彻底删除该用户及其相关数据吗？此操作不可逆。", "极端警告", {
      confirmButtonText: "确定删除",
      cancelButtonText: "取消",
      type: "error",
    })
    await userStore.removeUser(user.id)
    ElMessage.success("用户已从系统中移除")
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

const userAddresses = computed(() =>
  selectedUser.value ? userStore.getAddressesByUser(selectedUser.value.id) : [],
)
const userCartItems = computed(() =>
  selectedUser.value ? userStore.getCartByUser(selectedUser.value.id) : [],
)
const userFavorites = computed(() =>
  selectedUser.value ? userStore.getFavoritesByUser(selectedUser.value.id) : [],
)
const userBehaviors = computed(() =>
  selectedUser.value ? userStore.getBehaviorsByUser(selectedUser.value.id) : [],
)

const formatAddress = (address) =>
  `${address.province}${address.city}${address.district}${address.detail_address}`

const getItemName = (itemId) => catalogStore.getItemById(itemId)?.name || "-"
const getSpecName = (specId) => {
  if (!specId) return "-"
  const spec = catalogStore.getSpecById(specId)
  return spec ? `${spec.spec_name} ${spec.spec_value}` : "-"
}
const getBehaviorLabel = (value) => getOptionLabel(behaviorTypeOptions, value)

const openAddressDialog = (address = null) => {
  addressEditingId.value = address?.id || null
  Object.assign(addressForm, {
    receiver_name: address?.receiver_name || "",
    receiver_phone: address?.receiver_phone || "",
    province: address?.province || "",
    city: address?.city || "",
    district: address?.district || "",
    detail_address: address?.detail_address || "",
    postal_code: address?.postal_code || "",
    is_default: Boolean(address?.is_default),
  })
  addressDialogVisible.value = true
}

const saveAddress = async () => {
  if (!selectedUser.value) return
  if (!addressForm.receiver_name || !addressForm.receiver_phone) {
    ElMessage.warning("请完善收货人联系方式")
    return
  }
  if (!mobilePattern.test(addressForm.receiver_phone)) {
    ElMessage.warning("收货人手机号格式不正确")
    return
  }
  if (!addressForm.province || !addressForm.city || !addressForm.district || !addressForm.detail_address) {
    ElMessage.warning("请完善省市区和详细地址信息")
    return
  }
  try {
    if (addressEditingId.value) {
      await userStore.updateAddress(selectedUser.value.id, addressEditingId.value, {
        ...addressForm,
        is_default: addressForm.is_default,
      })
    } else {
      await userStore.addAddress(selectedUser.value.id, {
        ...addressForm,
        is_default: addressForm.is_default,
      })
    }
    addressDialogVisible.value = false
    ElMessage.success("地址库已同步更新")
  } catch (error) {
    ElMessage.error(error.message || "地址保存失败")
  }
}

const removeAddress = async (address) => {
  try {
    await ElMessageBox.confirm("确定删除该收货地址吗？", "提示", { type: "warning" })
    await userStore.removeAddress(selectedUser.value.id, address.id)
    ElMessage.success("收货地址已移除")
  } catch (error) {
    if (error?.message) {
      ElMessage.error(error.message)
    }
  }
}
</script>
