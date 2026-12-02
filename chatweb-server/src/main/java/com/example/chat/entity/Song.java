// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/entity/Song.java
// 作用：歌曲实体，对应表 t_song。一个音乐文件一行，可被多个歌单引用。
// ----------------------------------------------------------------------------
// 说明：isDeleted 是"逻辑删除"标记，加了 @TableLogic 后，MyBatis-Plus 的查询
//   会自动带上 is_deleted=0 条件，已删除的歌被自动过滤，其它用户看不到。
// ============================================================================
package com.example.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_song")
public class Song {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long uploaderId;   // 上传者用户ID

    private String title;      // 歌名

    private String artist;     // 歌手

    private String filePath;   // 文件相对路径，如 /uploads/music/xxx.mp3

    private Long fileSize;     // 文件大小（字节）

    @TableLogic   // 逻辑删除字段：删除时置 1，查询自动过滤
    private Integer isDeleted;

    private LocalDateTime createdAt;
}
