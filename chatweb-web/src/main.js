// ============================================================================
// 文件：chatweb-web/src/main.js
// 作用：前端应用的"入口文件"，负责创建 Vue 应用、挂载插件、启动。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   - createApp(App)：创建一个 Vue 应用实例，根组件是 App.vue。
//   - createPinia()：Pinia 是 Vue3 官方推荐的状态管理库，用来全局共享数据
//     （比如当前登录用户、聊天会话列表、播放器队列），跨组件都能读写。
//   - router：vue-router 负责"路由"，即 URL 和页面组件的对应关系。
//   - ElementPlus：一套现成的 UI 组件库（按钮、输入框、弹窗、表格等），
//     全量引入，省去按需加载的配置麻烦。
//   - ElementPlusIconsVue：Element Plus 的图标库，全部注册成全局组件，
//     之后模板里可以直接写 <el-icon><Search /></el-icon> 这类图标。
// ============================================================================
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import './styles/index.css'

const app = createApp(App)

app.use(createPinia())      // 状态管理
app.use(router)             // 路由
app.use(ElementPlus)        // UI 组件库

// 批量注册所有图标为全局组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.mount('#app')           // 挂载到 index.html 的 #app
