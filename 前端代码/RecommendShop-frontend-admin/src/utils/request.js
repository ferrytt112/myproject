import { clearStoredToken, getStoredToken } from "@/utils/auth"
import { normalizeErrorMessage } from "@/utils/errors"

const API_BASE = import.meta.env.VITE_API_BASE || "/api"

const buildUrl = (path, params) => {
  const query = new URLSearchParams()
  if (params) {
    Object.entries(params).forEach(([key, value]) => {
      if (value === undefined || value === null || value === "") return
      query.append(key, value)
    })
  }
  const queryString = query.toString()
  return `${API_BASE}${path}${queryString ? `?${queryString}` : ""}`
}

export const apiRequest = async (path, { method = "GET", params, data, headers, signal } = {}) => {
  const url = buildUrl(path, params)
  const token = getStoredToken()
  const requestHeaders = {
    ...(headers || {}),
  }
  if (token) {
    requestHeaders.Authorization = `Bearer ${token}`
  }
  const options = {
    method,
    headers: requestHeaders,
    signal,
  }
  if (data !== undefined) {
    if (data instanceof FormData) {
      options.body = data
    } else {
      requestHeaders["Content-Type"] = "application/json"
      options.body = JSON.stringify(data)
    }
  }

  let response
  try {
    response = await fetch(url, options)
  } catch (error) {
    throw new Error("网络连接失败，请稍后重试")
  }
  const contentType = response.headers.get("content-type") || ""
  const payload = contentType.includes("application/json") ? await response.json() : null

  if (!response.ok) {
    if (response.status === 401 || response.status === 403) {
      clearStoredToken()
      if (typeof window !== "undefined") {
        window.location.hash = "#/login"
      }
    }
    const message = normalizeErrorMessage(payload?.message || response.statusText || "请求失败", payload)
    throw new Error(message)
  }

  if (payload && typeof payload === "object" && "data" in payload) {
    return payload.data
  }
  return payload
}

export const fetchAllPages = async (path, { params, pageSize = 100 } = {}) => {
  let page = 1
  let totalPages = 1
  const items = []
  while (page <= totalPages) {
    const data = await apiRequest(path, {
      params: {
        ...(params || {}),
        page,
        page_size: pageSize,
      },
    })
    if (data?.items?.length) {
      items.push(...data.items)
    }
    totalPages = data?.total_pages || 1
    if (page >= totalPages) break
    page += 1
  }
  return items
}
