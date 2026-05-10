<template>
  <div class="page">
    <div class="container profile">
      <aside class="card sidebar">
        <div class="user-card">
          <div class="avatar">
            <img v-if="avatarUrl" :src="avatarUrl" alt="头像" />
            <span v-else>{{ userInitial }}</span>
          </div>
          <div class="user-info">
            <h3>{{ userStore.currentUser?.nickname || "游客" }}</h3>
            <p>{{ userStore.currentUser?.email || "未绑定邮箱" }}</p>
          </div>
        </div>
        <nav class="menu">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            class="menu-item"
            :class="{ active: activeTab === tab.key }"
            @click="activeTab = tab.key"
          >
            <svg v-if="tab.key === 'profile'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            <svg v-else-if="tab.key === 'address'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
              <circle cx="12" cy="10" r="3"/>
            </svg>
            <svg v-else-if="tab.key === 'favorites'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
            </svg>
            <svg v-else-if="tab.key === 'reviews'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
            </svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12 6 12 12 16 14"/>
            </svg>
            <span>{{ tab.label }}</span>
          </button>
        </nav>
      </aside>

      <section class="content">
        <div v-if="!userStore.isLoggedIn" class="card welcome-card">
          <div class="welcome-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
          </div>
          <h2>欢迎登录</h2>
          <p>登录后可管理订单、地址和收藏。</p>
          <router-link class="btn btn-primary btn-lg" to="/auth">去登录</router-link>
        </div>

        <div v-else class="card section" v-show="activeTab === 'profile'">
          <SectionTitle title="个人资料" subtitle="完善你的账号信息" />
          <div class="avatar-upload">
            <div class="avatar-preview">
              <img v-if="avatarUrl" :src="avatarUrl" alt="头像" />
              <span v-else>{{ userInitial }}</span>
            </div>
            <div class="avatar-actions">
              <label class="btn btn-outline btn-sm" :class="{ disabled: avatarUploading }">
                <input
                  class="avatar-input"
                  type="file"
                  accept="image/*"
                  :disabled="avatarUploading"
                  @change="onAvatarChange"
                />
                {{ avatarUploading ? "上传中..." : "上传头像" }}
              </label>
              <p class="avatar-hint">支持 JPG/PNG，10MB 以内</p>
            </div>
          </div>
          <div class="form-grid">
            <div class="form-group">
              <label>昵称</label>
              <input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </div>
            <div class="form-group">
              <label>邮箱</label>
              <input v-model="profileForm.email" type="email" placeholder="请输入邮箱" />
            </div>
            <div class="form-group">
              <label>手机号</label>
              <input v-model="profileForm.phone" placeholder="请输入手机号" />
            </div>
            <div class="form-group">
              <label>性别</label>
              <select v-model.number="profileForm.gender">
                <option :value="0">未知</option>
                <option :value="1">男</option>
                <option :value="2">女</option>
              </select>
            </div>
            <div class="form-group">
              <label>生日</label>
              <input v-model="profileForm.birthday" type="date" />
            </div>
          </div>
          <div class="form-actions">
            <button class="btn btn-primary" @click="saveProfile">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z"/>
                <polyline points="17 21 17 13 7 13 7 21"/>
                <polyline points="7 3 7 8 15 8"/>
              </svg>
              保存资料
            </button>
          </div>
        </div>

        <div class="card section" v-show="activeTab === 'address'">
          <SectionTitle title="收货地址" subtitle="管理常用收货信息" />
          <div v-if="userStore.userAddresses.length" class="address-list">
            <div v-for="address in userStore.userAddresses" :key="address.id" class="address-item">
              <div class="address-content">
                <div class="address-header">
                  <strong>{{ address.receiver_name }}</strong>
                  <span class="phone">{{ address.receiver_phone }}</span>
                  <span v-if="address.is_default" class="badge badge-primary">默认</span>
                </div>
                <p class="address-detail">
                  {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail_address }}
                </p>
              </div>
              <div class="address-actions">
                <button class="btn btn-sm btn-outline" @click="setDefault(address.id)" :disabled="address.is_default">
                  设为默认
                </button>
                <button class="btn btn-sm btn-outline" @click="editAddress(address)">编辑</button>
                <button class="btn btn-sm btn-ghost btn-danger" @click="removeAddress(address.id)">删除</button>
              </div>
            </div>
          </div>
          <EmptyState v-else message="暂无地址" icon="package">
            <p class="empty-hint">添加收货地址，方便下单</p>
          </EmptyState>

          <div class="divider"></div>
          <div class="address-form">
            <h4 class="form-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="5" x2="12" y2="19"/>
                <line x1="5" y1="12" x2="19" y2="12"/>
              </svg>
              {{ addressDraft.id ? "编辑地址" : "新增地址" }}
            </h4>
            <div class="form-row">
              <div class="form-group">
                <label>收货人</label>
                <input v-model="addressDraft.receiver_name" placeholder="收货人姓名" />
              </div>
              <div class="form-group">
                <label>联系电话</label>
                <input v-model="addressDraft.receiver_phone" placeholder="联系电话" />
              </div>
            </div>
            <div class="form-row form-row-3">
              <div class="form-group">
                <label>省份</label>
                <input v-model="addressDraft.province" placeholder="省份" />
              </div>
              <div class="form-group">
                <label>城市</label>
                <input v-model="addressDraft.city" placeholder="城市" />
              </div>
              <div class="form-group">
                <label>区县</label>
                <input v-model="addressDraft.district" placeholder="区县" />
              </div>
            </div>
            <div class="form-group">
              <label>详细地址</label>
              <input v-model="addressDraft.detail_address" placeholder="详细地址（街道、楼栋、门牌号等）" />
            </div>
            <label class="checkbox-label">
              <input type="checkbox" v-model="addressDraft.is_default" />
              <span>设为默认地址</span>
            </label>
            <div class="form-actions">
              <button class="btn btn-primary" @click="saveAddress">保存地址</button>
              <button v-if="addressDraft.id" class="btn btn-ghost" @click="resetAddressForm">取消编辑</button>
            </div>
          </div>
        </div>

        <div class="card section" v-show="activeTab === 'favorites'">
          <SectionTitle title="我的收藏" subtitle="随时找回心仪商品" />
          <div v-if="favoriteItems.length" class="grid grid-3">
            <ItemCard v-for="item in favoriteItems" :key="item.id" :item="item" />
          </div>
          <EmptyState v-else message="暂无收藏商品" icon="favorite">
            <p class="empty-hint">去逛逛，收藏喜欢的商品吧</p>
          </EmptyState>
        </div>

        <div class="card section" v-show="activeTab === 'reviews'">
          <SectionTitle title="我的评价" subtitle="查看已提交的评价" />
          <div v-if="userReviews.length" class="review-list">
            <div v-for="review in userReviews" :key="review.id" class="review-card">
              <div class="review-header">
                <strong>{{ getItemName(review.item_id) }}</strong>
                <RatingStars :rating="review.rating" />
              </div>
              <p class="review-content">{{ review.content }}</p>
              <span class="review-time">{{ formatDateTime(review.created_at) }}</span>
            </div>
          </div>
          <EmptyState v-else message="暂无评价" icon="orders">
            <p class="empty-hint">购买商品后可以评价哦</p>
          </EmptyState>
        </div>

        <div class="card section" v-show="activeTab === 'behavior'">
          <SectionTitle title="行为记录" subtitle="记录你的浏览与搜索足迹" />
          <div v-if="behaviorStore.userBehaviors.length" class="behavior-list">
            <div v-for="item in behaviorStore.userBehaviors" :key="item.id" class="behavior-item">
              <span class="behavior-type" :class="getBehaviorClass(item.behavior_type)">
                {{ behaviorTypeMap[item.behavior_type] }}
              </span>
              <span class="behavior-text">{{ getBehaviorText(item) }}</span>
              <span class="behavior-time">{{ formatDateTime(item.created_at) }}</span>
            </div>
          </div>
          <EmptyState v-else message="暂无行为记录" icon="search">
            <p class="empty-hint">浏览和搜索商品后，记录将显示在这里</p>
          </EmptyState>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from "vue"
