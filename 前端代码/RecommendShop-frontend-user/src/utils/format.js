export const formatCurrency = (value) => {
  const numberValue = Number(value || 0)
  return `¥${numberValue.toFixed(2)}`
}

export const formatDateTime = (value) => {
  if (!value) return "-"
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)
  const pad = (num) => String(num).padStart(2, "0")
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(
    date.getHours(),
  )}:${pad(date.getMinutes())}`
}

export const formatDate = (value) => {
  if (!value) return "-"
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)
  const pad = (num) => String(num).padStart(2, "0")
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

export const orderStatusMap = {
  0: { label: "待支付", type: "warning" },
  1: { label: "已支付", type: "primary" },
  2: { label: "已发货", type: "success" },
  3: { label: "已完成", type: "success" },
  4: { label: "已取消", type: "danger" },
  5: { label: "已退款", type: "danger" },
}

export const paymentStatusMap = {
  0: { label: "待支付", type: "warning" },
  1: { label: "支付成功", type: "success" },
  2: { label: "支付失败", type: "danger" },
  3: { label: "已退款", type: "danger" },
}

export const behaviorTypeMap = {
  1: "浏览",
  2: "收藏",
  3: "加购物车",
  4: "购买",
  5: "搜索",
}

export const payTypeMap = {
  1: "支付宝",
  2: "微信",
  3: "余额",
}

export const genderMap = {
  0: "未知",
  1: "男",
  2: "女",
}
