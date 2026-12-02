// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/entity/Message.java
// 作用：消息实体，对应表 t_message。私聊和群聊共用一张表。
// ----------------------------------------------------------------------------
// 说明：
//   chatType=1 私聊（toUserId 有效）；chatType=2 群聊（groupId 有效）。
//   msgType：text 文字 / system 系统提示 / music 音乐 / card 好友名片。
//   音乐消息看 musicId，名片消息看 cardUserId，其余类型的这两个字段为 null。
// ============================================================================
package com.example.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_message")
public class Message {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer chatType;      // 1私聊 2群聊

    private Long fromUserId;       // 发送者（系统消息也填触发者）

    private Long toUserId;         // 私聊接收者

    private Long groupId;          // 群聊群ID

    private String msgType;        // text/system/music/card

    private String content;        // 文字内容或系统提示语

    private Long musicId;          // 音乐消息的歌曲ID

    private Long cardUserId;       // 名片消息的被推荐用户ID

    private LocalDateTime createdAt;   // 发送时间
}
