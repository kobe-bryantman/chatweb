// 文件：chatweb-server/src/main/java/com/example/chat/vo/SongVO.java
// 作用：歌单内歌曲列表项。
//   isMine = 这首歌是不是当前登录用户上传的（决定是否显示"彻底删除"按钮）。
package com.example.chat.vo;

import lombok.Data;

@Data
public class SongVO {

    private Long id;
    private String title;
    private String artist;
    private String filePath;      // 播放路径
    private Long fileSize;        // 字节
    private Long uploaderId;      // 上传者ID
    private Boolean isMine;       // 是否我上传的
}
