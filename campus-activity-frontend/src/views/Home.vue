<template>
  <div class="home-page">
    <!-- 欢迎横幅 -->
    <div class="hero-section">
      <div class="hero-bg"></div>
      <div class="hero-content">
        <div class="hero-icon">🎉</div>
        <h2 class="hero-title">欢迎回来，校园活动家！</h2>
        <p class="hero-subtitle">发现精彩活动，丰富校园生活，从这里开始</p>
        <div class="hero-actions">
          <el-button class="hero-btn primary" @click="$router.push('/activities')">
            浏览活动
          </el-button>
          <el-button class="hero-btn" @click="$router.push('/publish')">
            发布活动
          </el-button>
        </div>
      </div>
    </div>

    <!-- 数据统计（加载中骨架） -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="item in statConfigs" :key="item.label">
        <el-card shadow="never" class="stat-card" :style="{ '--accent': item.color }">
          <div class="stat-inner">
            <div class="stat-icon-wrapper" :style="{ background: item.color + '15' }">
              <span class="stat-emoji">{{ item.icon }}</span>
            </div>
            <div class="stat-info">
              <div v-if="loading" class="stat-skeleton"></div>
              <div v-else class="stat-number">{{ stats[item.key] ?? '--' }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </div>
          <div class="stat-bar" :style="{ background: `linear-gradient(90deg, ${item.color}40, ${item.color}20, transparent)` }"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 功能入口 -->
    <el-row :gutter="20" class="feature-row">
      <el-col :span="8" v-for="feature in features" :key="feature.title">
        <el-card shadow="never" class="feature-card" @click="feature.action">
          <div class="feature-icon" :style="{ background: feature.bg }">
            <span>{{ feature.emoji }}</span>
          </div>
          <div class="feature-title">{{ feature.title }}</div>
          <div class="feature-desc">{{ feature.desc }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 精选活动 -->
    <el-card class="section-card" shadow="never">
      <div class="section-header">
        <div class="section-left">
          <span class="section-emoji">🔥</span>
          <div>
            <div class="section-title">热门活动</div>
            <div class="section-desc">最近发布的进行中活动</div>
          </div>
        </div>
        <el-button class="section-more" text @click="$router.push('/activities')">
          查看全部 →
        </el-button>
      </div>

      <!-- 活动卡片 -->
      <div v-if="loadingActivities" class="loading-state">
        <el-icon class="is-loading" :size="28"><Loading /></el-icon>
        <p>正在加载活动...</p>
      </div>
      <div v-else-if="recentActivities.length > 0" class="activity-mini-grid">
        <div
          v-for="item in recentActivities"
          :key="item.id"
          class="activity-mini-card"
          @click="$router.push(`/activity/detail/${item.id}`)"
        >
          <div class="mini-poster">
            <img v-if="item.poster" :src="item.poster" />
            <div v-else class="mini-placeholder">📸</div>
          </div>
          <div class="mini-body">
            <div class="mini-title">{{ item.title }}</div>
            <div class="mini-meta">📍 {{ item.location || '待定' }}</div>
            <div class="mini-footer">
              <span class="mini-count">👥 {{ item.currentParticipants || 0 }}人</span>
              <el-tag size="small" type="success" effect="dark" class="mini-tag">进行中</el-tag>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无进行中的活动" :image-size="60" />
    </el-card>

    <!-- 后端连接测试 -->
    <el-card class="test-card" shadow="never">
      <div class="test-header">
        <div class="test-left">
          <div class="test-icon">🔗</div>
          <div>
            <div class="test-title">后端连接测试</div>
            <div class="test-desc">检测后端 API 服务是否正常运行</div>
          </div>
        </div>
        <el-button class="test-btn" @click="testConnection" :loading="loadingTest">
          {{ loadingTest ? '检测中...' : '开始检测' }}
        </el-button>
      </div>
      <div v-if="testResult" class="test-result success">
        <div class="result-icon">✅</div>
        <div class="result-content">
          <div class="result-msg">{{ testResult.message }}</div>
          <div class="result-time">服务器时间：{{ testResult.time }}</div>
        </div>
      </div>
      <div v-if="testError" class="test-result error">
        <div class="result-icon">❌</div>
        <div class="result-content">
          <div class="result-msg">{{ testError }}</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { getActivityStats, getApprovedActivities } from '@/api/activity'
import { Loading } from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(true)
const loadingActivities = ref(true)
const loadingTest = ref(false)
const testResult = ref(null)
const testError = ref(null)

// 统计数据
const stats = reactive({
  ongoingCount: 0,
  totalParticipants: 0,
  endedCount: 0,
  totalCount: 0
})

const statConfigs = [
  { key: 'ongoingCount', icon: '📋', label: '进行中活动', color: '#4f6ef7' },
  { key: 'totalParticipants', icon: '👥', label: '报名人数', color: '#52c41a' },
  { key: 'endedCount', icon: '✅', label: '已结束活动', color: '#faad14' },
  { key: 'totalCount', icon: '🏆', label: '活动总数', color: '#f56c6c' }
]

const features = reactive([
  { emoji: '📅', title: '浏览活动', desc: '查看所有审核通过的活动，发现你感兴趣的', bg: 'linear-gradient(135deg, #eef0ff, #e0e4ff)', action: () => router.push('/activities') },
  { emoji: '✏️', title: '发布活动', desc: '组织活动，分享创意，让更多人参与进来', bg: 'linear-gradient(135deg, #f0fff4, #d8f5e0)', action: () => router.push('/publish') },
  { emoji: '👤', title: '个人中心', desc: '管理你的活动与报名，查看个人资料', bg: 'linear-gradient(135deg, #fff7e6, #ffe4b3)', action: () => router.push('/my') }
])

// 最近活动
const recentActivities = ref([])

const testConnection = async () => {
  loadingTest.value = true
  testResult.value = null
  testError.value = null
  try {
    const res = await axios.get('/api/hello')
    testResult.value = res.data.data
  } catch (e) {
    testError.value = '后端未启动或连接失败，请先启动 Spring Boot 后端 (localhost:8080)'
  } finally {
    loadingTest.value = false
  }
}

onMounted(async () => {
  // 1. 拉取统计数据
  try {
    const res = await getActivityStats()
    if (res.code === 200 && res.data) {
      Object.assign(stats, res.data)
    }
  } catch (e) {
    console.error('获取统计数据失败', e)
  } finally {
    loading.value = false
  }

  // 2. 拉取热门活动（取前3条）
  try {
    const res = await getApprovedActivities()
    if (res.code === 200 && Array.isArray(res.data)) {
      recentActivities.value = res.data.slice(0, 3)
    }
  } catch (e) {
    console.error('获取活动列表失败', e)
  } finally {
    loadingActivities.value = false
  }
})
</script>

<style scoped>
.home-page {
  max-width: 1100px;
  margin: 0 auto;
}

/* ===== 欢迎横幅 ===== */
.hero-section {
  position: relative;
  border-radius: 18px;
  overflow: hidden;
  padding: 48px 40px;
  margin-bottom: 24px;
}

.hero-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #4f6ef7 0%, #7c5cfc 40%, #b47cff 100%);
  z-index: 0;
}

.hero-bg::after {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 80% 20%, rgba(255,255,255,0.15) 0%, transparent 60%),
              radial-gradient(ellipse at 20% 80%, rgba(255,255,255,0.1) 0%, transparent 50%);
}

