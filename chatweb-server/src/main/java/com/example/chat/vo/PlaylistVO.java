// 文件：chatweb-server/src/main/java/com/example/chat/vo/PlaylistVO.java
// 作用：歌单列表项（带歌曲数量）。
package com.example.chat.vo;

import lombok.Data;

@Data
public class PlaylistVO {

    private Long id;
    private String name;
    private Integer isDefault;    // 1=默认歌单
    private Integer songCount;    // 歌单内歌曲数
}
