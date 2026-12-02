<!--
  文件：chatweb-web/src/layout/MainLayout.vue
  作用：登录后的主布局：左侧导航 + 中间内容区 + 底部全局播放器。
  同时在这里启动"全局轮询"，让任何页面都能实时收到新消息。
  ----------------------------------------------------------------------------
  技术栈说明（通俗版）：
    轮询 = 每 2 秒调用一次 /api/messages/poll，拿回新消息、会话列表、好友申请数。
    setInterval 定时器驱动；页面隐藏时暂停（省资源），恢复可见时立即拉一次。
-->
<template>
  <div class="layout">
    <div class="body">
      <!-- 左侧导航 -->
      <aside class="sidebar">
        <div class="logo">聊天网站</div>
        <nav class="nav">
          <router-link to="/chat" class="nav-item" active-class="active">
            <el-icon><ChatDotRound /></el-icon><span>消息</span>
          </router-link>
          <router-link to="/contacts" class="nav-item" active-class="active">
            <el-icon><User /></el-icon><span>通讯录</span>
            <el-badge v-if="chatStore.pendingFriendRequests > 0" :value="chatStore.pendingFriendRequests" class="badge" />
          </router-link>
          <router-link to="/music" class="nav-item" active-class="active">
            <el-icon><Headset /></el-icon><span>音乐</span>
          </router-link>
          <router-link to="/profile" class="nav-item" active-class="active">
            <el-icon><UserFilled /></el-icon><span>我的</span>
          </router-link>
        </nav>
        <div class="sidebar-bottom">
          <el-avatar :size="36" :src="userStore.user?.avatar || undefined">
            {{ (userStore.user?.nickname || '?').charAt(0) }}
          </el-avatar>
          <div class="nickname ellipsis">{{ userStore.user?.nickname }}</div>
          <el-button text size="small" @click="logout">退出</el-button>
        </div>
      </aside>

      <!-- 中间内容区：路由出口，渲染当前页面组件 -->
      <main class="main">
        <router-view />
      </main>
    </div>

    <!-- 底部全局播放器 -->
    <PlayerBar />
  </div>
</template>

<script setup>
import { onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useChatStore } from '../stores/chat'
import { markRead } from '../api/message'
import PlayerBar from '../components/PlayerBar.vue'

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()

let timer = null

onMounted(async () => {
  // 刷新页面后恢复当前用户信息
  if (!userStore.user) {
    try {
      await userStore.fetchMe()
    } catch (e) {
      // token 失效时 request 拦截器会自动跳登录，这里静默即可
    }
  }
  startPolling()
  document.addEventListener('visibilitychange', onVisibility)
})

onUnmounted(() => {
  stopPolling()
  document.removeEventListener('visibilitychange', onVisibility)
})

function startPolling() {
  stopPolling()
  timer = setInterval(tick, 2000)   // 每 2 秒轮询一次
}

function stopPolling() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

// 页面隐藏/显示时：隐藏暂停轮询，恢复可见立即拉一次
function onVisibility() {
  if (document.visibilityState === 'hidden') {
    stopPolling()
  } else {
    tick()
    startPolling()
  }
}

// 执行一次轮询
async function tick() {
  if (document.visibilityState === 'hidden') return
  try {
    const newMessages = await chatStore.doPoll()
    const cur = chatStore.current
    if (cur && newMessages.length > 0) {
      let received = false
      for (const m of newMessages) {
        if (belongsToCurrent(cur, m)) {
          chatStore.appendMessage(m)   // 追加到当前会话
          received = true
        }
      }
      if (received) {
        markCurrentRead(cur)   // 当前会话有新消息 -> 标记已读
      }
    }
  } catch (e) {
    // 轮询失败静默处理，不弹错误，下次继续尝试
  }
}

// 判断某条消息是否属于当前打开的会话
function belongsToCurrent(cur, m) {
  if (cur.chatType === 1) {
    return m.chatType === 1 && (m.toUserId === cur.targetId || m.fromUserId === cur.targetId)
  }
  return m.chatType === 2 && m.groupId === cur.targetId
}

function markCurrentRead(cur) {
  markRead({ chatType: cur.chatType, targetId: cur.targetId }).catch(() => {})
}

function logout() {
  userStore.logout()
  chatStore.reset()   // 清空聊天状态，防止下一个账号看到上一个账号的会话
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.body {
  flex: 1;
  display: flex;
  overflow: hidden;
}
.sidebar {
  width: 200px;
  background: #2b2f3a;
  color: #fff;
  display: flex;
  flex-direction: column;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
  color: #fff;
}
.nav {
  flex: 1;
  padding: 10px 0;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 24px;
  color: #cfd3dc;
  text-decoration: none;
  font-size: 15px;
}
.nav-item:hover {
  background: #3a3f4b;
  color: #fff;
}
.nav-item.active {
  background: #409eff;
  color: #fff;
}
.badge {
  margin-left: auto;
}
.sidebar-bottom {
  padding: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-top: 1px solid #3a3f4b;
}
.nickname {
  flex: 1;
  color: #fff;
  font-size: 14px;
}
.main {
  flex: 1;
  overflow: hidden;
  background: #f5f6f7;
}
</style>
