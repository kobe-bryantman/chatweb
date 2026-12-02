// 文件：chatweb-server/src/main/java/com/example/chat/controller/PlaylistController.java
// 作用：歌单接口（列表/新建/改名/删除/歌曲管理）。
package com.example.chat.controller;

import com.example.chat.common.Result;
import com.example.chat.dto.MoveSongDTO;
import com.example.chat.dto.PlaylistAddSongDTO;
import com.example.chat.dto.PlaylistNameDTO;
import com.example.chat.service.PlaylistService;
import com.example.chat.util.UserContext;
import com.example.chat.vo.PlaylistVO;
import com.example.chat.vo.SongVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    @Autowired
    private PlaylistService playlistService;

    /** 我的歌单列表 */
    @GetMapping
    public Result<List<PlaylistVO>> list() {
        return Result.ok(playlistService.list(UserContext.getUserId()));
    }

    /** 新建歌单 */
    @PostMapping
    public Result<PlaylistVO> create(@Valid @RequestBody PlaylistNameDTO dto) {
        return Result.ok(playlistService.create(UserContext.getUserId(), dto.getName()));
    }

    /** 重命名歌单 */
    @PutMapping("/{id}")
    public Result<Void> rename(@PathVariable Long id, @Valid @RequestBody PlaylistNameDTO dto) {
        playlistService.rename(UserContext.getUserId(), id, dto.getName());
        return Result.ok();
    }

    /** 删除歌单 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        playlistService.delete(UserContext.getUserId(), id);
        return Result.ok();
    }

    /** 歌单内歌曲列表（可传 keyword 过滤） */
    @GetMapping("/{id}/songs")
    public Result<List<SongVO>> songs(@PathVariable Long id,
                                      @RequestParam(required = false) String keyword) {
        return Result.ok(playlistService.listSongs(UserContext.getUserId(), id, keyword));
    }

    /** 往歌单添加歌曲（含复制/保存分享的歌） */
    @PostMapping("/{id}/songs")
    public Result<Void> addSong(@PathVariable Long id, @Valid @RequestBody PlaylistAddSongDTO dto) {
        playlistService.addSong(UserContext.getUserId(), id, dto.getSongId());
        return Result.ok();
    }

    /** 从歌单移除歌曲（只删关联） */
    @DeleteMapping("/{id}/songs/{songId}")
    public Result<Void> removeSong(@PathVariable Long id, @PathVariable Long songId) {
        playlistService.removeSong(UserContext.getUserId(), id, songId);
        return Result.ok();
    }

    /** 移动歌曲到另一个歌单 */
    @PutMapping("/{id}/songs/move")
    public Result<Void> moveSong(@PathVariable Long id, @Valid @RequestBody MoveSongDTO dto) {
        playlistService.moveSong(UserContext.getUserId(), id, dto);
        return Result.ok();
    }
}
