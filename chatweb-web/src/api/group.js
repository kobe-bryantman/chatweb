// 文件：chatweb-web/src/api/group.js
// 作用：群聊相关接口封装。
import request from './request'

/** 创建群 */
export function createGroup(data) {
  return request.post('/groups', data)
}

/** 我加入的群列表 */
export function listGroups() {
  return request.get('/groups')
}

/** 群详情（含成员） */
export function getGroupDetail(id) {
  return request.get(`/groups/${id}`)
}

/** 邀请好友进群 */
export function inviteGroup(id, userIds) {
  return request.post(`/groups/${id}/members`, { userIds })
}

/** 退群 */
export function leaveGroup(id) {
  return request.delete(`/groups/${id}/members/me`)
}
