<!--
  文件：chatweb-web/src/views/Chat.vue
  作用：聊天主页面：左侧会话列表 + 右侧聊天窗口。
  支持文字消息、好友名片推荐、音乐分享，以及消息里的播放/保存/加好友操作。
  ----------------------------------------------------------------------------
  技术栈说明（通俗版）：
    进入会话时先拉历史消息（游标分页），发送消息后立即把返回的消息追加到列表，
    其余新消息靠 MainLayout 里的轮询自动到达。三者配合实现"实时聊天"。
-->
<template>
  <div class="chat-page">
    <!-- 左：会话列表 -->
    <div class="conversation-list">
      <div class="list-header">消息</div>
      <div
        v-for="conv in chatStore.conversations"
        :key="conv.chatType + '-' + conv.targetId"
        class="conv-item"
        :class="{ active: isActive(conv) }"
        @click="selectConversation(conv)"
      >
        <el-badge :value="conv.unread || 0" :hidden="!conv.unread" :max="99">
          <el-avatar :size="40" :src="conv.avatar || undefined">
            {{ (conv.name || '?').charAt(0) }}
          </el-avatar>
        </el-badge>
        <div class="conv-info">
          <div class="conv-name ellipsis">
            {{ conv.name }}<span v-if="conv.chatType === 2" class="count">({{ conv.memberCount }})</span>
          </div>
          <div class="conv-last ellipsis">{{ conv.lastContent || '暂无消息' }}</div>
        </div>
        <div class="conv-time">{{ shortTime(conv.lastTime) }}</div>
      </div>
      <el-empty v-if="chatStore.conversations.length === 0" description="还没有会话，去通讯录加好友吧" />
    </div>

    <!-- 右：聊天窗口 -->
    <div class="chat-window">
      <template v-if="chatStore.current">
        <div class="window-header">
          <div class="window-title">
            {{ chatStore.current.name }}
            <span v-if="chatStore.current.chatType === 2" class="count">({{ chatStore.current.memberCount }})</span>
          </div>
          <div class="tools">
            <el-button size="small" @click="openRecommendDialog">推荐好友</el-button>
            <el-button size="small" @click="openShareMusicDialog">分享音乐</el-button>
          </div>
        </div>

        <div ref="messagesRef" class="messages">
          <div v-if="hasMore" class="load-more">
            <el-button text size="small" @click="loadMore">加载更早的消息</el-button>
          </div>
          <MessageItem
            v-for="m in chatStore.messages"
            :key="m.id"
            :message="m"
            :current-user-id="userStore.user?.id"
            @play="playMusic"
            @save="openSaveDialog"
            @view-card="viewCard"
            @add-friend="addFriend"
          />
        </div>

        <div class="input-area">
          <el-input
            v-model="draft"
            type="textarea"
            :rows="3"
            resize="none"
            placeholder="输入消息，Enter 发送，Shift+Enter 换行"
            @keydown.enter.exact.prevent="sendText"
          />
          <el-button type="primary" :loading="sending" @click="sendText">发送</el-button>
        </div>
      </template>
      <div v-else class="empty">
        <el-empty description="选择一个会话开始聊天" />
      </div>
    </div>

    <!-- 推荐好友弹窗 -->
    <el-dialog v-model="recommendVisible" title="推荐好友" width="420px">
      <el-input v-model="friendKeyword" placeholder="搜索好友" clearable />
      <div class="friend-pick">
        <div v-for="f in filteredFriends" :key="f.id" class="pick-item" @click="sendCard(f)">
          <el-avatar :size="32" :src="f.avatar || undefined">{{ (f.nickname || '?').charAt(0) }}</el-avatar>
          <span class="ellipsis">{{ f.nickname }}</span>
        </div>
        <el-empty v-if="filteredFriends.length === 0" description="没有可推荐的好友" />
      </div>
    </el-dialog>

    <!-- 分享音乐弹窗 -->
    <el-dialog v-model="shareVisible" title="分享音乐" width="560px">
      <div class="share-body">
        <div class="share-playlists">
          <div
            v-for="p in sharePlaylists"
            :key="p.id"
            class="pick-item"
            :class="{ active: sharePlaylistId === p.id }"
            @click="selectSharePlaylist(p)"
          >
            {{ p.name }}
          </div>
        </div>
        <div class="share-songs">
          <div v-for="s in shareSongs" :key="s.id" class="pick-item" @click="sendMusic(s)">
            <span class="ellipsis">{{ s.title }}</span>
            <span class="sub ellipsis">{{ s.artist }}</span>
          </div>
          <el-empty v-if="shareSongs.length === 0" description="该歌单暂无歌曲" />
        </div>
      </div>
    </el-dialog>

    <!-- 保存到歌单弹窗 -->
    <el-dialog v-model="saveVisible" title="保存到歌单" width="360px">
      <div class="friend-pick">
        <div v-for="p in myPlaylists" :key="p.id" class="pick-item" @click="saveToPlaylist(p)">
          {{ p.name }}
        </div>
      </div>
    </el-dialog>

    <!-- 名片资料卡弹窗 -->
    <el-dialog v-model="profileVisible" title="用户资料" width="360px">
      <div v-if="profileData" class="profile-card">
        <el-avatar :size="64" :src="profileData.avatar || undefined">{{ (profileData.nickname || '?').charAt(0) }}</el-avatar>
        <div class="profile-name">{{ profileData.nickname }}</div>
        <div class="profile-sub">账号：{{ profileData.account }}</div>
        <div class="profile-sub">性别：{{ genderText(profileData.gender) }}</div>
        <div class="profile-sub">介绍：{{ profileData.intro || '暂无' }}</div>
        <el-button
          v-if="profileData.isFriend"
          type="primary"
          disabled
          style="width:100%;margin-top:12px"
        >已是好友</el-button>
        <el-button
          v-else-if="profileData.requestPending"
          type="info"
          disabled
          style="width:100%;margin-top:12px"
        >已申请</el-button>
        <el-button
          v-else
          type="primary"
          style="width:100%;margin-top:12px"
          @click="addFriendById(profileData.id)"
        >加好友</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { useChatStore } from '../stores/chat'
