// 文件：chatweb-web/src/api/friend.js
// 作用：好友相关接口封装。
import request from './request'

/** 发起好友申请 */
export function sendFriendRequest(data) {
  return request.post('/friends/requests', data)
}

/** 我收到的好友申请列表 */
export function listFriendRequests() {
  return request.get('/friends/requests')
}

/** 处理申请：action = agree / reject */
export function handleFriendRequest(id, action) {
  return request.put(`/friends/requests/${id}`, { action })
}

/** 我的好友列表 */
export function listFriends() {
  return request.get('/friends')
}

/** 待处理申请数 */
export function pendingCount() {
  return request.get('/friends/pending-count')
}