import { useUserStore } from "@/stores/user"
import { useBehaviorStore } from "@/stores/behavior"
import { useOrdersStore } from "@/stores/orders"
import { useCatalogStore } from "@/stores/catalog"
import { useToastStore } from "@/stores/toast"
import { behaviorTypeMap, formatDateTime } from "@/utils/format"
import { apiRequest } from "@/utils/request"
import { normalizeAssetUrl } from "@/utils/media"
import SectionTitle from "@/components/SectionTitle.vue"
import ItemCard from "@/components/ItemCard.vue"
import EmptyState from "@/components/EmptyState.vue"
import RatingStars from "@/components/RatingStars.vue"

const userStore = useUserStore()
const behaviorStore = useBehaviorStore()
const ordersStore = useOrdersStore()
const catalogStore = useCatalogStore()
const toast = useToastStore()

const tabs = [
  { key: "profile", label: "个人资料" },
  { key: "address", label: "收货地址" },
  { key: "favorites", label: "我的收藏" },
  { key: "reviews", label: "我的评价" },
  { key: "behavior", label: "行为记录" },
]

const activeTab = ref("profile")
const avatarUploading = ref(false)

const profileForm = reactive({
  nickname: userStore.currentUser?.nickname || "",
  email: userStore.currentUser?.email || "",
  phone: userStore.currentUser?.phone || "",
  gender: userStore.currentUser?.gender || 0,
  birthday: userStore.currentUser?.birthday || "",
})

