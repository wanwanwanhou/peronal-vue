<template>
  <div class="detail-page">
    <div class="back-nav">
      <el-button class="back-btn" @click="goBack">
        ← 返回列表
      </el-button>
    </div>

    <el-card v-loading="loading" shadow="never" class="detail-card">
      <!-- 顶部 -->
      <div class="detail-hero" v-if="activity.poster">
        <img :src="activity.poster" class="hero-poster" />
        <div class="hero-overlay">
          <div class="hero-info">
            <h1 class="hero-title">{{ activity.title }}</h1>
          </div>
        </div>
      </div>

      <div v-else class="hero-no-poster">
        <div class="hero-placeholder">
          <span>📸</span>
          <h1 class="hero-title">{{ activity.title }}</h1>
        </div>
      </div>

      <!-- 活动信息 -->
      <div class="detail-body">
        <div class="info-grid">
          <div class="info-item">
            <div class="info-icon">📍</div>
            <div class="info-content">
              <div class="info-label">活动地点</div>
              <div class="info-value">{{ activity.location || '待定' }}</div>
            </div>
          </div>
          <div class="info-item">
            <div class="info-icon">🕐</div>
            <div class="info-content">
              <div class="info-label">开始时间</div>
              <div class="info-value">{{ formatTime(activity.startTime) }}</div>
            </div>
          </div>
          <div class="info-item">
            <div class="info-icon">🕐</div>
            <div class="info-content">
              <div class="info-label">结束时间</div>
              <div class="info-value">{{ formatTime(activity.endTime) }}</div>
            </div>
          </div>
          <div class="info-item">
            <div class="info-icon">📅</div>
            <div class="info-content">
              <div class="info-label">报名时间</div>
              <div class="info-value">{{ formatTime(activity.registrationStart) || '即刻开始' }} ~ {{ formatTime(activity.registrationEnd) || '至活动开始' }}</div>
            </div>
          </div>
          <div class="info-item">
            <div class="info-icon">👥</div>
            <div class="info-content">
              <div class="info-label">参与人数</div>
              <div class="info-value">{{ activity.currentParticipants || 0 }} / {{ activity.maxParticipants || '不限' }}</div>
            </div>
          </div>
        </div>

        <!-- 活动描述 -->
        <div class="desc-section">
          <div class="section-title">📝 活动描述</div>
          <div class="description-content" v-html="activity.description || '暂无描述'"></div>
        </div>

        <!-- 报名操作区 -->
        <div v-if="showRegisterBtn" class="action-section">
          <div class="action-card register-card">
            <div class="action-icon">✋</div>
            <div class="action-text">
              <div class="action-title">快来报名吧！</div>
              <div class="action-desc">活动名额有限，先到先得</div>
            </div>
            <div class="action-form">
              <el-input
                v-model="remark"
                placeholder="选填：报名备注（如：有相关经验）"
                maxlength="200"
                show-word-limit
                class="remark-input"
              />
              <el-button class="register-btn" @click="handleRegister" :loading="registering">
                立即报名
              </el-button>
            </div>
          </div>
        </div>

        <div v-else-if="registrationInfo && !isPublisher" class="action-section">
          <el-alert
            :title="registrationStatusText"
            :type="registrationInfo.status === 1 ? 'success' : registrationInfo.status === 2 ? 'danger' : 'warning'"
            show-icon
            :description="'报名时间：' + formatTime(registrationInfo.createTime)"
            class="reg-alert"
          />
          <el-button
            v-if="registrationInfo.status !== 3"
            class="cancel-btn"
            @click="handleCancel"
            :loading="cancelling"
          >
            取消报名
          </el-button>
        </div>

        <!-- ========== 发布者操作区 ========== -->
        <div v-if="isPublisher && activity.status === 1" class="action-section">
          <div class="action-card mgmt-card">
            <div class="action-icon">🔧</div>
            <div class="action-text">
              <div class="action-title">活动管理</div>
              <div class="action-desc">结束后将无法继续报名，已报名的用户不受影响</div>
            </div>
            <el-button class="end-btn" @click="handleEndActivity" :loading="endingActivity">
              提前结束活动
            </el-button>
          </div>
        </div>

        <!-- ========== 报名管理 ========== -->
        <div v-if="isPublisher" class="reg-mgmt-section">
          <div class="section-title">
            📋 报名管理
            <el-tag type="info" size="small" class="count-tag">
              共 {{ registrationList.length }} 人报名
            </el-tag>
          </div>

          <el-table
            :data="registrationList"
            style="width: 100%"
            size="small"
            v-loading="loadingRegs"
            empty-text="暂无报名记录"
            class="mgmt-table"
          >
            <el-table-column label="#" type="index" width="50" />
            <el-table-column label="备注" prop="remark" min-width="140">
              <template #default="{ row }">
                <span class="remark-text">{{ row.remark || '无' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="报名时间" prop="createTime" width="150">
              <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.status === 0" type="warning" size="small">待审核</el-tag>
                <el-tag v-else-if="row.status === 1" type="success" size="small">已通过</el-tag>
                <el-tag v-else-if="row.status === 2" type="danger" size="small">已拒绝</el-tag>
                <el-tag v-else-if="row.status === 3" type="info" size="small">已取消</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="审核备注" prop="auditRemark" width="130">
              <template #default="{ row }">
                <span class="remark-text">{{ row.auditRemark || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <template v-if="row.status === 0">
                  <el-button class="table-btn approve" size="small" @click="handleApprove(row)">通过</el-button>
                  <el-button class="table-btn reject" size="small" @click="handleReject(row)">拒绝</el-button>
                </template>
                <span v-else class="done-text">已处理</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-card>

    <!-- 审核对话框 -->
    <el-dialog
      v-model="auditDialog.visible"
      :title="auditDialog.isApprove ? '通过报名' : '拒绝报名'"
      width="420px"
      :close-on-click-modal="false"
      class="audit-dialog"
    >
      <el-form>
        <el-form-item label="审核备注">
          <el-input
            v-model="auditDialog.remark"
            type="textarea"
            :rows="3"
            :placeholder="auditDialog.isApprove ? '选填：通过说明' : '请填写拒绝原因'"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialog.visible = false">取消</el-button>
        <el-button class="dialog-btn" :loading="auditDialog.submitting" @click="confirmAudit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getActivityDetail, registerActivity, checkRegistration, cancelRegistration,
  getActivityRegistrations, auditRegistration, endActivity
} from '@/api/activity'
import { isLoggedIn, getUser } from '@/utils/auth'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const activity = ref({})
const registrationInfo = ref(null)
const registering = ref(false)
const cancelling = ref(false)
const endingActivity = ref(false)
const remark = ref('')

const loadingRegs = ref(false)
const registrationList = ref([])
const auditDialog = ref({
  visible: false, isApprove: true, registrationId: null,
  remark: '', submitting: false
})

const currentUser = computed(() => getUser())

const isPublisher = computed(() => {
  if (!isLoggedIn() || !activity.value.id) return false
  return currentUser.value?.userId === activity.value.publisherId
})

const statusTag = computed(() => {
  const map = { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger', 4: 'danger' }
  return map[activity.value.status] || 'info'
})

const statusText = computed(() => {
  const map = { 0: '待审核', 1: '进行中', 2: '已结束', 3: '已取消', 4: '审核不通过' }
  return map[activity.value.status] || '未知'
})

const registrationStatusText = computed(() => {
  if (!registrationInfo.value) return ''
  const map = { 0: '报名待确认', 1: '报名已通过', 2: '报名已拒绝', 3: '已取消报名' }
  return map[registrationInfo.value.status] || '未知'
})

const showRegisterBtn = computed(() => {
  if (!isLoggedIn()) return false
  if (isPublisher.value) return false
  if (registrationInfo.value) return false
  if (activity.value.status !== 1) return false
  return true
})

function formatTime(time) {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

function goBack() { router.push('/activities') }

async function loadDetail() {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getActivityDetail(id)
    if (res.code === 200) activity.value = res.data || {}
  } catch { ElMessage.error('获取活动详情失败') }
  finally { loading.value = false }
}

async function loadRegistration() {
  if (!isLoggedIn()) return
  try {
    const id = route.params.id
    const res = await checkRegistration(id)
    if (res.code === 200 && res.data) registrationInfo.value = res.data
  } catch {}
}

async function loadRegistrations() {
  if (!isLoggedIn() || !activity.value.id || !isPublisher.value) return
  loadingRegs.value = true
  try {
    const res = await getActivityRegistrations(activity.value.id)
    if (res.code === 200 && Array.isArray(res.data)) registrationList.value = res.data
  } catch {} finally { loadingRegs.value = false }
}

async function handleRegister() {
  registering.value = true
  try {
    const id = route.params.id
    const res = await registerActivity(id, remark.value)
    if (res.code === 200) {
      ElMessage.success('报名成功，等待组织者审核！')
      registrationInfo.value = { status: 0, createTime: new Date().toISOString() }
    }
  } catch (err) { ElMessage.error(err?.msg || '报名失败') }
  finally { registering.value = false }
}

async function handleCancel() {
  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
  } catch { return }
  cancelling.value = true
  try {
    const res = await cancelRegistration(registrationInfo.value.id)
    if (res.code === 200) {
      ElMessage.success('已取消报名')
      if (registrationInfo.value.status === 1)
        activity.value.currentParticipants = Math.max(0, (activity.value.currentParticipants || 0) - 1)
      registrationInfo.value = null
    }
  } catch (err) { ElMessage.error(err?.msg || '取消失败') }
  finally { cancelling.value = false }
}

async function handleEndActivity() {
  try {
    await ElMessageBox.confirm(
      '确定要提前结束活动「' + activity.value.title + '」吗？<br>结束后将无法恢复，已报名的用户仍可正常参与。',
      '结束活动', { confirmButtonText: '确定结束', cancelButtonText: '取消', type: 'warning', dangerouslyUseHTMLString: true }
    )
  } catch { return }
  endingActivity.value = true
  try { const res = await endActivity(activity.value.id); if (res.code === 200) { ElMessage.success('活动已提前结束'); activity.value.status = 2 } }
  catch (err) { ElMessage.error(err?.msg || '操作失败') }
  finally { endingActivity.value = false }
}

function handleApprove(row) { auditDialog.value = { visible: true, isApprove: true, registrationId: row.id, remark: '', submitting: false } }
function handleReject(row) { auditDialog.value = { visible: true, isApprove: false, registrationId: row.id, remark: '', submitting: false } }

async function confirmAudit() {
  const { registrationId, isApprove, remark } = auditDialog.value
  if (!isApprove && !remark.trim()) { ElMessage.warning('请填写拒绝原因'); return }
  auditDialog.value.submitting = true
  try {
    const status = isApprove ? 1 : 2
    const res = await auditRegistration(registrationId, status, remark)
    if (res.code === 200) {
      ElMessage.success(isApprove ? '已通过该报名' : '已拒绝该报名')
      auditDialog.value.visible = false
      await loadRegistrations()
      const detailRes = await getActivityDetail(route.params.id)
      if (detailRes.code === 200) activity.value = detailRes.data || {}
    }
  } catch (err) { ElMessage.error(err?.msg || '审核操作失败') }
  finally { auditDialog.value.submitting = false }
}

onMounted(() => {
  loadDetail().then(() => {
    loadRegistration()
    if (isLoggedIn() && isPublisher.value) loadRegistrations()
  })
})
</script>

<style scoped>
.detail-page {
  max-width: 960px;
  margin: 0 auto;
}

.back-nav {
  margin-bottom: 16px;
}

.back-btn {
  border-radius: 10px;
  font-weight: 500;
  background: #fff;
  border: 1.5px solid #e8e8e8;
  color: #555;
  padding: 8px 18px;
}

.back-btn:hover {
  border-color: #4f6ef7;
  color: #4f6ef7;
}

.detail-card {
  border-radius: 16px;
  overflow: hidden;
}

/* ===== 海报区域 ===== */
.detail-hero {
  position: relative;
  width: 100%;
  height: 320px;
  overflow: hidden;
}

.hero-poster {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 32px 28px;
  background: linear-gradient(transparent, rgba(0,0,0,0.65));
}

.hero-info {
  color: #fff;
}

.hero-title {
  font-size: 20px;
  font-weight: 700;
  text-shadow: 0 2px 8px rgba(0,0,0,0.2);
}

.hero-no-poster {
  padding: 28px 28px 16px;
}

.hero-placeholder {
  text-align: center;
}

.hero-placeholder span {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
}

.hero-placeholder .hero-title {
  color: #1a1a2e;
  text-shadow: none;
  display: inline-block;
  margin-right: 12px;
  vertical-align: middle;
}

/* ===== 详情主体 ===== */
.detail-body {
  padding: 28px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  margin-bottom: 28px;
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 16px;
  background: #f8f9fc;
  border-radius: 12px;
}

.info-icon {
  font-size: 22px;
  flex-shrink: 0;
  margin-top: 2px;
}

.info-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 2px;
}

.info-value {
  font-size: 14px;
  font-weight: 500;
  color: #1a1a2e;
}

/* ===== 描述 ===== */
.section-title {
  font-size: 17px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.desc-section {
  margin-bottom: 28px;
}

.description-content {
  line-height: 1.8;
  color: #444;
  white-space: pre-wrap;
  padding: 16px;
  background: #fafafa;
  border-radius: 12px;
  border: 1px solid #f0f0f0;
}

/* ===== 操作区 ===== */
.action-section {
  margin-bottom: 24px;
}

.action-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-radius: 14px;
  flex-wrap: wrap;
}

.register-card {
  background: linear-gradient(135deg, #eef0ff, #e0e4ff);
  border: 1px solid #d0d6ff;
}

.mgmt-card {
  background: linear-gradient(135deg, #fff7e6, #ffe4b3);
  border: 1px solid #ffd591;
}

.action-icon {
  font-size: 32px;
  flex-shrink: 0;
}

.action-text {
  flex: 1;
  min-width: 120px;
}

.action-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
}

.action-desc {
  font-size: 13px;
  color: #666;
  margin-top: 2px;
}

.action-form {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.remark-input {
  width: 220px;
}

.register-btn {
  border-radius: 10px;
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  color: #fff;
  border: none;
  padding: 10px 24px;
  font-weight: 600;
}

.register-btn:hover {
  background: linear-gradient(135deg, #3d5bd9, #6b4ce6);
  color: #fff;
  box-shadow: 0 4px 12px rgba(79, 110, 247, 0.35);
}

.reg-alert {
  margin-bottom: 12px;
  border-radius: 10px;
}

.cancel-btn {
  border-radius: 10px;
  border-color: #f56c6c;
  color: #f56c6c;
  font-weight: 500;
}

.cancel-btn:hover {
  background: #fef0f0;
  color: #f56c6c;
  border-color: #f56c6c;
}

.end-btn {
  border-radius: 10px;
  background: #f56c6c;
  color: #fff;
  border: none;
  font-weight: 500;
}

.end-btn:hover {
  background: #e63939;
  color: #fff;
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.3);
}

/* ===== 报名管理 ===== */
.reg-mgmt-section {
  margin-top: 8px;
}

.count-tag {
  margin-left: 8px;
}

.mgmt-table {
  border-radius: 12px;
  overflow: hidden;
}

.remark-text {
  font-size: 13px;
  color: #606266;
}

.done-text {
  color: #909399;
  font-size: 13px;
}

.table-btn {
  border-radius: 6px;
  font-weight: 500;
}

.table-btn.approve {
  background: #52c41a;
  color: #fff;
  border: none;
}

.table-btn.approve:hover {
  background: #389e0d;
}

.table-btn.reject {
  background: #f56c6c;
  color: #fff;
  border: none;
}

.table-btn.reject:hover {
  background: #e63939;
}

/* 对话框 */
.audit-dialog :deep(.el-dialog__header) {
  font-weight: 600;
}

.dialog-btn {
  border-radius: 8px;
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  color: #fff;
  border: none;
}
</style>
