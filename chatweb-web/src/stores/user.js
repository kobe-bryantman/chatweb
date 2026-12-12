// ============================================================================
// 文件：chatweb-web/src/stores/user.js
// 作用：用户状态管理（当前登录用户信息 + token）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   Pinia 是 Vue3 的状态管理库。很多组件都要用"当前用户是谁"这个信息，
//   如果每个组件各自发请求去查，既浪费又难同步。用 Pinia 存一份全局状态，
//   任何组件都能 import 后读取/修改，数据一改，所有用到的地方自动更新。
//   token 同时存 localStorage（浏览器本地存储），这样刷新页面后登录态还在。
// ============================================================================
import { defineStore } from 'pinia'
import { getMe } from '../api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,   // 当前用户 { id, account, nickname, avatar, gender, intro }
    token: sessionStorage.getItem('token') || ''
  }),
  getters: {
    isLogin: (state) => !!state.token
  },
  actions: {
    /** 登录/注册成功后调用：保存 token 和用户信息 */
    setLogin(token, user) {
      this.token = token
      this.user = user
      sessionStorage.setItem('token', token)
    },
    /** 只更新用户信息（如改资料、换头像后） */
    setUser(user) {
      this.user = user
    },
    /** 退出登录 */
    logout() {
      this.token = ''
      this.user = null
      sessionStorage.removeItem('token')
    },
    /** 从后端拉取当前用户信息（刷新页面后恢复） */
    async fetchMe() {
      const user = await getMe()
      this.user = user
      return user
    }
  }
})
