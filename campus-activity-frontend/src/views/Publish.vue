<template>
  <div class="publish-page">
    <div class="page-header">
      <h2 class="page-title">✏️ 发布活动</h2>
      <p class="page-desc">填写活动信息，提交审核后即可展示给全校同学</p>
    </div>

    <el-card shadow="never" class="publish-card">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        label-position="right"
        class="publish-form"
      >
        <!-- 基本信息 -->
        <div class="form-section">
          <div class="form-section-title">📌 基本信息</div>

          <el-form-item label="活动标题" prop="title">
            <el-input
              v-model="form.title"
              placeholder="请输入活动标题，最多200字"
              maxlength="200"
              show-word-limit
              clearable
            />
          </el-form-item>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="活动分类" prop="categoryId">
                <el-select
                  v-model="form.categoryId"
                  placeholder="请选择分类"
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="item in categories"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="活动地点" prop="location">
                <el-input v-model="form.location" placeholder="如：大学生活动中心101室" clearable />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 时间设置 -->
        <div class="form-section">
          <div class="form-section-title">⏰ 时间设置</div>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="开始时间" prop="startTime">
                <el-date-picker
                  v-model="form.startTime"
                  type="datetime"
                  placeholder="选择开始时间"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DDTHH:mm:ss"
                  :disabled-date="disabledStartDate"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="结束时间" prop="endTime">
                <el-date-picker
                  v-model="form.endTime"
                  type="datetime"
                  placeholder="选择结束时间"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DDTHH:mm:ss"
                  :disabled-date="disabledEndDate"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 报名设置 -->
        <div class="form-section">
          <div class="form-section-title">📋 报名设置</div>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="报名开始" prop="registrationStart">
                <el-date-picker
                  v-model="form.registrationStart"
                  type="datetime"
                  placeholder="选填：报名开始时间"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DDTHH:mm:ss"
                  style="width: 100%"
                  clearable
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="报名截止" prop="registrationEnd">
                <el-date-picker
                  v-model="form.registrationEnd"
                  type="datetime"
                  placeholder="选填：报名截止时间"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DDTHH:mm:ss"
                  :disabled-date="disabledRegEndDate"
                  style="width: 100%"
                  clearable
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="人数上限" prop="maxParticipants">
            <el-input-number
              v-model="form.maxParticipants"
              :min="0"
              :max="99999"
              style="width: 200px"
            />
            <span class="form-hint">设为 0 表示不限制人数</span>
          </el-form-item>
        </div>

        <!-- 详情内容 -->
        <div class="form-section">
          <div class="form-section-title">📝 活动详情</div>

          <el-form-item label="活动海报" prop="poster">
            <div class="upload-wrapper">
              <el-upload
                ref="uploadRef"
                :auto-upload="false"
                :show-file-list="false"
                :on-change="handlePosterChange"
                accept="image/jpeg,image/png,image/webp"
              >
                <template #trigger>
                  <div v-if="!form.poster" class="upload-placeholder">
                    <el-icon :size="28"><Plus /></el-icon>
                    <span>上传海报</span>
                  </div>
                  <div v-else class="upload-preview" @click.stop>
                    <el-image :src="form.poster" fit="cover" class="preview-img" />
                    <div class="upload-actions">
                      <el-button size="small" class="action-btn warn" @click.stop="handleRemovePoster">移除</el-button>
                      <el-button size="small" class="action-btn" @click.stop="triggerUpload">重新选择</el-button>
                    </div>
                  </div>
                </template>
              </el-upload>
            </div>
          </el-form-item>

          <el-form-item label="活动描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="8"
              placeholder="请详细描述活动内容、流程、注意事项等"
              maxlength="5000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 提交按钮 -->
        <el-form-item>
          <div class="form-actions">
            <el-button class="submit-btn" :loading="submitting" @click="handleSubmit">
              提交审核
            </el-button>
            <el-button class="reset-btn" @click="handleReset">重置</el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategories, uploadPoster, publishActivity } from '@/api/activity'
import { useRouter } from 'vue-router'

const router = useRouter()
const formRef = ref(null)
const uploadRef = ref(null)
const categories = ref([])
const submitting = ref(false)

const form = reactive({
  title: '', categoryId: null, poster: '', description: '',
  location: '', startTime: '', endTime: '',
  registrationStart: '', registrationEnd: '', maxParticipants: 0
})

const validateStartTime = (rule, value, callback) => {
  if (!value) { callback(new Error('请选择活动开始时间')); return }
  callback()
}

const validateEndTime = (rule, value, callback) => {
  if (!value) { callback(new Error('请选择活动结束时间')); return }
  if (form.startTime && value <= form.startTime) { callback(new Error('结束时间必须晚于开始时间')); return }
  callback()
}

