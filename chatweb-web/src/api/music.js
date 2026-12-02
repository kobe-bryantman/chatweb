// 文件：chatweb-web/src/api/music.js
// 作用：音乐相关接口封装。
import request from './request'

/** 上传音乐（multipart/form-data） */
export function uploadMusic(file, title, artist) {
  const fd = new FormData()
  fd.append('file', file)
  if (title) fd.append('title', title)
  if (artist) fd.append('artist', artist)
  return request.post('/music/upload', fd)
}

/** 彻底删除歌曲 */
export function deleteSong(id) {
  return request.delete(`/music/songs/${id}`)
}
