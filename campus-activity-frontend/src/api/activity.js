import request from './request'

/**
 * 获取所有启用的活动分类
 */
export function getCategories() {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

/**
 * 上传活动海报
 * @param {FormData} formData - 包含 file 字段的 FormData
 */
export function uploadPoster(formData) {
  return request({
    url: '/activity/upload-poster',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 获取活动统计数据（公开接口）
 */
export function getActivityStats() {
  return request({
    url: '/activity/stats',
    method: 'get'
  })
}

/**
 * 获取审核通过的活动列表（公开接口）
 */
export function getApprovedActivities() {
  return request({
    url: '/activity/list',
    method: 'get'
  })
}

/**
 * 获取活动详情
 * @param {number} id - 活动ID
 */
export function getActivityDetail(id) {
  return request({
    url: `/activity/detail/${id}`,
    method: 'get'
  })
}

/**
 * 用户报名活动
 * @param {number} activityId - 活动ID
 * @param {string} remark - 报名备注
 */
export function registerActivity(activityId, remark) {
  return request({
    url: '/activity/register',
    method: 'post',
    data: { activityId, remark }
  })
}

/**
 * 查询当前用户对某活动的报名状态
 * @param {number} activityId - 活动ID
 */
export function checkRegistration(activityId) {
  return request({
    url: `/activity/check-registration/${activityId}`,
    method: 'get'
  })
}

/**
 * 获取当前用户的报名列表
 */
export function getMyRegistrations() {
  return request({
    url: '/activity/my-registrations',
    method: 'get'
  })
}

/**
 * 取消报名
 * @param {number} id - 报名记录ID
 */
export function cancelRegistration(id) {
  return request({
    url: `/activity/cancel-registration/${id}`,
    method: 'post'
  })
}

/**
 * 获取当前用户发布的所有活动（含审核状态）
 */
export function getMyActivities() {
  return request({
    url: '/activity/my',
    method: 'get'
  })
}

/**
 * 发布活动
 * @param {Object} data - 活动信息
 */
export function publishActivity(data) {
  return request({
    url: '/activity/publish',
    method: 'post',
    data
  })
}

// ==================== 活动发布者操作 ====================

/**
 * 提前结束活动（仅发布者）
 * @param {number} id - 活动ID
 */
export function endActivity(id) {
  return request({
    url: `/activity/end/${id}`,
    method: 'post'
  })
}

// ==================== 报名审核（活动发布者） ====================

/**
 * 获取某活动的报名列表（仅活动发布者可查看）
 * @param {number} activityId - 活动ID
 */
export function getActivityRegistrations(activityId) {
  return request({
    url: `/activity/registrations/${activityId}`,
    method: 'get'
  })
}

/**
 * 审核报名（通过/拒绝）
 * @param {number} registrationId - 报名记录ID
 * @param {number} status - 1=通过, 2=拒绝
 * @param {string} auditRemark - 审核备注
 */
export function auditRegistration(registrationId, status, auditRemark) {
  return request({
    url: '/activity/audit-registration',
    method: 'post',
    data: { registrationId, status, auditRemark }
  })
}

// ==================== 管理员接口 ====================

/**
 * 获取待审核活动列表
 */
export function getPendingActivities() {
  return request({
    url: '/admin/activities/pending',
    method: 'get'
  })
}

/**
 * 获取所有活动（管理员用）
 */
export function getAllActivities() {
  return request({
    url: '/admin/activities/all',
    method: 'get'
  })
}

/**
 * 审核通过
 * @param {number} id - 活动ID
 * @param {string} remark - 审核备注
 */
export function approveActivity(id, remark) {
  return request({
    url: `/admin/activity/approve/${id}`,
    method: 'post',
    data: { remark }
  })
}

/**
 * 审核不通过（驳回）
 * @param {number} id - 活动ID
 * @param {string} remark - 驳回原因
 */
export function rejectActivity(id, remark) {
  return request({
    url: `/admin/activity/reject/${id}`,
    method: 'post',
    data: { remark }
  })
}

/**
 * 删除活动
 * @param {number} id - 活动ID
 */
export function deleteActivity(id) {
  return request({
    url: `/admin/activity/remove/${id}`,
    method: 'post'
  })
}

/**
 * 管理员结束活动（将进行中的活动改为已结束）
 * @param {number} id - 活动ID
 */
export function endActivityByAdmin(id) {
  return request({
    url: `/admin/activity/end/${id}`,
    method: 'post'
  })
}
