<template>
  <div id="app-container">
    <!-- 登录页面不显示导航框架 -->
    <template v-if="$route.meta.noAuth">
      <router-view />
    </template>

    <template v-else>
      <el-container class="main-container">
        <!-- 顶部导航 -->
        <el-header class="app-header">
          <div class="header-left">
            <div class="logo-icon">
              <el-icon :size="22"><School /></el-icon>
            </div>
            <span class="title">校园活动发布与报名系统</span>
          </div>
          <div class="header-right">
            <template v-if="isLogin">
              <div class="user-badge">
                <el-avatar :size="32" icon="UserFilled" class="header-avatar" />
                <span class="welcome-text">{{ userInfo.realName || userInfo.username }}</span>
              </div>
              <el-button class="logout-btn" size="small" @click="handleLogout">退出</el-button>
            </template>
            <template v-else>
              <el-button class="header-btn primary" @click="$router.push('/login')">登录</el-button>
              <el-button class="header-btn" @click="$router.push('/login')">注册</el-button>
            </template>
          </div>
        </el-header>

        <!-- 主体 -->
        <el-container class="body-container">
          <!-- 侧边栏 -->
          <el-aside class="app-aside" width="220px">
            <el-menu
              :default-active="activeMenu"
              router
              class="side-menu"
            >
              <div class="menu-section-label">导航</div>
              <el-menu-item index="/">
                <el-icon><HomeFilled /></el-icon>
                <span>首页</span>
              </el-menu-item>
              <el-menu-item index="/activities">
                <el-icon><List /></el-icon>
                <span>活动列表</span>
              </el-menu-item>
              <div class="menu-section-label">个人</div>
              <el-menu-item index="/publish" :disabled="!isLogin">
                <el-icon><Edit /></el-icon>
                <span>发布活动</span>
              </el-menu-item>
              <el-menu-item index="/my" :disabled="!isLogin">
                <el-icon><User /></el-icon>
                <span>个人中心</span>
              </el-menu-item>
              <div v-if="userRole === 2" class="menu-section-label">管理</div>
              <el-menu-item v-if="userRole === 2" index="/admin">
                <el-icon><Setting /></el-icon>
                <span>管理员后台</span>
              </el-menu-item>
            </el-menu>

            <div class="sidebar-footer">
              <div class="footer-dot"></div>
              <span>v1.0.0</span>
            </div>
          </el-aside>

          <!-- 内容区 -->
          <el-main class="app-main">
            <router-view v-slot="{ Component }">
              <transition name="fade-slide" mode="out-in">
                <component :is="Component" />
              </transition>
            </router-view>
          </el-main>
        </el-container>
      </el-container>
    </template>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { isLoggedIn, getUser, logout as doLogout } from '@/utils/auth'

const route = useRoute()
const router = useRouter()

const activeMenu = ref(route.path)
const isLogin = ref(isLoggedIn())
const userInfo = ref(getUser() || {})
const userRole = ref((getUser() || {}).role || 0)

watch(() => route.path, (path) => {
  activeMenu.value = path
  isLogin.value = isLoggedIn()
  userInfo.value = getUser() || {}
  userRole.value = (getUser() || {}).role || 0
}, { immediate: true })

const handleLogout = async () => {
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  doLogout()
  router.push('/login')
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app, #app-container {
  height: 100%;
  font-family: 'Inter', 'Helvetica Neue', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  background: #f5f7fa;
}

