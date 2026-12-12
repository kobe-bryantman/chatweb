<!--
  文件：chatweb-web/src/views/Contacts.vue
  作用：通讯录页面：好友列表 + 搜索添加好友 + 新的朋友（申请处理）+ 群聊管理。
  ----------------------------------------------------------------------------
  功能点：
    - 搜索用户并按账号/昵称加好友
    - 处理收到的好友申请（同意/拒绝）
    - 群列表、新建群、退群
    - 好友资料卡：发消息 / 推荐给他人
-->
<template>
  <div class="contacts">
    <el-tabs v-model="tab" class="tabs">
      <!-- 好友 -->
      <el-tab-pane label="好友" name="friends">
        <div class="search-bar">
          <el-input v-model="searchKeyword" placeholder="输入账号或昵称搜索用户" clearable @keyup.enter="search">
            <template #append>
              <el-button @click="search">搜索</el-button>
            </template>
          </el-input>
        </div>

        <!-- 搜索结果 -->
        <div v-if="searchResults.length > 0" class="section">
          <div class="section-title">搜索结果</div>
          <div v-for="u in searchResults" :key="u.id" class="item">
            <el-avatar :size="36" :src="u.avatar || undefined">{{ (u.nickname || '?').charAt(0) }}</el-avatar>
            <div class="item-info">
              <div class="ellipsis">{{ u.nickname }}</div>
              <div class="sub">账号：{{ u.account }}</div>
            </div>
            <el-button size="small" type="primary" @click="addUser(u)">加好友</el-button>
          </div>
        </div>

        <!-- 好友列表 -->
        <div class="section">
          <div class="section-title">我的好友</div>
          <div v-for="f in friends" :key="f.id" class="item" @click="viewProfile(f.id)">
            <el-avatar :size="36" :src="f.avatar || undefined">{{ (f.nickname || '?').charAt(0) }}</el-avatar>
            <div class="item-info">
              <div class="ellipsis">{{ f.nickname }}</div>
              <div class="sub">账号：{{ f.account }}</div>
            </div>
          </div>
          <el-empty v-if="friends.length === 0 && searchResults.length === 0" description="还没有好友，去搜索添加吧" />
        </div>
      </el-tab-pane>

      <!-- 新的朋友 -->
      <el-tab-pane name="requests">
        <template #label>
          <span>新的朋友</span>
          <el-badge v-if="chatStore.pendingFriendRequests > 0" :value="chatStore.pendingFriendRequests" style="margin-left:4px" />
        </template>
        <div v-for="r in requests" :key="r.id" class="item">
          <el-avatar :size="36" :src="r.fromAvatar || undefined">{{ (r.fromNickname || '?').charAt(0) }}</el-avatar>
          <div class="item-info">
            <div class="ellipsis">{{ r.fromNickname }}</div>
            <div class="sub">{{ r.message || '请求加你为好友' }}</div>
          </div>
          <template v-if="r.status === 0">
            <el-button size="small" type="success" @click="handleRequest(r, 'agree')">同意</el-button>
            <el-button size="small" @click="handleRequest(r, 'reject')">拒绝</el-button>
          </template>
          <el-tag v-else-if="r.status === 1" type="success" size="small">已同意</el-tag>
          <el-tag v-else type="info" size="small">已拒绝</el-tag>
        </div>
        <el-empty v-if="requests.length === 0" description="没有新的好友申请" />
      </el-tab-pane>

      <!-- 群聊 -->
      <el-tab-pane label="群聊" name="groups">
        <div class="section-header">
          <span class="section-title">我的群聊</span>
          <el-button size="small" type="primary" @click="openCreateGroup">新建群</el-button>
        </div>
        <div v-for="g in groups" :key="g.id" class="item" @click="viewGroup(g)">
          <el-avatar :size="36" :src="undefined">{{ (g.name || '群').charAt(0) }}</el-avatar>
          <div class="item-info">
            <div class="ellipsis">{{ g.name }}（{{ g.memberCount }}人）</div>
          </div>
        </div>
        <el-empty v-if="groups.length === 0" description="还没有群聊" />
      </el-tab-pane>
    </el-tabs>

    <!-- 好友资料卡 -->
    <el-dialog v-model="profileVisible" title="用户资料" width="360px">
      <div v-if="profileData" class="profile-card">
        <el-avatar :size="64" :src="profileData.avatar || undefined">{{ (profileData.nickname || '?').charAt(0) }}</el-avatar>
        <div class="profile-name">{{ profileData.nickname }}</div>
        <div class="profile-sub">账号：{{ profileData.account }}</div>
        <div class="profile-sub">性别：{{ genderText(profileData.gender) }}</div>
        <div class="profile-sub">介绍：{{ profileData.intro || '暂无' }}</div>
        <div v-if="profileData.isFriend" class="profile-actions">
          <el-button type="primary" style="flex:1" @click="goChat">发消息</el-button>
          <el-button style="flex:1" @click="openRecommend">推荐给他人</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 新建群弹窗 -->
    <el-dialog v-model="groupVisible" title="新建群聊" width="420px">
      <el-form label-width="80px">
        <el-form-item label="群名称">
          <el-input v-model="groupForm.name" maxlength="20" placeholder="请输入群名称" />
        </el-form-item>
        <el-form-item label="选择好友">
          <el-select v-model="groupForm.memberIds" multiple placeholder="请选择好友" style="width:100%">
            <el-option v-for="f in friends" :key="f.id" :label="f.nickname" :value="f.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="groupVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="submitCreateGroup">创建</el-button>
      </template>
    </el-dialog>

    <!-- 群详情/退群弹窗 -->
    <el-dialog v-model="groupDetailVisible" :title="currentGroup?.name" width="360px">
      <div v-for="m in groupMembers" :key="m.id" class="item">
        <el-avatar :size="32" :src="m.avatar || undefined">{{ (m.nickname || '?').charAt(0) }}</el-avatar>
        <div class="item-info">
          <div class="ellipsis">{{ m.nickname }} {{ m.role === 'owner' ? '（群主）' : '' }}</div>
        </div>
      </div>
      <template #footer>
        <el-button type="danger" @click="leaveCurrentGroup">退出群聊</el-button>
      </template>
    </el-dialog>

    <!-- 推荐给他人弹窗 -->
    <el-dialog v-model="recommendVisible" title="推荐给好友" width="360px">
      <div v-for="f in recommendFriends" :key="f.id" class="pick-item" @click="sendRecommend(f)">
        <el-avatar :size="32" :src="f.avatar || undefined">{{ (f.nickname || '?').charAt(0) }}</el-avatar>
        <span class="ellipsis">{{ f.nickname }}</span>
      </div>
      <el-empty v-if="recommendFriends.length === 0" description="没有可推荐的好友" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useChatStore } from '../stores/chat'
