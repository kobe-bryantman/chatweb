// 文件：chatweb-server/src/main/java/com/example/chat/dto/MessageReadDTO.java
// 作用：更新已读游标的入参对象。
package com.example.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MessageReadDTO {

    @NotNull(message = "会话类型不能为空")
    private Integer chatType;   // 1私聊 2群聊

    @NotNull(message = "会话目标不能为空")
    private Long targetId;      // 私聊=对方用户ID；群聊=群ID
}
