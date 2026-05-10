<template>
  <div class="login-container">
    <div class="login-grid">
      <section class="brand-panel">
        <div class="brand-title-wrap">
          <h1>个性化推荐电商系统</h1>
          <p>统一运营 · 数据洞察 · 订单协同</p>
        </div>
        <div class="feature-list">
          <article class="feature-item">
            <el-icon><DataAnalysis /></el-icon>
            <div>
              <h3>实时数据看板</h3>
              <p>覆盖交易、用户、商品与运营关键指标</p>
            </div>
          </article>
          <article class="feature-item">
            <el-icon><Operation /></el-icon>
            <div>
              <h3>全链路业务管理</h3>
              <p>统一处理商品维护、订单跟踪与售后反馈</p>
            </div>
          </article>
          <article class="feature-item">
            <el-icon><Lock /></el-icon>
            <div>
              <h3>权限与审计</h3>
              <p>角色分级控制，关键操作全程留痕</p>
            </div>
          </article>
        </div>
        <div class="copyright">© 个性化推荐电商系统</div>
      </section>

      <section class="form-panel">
        <div class="form-header">
          <h2>管理端登录</h2>
          <p>请输入账号信息，进入管理控制台</p>
        </div>

        <el-form :model="form" label-position="top" class="login-form" @keyup.enter="handleLogin">
          <el-form-item label="账号">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名 / 邮箱 / 手机号"
              autocomplete="username"
              :prefix-icon="User"
              size="large"
            />
          </el-form-item>

          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              type="password"
              autocomplete="current-password"
              show-password
              placeholder="请输入登录密码"
              :prefix-icon="Key"
              size="large"
            />
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="remember">7天内保持登录</el-checkbox>
            <el-button link type="primary" @click="handleForgotPassword">忘记密码</el-button>
          </div>

          <el-button
            type="primary"
            class="submit-btn"
            size="large"
            :loading="loading"
            @click="handleLogin"
          >
            登录管理端
          </el-button>
        </el-form>

        <div class="login-footer">如账号异常，请联系平台系统管理员</div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue"
import { ElMessage } from "element-plus"
import { User, Key, DataAnalysis, Operation, Lock } from "@element-plus/icons-vue"
import { useRouter } from "vue-router"
import { useAdminStore } from "@/stores/admin"

const router = useRouter()
const adminStore = useAdminStore()

const remember = ref(true)
const loading = ref(false)
const form = reactive({
  username: "",
  password: "",
})

const handleForgotPassword = () => {
  ElMessage.info("请联系系统管理员重置密码")
}

const handleLogin = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning("请输入账号和密码")
    return
  }
  loading.value = true
  try {
    const result = await adminStore.login({ ...form, remember: remember.value })
    if (result.ok) {
      ElMessage.success("登录成功")
      router.push("/dashboard")
    } else {
      ElMessage.error(result.message || "登录失败，请检查账号信息")
    }
  } catch (error) {
    ElMessage.error("服务连接失败，请稍后重试")
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  padding: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: radial-gradient(circle at 6% 6%, rgba(37, 99, 235, 0.16), transparent 34%),
    radial-gradient(circle at 94% 4%, rgba(96, 165, 250, 0.16), transparent 32%),
    linear-gradient(180deg, #f4f8ff, #e9f1ff);
}

.login-grid {
  width: min(1060px, 100%);
  min-height: 620px;
  border-radius: 26px;
  border: 1px solid #cfe0ff;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 24px 60px rgba(30, 64, 175, 0.18);
  backdrop-filter: blur(10px);
  overflow: hidden;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
}

.brand-panel {
  padding: 54px 56px 36px;
  background: linear-gradient(180deg, #1d4ed8, #2563eb 58%, #3b82f6 100%);
  color: #eaf2ff;
  display: flex;
  flex-direction: column;
}

.brand-title-wrap h1 {
  font-size: 28px;
  line-height: 1.3;
  margin-bottom: 8px;
  color: #ffffff;
}

.brand-title-wrap p {
  font-size: 14px;
  color: rgba(234, 242, 255, 0.86);
}

.feature-list {
  margin-top: 42px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
}

.feature-item .el-icon {
  margin-top: 2px;
  font-size: 20px;
  color: #bfdbfe;
}

.feature-item h3 {
  font-size: 15px;
  color: #ffffff;
  margin-bottom: 4px;
}

.feature-item p {
  font-size: 13px;
  color: rgba(234, 242, 255, 0.86);
}

.copyright {
  margin-top: auto;
  font-size: 12px;
  color: rgba(234, 242, 255, 0.82);
}

.form-panel {
  padding: 56px 52px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.form-header {
  margin-bottom: 28px;
}

.form-header h2 {
  font-size: 28px;
  font-weight: 800;
  color: #12306b;
  margin-bottom: 8px;
}

.form-header p {
  font-size: 14px;
  color: #5877ad;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.form-options {
  margin-top: 2px;
  margin-bottom: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.submit-btn {
  width: 100%;
  height: 46px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 700;
}

.login-footer {
  margin-top: 18px;
  font-size: 12px;
  color: #6f8fc6;
  text-align: center;
}

@media (max-width: 980px) {
  .login-container {
    padding: 16px;
  }

  .login-grid {
    grid-template-columns: 1fr;
    min-height: auto;
  }

  .brand-panel {
    padding: 32px 28px;
  }

  .form-panel {
    padding: 32px 28px;
  }
}
</style>
