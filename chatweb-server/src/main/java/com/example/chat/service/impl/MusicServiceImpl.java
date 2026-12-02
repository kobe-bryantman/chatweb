// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/service/impl/MusicServiceImpl.java
// 作用：音乐文件业务实现（上传、彻底删除）。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   上传的数据流：
//     前端 el-upload 选中 mp3 -> 以 multipart/form-data 发给后端
//     -> Spring 封装成 MultipartFile -> FileUtil.saveFile 保存到磁盘 uploads/music/
//     -> 返回相对路径 /uploads/music/xxx.mp3 -> 存进 t_song.file_path
//     -> 同时在 t_playlist_song 里把这首歌关联到默认歌单"我的音乐"。
//
//   逻辑删除：
//     彻底删除歌曲时，不真正删文件、也不物理删记录，只把 is_deleted 置 1。
//     由于 Song.isDeleted 加了 @TableLogic，此后所有查询自动过滤掉它，
//     其它用户自然看不到、也播放不了，而聊天记录里的历史消息不受影响。
// ============================================================================
package com.example.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.chat.common.BusinessException;
import com.example.chat.common.ResultCode;
import com.example.chat.entity.Playlist;
import com.example.chat.entity.PlaylistSong;
import com.example.chat.entity.Song;
import com.example.chat.mapper.PlaylistMapper;
import com.example.chat.mapper.PlaylistSongMapper;
import com.example.chat.mapper.SongMapper;
import com.example.chat.service.MusicService;
import com.example.chat.util.FileUtil;
import com.example.chat.vo.SongVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Service
public class MusicServiceImpl implements MusicService {

    @Autowired
    private SongMapper songMapper;
    @Autowired
    private PlaylistMapper playlistMapper;
    @Autowired
    private PlaylistSongMapper playlistSongMapper;
    @Autowired
    private FileUtil fileUtil;

    /** 上传音乐：保存文件 + 存歌曲记录 + 自动加入默认歌单。 */
    @Override
    @Transactional
    public SongVO upload(Long userId, MultipartFile file, String title, String artist) {
        // 1) 保存文件到磁盘 uploads/music/，返回相对 URL
        Set<String> allowed = new HashSet<>(Arrays.asList("mp3", "wav", "flac", "ogg", "m4a", "aac"));
        String filePath = fileUtil.saveFile(file, "music", allowed, 20 * 1024 * 1024);

        // 2) 歌名：没填就用原始文件名（去扩展名）
        String songTitle = (title == null || title.trim().isEmpty())
                ? stripExt(file.getOriginalFilename())
                : title.trim();

        // 3) 存歌曲记录
        Song song = new Song();
        song.setUploaderId(userId);
        song.setTitle(songTitle);
        song.setArtist(artist == null || artist.trim().isEmpty() ? "未知歌手" : artist.trim());
        song.setFilePath(filePath);
        song.setFileSize(file.getSize());
        songMapper.insert(song);   // insert 后 song.id 自动回填

        // 4) 自动加入默认歌单"我的音乐"
        Playlist defaultPlaylist = findDefaultPlaylist(userId);
        PlaylistSong ps = new PlaylistSong();
        ps.setPlaylistId(defaultPlaylist.getId());
        ps.setSongId(song.getId());
        ps.setSort(0);
        playlistSongMapper.insert(ps);

        return toSongVO(song, userId);
    }

    /** 彻底删除自己上传的歌曲（逻辑删除） */
    @Override
    public void deleteSong(Long userId, Long songId) {
        Song song = songMapper.selectById(songId);
        if (song == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已被删除");
        }
        // 只有上传者本人能删除
        if (!song.getUploaderId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能删除自己上传的歌曲");
        }
        // @TableLogic 使 deleteById 变成 update is_deleted=1，而非物理删除
        songMapper.deleteById(songId);
    }

    // ---------- 私有工具方法 ----------

    /** 查找默认歌单（注册时已创建，一定存在） */
    private Playlist findDefaultPlaylist(Long userId) {
        Playlist p = playlistMapper.selectOne(
                new LambdaQueryWrapper<Playlist>()
                        .eq(Playlist::getUserId, userId)
                        .eq(Playlist::getIsDefault, 1));
        if (p == null) {
            throw new BusinessException("默认歌单不存在");
        }
        return p;
    }

    /** 从原始文件名去掉路径和扩展名，作为默认歌名 */
    private String stripExt(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "未命名歌曲";
        }
        int slash = Math.max(filename.lastIndexOf('/'), filename.lastIndexOf('\\'));
        String base = slash >= 0 ? filename.substring(slash + 1) : filename;
        int dot = base.lastIndexOf('.');
        return dot > 0 ? base.substring(0, dot) : base;
    }

    private SongVO toSongVO(Song song, Long currentUserId) {
        SongVO vo = new SongVO();
        vo.setId(song.getId());
        vo.setTitle(song.getTitle());
        vo.setArtist(song.getArtist());
        vo.setFilePath(song.getFilePath());
        vo.setFileSize(song.getFileSize());
        vo.setUploaderId(song.getUploaderId());
        vo.setIsMine(song.getUploaderId().equals(currentUserId));
        return vo;
    }
}
