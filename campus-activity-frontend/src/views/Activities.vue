<template>
  <div class="activities-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-content">
        <h2 class="page-title">📋 活动列表</h2>
        <p class="page-desc">发现校园里的精彩活动，报名参与吧</p>
      </div>
    </div>

    <!-- 分类筛选 -->
    <div class="filter-bar">
      <el-tag
        :type="activeCategory === null ? 'primary' : 'info'"
        :effect="activeCategory === null ? 'dark' : 'plain'"
        class="filter-tag"
        @click="activeCategory = null"
      >
        全部
      </el-tag>
      <el-tag
        v-for="cat in categories"
        :key="cat.id"
        :type="activeCategory === cat.id ? 'primary' : 'info'"
        :effect="activeCategory === cat.id ? 'dark' : 'plain'"
        class="filter-tag"
        @click="activeCategory = cat.id"
      >
        {{ cat.name }}
      </el-tag>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading" :size="36"><Loading /></el-icon>
      <p>正在加载活动...</p>
    </div>

    <!-- 活动列表 -->
    <div v-else-if="filteredActivities.length > 0" class="activity-grid">
      <div
        v-for="item in filteredActivities"
        :key="item.id"
        class="activity-card-wrap"
        @click="viewDetail(item)"
      >
        <el-card shadow="never" :body-style="{ padding: '0' }" class="activity-card">
          <!-- 海报 -->
          <div class="card-poster">
            <img
              v-if="item.poster"
              :src="item.poster"
              class="poster-img"
            />
            <div v-else class="poster-placeholder">
              <div class="placeholder-icon">📸</div>
              <span>暂无海报</span>
            </div>
            <div class="card-status" v-if="item.status !== undefined">
              <el-tag size="small" :type="item.status === 1 ? 'success' : 'info'" effect="dark">
                {{ item.status === 1 ? '进行中' : '已结束' }}
              </el-tag>
            </div>
          </div>

          <!-- 内容 -->
          <div class="card-body">
            <h3 class="card-title">{{ item.title }}</h3>
            <div class="card-tags">
              <span class="card-tag location">📍 {{ item.location || '待定' }}</span>
            </div>
            <div class="card-time">
              🕐 {{ formatTime(item.startTime) }} ~ {{ formatTime(item.endTime) }}
            </div>
            <div class="card-footer">
              <div class="card-count">
                <div class="count-bar">
                  <div
                    class="count-fill"
                    :style="{ width: Math.min((item.currentParticipants || 0) / (item.maxParticipants || 9999) * 100, 100) + '%' }"
                  ></div>
                </div>
                <span class="count-text">👥 {{ item.currentParticipants || 0 }} / {{ item.maxParticipants || '不限' }}</span>
              </div>
              <el-button class="view-btn" size="small">查看详情</el-button>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-else description="暂无活动">
      <template #image>
        <div class="empty-icon">📭</div>
      </template>
      <el-button class="empty-btn" @click="$router.push('/publish')">去发布活动</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getApprovedActivities } from '@/api/activity'
import { Loading } from '@element-plus/icons-vue'

const router = useRouter()

const activities = ref([])
const categories = ref([])
const loading = ref(false)
const activeCategory = ref(null)

const filteredActivities = computed(() => {
  if (activeCategory.value === null) return activities.value
  return activities.value.filter(a => a.categoryId === activeCategory.value)
})

function formatTime(time) {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

function viewDetail(item) {
  router.push({ name: 'ActivityDetail', params: { id: item.id } })
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getApprovedActivities()
    if (res.code === 200) {
      activities.value = res.data || []
      // 从活动数据中提取唯一分类
      const catSet = new Map()
      activities.value.forEach(a => {
        if (a.categoryId && a.categoryName && !catSet.has(a.categoryId)) {
          catSet.set(a.categoryId, { id: a.categoryId, name: a.categoryName })
        }
      })
      categories.value = Array.from(catSet.values())
    }
  } catch (err) {
    console.error('获取活动列表失败', err)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.activities-page {
  max-width: 1200px;
  margin: 0 auto;
}

/* ===== 页面头部 ===== */
.page-header {
  margin-bottom: 20px;
}

.page-header-content {
  padding: 4px 0;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.page-desc {
  font-size: 14px;
  color: #909399;
}

/* ===== 分类筛选 ===== */
.filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 24px;
  padding: 12px 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.filter-tag {
  cursor: pointer;
  border-radius: 8px;
  padding: 6px 14px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.filter-tag:hover {
  transform: translateY(-1px);
}

/* ===== 加载状态 ===== */
.loading-state {
  text-align: center;
  padding: 60px 0;
  color: #909399;
}

.loading-state p {
  margin-top: 12px;
  font-size: 14px;
}

/* ===== 活动网格 ===== */
.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.activity-card-wrap {
  cursor: pointer;
  transition: transform 0.25s ease;
}

.activity-card-wrap:hover {
  transform: translateY(-6px);
}

.activity-card {
  border-radius: 14px;
  overflow: hidden;
  transition: box-shadow 0.3s ease;
}

.activity-card-wrap:hover .activity-card {
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
}

/* ===== 海报 ===== */
.card-poster {
  position: relative;
  width: 100%;
  height: 180px;
  overflow: hidden;
}

.poster-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.activity-card-wrap:hover .poster-img {
  transform: scale(1.05);
}

.poster-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa, #e4e7ed);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #bbb;
  font-size: 14px;
}

.placeholder-icon {
  font-size: 36px;
}

.card-status {
  position: absolute;
  top: 12px;
  right: 12px;
}

/* ===== 卡片内容 ===== */
.card-body {
  padding: 16px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 6px;
}

.card-tag {
  font-size: 12px;
  color: #909399;
}

.card-time {
  font-size: 12px;
  color: #909399;
  margin-bottom: 14px;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.card-count {
  flex: 1;
  min-width: 0;
}

.count-bar {
  height: 4px;
  background: #f0f0f0;
  border-radius: 4px;
  margin-bottom: 4px;
  overflow: hidden;
}

.count-fill {
  height: 100%;
  background: linear-gradient(90deg, #4f6ef7, #7c5cfc);
  border-radius: 4px;
  transition: width 0.5s ease;
}

.count-text {
  font-size: 11px;
  color: #909399;
}

.view-btn {
  border-radius: 8px;
  font-weight: 500;
  flex-shrink: 0;
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  color: #fff;
  border: none;
}

.view-btn:hover {
  background: linear-gradient(135deg, #3d5bd9, #6b4ce6);
  color: #fff;
  box-shadow: 0 4px 12px rgba(79, 110, 247, 0.3);
}

/* ===== 空状态 ===== */
.empty-icon {
  font-size: 64px;
}

.empty-btn {
  border-radius: 10px;
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  color: #fff;
  border: none;
  margin-top: 8px;
}

.empty-btn:hover {
  background: linear-gradient(135deg, #3d5bd9, #6b4ce6);
  color: #fff;
}
</style>
