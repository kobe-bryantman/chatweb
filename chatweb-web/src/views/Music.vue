<!--
  文件：chatweb-web/src/views/Music.vue
  作用：音乐页面：左侧歌单列表 + 右侧歌曲列表，支持上传、播放、删除、移动、复制。
  ----------------------------------------------------------------------------
  技术栈说明（通俗版）：
    上传音乐用 el-upload 选择文件，再通过 uploadMusic 接口以 FormData 发给后端；
    后端保存文件到磁盘并把路径存库，返回歌曲对象，前端刷新歌单即可看到。
-->
<template>
  <div class="music-page">
    <!-- 左：歌单列表 -->
    <div class="playlists">
      <div class="side-header">
        <span>我的歌单</span>
        <el-button size="small" text type="primary" @click="openCreatePlaylist">新建歌单</el-button>
      </div>
      <div
        v-for="p in playlists"
        :key="p.id"
        class="playlist-item"
        :class="{ active: selectedPlaylistId === p.id }"
        @click="selectPlaylist(p)"
      >
        <div class="pl-name ellipsis">{{ p.name }}</div>
        <div class="pl-count">{{ p.songCount }} 首</div>
        <div class="pl-actions" @click.stop>
          <el-button v-if="p.isDefault !== 1" text size="small" @click="openRename(p)">改名</el-button>
          <el-button v-if="p.isDefault !== 1" text size="small" type="danger" @click="removePlaylist(p)">删除</el-button>
        </div>
      </div>
    </div>

    <!-- 右：歌曲列表 -->
    <div class="songs">
      <div class="song-header">
        <el-button type="primary" @click="openUpload">上传音乐</el-button>
        <el-input v-model="keyword" placeholder="搜索当前歌单" clearable style="width:200px" @input="loadSongs" />
      </div>

      <el-table :data="songs" style="width:100%">
        <el-table-column label="歌名" min-width="180">
          <template #default="{ row }">
            <span class="ellipsis" style="display:inline-block;max-width:170px">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="artist" label="歌手" min-width="120" />
        <el-table-column label="大小" width="100">
          <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="play(row)">播放</el-button>
            <el-button size="small" @click="openCopy(row)">加入歌单</el-button>
            <el-button size="small" @click="openMove(row)">移动</el-button>
            <el-button size="small" @click="removeFromPlaylist(row)">移除</el-button>
            <el-button v-if="row.isMine" size="small" type="danger" @click="deleteSongForever(row)">彻底删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="歌单里还没有歌曲" />
        </template>
      </el-table>
    </div>

    <!-- 上传音乐弹窗 -->
    <el-dialog v-model="uploadVisible" title="上传音乐" width="420px">
      <el-form label-width="60px">
        <el-form-item label="文件">
          <el-upload :auto-upload="false" :limit="1" accept=".mp3,.wav,.flac,.ogg,.m4a,.aac" :on-change="onFileChange" :on-remove="() => (uploadForm.file = null)">
            <el-button>选择文件</el-button>
            <template #tip><div class="tip">支持 mp3/wav/flac/ogg/m4a/aac，最大 20MB</div></template>
          </el-upload>
        </el-form-item>
        <el-form-item label="歌名">
          <el-input v-model="uploadForm.title" placeholder="默认取文件名" />
        </el-form-item>
        <el-form-item label="歌手">
          <el-input v-model="uploadForm.artist" placeholder="默认未知歌手" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="doUpload">上传</el-button>
      </template>
    </el-dialog>

    <!-- 新建/改名歌单弹窗 -->
    <el-dialog v-model="playlistDialogVisible" :title="renameTarget ? '重命名歌单' : '新建歌单'" width="360px">
      <el-input v-model="playlistName" maxlength="20" placeholder="歌单名称（1-20字）" @keyup.enter="submitPlaylist" />
      <template #footer>
        <el-button @click="playlistDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPlaylist">确定</el-button>
      </template>
    </el-dialog>

    <!-- 加入/移动歌单弹窗 -->
    <el-dialog v-model="targetDialogVisible" :title="moveTarget ? '移动到歌单' : '加入歌单'" width="360px">
      <div v-for="p in playlists" :key="p.id" class="pick-item" @click="submitTarget(p)">
        {{ p.name }}
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { usePlayerStore } from '../stores/player'
import {
  listPlaylists, createPlaylist, renamePlaylist, deletePlaylist,
  listPlaylistSongs, addSongToPlaylist, removeSongFromPlaylist, moveSong
} from '../api/playlist'
import { uploadMusic, deleteSong } from '../api/music'

const playerStore = usePlayerStore()

const playlists = ref([])
const selectedPlaylistId = ref(null)
const songs = ref([])
const keyword = ref('')

const uploadVisible = ref(false)
const uploading = ref(false)
const uploadForm = ref({ file: null, title: '', artist: '' })

const playlistDialogVisible = ref(false)
const renameTarget = ref(null)
const playlistName = ref('')

const targetDialogVisible = ref(false)
const copyTarget = ref(null)
const moveTarget = ref(null)

onMounted(async () => {
  playlists.value = await listPlaylists()
  if (playlists.value.length > 0) {
    await selectPlaylist(playlists.value[0])
  }
})

