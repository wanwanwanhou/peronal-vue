<template>
  <div class="login-container">
    <div class="login-bg"></div>
    <div class="login-card">
      <!-- 装饰 -->
      <div class="card-accent"></div>

      <div class="login-header">
        <div class="header-icon">
          <el-icon :size="28"><School /></el-icon>
        </div>
        <h2 class="login-title">校园活动系统</h2>
        <p class="login-subtitle">发现精彩 · 参与其中</p>
      </div>

      <el-tabs v-model="activeTab" class="login-tabs" :stretch="false">
        <el-tab-pane label="登录" name="login">
          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            label-position="top"
            size="large"
            class="login-form"
          >
            <el-form-item label="用户名" prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                :prefix-icon="User"
              />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                :prefix-icon="Lock"
                show-password
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                class="submit-btn"
                :loading="loginLoading"
                @click="handleLogin"
              >
                登 录
              </el-button>
            </el-form-item>
          </el-form>
          <div class="tab-switch">
            还没有账号？<a @click="activeTab = 'register'">立即注册</a>
          </div>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            label-position="top"
            size="large"
            class="login-form"
          >
            <div class="form-row">
              <el-form-item label="用户名" prop="username" class="half-item">
                <el-input
                  v-model="registerForm.username"
                  placeholder="3-20位用户名"
                  :prefix-icon="User"
                />
              </el-form-item>
              <el-form-item label="真实姓名" prop="realName" class="half-item">
                <el-input
                  v-model="registerForm.realName"
                  placeholder="真实姓名（选填）"
                  :prefix-icon="UserFilled"
                />
              </el-form-item>
            </div>
            <div class="form-row">
              <el-form-item label="密码" prop="password" class="half-item">
                <el-input
                  v-model="registerForm.password"
                  type="password"
                  placeholder="6-30位密码"
                  :prefix-icon="Lock"
                  show-password
                />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword" class="half-item">
                <el-input
                  v-model="registerForm.confirmPassword"
                  type="password"
                  placeholder="再次输入密码"
                  :prefix-icon="Lock"
                  show-password
                />
              </el-form-item>
            </div>
            <el-form-item label="学号" prop="studentId">
              <el-input
                v-model="registerForm.studentId"
                placeholder="请输入学号（选填）"
                :prefix-icon="Postcard"
              />
            </el-form-item>
            <div class="form-row">
              <el-form-item label="手机号" prop="phone" class="half-item">
                <el-input
                  v-model="registerForm.phone"
                  placeholder="手机号（选填）"
                  :prefix-icon="Phone"
                />
              </el-form-item>
              <el-form-item label="邮箱" prop="email" class="half-item">
                <el-input
                  v-model="registerForm.email"
                  placeholder="邮箱（选填）"
                  :prefix-icon="Message"
                />
              </el-form-item>
            </div>
            <el-form-item>
              <el-button
                class="submit-btn success"
                :loading="registerLoading"
                @click="handleRegister"
              >
                注 册
              </el-button>
            </el-form-item>
          </el-form>
          <div class="tab-switch">
            已有账号？<a @click="activeTab = 'login'">立即登录</a>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, Postcard, Phone, Message } from '@element-plus/icons-vue'
import { login, register } from '@/api/auth'
import { setToken, setUser } from '@/utils/auth'

const router = useRouter()
const activeTab = ref('login')

// ==================== 登录 ====================
const loginFormRef = ref(null)
const loginLoading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return
  loginLoading.value = true
  try {
    const res = await login(loginForm)
    const { token, userId, username, realName, role } = res.data
    setToken(token)
    setUser({ userId, username, realName, role })
    ElMessage.success('登录成功，欢迎回来！')
    router.push('/')
  } catch {} finally {
    loginLoading.value = false
  }
}

// ==================== 注册 ====================
const registerFormRef = ref(null)
const registerLoading = ref(false)

const registerForm = reactive({
  username: '', password: '', confirmPassword: '',
  realName: '', studentId: '', phone: '', email: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) callback(new Error('两次输入的密码不一致'))
  else callback()
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需在3-20之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度需在6-30之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const handleRegister = async () => {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return
  registerLoading.value = true
  try {
    const payload = { ...registerForm }
    delete payload.confirmPassword
    Object.keys(payload).forEach(key => { if (payload[key] === '') payload[key] = undefined })
    await register(payload)
    ElMessage.success('注册成功，请登录！')
    loginForm.username = registerForm.username
    loginForm.password = ''
    activeTab.value = 'login'
  } catch {} finally {
    registerLoading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #4f6ef7 0%, #7c5cfc 40%, #b47cff 100%);
  z-index: 0;
}

.login-bg::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse at 20% 50%, rgba(255,255,255,0.12) 0%, transparent 50%),
    radial-gradient(ellipse at 80% 20%, rgba(255,255,255,0.08) 0%, transparent 50%),
    radial-gradient(ellipse at 50% 80%, rgba(255,255,255,0.06) 0%, transparent 50%);
}

.login-card {
  position: relative;
  z-index: 1;
  width: 460px;
  background: #fff;
  border-radius: 20px;
  padding: 40px 44px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  overflow: hidden;
}

.card-accent {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #4f6ef7, #7c5cfc, #b47cff);
}

.login-header {
  text-align: center;
  margin-bottom: 8px;
}

.header-icon {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #eef0ff, #e8e6ff);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 14px;
  color: #4f6ef7;
}

.login-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.login-subtitle {
  font-size: 13px;
  color: #909399;
}

.login-tabs {
  margin-top: 4px;
}

.login-tabs :deep(.el-tabs__header) {
  margin-bottom: 20px;
}

.login-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.login-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 600;
  color: #909399;
  height: 44px;
  line-height: 44px;
  padding: 0 20px;
}

.login-tabs :deep(.el-tabs__item.is-active) {
  color: #4f6ef7;
}

.login-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(90deg, #4f6ef7, #7c5cfc);
  height: 3px;
  border-radius: 2px;
}

.login-form {
  padding: 0 2px;
}

.form-row {
  display: flex;
  gap: 14px;
}

.half-item {
  flex: 1;
}

.submit-btn {
  width: 100%;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  border: none;
  transition: all 0.25s ease;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #3d5bd9, #6b4ce6);
  color: #fff;
  box-shadow: 0 6px 20px rgba(79, 110, 247, 0.35);
  transform: translateY(-1px);
}

.submit-btn.success {
  background: linear-gradient(135deg, #52c41a, #73d13d);
}

.submit-btn.success:hover {
  background: linear-gradient(135deg, #389e0d, #52c41a);
  box-shadow: 0 6px 20px rgba(82, 196, 26, 0.35);
}

.tab-switch {
  text-align: center;
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.tab-switch a {
  color: #4f6ef7;
  cursor: pointer;
  font-weight: 500;
  text-decoration: none;
}

.tab-switch a:hover {
  color: #3d5bd9;
  text-decoration: underline;
}

/* 标签页样式调整 */
.login-tabs :deep(.el-form-item__label) {
  font-weight: 500;
  color: #444;
  padding-bottom: 4px;
}
</style>
