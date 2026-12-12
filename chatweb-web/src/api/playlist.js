// 文件：chatweb-web/src/api/playlist.js
// 作用：歌单相关接口封装。
import request from './request'

/** 我的歌单列表 */
export function listPlaylists() {
  return request.get('/playlists')
}

/** 新建歌单 */
export function createPlaylist(name) {
  return request.post('/playlists', { name })
}

/** 重命名歌单 */
export function renamePlaylist(id, name) {
  return request.put(`/playlists/${id}`, { name })
}

/** 删除歌单 */
export function deletePlaylist(id) {
  return request.delete(`/playlists/${id}`)
}

/** 歌单内歌曲列表 */
export function listPlaylistSongs(id, keyword) {
  return request.get(`/playlists/${id}/songs`, { params: { keyword } })
}

/** 往歌单添加歌曲 */
export function addSongToPlaylist(id, songId) {
  return request.post(`/playlists/${id}/songs`, { songId })
}

/** 从歌单移除歌曲 */
export function removeSongFromPlaylist(id, songId) {
  return request.delete(`/playlists/${id}/songs/${songId}`)
}

/** 移动歌曲到另一个歌单 */
export function moveSong(playlistId, songId, targetPlaylistId) {
  return request.put(`/playlists/${playlistId}/songs/move`, { songId, targetPlaylistId })
}
