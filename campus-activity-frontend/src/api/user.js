import request from './request'

/**
 * 获取当前登录用户个人信息
 */
export function getProfile() {
  return request({
    url: '/user/profile',
    method: 'get'
  })
}

/**
 * 上传/更换头像
 * @param {FormData} formData - 包含 file 字段的 FormData
 */
export function updateAvatar(formData) {
  return request({
    url: '/user/avatar',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