const addressDraft = reactive({
  id: null,
  receiver_name: "",
  receiver_phone: "",
  province: "",
  city: "",
  district: "",
  detail_address: "",
  is_default: false,
})

const mobilePhonePattern = /^1\d{10}$/
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

const buildAddressPayload = () => ({
  receiver_name: addressDraft.receiver_name.trim(),
  receiver_phone: addressDraft.receiver_phone.trim(),
  province: addressDraft.province.trim(),
  city: addressDraft.city.trim(),
  district: addressDraft.district.trim(),
  detail_address: addressDraft.detail_address.trim(),
  is_default: Boolean(addressDraft.is_default),
})

const userInitial = computed(() => userStore.currentUser?.nickname?.slice(0, 1) || "访")
const avatarUrl = computed(() => normalizeAssetUrl(userStore.currentUser?.avatar || ""))

const favoriteItems = computed(() => {
  const ids = behaviorStore.favoriteItems.map((fav) => fav.item_id)
  return catalogStore.activeItems.filter((item) => ids.includes(item.id))
})

const userReviews = computed(() => ordersStore.userReviews)

const getItemName = (itemId) => catalogStore.getItemById(itemId)?.name || "未知商品"

const getBehaviorText = (behavior) => {
  if (behavior.behavior_type === 5) {
    return `搜索：${behavior.behavior_value}`
  }
  const item = catalogStore.getItemById(behavior.item_id)
  return item ? `商品：${item.name}` : "-"
}

const getBehaviorClass = (type) => {
  const classMap = { 1: "view", 2: "favorite", 3: "cart", 4: "order", 5: "search" }
  return classMap[type] || ""
}

const validateProfile = (payload) => {
  if (payload.email && !emailPattern.test(payload.email)) {
    toast.show("请输入正确的邮箱地址", { type: "warning" })
    return false
  }
  if (payload.phone && !mobilePhonePattern.test(payload.phone)) {
    toast.show("请输入正确的 11 位手机号", { type: "warning" })
    return false
  }
  return true
}

const saveProfile = async () => {
  const payload = {
    ...profileForm,
    nickname: profileForm.nickname.trim(),
    email: profileForm.email.trim(),
    phone: profileForm.phone.trim(),
  }
  if (!validateProfile(payload)) return
  const result = await userStore.updateProfile(payload)
  if (result?.ok === false) {
    toast.show(result.message || "资料保存失败", { type: "error" })
    return
  }
  toast.show("资料已保存", { type: "success" })
}

const toRelativeUploadPath = (url) => {
  if (!url) return ""
  let path = url
  if (url.startsWith("http://") || url.startsWith("https://")) {
    try {
      path = new URL(url).pathname
    } catch (error) {
      path = url
    }
  }
  if (path.startsWith("/")) {
    path = path.slice(1)
  }
  if (path.startsWith("static/")) {
    path = path.slice("static/".length)
  }
  return path
}

