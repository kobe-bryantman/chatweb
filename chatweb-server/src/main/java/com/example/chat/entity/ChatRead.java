// ============================================================================
// 文件：chatweb-server/src/main/java/com/example/chat/entity/ChatRead.java
// 作用：已读游标实体，对应表 t_chat_read。
// ----------------------------------------------------------------------------
// 说明：记录某用户在某会话（私聊/群聊）里已读到哪条消息。lastReadId 是"已读到的最大消息ID"。
//   未读数 = 该会话中 id > lastReadId 且不是我发的消息条数。
// ============================================================================
package com.example.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_chat_read")
public class ChatRead {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;       // 用户ID

    private Integer chatType;  // 1私聊 2群聊

    private Long targetId;     // 私聊=对方用户ID；群聊=群ID

    private Long lastReadId;   // 已读到的最大消息ID

    private LocalDateTime updatedAt;   // 最后更新已读的时间
}
