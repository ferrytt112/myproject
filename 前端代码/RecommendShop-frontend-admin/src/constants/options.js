export const genderOptions = [
  { value: 0, label: "未知" },
  { value: 1, label: "男" },
  { value: 2, label: "女" },
]

export const userStatusOptions = [
  { value: 1, label: "正常", type: "success" },
  { value: 0, label: "禁用", type: "danger" },
]

export const categoryStatusOptions = [
  { value: 1, label: "启用", type: "success" },
  { value: 0, label: "停用", type: "warning" },
]

export const itemStatusOptions = [
  { value: 1, label: "上架", type: "success" },
  { value: 0, label: "下架", type: "info" },
  { value: 2, label: "待审核", type: "warning" },
]

export const orderStatusOptions = [
  { value: 0, label: "待支付", type: "warning" },
  { value: 1, label: "已支付", type: "success" },
  { value: 2, label: "已发货", type: "primary" },
  { value: 3, label: "已完成", type: "success" },
  { value: 4, label: "已取消", type: "info" },
  { value: 5, label: "已退款", type: "danger" },
]

export const paymentStatusOptions = [
  { value: 0, label: "待支付", type: "warning" },
  { value: 1, label: "支付成功", type: "success" },
  { value: 2, label: "支付失败", type: "danger" },
  { value: 3, label: "已退款", type: "info" },
]

export const payTypeOptions = [
  { value: 1, label: "支付宝" },
  { value: 2, label: "微信" },
  { value: 3, label: "余额" },
]

export const reviewStatusOptions = [
  { value: 1, label: "展示", type: "success" },
  { value: 0, label: "隐藏", type: "info" },
  { value: 2, label: "待审核", type: "warning" },
]

export const adminRoleOptions = [
  { value: 1, label: "普通管理员" },
  { value: 2, label: "超级管理员" },
]

export const adminStatusOptions = [
  { value: 1, label: "正常", type: "success" },
  { value: 0, label: "禁用", type: "danger" },
]

export const behaviorTypeOptions = [
  { value: 1, label: "浏览" },
  { value: 2, label: "收藏" },
  { value: 3, label: "加购" },
  { value: 4, label: "购买" },
  { value: 5, label: "搜索" },
]
