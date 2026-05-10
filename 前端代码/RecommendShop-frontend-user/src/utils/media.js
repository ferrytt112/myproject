export const normalizeAssetUrl = (value) => {
  if (!value) return ""
  if (value.startsWith("http://") || value.startsWith("https://") || value.startsWith("//")) {
    return value
  }
  if (value.startsWith("static/")) {
    return `/${value}`
  }
  if (value.startsWith("/")) {
    return value
  }
  return `/static/${value}`
}

export const normalizeItemImages = (item) => {
  if (!item) return item
  return {
    ...item,
    main_image: normalizeAssetUrl(item.main_image || ""),
  }
}

export const normalizeCategoryIcon = (category) => {
  if (!category) return category
  return {
    ...category,
    icon: normalizeAssetUrl(category.icon || ""),
  }
}

export const normalizeImageRecord = (image) => {
  if (!image) return image
  return {
    ...image,
    image_url: normalizeAssetUrl(image.image_url || ""),
  }
}
