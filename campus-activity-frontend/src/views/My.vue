<template>
  <div class="my-page">
    <!-- 个人资料卡片 -->
    <el-card shadow="never" class="profile-card">
      <div class="profile-layout">
        <!-- 左侧头像 -->
        <div class="profile-avatar-col">
          <div class="avatar-container">
            <el-avatar
              :size="140"
              :src="avatarUrl"
              class="user-avatar"
              fit="cover"
            >
              {{ profile.username ? profile.username.charAt(0).toUpperCase() : '?' }}
            </el-avatar>
            <div class="avatar-badge" :class="roleBadgeClass">
              {{ roleLabel }}
            </div>
          </div>
          <div class="avatar-upload">
            <el-upload
              ref="uploadRef"
              :show-file-list="false"
              :auto-upload="false"
              :on-change="handleAvatarChange"
              accept="image/jpeg,image/png,image/webp"
              class="avatar-uploader"
            >
              <el-button class="upload-btn" size="small">
                更换头像
              </el-button>
            </el-upload>
          </div>
        </div>

        <!-- 右侧信息 -->
        <div class="profile-info-col">
          <div class="profile-header">
            <h2 class="profile-name">{{ profile.realName || profile.username }}</h2>
            <span class="profile-username">@{{ profile.username }}</span>
          </div>

          <div class="profile-details">
            <div class="detail-row">
              <div class="detail-item">
                <span class="detail-icon">🎓</span>
                <span class="detail-label">学号</span>
                <span class="detail-value">{{ profile.studentId || '未设置' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-icon">📞</span>
                <span class="detail-label">手机</span>
                <span class="detail-value">{{ profile.phone || '未设置' }}</span>
              </div>
            </div>
            <div class="detail-row">
              <div class="detail-item">
                <span class="detail-icon">📧</span>
                <span class="detail-label">邮箱</span>
                <span class="detail-value">{{ profile.email || '未设置' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-icon">📅</span>
                <span class="detail-label">注册</span>
                <span class="detail-value">{{ profile.createTime || '--' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 我的活动 -->
    <el-card shadow="never" class="section-card">
      <div class="section-header">
        <span class="section-icon">📋</span>
        <span class="section-title">我的活动</span>
      </div>

      <el-tabs v-model="activeTab" class="section-tabs" @tab-change="filterActivities">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="审核中" name="0" />
        <el-tab-pane label="进行中" name="1" />
        <el-tab-pane label="已结束" name="2" />
        <el-tab-pane label="未通过" name="4" />
      </el-tabs>

      <div v-if="filteredList.length > 0" class="list-items">
        <div v-for="item in filteredList" :key="item.id" class="list-item">
          <div class="item-left">
            <div class="item-title">{{ item.title }}</div>
            <div class="item-meta">
              <span>📅 {{ formatDate(item.startTime) }} ~ {{ formatDate(item.endTime) }}</span>
              <span>📍 {{ item.location }}</span>
            </div>
          </div>
          <div class="item-right">
            <el-tag
              :type="item.status === 1 ? 'success' : item.status === 0 ? 'warning' : 'info'"
              effect="dark"
              size="small"
            >
              {{ {0:'审核中',1:'进行中',2:'已结束',3:'已取消',4:'未通过'}[item.status] || '未知' }}
            </el-tag>
            <el-button
              v-if="item.status === 1"
              class="item-btn"
              size="small"
              @click="goToManageReg(item)"
            >
              管理
            </el-button>
            <el-button
              v-if="item.status === 1"
              class="item-btn danger"
              size="small"
              @click="handleEndMyActivity(item)"
            >
              结束
            </el-button>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无活动" :image-size="80" />
    </el-card>

    <!-- 我的报名 -->
    <el-card shadow="never" class="section-card">
      <div class="section-header">
        <span class="section-icon">📝</span>
        <span class="section-title">我的报名</span>
      </div>

      <div v-if="registrationList.length > 0" class="list-items">
        <div v-for="item in registrationList" :key="item.id" class="list-item">
          <div class="item-left">
            <div class="item-title">{{ item.activityTitle || ('活动 #' + item.activityId) }}</div>
            <div class="item-meta">
              <span>📅 报名时间：{{ formatDate(item.createTime) }}</span>
              <span v-if="item.remark">备注：{{ item.remark }}</span>
            </div>
          </div>
          <div class="item-right">
            <el-tag
              :type="item.status === 1 ? 'success' : item.status === 2 ? 'danger' : item.status === 0 ? 'warning' : 'info'"
              size="small"
            >
              {{ {0:'待确认',1:'已通过',2:'已拒绝',3:'已取消'}[item.status] || '未知' }}
            </el-tag>
            <el-button
              v-if="item.status !== 3"
              class="item-btn danger text"
              size="small"
              @click="handleCancelReg(item)"
            >
              取消
            </el-button>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无报名记录" :image-size="80" />
    </el-card>

    <!-- 裁剪对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="调整头像"
      width="480px"
      align-center
      :close-on-click-modal="false"
      :before-close="handleDialogClose"
      @opened="initCropper"
      @closed="destroyCropper"
      class="crop-dialog"
    >
      <div class="crop-wrap">
        <img ref="cropImgRef" :src="previewUrl" alt="裁剪区域" />
      </div>
      <div class="crop-tip">拖拽或缩放选择头像区域，最终输出 300×300 像素</div>
      <template #footer>
        <el-button @click="handleDialogClose">取消</el-button>
        <el-button class="dialog-primary" :loading="uploading" @click="confirmUpload">
          {{ uploading ? '上传中...' : '确认上传' }}
        </el-button>
      </template>

      <div v-if="uploading" class="upload-overlay">
        <el-icon class="upload-icon" :size="36"><UploadFilled /></el-icon>
        <p>正在处理头像...</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElUpload } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import Cropper from 'cropperjs'
import 'cropperjs/dist/cropper.css'
import { getProfile, updateAvatar } from '@/api/user'
import { getMyActivities, getMyRegistrations, cancelRegistration, endActivity } from '@/api/activity'

const IMG_BASE = 'http://localhost:8080'

const profile = reactive({
  username: '', realName: '', studentId: '', phone: '', email: '', avatar: '', role: 0, createTime: ''
})

const avatarUrl = computed(() => profile.avatar ? IMG_BASE + profile.avatar : '')

const roleMap = { 0: '普通用户', 1: '组织者', 2: '管理员' }
const roleBadgeClass = computed(() => ['badge-user', 'badge-org', 'badge-admin'][profile.role] || 'badge-user')
const roleLabel = computed(() => roleMap[profile.role] || '未知')

const uploadRef = ref(null)
const cropImgRef = ref(null)
const dialogVisible = ref(false)
const previewUrl = ref('')
const uploadFile = ref(null)
const uploading = ref(false)
let cropper = null

const ALLOWED_MIME = ['image/jpeg', 'image/png', 'image/webp']
const MAX_FILE_SIZE = 5 * 1024 * 1024

// 我的活动
const activeTab = ref('all')
const activityList = ref([])
const filteredList = ref([])

function filterActivities() {
  if (activeTab.value === 'all') filteredList.value = activityList.value
  else filteredList.value = activityList.value.filter(item => item.status === Number(activeTab.value))
}

const router = useRouter()

function goToManageReg(item) { router.push(`/activity/detail/${item.id}`) }

async function handleEndMyActivity(item) {
  try {
    await ElMessageBox.confirm(
      '确定要提前结束活动「' + item.title + '」吗？<br>结束后将无法恢复。',
      '结束活动', { confirmButtonText: '确定结束', cancelButtonText: '取消', type: 'warning', dangerouslyUseHTMLString: true }
    )
  } catch { return }
  try { const res = await endActivity(item.id); if (res.code === 200) { ElMessage.success('活动已提前结束'); item.status = 2 } }
  catch (err) { ElMessage.error(err?.msg || '操作失败') }
}

async function loadMyActivities() {
  try { const res = await getMyActivities(); if (res.code === 200 && Array.isArray(res.data)) { activityList.value = res.data; filterActivities() } } catch {}
}

// 我的报名
const registrationList = ref([])

function formatDate(date) { if (!date) return ''; return date.replace('T', ' ').substring(0, 16) }

async function loadRegistrations() {
  try { const res = await getMyRegistrations(); if (res.code === 200 && Array.isArray(res.data)) registrationList.value = res.data } catch {}
}

async function handleCancelReg(item) {
  try {
    await ElMessageBox.confirm('确定要取消"' + (item.activityTitle || '该活动') + '"的报名吗？', '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
  } catch { return }
  try { const res = await cancelRegistration(item.id); if (res.code === 200) { ElMessage.success('已取消报名'); item.status = 3 } }
  catch (err) { ElMessage.error(err?.msg || '取消失败') }
}

// 用户信息
async function loadProfile() { try { const res = await getProfile(); if (res.code === 200 && res.data) Object.assign(profile, res.data) } catch {} }

function handleAvatarChange(file) {
  const rawFile = file.raw
  if (!ALLOWED_MIME.includes(rawFile.type)) { ElMessage.error('仅支持 jpg、png、webp 格式'); uploadRef.value?.clearFiles(); return }
  if (rawFile.size > MAX_FILE_SIZE) { ElMessage.error('图片大小不能超过 5MB'); uploadRef.value?.clearFiles(); return }
  revokePreview()
  previewUrl.value = URL.createObjectURL(rawFile)
  uploadFile.value = rawFile
  dialogVisible.value = true
}

function revokePreview() { if (previewUrl.value) { URL.revokeObjectURL(previewUrl.value); previewUrl.value = '' } }

function initCropper() {
  nextTick(() => {
    if (!cropImgRef.value) return
    cropper = new Cropper(cropImgRef.value, {
      aspectRatio: 1, viewMode: 1, dragMode: 'move', autoCropArea: 0.8,
      cropBoxMovable: true, cropBoxResizable: true, background: false,
      guides: true, center: true, highlight: false, minCropBoxWidth: 50, minCropBoxHeight: 50
    })
  })
}

function destroyCropper() { if (cropper) { cropper.destroy(); cropper = null } }

function handleDialogClose() {
  if (uploading.value) return
  destroyCropper(); revokePreview(); dialogVisible.value = false; uploadFile.value = null; uploadRef.value?.clearFiles()
}

async function confirmUpload() {
  if (!uploadFile.value || !cropper || uploading.value) return
  uploading.value = true
  try {
    const canvas = cropper.getCroppedCanvas({ width: 300, height: 300, imageSmoothingEnabled: true, imageSmoothingQuality: 'high' })
    const blob = await new Promise(resolve => canvas.toBlob(resolve, 'image/jpeg', 0.9))
    if (!blob) { ElMessage.error('图片处理失败'); return }
    const formData = new FormData(); formData.append('file', blob, 'avatar.jpg')
    const res = await updateAvatar(formData)
    if (res.code === 200 && res.data) { profile.avatar = res.data; ElMessage.success('头像更新成功！'); dialogVisible.value = false }
  } catch (e) { console.error('头像上传失败:', e) }
  finally { uploading.value = false; uploadFile.value = null }
}

onMounted(() => { loadProfile(); loadMyActivities(); loadRegistrations() })
</script>

<style scoped>
.my-page {
  max-width: 960px;
  margin: 0 auto;
}

/* ===== 资料卡片 ===== */
.profile-card {
  border-radius: 16px;
  margin-bottom: 24px;
  overflow: hidden;
}

.profile-layout {
  display: flex;
  gap: 32px;
  padding: 8px 0;
  flex-wrap: wrap;
}

.profile-avatar-col {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  min-width: 180px;
}

.avatar-container {
  position: relative;
}

.user-avatar {
  border: 4px solid #f0f2ff;
  box-shadow: 0 4px 16px rgba(79, 110, 247, 0.15);
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  color: #fff;
  font-size: 42px;
  font-weight: bold;
}

.avatar-badge {
  position: absolute;
  bottom: -4px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 11px;
  font-weight: 600;
  padding: 2px 12px;
  border-radius: 12px;
  white-space: nowrap;
  color: #fff;
}

.badge-user { background: #909399; }
.badge-org { background: #52c41a; }
.badge-admin { background: #f56c6c; }

.upload-btn {
  border-radius: 8px;
  background: #f0f2ff;
  color: #4f6ef7;
  border: 1.5px solid #d0d6ff;
  font-weight: 500;
}

.upload-btn:hover {
  background: #e0e4ff;
  color: #3d5bd9;
}

.profile-info-col {
  flex: 1;
  min-width: 280px;
}

.profile-header {
  margin-bottom: 20px;
}

.profile-name {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.profile-username {
  font-size: 14px;
  color: #909399;
}

.profile-details {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-row {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: #f8f9fc;
  border-radius: 10px;
  flex: 1;
  min-width: 200px;
}

.detail-icon {
  font-size: 18px;
}

.detail-label {
  font-size: 13px;
  color: #909399;
}

.detail-value {
  font-size: 13px;
  font-weight: 500;
  color: #1a1a2e;
  margin-left: auto;
}

/* ===== 活动/报名区块 ===== */
.section-card {
  border-radius: 16px;
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 2px 0;
}

.section-icon {
  font-size: 22px;
}

.section-title {
  font-size: 17px;
  font-weight: 600;
  color: #1a1a2e;
}

.section-tabs {
  margin-top: 4px;
}

.section-tabs :deep(.el-tabs__header) {
  margin-bottom: 16px;
}

.section-tabs :deep(.el-tabs__item) {
  font-weight: 500;
}

.section-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(90deg, #4f6ef7, #7c5cfc);
}

/* ===== 列表项 ===== */
.list-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.list-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  padding: 14px 18px;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  transition: all 0.2s ease;
}

.list-item:hover {
  background: #f8f9fc;
  border-color: #e0e4ff;
}

.item-left {
  flex: 1;
  min-width: 200px;
}

.item-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.item-meta {
  font-size: 13px;
  color: #909399;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.item-right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.item-btn {
  border-radius: 8px;
  font-weight: 500;
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  color: #fff;
  border: none;
}

.item-btn:hover {
  background: linear-gradient(135deg, #3d5bd9, #6b4ce6);
  color: #fff;
}

.item-btn.danger {
  background: #f56c6c;
}

.item-btn.danger:hover {
  background: #e63939;
}

.item-btn.text {
  background: transparent;
  color: #f56c6c;
  border: 1px solid #f56c6c;
}

.item-btn.text:hover {
  background: #fef0f0;
}

/* ===== 裁剪对话框 ===== */
.crop-dialog :deep(.el-dialog__header) {
  font-weight: 600;
}

.crop-wrap {
  width: 100%;
  max-height: 360px;
  overflow: hidden;
}

.crop-wrap img {
  display: block;
  max-width: 100%;
}

.crop-tip {
  text-align: center;
  color: #909399;
  font-size: 13px;
  margin-top: 12px;
}

.upload-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(255,255,255,0.85);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  z-index: 10;
  pointer-events: none;
}

.upload-overlay p {
  margin-top: 10px;
  color: #4f6ef7;
  font-size: 14px;
}

.upload-icon {
  color: #4f6ef7;
  animation: pulse 1.2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 0.5; }
  50% { opacity: 1; }
}

.dialog-primary {
  border-radius: 8px;
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  color: #fff;
  border: none;
}
</style>
