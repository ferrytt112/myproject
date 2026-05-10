import dayjs from "dayjs"

export const formatCurrency = (value) => {
  const num = Number(value || 0)
  return `¥${num.toFixed(2)}`
}

export const formatDateTime = (value) => {
  if (!value) return "-"
  return dayjs(value).format("YYYY-MM-DD HH:mm")
}

export const formatDate = (value) => {
  if (!value) return "-"
  return dayjs(value).format("YYYY-MM-DD")
}
