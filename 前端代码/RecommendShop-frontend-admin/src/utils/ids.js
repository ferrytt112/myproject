export const generateId = (collection = []) => {
  if (!collection.length) return 1
  const maxId = collection.reduce((max, item) => (item.id > max ? item.id : max), 0)
  return maxId + 1
}

export const generateOrderNo = () => {
  const timePart = Date.now().toString()
  const randomPart = Math.floor(Math.random() * 9000 + 1000)
  return `${timePart}${randomPart}`
}

export const generatePaymentNo = () => {
  const timePart = Date.now().toString()
  const randomPart = Math.floor(Math.random() * 9000 + 1000)
  return `PAY${timePart}${randomPart}`
}
