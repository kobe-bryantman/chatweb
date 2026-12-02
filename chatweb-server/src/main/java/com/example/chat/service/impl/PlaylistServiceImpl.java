// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/service/impl/PlaylistServiceImpl.java
// 作用：歌单业务实现。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   歌单和歌曲是"多对多"关系：一个歌单多首歌、一首歌可被多个歌单引用。
//   中间表 t_playlist_song 只存两个外键 (playlist_id, song_id) 把两边连起来。
//   所以"复制歌曲到另一个歌单"其实就是往中间表多插一行；"从歌单移除"就是删一行；
//   "移动"就是先删一行再加一行。歌曲文件本身不动。
//
//   越权校验（安全要点）：任何对歌单的操作，先确认这个歌单 belongs 当前用户，
//   否则 A 用户就能改 B 用户的歌单了。
// ============================================================================
package com.example.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.chat.common.BusinessException;
import com.example.chat.common.ResultCode;
import com.example.chat.dto.MoveSongDTO;
import com.example.chat.entity.Playlist;
import com.example.chat.entity.PlaylistSong;
import com.example.chat.entity.Song;
import com.example.chat.mapper.PlaylistMapper;
import com.example.chat.mapper.PlaylistSongMapper;
import com.example.chat.mapper.SongMapper;
import com.example.chat.service.PlaylistService;
import com.example.chat.vo.PlaylistVO;
import com.example.chat.vo.SongVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlaylistServiceImpl implements PlaylistService {

    @Autowired
    private PlaylistMapper playlistMapper;
    @Autowired
    private PlaylistSongMapper playlistSongMapper;
    @Autowired
    private SongMapper songMapper;

    /** 我的歌单列表（含歌曲数） */
    @Override
    public List<PlaylistVO> list(Long userId) {
        List<Playlist> playlists = playlistMapper.selectList(
                new LambdaQueryWrapper<Playlist>()
                        .eq(Playlist::getUserId, userId)
                        .orderByAsc(Playlist::getIsDefault)   // 默认歌单排最前
                        .orderByDesc(Playlist::getCreatedAt));
        List<PlaylistVO> result = new ArrayList<>();
        for (Playlist p : playlists) {
            result.add(toPlaylistVO(p));
        }
        return result;
    }

    /** 新建歌单 */
    @Override
    public PlaylistVO create(Long userId, String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty() || n.length() > 20) {
            throw new BusinessException("歌单名称长度需在1-20字之间");
        }
        // 同用户歌单名不能重复
        Long count = playlistMapper.selectCount(
                new LambdaQueryWrapper<Playlist>()
                        .eq(Playlist::getUserId, userId)
                        .eq(Playlist::getName, n));
        if (count != null && count > 0) {
            throw new BusinessException("歌单名称已存在");
        }
        Playlist p = new Playlist();
        p.setUserId(userId);
        p.setName(n);
        p.setIsDefault(0);
        playlistMapper.insert(p);
        return toPlaylistVO(p);
    }

    /** 重命名歌单（默认歌单不可改名） */
    @Override
    public void rename(Long userId, Long id, String name) {
        Playlist p = requireOwnPlaylist(userId, id);
        if (p.getIsDefault() != null && p.getIsDefault() == 1) {
            throw new BusinessException("默认歌单不可改名");
        }
        String n = name == null ? "" : name.trim();
        if (n.isEmpty() || n.length() > 20) {
            throw new BusinessException("歌单名称长度需在1-20字之间");
        }
        Long count = playlistMapper.selectCount(
                new LambdaQueryWrapper<Playlist>()
                        .eq(Playlist::getUserId, userId)
                        .eq(Playlist::getName, n)
                        .ne(Playlist::getId, id));
        if (count != null && count > 0) {
            throw new BusinessException("歌单名称已存在");
        }
        p.setName(n);
        playlistMapper.updateById(p);
    }

    /** 删除歌单（默认歌单不可删，先删关联再删歌单） */
    @Override
    @Transactional
    public void delete(Long userId, Long id) {
        Playlist p = requireOwnPlaylist(userId, id);
        if (p.getIsDefault() != null && p.getIsDefault() == 1) {
            throw new BusinessException("默认歌单不可删除");
        }
        // 先删关联，再删歌单
        playlistSongMapper.delete(
                new LambdaQueryWrapper<PlaylistSong>().eq(PlaylistSong::getPlaylistId, id));
        playlistMapper.deleteById(id);
    }

    /** 歌单内歌曲列表 */
    @Override
    public List<SongVO> listSongs(Long userId, Long playlistId, String keyword) {
        requireOwnPlaylist(userId, playlistId);
        List<PlaylistSong> relations = playlistSongMapper.selectList(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .orderByAsc(PlaylistSong::getSort)
                        .orderByAsc(PlaylistSong::getCreatedAt));
        List<SongVO> result = new ArrayList<>();
        for (PlaylistSong ps : relations) {
            Song song = songMapper.selectById(ps.getSongId());   // 已删除的歌会返回 null
            if (song == null) {
                continue;
            }
            // 关键词过滤：按歌名或歌手模糊匹配
            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = keyword.trim();
                if (!song.getTitle().contains(kw) && !song.getArtist().contains(kw)) {
                    continue;
                }
            }
            result.add(toSongVO(song, userId));
        }
        return result;
    }

    /** 往歌单添加歌曲（含复制/保存分享的歌） */
    @Override
    public void addSong(Long userId, Long playlistId, Long songId) {
        requireOwnPlaylist(userId, playlistId);
        Song song = songMapper.selectById(songId);
        if (song == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已被删除");
        }
        // 同一歌单不能重复加同一首歌
        Long count = playlistSongMapper.selectCount(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .eq(PlaylistSong::getSongId, songId));
        if (count != null && count > 0) {
            throw new BusinessException("该歌曲已在此歌单");
        }
        PlaylistSong ps = new PlaylistSong();
        ps.setPlaylistId(playlistId);
        ps.setSongId(songId);
        ps.setSort(0);
        playlistSongMapper.insert(ps);
    }

    /** 从歌单移除歌曲（只删关联，不删歌） */
    @Override
    public void removeSong(Long userId, Long playlistId, Long songId) {
        requireOwnPlaylist(userId, playlistId);
        playlistSongMapper.delete(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .eq(PlaylistSong::getSongId, songId));
    }

    /** 移动歌曲到另一个歌单 = 先校验、再删原关联 + 加目标关联 */
    @Override
    @Transactional
    public void moveSong(Long userId, Long playlistId, MoveSongDTO dto) {
        requireOwnPlaylist(userId, playlistId);
        requireOwnPlaylist(userId, dto.getTargetPlaylistId());
        if (playlistId.equals(dto.getTargetPlaylistId())) {
            throw new BusinessException("目标歌单不能与当前歌单相同");
        }
        // 原歌单必须真有这首歌
        Long inSource = playlistSongMapper.selectCount(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .eq(PlaylistSong::getSongId, dto.getSongId()));
        if (inSource == null || inSource == 0) {
            throw new BusinessException("当前歌单中没有这首歌");
        }
        // 目标歌单不能已存在这首歌（先校验，避免删了原歌单又加不进去）
        Long inTarget = playlistSongMapper.selectCount(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, dto.getTargetPlaylistId())
                        .eq(PlaylistSong::getSongId, dto.getSongId()));
        if (inTarget != null && inTarget > 0) {
            throw new BusinessException("目标歌单已存在该歌曲");
        }
        // 删原关联
        playlistSongMapper.delete(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .eq(PlaylistSong::getSongId, dto.getSongId()));
        // 加目标关联
        PlaylistSong ps = new PlaylistSong();
        ps.setPlaylistId(dto.getTargetPlaylistId());
        ps.setSongId(dto.getSongId());
        ps.setSort(0);
        playlistSongMapper.insert(ps);
    }

    // ---------- 私有工具方法 ----------

    /** 校验歌单存在且属于当前用户 */
    private Playlist requireOwnPlaylist(Long userId, Long playlistId) {
        Playlist p = playlistMapper.selectById(playlistId);
        if (p == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌单不存在");
        }
        if (!p.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作该歌单");
        }
        return p;
    }

    private PlaylistVO toPlaylistVO(Playlist p) {
        Long count = playlistSongMapper.selectCount(
                new LambdaQueryWrapper<PlaylistSong>().eq(PlaylistSong::getPlaylistId, p.getId()));
        PlaylistVO vo = new PlaylistVO();
        vo.setId(p.getId());
        vo.setName(p.getName());
        vo.setIsDefault(p.getIsDefault());
        vo.setSongCount(count == null ? 0 : count.intValue());
        return vo;
    }

    private SongVO toSongVO(Song song, Long currentUserId) {
        SongVO vo = new SongVO();
        vo.setId(song.getId());
        vo.setTitle(song.getTitle());
        vo.setArtist(song.getArtist());
        vo.setFilePath(song.getFilePath());
        vo.setFileSize(song.getFileSize());
        vo.setUploaderId(song.getUploaderId());
        vo.setIsMine(song.getUploaderId().equals(currentUserId));   // 是否我上传的
        return vo;
    }
}
