// ============================================================================
// 文件：chatweb-web/src/stores/player.js
// 作用：全局播放器状态管理（播放队列、当前歌曲、播放/暂停、上下首）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   播放器放在 MainLayout 底部（全局唯一），切页面也不断播。
//   为了让"聊天页分享的音乐"和"音乐页点播的歌"都能驱动同一个播放器，
//   把播放队列、当前歌曲、播放状态放进 Pinia 全局 store。
//   任何组件调用 playSong(song) 都能让全局播放器播放这首歌。
// ============================================================================
import { defineStore } from 'pinia'

export const usePlayerStore = defineStore('player', {
  state: () => ({
    queue: [],        // 播放队列（歌曲对象数组）
    currentIndex: -1, // 当前播放索引
    current: null,    // 当前歌曲对象
    playing: false    // 是否在播放
  }),
  getters: {
    hasPrev: (state) => state.currentIndex > 0,
    hasNext: (state) => state.currentIndex >= 0 && state.currentIndex < state.queue.length - 1
  },
  actions: {
    /** 设置播放队列，并从指定歌曲（startId）开始播放 */
    setQueue(list, startId) {
      this.queue = list || []
      const idx = this.queue.findIndex((s) => s.id === startId)
      this.currentIndex = idx >= 0 ? idx : (this.queue.length > 0 ? 0 : -1)
      this.current = this.currentIndex >= 0 ? this.queue[this.currentIndex] : null
      this.playing = this.current != null
    },
    /** 播放某首歌：队列里有就切过去，没有就单曲播放 */
    playSong(song) {
      const idx = this.queue.findIndex((s) => s.id === song.id)
      if (idx >= 0) {
        this.currentIndex = idx
      } else {
        this.queue = [song]
        this.currentIndex = 0
      }
      this.current = this.queue[this.currentIndex]
      this.playing = true
    },
    /** 下一首（列表循环） */
    next() {
      if (this.queue.length === 0) return
      this.currentIndex = (this.currentIndex + 1) % this.queue.length
      this.current = this.queue[this.currentIndex]
      this.playing = true
    },
    /** 上一首 */
    prev() {
      if (this.queue.length === 0) return
      this.currentIndex = (this.currentIndex - 1 + this.queue.length) % this.queue.length
      this.current = this.queue[this.currentIndex]
      this.playing = true
    },
    setPlaying(v) {
      this.playing = v
    }
  }
})
