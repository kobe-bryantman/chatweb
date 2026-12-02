// 文件：chatweb-server/src/main/java/com/example/chat/dto/MoveSongDTO.java
// 作用：把歌曲从当前歌单移动到另一个歌单的入参对象。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MoveSongDTO {

    @NotNull(message = "请指定歌曲")
    private Long songId;

    @NotNull(message = "请指定目标歌单")
    private Long targetPlaylistId;
}
