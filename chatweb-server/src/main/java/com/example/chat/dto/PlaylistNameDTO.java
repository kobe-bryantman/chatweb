// 文件：chatweb-server/src/main/java/com/example/chat/dto/PlaylistNameDTO.java
// 作用：新建/重命名歌单共用的入参对象（都只需要一个名字）。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class PlaylistNameDTO {

    @NotBlank(message = "歌单名称不能为空")
    @Size(min = 1, max = 20, message = "歌单名称长度需在1-20字之间")
    private String name;
}