const onAvatarChange = async (event) => {
  const file = event.target.files?.[0]
  if (!file) return
  if (!file.type.startsWith("image/")) {
    toast.show("请选择图片文件", { type: "warning" })
    event.target.value = ""
    return
  }
  if (file.size > 10 * 1024 * 1024) {
    toast.show("头像大小不能超过 10MB", { type: "warning" })
    event.target.value = ""
    return
  }
  avatarUploading.value = true
  try {
    const formData = new FormData()
    formData.append("file", file)
    const data = await apiRequest("/upload", { method: "POST", data: formData })
    const relativePath = toRelativeUploadPath(data?.url || "")
    if (!relativePath) {
      throw new Error("上传失败")
    }
    const updateResult = await userStore.updateProfile({ avatar: relativePath })
    if (!updateResult.ok) {
      throw new Error(updateResult.message || "头像更新失败")
    }
    toast.show("头像已更新", { type: "success" })
  } catch (error) {
    toast.show(error.message || "头像上传失败", { type: "error" })
  } finally {
    avatarUploading.value = false
    event.target.value = ""
  }
}

watch(
  () => userStore.currentUser,
  (value) => {
    if (!value) return
    Object.assign(profileForm, {
      nickname: value.nickname || "",
      email: value.email || "",
      phone: value.phone || "",
      gender: value.gender || 0,
      birthday: value.birthday || "",
    })
  },
)

const setDefault = async (addressId) => {
  const result = await userStore.setDefaultAddress(addressId)
  if (result?.ok === false) {
    toast.show(result.message || "默认地址设置失败", { type: "error" })
    return
  }
  toast.show("默认地址已更新", { type: "success" })
}

const editAddress = (address) => {
  Object.assign(addressDraft, {
    id: address?.id || null,
    receiver_name: address?.receiver_name || "",
    receiver_phone: address?.receiver_phone || "",
    province: address?.province || "",
    city: address?.city || "",
    district: address?.district || "",
    detail_address: address?.detail_address || "",
    is_default: Boolean(address?.is_default),
  })
}

const removeAddress = async (addressId) => {
  const result = await userStore.removeAddress(addressId)
  if (result?.ok === false) {
    toast.show(result.message || "地址删除失败", { type: "error" })
    return
  }
  toast.show("地址已删除", { type: "success" })
}

const resetAddressForm = () => {
  Object.assign(addressDraft, {
    id: null,
    receiver_name: "",
    receiver_phone: "",
    province: "",
    city: "",
    district: "",
    detail_address: "",
    is_default: false,
  })
}

const validateAddress = () => {
  const payload = buildAddressPayload()
  const missing = []
  if (!payload.receiver_name) missing.push("收货人")
  if (!payload.receiver_phone) missing.push("联系电话")
  if (!payload.province) missing.push("省份")
  if (!payload.city) missing.push("城市")
  if (!payload.district) missing.push("区县")
  if (!payload.detail_address) missing.push("详细地址")
  if (missing.length) {
    toast.show(`请完善收货地址：${missing.join("、")}`, { type: "warning" })
    return false
  }
  if (!mobilePhonePattern.test(payload.receiver_phone)) {
    toast.show("请输入正确的 11 位手机号", { type: "warning" })
    return false
  }
  return true
}

const saveAddress = async () => {
  if (!validateAddress()) return
  const payload = buildAddressPayload()
  if (addressDraft.id) {
    const result = await userStore.updateAddress(addressDraft.id, payload)
    if (result?.ok === false) {
      toast.show(result.message || "地址更新失败", { type: "error" })
      return
    }
    toast.show("地址已更新", { type: "success" })
  } else {
    const result = await userStore.addAddress(payload)
    if (result?.ok === false) {
      toast.show(result.message || "地址保存失败", { type: "error" })
      return
    }
    toast.show("地址已保存", { type: "success" })
  }
  resetAddressForm()
}

const notifyIfError = (result, fallback) => {
  if (!result || result.ok !== false) return
  if (result.message === "请先登录") return
  toast.show(result.message || fallback, { type: "error" })
}

onMounted(async () => {
  if (!userStore.isLoggedIn) return
  notifyIfError(await userStore.fetchAddresses(), "地址加载失败")
  notifyIfError(await behaviorStore.fetchBehaviors(), "行为记录加载失败")
  notifyIfError(await behaviorStore.fetchFavorites(), "收藏加载失败")
  notifyIfError(await ordersStore.fetchUserReviews(), "评价加载失败")
})
</script>

<style scoped>
.profile {
  display: grid;
  grid-template-columns: 250px 1fr;
  gap: 16px;
}

