<template>
  <div class="page">
    <div class="section-card">
      <div class="section-header">
        <div class="section-title">管理员管理</div>
        <div class="table-actions">
          <el-button type="primary" :icon="Plus" @click="openCreate">新增管理员</el-button>
        </div>
      </div>
    </div>

    <div class="data-table-card">
      <el-table :data="adminStore.activeAdmins" height="calc(100vh - 240px)" border stripe>
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column label="管理员账号" min-width="180">
          <template #default="scope">
            <div style="font-weight: 600; color: var(--admin-text);">{{ scope.row.username }}</div>
            <div class="inline-muted" style="font-size: 12px;">姓名：{{ scope.row.real_name }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系手机" width="140" />
        <el-table-column prop="email" label="电子邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="所属角色" width="140" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.role === 2 ? 'danger' : 'success'" effect="light">
              {{ getRoleLabel(scope.row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="账号状态" width="120" align="center">
          <template #default="scope">
            <StatusTag :options="adminStatusOptions" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button size="small" :icon="Edit" @click="openEdit(scope.row)">编辑</el-button>
              <el-button size="small" :icon="RefreshLeft" @click="resetPassword(scope.row)">重置密码</el-button>
              <el-dropdown trigger="click" style="margin-left: 8px;">
                <el-button size="small">更多<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="toggleStatus(scope.row)" :icon="Switch">
                      {{ scope.row.status === 1 ? "禁用账号" : "启用账号" }}
                    </el-dropdown-item>
                    <el-dropdown-item type="danger" @click="removeAdmin(scope.row)" :icon="Delete">
                      <span style="color: var(--admin-danger);">删除管理员</span>
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 管理员表单弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px">
      <el-form :model="form" label-width="80px" style="padding-top: 10px;">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="登录账号" :disabled="Boolean(editingId)" />
        </el-form-item>
        <el-form-item label="登录密码">
          <el-input v-model="form.password" type="password" show-password placeholder="留空则不修改" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="form.real_name" placeholder="管理员实名" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="手机号" />
        </el-form-item>
        <el-form-item label="电子邮箱">
          <el-input v-model="form.email" placeholder="邮箱地址" />
        </el-form-item>
        <div style="display: flex; gap: 10px;">
          <el-form-item label="管理角色" style="flex: 1;">
            <el-select v-model="form.role" style="width: 100%;">
              <el-option v-for="option in adminRoleOptions" :key="option.value" :label="option.label" :value="option.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态" style="flex: 1;" label-width="50px">
            <el-select v-model="form.status" style="width: 100%;">
              <el-option v-for="option in adminStatusOptions" :key="option.value" :label="option.label" :value="option.value" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAdmin">确认保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import { Plus, Edit, RefreshLeft, Switch, Delete, ArrowDown } from "@element-plus/icons-vue"
import { useAdminStore } from "@/stores/admin"
import StatusTag from "@/components/StatusTag.vue"
import { adminRoleOptions, adminStatusOptions } from "@/constants/options"
import { getOptionLabel } from "@/utils/lookup"

const adminStore = useAdminStore()

const fetchAdmins = async () => {
  try {
    await adminStore.fetchAdmins()
  } catch (error) {
    ElMessage.error(error.message || "管理员列表获取失败")
  }
}

onMounted(fetchAdmins)

const dialogVisible = ref(false)
const dialogTitle = ref("新增管理员")
const editingId = ref(null)
const form = reactive({
  username: "",
  password: "",
  real_name: "",
  phone: "",
  email: "",
  role: 1,
  status: 1,
})

const openCreate = () => {
  dialogTitle.value = "新增管理员账号"
  editingId.value = null
  Object.assign(form, {
    username: "",
    password: "",
    real_name: "",
    phone: "",
    email: "",
    role: 1,
    status: 1,
  })
  dialogVisible.value = true
}

const openEdit = (admin) => {
  dialogTitle.value = "编辑管理员权限"
  editingId.value = admin.id
  Object.assign(form, {
    username: admin.username,
    password: "",
    real_name: admin.real_name,
    phone: admin.phone,
    email: admin.email,
    role: admin.role,
    status: admin.status,
  })
  dialogVisible.value = true
}

const saveAdmin = async () => {
  if (!form.username) {
    ElMessage.warning("请输入登录账号")
    return
  }
  if (!editingId.value && !form.password) {
    ElMessage.warning("请设置初始登录密码")
    return
  }
  try {
    if (editingId.value) {
      const payload = {
        real_name: form.real_name,
        phone: form.phone,
        email: form.email,
        role: form.role,
        status: form.status,
      }
      if (form.password) {
        payload.password = form.password
      }
      await adminStore.updateAdmin(editingId.value, payload)
      ElMessage.success("管理员资料已成功更新")
    } else {
      await adminStore.addAdmin({ ...form })
      ElMessage.success("新管理员账号已创建成功")
    }
    dialogVisible.value = false
  } catch (error) {
    ElMessage.error(error.message || "管理员保存失败")
  }
}

const resetPassword = async (admin) => {
  try {
    await ElMessageBox.confirm(`确认要将管理员 ${admin.username} 的密码重置为 123456 吗？`, "重置提示")
    await adminStore.resetPassword(admin.id)
    ElMessage.success("密码已成功重置")
  } catch (e) {
    if (e?.message) {
      ElMessage.error(e.message)
    }
  }
}

const toggleStatus = async (admin) => {
  const isBlocking = admin.status === 1
  try {
    await ElMessageBox.confirm(`确认要${isBlocking ? '禁用' : '启用'}该管理员账号吗？`, "状态变更确认")
    await adminStore.toggleStatus(admin.id)
    ElMessage.success(`管理员账号已${isBlocking ? '禁用' : '启用'}`)
  } catch (e) {
    if (e?.message) {
      ElMessage.error(e.message)
    }
  }
}

const removeAdmin = async (admin) => {
  try {
    await ElMessageBox.confirm(`确认要永久删除管理员 ${admin.username} 吗？`, "删除警告", {
      confirmButtonText: "确定删除",
      cancelButtonText: "取消",
      type: "error",
    })
    await adminStore.removeAdmin(admin.id)
    ElMessage.success("管理员已彻底从系统中移除")
  } catch (error) {
    if (error?.message) {
      ElMessage.error(error.message)
    }
  }
}

const getRoleLabel = (value) => getOptionLabel(adminRoleOptions, value)
</script>
