// 文件：chatweb-server/src/main/java/com/example/chat/vo/MusicVO.java
// 作用：消息里内嵌的"音乐卡片"数据（歌名/歌手/播放路径）。
package com.example.chat.vo;

import lombok.Data;

@Data
public class MusicVO {

    private Long id;
    private String title;
    private String artist;
    private String filePath;   // 播放路径
}