import { usePlayerStore } from '../stores/player'
import { listFriends, sendFriendRequest } from '../api/friend'
import { privateHistory, groupHistory, sendPrivate, sendGroup, markRead } from '../api/message'
import { listPlaylists, listPlaylistSongs, addSongToPlaylist } from '../api/playlist'
import { getUserDetail } from '../api/user'
import MessageItem from '../components/MessageItem.vue'

const userStore = useUserStore()
const chatStore = useChatStore()
const playerStore = usePlayerStore()

const draft = ref('')
const sending = ref(false)
const hasMore = ref(false)
const messagesRef = ref(null)

// 弹窗状态
const recommendVisible = ref(false)
const shareVisible = ref(false)
const saveVisible = ref(false)
const profileVisible = ref(false)
const friendKeyword = ref('')
const friends = ref([])
const sharePlaylists = ref([])
const sharePlaylistId = ref(null)
const shareSongs = ref([])
const myPlaylists = ref([])
const saveTarget = ref(null)
const profileData = ref(null)

// 从通讯录"发消息"跳转过来时，current 已被设置但还没加载历史，这里补一次加载
onMounted(() => {
  if (chatStore.current && chatStore.messages.length === 0) {
    loadHistory()
  }
})

const filteredFriends = computed(() => {
  const kw = friendKeyword.value.trim()
  if (!kw) return friends.value
  return friends.value.filter((f) => f.nickname.includes(kw) || f.account.includes(kw))
})

// 选中会话：加载历史 + 标记已读 + 滚动到底部
async function selectConversation(conv) {
  chatStore.setCurrent({ ...conv })
  await loadHistory()
  markRead({ chatType: conv.chatType, targetId: conv.targetId }).catch(() => {})
}

function isActive(conv) {
  const cur = chatStore.current
  return cur && cur.chatType === conv.chatType && cur.targetId === conv.targetId
}

async function loadHistory() {
  const cur = chatStore.current
  if (!cur) return
  const list = cur.chatType === 1
    ? await privateHistory(cur.targetId, null, 20)
    : await groupHistory(cur.targetId, null, 20)
  chatStore.setMessages(list)
  hasMore.value = list.length === 20
  await scrollToBottom()
}

async function loadMore() {
  const cur = chatStore.current
  const firstId = chatStore.messages[0]?.id
  if (!cur || !firstId) return
  const earlier = cur.chatType === 1
    ? await privateHistory(cur.targetId, firstId, 20)
    : await groupHistory(cur.targetId, firstId, 20)
  const oldHeight = messagesRef.value?.scrollHeight || 0
  chatStore.setMessages([...earlier, ...chatStore.messages])
  hasMore.value = earlier.length === 20
  await nextTick()
  // 保持滚动位置：新插入顶部内容的高度差
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight - oldHeight
  }
}