import { listFriends, listFriendRequests, handleFriendRequest, sendFriendRequest } from '../api/friend'
import { searchUsers, getUserDetail } from '../api/user'
import { listGroups, createGroup, getGroupDetail, leaveGroup } from '../api/group'
import { sendPrivate } from '../api/message'

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()

const tab = ref('friends')
const searchKeyword = ref('')
const searchResults = ref([])
const friends = ref([])
const requests = ref([])
const groups = ref([])

const profileVisible = ref(false)
const profileData = ref(null)

const groupVisible = ref(false)
const creating = ref(false)
const groupForm = ref({ name: '', memberIds: [] })

const groupDetailVisible = ref(false)
const currentGroup = ref(null)
const groupMembers = ref([])

const recommendVisible = ref(false)
const recommendFriends = ref([])

onMounted(loadAll)

async function loadAll() {
  friends.value = await listFriends()
  requests.value = await listFriendRequests()
  groups.value = await listGroups()
}

async function search() {
  const kw = searchKeyword.value.trim()
  if (!kw) return
  searchResults.value = await searchUsers(kw)
}

async function addUser(u) {
  try {
    await sendFriendRequest({ toUserId: u.id, message: '' })
    ElMessage.success('好友申请已发送')
  } catch (e) {}
}

async function handleRequest(r, action) {
  try {
    await handleFriendRequest(r.id, action)
    ElMessage.success(action === 'agree' ? '已同意' : '已拒绝')
    await loadAll()
    // 更新通讯录红点
    chatStore.setPendingFriendRequests(Math.max(0, chatStore.pendingFriendRequests - 1))
  } catch (e) {}
}

async function viewProfile(id) {
  profileData.value = await getUserDetail(id)
  profileVisible.value = true
}

// 发消息：设置当前会话并跳到聊天页
function goChat() {
  chatStore.setCurrent({
    chatType: 1,
    targetId: profileData.value.id,
    name: profileData.value.nickname,
    avatar: profileData.value.avatar,
    memberCount: null
  })
  profileVisible.value = false
  router.push('/chat')
}

function openRecommend() {
  recommendFriends.value = friends.value.filter((f) => f.id !== profileData.value.id)
  recommendVisible.value = true
}

async function sendRecommend(f) {
  try {
    // 把资料卡里的人（名片）推荐给选中的好友 f（私聊发送名片）
    await sendPrivate({ toUserId: f.id, msgType: 'card', cardUserId: profileData.value.id })
    ElMessage.success(`已推荐给 ${f.nickname}`)
    recommendVisible.value = false
    profileVisible.value = false
  } catch (e) {}
}

async function openCreateGroup() {
  groupForm.value = { name: '', memberIds: [] }
  groupVisible.value = true
}

async function submitCreateGroup() {
  if (!groupForm.value.name.trim()) {
    ElMessage.warning('请输入群名称')
    return
  }
  if (groupForm.value.memberIds.length === 0) {
    ElMessage.warning('请至少选择一位好友')
    return
  }
  creating.value = true
  try {
    await createGroup({ name: groupForm.value.name, memberIds: groupForm.value.memberIds })
    ElMessage.success('创建成功')
    groupVisible.value = false
    await loadAll()
  } finally {
    creating.value = false
  }
}

async function viewGroup(g) {
  const detail = await getGroupDetail(g.id)
  currentGroup.value = detail
  groupMembers.value = detail.members
  groupDetailVisible.value = true
}

async function leaveCurrentGroup() {
  try {
    await ElMessageBox.confirm('确定退出该群聊吗？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await leaveGroup(currentGroup.value.id)
  ElMessage.success('已退出群聊')
  groupDetailVisible.value = false
  await loadAll()
}

function genderText(g) {
  return g === 1 ? '男' : g === 2 ? '女' : '未知'
}
</script>

<style scoped>
.contacts {
  height: 100%;
  background: #fff;
  overflow-y: auto;
  padding: 16px;
}
.tabs {
  max-width: 720px;
}
.search-bar {
  margin-bottom: 12px;
}
.section {
  margin-top: 12px;
}
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.section-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}
.item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  border-radius: 8px;
  cursor: pointer;
}
.item:hover {
  background: #f5f7fa;
}
.item-info {
  flex: 1;
  min-width: 0;
}
.sub {
  font-size: 12px;
  color: #909399;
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
.profile-actions {
  width: 100%;
  display: flex;
  gap: 8px;
  margin-top: 12px;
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
</style>
