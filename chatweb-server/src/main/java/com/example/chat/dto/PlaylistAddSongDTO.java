// 文件：chatweb-server/src/main/java/com/example/chat/dto/PlaylistAddSongDTO.java
// 作用：往歌单添加歌曲（含复制/保存分享的歌）的入参对象。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PlaylistAddSongDTO {

    @NotNull(message = "请指定歌曲")
    private Long songId;
}
