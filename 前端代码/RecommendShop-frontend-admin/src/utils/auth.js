const TOKEN_KEY = "recommend_admin_token"

export const getStoredToken = () => {
  if (typeof localStorage === "undefined") return ""
  const sessionToken = typeof sessionStorage !== "undefined"
    ? sessionStorage.getItem(TOKEN_KEY)
    : ""
  if (sessionToken) return sessionToken
  return localStorage.getItem(TOKEN_KEY) || ""
}

export const setStoredToken = (token, persist = true) => {
  if (typeof localStorage === "undefined") return
  const primary = persist ? localStorage : sessionStorage
  const secondary = persist ? sessionStorage : localStorage
  if (!token) {
    localStorage.removeItem(TOKEN_KEY)
    if (typeof sessionStorage !== "undefined") {
      sessionStorage.removeItem(TOKEN_KEY)
    }
    return
  }
  primary.setItem(TOKEN_KEY, token)
  if (secondary && typeof secondary.removeItem === "function") {
    secondary.removeItem(TOKEN_KEY)
  }
}

export const clearStoredToken = () => {
  if (typeof localStorage === "undefined") return
  localStorage.removeItem(TOKEN_KEY)
  if (typeof sessionStorage !== "undefined") {
    sessionStorage.removeItem(TOKEN_KEY)
  }
}
