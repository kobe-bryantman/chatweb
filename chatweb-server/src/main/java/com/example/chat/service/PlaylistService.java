// 文件：chatweb-server/src/main/java/com/example/chat/service/PlaylistService.java
// 作用：歌单相关业务接口。
package com.example.chat.service;

import com.example.chat.dto.MoveSongDTO;
import com.example.chat.vo.PlaylistVO;
import com.example.chat.vo.SongVO;

import java.util.List;

public interface PlaylistService {

    /** 我的歌单列表 */
    List<PlaylistVO> list(Long userId);

    /** 新建歌单 */
    PlaylistVO create(Long userId, String name);

    /** 重命名歌单 */
    void rename(Long userId, Long id, String name);

    /** 删除歌单 */
    void delete(Long userId, Long id);

    /** 歌单内歌曲列表 */
    List<SongVO> listSongs(Long userId, Long playlistId, String keyword);

    /** 往歌单添加歌曲（含复制/保存分享的歌） */
    void addSong(Long userId, Long playlistId, Long songId);

    /** 从歌单移除歌曲（只删关联，不删歌） */
    void removeSong(Long userId, Long playlistId, Long songId);

    /** 把歌曲移动到另一个歌单 */
    void moveSong(Long userId, Long playlistId, MoveSongDTO dto);
}
