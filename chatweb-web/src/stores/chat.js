// ============================================================================
// 文件：chatweb-web/src/stores/chat.js
// 作用：聊天状态管理（会话列表、当前会话、消息、轮询游标）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   轮询机制的核心状态都放这里：
//   - afterId：上次已经拿到的最新消息 id，下次轮询只取比它新的消息（增量）。
//   - conversations：会话列表，轮询返回后整体覆盖。
//   - messages：当前打开会话的消息数组。
//   - polling：防止上一次轮询还没返回就发起下一次（串行）。
// ============================================================================
import { defineStore } from 'pinia'
import { poll } from '../api/message'

export const useChatStore = defineStore('chat', {
  state: () => ({
    conversations: [],        // 会话列表
    current: null,            // 当前打开的会话 { chatType, targetId, name, avatar, memberCount }
    messages: [],             // 当前会话的消息列表
    afterId: 0,               // 轮询游标
    pendingFriendRequests: 0, // 待处理好友申请数（通讯录红点）
    polling: false            // 是否正在轮询（防重入）
  }),
  actions: {
    /** 清空所有聊天状态（退出登录/切换账号时调用，防止不同账号数据串号） */
    reset() {
      this.conversations = []
      this.current = null
      this.messages = []
      this.afterId = 0
      this.pendingFriendRequests = 0
      this.polling = false
    },
    setConversations(list) {
      this.conversations = list
    },
    setCurrent(c) {
      this.current = c
      this.messages = []
    },
    setMessages(list) {
      this.messages = list
    },
    /** 追加消息并去重（自己发的和轮询拿到的可能重复） */
    appendMessage(msg) {
      if (msg && !this.messages.some((m) => m.id === msg.id)) {
        this.messages.push(msg)
      }
    },
    setPendingFriendRequests(n) {
      this.pendingFriendRequests = n
    },
    /**
     * 执行一次轮询：拿新消息 + 会话列表 + 待处理好友数。
     * 返回本次拿到的新消息数组，由调用方决定是否追加到当前会话。
     */
    async doPoll() {
      if (this.polling) return []   // 上一次没回来就不发新的，避免请求堆积
      this.polling = true
      try {
        const data = await poll(this.afterId)
        if (data.latestId > this.afterId) {
          this.afterId = data.latestId   // 推进游标
        }
        if (data.conversations) {
          this.conversations = data.conversations
        }
        this.pendingFriendRequests = data.pendingFriendRequests || 0
        return data.messages || []
      } finally {
        this.polling = false
      }
    }
  }
})
