<!--
  文件：chatweb-web/src/components/PlayerBar.vue
  作用：全局播放器，固定在 MainLayout 底部，切页面不断播。
  ----------------------------------------------------------------------------
  技术栈说明（通俗版）：
    播放音乐用的是浏览器原生 <audio> 标签，给它一个 src（音乐文件的 URL）就能播放。
    src 是后端存的相对路径 /uploads/music/xxx.mp3，经 Vite 代理转发到后端 8080 取文件。

    全局共享：播放队列、当前歌曲、播放状态都存在 player store（Pinia）里，
    所以聊天页点"播放"和音乐页点"播放"都能驱动这同一个播放器。
-->
<template>
  <div class="player-bar">
    <!-- 隐藏的音频标签：真正出声的是它 -->
    <audio
      ref="audioRef"
      :src="player.current ? player.current.filePath : ''"
      @timeupdate="onTimeupdate"
      @loadedmetadata="onLoaded"
      @ended="onEnded"
    ></audio>

    <!-- 左：歌名/歌手 -->
    <div class="info">
      <div class="cover">
        <el-icon :size="22"><Headset /></el-icon>
      </div>
      <div class="meta">
        <div class="title ellipsis">{{ player.current ? player.current.title : '未在播放' }}</div>
        <div class="artist ellipsis">{{ player.current ? player.current.artist : '选择一首歌开始播放' }}</div>
      </div>
    </div>

    <!-- 中：控制按钮 + 进度条 -->
    <div class="controls">
      <div class="buttons">
        <el-button :disabled="!player.hasPrev" circle text @click="player.prev()">
          <el-icon><ArrowLeftBold /></el-icon>
        </el-button>
        <el-button type="success" circle @click="toggle">
          <el-icon :size="22"><component :is="player.playing ? 'VideoPause' : 'VideoPlay'" /></el-icon>
        </el-button>
        <el-button :disabled="!player.hasNext" circle text @click="player.next()">
          <el-icon><ArrowRightBold /></el-icon>
        </el-button>
      </div>
      <div class="progress">
        <span class="time">{{ formatTime(currentTime) }}</span>
        <el-slider
          v-model="currentTime"
          :max="duration || 1"
          :show-tooltip="false"
          size="small"
          @change="onSeek"
        />
        <span class="time">{{ formatTime(duration) }}</span>
      </div>
    </div>

    <!-- 右：音量 + 播放列表 -->
    <div class="right">
      <div class="volume">
        <el-icon><Microphone /></el-icon>
        <el-slider v-model="volume" :max="1" :step="0.01" size="small" @input="onVolume" />
      </div>
      <el-button circle text @click="drawerVisible = true">
        <el-icon><Tickets /></el-icon>
      </el-button>
    </div>

    <!-- 播放列表抽屉 -->
    <el-drawer v-model="drawerVisible" title="播放列表" size="320px">
      <div class="playlist">
        <div
          v-for="(song, i) in player.queue"
          :key="song.id"
          class="playlist-item"
          :class="{ active: i === player.currentIndex }"
          @click="player.playSong(song)"
        >
          <span class="ellipsis">{{ song.title }}</span>
          <span class="artist ellipsis">{{ song.artist }}</span>
        </div>
        <el-empty v-if="player.queue.length === 0" description="播放列表为空" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { usePlayerStore } from '../stores/player'

const player = usePlayerStore()
const audioRef = ref(null)
const currentTime = ref(0)
const duration = ref(0)
const volume = ref(0.8)
const drawerVisible = ref(false)

// 当前歌曲变化时：加载并播放新歌曲
watch(
  () => player.current,
  (song) => {
    if (song && audioRef.value) {
      audioRef.value.load()
      audioRef.value.play().catch(() => {})
    }
  }
)

// 播放/暂停切换
function toggle() {
  if (!player.current) return
  if (player.playing) {
    audioRef.value.pause()
    player.setPlaying(false)
  } else {
    audioRef.value.play().catch(() => {})
    player.setPlaying(true)
  }
}

// 音频时间更新：刷新进度
function onTimeupdate() {
  if (audioRef.value) {
    currentTime.value = audioRef.value.currentTime
  }
}

// 元数据加载完成：拿到音频总时长（不引 ffmpeg，直接用浏览器给的 duration）
function onLoaded() {
  if (audioRef.value) {
    duration.value = audioRef.value.duration || 0
  }
}

// 播放结束：自动切下一首（列表循环由 store 的 next 处理）
function onEnded() {
  player.next()
}

// 拖动进度条：跳到指定时间
function onSeek(val) {
  if (audioRef.value) {
    audioRef.value.currentTime = val
  }
}

// 调整音量
function onVolume(val) {
  if (audioRef.value) {
    audioRef.value.volume = val
  }
}

// 秒 -> mm:ss
function formatTime(sec) {
  if (!sec || isNaN(sec)) return '00:00'
  const m = Math.floor(sec / 60)
  const s = Math.floor(sec % 60)
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

onMounted(() => {
  if (audioRef.value) {
    audioRef.value.volume = volume.value
  }
})
</script>

<style scoped>
.player-bar {
  height: 64px;
  border-top: 1px solid #ebeef5;
  background: #fff;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 20px;
}
.info {
  width: 220px;
  display: flex;
  align-items: center;
  gap: 10px;
}
.cover {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: #ecf5ff;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409eff;
}
.meta .title {
  font-size: 14px;
  color: #303133;
  max-width: 150px;
}
.meta .artist {
  font-size: 12px;
  color: #909399;
  max-width: 150px;
}
.controls {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16px;
}
.buttons {
  display: flex;
  align-items: center;
  gap: 8px;
}
.progress {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
}
.time {
  font-size: 12px;
  color: #909399;
  width: 40px;
  text-align: center;
}
.right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.volume {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 140px;
  color: #909399;
}
.playlist-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-radius: 6px;
  cursor: pointer;
}
.playlist-item:hover {
  background: #f5f7fa;
}
.playlist-item.active {
  color: #409eff;
  background: #ecf5ff;
}
.playlist-item .artist {
  font-size: 12px;
  color: #909399;
}
</style>