.hero-content {
  position: relative;
  z-index: 1;
  color: #fff;
  text-align: center;
}

.hero-icon {
  font-size: 48px;
  margin-bottom: 12px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.hero-title {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
  letter-spacing: 0.5px;
}

.hero-subtitle {
  font-size: 15px;
  opacity: 0.85;
  margin-bottom: 24px;
}

.hero-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.hero-btn {
  border-radius: 12px;
  padding: 10px 28px;
  font-weight: 600;
  font-size: 14px;
  border: 2px solid rgba(255,255,255,0.3);
  background: rgba(255,255,255,0.15);
  color: #fff;
  backdrop-filter: blur(4px);
  transition: all 0.25s ease;
}

.hero-btn:hover {
  background: rgba(255,255,255,0.25);
  color: #fff;
  border-color: rgba(255,255,255,0.5);
  transform: translateY(-2px);
}

.hero-btn.primary {
  background: #fff;
  color: #4f6ef7;
  border-color: #fff;
}

.hero-btn.primary:hover {
  background: rgba(255,255,255,0.9);
  box-shadow: 0 6px 20px rgba(0,0,0,0.15);
  color: #3d5bd9;
}

/* ===== 统计卡片 ===== */
.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 14px;
  padding: 6px 0;
  position: relative;
  overflow: hidden;
  cursor: pointer;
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

.stat-icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-emoji {
  font-size: 22px;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1.2;
}

.stat-skeleton {
  width: 60px;
  height: 26px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease infinite;
  border-radius: 4px;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}

.stat-bar {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3px;
}

/* ===== 功能入口 ===== */
.feature-row {
  margin-bottom: 24px;
}

.feature-card {
  text-align: center;
  padding: 28px 20px;
  border-radius: 14px;
  cursor: pointer;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.feature-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.08);
}

