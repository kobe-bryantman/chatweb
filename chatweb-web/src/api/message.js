// 文件：chatweb-web/src/api/message.js
// 作用：消息相关接口封装。
import request from './request'

/** 发私聊消息 */
export function sendPrivate(data) {
  return request.post('/messages/private', data)
}

/** 发群消息 */
export function sendGroup(data) {
  return request.post('/messages/group', data)
}

/** 私聊历史消息（游标分页） */
export function privateHistory(userId, lastId, size = 20) {
  return request.get('/messages/private', { params: { userId, lastId, size } })
}

/** 群聊历史消息 */
export function groupHistory(groupId, lastId, size = 20) {
  return request.get('/messages/group', { params: { groupId, lastId, size } })
}

/** 轮询 */
export function poll(afterId) {
  return request.get('/messages/poll', { params: { afterId } })
}

/** 更新已读游标 */
export function markRead(data) {
  return request.post('/messages/read', data)
}