async function selectPlaylist(p) {
  selectedPlaylistId.value = p.id
  await loadSongs()
}

async function loadSongs() {
  if (!selectedPlaylistId.value) return
  songs.value = await listPlaylistSongs(selectedPlaylistId.value, keyword.value || undefined)
}

// 播放：把当前歌单设为播放队列，从这首歌开始
function play(row) {
  playerStore.setQueue(songs.value, row.id)
  playerStore.setPlaying(true)
}

// 打开上传弹窗并重置表单
function openUpload() {
  uploadVisible.value = true
  uploadForm.value = { file: null, title: '', artist: '' }
}

function onFileChange(file) {
  const raw = file.raw
  if (raw.size > 20 * 1024 * 1024) {
    ElMessage.warning('文件不能超过 20MB')
    return
  }
  uploadForm.value.file = raw
  // 默认歌名取文件名（去扩展名）
  const name = raw.name.replace(/\.[^.]+$/, '')
  uploadForm.value.title = name
}

async function doUpload() {
  if (!uploadForm.value.file) {
    ElMessage.warning('请选择文件')
    return
  }
  uploading.value = true
  try {
    await uploadMusic(uploadForm.value.file, uploadForm.value.title, uploadForm.value.artist)
    ElMessage.success('上传成功')
    uploadVisible.value = false
    uploadForm.value = { file: null, title: '', artist: '' }
    playlists.value = await listPlaylists()
    await loadSongs()
  } finally {
    uploading.value = false
  }
}

function openCreatePlaylist() {
  renameTarget.value = null
  playlistName.value = ''
  playlistDialogVisible.value = true
}

function openRename(p) {
  renameTarget.value = p
  playlistName.value = p.name
  playlistDialogVisible.value = true
}

async function submitPlaylist() {
  const name = playlistName.value.trim()
  if (!name) {
    ElMessage.warning('请输入歌单名称')
    return
  }
  try {
    if (renameTarget.value) {
      await renamePlaylist(renameTarget.value.id, name)
    } else {
      await createPlaylist(name)
    }
    ElMessage.success('操作成功')
    playlistDialogVisible.value = false
    playlists.value = await listPlaylists()
  } catch (e) {}
}

async function removePlaylist(p) {
  try {
    await ElMessageBox.confirm(`确定删除歌单《${p.name}》吗？歌单内歌曲不会删除。`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deletePlaylist(p.id)
  ElMessage.success('已删除')
  playlists.value = await listPlaylists()
  if (selectedPlaylistId.value === p.id) {
    selectedPlaylistId.value = playlists.value.length > 0 ? playlists.value[0].id : null
    await loadSongs()
  }
}

function openCopy(row) {
  copyTarget.value = row
  moveTarget.value = null
  targetDialogVisible.value = true
}

function openMove(row) {
  moveTarget.value = row
  copyTarget.value = null
  targetDialogVisible.value = true
}

async function submitTarget(p) {
  if (p.id === selectedPlaylistId.value) {
    ElMessage.warning('目标歌单不能与当前歌单相同')
    return
  }
  try {
    if (copyTarget.value) {
      await addSongToPlaylist(p.id, copyTarget.value.id)
      ElMessage.success(`已加入《${p.name}》`)
    } else if (moveTarget.value) {
      await moveSong(selectedPlaylistId.value, moveTarget.value.id, p.id)
      ElMessage.success(`已移动到《${p.name}》`)
      await loadSongs()
    }
    targetDialogVisible.value = false
  } catch (e) {}
}

async function removeFromPlaylist(row) {
  try {
    await ElMessageBox.confirm(`确定从歌单移除《${row.title}》吗？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await removeSongFromPlaylist(selectedPlaylistId.value, row.id)
  ElMessage.success('已移除')
  await loadSongs()
}

async function deleteSongForever(row) {
  try {
    await ElMessageBox.confirm(`确定彻底删除《${row.title}》吗？其他用户也将无法播放。`, '警告', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteSong(row.id)
  ElMessage.success('已删除')
  playlists.value = await listPlaylists()
  await loadSongs()
}

function formatSize(bytes) {
  if (!bytes) return '0 B'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1024 / 1024).toFixed(1) + ' MB'
}
</script>

<style scoped>
.music-page {
  display: flex;
  height: 100%;
}
.playlists {
  width: 240px;
  background: #fff;
  border-right: 1px solid #ebeef5;
  overflow-y: auto;
  padding: 12px;
}
.side-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: bold;
  margin-bottom: 8px;
}
.playlist-item {
  padding: 10px;
  border-radius: 8px;
  cursor: pointer;
}
.playlist-item:hover {
  background: #f5f7fa;
}
.playlist-item.active {
  background: #ecf5ff;
}
.pl-name {
  font-size: 15px;
}
.pl-count {
  font-size: 12px;
  color: #909399;
}
.pl-actions {
  margin-top: 4px;
}
.songs {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
}
.song-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.tip {
  font-size: 12px;
  color: #909399;
}
.pick-item {
  padding: 10px;
  border-radius: 6px;
  cursor: pointer;
}
.pick-item:hover {
  background: #f5f7fa;
}
</style>