const rules = {
  title: [
    { required: true, message: '请输入活动标题', trigger: 'blur' },
    { min: 2, max: 200, message: '标题长度在 2 到 200 个字符', trigger: 'blur' }
  ],
  categoryId: [{ required: true, message: '请选择活动分类', trigger: 'change' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  startTime: [{ required: true, validator: validateStartTime, trigger: 'change' }],
  endTime: [{ required: true, validator: validateEndTime, trigger: 'change' }]
}

const disabledStartDate = (time) => time.getTime() < Date.now() - 86400000

const disabledEndDate = (time) => {
  if (form.startTime) {
    const startDate = new Date(form.startTime)
    const startDay = new Date(startDate.getFullYear(), startDate.getMonth(), startDate.getDate())
    return time.getTime() < startDay.getTime()
  }
  return time.getTime() < Date.now() - 86400000
}

const disabledRegEndDate = (time) => {
  if (form.registrationStart) {
    const regStart = new Date(form.registrationStart)
    const regStartDay = new Date(regStart.getFullYear(), regStart.getMonth(), regStart.getDate())
    return time.getTime() < regStartDay.getTime()
  }
  return false
}

const handlePosterChange = async (uploadFile) => {
  const formData = new FormData()
  formData.append('file', uploadFile.raw)
  try {
    const res = await uploadPoster(formData)
    form.poster = res.data
    ElMessage.success('海报上传成功')
  } catch { ElMessage.error('海报上传失败') }
}

const triggerUpload = () => { const el = uploadRef.value?.$el?.querySelector('input[type=file]'); if (el) el.click() }
const handleRemovePoster = () => { form.poster = '' }

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) { ElMessage.warning('请完善表单信息'); return }
    submitting.value = true
    try {
      await publishActivity({
        title: form.title, categoryId: form.categoryId, poster: form.poster || null,
        description: form.description || null, location: form.location,
        startTime: form.startTime, endTime: form.endTime,
        registrationStart: form.registrationStart || null, registrationEnd: form.registrationEnd || null,
        maxParticipants: form.maxParticipants || 0
      })
      await ElMessageBox.alert('活动已提交审核，管理员审核通过后即可展示，请耐心等待。', '发布成功', {
        confirmButtonText: '知道了', type: 'success', callback: () => router.push('/my')
      })
    } catch {} finally { submitting.value = false }
  })
}

const handleReset = () => { formRef.value?.resetFields(); form.poster = ''; form.maxParticipants = 0 }

onMounted(async () => {
  try { const res = await getCategories(); categories.value = res.data || [] } catch {}
})
</script>

<style scoped>
.publish-page {
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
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

.publish-card {
  border-radius: 16px;
}

.publish-form {
  padding: 8px 16px;
}

/* ===== 表单区块 ===== */
.form-section {
  margin-bottom: 28px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f3f3f3;
}

.form-section:last-of-type {
  border-bottom: none;
  margin-bottom: 8px;
}

.form-section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 18px;
  padding-left: 10px;
  border-left: 3px solid #4f6ef7;
}

.form-hint {
  font-size: 12px;
  color: #909399;
  margin-left: 12px;
}

/* ===== 海报上传 ===== */
.upload-wrapper {
  width: 100%;
}

.upload-placeholder {
  width: 260px;
  height: 170px;
  border: 2px dashed #d9d9d9;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #999;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafafa;
}

.upload-placeholder:hover {
  border-color: #4f6ef7;
  color: #4f6ef7;
  background: #f5f6ff;
}

.upload-preview {
  position: relative;
  width: 260px;
  height: 170px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e8e8e8;
}

.preview-img {
  width: 100%;
  height: 100%;
}

.upload-actions {
  position: absolute;
  bottom: 0; left: 0; right: 0;
  background: rgba(0,0,0,0.55);
  display: flex;
  justify-content: center;
  gap: 8px;
  padding: 8px;
}

.action-btn {
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
  background: rgba(255,255,255,0.2);
  color: #fff;
  border: 1px solid rgba(255,255,255,0.3);
}

.action-btn:hover {
  background: rgba(255,255,255,0.3);
  color: #fff;
}

.action-btn.warn {
  background: rgba(245,108,108,0.6);
  border-color: transparent;
}

.action-btn.warn:hover {
  background: rgba(245,108,108,0.8);
}

/* ===== 提交按钮 ===== */
.form-actions {
  display: flex;
  gap: 14px;
  padding-top: 8px;
}

.submit-btn {
  padding: 10px 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #4f6ef7, #7c5cfc);
  color: #fff;
  border: none;
  font-weight: 600;
  font-size: 15px;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #3d5bd9, #6b4ce6);
  color: #fff;
  box-shadow: 0 6px 20px rgba(79, 110, 247, 0.35);
  transform: translateY(-1px);
}

.reset-btn {
  border-radius: 10px;
  font-weight: 500;
  border: 1.5px solid #e8e8e8;
  color: #666;
}

.reset-btn:hover {
  border-color: #f56c6c;
  color: #f56c6c;
}
</style>
