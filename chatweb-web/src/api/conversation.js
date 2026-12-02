// 文件：chatweb-web/src/api/conversation.js
// 作用：会话列表接口封装。
import request from './request'

/** 我的会话列表 */
export function listConversations() {
  return request.get('/conversations')
}
