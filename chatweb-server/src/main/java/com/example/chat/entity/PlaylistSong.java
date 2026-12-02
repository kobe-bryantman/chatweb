// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/entity/PlaylistSong.java
// 作用：歌单-歌曲关联实体，对应表 t_playlist_song（多对多关系的中间表）。
// ----------------------------------------------------------------------------
// 说明：一个歌单有多首歌、一首歌可属于多个歌单，靠这张表把两边关联起来。
// ============================================================================
package com.example.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_playlist_song")
public class PlaylistSong {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long playlistId;   // 歌单ID

    private Long songId;       // 歌曲ID

    private Integer sort;      // 排序，越小越靠前

    private LocalDateTime createdAt;   // 加入歌单的时间
}