async function scrollToBottom() {
  await nextTick()
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

// 发送文字消息
async function sendText() {
  const content = draft.value.trim()
  if (!content || !chatStore.current) return
  sending.value = true
  try {
    const cur = chatStore.current
    const msg = cur.chatType === 1
      ? await sendPrivate({ toUserId: cur.targetId, msgType: 'text', content })
      : await sendGroup({ groupId: cur.targetId, msgType: 'text', content })
    chatStore.appendMessage(msg)
    draft.value = ''
    await scrollToBottom()
  } finally {
    sending.value = false
  }
}

// ---- 推荐好友 ----
async function openRecommendDialog() {
  friends.value = await listFriends()
  friendKeyword.value = ''
  recommendVisible.value = true
}
async function sendCard(f) {
  if (!chatStore.current) return
  const cur = chatStore.current
  const msg = cur.chatType === 1
    ? await sendPrivate({ toUserId: cur.targetId, msgType: 'card', cardUserId: f.id })
    : await sendGroup({ groupId: cur.targetId, msgType: 'card', cardUserId: f.id })
  chatStore.appendMessage(msg)
  recommendVisible.value = false
  await scrollToBottom()
}

// ---- 分享音乐 ----
async function openShareMusicDialog() {
  sharePlaylists.value = await listPlaylists()
  sharePlaylistId.value = null
  shareSongs.value = []
  shareVisible.value = true
}
async function selectSharePlaylist(p) {
  sharePlaylistId.value = p.id
  shareSongs.value = await listPlaylistSongs(p.id)
}
async function sendMusic(s) {
  if (!chatStore.current) return
  const cur = chatStore.current
  const msg = cur.chatType === 1
    ? await sendPrivate({ toUserId: cur.targetId, msgType: 'music', musicId: s.id })
    : await sendGroup({ groupId: cur.targetId, msgType: 'music', musicId: s.id })
  chatStore.appendMessage(msg)
  shareVisible.value = false
  await scrollToBottom()
}

// ---- 消息内操作 ----
function playMusic(music) {
  playerStore.playSong(music)
}

async function openSaveDialog(music) {
  saveTarget.value = music
  myPlaylists.value = await listPlaylists()
  saveVisible.value = true
}
async function saveToPlaylist(p) {
  try {
    await addSongToPlaylist(p.id, saveTarget.value.id)
    ElMessage.success(`已保存到《${p.name}》`)
    saveVisible.value = false
  } catch (e) {
    // 错误已在拦截器统一提示（如"该歌曲已在此歌单"）
  }
}

async function viewCard(cardUser) {
  if (!cardUser) return
  profileData.value = await getUserDetail(cardUser.id)
  profileVisible.value = true
}

async function addFriend(cardUser) {
  if (!cardUser) return
  await addFriendById(cardUser.id)
}
async function addFriendById(id) {
  try {
    await sendFriendRequest({ toUserId: id, message: '来自好友推荐' })
    ElMessage.success('好友申请已发送')
    profileVisible.value = false
  } catch (e) {
    // 错误已统一提示
  }
}

function genderText(g) {
  return g === 1 ? '男' : g === 2 ? '女' : '未知'
}

function shortTime(t) {
  if (!t) return ''
  const d = new Date(String(t).replace(/-/g, '/'))
  const now = new Date()
  const hm = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
  if (d.toDateString() === now.toDateString()) return hm
  return `${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
</script>

<style scoped>
.chat-page {
  display: flex;
  height: 100%;
}
.conversation-list {
  width: 280px;
  background: #fff;
  border-right: 1px solid #ebeef5;
  overflow-y: auto;
}
.list-header {
  padding: 16px;
  font-size: 18px;
  font-weight: bold;
}
.conv-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  cursor: pointer;
}
.conv-item:hover {
  background: #f5f7fa;
}
.conv-item.active {
  background: #ecf5ff;
}
.conv-info {
  flex: 1;
  min-width: 0;
}
.conv-name {
  font-size: 15px;
  color: #303133;
}
.count {
  color: #909399;
  font-size: 12px;
}
.conv-last {
  font-size: 12px;
  color: #909399;
}
.conv-time {
  font-size: 11px;
  color: #c0c4cc;
}
.chat-window {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.window-header {
  height: 56px;
  padding: 0 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}
.window-title {
  font-size: 16px;
  font-weight: bold;
}
.messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}
.load-more {
  text-align: center;
  margin-bottom: 8px;
}
.input-area {
  height: 120px;
  padding: 12px;
  background: #fff;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 10px;
  align-items: flex-end;
}
.empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}
.friend-pick,
.share-playlists,
.share-songs {
  max-height: 320px;
  overflow-y: auto;
  margin-top: 8px;
}
.pick-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  border-radius: 6px;
  cursor: pointer;
}
.pick-item:hover {
  background: #f5f7fa;
}
.pick-item.active {
  background: #ecf5ff;
  color: #409eff;
}
.sub {
  font-size: 12px;
  color: #909399;
}
.share-body {
  display: flex;
  gap: 12px;
}
.share-playlists {
  width: 200px;
  border-right: 1px solid #ebeef5;
}
.share-songs {
  flex: 1;
}
.profile-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}
.profile-name {
  font-size: 18px;
  font-weight: bold;
}
.profile-sub {
  color: #909399;
  font-size: 13px;
}
</style>