/* ===== 顶部导航 ===== */
.app-header {
  background: linear-gradient(135deg, #4f6ef7 0%, #7c5cfc 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  height: 60px;
  box-shadow: 0 2px 12px rgba(79, 110, 247, 0.3);
  position: relative;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #fff;
}

.logo-icon {
  width: 36px;
  height: 36px;
  background: rgba(255,255,255,0.2);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(4px);
}

.header-left .title {
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
}

.header-avatar {
  border: 2px solid rgba(255,255,255,0.5);
  background: rgba(255,255,255,0.2);
}

.welcome-text {
  font-size: 14px;
  font-weight: 500;
}

.header-btn {
  border-radius: 8px;
  font-weight: 500;
  border: 1.5px solid rgba(255,255,255,0.4);
  background: transparent;
  color: #fff;
}

.header-btn:hover {
  background: rgba(255,255,255,0.15);
  color: #fff;
  border-color: rgba(255,255,255,0.6);
}

.header-btn.primary {
  background: rgba(255,255,255,0.2);
  border-color: transparent;
}

.logout-btn {
  border-radius: 8px;
  color: rgba(255,255,255,0.85);
  border: 1.5px solid rgba(255,255,255,0.3);
  background: transparent;
}

.logout-btn:hover {
  background: rgba(255,255,255,0.15);
  color: #fff;
  border-color: rgba(255,255,255,0.5);
}

/* ===== 主体容器 ===== */
.body-container {
  height: calc(100vh - 60px);
}

/* ===== 侧边栏 ===== */
.app-aside {
  background: #fff;
  border-right: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.side-menu {
  border-right: none;
  padding: 12px 0;
}

.menu-section-label {
  padding: 16px 20px 6px;
  font-size: 11px;
  font-weight: 600;
  color: #aaa;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.side-menu .el-menu-item {
  height: 44px;
  line-height: 44px;
  margin: 2px 8px;
  border-radius: 10px;
  color: #555;
  font-weight: 500;
}

.side-menu .el-menu-item:hover {
  background: #f0f2ff;
  color: #4f6ef7;
}

.side-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #eef0ff, #e8e6ff);
  color: #4f6ef7;
  font-weight: 600;
}

.side-menu .el-menu-item.is-disabled {
  opacity: 0.4;
}

.side-menu .el-menu-item .el-icon {
  color: inherit;
  font-size: 18px;
}

.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #bbb;
}

.footer-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #52c41a;
}

/* ===== 内容区 ===== */
.app-main {
  background: #f5f7fa;
  padding: 28px;
  min-height: calc(100vh - 60px);
  overflow-y: auto;
}

/* ===== 过渡动画 ===== */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.25s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(12px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

/* ===== 全局卡片美化 ===== */
.el-card {
  border-radius: 14px;
  border: none;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04), 0 1px 2px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s ease, transform 0.2s ease;
}

.el-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.el-card__header {
  border-bottom: 1px solid #f3f3f3;
  padding: 16px 20px;
  font-weight: 600;
}

/* ===== 按钮统一样式 ===== */
.el-button--primary {
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  border: none;
  border-radius: 8px;
  font-weight: 500;
}

.el-button--primary:hover {
  background: linear-gradient(135deg, #3d5bd9, #6b4ce6);
  box-shadow: 0 4px 12px rgba(79, 110, 247, 0.3);
}

.el-button--success {
  border-radius: 8px;
  font-weight: 500;
}

.el-button--danger {
  border-radius: 8px;
  font-weight: 500;
}

/* ===== Tag美化 ===== */
.el-tag {
  border-radius: 6px;
  font-weight: 500;
}

/* ===== 表格美化 ===== */
.el-table {
  border-radius: 10px;
  overflow: hidden;
}

.el-table th.el-table__cell {
  background-color: #f8f9fc;
  font-weight: 600;
  color: #444;
}

/* ===== 输入框美化 ===== */
.el-input__wrapper,
.el-textarea__inner {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e8e8e8 inset;
}

.el-input__wrapper:hover,
.el-textarea__inner:hover {
  box-shadow: 0 0 0 1px #4f6ef7 inset;
}

.el-input__wrapper.is-focus,
.el-textarea__inner:focus {
  box-shadow: 0 0 0 2px rgba(79, 110, 247, 0.2) inset;
}

/* ===== 日期选择器 ===== */
.el-date-editor {
  border-radius: 10px;
}

/* ===== 滚动条美化 ===== */
::-webkit-scrollbar {
  width: 6px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: #d0d5dd;
  border-radius: 10px;
}

::-webkit-scrollbar-thumb:hover {
  background: #b0b5bd;
}
</style>
