const ERROR_MESSAGE_MAP = {
  username_exists: "用户名已存在，请更换用户名",
  user_not_found: "用户不存在或已删除，请重新登录",
  admin_not_found: "管理员不存在或已删除",
  address_not_found: "收货地址不存在或已删除，请重新选择",
  cart_item_not_found: "购物车商品不存在，请刷新购物车后重试",
  category_not_found: "分类不存在或已删除",
  item_not_found: "商品不存在或已下架",
  item_unavailable: "商品已下架或不可购买，请选择其他商品",
  spec_not_found: "商品规格不存在或已失效，请重新选择规格",
  image_not_found: "图片不存在或已删除",
  order_not_found: "订单不存在或已删除",
  order_item_not_found: "订单商品不存在，请刷新后重试",
  empty_items: "请先选择要结算的商品",
  insufficient_stock: "库存不足，请减少购买数量或选择其他规格",
  invalid_status: "订单状态已变化，请刷新后重试",
  favorite_failed: "收藏操作失败，请稍后重试",
  review_not_found: "评价不存在或已删除",
  not_allowed: "无权执行此操作，请确认账号权限",
  already_reviewed: "该商品已评价，无需重复提交",
  file_required: "请选择要上传的文件",
  upload_failed: "上传失败，请稍后重试",
  "Input payload validation failed": "请求参数不完整，请检查必填项",
}

const FIELD_LABELS = {
  username: "用户名",
  password: "密码",
  nickname: "昵称",
  email: "邮箱",
  phone: "手机号",
  receiver_name: "收货人",
  receiver_phone: "联系电话",
  province: "省份",
  city: "城市",
  district: "区县",
  detail_address: "详细地址",
  address_id: "收货地址",
  items: "商品清单",
  item_id: "商品",
  item_spec_id: "规格",
  quantity: "数量",
  pay_type: "支付方式",
  order_item_id: "订单商品",
  rating: "评分",
  content: "评价内容",
  reply_content: "回复内容",
  status: "状态",
}

export const normalizeErrorMessage = (message, payload) => {
  if (!message) return "请求失败"
  if (ERROR_MESSAGE_MAP[message]) return ERROR_MESSAGE_MAP[message]
  if (payload?.errors && typeof payload.errors === "object") {
    const fields = Object.keys(payload.errors)
    if (fields.length) {
      const labels = fields.map((field) => FIELD_LABELS[field] || field)
      return `请检查以下字段：${labels.join("、")}`
    }
  }
  return message
}
