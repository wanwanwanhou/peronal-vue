<template>
  <div class="admin-container">
    <!-- 页面头部 -->
    <div class="admin-header">
      <div>
        <h2 class="admin-title">⚙️ 管理员后台</h2>
        <p class="admin-desc">活动审核、用户管理、系统运营</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <el-card shadow="never" class="stat-card" :style="{ '--accent': stat.color }">
          <div class="stat-inner">
            <div class="stat-icon" :style="{ background: stat.color + '15', color: stat.color }">
              {{ stat.icon }}
            </div>
            <div class="stat-info">
              <div class="stat-num">{{ stat.count }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
          <div class="stat-bar" :style="{ background: stat.color + '25' }"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tab 切换 -->
    <el-card shadow="never" class="admin-card">
      <el-tabs v-model="activeTab" class="admin-tabs">
        <el-tab-pane label="待审核" name="pending">
          <el-table :data="pendingList" stripe style="width: 100%" class="admin-table" empty-text="暂无待审核活动">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="location" label="地点" width="140" />
            <el-table-column label="活动时间" width="180">
              <template #default="{ row }">{{ formatTime(row.startTime) }} ~ {{ formatTime(row.endTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="290" fixed="right">
              <template #default="{ row }">
                <el-button class="act-btn approve" size="small" @click="handleApprove(row)">通过</el-button>
                <el-button class="act-btn reject" size="small" @click="handleReject(row)">驳回</el-button>
                <el-button class="act-btn delete" size="small" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="进行中" name="active">
          <el-table :data="activeList" stripe style="width: 100%" class="admin-table" empty-text="暂无进行中的活动">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="location" label="地点" width="140" />
            <el-table-column label="报名人数" width="120">
              <template #default="{ row }">{{ row.currentParticipants || 0 }} / {{ row.maxParticipants || '不限' }}</template>
            </el-table-column>
            <el-table-column label="活动时间" width="180">
              <template #default="{ row }">{{ formatTime(row.startTime) }} ~ {{ formatTime(row.endTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="250" fixed="right">
              <template #default="{ row }">
                <el-button class="act-btn end" size="small" @click="handleEndByAdmin(row)">结束</el-button>
                <el-button class="act-btn delete" size="small" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="已结束" name="ended">
          <el-table :data="endedList" stripe style="width: 100%" class="admin-table" empty-text="暂无已结束活动">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="location" label="地点" width="140" />
            <el-table-column label="结束方式" width="140">
              <template #default="{ row }">
                <el-tag v-if="row.status === 2" type="primary" size="small" effect="plain">正常结束</el-tag>
                <el-tag v-else-if="row.status === 3" type="info" size="small" effect="plain">已取消</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <el-button class="act-btn delete" size="small" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="已驳回" name="rejected">
          <el-table :data="rejectedList" stripe style="width: 100%" class="admin-table" empty-text="暂无已驳回活动">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="auditRemark" label="驳回原因" min-width="200" />
            <el-table-column label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <el-button class="act-btn delete" size="small" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAllActivities, approveActivity, rejectActivity,
  deleteActivity, endActivityByAdmin
} from '@/api/activity'

const activeTab = ref('pending')
const allActivities = ref([])

const pendingList = computed(() => allActivities.value.filter(a => a.status === 0))
const activeList = computed(() => allActivities.value.filter(a => a.status === 1))
const endedList = computed(() => allActivities.value.filter(a => a.status === 2 || a.status === 3))
const rejectedList = computed(() => allActivities.value.filter(a => a.status === 4))

const stats = computed(() => [
  { icon: '⏳', label: '待审核', count: pendingList.value.length, color: '#faad14' },
  { icon: '▶️', label: '进行中', count: activeList.value.length, color: '#52c41a' },
  { icon: '✅', label: '已结束', count: endedList.value.length, color: '#909399' },
  { icon: '❌', label: '已驳回', count: rejectedList.value.length, color: '#f56c6c' }
])

function formatTime(t) { if (!t) return '-'; return t.substring(0, 16).replace('T', ' ') }

async function loadData() {
  try { const res = await getAllActivities(); if (res.code === 200) allActivities.value = res.data || [] } catch {}
}

