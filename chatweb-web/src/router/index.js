// ============================================================================
// 文件：chatweb-web/src/router/index.js
// 作用：前端路由配置 + 登录守卫。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   vue-router 负责"URL <-> 页面组件"的映射。访问哪个路径就显示哪个组件。
//
//   为什么用 createWebHashHistory（hash 模式）？
//     hash 模式的 URL 长这样：http://localhost:5173/#/chat
//     井号后面的部分不会发给服务器，刷新页面也不会 404（服务器永远拿到的是根路径）。
//     对纯前端项目来说最省事，部署时不需要额外配置服务器路由重写。
//
//   路由守卫 beforeEach：
//     每次跳转前执行。逻辑是：没有 token 且不是去登录页 -> 强制回登录页；
//     已有 token 却去登录页 -> 强制去聊天页。这样实现"未登录不能访问业务页面"。
// ============================================================================
import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/chat',
    children: [
      { path: 'chat', component: () => import('../views/Chat.vue') },
      { path: 'contacts', component: () => import('../views/Contacts.vue') },
      { path: 'music', component: () => import('../views/Music.vue') },
      { path: 'profile', component: () => import('../views/Profile.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 全局前置守卫
router.beforeEach((to) => {
  const token = sessionStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    return '/login'            // 未登录 -> 去登录页
  }
  if (to.path === '/login' && token) {
    return '/chat'             // 已登录 -> 不去登录页，直接去聊天页
  }
  return true
})

export default router
