<template>
  <div class="page">
    <div class="container auth">
      <div class="card auth-card">
        <div class="auth-head">
          <h2>账号中心</h2>
          <p>登录后可同步收藏、订单与个性化推荐数据</p>
        </div>

        <div class="auth-tabs">
          <button :class="{ active: mode === 'login' }" @click="mode = 'login'">登录</button>
          <button :class="{ active: mode === 'register' }" @click="mode = 'register'">注册</button>
        </div>

        <form v-if="mode === 'login'" @submit.prevent="submitLogin" class="form">
          <input
            v-model="loginForm.username"
            autocomplete="username"
            placeholder="用户名 / 手机号 / 邮箱"
          />
          <input
            v-model="loginForm.password"
            type="password"
            autocomplete="current-password"
            placeholder="密码"
          />
          <button class="btn btn-primary" type="submit">登录</button>
        </form>

        <form v-else @submit.prevent="submitRegister" class="form">
          <input v-model="registerForm.username" autocomplete="username" placeholder="用户名" />
          <input v-model="registerForm.nickname" placeholder="昵称" />
          <input v-model="registerForm.email" autocomplete="email" placeholder="邮箱" />
          <input v-model="registerForm.phone" autocomplete="tel" placeholder="手机号" />
          <input
            v-model="registerForm.password"
            type="password"
            autocomplete="new-password"
            placeholder="密码"
          />
          <button class="btn btn-primary" type="submit">注册并登录</button>
        </form>

        <p class="notice">{{ notice }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue"
import { useRoute, useRouter } from "vue-router"
import { useUserStore } from "@/stores/user"

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const mode = ref("login")
const notice = ref("")

const loginForm = reactive({
  username: "",
  password: "",
})

const registerForm = reactive({
  username: "",
  nickname: "",
  email: "",
  phone: "",
  password: "",
})

const submitLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    notice.value = "请输入账号和密码"
    return
  }
  const result = await userStore.login(loginForm)
  if (result?.ok === false) {
    notice.value = result.message
    return
  }
  notice.value = "登录成功"
  const redirectTo = typeof route.query.redirect === "string" && route.query.redirect.startsWith("/")
    ? route.query.redirect
    : "/profile"
  router.push(redirectTo)
}

const submitRegister = async () => {
  const username = registerForm.username.trim()
  const nickname = registerForm.nickname.trim()
  const email = registerForm.email.trim()
  const phone = registerForm.phone.trim()
  const password = registerForm.password

  if (!username || !password) {
    notice.value = "请填写用户名与密码"
    return
  }
  if (username.length < 3) {
    notice.value = "用户名至少 3 个字符"
    return
  }
  if (password.length < 6) {
    notice.value = "密码至少 6 位"
    return
  }
  if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    notice.value = "邮箱格式不正确"
    return
  }
  if (phone && !/^1\d{10}$/.test(phone)) {
    notice.value = "手机号格式不正确"
    return
  }

  const result = await userStore.register({
    username,
    nickname: nickname || username,
    email,
    phone,
    password,
  })
  if (result?.ok === false) {
    notice.value = result.message
    return
  }
  notice.value = "注册成功"
  const redirectTo = typeof route.query.redirect === "string" && route.query.redirect.startsWith("/")
    ? route.query.redirect
    : "/profile"
  router.push(redirectTo)
}
</script>

<style scoped>
.auth {
  display: flex;
  justify-content: center;
}

.auth-card {
  width: min(460px, 100%);
  padding: 24px;
  display: grid;
  gap: 14px;
}

.auth-head h2 {
  font-size: 24px;
  margin-bottom: 4px;
}

.auth-head p {
  font-size: 13px;
  color: var(--color-muted);
}

.auth-tabs {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
  padding: 4px;
  border-radius: 12px;
  background: var(--color-surface);
}

.auth-tabs button {
  height: 38px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 700;
  color: var(--color-text-secondary);
}

.auth-tabs button.active {
  color: var(--color-primary-700);
  background: #ffffff;
  border: 1px solid var(--color-primary-100);
}

.form {
  display: grid;
  gap: 10px;
}

.notice {
  min-height: 20px;
  font-size: 13px;
  color: var(--color-muted);
}
</style>
