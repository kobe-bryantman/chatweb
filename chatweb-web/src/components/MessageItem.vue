<!--
  文件：chatweb-web/src/components/MessageItem.vue
  作用：单条消息的渲染组件，根据 msgType 渲染四种形态：
    text 文字气泡 / system 居中系统提示 / music 音乐卡片 / card 好友名片。
  ----------------------------------------------------------------------------
  安全要点：全部用 {{ }} 插值渲染，绝不用 v-html，从根本上防止 XSS（跨站脚本攻击）。
-->
<template>
  <!-- 系统消息：居中灰色小字 -->
  <div v-if="message.msgType === 'system'" class="system">
    {{ message.content }}
  </div>

  <!-- 普通消息（文字/音乐/名片）：头像 + 气泡 -->
  <div v-else class="row" :class="{ self: isSelf }">
    <!-- 头像：有图用图，没图显示昵称首字（兜底，不依赖默认图片） -->
    <el-avatar :size="40" :src="message.senderAvatar || undefined">
      {{ (message.senderNickname || '?').charAt(0) }}
    </el-avatar>

    <div class="bubble-wrap">
      <!-- 文字消息 -->
      <div v-if="message.msgType === 'text'" class="bubble">
        {{ message.content }}
      </div>

      <!-- 音乐消息 -->
      <div v-else-if="message.msgType === 'music'" class="card">
        <template v-if="message.music">
          <div class="card-icon">
            <el-icon :size="26"><Headset /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title ellipsis">{{ message.music.title }}</div>
            <div class="card-sub ellipsis">{{ message.music.artist }}</div>
          </div>
          <el-button type="success" circle text @click="$emit('play', message.music)">
            <el-icon><VideoPlay /></el-icon>
          </el-button>
          <el-button circle text title="保存到歌单" @click="$emit('save', message.music)">
            <el-icon><Plus /></el-icon>
          </el-button>
        </template>
        <template v-else>
          <div class="card-sub">该歌曲已被上传者删除</div>
        </template>
      </div>

      <!-- 好友名片消息 -->
      <div v-else-if="message.msgType === 'card'" class="card" @click="$emit('viewCard', message.cardUser)">
        <template v-if="message.cardUser">
          <el-avatar :size="44" :src="message.cardUser.avatar || undefined">
            {{ (message.cardUser.nickname || '?').charAt(0) }}
          </el-avatar>
          <div class="card-info">
            <div class="card-title ellipsis">{{ message.cardUser.nickname }}</div>
            <div class="card-sub">账号：{{ message.cardUser.account }}</div>
          </div>
          <el-button size="small" type="primary" @click.stop="$emit('addFriend', message.cardUser)">
            加好友
          </el-button>
        </template>
        <template v-else>
          <div class="card-sub">用户不存在</div>
        </template>
      </div>

      <div class="time">{{ formatTime(message.createdAt) }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  message: { type: Object, required: true },
  currentUserId: { type: Number, default: null }
})

defineEmits(['play', 'save', 'viewCard', 'addFriend'])

// 是否自己发的：用于气泡左右布局和颜色
const isSelf = computed(() => props.message.fromUserId === props.currentUserId)

// 时间显示规则：今天 HH:mm；昨天 昨天 HH:mm；更早 MM-DD HH:mm
function formatTime(val) {
  if (!val) return ''
  const d = new Date(String(val).replace(/-/g, '/'))   // 兼容 iOS 的日期解析
  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const target = new Date(d.getFullYear(), d.getMonth(), d.getDate())
  const hm = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
  const diffDays = Math.round((today - target) / 86400000)
  if (diffDays === 0) return hm
  if (diffDays === 1) return `昨天 ${hm}`
  return `${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${hm}`
}
</script>

<style scoped>
.system {
  text-align: center;
  color: #909399;
  font-size: 12px;
  margin: 12px 0;
}
.row {
  display: flex;
  margin: 12px 0;
  gap: 10px;
}
.row.self {
  flex-direction: row-reverse;
}
.bubble-wrap {
  max-width: 60%;
  display: flex;
  flex-direction: column;
}
.row.self .bubble-wrap {
  align-items: flex-end;
}
.bubble {
  background: #fff;
  padding: 10px 14px;
  border-radius: 8px;
  line-height: 1.5;
  word-break: break-word;
  font-size: 14px;
}
.row.self .bubble {
  background: #95ec69;
}
.card {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 10px 12px;
  cursor: pointer;
  min-width: 200px;
}
.card-icon {
  color: #409eff;
}
.card-info {
  flex: 1;
  min-width: 0;
}
.card-title {
  font-size: 14px;
  color: #303133;
}
.card-sub {
  font-size: 12px;
  color: #909399;
}
.time {
  font-size: 11px;
  color: #c0c4cc;
  margin-top: 4px;
}
</style>