.sidebar {
  padding: 16px;
  position: sticky;
  top: calc(var(--header-height) + 18px);
  align-self: start;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 14px;
  margin-bottom: 14px;
  border-bottom: 1px solid var(--color-border);
}

.avatar {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--color-primary-500), var(--color-primary));
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-info h3 {
  font-size: 15px;
  margin-bottom: 3px;
}

.user-info p {
  font-size: 12px;
  color: var(--color-muted);
}

.menu {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 36px;
  padding: 0 10px;
  border-radius: 9px;
  color: var(--color-text-secondary);
  font-size: 13px;
  font-weight: 600;
}

.menu-item svg {
  width: 16px;
  height: 16px;
}

.menu-item:hover {
  background: var(--color-surface);
}

.menu-item.active {
  color: var(--color-primary-700);
  background: var(--color-primary-50);
  border: 1px solid var(--color-primary-100);
}

.section {
  padding: 16px;
  margin-bottom: 12px;
}

.welcome-card {
  padding: 42px 18px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.welcome-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: var(--color-primary-50);
  color: var(--color-primary-700);
  display: flex;
  align-items: center;
  justify-content: center;
}

.welcome-icon svg {
  width: 30px;
  height: 30px;
}

.form-grid,
.form-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.form-row-3 {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 10px;
  border: 1px dashed var(--color-border-strong);
  background: var(--color-surface);
  margin-bottom: 14px;
}

.avatar-preview {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-500));
  color: #fff;
  font-size: 24px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.avatar-input {
  display: none;
}

.avatar-hint {
  font-size: 12px;
  color: var(--color-muted);
}

.btn.disabled {
  opacity: 0.55;
  pointer-events: none;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-actions {
  margin-top: 4px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.form-title {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
  font-size: 14px;
}

.form-title svg {
  width: 16px;
  height: 16px;
  color: var(--color-primary-700);
}

.checkbox-label {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  margin-bottom: 6px;
}

.checkbox-label input {
  width: 16px;
  height: 16px;
  accent-color: var(--color-primary);
}

.address-list,
.review-list,
.behavior-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.address-item,
.review-card {
  padding: 12px;
  border-radius: 10px;
  border: 1px solid var(--color-border);
  background: #fff;
}

.address-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.address-header {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.address-header strong {
  font-size: 14px;
}

.address-header .phone,
.address-detail,
.review-time,
.empty-hint {
  font-size: 12px;
  color: var(--color-muted);
}

.address-actions {
  display: inline-flex;
  gap: 6px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.address-form {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-top: 12px;
}

.review-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.review-content {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.behavior-item {
  display: grid;
  grid-template-columns: 78px 1fr 120px;
  gap: 10px;
  align-items: center;
  padding: 10px;
  border-radius: 10px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
}

.behavior-type {
  height: 24px;
  line-height: 24px;
  text-align: center;
  border-radius: var(--radius-full);
  font-size: 11px;
  font-weight: 700;
  color: var(--color-muted);
  background: #ffffff;
}

.behavior-type.view {
  color: var(--color-primary-700);
  background: var(--color-primary-50);
}

.behavior-type.favorite {
  color: var(--color-danger);
  background: var(--color-danger-50);
}

.behavior-type.cart {
  color: var(--color-warning);
  background: var(--color-warning-50);
}

.behavior-type.order {
  color: var(--color-success);
  background: var(--color-success-50);
}

.behavior-type.search {
  color: #0c4a6e;
  background: #e0f2fe;
}

.behavior-text {
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.behavior-time {
  text-align: right;
  font-size: 12px;
  color: var(--color-muted);
}

.divider {
  margin: 14px 0;
}

.btn-sm {
  padding: 6px 10px;
  font-size: 12px;
}

.btn-ghost.btn-danger {
  color: var(--color-danger);
}

.btn-ghost.btn-danger:hover {
  background: var(--color-danger-50);
}

@media (max-width: 1024px) {
  .profile {
    grid-template-columns: 1fr;
  }

  .sidebar {
    position: static;
  }

  .menu {
    flex-direction: row;
    flex-wrap: wrap;
  }

  .form-grid,
  .form-row,
  .form-row-3 {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .address-item {
    flex-direction: column;
  }

  .behavior-item {
    grid-template-columns: 1fr;
  }

  .behavior-time {
    text-align: left;
  }
}
</style>
