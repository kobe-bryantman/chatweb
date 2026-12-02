// 文件：chatweb-server/src/main/java/com/example/chat/vo/MessageVO.java
// 作用：返回给前端的"完整消息"对象，包含发送者信息和内嵌的音乐/名片数据。
// ----------------------------------------------------------------------------
// 说明：数据库中消息只存了 fromUserId、musicId 等"ID"，但前端要直接显示昵称、头像、
//   歌名、名片昵称。所以返回前要把 ID 关联成具体对象：sender、music、cardUser。
//   这就是"组装 VO"的过程——把多张表的数据拼成一个前端好用的结构。
package com.example.chat.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageVO {

    private Long id;
    private Integer chatType;      // 1私聊 2群聊
    private Long fromUserId;
    private Long toUserId;
    private Long groupId;
    private String msgType;        // text/system/music/card
    private String content;
    private Long musicId;
    private Long cardUserId;
    private LocalDateTime createdAt;

    private String senderNickname; // 发送者昵称
    private String senderAvatar;   // 发送者头像

    private MusicVO music;         // 音乐消息时才有值
    private CardUserVO cardUser;   // 名片消息时才有值
}