.feature-icon {
  width: 60px;
  height: 60px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  font-size: 28px;
}

.feature-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 6px;
}

.feature-desc {
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

/* ===== 精选活动区块 ===== */
.section-card {
  border-radius: 16px;
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
}

.section-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-emoji {
  font-size: 28px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
}

.section-desc {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}

.section-more {
  color: #4f6ef7;
  font-weight: 500;
  font-size: 13px;
}

.section-more:hover {
  color: #3d5bd9;
}

.loading-state {
  text-align: center;
  padding: 40px 0;
  color: #909399;
}

.loading-state p {
  margin-top: 8px;
  font-size: 13px;
}

/* ===== 活动小卡片 ===== */
.activity-mini-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.activity-mini-card {
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #f0f0f0;
  cursor: pointer;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.activity-mini-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
}

.mini-poster {
  width: 100%;
  height: 120px;
  overflow: hidden;
}

.mini-poster img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.activity-mini-card:hover .mini-poster img {
  transform: scale(1.05);
}

.mini-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa, #e4e7ed);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
}

.mini-body {
  padding: 12px 14px;
}

.mini-title {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mini-meta {
  font-size: 12px;
  color: #909399;
  margin-bottom: 10px;
}

.mini-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.mini-count {
  font-size: 12px;
  color: #909399;
}

.mini-tag {
  font-size: 11px;
}

/* ===== 测试卡片 ===== */
.test-card {
  border-radius: 14px;
}

.test-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.test-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.test-icon {
  font-size: 28px;
}

.test-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
}

.test-desc {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}

.test-btn {
  border-radius: 10px;
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  color: #fff;
  border: none;
  padding: 8px 24px;
  font-weight: 500;
}

.test-btn:hover {
  background: linear-gradient(135deg, #3d5bd9, #6b4ce6);
  color: #fff;
  box-shadow: 0 4px 12px rgba(79, 110, 247, 0.3);
}

.test-result {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: 10px;
}

.test-result.success {
  background: #f0fff4;
  border: 1px solid #b7eb8f;
}

.test-result.error {
  background: #fff2f0;
  border: 1px solid #ffccc7;
}

.result-icon {
  font-size: 20px;
  flex-shrink: 0;
}

.result-msg {
  font-size: 14px;
  font-weight: 500;
  color: #1a1a2e;
}

.result-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
