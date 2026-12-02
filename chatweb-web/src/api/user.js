// 文件：chatweb-web/src/api/user.js
// 作用：用户相关接口封装。
import request from './request'

/** 查看某用户资料 */
export function getUserDetail(id) {
  return request.get(`/users/${id}`)
}

/** 编辑自己的资料 */
export function updateMe(data) {
  return request.put('/users/me', data)
}

/** 上传头像（multipart/form-data） */
export function uploadAvatar(file) {
  const fd = new FormData()
  fd.append('file', file)
  return request.post('/users/avatar', fd)
}

/** 搜索用户 */
export function searchUsers(keyword) {
  return request.get('/users/search', { params: { keyword } })
}