// 审核
async function handleApprove(row) {
  let value
  try {
    const result = await ElMessageBox.prompt('可填写审核备注（选填）', '审核通过', {
      confirmButtonText: '确认通过', cancelButtonText: '取消', inputPlaceholder: '备注信息…'
    })
    value = result.value
  } catch { return }
  try { await approveActivity(row.id, value || ''); ElMessage.success('审核通过'); await loadData() }
  catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || '审核失败') }
}

async function handleReject(row) {
  let value
  try {
    const result = await ElMessageBox.prompt('请填写驳回原因', '驳回活动', {
      confirmButtonText: '确认驳回', cancelButtonText: '取消', inputPlaceholder: '驳回原因…',
      inputValidator: val => !!val || '请填写驳回原因'
    })
    value = result.value
  } catch { return }
  try { await rejectActivity(row.id, value); ElMessage.success('已驳回'); await loadData() }
  catch (err) { ElMessage.error(err?.response?.data?.message || err?.message || '驳回失败') }
}

// 结束
async function handleEndByAdmin(row) {
  try {
    await ElMessageBox.confirm(
      `确定要结束活动「${row.title}」吗？<br>结束后将无法继续报名。`,
      '结束活动', { confirmButtonText: '确定结束', cancelButtonText: '取消', type: 'warning', dangerouslyUseHTMLString: true }
    )
    await endActivityByAdmin(row.id); ElMessage.success('活动已结束'); await loadData()
  } catch {}
}

// 删除
async function handleDelete(row) {
  const statusMap = { 0: '待审核', 1: '进行中', 2: '已结束', 3: '已取消', 4: '已驳回' }
  const label = statusMap[row.status] || '未知'
  try {
    await ElMessageBox.confirm(
      `确定要删除「${row.title}」吗？<br>该活动目前状态为【${label}】。<br>删除后数据不可恢复！`,
      '删除活动', { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning', dangerouslyUseHTMLString: true }
    )
  } catch { return }
  try { const res = await deleteActivity(row.id); if (res && res.code === 200) { ElMessage.success('活动已删除'); await loadData() } else { ElMessage.error(res?.message || '删除失败') } }
  catch (err) { ElMessage.error(err?.message || '删除失败') }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.admin-container {
  max-width: 1200px;
  margin: 0 auto;
}

.admin-header {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.admin-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.admin-desc {
  font-size: 14px;
  color: #909399;
}

/* ===== 统计卡片 ===== */
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 14px;
  overflow: hidden;
  transition: transform 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-inner {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 4px 0;
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-num {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}

.stat-bar {
  height: 3px;
  margin-top: 8px;
  border-radius: 2px;
}

/* ===== 主卡片 ===== */
.admin-card {
  border-radius: 16px;
}

.admin-tabs {
  margin-top: 4px;
}

.admin-tabs :deep(.el-tabs__header) {
  margin-bottom: 16px;
}

.admin-tabs :deep(.el-tabs__item) {
  font-weight: 500;
  font-size: 14px;
  padding: 0 16px;
}

.admin-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(90deg, #4f6ef7, #7c5cfc);
  height: 3px;
  border-radius: 2px;
}

/* ===== 表格 ===== */
.admin-table {
  border-radius: 10px;
  overflow: hidden;
}

.admin-table :deep(th.el-table__cell) {
  background: #f8f9fc;
  font-weight: 600;
  color: #444;
}

/* ===== 操作按钮 ===== */
.act-btn {
  border-radius: 6px;
  font-weight: 500;
  font-size: 12px;
  padding: 5px 14px;
  border: none;
  color: #fff;
}

.act-btn.approve {
  background: #52c41a;
}
.act-btn.approve:hover {
  background: #389e0d;
}

.act-btn.reject {
  background: #faad14;
}
.act-btn.reject:hover {
  background: #d48806;
}

.act-btn.end {
  background: #4f6ef7;
}
.act-btn.end:hover {
  background: #3d5bd9;
}

.act-btn.delete {
  background: #f56c6c;
}
.act-btn.delete:hover {
  background: #e63939;
}
</style>
