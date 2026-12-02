// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/entity/Playlist.java
// 作用：歌单实体，对应表 t_playlist。每个用户可建多个歌单。
// ----------------------------------------------------------------------------
// 说明：每个用户注册时自动创建 1 个默认歌单"我的音乐"（isDefault=1，不可删不可改名）。
// ============================================================================
package com.example.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_playlist")
public class Playlist {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;       // 歌单属于哪个用户

    private String name;       // 歌单名

    private Integer isDefault; // 1=默认歌单

    private LocalDateTime createdAt;
}
